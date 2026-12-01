package com.paras.trackit.core.util

data class FormattedField<T>(
    val formattedValue: String = EMPTY,
    val value: T
)