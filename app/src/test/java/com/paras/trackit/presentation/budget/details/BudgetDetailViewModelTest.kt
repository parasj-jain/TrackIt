package com.paras.trackit.presentation.budget.details

import androidx.paging.PagingData
import app.cash.turbine.test
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.budget.DeleteBudgetUseCase
import com.paras.trackit.domain.budget.FetchBudgetUseCase
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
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
class BudgetDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchBudgetUseCase: FetchBudgetUseCase = mockk()
    private val fetchAllTransactions: FetchAllTransactionsUseCase = mockk()
    private val deleteBudgetUseCase: DeleteBudgetUseCase = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: BudgetDetailViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        every {
            fetchAllTransactions(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns flowOf(PagingData.empty())

        viewModel = BudgetDetailViewModel(
            analyticsTracker,
            fetchBudgetUseCase,
            fetchAllTransactions,
            deleteBudgetUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates budget state on success`() = runTest {
        val budget = BudgetDomainModel(
            id = "b1",
            name = "Food Budget",
            categoryId = "cat1",
            categoryName = "Food",
            icon = null,
            amount = FormattedField("$500", 500.0),
            spent = FormattedField("$100", 100.0),
            remaining = FormattedField("$400", 400.0),
            percentUsed = FormattedField("20%", 20.0),
            isExceeded = false,
            startDate = FormattedField("01/01/2026", 1000L),
            endDate = FormattedField("31/01/2026", 2000L)
        )
        coEvery { fetchBudgetUseCase("b1") } returns Resource.Success(budget)

        viewModel.sendIntent(BudgetDetailIntent.LoadData("b1"))

        assertEventually {
            assertEquals("b1", viewModel.state.value.budgetId)
            assertEquals("Food Budget", viewModel.state.value.budget?.name)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `OnBackPressed intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(BudgetDetailIntent.OnBackPressed)
            assertEquals(BudgetDetailEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnBudgetDeleteClick and Dismiss show and hide delete dialog`() = runTest {
        viewModel.sendIntent(BudgetDetailIntent.OnBudgetDeleteClick)
        assertEventually { assertTrue(viewModel.state.value.isDeleteBudgetConfirmationDialogVisible) }

        viewModel.sendIntent(BudgetDetailIntent.DismissBudgetDeleteDialog)
        assertEventually { assertFalse(viewModel.state.value.isDeleteBudgetConfirmationDialogVisible) }
    }

    @Test
    fun `OnBudgetDeleteConfirm deletes budget and navigates back`() = runTest {
        val budget = BudgetDomainModel(
            id = "b1",
            name = "Food Budget",
            categoryId = "cat1",
            categoryName = "Food",
            icon = null,
            amount = FormattedField("$500", 500.0),
            spent = FormattedField("$100", 100.0),
            remaining = FormattedField("$400", 400.0),
            percentUsed = FormattedField("20%", 20.0),
            isExceeded = false,
            startDate = FormattedField("01/01/2026", 1000L),
            endDate = FormattedField("31/01/2026", 2000L)
        )
        coEvery { fetchBudgetUseCase("b1") } returns Resource.Success(budget)
        coEvery { deleteBudgetUseCase("b1") } returns Resource.Success(Unit)

        viewModel.sendIntent(BudgetDetailIntent.LoadData("b1"))
        assertEventually { assertEquals("b1", viewModel.state.value.budgetId) }

        viewModel.effect.test {
            viewModel.sendIntent(BudgetDetailIntent.OnBudgetDeleteConfirm)

            val effect1 = awaitItem()
            val effect2 = awaitItem()

            assertTrue(effect1 is BudgetDetailEffect.ShowToast)
            assertEquals(BudgetDetailEffect.NavigateBack, effect2)
        }
    }
}
