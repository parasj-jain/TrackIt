package com.paras.trackit.domain.models

import com.paras.trackit.R
import com.paras.trackit.core.ui.components.DropDownItemModel

data class TagDomainModel(
    val id: String,
    val name: String,
    val transactionCount: Int? = null
)

fun TagDomainModel.toDropDownItem(): DropDownItemModel {
    return DropDownItemModel(
        id = this.id,
        title = this.name,
        iconPlaceholderResId = R.drawable.ic_tag,
        isSelected = false
    )
}
