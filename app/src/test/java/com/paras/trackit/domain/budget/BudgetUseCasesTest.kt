package com.paras.trackit.domain.budget

import androidx.paging.PagingData
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.BudgetsDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import com.paras.trackit.domain.repositories.CategoryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class BudgetUseCasesTest {

    private val budgetRepository: BudgetRepository = mockk()
    private val categoryRepository: CategoryRepository = mockk()

    private lateinit var createBudgetUseCase: CreateBudgetUseCase
    private lateinit var deleteBudgetUseCase: DeleteBudgetUseCase
    private lateinit var fetchBudgetUseCase: FetchBudgetUseCase
    private lateinit var fetchBudgetsUseCase: FetchBudgetsUseCase
    private lateinit var fetchCategoriesUseCase: FetchCategoriesUseCase
    private lateinit var fetchPreviousBudgetsUseCase: FetchPreviousBudgetsUseCase
    private lateinit var updateBudgetUseCase: UpdateBudgetUseCase

    @Before
    fun setUp() {
        createBudgetUseCase = CreateBudgetUseCase(budgetRepository)
        deleteBudgetUseCase = DeleteBudgetUseCase(budgetRepository)
        fetchBudgetUseCase = FetchBudgetUseCase(budgetRepository)
        fetchBudgetsUseCase = FetchBudgetsUseCase(budgetRepository)
        fetchCategoriesUseCase = FetchCategoriesUseCase(categoryRepository)
        fetchPreviousBudgetsUseCase = FetchPreviousBudgetsUseCase(budgetRepository)
        updateBudgetUseCase = UpdateBudgetUseCase(budgetRepository)
    }

    @Test
    fun `CreateBudgetUseCase delegates to budgetRepository`() = runTest {
        val expected = Resource.Success<BudgetDomainModel?>(null)
        coEvery {
            budgetRepository.createBudget(
                name = "Monthly Food",
                amount = 500.0,
                categoryId = "cat_1",
                startDate = 1234567890,
                endDate = 1234567890
            )
        } returns expected

        val result = createBudgetUseCase(
            name = "Monthly Food",
            amount = 500.0,
            categoryId = "cat_1",
            startDate = 1234567890,
            endDate = 1234567890
        )

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            budgetRepository.createBudget(
                name = "Monthly Food",
                amount = 500.0,
                categoryId = "cat_1",
                startDate = 1234567890,
                endDate = 1234567890
            )
        }
    }

    @Test
    fun `DeleteBudgetUseCase delegates to budgetRepository`() = runTest {
        val expected = Resource.Success(Unit)
        coEvery { budgetRepository.deleteBudget("b1") } returns expected

        val result = deleteBudgetUseCase("b1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { budgetRepository.deleteBudget("b1") }
    }

    @Test
    fun `FetchBudgetUseCase delegates to budgetRepository`() = runTest {
        val expected = Resource.Success<BudgetDomainModel?>(null)
        coEvery { budgetRepository.fetchBudget("b1") } returns expected

        val result = fetchBudgetUseCase("b1")

        assertEquals(expected, result)
        coVerify(exactly = 1) { budgetRepository.fetchBudget("b1") }
    }

    @Test
    fun `FetchBudgetsUseCase delegates to budgetRepository`() = runTest {
        val expected = Resource.Success<BudgetsDomainModel?>(null)
        coEvery { budgetRepository.fetchBudgets() } returns expected

        val result = fetchBudgetsUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { budgetRepository.fetchBudgets() }
    }

    @Test
    fun `FetchCategoriesUseCase delegates to categoryRepository`() = runTest {
        val expected = Resource.Success(emptyList<DropDownItemModel>())
        coEvery { categoryRepository.fetchAllCategoryDropDown() } returns expected

        val result = fetchCategoriesUseCase()

        assertEquals(expected, result)
        coVerify(exactly = 1) { categoryRepository.fetchAllCategoryDropDown() }
    }

    @Test
    fun `FetchPreviousBudgetsUseCase delegates to budgetRepository`() = runTest {
        val expectedFlow = flowOf(PagingData.empty<BudgetDomainModel>())
        coEvery { budgetRepository.fetchPreviousBudgets() } returns expectedFlow

        val result = fetchPreviousBudgetsUseCase()

        assertEquals(expectedFlow, result)
        coVerify(exactly = 1) { budgetRepository.fetchPreviousBudgets() }
    }

    @Test
    fun `UpdateBudgetUseCase delegates to budgetRepository`() = runTest {
        val expected = Resource.Success<BudgetDomainModel?>(null)
        coEvery {
            budgetRepository.updateBudget(
                budgetId = "b1",
                name = "Updated",
                amount = 600.0,
                categoryId = "cat1",
                startDate = 1000L,
                endDate = 2000L
            )
        } returns expected

        val result = updateBudgetUseCase("b1", "Updated", 600.0, "cat1", 1000L, 2000L)

        assertEquals(expected, result)
        coVerify(exactly = 1) {
            budgetRepository.updateBudget("b1", "Updated", 600.0, "cat1", 1000L, 2000L)
        }
    }
}
