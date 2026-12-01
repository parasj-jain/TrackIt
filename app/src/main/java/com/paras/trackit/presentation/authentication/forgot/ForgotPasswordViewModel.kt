package com.paras.trackit.presentation.authentication.forgot

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.core.ValidatorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val firebaseAuth: FirebaseAuth,
    private val validatorUseCase: ValidatorUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<ForgotPasswordState, ForgotPasswordIntent, ForgotPasswordEffect>() {

    override fun initialState(): ForgotPasswordState = ForgotPasswordState()

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.UpdateEmail -> {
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

            is ForgotPasswordIntent.SubmitForgotPassword -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.FORGOT_PASSWORD_SCREEN,
                    action = "send_reset_link_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "send_reset_link_button"
                )
                submitForgotPassword()
            }

            is ForgotPasswordIntent.BackToLogin -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.FORGOT_PASSWORD_SCREEN,
                    action = "back_to_login_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "back_to_login_button"
                )
                sendEffect(ForgotPasswordEffect.NavigateToLogin)
            }
        }
    }

    private fun submitForgotPassword() {
        val email = currentState().email.text.trim()
        viewModelScope.launch(Dispatchers.IO) {
            val emailError = validatorUseCase.validateEmail(email)
            if (emailError != null) {
                setState {
                    copy(
                        email = currentState().email.copy(
                            isError = true,
                            errorMessage = emailError
                        )
                    )
                }
                return@launch
            }

            setState { copy(isLoading = true) }

            firebaseAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(Dispatchers.IO.asExecutor()) { task ->
                    if (task.isSuccessful) {
                        Timber.d("Password reset email sent to $email")
                        setState {
                            copy(
                                isLoading = false,
                                isEmailSent = true
                            )
                        }
                        sendEffect(
                            ForgotPasswordEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.forgot_password_email_sent_toast
                                ),
                                toastType = ToastType.Success
                            )
                        )
                    } else {
                        Timber.e(task.exception, "Failed to send password reset email")
                        setState { copy(isLoading = false) }
                        sendEffect(
                            ForgotPasswordEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.forgot_password_failed_toast
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    }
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
