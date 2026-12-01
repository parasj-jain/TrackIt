package com.paras.trackit.presentation.dashboard

import app.cash.turbine.test
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.dashboard.FetchDashboardPageUseCase
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.models.ExpenseSummaryDomain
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
class DashboardViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchDashboardPageUseCase: FetchDashboardPageUseCase = mockk()
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)

    private lateinit var viewModel: DashboardViewModel

    @Before
    fun setUp() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())
        viewModel = DashboardViewModel(
            analyticsTracker,
            fetchDashboardPageUseCase,
            userPreferencesManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates dashboard state on success`() = runTest {
        val pageData = DashboardPageDomainModel(
            expenseSummary = ExpenseSummaryDomain(
                "May",
                totalBalance = FormattedField("$3000", 3000.0),
                totalIncome = FormattedField("+$4000", 4000.0),
                totalExpense = FormattedField("-$1000", 1000.0),
                trendingInsight = "Good"
            ),
            hotCategories = listOf(
                CategoryDomainModel(
                    "c1",
                    "Food",
                    "EXPENSE",
                    null,
                    null,
                    "$100"
                )
            ),
            monthChart = emptyList(),
            recentTransactions = emptyList(),
            budgets = emptyList()
        )
        coEvery { fetchDashboardPageUseCase.invoke() } returns Resource.Success(pageData)

        viewModel.sendIntent(DashboardIntent.LoadData)

        assertEventually {
            assertEquals(1, viewModel.state.value.categories.size)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isError)
        }
    }

    @Test
    fun `LoadData intent sets error state on failure`() = runTest {
        coEvery { fetchDashboardPageUseCase.invoke() } returns Resource.Error(ErrorResponse(error = "Network Error"))

        viewModel.sendIntent(DashboardIntent.LoadData)

        assertEventually {
            assertTrue(viewModel.state.value.isError)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `Navigation intents emit expected effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(DashboardIntent.CategoryClicked("c1"))
            val effect1 = awaitItem()
            assertTrue(effect1 is DashboardEffect.NavigateToCategory)
            assertEquals("c1", (effect1 as DashboardEffect.NavigateToCategory).categoryId)

            viewModel.sendIntent(DashboardIntent.TransactionClicked("t1"))
            val effect2 = awaitItem()
            assertTrue(effect2 is DashboardEffect.NavigateToTransaction)
            assertEquals("t1", (effect2 as DashboardEffect.NavigateToTransaction).transactionId)

            viewModel.sendIntent(DashboardIntent.TransactionSeeAllClicked)
            assertEquals(DashboardEffect.NavigateToTransactionList, awaitItem())

            viewModel.sendIntent(DashboardIntent.CategorySeeAllClicked)
            assertEquals(DashboardEffect.NavigateToCategoryList, awaitItem())
        }
    }
}
