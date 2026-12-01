package com.paras.trackit.presentation.dashboard

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.dashboard.FetchDashboardPageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchDashboardPageUseCase: FetchDashboardPageUseCase,
    private val userPreferencesManager: UserPreferencesManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<DashboardState, DashboardIntent, DashboardEffect>() {

    init {
        observeNetworkState()
        viewModelScope.launch {
            userPreferencesManager.userPreferences
                .drop(1)
                .collect {
                    fetchDashboardPageData(isForceLoad = true)
                }
        }
    }

    override fun initialState(): DashboardState {
        return DashboardState(
            isLoading = false,
            expenseSummaryDomain = null,
            categories = emptyList(),
            transactions = emptyList(),
            budgets = emptyList(),
            monthChart = emptyList()
        )
    }

    override suspend fun handleIntent(intent: DashboardIntent) {
        when (intent) {
            is DashboardIntent.LoadData -> {
                setState {
                    copy(
                        isLoading = true
                    )
                }
                fetchDashboardPageData()
            }

            is DashboardIntent.CategoryClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "category_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.categoryId
                )
                sendEffect(DashboardEffect.NavigateToCategory(intent.categoryId))
            }

            is DashboardIntent.TransactionClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "transaction_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.transactionId
                )
                sendEffect(DashboardEffect.NavigateToTransaction(intent.transactionId))
            }

            is DashboardIntent.BudgetClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "budget_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.budgetId
                )
                sendEffect(DashboardEffect.NavigateToBudget(intent.budgetId))
            }

            is DashboardIntent.Refresh -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "dashboard_refreshed",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "pull_to_refresh"
                )
                setState {
                    copy(
                        isRefreshing = true
                    )
                }
                fetchDashboardPageData(isForceLoad = true)
            }

            is DashboardIntent.Retry -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "dashboard_retry_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "retry_button"
                )
                setState {
                    copy(
                        isLoading = true,
                        isError = false,
                        errorMessage = null
                    )
                }
                fetchDashboardPageData(isForceLoad = true)
            }

            is DashboardIntent.TransactionSeeAllClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "see_all_transactions_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "see_all_transactions"
                )
                sendEffect(DashboardEffect.NavigateToTransactionList)
            }

            is DashboardIntent.CategorySeeAllClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "see_all_categories_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "see_all_categories"
                )
                sendEffect(DashboardEffect.NavigateToCategoryList)
            }

            is DashboardIntent.BudgetSeeAllClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
                    action = "see_all_budgets_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "see_all_budgets"
                )
                sendEffect(DashboardEffect.NavigateToBudgetList)
            }
        }
    }

    private fun fetchDashboardPageData(isForceLoad: Boolean = false) {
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
                    isError = false,
                    errorMessage = null
                )
            }
            when (val result = fetchDashboardPageUseCase.invoke()) {
                is Resource.Success -> {
                    result.data?.let {
                        setState {
                            copy(
                                isLoading = false,
                                isRefreshing = false,
                                state = Resource.Success(Unit),
                                expenseSummaryDomain = result.data.expenseSummary,
                                categories = result.data.hotCategories,
                                transactions = result.data.recentTransactions,
                                budgets = result.data.budgets,
                                monthChart = result.data.monthChart
                            )
                        }
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            state = Resource.Error(result.error),
                            isRefreshing = false,
                            isError = true,
                            errorMessage = FormattedField(
                                formattedValue = result.error.message ?: EMPTY,
                                value = R.string.dashboard_error_subtitle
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
                    setState {
                        copy(
                            isLoading = true
                        )
                    }
                    fetchDashboardPageData(true)
                }
            }
        }
    }

}
