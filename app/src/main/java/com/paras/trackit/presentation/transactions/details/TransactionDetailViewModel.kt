package com.paras.trackit.presentation.transactions.details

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
import com.paras.trackit.domain.transaction.DeleteTransactionUseCase
import com.paras.trackit.domain.transaction.FetchTransactionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransactionDetailViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchTransactionUseCase: FetchTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<TransactionDetailState, TransactionDetailIntent, TransactionDetailEffect>() {
    override fun initialState(): TransactionDetailState {
        return TransactionDetailState(
            amount = FormattedField("", 0.0),
            date = FormattedField("", 0)
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: TransactionDetailIntent) {
        when (intent) {
            is TransactionDetailIntent.LoadData -> {
                setState {
                    copy(
                        isLoading = true,
                        errorMessage = null,
                        transactionId = intent.transactionId
                    )
                }
                loadData()
            }

            is TransactionDetailIntent.Refresh -> {
                setState {
                    copy(
                        isLoadingDialog = true,
                        errorMessage = null
                    )
                }
                loadData(isForceLoad = true)
            }

            is TransactionDetailIntent.SetHasChanges -> {
                setState {
                    copy(
                        hasChanges = intent.hasChanges
                    )
                }
            }

            is TransactionDetailIntent.BackButtonClicked -> {
                sendEffect(TransactionDetailEffect.NavigateBack)
            }

            is TransactionDetailIntent.EditButtonClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_DETAIL_SCREEN,
                    action = "edit_transaction_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "edit_button"
                )
                sendEffect(TransactionDetailEffect.NavigateEditTransaction(currentState().transactionId))
            }

            is TransactionDetailIntent.DeleteButtonClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_DETAIL_SCREEN,
                    action = "delete_transaction_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "delete_button"
                )
                setState {
                    copy(
                        shouldShowDeleteConfirmationDialog = true
                    )
                }
            }

            is TransactionDetailIntent.DeleteTransaction -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TRANSACTION_DETAIL_SCREEN,
                    action = "delete_transaction_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_button"
                )
                deleteTransaction()
            }

            is TransactionDetailIntent.DismissDeleteTransactionBottomSheet -> {
                setState {
                    copy(
                        shouldShowDeleteConfirmationDialog = false
                    )
                }
            }
        }
    }

    private fun loadData(isForceLoad: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceLoad && (
                        currentState().state is Resource.Success ||
                                currentState().state is Resource.Loading
                        )
            ) {
                setState { copy(isLoading = false, isLoadingDialog = false) }
                return@launch
            }
            when (val result = fetchTransactionUseCase(currentState().transactionId)) {

                is Resource.Error -> {
                    if (isForceLoad) {
                        setState {
                            copy(
                                isLoadingDialog = false
                            )
                        }
                        sendEffect(
                            TransactionDetailEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.error_transaction_load
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    } else {
                        setState {
                            copy(
                                isLoading = false,
                                errorMessage = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.error_transaction_load
                                ),
                                state = Resource.Error(result.error)
                            )
                        }
                    }
                }

                is Resource.Success -> {
                    result.data?.let { transaction ->
                        setState {
                            copy(
                                isLoading = false,
                                isLoadingDialog = false,
                                errorMessage = null,
                                transactionId = transactionId,
                                merchant = transaction.merchant,
                                notes = transaction.notes ?: EMPTY,
                                icon = transaction.icon ?: EMPTY,
                                type = transaction.type,
                                amount = transaction.amount,
                                date = transaction.date,
                                category = transaction.category.name,
                                paymentMethod = transaction.paymentMethod.name,
                                tags = transaction.tags,
                                state = Resource.Success(Unit)
                            )
                        }
                    } ?: run {
                        setState {
                            copy(
                                isLoading = false,
                                errorMessage = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.no_transaction_found
                                )
                            )
                        }
                    }
                }

                else -> {}
            }
        }
    }

    private fun deleteTransaction() {
        viewModelScope.launch(Dispatchers.IO) {
            setState { copy(isLoadingDialog = true) }
            when (val result = deleteTransactionUseCase(currentState().transactionId)) {
                is Resource.Loading -> {}
                is Resource.Error -> {
                    setState { copy(isLoadingDialog = false) }
                    sendEffect(
                        TransactionDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.transaction_delete_failed
                            ),
                            toastType = ToastType.Error
                        )
                    )
                }

                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            hasChanges = true
                        )
                    }
                    sendEffect(
                        TransactionDetailEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.transaction_delete_success
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(TransactionDetailEffect.NavigateBack)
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