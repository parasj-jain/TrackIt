package com.paras.trackit.presentation.paymentMethods.listing

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.getPaymentType
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.domain.paymentMethods.FetchPaymentMethodListUseCase
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentMethodListViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchPaymentMethodListUseCase: FetchPaymentMethodListUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<PaymentMethodListState, PaymentMethodListIntent, PaymentMethodListEffect>() {
    override fun initialState(): PaymentMethodListState {
        return PaymentMethodListState(
            isLoading = false,
            isRefreshing = false,
            paymentMethods = emptyList()
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: PaymentMethodListIntent) {
        when (intent) {
            is PaymentMethodListIntent.LoadData -> {
                setState { copy(isLoading = true) }
                loadData()
            }

            is PaymentMethodListIntent.Refresh -> {
                setState { copy(isRefreshing = true) }
                loadData(isForceRefresh = true)
            }

            is PaymentMethodListIntent.AddPaymentMethodClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.PAYMENT_METHOD_LIST_SCREEN,
                    action = "add_payment_method_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "add_payment_method_button"
                )
                sendEffect(PaymentMethodListEffect.NavigateToAddPaymentMethodScreen)
            }

            is PaymentMethodListIntent.PaymentMethodClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.PAYMENT_METHOD_LIST_SCREEN,
                    action = "payment_method_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.paymentMethodId
                )
                sendEffect(
                    PaymentMethodListEffect.NavigateToPaymentMethodDetail(
                        intent.paymentMethodId
                    )
                )
            }

            is PaymentMethodListIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChanges) }
            }

            is PaymentMethodListIntent.BackPressClicked -> {
                sendEffect(PaymentMethodListEffect.NavigateBack)
            }
        }
    }

    private fun loadData(isForceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceRefresh &&
                (currentState().state is Resource.Success ||
                        currentState().state is Resource.Loading)
            ) {
                setState {
                    copy(
                        isLoading = false,
                        isRefreshing = false
                    )
                }
                return@launch
            }
            setState {
                copy(
                    errorMessage = null,
                    errorMessageResId = null,
                    state = Resource.Loading()
                )
            }
            when (val result = fetchPaymentMethodListUseCase()) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Success(Unit),
                            paymentMethods = result.data.map { pm ->
                                PaymentMethodState(
                                    id = pm.id,
                                    type = getPaymentType(pm.type),
                                    cardDetails = pm.cardPaymentMethod
                                        ?: CardPaymentMethodDomainModel(),
                                    bankAccountDetails = pm.bankPaymentMethod
                                        ?: BankAccountPaymentMethodDomainModel(),
                                    upiDetails = pm.upiPaymentMethod
                                        ?: UPIPaymentMethodDomainModel(),
                                    walletDetails = pm.walletPaymentMethod
                                        ?: WalletPaymentMethodDomainModel()
                                )
                            }
                        )
                    }
                }

                is Resource.Error -> {
                    if (isForceRefresh.not()) {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                state = Resource.Error(result.error),
                                errorMessage = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_loading_payment_methods_subtitle
                                )
                            )
                        }
                    } else {
                        sendEffect(
                            PaymentMethodListEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_loading_payment_methods_subtitle
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    }
                }

                else -> {

                }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    loadData(true)
                }
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}