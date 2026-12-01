package com.paras.trackit.data.models

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.domain.models.CashFlowGraphDomainModel
import com.paras.trackit.domain.models.CategoryGraphDomainModel
import com.paras.trackit.domain.models.InsightDomainModel
import com.paras.trackit.domain.models.InsightPeriodComparisonDomainModel
import com.paras.trackit.domain.models.SpendingTrendGraphDomainModel
import com.paras.trackit.domain.models.SummaryDomainModel

data class InsightPageResponseModel(
    val period: String,
    val from: Long,
    val to: Long,
    val summary: SummaryResponseModel,
    val spendingTrend: List<SpendingTrendGraphResponseModel>,
    val cashFlow: List<CashFlowGraphResponseModel>,
    val topCategories: List<CategoryGraphResponseModel>,
    val largestExpenses: List<TransactionResponseModel>,
    val periodComparison: InsightPeriodComparisonResponseModel,
    val smartInsights: List<String>
)

data class SummaryResponseModel(
    val netCashFlow: Double,
    val totalIncome: Double,
    val totalExpense: Double,
    val transactionCount: Int = 0,
    val averageSpend: Double? = null
)

data class SpendingTrendGraphResponseModel(
    val start: Long,
    val amount: Double
)

data class CashFlowGraphResponseModel(
    val start: Long,
    val income: Double,
    val expense: Double
)

data class CategoryGraphResponseModel(
    val categoryId: String,
    val categoryName: String,
    val amount: Double,
    val percentage: Double
)

data class InsightPeriodComparisonResponseModel(
    val currentIncome: Double,
    val previousIncome: Double,
    val incomeChangePercent: Double,
    val currentExpense: Double,
    val previousExpense: Double,
    val expenseChangePercent: Double,
    val currentCashFlow: Double,
    val previousCashFlow: Double,
    val cashFlowChangePercent: Double
)

fun InsightPageResponseModel.toInsightDomainModel(
    formatterManager: FormatterManager
): InsightDomainModel {
    val incomeCashFlow = cashFlow.map {
        SpendingTrendGraphDomainModel(
            label = formatterManager.formatDate(it.start),
            amount = it.income
        )
    }
    val expenseCashFlow: List<SpendingTrendGraphDomainModel> = cashFlow.map {
        SpendingTrendGraphDomainModel(
            label = formatterManager.formatDate(it.start),
            amount = it.expense
        )
    }
    return InsightDomainModel(
        period = period,
        dateRangeText = formatterManager.formatDateRange(from, to),
        summary = SummaryDomainModel(
            netCashFlow = formatterManager.formatAmount(summary.netCashFlow),
            totalIncome = formatterManager.formatAmount(summary.totalIncome),
            totalExpense = formatterManager.formatAmount(summary.totalExpense),
            transactionCount = summary.transactionCount,
            averageSpend = summary.averageSpend?.let { formatterManager.formatAmount(it) }
        ),
        spendingTrend = spendingTrend.map {
            SpendingTrendGraphDomainModel(
                label = formatterManager.formatDate(it.start),
                amount = it.amount
            )
        },
        cashFlow = formatterManager.formatAmount(summary.netCashFlow),
        cashFlowGraph = CashFlowGraphDomainModel(
            income = incomeCashFlow,
            expense = expenseCashFlow
        ),
        topCategories = topCategories.map {
            CategoryGraphDomainModel(
                categoryId = it.categoryId,
                categoryName = it.categoryName,
                amount = it.amount,
                percentage = it.percentage
            )
        },
        largestExpenses = largestExpenses.map { it.toTransactionDomainModel(formatterManager) },
        periodComparison = InsightPeriodComparisonDomainModel(
            currentIncome = periodComparison.currentIncome,
            previousIncome = periodComparison.previousIncome,
            incomeChangePercent = periodComparison.incomeChangePercent,
            currentExpense = periodComparison.currentExpense,
            previousExpense = periodComparison.previousExpense,
            expenseChangePercent = periodComparison.expenseChangePercent,
            currentCashFlow = periodComparison.currentCashFlow,
            previousCashFlow = periodComparison.previousCashFlow,
            cashFlowChangePercent = periodComparison.cashFlowChangePercent
        ),
        insights = smartInsights
    )
}

