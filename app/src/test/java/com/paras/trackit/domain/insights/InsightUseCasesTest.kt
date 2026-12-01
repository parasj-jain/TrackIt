package com.paras.trackit.domain.insights

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.CashFlowGraphDomainModel
import com.paras.trackit.domain.models.InsightDomainModel
import com.paras.trackit.domain.models.InsightPeriodComparisonDomainModel
import com.paras.trackit.domain.models.SummaryDomainModel
import com.paras.trackit.domain.repositories.InsightRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class InsightUseCasesTest {

    private val insightRepository: InsightRepository = mockk()
    private lateinit var fetchInsightUseCase: FetchInsightUseCase

    @Before
    fun setUp() {
        fetchInsightUseCase = FetchInsightUseCase(insightRepository)
    }

    @Test
    fun `FetchInsightUseCase delegates to insightRepository`() = runTest {
        val dummyInsight = InsightDomainModel(
            period = "monthly",
            dateRangeText = "Jan 2026",
            summary = SummaryDomainModel(
                netCashFlow = "$500",
                totalIncome = "$1000",
                totalExpense = "$500"
            ),
            spendingTrend = emptyList(),
            cashFlow = "$500",
            cashFlowGraph = CashFlowGraphDomainModel(),
            topCategories = emptyList(),
            largestExpenses = emptyList(),
            periodComparison = InsightPeriodComparisonDomainModel(
                currentIncome = 1000.0,
                previousIncome = 900.0,
                incomeChangePercent = 10.0,
                currentExpense = 500.0,
                previousExpense = 450.0,
                expenseChangePercent = 5.0,
                currentCashFlow = 500.0,
                previousCashFlow = 450.0,
                cashFlowChangePercent = 10.0
            ),
            insights = emptyList()
        )
        val expected = Resource.Success(dummyInsight)
        coEvery { insightRepository.fetchInsightPage("monthly", 1234567890) } returns expected

        val result = fetchInsightUseCase("monthly", 1234567890)

        assertEquals(expected, result)
        coVerify(exactly = 1) { insightRepository.fetchInsightPage("monthly", 1234567890) }
    }
}
