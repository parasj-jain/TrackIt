package com.paras.trackit.data.models

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.models.ExpenseSummaryDomain
import com.paras.trackit.domain.models.MonthChartDomainModel

data class DashboardPageResponseModel(
    val expenseSummary: ExpenseSummaryResponseModel,
    val hotCategories: List<CategoryResponseModel>,
    val monthChart: List<MonthChartModel>,
    val recentTransactions: List<TransactionResponseModel>,
    val budgetSummary: BudgetSummaryResponseModel
)

data class MonthChartModel(
    val dayOfMonth: Int,
    val expense: Double,
    val income: Double
)

data class ExpenseSummaryResponseModel(
    val start: Long,
    val end: Long,
    val totalBalance: Double,
    val totalIncome: Double,
    val totalExpense: Double
)

data class BudgetSummaryResponseModel(
    val activeBudgets: List<BudgetResponseModel>
)

fun MonthChartModel.toMonthChartDomainModel(): MonthChartDomainModel {
    return MonthChartDomainModel(
        dayOfMonth = this.dayOfMonth,
        expense = this.expense,
        income = this.income
    )
}
fun ExpenseSummaryResponseModel.toExpenseSummaryDomain(
    formatterManager: FormatterManager
): ExpenseSummaryDomain {
    return ExpenseSummaryDomain(
        currentMonth = formatterManager.formatMonthWithYear(this.start),
        totalExpense = FormattedField(
            formattedValue = formatterManager.formatAmount(this.totalExpense),
            value = this.totalExpense
        ),
        totalIncome = FormattedField(
            formattedValue = formatterManager.formatAmount(this.totalIncome),
            value = this.totalIncome
        ),
        totalBalance = FormattedField(
            formattedValue = formatterManager.formatAmount(this.totalBalance),
            value = this.totalBalance
        )
    )
}

fun DashboardPageResponseModel.toDashboardPageDomainModel(
    formatterManager: FormatterManager
): DashboardPageDomainModel {
    return DashboardPageDomainModel(
        expenseSummary = this.expenseSummary.toExpenseSummaryDomain(formatterManager),
        hotCategories = this.hotCategories.map { it.toCategoryDomainModel(formatterManager) },
        recentTransactions = this.recentTransactions.map {
            it.toTransactionDomainModel(
                formatterManager
            )
        },
        budgets = this.budgetSummary.activeBudgets.map { it.toBudgetDomainModel(formatterManager) },
        monthChart = this.monthChart.map { it.toMonthChartDomainModel() }
    )
}