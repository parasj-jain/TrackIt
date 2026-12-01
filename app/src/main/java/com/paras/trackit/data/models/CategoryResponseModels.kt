package com.paras.trackit.data.models

import com.paras.trackit.R
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.CategoryOverviewDomainModel
import com.paras.trackit.domain.models.CategoryTransactionGraphDomainData

data class CategoryResponseModel(
    val id: String,
    val name: String,
    val description: String,
    val type: String,
    val icon: String?,
    val totalAmount: Double = 0.0,
    val transactionCount: Int = 0,
    val isSelected: Boolean = false
)

fun CategoryResponseModel.toCategoryDomainModel(
    formatterManager: FormatterManager
): CategoryDomainModel {
    return CategoryDomainModel(
        id = this.id,
        name = this.name,
        iconUrl = this.icon,
        type = this.type,
        description = this.description,
        totalAmount = formatterManager.formatAmount(this.totalAmount),
        transactionCount = this.transactionCount,
        isSelected = this.isSelected
    )
}

fun CategoryResponseModel.toDropDownItemModel() : DropDownItemModel {
    return DropDownItemModel(
        id = this.id,
        title = this.name,
        icon = this.icon,
        type = this.type,
        iconPlaceholderResId = R.drawable.ic_category,
        isSelected = false
    )
}

data class CreateCategoryPageResponseModel(
    val categories: List<CategoryResponseModel>
)

data class CategoryOverviewResponseModel(
    val id: String,
    val name: String,
    val type: String,
    val icon: String?,
    val description: String?
)

fun CategoryOverviewResponseModel.toCategoryOverviewDomainModel() : CategoryOverviewDomainModel {
    return CategoryOverviewDomainModel(
        id = this.id,
        name = this.name,
        icon = this.icon,
        type = this.type,
        description = this.description
    )
}

data class CategoryTransactionGraphData(
    val start: Long,
    val transactionAmount: Int
)

fun CategoryTransactionGraphData.toCategoryTransactionGraphDomainData(
    formatterManager: FormatterManager
): CategoryTransactionGraphDomainData {
    return CategoryTransactionGraphDomainData(
        date = formatterManager.formatMonthWithYear(this.start, shortName = true),
        amount = this.transactionAmount
    )
}

data class CategoryDetailResponseModel(
    val overview: CategoryOverviewResponseModel,
    val graphData: List<CategoryTransactionGraphData>,
    val budgetSummary: BudgetSummaryResponseModel
)

fun CategoryDetailResponseModel.toCategoryDetailDomainModel(
    formatterManager: FormatterManager
): CategoryDetailDomainModel {
    return CategoryDetailDomainModel(
        overview = this.overview.toCategoryOverviewDomainModel(),
        graphData = this.graphData.map { it.toCategoryTransactionGraphDomainData(formatterManager) },
        budgets = this.budgetSummary.activeBudgets.map { it.toBudgetDomainModel(formatterManager) }
    )
}