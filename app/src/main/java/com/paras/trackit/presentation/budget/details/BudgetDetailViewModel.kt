package com.paras.trackit.presentation.budget.details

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
import com.paras.trackit.domain.budget.DeleteBudgetUseCase
import com.paras.trackit.domain.budget.FetchBudgetUseCase
import com.paras.trackit.domain.models.TransactionDomainModel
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
class BudgetDetailViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchBudgetUseCase: FetchBudgetUseCase,
    private val fetchAllTransactions: FetchAllTransactionsUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<BudgetDetailState, BudgetDetailIntent, BudgetDetailEffect>() {

    override fun initialState(): BudgetDetailState {
        return BudgetDetailState(
            budgetId = EMPTY
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: BudgetDetailIntent) {
        when (intent) {
            is BudgetDetailIntent.LoadData -> {
                setState { copy(isLoading = true, budgetId = intent.budgetId) }
                loadBudgetDetails()
            }

            is BudgetDetailIntent.Refresh -> {
                setState { copy(isRefreshing = true) }
                loadBudgetDetails(isForceLoad = true)
            }

            is BudgetDetailIntent.OnBackPressed -> {
                sendEffect(BudgetDetailEffect.NavigateBack)
            }

            is BudgetDetailIntent.OnTransactionClick -> {
                sendEffect(BudgetDetailEffect.NavigateToTransactionDetail(intent.transactionId))
            }

            is BudgetDetailIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChanges) }
            }

            is BudgetDetailIntent.OnBudgetEditClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.BUDGET_DETAIL_SCREEN,
                    action = "edit_budget_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "edit_button"
                )
                sendEffect(BudgetDetailEffect.NavigateToEditBudgetScreen(currentState().budgetId))
            }

            is BudgetDetailIntent.OnBudgetDeleteClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.BUDGET_DETAIL_SCREEN,
                    action = "delete_budget_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "delete_button"
                )
                setState { copy(isDeleteBudgetConfirmationDialogVisible = true) }
            }

            is BudgetDetailIntent.DismissBudgetDeleteDialog -> {
                setState { copy(isDeleteBudgetConfirmationDialogVisible = false) }
            }

            is BudgetDetailIntent.OnBudgetDeleteConfirm -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.BUDGET_DETAIL_SCREEN,
                    action = "delete_budget_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_button"
                )
                deleteBudget(currentState().budgetId)
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactionsFlow: Flow<PagingData<TransactionDomainModel>> = state
        .map { Pair(it.budgetId, it.budget) }
        .distinctUntilChanged()
        .flatMapLatest { (_, budget) ->
            val from = budget?.startDate?.value
            val to = budget?.endDate?.value
            val categories = budget?.categoryId?.let { listOf(it) } ?: emptyList()
            fetchAllTransactions(
                from = from,
                to = to,
                minAmount = null,
                maxAmount = null,
                type = null,
                categories = categories,
                paymentMethods = emptyList(),
                tags = emptyList()
            ).cachedIn(viewModelScope)
        }

    private fun loadBudgetDetails(isForceLoad: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceLoad && (currentState().state is Resource.Success || currentState().state is Resource.Loading)) {
                setState { copy(isLoading = false, isRefreshing = false) }
                return@launch
            }
            setState { copy(errorMessage = null) }
            when (val result = fetchBudgetUseCase(currentState().budgetId)) {
                is Resource.Success -> {
                    if (result.data != null) {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                state = Resource.Success(Unit),
                                budget = result.data
                            )
                        }
                    } else {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                errorMessage = "Budget not found"
                            )
                        }
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = result.error.error ?: "Error loading budget details"
                        )
                    }
                }

                else -> {}
            }
        }
    }

    private fun deleteBudget(budgetId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true
                )
            }
            when (deleteBudgetUseCase(budgetId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            hasChanges = true,
                            isLoadingDialog = false
                        )
                    }
                    sendEffect(
                        BudgetDetailEffect.ShowToast(
                            message = FormattedField(
                                EMPTY,
                                R.string.text_budget_deleted_successfully
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(BudgetDetailEffect.NavigateBack)
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoadingDialog = false
                        )
                    }
                    sendEffect(
                        BudgetDetailEffect.ShowToast(
                            message = FormattedField(
                                EMPTY,
                                R.string.text_budget_delete_failed
                            ),
                            toastType = ToastType.Error
                        )
                    )
                }

                else -> {}
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    loadBudgetDetails(true)
                }
                setState { copy(networkState = state) }
            }
        }
    }
}
