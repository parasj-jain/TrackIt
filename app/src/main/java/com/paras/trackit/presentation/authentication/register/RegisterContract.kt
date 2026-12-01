package com.paras.trackit.presentation.authentication.register

import android.content.Context
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.navigation.Route

data class RegisterState(
    val isLoading: Boolean = false,
    val name: InputFieldState<String> = InputFieldState(),
    val email: InputFieldState<String> = InputFieldState(),
    val password: InputFieldState<String> = InputFieldState(),
    val isPasswordShowing: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface RegisterIntent : UiIntent {
    data class UpdateName(val name: String) : RegisterIntent
    data class UpdateEmail(val email: String) : RegisterIntent
    data class UpdatePassword(val password: String) : RegisterIntent
    object Login : RegisterIntent
    data class LoginWithGoogle(val context: Context) : RegisterIntent
    object TogglePasswordVisibility : RegisterIntent
    object Register : RegisterIntent
    object CloseButtonClicked : RegisterIntent
}

sealed interface RegisterEffect : UiEffect {
    object NavigateToLogin : RegisterEffect
    data class NavigateTo(val route: Route) : RegisterEffect
    class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : RegisterEffect
}