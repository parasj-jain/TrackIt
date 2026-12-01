package com.paras.trackit.presentation.authentication.register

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
class RegisterViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val firebaseAuth: FirebaseAuth,
    private val validatorUseCase: ValidatorUseCase,
    private val googleSignInManager: GoogleSignInManager,
    private val sharedPref: SharedPref,
    private val launchNavigationManager: LaunchNavigationManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<RegisterState, RegisterIntent, RegisterEffect>() {

    override suspend fun handleIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.UpdateName -> {
                setState {
                    copy(
                        name = currentState().name.copy(
                            text = intent.name,
                            data = intent.name,
                            errorMessage = currentState().name.errorMessage?.takeIf { intent.name.isEmpty() }
                        )
                    )
                }
            }

            is RegisterIntent.UpdateEmail -> {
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

            is RegisterIntent.UpdatePassword -> {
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

            is RegisterIntent.Register -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.REGISTER_SCREEN,
                    action = "register_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "register_button"
                )
                register()
            }

            is RegisterIntent.LoginWithGoogle -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.REGISTER_SCREEN,
                    action = "register_with_google_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "google_register_button"
                )
                registerWithGoogle(intent.context)
            }

            is RegisterIntent.TogglePasswordVisibility -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.REGISTER_SCREEN,
                    action = "toggle_password_visibility_clicked",
                    componentType = AnalyticsComponentType.ICON_BUTTON,
                    componentName = "password_toggle"
                )
                setState { copy(isPasswordShowing = !isPasswordShowing) }
            }

            is RegisterIntent.Login -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.REGISTER_SCREEN,
                    action = "login_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "login_button"
                )
                sendEffect(RegisterEffect.NavigateToLogin)
            }

            is RegisterIntent.CloseButtonClicked -> {
                sendEffect(RegisterEffect.NavigateToLogin)
            }
        }
    }

    override fun initialState(): RegisterState {
        return RegisterState()
    }

    init {
        observeNetworkState()
    }

    private fun register() {
        viewModelScope.launch(Dispatchers.IO) {
            val nameError = validatorUseCase.validateName(currentState().name.text)
            val emailError = validatorUseCase.validateEmail(currentState().email.text)
            val passwordError = validatorUseCase.validatePassword(currentState().password.text)
            if (nameError != null || emailError != null || passwordError != null) {
                setState {
                    copy(
                        name = currentState().name.copy(
                            isError = nameError != null,
                            errorMessage = nameError
                        ),
                        email = currentState().email.copy(
                            isError = emailError != null,
                            errorMessage = emailError
                        ),
                        password = currentState().password.copy(
                            isError = passwordError != null,
                            errorMessage = passwordError
                        )
                    )
                }
                return@launch
            }
            setState { copy(isLoading = true) }
            firebaseAuth.createUserWithEmailAndPassword(
                currentState().email.text,
                currentState().password.text
            )
                .addOnCompleteListener(Dispatchers.IO.asExecutor()) { task ->
                    if (task.isSuccessful) {
                        task.result?.user?.getIdToken(false)?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                task.result?.token?.let {
                                    launchNavigationManager.setUserLoggedIn(true)
                                    sharedPref.putString(
                                        SharedPrefConstants.KEY_ACCESS_TOKEN,
                                        it
                                    )
                                    sendEffect(RegisterEffect.NavigateTo(launchNavigationManager.getInitialScreenRoute()))
                                    sendEffect(
                                        RegisterEffect.ShowToast(
                                            message = FormattedField(
                                                formattedValue = EMPTY,
                                                value = R.string.register_successful
                                            ),
                                            toastType = ToastType.Success
                                        )
                                    )
                                    setState { copy(isLoading = false) }
                                } ?: run {
                                    Timber.e("Failed to get ID token")
                                    sendEffect(
                                        RegisterEffect.ShowToast(
                                            message = FormattedField(
                                                formattedValue = EMPTY,
                                                value = R.string.register_failed
                                            ),
                                            toastType = ToastType.Error
                                        )
                                    )
                                    setState { copy(isLoading = false) }
                                }
                            } else {
                                Timber.e(task.exception, "Failed to get ID token")
                                sendEffect(
                                    RegisterEffect.ShowToast(
                                        message = FormattedField(
                                            formattedValue = EMPTY,
                                            value = R.string.register_failed
                                        ),
                                        toastType = ToastType.Error
                                    )
                                )
                                setState { copy(isLoading = false) }
                            }
                        } ?: run {
                            sendEffect(
                                RegisterEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.register_failed
                                    ),
                                    toastType = ToastType.Error
                                )
                            )
                            setState { copy(isLoading = false) }
                        }
                    } else {
                        sendEffect(
                            RegisterEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.register_failed
                                ),
                                toastType = ToastType.Error
                            )
                        )
                        setState { copy(isLoading = false) }
                    }
                }
        }
    }

    private fun registerWithGoogle(context: Context) {
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = googleSignInManager.signIn(context)
            result.onSuccess { user ->
                user?.getIdToken(false)?.addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        task.result?.token?.let {
                            launchNavigationManager.setUserLoggedIn(true)
                            sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, it)
                            sendEffect(RegisterEffect.NavigateTo(launchNavigationManager.getInitialScreenRoute()))
                            sendEffect(
                                RegisterEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.register_successful
                                    ),
                                    toastType = ToastType.Success
                                )
                            )
                            Timber.d("Google Sign-In Access Token: $it")
                            setState { copy(isLoading = false) }
                        } ?: run {
                            Timber.e(task.exception, "Failed to get ID token")
                            sendEffect(
                                RegisterEffect.ShowToast(
                                    message = FormattedField(
                                        formattedValue = EMPTY,
                                        value = R.string.register_failed
                                    ),
                                    toastType = ToastType.Error
                                )
                            )
                            setState { copy(isLoading = false) }
                        }
                    } else {
                        Timber.e(task.exception, "Failed to get ID token")
                        sendEffect(
                            RegisterEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.register_failed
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
                    sendEffect(
                        RegisterEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.register_failed
                            ),
                            toastType = ToastType.Error
                        )
                    )
                }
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
