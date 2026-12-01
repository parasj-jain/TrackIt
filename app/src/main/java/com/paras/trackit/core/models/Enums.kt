package com.paras.trackit.core.models

import com.paras.trackit.core.util.ValueConstants

sealed class TransactionType(val type: String) {
    object Expense : TransactionType(ValueConstants.VALUE_EXPENSE)
    object Income : TransactionType(ValueConstants.VALUE_INCOME)
}