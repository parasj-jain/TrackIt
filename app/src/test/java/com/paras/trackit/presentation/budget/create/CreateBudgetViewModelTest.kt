package com.paras.trackit.presentation.budget.create

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.budget.CreateBudgetUseCase
import com.paras.trackit.domain.budget.FetchBudgetUseCase
import com.paras.trackit.domain.budget.FetchCategoriesUseCase
import com.paras.trackit.domain.budget.UpdateBudgetUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.Date

@OptIn(ExperimentalCoroutinesApi::class)
class CreateBudgetViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchCategoriesUseCase: FetchCategoriesUseCase = mockk()
    private val fetchBudgetUseCase: FetchBudgetUseCase = mockk()
    private val createBudgetUseCase: CreateBudgetUseCase = mockk()
    private val updateBudgetUseCase: UpdateBudgetUseCase = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)

    private lateinit var viewModel: CreateBudgetViewModel

    @Before
    fun setUp() {
        viewModel = CreateBudgetViewModel(
            analyticsTracker,
            fetchCategoriesUseCase,
            fetchBudgetUseCase,
            createBudgetUseCase,
            updateBudgetUseCase,
            formatterManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates budget categories on success`() = runTest {
        val categories = listOf(
            DropDownItemModel(
                id = "cat_1",
                title = "Food",
                iconPlaceholderResId = R.drawable.ic_category,
                isSelected = false
            )
        )
        coEvery { fetchCategoriesUseCase() } returns Resource.Success(categories)

        viewModel.sendIntent(CreateBudgetIntent.LoadData(null))

        assertEventually {
            assertEquals(categories, viewModel.state.value.budgetCategories)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `LoadData intent sets error on failure`() = runTest {
        coEvery { fetchCategoriesUseCase() } returns Resource.Error(ErrorResponse(error = "Failed to load categories"))

        viewModel.sendIntent(CreateBudgetIntent.LoadData(null))

        assertEventually {
            assertEquals(
                "Failed to load categories",
                viewModel.state.value.errorMessage?.formattedValue
            )
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `BudgetNameUpdated updates name state`() = runTest {
        viewModel.sendIntent(CreateBudgetIntent.BudgetNameUpdated("Monthly Grocery"))
        assertEventually {
            assertEquals("Monthly Grocery", viewModel.state.value.budgetName.text)
        }
    }

    @Test
    fun `BudgetAmountUpdated updates amount state using formatter`() = runTest {
        every { formatterManager.fetchAmountFromString("500") } returns 500.0
        viewModel.sendIntent(CreateBudgetIntent.BudgetAmountUpdated("500"))
        assertEventually {
            assertEquals(500.0, viewModel.state.value.budgetAmount.data)
        }
    }

    @Test
    fun `BackClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(CreateBudgetIntent.BackClicked)
            assertEquals(CreateBudgetEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `SaveBudgetClicked with invalid input sets error state`() = runTest {
        viewModel.sendIntent(CreateBudgetIntent.SaveBudgetClicked)

        assertEventually {
            assertTrue(viewModel.state.value.budgetName.isError)
            assertTrue(viewModel.state.value.budgetAmount.isError)
            assertTrue(viewModel.state.value.budgetStartDate.isError)
            assertTrue(viewModel.state.value.budgetEndDate.isError)
        }
    }

    @Test
    fun `SaveBudgetClicked with valid input creates budget and navigates back`() = runTest {
        val date = mockk<Date>()
        every { formatterManager.fetchAmountFromString("500") } returns 500.0
        every { date.time } returns 1234567890

        viewModel.sendIntent(CreateBudgetIntent.BudgetNameUpdated("Food"))
        viewModel.sendIntent(CreateBudgetIntent.BudgetAmountUpdated("500"))
        viewModel.sendIntent(CreateBudgetIntent.BudgetStartDateSelected(date.time))
        viewModel.sendIntent(CreateBudgetIntent.BudgetEndDateSelected(date.time))

        coEvery {
            createBudgetUseCase(
                name = "Food",
                amount = 500.0,
                categoryId = null,
                startDate = 1234567890,
                endDate = 1234567890
            )
        } returns Resource.Success(null)

        viewModel.effect.test {
            viewModel.sendIntent(CreateBudgetIntent.SaveBudgetClicked)
            val effect1 = awaitItem()
            assertEquals(true, effect1 is CreateBudgetEffect.ShowToast)
            assertEquals(CreateBudgetEffect.NavigateBack, awaitItem())
        }
    }
}
