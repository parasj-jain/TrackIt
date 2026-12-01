package com.paras.trackit.domain.core

import android.util.Patterns
import com.paras.trackit.R
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.ValidationConstants
import javax.inject.Inject

class ValidatorUseCase @Inject constructor() {

    fun validateName(name: String): FormattedField<Int?>? {
        if (name.isBlank()) {
            return FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_name_cannot_empty
            )
        } else if (name.length < ValidationConstants.MIN_NAME_LENGTH) {
            return FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_name_short
            )
        } else if (name.length > ValidationConstants.MAX_NAME_LENGTH) {
            return FormattedField(
                value = R.string.error_name_long,
                formattedValue = EMPTY
            )
        } else {
            return null
        }
    }

    fun validateEmail(email: String): FormattedField<Int?>? {
        if (email.isBlank()) {
            return FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_email_cannot_empty
            )
        } else {
            val isValid = try {
                Patterns.EMAIL_ADDRESS?.matcher(email)?.matches()
                    ?: ValidationConstants.EMAIL_REGEX.matches(email)
            } catch (e: Throwable) {
                ValidationConstants.EMAIL_REGEX.matches(email)
            }
            if (isValid.not()) {
                return FormattedField(
                    formattedValue = EMPTY,
                    value = R.string.error_email_invalid
                )
            }

            return null
        }
    }

    fun validatePassword(password: String): FormattedField<Int?>? {
        if (password.isBlank()) {
            return FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_password_cannot_empty
            )
        } else if (password.length < ValidationConstants.MIN_PASSWORD_LENGTH) {
            return FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_password_short
            )
        } else if (password.length > ValidationConstants.MAX_PASSWORD_LENGTH) {
            return FormattedField(
                value = R.string.error_password_long,
                formattedValue = EMPTY
            )
        } else {
            return null
        }
    }

    fun validateConfirmPassword(password: String, confirmPassword: String): FormattedField<Int?>? {
        return if (confirmPassword.isBlank()) {
            FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_confirm_password_cannot_empty
            )
        } else if (confirmPassword != password) {
            FormattedField(
                formattedValue = EMPTY,
                value = R.string.error_confirm_password_cannot_match
            )
        } else {
            null
        }
    }
}