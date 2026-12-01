package com.paras.trackit.domain.models

import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.data.models.TransactionAddResponseModel
import com.paras.trackit.data.models.toDropDownItemModel

data class TransactionAddPageDomainModel(
    val categories: List<DropDownItemModel>,
    val paymentMethods: List<DropDownItemModel>,
    val tags: List<DropDownItemModel>
)

fun TransactionAddResponseModel.toTransactionAddPageDomainModel() : TransactionAddPageDomainModel {
    return TransactionAddPageDomainModel(
        categories = this.categories.map { it.toDropDownItemModel() },
        paymentMethods = this.paymentMethods.map { it.toDropDownItemModel() },
        tags = this.tags.map { it.toDropDownItemModel() }
    )
}