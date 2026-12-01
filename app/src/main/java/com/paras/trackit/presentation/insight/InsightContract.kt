package com.paras.trackit.presentation.insight

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.InsightPeriod
import com.paras.trackit.domain.models.CashFlowGraphDomainModel
import com.paras.trackit.domain.models.CategoryGraphDomainModel
import com.paras.trackit.domain.models.SpendingTrendGraphDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel

data class TotalExpenseChart(
    val totalExpense: String,
    val totalExpenseGraph: List<SpendingTrendGraphDomainModel>,
    val expenseChangePercent: Double
)

data class CashFlowChart(
    val cashFlow: String,
    val cashFlowGraph: CashFlowGraphDomainModel,
    val cashFlowChangePercent: Double
)

data class InsightState(
    val isLoading: Boolean = false,
    val isError: Boolean = false,
    val isNextButtonDisabled: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val selectedPeriod: InsightPeriod = InsightPeriod.Monthly,
    val rangeText: String = "",
    val totalExpenseChart: TotalExpenseChart? = null,
    val cashFlowChart: CashFlowChart? = null,
    val topCategories: List<CategoryGraphDomainModel> = emptyList(),
    val top5Expense: List<TransactionDomainModel> = emptyList(),
    val insights: List<String> = emptyList()
) : UiState

sealed interface InsightIntent : UiIntent {
    object LoadData : InsightIntent
    data class PeriodSelected(val period: InsightPeriod) : InsightIntent
    object PrevPeriodClicked : InsightIntent
    object NextPeriodClicked : InsightIntent
    data class TransactionClicked(val transactionId: String) : InsightIntent
}

sealed interface InsightEffect : UiEffect {
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : InsightEffect
    data class NavigateTransactionDetail(val transactionId: String) : InsightEffect
}