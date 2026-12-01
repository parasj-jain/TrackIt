package com.paras.trackit.core.models

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class IconModel(
    val iconResId: Int? = null,
    val contentDescription: String? = null,
    val imageVector: ImageVector? = null,
    val tint: Color? = null,
    val onClick: (() -> Unit)? = null,
    val isClearIcon: Boolean = false
)