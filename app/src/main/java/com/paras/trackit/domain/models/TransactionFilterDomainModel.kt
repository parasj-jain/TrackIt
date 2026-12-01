package com.paras.trackit.domain.models

import com.paras.trackit.core.ui.components.DropDownItemModel

data class FilterDomainModel(
    val dateFilter: DateFilterModel,
    val amountFilter: AmountFilterModel,
    val typeFilter: String? = null,
    val paymentMethodFilter: List<DropDownItemModel>,
    val categoryFilter: List<DropDownItemModel>,
    val tags: List<DropDownItemModel>
)

data class DateFilterModel(
    val from: Long? = null,
    val to: Long? = null
)

data class AmountFilterModel(
    val minAmount: Double? = null,
    val maxAmount: Double? = null
)