package com.paras.trackit.presentation.budget.listing

import androidx.paging.PagingData
import app.cash.turbine.test
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.budget.FetchBudgetsUseCase
import com.paras.trackit.domain.budget.FetchPreviousBudgetsUseCase
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.BudgetsDomainModel
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchBudgetsUseCase: FetchBudgetsUseCase = mockk()
    private val fetchPreviousBudgetUseCase: FetchPreviousBudgetsUseCase = mockk()
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)
    private lateinit var viewModel: BudgetListViewModel

    @Before
    fun setUp() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())
        coEvery { fetchPreviousBudgetUseCase() } returns flowOf(PagingData.empty())
        viewModel = BudgetListViewModel(
            analyticsTracker,
            fetchBudgetsUseCase,
            fetchPreviousBudgetUseCase,
            userPreferencesManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadBudgets intent loads budgets on success`() = runTest {
        val dummyBudgets = listOf(
            BudgetDomainModel(
                id = "b1",
                name = "Groceries",
                categoryId = "c1",
                categoryName = "Food",
                icon = "icon.png",
                amount = FormattedField(formattedValue = "$200", value = 200.0),
                spent = FormattedField(formattedValue = "$50", value = 50.0),
                remaining = FormattedField(formattedValue = "$150", value = 150.0),
                percentUsed = FormattedField(formattedValue = "25%", value = 25.0),
                isExceeded = false,
                startDate = FormattedField(formattedValue = "2026-01-01", value = 0),
                endDate = FormattedField(formattedValue = "2026-01-31", value = 0)
            )
        )
        val budgetsDomainModel =
            BudgetsDomainModel(activeBudgets = dummyBudgets, upcomingBudgets = emptyList())
        coEvery { fetchBudgetsUseCase() } returns Resource.Success(budgetsDomainModel)

        viewModel.sendIntent(BudgetListIntent.LoadBudgets)

        assertEventually {
            assertEquals(dummyBudgets, viewModel.state.value.activeBudgets)
            assertFalse(viewModel.state.value.isLoading)
            assertFalse(viewModel.state.value.isError)
        }
    }

    @Test
    fun `LoadBudgets intent sets error on failure`() = runTest {
        coEvery { fetchBudgetsUseCase() } returns Resource.Error(ErrorResponse(error = "Failed to load budgets"))

        viewModel.sendIntent(BudgetListIntent.LoadBudgets)

        assertEventually {
            assertTrue(viewModel.state.value.isError)
            assertEquals("Failed to load budgets", viewModel.state.value.errorMessage)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `Navigation intents emit expected effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(BudgetListIntent.BackButtonClicked)
            assertEquals(BudgetListEffect.NavigateBack, awaitItem())

            viewModel.sendIntent(BudgetListIntent.CreateBudgetClicked)
            assertEquals(BudgetListEffect.NavigateToCreateBudget, awaitItem())

            viewModel.sendIntent(BudgetListIntent.BudgetClicked("b1"))
            val effect = awaitItem()
            assertTrue(effect is BudgetListEffect.NavigateToBudgetDetails)
            assertEquals("b1", (effect as BudgetListEffect.NavigateToBudgetDetails).budgetId)
        }
    }
}
