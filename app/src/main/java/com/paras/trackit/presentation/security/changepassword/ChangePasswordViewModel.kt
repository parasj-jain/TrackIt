package com.paras.trackit.presentation.security.changepassword

import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.core.ValidatorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.asExecutor
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val firebaseAuth: FirebaseAuth,
    private val validatorUseCase: ValidatorUseCase
) : BaseViewModel<ChangePasswordState, ChangePasswordIntent, ChangePasswordEffect>() {

    override fun initialState(): ChangePasswordState = ChangePasswordState()

    override suspend fun handleIntent(intent: ChangePasswordIntent) {
        when (intent) {
            is ChangePasswordIntent.LoadData -> {}

            is ChangePasswordIntent.BackClicked -> {
                sendEffect(ChangePasswordEffect.NavigateBack)
            }

            is ChangePasswordIntent.UpdateCurrentPassword -> {
                setState {
                    copy(
                        currentPassword = currentPassword.copy(
                            text = intent.password,
                            data = intent.password,
                            errorMessage = null
                        )
                    )
                }
            }

            is ChangePasswordIntent.UpdateNewPassword -> {
                setState {
                    copy(
                        newPassword = newPassword.copy(
                            text = intent.password,
                            data = intent.password,
                            errorMessage = null
                        )
                    )
                }
            }

            is ChangePasswordIntent.UpdateConfirmNewPassword -> {
                setState {
                    copy(
                        confirmNewPassword = confirmNewPassword.copy(
                            text = intent.password,
                            data = intent.password,
                            errorMessage = null
                        )
                    )
                }
            }

            is ChangePasswordIntent.ToggleCurrentPasswordVisibility -> {
                setState { copy(isCurrentPasswordShowing = !isCurrentPasswordShowing) }
            }

            is ChangePasswordIntent.ToggleNewPasswordVisibility -> {
                setState { copy(isNewPasswordShowing = !isNewPasswordShowing) }
            }

            is ChangePasswordIntent.ToggleConfirmPasswordVisibility -> {
                setState { copy(isConfirmPasswordShowing = !isConfirmPasswordShowing) }
            }

            is ChangePasswordIntent.SubmitChangePassword -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.CHANGE_PASSWORD_SCREEN,
                    action = "change_password_submitted",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "submit_change_password_button"
                )
                changePassword()
            }
        }
    }

    private fun changePassword() {
        val currentState = currentState()
        val currentPass = currentState.currentPassword.text
        val newPass = currentState.newPassword.text
        val confirmPass = currentState.confirmNewPassword.text

        if (currentPass.isBlank() || newPass.isBlank() || confirmPass.isBlank()) {
            sendEffect(
                ChangePasswordEffect.ShowToast(
                    message = FormattedField(EMPTY, R.string.enter_all_fields),
                    toastType = ToastType.Warning
                )
            )
            return
        }

        val newPasswordError = validatorUseCase.validatePassword(newPass)
        val confirmPasswordError = validatorUseCase.validateConfirmPassword(newPass, confirmPass)

        if (newPasswordError != null || confirmPasswordError != null) {
            setState {
                copy(
                    newPassword = newPassword.copy(errorMessage = newPasswordError),
                    confirmNewPassword = confirmNewPassword.copy(errorMessage = confirmPasswordError)
                )
            }
            return
        }

        val user = firebaseAuth.currentUser
        val email = user?.email

        if (user == null || email.isNullOrBlank()) {
            sendEffect(
                ChangePasswordEffect.ShowToast(
                    message = FormattedField("User not logged in or email not found", null),
                    toastType = ToastType.Error
                )
            )
            return
        }

        setState { copy(isLoading = true) }

        viewModelScope.launch(Dispatchers.IO) {
            val credential = EmailAuthProvider.getCredential(email, currentPass)
            user.reauthenticate(credential)
                .addOnCompleteListener(Dispatchers.IO.asExecutor()) { reauthTask ->
                    if (reauthTask.isSuccessful) {
                        user.updatePassword(newPass)
                            .addOnCompleteListener(Dispatchers.IO.asExecutor()) { updateTask ->
                                if (updateTask.isSuccessful) {
                                    Timber.d("Password updated successfully")
                                    setState { copy(isLoading = false) }
                                    sendEffect(
                                        ChangePasswordEffect.ShowToast(
                                            message = FormattedField(
                                                EMPTY,
                                                R.string.password_updated_success
                                            ),
                                            toastType = ToastType.Success
                                        )
                                    )
                                    sendEffect(ChangePasswordEffect.NavigateBack)
                                } else {
                                    Timber.e(updateTask.exception, "Failed to update password")
                                    setState { copy(isLoading = false) }
                                    val errorMsg = updateTask.exception?.localizedMessage
                                    sendEffect(
                                        ChangePasswordEffect.ShowToast(
                                            message = FormattedField(
                                                errorMsg ?: EMPTY,
                                                R.string.password_updated_failed
                                            ),
                                            toastType = ToastType.Error
                                        )
                                    )
                                }
                            }
                    } else {
                        Timber.e(reauthTask.exception, "Re-authentication failed")
                        setState { copy(isLoading = false) }
                        val errorMsg = reauthTask.exception?.localizedMessage
                            ?: "Re-authentication failed. Please check your current password."
                        sendEffect(
                            ChangePasswordEffect.ShowToast(
                                message = FormattedField(errorMsg, null),
                                toastType = ToastType.Error
                            )
                        )
                    }
                }
        }
    }
}
