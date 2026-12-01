package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.data.models.BudgetSummaryResponseModel
import com.paras.trackit.data.models.CategoryDetailResponseModel
import com.paras.trackit.data.models.CategoryOverviewResponseModel
import com.paras.trackit.data.models.CategoryResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CategoryRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var formatterManager: FormatterManager
    private lateinit var categoryRepository: CategoryRepositoryImpl

    @Before
    fun setup() {
        apiEndPoint = mockk()
        formatterManager = mockk(relaxed = true)
        categoryRepository = CategoryRepositoryImpl.getInstance(
            apiEndPoint,
            formatterManager
        ) as CategoryRepositoryImpl
    }

    @Test
    fun `fetchAllCategories returns success`() = runTest {
        val mockResponse = ApiResponse<List<CategoryResponseModel>, Any>(
            success = true,
            data = listOf(
                CategoryResponseModel(
                    id = "1",
                    name = "Test",
                    description = "Desc",
                    type = "EXPENSE",
                    icon = null
                )
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchAllCategories() } returns mockResponse

        val result = categoryRepository.fetchAllCategories()
        assertTrue(result is Resource.Success)
        assertEquals(1, (result as Resource.Success).data.size)
    }

    @Test
    fun `fetchAllCategories returns error when response fails`() = runTest {
        val mockResponse = ApiResponse<List<CategoryResponseModel>, Any>(
            success = false,
            data = null,
            message = null,
            error = ErrorResponse(message = "Network Error"),
            meta = null
        )
        coEvery { apiEndPoint.fetchAllCategories() } returns mockResponse

        val result = categoryRepository.fetchAllCategories()
        assertTrue(result is Resource.Error)
    }

    @Test
    fun `fetchAllCategoryDropDown returns drop down items on success`() = runTest {
        val mockResponse = ApiResponse<List<CategoryResponseModel>, Any>(
            success = true,
            data = listOf(
                CategoryResponseModel("1", "Test", "Desc", "EXPENSE", null)
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchAllCategories() } returns mockResponse

        val result = categoryRepository.fetchAllCategoryDropDown()
        assertTrue(result is Resource.Success)
        assertEquals("1", (result as Resource.Success).data[0].id)
    }

    @Test
    fun `fetchAllCategoriesWithTransaction returns success`() = runTest {
        val mockResponse = ApiResponse<List<CategoryResponseModel>, Any>(
            success = true,
            data = listOf(
                CategoryResponseModel("1", "Test", "Desc", "EXPENSE", null)
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchAllCategoriesWithTransaction() } returns mockResponse

        val result = categoryRepository.fetchAllCategoriesWithTransaction()
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `createCategory returns success`() = runTest {
        val mockResponse = ApiResponse<CategoryResponseModel, Any>(
            success = true,
            data = CategoryResponseModel("1", "Test", "Desc", "EXPENSE", null),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.createCategory(any()) } returns mockResponse

        val result = categoryRepository.createCategory("Test", "Desc", TransactionType.Expense)
        assertTrue(result is Resource.Success)
        assertEquals("1", (result as Resource.Success).data.id)
    }

    @Test
    fun `getCategoryPageById returns category detail domain model`() = runTest {
        val overviewModel = CategoryOverviewResponseModel("1", "Test", "EXPENSE", null, "Desc")
        val detailModel = CategoryDetailResponseModel(
            overview = overviewModel,
            graphData = emptyList(),
            budgetSummary = BudgetSummaryResponseModel(emptyList())
        )
        val mockResponse = ApiResponse<CategoryDetailResponseModel, Any>(
            success = true,
            data = detailModel,
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchCategoryPageById("1") } returns mockResponse

        val result = categoryRepository.getCategoryPageById("1")
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `getCategoryById returns category domain model`() = runTest {
        val mockResponse = ApiResponse<CategoryResponseModel, Any>(
            success = true,
            data = CategoryResponseModel("1", "Test", "Desc", "EXPENSE", null),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchCategoryById("1") } returns mockResponse

        val result = categoryRepository.getCategoryById("1")
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `updateCategory returns updated category model`() = runTest {
        val mockResponse = ApiResponse<CategoryResponseModel, Any>(
            success = true,
            data = CategoryResponseModel("1", "Test Updated", "Desc", "EXPENSE", null),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.updateCategoryById("1", any()) } returns mockResponse

        val result =
            categoryRepository.updateCategory("1", "Test Updated", "Desc", TransactionType.Expense)
        assertTrue(result is Resource.Success)
        assertEquals("Test Updated", (result as Resource.Success).data.name)
    }

    @Test
    fun `deleteCategory returns success`() = runTest {
        val mockResponse = ApiResponse<Any, Any>(
            success = true,
            data = null,
            message = "Deleted",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.deleteCategoryById("1") } returns mockResponse

        val result = categoryRepository.deleteCategory("1")
        assertTrue(result is Resource.Success)
    }
}
