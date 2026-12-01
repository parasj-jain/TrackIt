package com.paras.trackit.presentation.paymentMethods.details

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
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
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.paymentMethods.DeletePaymentMethodUseCase
import com.paras.trackit.domain.paymentMethods.GetPaymentMethodUseCase
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentMethodDetailViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val getPaymentMethodUseCase: GetPaymentMethodUseCase,
    private val fetchAllTransactions: FetchAllTransactionsUseCase,
    private val deletePaymentMethodUseCase: DeletePaymentMethodUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<PaymentMethodDetailState, PaymentMethodDetailIntent, PaymentMethodDetailEffect>() {
    override fun initialState(): PaymentMethodDetailState {
        return PaymentMethodDetailState(
            isLoading = false,
            isRefreshing = false,
            paymentMethodId = EMPTY
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: PaymentMethodDetailIntent) {
        when (intent) {
            is PaymentMethodDetailIntent.LoadData -> {
                setState {
                    copy(
                        isLoading = true,
                        paymentMethodId = intent.paymentMethodId
                    )
                }
                loadData(isForceLoad = false)
            }

            is PaymentMethodDetailIntent.Refresh -> {
                setState {
                    copy(
                        isRefreshing = true
                    )
                }
                loadData(isForceLoad = true)
            }

            is PaymentMethodDetailIntent.OnBackClicked -> {
                sendEffect(PaymentMethodDetailEffect.NavigateBack(currentState().hasChanges))
            }

            is PaymentMethodDetailIntent.OnEditClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.PAYMENT_METHOD_DETAIL_SCREEN,
                    action = "edit_payment_method_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "edit_button"
                )
                sendEffect(PaymentMethodDetailEffect.NavigateToPaymentMethodEdit(currentState().paymentMethodId))
            }

            is PaymentMethodDetailIntent.OnDeleteClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.PAYMENT_METHOD_DETAIL_SCREEN,
                    action = "delete_payment_method_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "delete_button"
                )
                setState {
                    copy(
                        showDeleteConfirmationBottomSheet = true
                    )
                }
            }

            is PaymentMethodDetailIntent.OnTransactionClicked -> {
                sendEffect(PaymentMethodDetailEffect.NavigateToTransactionDetail(intent.transactionId))
            }

            is PaymentMethodDetailIntent.SetHasChanges -> {
                setState {
                    copy(
                        hasChanges = intent.hasChanges
                    )
                }
            }

            is PaymentMethodDetailIntent.OnDismissDeleteConfirmation -> {
                setState {
                    copy(
                        showDeleteConfirmationBottomSheet = false
                    )
                }
            }

            is PaymentMethodDetailIntent.OnDeleteConfirmedClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.PAYMENT_METHOD_DETAIL_SCREEN,
                    action = "delete_payment_method_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_button"
                )
                deletePaymentMethod()
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactionsFlow: Flow<PagingData<TransactionDomainModel>> = state
        .map { it.paymentMethodId }
        .distinctUntilChanged()
        .flatMapLatest { _ ->
            fetchAllTransactions(
                from = null,
                to = null,
                minAmount = null,
                maxAmount = null,
                type = null,
                categories = emptyList(),
                paymentMethods = listOf(currentState().paymentMethodId),
                tags = emptyList()
            ).cachedIn(viewModelScope)
        }

    private fun loadData(
        isForceLoad: Boolean = false
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceLoad && (
                        currentState().state is Resource.Success ||
                                currentState().state is Resource.Loading
                        )
            ) {
                setState { copy(isLoading = false, isRefreshing = false) }
                return@launch
            }
            setState {
                copy(
                    errorMessage = null
                )
            }
            when (val result = getPaymentMethodUseCase(currentState().paymentMethodId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Success(Unit),
                            paymentMethodId = result.data.id,
                            paymentMethodState = currentState().paymentMethodState.copy(
                                id = result.data.id,
                                type = getPaymentType(result.data.type),
                                cardDetails = result.data.cardPaymentMethod
                                    ?: currentState().paymentMethodState.cardDetails,
                                bankAccountDetails = result.data.bankPaymentMethod
                                    ?: currentState().paymentMethodState.bankAccountDetails,
                                upiDetails = result.data.upiPaymentMethod
                                    ?: currentState().paymentMethodState.upiDetails,
                                walletDetails = result.data.walletPaymentMethod
                                    ?: currentState().paymentMethodState.walletDetails
                            )
                        )
                    }
                }

                is Resource.Error -> {
                    if (isForceLoad) {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false
                            )
                        }
                        sendEffect(
                            PaymentMethodDetailEffect.ShowToast(
                                message = FormattedField(
                                    EMPTY,
                                    R.string.error_loading_payment_methods_subtitle
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    } else {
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
                    }
                }

                else -> {

                }
            }
        }
    }

    private fun deletePaymentMethod() {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true
                )
            }
            val result = deletePaymentMethodUseCase(
                paymentMethodId = currentState().paymentMethodState.id
            )
            when (result) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            showDeleteConfirmationBottomSheet = false,
                            hasChanges = true
                        )
                    }
                    sendEffect(
                        PaymentMethodDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.payment_method_deleted_success
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(PaymentMethodDetailEffect.NavigateBack(true))
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            showDeleteConfirmationBottomSheet = false
                        )
                    }
                    sendEffect(
                        PaymentMethodDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.payment_method_deleted_failure
                            ),
                            toastType = ToastType.Error
                        )
                    )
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