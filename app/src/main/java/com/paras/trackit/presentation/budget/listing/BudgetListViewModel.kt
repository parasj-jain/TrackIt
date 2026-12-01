package com.paras.trackit.presentation.budget.listing

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.domain.budget.FetchBudgetsUseCase
import com.paras.trackit.domain.budget.FetchPreviousBudgetsUseCase
import com.paras.trackit.domain.models.BudgetDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BudgetListViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchBudgetsUseCase: FetchBudgetsUseCase,
    private val fetchPreviousBudgetUseCase: FetchPreviousBudgetsUseCase,
    private val userPreferencesManager: UserPreferencesManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<BudgetListState, BudgetListIntent, BudgetListEffect>() {

    init {
        viewModelScope.launch {
            userPreferencesManager.userPreferences
                .drop(1)
                .collect {
                    loadBudgets(true)
                }
        }
        observeNetworkState()
    }

    @OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
    val previousBudgets: Flow<PagingData<BudgetDomainModel>> = state
        .flatMapLatest {
            fetchPreviousBudgetUseCase().cachedIn(viewModelScope)
        }

    override fun initialState(): BudgetListState {
        return BudgetListState()
    }

    override suspend fun handleIntent(intent: BudgetListIntent) {
        when (intent) {
            is BudgetListIntent.LoadBudgets -> {
                setState { copy(isLoading = true) }
                loadBudgets()
            }

            is BudgetListIntent.SetHasChanges -> {
                setState { copy(hasChanges = intent.hasChanges) }
            }

            is BudgetListIntent.Refresh -> {
                setState { copy(isRefreshing = true) }
                loadBudgets(true)
            }

            is BudgetListIntent.BackButtonClicked -> {
                sendEffect(BudgetListEffect.NavigateBack)
            }

            is BudgetListIntent.BudgetClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.BUDGET_LIST_SCREEN,
                    action = "budget_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.budgetId
                )
                sendEffect(BudgetListEffect.NavigateToBudgetDetails(intent.budgetId))
            }

            is BudgetListIntent.CreateBudgetClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.BUDGET_LIST_SCREEN,
                    action = "create_budget_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "create_budget_button"
                )
                sendEffect(BudgetListEffect.NavigateToCreateBudget)
            }
        }
    }

    private fun loadBudgets(isForceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceRefresh &&
                (currentState().state is Resource.Success ||
                        currentState().state is Resource.Loading)
            ) {
                setState { copy(isLoading = false, isRefreshing = false) }
                return@launch
            }
            setState {
                copy(
                    isError = false,
                    state = Resource.Loading(),
                    errorMessage = null,
                    errorMessageResId = null
                )
            }
            when (val result = fetchBudgetsUseCase()) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            state = Resource.Success(Unit),
                            isRefreshing = false,
                            activeBudgets = result.data?.activeBudgets ?: emptyList(),
                            upcomingBudgets = result.data?.upcomingBudgets ?: emptyList()
                        )
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            isError = true,
                            state = Resource.Error(result.error),
                            errorMessage = result.error.error,
                            errorMessageResId = com.paras.trackit.R.string.error_loading_budgets_subtitle
                        )
                    }
                }

                is Resource.Loading -> {

                }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    loadBudgets(true)
                }
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}
