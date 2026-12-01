package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.ApiResponse
import com.paras.trackit.data.models.InsightPageResponseModel
import com.paras.trackit.data.models.InsightPeriodComparisonResponseModel
import com.paras.trackit.data.models.SummaryResponseModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class InsightRepositoryImplTest {

    private lateinit var apiEndPoint: ApiEndPoint
    private lateinit var formatterManager: FormatterManager
    private lateinit var insightRepository: com.paras.trackit.domain.repositories.InsightRepository

    @Before
    fun setUp() {
        apiEndPoint = mockk()
        formatterManager = mockk()
        insightRepository = InsightRepositoryImpl.getInstance(apiEndPoint, formatterManager)
    }

    @Test
    fun `fetchInsightPage should return Success with domain model on success`() = runTest {
        // Arrange
        val period = "monthly"
        val date = 1000L

        val summary = SummaryResponseModel(
            netCashFlow = 100.0,
            totalIncome = 500.0,
            totalExpense = 400.0,
            transactionCount = 10,
            averageSpend = 40.0
        )
        val periodComparison = InsightPeriodComparisonResponseModel(
            currentIncome = 500.0,
            previousIncome = 400.0,
            incomeChangePercent = 25.0,
            currentExpense = 400.0,
            previousExpense = 300.0,
            expenseChangePercent = 33.3,
            currentCashFlow = 100.0,
            previousCashFlow = 100.0,
            cashFlowChangePercent = 0.0
        )
        val responseModel = InsightPageResponseModel(
            period = period,
            from = 1000L,
            to = 2000L,
            summary = summary,
            spendingTrend = emptyList(),
            cashFlow = emptyList(),
            topCategories = emptyList(),
            largestExpenses = emptyList(),
            periodComparison = periodComparison,
            smartInsights = listOf("Insight 1")
        )

        val apiResponse = ApiResponse<InsightPageResponseModel, Any>(
            success = true,
            message = "Success",
            data = responseModel,
            error = null,
            meta = null
        )

        coEvery { apiEndPoint.fetchInsightPage(period, date) } returns apiResponse
        every { formatterManager.formatAmount(any()) } answers { "formatted_amount" }
        every { formatterManager.formatDateRange(any(), any()) } answers { "formatted_date_range" }
        every { formatterManager.formatPercentage(any()) } answers { "formatted_percentage" }
        every { formatterManager.formatDate(any()) } answers { "formatted_date" }

        // Act
        val result = insightRepository.fetchInsightPage(period, date)

        // Assert
        assertTrue(result is Resource.Success)
        val data = (result as Resource.Success).data
        assertEquals(period, data.period)
        assertEquals("formatted_date_range", data.dateRangeText)
        assertEquals(1, data.insights.size)
        assertEquals("Insight 1", data.insights[0])
    }
}
