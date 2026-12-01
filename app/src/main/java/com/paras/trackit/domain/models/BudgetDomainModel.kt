package com.paras.trackit.domain.models

import com.paras.trackit.core.util.FormattedField

data class BudgetDomainModel(
    val id: String,
    val name: String,
    val categoryId: String?,
    val categoryName: String?,
    val icon: String?,
    val amount: FormattedField<Double>,
    val spent: FormattedField<Double>,
    val remaining: FormattedField<Double>,
    val percentUsed: FormattedField<Double>,
    val isExceeded: Boolean,
    val startDate: FormattedField<Long>,
    val endDate: FormattedField<Long>
)

data class BudgetsDomainModel(
    val activeBudgets: List<BudgetDomainModel>,
    val upcomingBudgets: List<BudgetDomainModel>
)