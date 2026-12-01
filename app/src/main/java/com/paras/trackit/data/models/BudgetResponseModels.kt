package com.paras.trackit.data.models

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.BudgetsDomainModel

data class BudgetResponseModel(
    val id: String,
    val name: String,
    val category: CategoryResponseModel?,
    val icon: String?,
    val amount: Double,
    val spent: Double,
    val remaining: Double,
    val percentUsed: Double,
    val isExceeded: Boolean,
    val startDate: Long,
    val endDate: Long
)

data class BudgetsResponseModel(
    val activeBudgets: List<BudgetResponseModel>,
    val upcomingBudgets: List<BudgetResponseModel>
)

fun BudgetResponseModel.toBudgetDomainModel(
    formatterManager: FormatterManager
): BudgetDomainModel {
    return BudgetDomainModel(
        id = this.id,
        name = this.name,
        categoryId = this.category?.id,
        categoryName = this.category?.name,
        icon = this.icon ?: this.category?.icon,
        amount = FormattedField(
            formattedValue = formatterManager.formatAmount(this.amount),
            value = this.amount
        ),
        spent = FormattedField(
            formattedValue = formatterManager.formatAmount(this.spent),
            value = this.spent
        ),
        remaining = FormattedField(
            formattedValue = formatterManager.formatAmount(this.remaining),
            value = this.remaining
        ),
        percentUsed = FormattedField(
            formattedValue = formatterManager.formatPercentage(this.percentUsed),
            value = this.percentUsed
        ),
        isExceeded = this.isExceeded,
        startDate = FormattedField(
            formattedValue = formatterManager.formatDate(this.startDate),
            value = this.startDate
        ),
        endDate = FormattedField(
            formattedValue = formatterManager.formatDate(this.endDate),
            value = this.endDate
        )
    )
}

fun BudgetsResponseModel.toBudgetsDomainModel(
    formatterManager: FormatterManager
): BudgetsDomainModel {
    return BudgetsDomainModel(
        activeBudgets = this.activeBudgets.map { it.toBudgetDomainModel(formatterManager) },
        upcomingBudgets = this.upcomingBudgets.map { it.toBudgetDomainModel(formatterManager) }
    )
}