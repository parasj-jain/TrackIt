package com.paras.trackit.domain.models

import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.FormattedField

data class TransactionDomainModel(
    val id: String,
    val amount: FormattedField<Double>,
    val category: CategoryDomainModel,
    val type: String,
    val date: FormattedField<Long>,
    val header: FormattedField<Long>? = null,
    val time: String,
    val merchant: String,
    val icon: String?,
    val notes: String?,
    val attachments: List<String>?,
    val tags: List<DropDownItemModel>,
    val currency: String?,
    val paymentMethod: PaymentMethodDomainModel,
    val toastMessage: String
)