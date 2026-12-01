package com.paras.trackit.domain.models

import com.paras.trackit.core.util.FormattedField

data class DashboardPageDomainModel(
    val expenseSummary: ExpenseSummaryDomain,
    val hotCategories: List<CategoryDomainModel>,
    val recentTransactions: List<TransactionDomainModel>,
    val budgets: List<BudgetDomainModel>,
    val monthChart: List<MonthChartDomainModel>
)

data class MonthChartDomainModel(
    val dayOfMonth: Int,
    val expense: Double,
    val income: Double
)

data class ExpenseSummaryDomain(
    val currentMonth: String,
    val totalBalance: FormattedField<Double>,
    val totalIncome: FormattedField<Double>,
    val totalExpense: FormattedField<Double>,
    val trendingInsight: String? = null
)