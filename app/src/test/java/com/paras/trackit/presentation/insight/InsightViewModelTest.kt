package com.paras.trackit.presentation.insight

import app.cash.turbine.test
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.util.InsightPeriod
import com.paras.trackit.domain.insights.FetchInsightUseCase
import com.paras.trackit.domain.models.CashFlowGraphDomainModel
import com.paras.trackit.domain.models.InsightDomainModel
import com.paras.trackit.domain.models.InsightPeriodComparisonDomainModel
import com.paras.trackit.domain.models.SummaryDomainModel
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsightViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchInsightUseCase: FetchInsightUseCase = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)

    private lateinit var viewModel: InsightViewModel

    @Before
    fun setUp() {
        every { formatterManager.formatDate(any(), any()) } returns "2026-01-01"
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())
        viewModel = InsightViewModel(
            analyticsTracker,
            fetchInsightUseCase,
            userPreferencesManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates insight state on success`() = runTest {
        val dummyInsight = InsightDomainModel(
            period = "MONTHLY",
            dateRangeText = "Jan 2026",
            summary = SummaryDomainModel(
                netCashFlow = "$500",
                totalIncome = "$1000",
                totalExpense = "$500",
            ),
            spendingTrend = emptyList(),
            cashFlow = "$500",
            cashFlowGraph = CashFlowGraphDomainModel(),
            topCategories = emptyList(),
            largestExpenses = emptyList(),
            periodComparison = InsightPeriodComparisonDomainModel(
                1000.0,
                900.0,
                10.0,
                500.0,
                450.0,
                5.0,
                500.0,
                450.0,
                10.0
            ),
            insights = listOf("Great job saving!")
        )
        coEvery { fetchInsightUseCase("MONTHLY", any()) } returns Resource.Success(dummyInsight)

        viewModel.sendIntent(InsightIntent.LoadData)

        assertEventually {
            assertEquals("Jan 2026", viewModel.state.value.rangeText)
            assertEquals(InsightPeriod.Monthly, viewModel.state.value.selectedPeriod)
            assertEquals(listOf("Great job saving!"), viewModel.state.value.insights)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isError)
        }
    }

    @Test
    fun `LoadData intent sets error on failure`() = runTest {
        coEvery {
            fetchInsightUseCase(
                "MONTHLY",
                any()
            )
        } returns Resource.Error(ErrorResponse(error = "Insight fetch error"))

        viewModel.sendIntent(InsightIntent.LoadData)

        assertEventually {
            assertTrue(viewModel.state.value.isError)
            assertEquals("Insight fetch error", viewModel.state.value.errorMessage?.formattedValue)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `PeriodSelected intent updates selectedPeriod and fetches data`() = runTest {
        val dummyInsight = InsightDomainModel(
            period = "WEEKLY",
            dateRangeText = "Week 1",
            summary = SummaryDomainModel(
                netCashFlow = "$100",
                totalIncome = "$200",
                totalExpense = "$100"
            ),
            spendingTrend = emptyList(),
            cashFlow = "$100",
            cashFlowGraph = CashFlowGraphDomainModel(),
            topCategories = emptyList(),
            largestExpenses = emptyList(),
            periodComparison = InsightPeriodComparisonDomainModel(
                200.0,
                180.0,
                10.0,
                100.0,
                90.0,
                10.0,
                100.0,
                90.0,
                10.0
            ),
            insights = emptyList()
        )
        coEvery { fetchInsightUseCase("WEEKLY", any()) } returns Resource.Success(dummyInsight)

        viewModel.sendIntent(InsightIntent.PeriodSelected(InsightPeriod.Weekly))

        assertEventually {
            assertEquals(InsightPeriod.Weekly, viewModel.state.value.selectedPeriod)
        }
    }

    @Test
    fun `TransactionClicked intent emits NavigateTransactionDetail effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(InsightIntent.TransactionClicked("t1"))
            val effect = awaitItem()
            assertTrue(effect is InsightEffect.NavigateTransactionDetail)
            assertEquals("t1", (effect as InsightEffect.NavigateTransactionDetail).transactionId)
        }
    }
}
