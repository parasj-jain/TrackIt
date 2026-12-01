package com.paras.trackit.presentation.authentication.login

import android.content.Context
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.GoogleSignInManager
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.domain.core.ValidatorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val firebaseAuth: FirebaseAuth,
    private val validatorUseCase: ValidatorUseCase,
    private val googleSignInManager: GoogleSignInManager,
    private val sharedPref: SharedPref,
    private val launchNavigationManager: LaunchNavigationManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<LoginState, LoginIntent, LoginEffect>() {
    override fun initialState(): LoginState {
        return LoginState(
            isLoading = false,
            isPasswordShowing = false
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: LoginIntent) {
        when (intent) {
            is LoginIntent.Login -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.LOGIN_SCREEN,
                    action = "login_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "login_button"
                )
                loginUser(
                    email = currentState().email.text,
                    password = currentState().password.text
                )
            }

            is LoginIntent.LoginWithGoogle -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.LOGIN_SCREEN,
                    action = "login_with_google_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "google_login_button"
                )
                loginWithGoogle(intent.context)
            }

            is LoginIntent.TogglePasswordVisibility -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.LOGIN_SCREEN,
                    action = "toggle_password_visibility_clicked",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "password_toggle"
                )
                viewModelScope.launch(Dispatchers.IO) {
                    setState { copy(isPasswordShowing = !isPasswordShowing) }
                }
            }

            is LoginIntent.Register -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.LOGIN_SCREEN,
                    action = "register_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "register_button"
                )
                sendEffect(LoginEffect.NavigateToRegister)
            }

            is LoginIntent.ForgotPassword -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.LOGIN_SCREEN,
                    action = "forgot_password_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "forgot_password_button"
                )
                sendEffect(LoginEffect.NavigateToForgotPassword)
            }

            is LoginIntent.UpdateEmail -> {
                viewModelScope.launch(Dispatchers.IO) {
                    setState {
                        copy(
                            email = currentState().email.copy(
                                text = intent.email,
                                data = intent.email,
                                errorMessage = currentState().email.errorMessage?.takeIf { intent.email.isEmpty() }
                            )
                        )
                    }
                }
            }

            is LoginIntent.UpdatePassword -> {
                viewModelScope.launch(Dispatchers.IO) {
                    setState {
                        copy(
                            password = currentState().password.copy(
                                text = intent.password,
                                data = intent.password,
                                errorMessage = currentState().password.errorMessage?.takeIf { intent.password.isEmpty() }
                            )
                        )
                    }
                }
            }
        }
    }

    private fun loginUser(email: String, password: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val emailError = validatorUseCase.validateEmail(email)
            val passwordError = validatorUseCase.validatePassword(password)
            if (emailError != null || passwordError != null) {
                setState {
                    copy(
                        email = currentState().email.copy(
                            errorMessage = emailError
                        ),
                        password = currentState().password.copy(
                            errorMessage = passwordError
                        )
                    )
                }
                return@launch
            }
            setState {
                copy(
                    isLoading = true
                )
            }
            firebaseAuth.signInWithEmailAndPassword(
                email, password
            ).addOnCompleteListener(Dispatchers.IO.asExecutor()) { task ->
                if (task.isSuccessful) {
                    task.result?.user?.getIdToken(false)?.addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            task.result?.token?.let {
                                sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, it)
                                launchNavigationManager.setUserLoggedIn(true)
                                sendEffect(LoginEffect.NavigateTo(launchNavigationManager.getInitialScreenRoute()))
                                sendEffect(
                                    LoginEffect.ShowToast(
                                        message = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.login_successful
                                        ),
                                        toastType = ToastType.Success
                                    )
                                )
                                setState { copy(isLoading = false) }
                            } ?: run {
                                Timber.d("ID token is null")
                                sendEffect(
                                    LoginEffect.ShowToast(
                                        message = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.login_failed
                                        ),
                                        toastType = ToastType.Error
                                    )
                                )
                                setState { copy(isLoading = false) }
                            }
                        } else {
                            Timber.e(task.exception, "Failed to get ID token")
                            sendEffect(
                                LoginEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.login_failed
                                    ),
                                    toastType = ToastType.Error
                                )
                            )
                            setState { copy(isLoading = false) }
                        }
                    }
                } else {
                    Timber.d("Google Sign-In failed")
                    sendEffect(
                        LoginEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.login_failed
                            ),
                            toastType = ToastType.Error
                        )
                    )
                    setState { copy(isLoading = false) }
                }
            }
        }
    }

    private fun loginWithGoogle(context: Context) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = googleSignInManager.signIn(context)
            result.onSuccess { user ->
                launchNavigationManager.setUserLoggedIn(true)
                user?.getIdToken(false)?.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        task.result?.token?.let {
                            sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, it)
                            sendEffect(LoginEffect.NavigateTo(launchNavigationManager.getInitialScreenRoute()))
                            sendEffect(
                                LoginEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.login_successful
                                    ),
                                    toastType = ToastType.Success
                                )
                            )
                            setState { copy(isLoading = false) }
                        } ?: run {
                            sendEffect(
                                LoginEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.login_failed
                                    ),
                                    toastType = ToastType.Error
                                )
                            )
                            setState { copy(isLoading = false) }
                        }
                    } else {
                        Timber.e(task.exception, "Failed to get ID token")
                        sendEffect(
                            LoginEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.login_failed
                                ),
                                toastType = ToastType.Error
                            )
                        )
                        setState { copy(isLoading = false) }
                    }
                }
            }.onFailure { exception ->
                if (exception is GetCredentialCancellationException) {
                    Timber.d("Google Sign-In canceled by user.")
                } else {
                    Timber.e(exception, "Google Sign-In failed")
                }
                sendEffect(
                    LoginEffect.ShowToast(
                        message = FormattedField(
                            formattedValue = EMPTY,
                            value = R.string.login_failed
                        ),
                        toastType = ToastType.Error
                    )
                )
                setState { copy(isLoading = false) }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                setState {
                    copy(networkState = state)
                }
            }
        }
    }

}
