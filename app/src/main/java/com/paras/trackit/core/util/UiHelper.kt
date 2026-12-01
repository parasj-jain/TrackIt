package com.paras.trackit.core.util

import androidx.compose.ui.graphics.Color
import com.paras.trackit.R

fun getGraphColor(index: Int) : Color {
    if (index >= 5)
        return Color.Black
    return listOf(
        Color(0xff23af92), // Initial teal-green
        Color(0xfff7b538), // Sunny Gold
        Color(0xffdb7c26), // Warm Orange
        Color(0xffd8572a), // Vibrant Red-Orange
        Color(0xffc32f27)  // Deep Warm Red
    )[index]
}

fun getCurrencySymbol(currencyCode: String): Int? {
    return when (currencyCode) {
        "USD" -> R.string.currency_usd_symbol
        "EUR" -> R.string.currency_euro_symbol
        "GBP" -> R.string.currency_gbp_symbol
        "JPY" -> R.string.currency_jpy_symbol
        "INR" -> R.string.currency_inr_symbol
        else -> null
    }
}