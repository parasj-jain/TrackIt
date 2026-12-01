package com.paras.trackit.core.managers

import javax.inject.Inject

class ValidatorManager @Inject constructor() {

    fun shouldNotBlank(text: String): Boolean {
        return text.isNotBlank()
    }

    fun isValid4Digit(text: String): Boolean {
        return text.length == 4 && text.all { it.isDigit() }
    }

    fun isValid6Digit(text: String): Boolean {
        return text.length == 6 && text.all { it.isDigit() }
    }

}