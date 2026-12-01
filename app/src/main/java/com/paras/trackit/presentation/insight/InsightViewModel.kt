package com.paras.trackit.presentation.insight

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
import com.paras.trackit.core.util.InsightPeriod
import com.paras.trackit.domain.insights.FetchInsightUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class InsightViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchInsightUseCase: FetchInsightUseCase,
    private val userPreferencesManager: UserPreferencesManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<InsightState, InsightIntent, InsightEffect>() {

    private var currentDate: Date = Date()
    private var currentDateString: Long = currentDate.time
    private var selectedPeriod: InsightPeriod = InsightPeriod.Monthly

    override fun initialState(): InsightState {
        return InsightState()
    }

    init {
        observeNetworkState()
        viewModelScope.launch {
            userPreferencesManager.userPreferences
                .drop(1)
                .collect {
                    fetchInsightData(selectedPeriod, currentDateString)
                }
        }
    }

    override suspend fun handleIntent(intent: InsightIntent) {
        when (intent) {
            is InsightIntent.LoadData -> {
                // Load insight data for the selected period
                fetchInsightData(selectedPeriod, currentDateString)
            }

            is InsightIntent.PeriodSelected -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.INSIGHT_SCREEN,
                    action = "period_selected",
                    componentType = AnalyticsComponentType.TAB,
                    componentName = intent.period.period
                )
                // Update state with the newly selected period
                selectedPeriod = intent.period
                resetDate()
                fetchInsightData(selectedPeriod, currentDateString)
            }

            is InsightIntent.PrevPeriodClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.INSIGHT_SCREEN,
                    action = "prev_period_clicked",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "prev_period_button"
                )
                // Load data for the previous period
                currentDate = Calendar.getInstance().apply {
                    time = currentDate
                    when (selectedPeriod) {
                        InsightPeriod.Weekly -> add(Calendar.WEEK_OF_YEAR, -1)
                        InsightPeriod.Monthly -> add(Calendar.MONTH, -1)
                        InsightPeriod.Yearly -> add(Calendar.YEAR, -1)
                    }
                }.time
                currentDateString = currentDate.time
                fetchInsightData(selectedPeriod, currentDateString)
            }

            is InsightIntent.NextPeriodClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.INSIGHT_SCREEN,
                    action = "next_period_clicked",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "next_period_button"
                )
                // Load data for the next period
                currentDate = Calendar.getInstance().apply {
                    time = currentDate
                    when (selectedPeriod) {
                        InsightPeriod.Weekly -> add(Calendar.WEEK_OF_YEAR, 1)
                        InsightPeriod.Monthly -> add(Calendar.MONTH, 1)
                        InsightPeriod.Yearly -> add(Calendar.YEAR, 1)
                    }
                }.time
                currentDateString = currentDate.time
                fetchInsightData(selectedPeriod, currentDateString)
            }

            is InsightIntent.TransactionClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.INSIGHT_SCREEN,
                    action = "transaction_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.transactionId
                )
                sendEffect(InsightEffect.NavigateTransactionDetail(intent.transactionId))
            }
        }
    }

    private fun resetDate() {
        currentDate = Date()
        currentDateString = currentDate.time
    }

    private fun fetchInsightData(period: InsightPeriod, date: Long) {
        val isNextDisabled = checkIsNextButtonDisabled()
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoading = true,
                    errorMessage = null,
                    isError = false,
                    isNextButtonDisabled = isNextDisabled
                )
            }
            when (val result = fetchInsightUseCase(period.period, date)) {
                is Resource.Loading -> {
                    setState {
                        copy(
                            isLoading = true,
                            errorMessage = null,
                            isError = false,
                            isNextButtonDisabled = isNextDisabled
                        )
                    }
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.error_loading_insight_data_subtitle
                            ),
                            isError = true,
                            isNextButtonDisabled = isNextDisabled
                        )
                    }
                }

                is Resource.Success -> {
                    val insightData = result.data
                    setState {
                        copy(
                            isLoading = false,
                            errorMessage = null,
                            isError = false,
                            isNextButtonDisabled = isNextDisabled,
                            rangeText = insightData.dateRangeText,
                            selectedPeriod = period,
                            totalExpenseChart = TotalExpenseChart(
                                totalExpense = insightData.summary.totalExpense,
                                totalExpenseGraph = insightData.spendingTrend,
                                expenseChangePercent = insightData.periodComparison.expenseChangePercent
                            ),
                            cashFlowChart = CashFlowChart(
                                cashFlow = insightData.summary.netCashFlow,
                                cashFlowGraph = insightData.cashFlowGraph,
                                cashFlowChangePercent = insightData.periodComparison.cashFlowChangePercent
                            ),
                            topCategories = insightData.topCategories,
                            top5Expense = insightData.largestExpenses,
                            insights = insightData.insights
                        )
                    }
                }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available) {
                    fetchInsightData(selectedPeriod, currentDateString)
                }
            }
        }
    }

    private fun checkIsNextButtonDisabled(): Boolean {
        val today = Calendar.getInstance()
        val selected = Calendar.getInstance().apply { time = currentDate }
        return when (selectedPeriod) {
            InsightPeriod.Weekly -> {
                (today[Calendar.YEAR] == selected[Calendar.YEAR]) &&
                        (today[Calendar.WEEK_OF_YEAR] == selected[Calendar.WEEK_OF_YEAR])
            }

            InsightPeriod.Monthly -> {
                (today[Calendar.YEAR] == selected[Calendar.YEAR]) &&
                        (today[Calendar.MONTH] == selected[Calendar.MONTH])
            }

            InsightPeriod.Yearly -> {
                today[Calendar.YEAR] == selected[Calendar.YEAR]
            }
        }
    }
}
