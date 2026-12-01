package com.paras.trackit.data.models

import com.paras.trackit.R
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.models.TagDomainModel

data class TagResponseModel(
    val id: String,
    val name: String,
    val transactionCount: Int? = null
)

fun TagResponseModel.toTagDomainModel() : TagDomainModel {
    return TagDomainModel(
        id = this.id,
        name = this.name,
        transactionCount = this.transactionCount
    )
}

fun TagResponseModel.toDropDownItemModel(): DropDownItemModel {
    return DropDownItemModel(
        id = this.id,
        title = this.name,
        iconPlaceholderResId = R.drawable.ic_tag,
        isSelected = false
    )
}