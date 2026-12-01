package com.paras.trackit.presentation.authentication.login

import android.content.Context
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.navigation.Route

data class LoginState(
    val isLoading: Boolean,
    val email: InputFieldState<String> = InputFieldState(),
    val password: InputFieldState<String> = InputFieldState(),
    val isPasswordShowing: Boolean,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface LoginIntent : UiIntent {
    data class UpdateEmail(val email: String) : LoginIntent
    data class UpdatePassword(val password: String) : LoginIntent
    object Login : LoginIntent
    data class LoginWithGoogle(val context: Context) : LoginIntent
    object TogglePasswordVisibility : LoginIntent
    object Register : LoginIntent
    object ForgotPassword : LoginIntent
}

sealed interface LoginEffect : UiEffect {
    object NavigateToRegister : LoginEffect
    object NavigateToForgotPassword : LoginEffect

    data class NavigateTo(val route: Route) : LoginEffect
    class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : LoginEffect
}