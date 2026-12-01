package com.paras.trackit.presentation.security.changepassword

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState

data class ChangePasswordState(
    val isLoading: Boolean = false,
    val currentPassword: InputFieldState<String> = InputFieldState(),
    val newPassword: InputFieldState<String> = InputFieldState(),
    val confirmNewPassword: InputFieldState<String> = InputFieldState(),
    val isCurrentPasswordShowing: Boolean = false,
    val isNewPasswordShowing: Boolean = false,
    val isConfirmPasswordShowing: Boolean = false
) : UiState

sealed interface ChangePasswordIntent : UiIntent {
    object LoadData : ChangePasswordIntent
    object BackClicked : ChangePasswordIntent
    data class UpdateCurrentPassword(val password: String) : ChangePasswordIntent
    data class UpdateNewPassword(val password: String) : ChangePasswordIntent
    data class UpdateConfirmNewPassword(val password: String) : ChangePasswordIntent
    object ToggleCurrentPasswordVisibility : ChangePasswordIntent
    object ToggleNewPasswordVisibility : ChangePasswordIntent
    object ToggleConfirmPasswordVisibility : ChangePasswordIntent
    object SubmitChangePassword : ChangePasswordIntent
}

sealed interface ChangePasswordEffect : UiEffect {
    object NavigateBack : ChangePasswordEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : ChangePasswordEffect
}
