package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.data.models.BudgetSummaryResponseModel
import com.paras.trackit.data.models.CreateCategoryPageResponseModel
import com.paras.trackit.data.models.DashboardPageResponseModel
import com.paras.trackit.data.models.ExpenseSummaryResponseModel
import com.paras.trackit.data.models.TransactionAddResponseModel
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class PageRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var formatterManager: FormatterManager
    private lateinit var pageRepository: PageRepositoryImpl

    @Before
    fun setup() {
        apiEndPoint = mockk()
        formatterManager = mockk(relaxed = true)
        pageRepository =
            PageRepositoryImpl.getInstance(apiEndPoint, formatterManager) as PageRepositoryImpl
    }

    @Test
    fun `fetchDashboardPage returns success`() = runTest {
        val mockResponse = ApiResponse<DashboardPageResponseModel, Any>(
            success = true,
            data = DashboardPageResponseModel(
                expenseSummary = ExpenseSummaryResponseModel(
                    start = 0,
                    end = 0,
                    totalBalance = 0.0,
                    totalIncome = 0.0,
                    totalExpense = 0.0
                ),
                hotCategories = emptyList(),
                monthChart = emptyList(),
                recentTransactions = emptyList(),
                budgetSummary = BudgetSummaryResponseModel(activeBudgets = emptyList())
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchDashboardPageData() } returns mockResponse

        val result = pageRepository.fetchDashboardPage()
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `fetchTransactionAddPage returns success`() = runTest {
        val mockResponse = ApiResponse<TransactionAddResponseModel, Any>(
            success = true,
            data = TransactionAddResponseModel(
                categories = emptyList(),
                paymentMethods = emptyList(),
                tags = emptyList()
            ),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchTransactionAddPageData() } returns mockResponse

        val result = pageRepository.fetchTransactionAddPage()
        assertTrue(result is Resource.Success)
    }

    @Test
    fun `fetchCreateCategoryPage returns success`() = runTest {
        val mockResponse = ApiResponse<CreateCategoryPageResponseModel, Any>(
            success = true,
            data = CreateCategoryPageResponseModel(categories = emptyList()),
            message = "Success",
            error = null,
            meta = null
        )
        coEvery { apiEndPoint.fetchCategoryCreatePageData() } returns mockResponse

        val result = pageRepository.fetchCreateCategoryPage()
        assertTrue(result is Resource.Success)
    }
}
