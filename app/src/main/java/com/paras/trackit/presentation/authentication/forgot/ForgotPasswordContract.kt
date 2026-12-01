package com.paras.trackit.presentation.authentication.forgot

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.navigation.Route

data class ForgotPasswordState(
    val isLoading: Boolean = false,
    val email: InputFieldState<String> = InputFieldState(),
    val isEmailSent: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface ForgotPasswordIntent : UiIntent {
    data class UpdateEmail(val email: String) : ForgotPasswordIntent
    object SubmitForgotPassword : ForgotPasswordIntent
    object BackToLogin : ForgotPasswordIntent
}

sealed interface ForgotPasswordEffect : UiEffect {
    object NavigateToLogin : ForgotPasswordEffect
    data class NavigateTo(val route: Route) : ForgotPasswordEffect
    class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : ForgotPasswordEffect
}
