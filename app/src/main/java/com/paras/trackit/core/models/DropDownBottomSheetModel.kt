package com.paras.trackit.core.models

import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.FormattedField

data class DropDownBottomSheetModel(
    val isShowing: Boolean = false,
    val leftIcon: IconModel? = null,
    val title: FormattedField<Int>,
    val subtitle: String? = null,
    val rightIcon: IconModel? = null,
    val items: List<DropDownItemModel> = emptyList(),
    val hasSearchQuery: Boolean = false
)
