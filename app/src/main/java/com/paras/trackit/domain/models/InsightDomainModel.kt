package com.paras.trackit.domain.models

data class InsightDomainModel(
    val period: String,
    val dateRangeText: String,
    val summary: SummaryDomainModel,
    val spendingTrend: List<SpendingTrendGraphDomainModel>,
    val cashFlow: String,
    val cashFlowGraph: CashFlowGraphDomainModel,
    val topCategories: List<CategoryGraphDomainModel>,
    val largestExpenses: List<TransactionDomainModel>,
    val periodComparison: InsightPeriodComparisonDomainModel,
    val insights: List<String>
)

data class SummaryDomainModel(
    val netCashFlow: String,
    val totalIncome: String,
    val totalExpense: String,
    val transactionCount: Int = 0,
    val averageSpend: String? = null
)

data class SpendingTrendGraphDomainModel(
    val label: String,
    val amount: Double
)

data class CashFlowGraphDomainModel(
    val income: List<SpendingTrendGraphDomainModel> = emptyList(),
    val expense: List<SpendingTrendGraphDomainModel> = emptyList()
)

data class CategoryGraphDomainModel(
    val categoryId: String,
    val categoryName: String,
    val amount: Double,
    val percentage: Double
)

data class InsightPeriodComparisonDomainModel(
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
