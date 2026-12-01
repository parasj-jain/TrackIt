package com.paras.trackit.domain.models

data class CategoryDomainModel(
    val id: String,
    val name: String,
    val type: String,
    val description: String? = null,
    val iconUrl: String?,
    val totalAmount: String,
    val transactionCount: Int = 0,
    val isSelected: Boolean = false
)

data class CategoryOverviewDomainModel(
    val id: String,
    val name: String,
    val type: String,
    val icon: String?,
    val description: String?
)

data class CategoryTransactionGraphDomainData(
    val date: String,
    val amount: Int
)

data class CategoryDetailDomainModel(
    val overview: CategoryOverviewDomainModel,
    val graphData: List<CategoryTransactionGraphDomainData>,
    val budgets: List<BudgetDomainModel>
)