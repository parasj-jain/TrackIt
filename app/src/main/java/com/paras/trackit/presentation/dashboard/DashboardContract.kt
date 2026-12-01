package com.paras.trackit.presentation.dashboard

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.ExpenseSummaryDomain
import com.paras.trackit.domain.models.MonthChartDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel

data class DashboardState(
    val isRefreshing: Boolean = false,
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val state: Resource<Unit>? = null,
    val errorMessage: FormattedField<Int?>? = null,
    val expenseSummaryDomain: ExpenseSummaryDomain?,
    val categories: List<CategoryDomainModel>,
    val transactions: List<TransactionDomainModel>,
    val budgets: List<BudgetDomainModel>,
    val monthChart: List<MonthChartDomainModel> = emptyList()
) : UiState

sealed class DashboardIntent : UiIntent {
    object LoadData : DashboardIntent()
    data class CategoryClicked(val categoryId: String) : DashboardIntent()
    data class TransactionClicked(val transactionId: String) : DashboardIntent()
    data class BudgetClicked(val budgetId: String) : DashboardIntent()
    object Refresh : DashboardIntent()
    object Retry : DashboardIntent()
    object TransactionSeeAllClicked : DashboardIntent()
    object CategorySeeAllClicked : DashboardIntent()
    object BudgetSeeAllClicked : DashboardIntent()
}

sealed class DashboardEffect : UiEffect {
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : DashboardEffect()
    data class NavigateToCategory(val categoryId: String) : DashboardEffect()
    data class NavigateToTransaction(val transactionId: String) : DashboardEffect()
    object NavigateToCategoryList : DashboardEffect()
    object NavigateToBudgetList : DashboardEffect()
    data class NavigateToBudget(val budgetId: String) : DashboardEffect()
    object NavigateToTransactionList : DashboardEffect()
}

val preview1 = DashboardState(
    isLoading = false,
    expenseSummaryDomain = ExpenseSummaryDomain(
        currentMonth = "May",
        totalIncome = FormattedField("$1000.00", 1000.0),
        totalBalance = FormattedField("$800.00", 800.0),
        totalExpense = FormattedField("$200.00", 200.0)
    ),
    categories = listOf(
        CategoryDomainModel(
            "1",
            "Food",
            TransactionType.Expense.type,
            "",
            null,
            "$ 0.0",
            0,
            false
        ),
        CategoryDomainModel(
            "2",
            "Travel",
            TransactionType.Expense.type,
            "",
            null,
            "$ 0.0",
            0,
            false
        ),
        CategoryDomainModel(
            "3",
            "Education",
            TransactionType.Expense.type,
            "",
            null,
            "$ 0.0",
            0,
            false
        ),
    ),
    transactions = emptyList(),
    budgets = emptyList()
)