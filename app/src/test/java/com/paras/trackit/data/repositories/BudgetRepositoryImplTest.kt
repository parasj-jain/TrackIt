package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.CreateBudgetRequestModel
import com.paras.trackit.data.models.BudgetResponseModel
import com.paras.trackit.data.models.BudgetsResponseModel
import com.paras.trackit.data.models.CategoryResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BudgetRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var formatterManager: FormatterManager
    private lateinit var budgetRepository: BudgetRepositoryImpl

    @Before
    fun setUp() {
        BudgetRepositoryImpl.clearInstance()
        apiEndPoint = mockk()
        formatterManager = mockk(relaxed = true)
        budgetRepository = BudgetRepositoryImpl.getInstance(apiEndPoint, formatterManager)
    }

    @Test
    fun `createBudget returns Success with mapped domain model`() = runTest {
        val name = "Food"
        val amount = 500.0
        val categoryId = "cat_1"
        val startDate = 1000L
        val endDate = 2000L

        val request = CreateBudgetRequestModel(
            name = name,
            amount = amount.toString(),
            categoryId = categoryId,
            startDate = startDate,
            endDate = endDate
        )

        val responseModel = BudgetResponseModel(
            id = "budget_1",
            name = name,
            category = CategoryResponseModel(
                id = categoryId,
                name = "Food Cat",
                description = "Desc",
                type = "EXPENSE",
                icon = "food_icon"
            ),
            icon = null,
            amount = amount,
            spent = 100.0,
            remaining = 400.0,
            percentUsed = 20.0,
            isExceeded = false,
            startDate = startDate,
            endDate = endDate
        )

        val apiResponse = ApiResponse<BudgetResponseModel, Any>(
            success = true,
            message = "Success",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.createBudget(request) } returns apiResponse

        val result = budgetRepository.createBudget(name, amount, categoryId, startDate, endDate)

        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals("budget_1", data?.id)
        assertEquals("Food", data?.name)
    }

    @Test
    fun `updateBudget returns Success with updated budget model`() = runTest {
        val responseModel = BudgetResponseModel(
            id = "budget_1",
            name = "Food Updated",
            category = null,
            icon = null,
            amount = 600.0,
            spent = 100.0,
            remaining = 500.0,
            percentUsed = 16.6,
            isExceeded = false,
            startDate = 1000L,
            endDate = 2000L
        )
        val apiResponse = ApiResponse<BudgetResponseModel, Any>(
            success = true,
            message = "Updated",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.updateBudget("budget_1", any()) } returns apiResponse

        val result =
            budgetRepository.updateBudget("budget_1", "Food Updated", 600.0, null, 1000L, 2000L)

        assertTrue(result is Resource.Success)
        assertEquals("Food Updated", (result as Resource.Success).data?.name)
    }

    @Test
    fun `fetchBudgets returns Success with list of domain models`() = runTest {
        val responseModel = BudgetResponseModel(
            id = "budget_1",
            name = "Food",
            category = null,
            icon = null,
            amount = 500.0,
            spent = 100.0,
            remaining = 400.0,
            percentUsed = 20.0,
            isExceeded = false,
            startDate = 1000L,
            endDate = 2000L
        )

        val budgetsResponseModel = BudgetsResponseModel(
            activeBudgets = listOf(responseModel),
            upcomingBudgets = emptyList()
        )

        val apiResponse = ApiResponse<BudgetsResponseModel, Any>(
            success = true,
            message = "Success",
            data = budgetsResponseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchBudgets() } returns apiResponse

        val result = budgetRepository.fetchBudgets()

        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(1, data?.activeBudgets?.size)
    }

    @Test
    fun `fetchBudget returns Success with single budget model`() = runTest {
        val responseModel = BudgetResponseModel(
            id = "budget_1",
            name = "Food",
            category = null,
            icon = null,
            amount = 500.0,
            spent = 100.0,
            remaining = 400.0,
            percentUsed = 20.0,
            isExceeded = false,
            startDate = 1000L,
            endDate = 2000L
        )
        val apiResponse = ApiResponse<BudgetResponseModel, Any>(
            success = true,
            message = "Success",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchBudget("budget_1") } returns apiResponse

        val result = budgetRepository.fetchBudget("budget_1")

        assertTrue(result is Resource.Success)
        assertEquals("budget_1", (result as Resource.Success).data?.id)
    }

    @Test
    fun `fetchPreviousBudgets returns Flow of PagingData`() = runTest {
        val flow = budgetRepository.fetchPreviousBudgets()
        assertNotNull(flow)
        assertNotNull(flow.first())
    }

    @Test
    fun `deleteBudget returns Success on successful API response`() = runTest {
        val apiResponse = ApiResponse<Any, Any>(
            success = true,
            message = "Deleted",
            data = null,
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.deleteBudget("budget_1") } returns apiResponse

        val result = budgetRepository.deleteBudget("budget_1")

        assertTrue(result is Resource.Success)
    }
}
