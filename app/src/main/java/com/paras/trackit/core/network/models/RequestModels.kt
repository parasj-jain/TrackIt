package com.paras.trackit.core.network.models

import com.paras.trackit.core.util.DefaultValues

data class CreateTransactionRequest(
    val amount: String,
    val categoryId: String,
    val type: String,
    val occurredAt: Long,
    val currency: String = DefaultValues.DEFAULT_CURRENCY,
    val paymentMethodId: String,
    val notes: String? = null,
    val merchant: String? = null,
    val tagIds: List<String> = emptyList()
)

data class CreateCategoryRequest(
    val name: String,
    val description: String,
    val type: String
)

data class CreateTagRequest(
    val name: String
)

data class CreateBudgetRequestModel(
    val name: String,
    val amount: String,
    val categoryId: String?,
    val startDate: Long,
    val endDate: Long
)