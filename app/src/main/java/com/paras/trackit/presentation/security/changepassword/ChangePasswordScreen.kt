package com.paras.trackit.presentation.security.changepassword

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ChangePasswordScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: ChangePasswordViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.CHANGE_PASSWORD_SCREEN,
        screenClass = AnalyticsScreenClasses.CHANGE_PASSWORD_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(ChangePasswordIntent.BackClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is ChangePasswordEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is ChangePasswordEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            ChangePasswordView(
                innerPadding = innerPadding,
                state = state,
                onBackClicked = { viewModel.sendIntent(ChangePasswordIntent.BackClicked) },
                onCurrentPasswordUpdated = {
                    viewModel.sendIntent(
                        ChangePasswordIntent.UpdateCurrentPassword(
                            it
                        )
                    )
                },
                onNewPasswordUpdated = {
                    viewModel.sendIntent(
                        ChangePasswordIntent.UpdateNewPassword(
                            it
                        )
                    )
                },
                onConfirmNewPasswordUpdated = {
                    viewModel.sendIntent(
                        ChangePasswordIntent.UpdateConfirmNewPassword(
                            it
                        )
                    )
                },
                onToggleCurrentPasswordVisibility = { viewModel.sendIntent(ChangePasswordIntent.ToggleCurrentPasswordVisibility) },
                onToggleNewPasswordVisibility = { viewModel.sendIntent(ChangePasswordIntent.ToggleNewPasswordVisibility) },
                onToggleConfirmPasswordVisibility = { viewModel.sendIntent(ChangePasswordIntent.ToggleConfirmPasswordVisibility) },
                onSubmitClicked = { viewModel.sendIntent(ChangePasswordIntent.SubmitChangePassword) }
            )
        }
    )

    LoadingDialog(isLoading = state.isLoading)
}

@Composable
private fun ChangePasswordView(
    innerPadding: PaddingValues,
    state: ChangePasswordState,
    onBackClicked: () -> Unit,
    onCurrentPasswordUpdated: (String) -> Unit,
    onNewPasswordUpdated: (String) -> Unit,
    onConfirmNewPasswordUpdated: (String) -> Unit,
    onToggleCurrentPasswordVisibility: () -> Unit,
    onToggleNewPasswordVisibility: () -> Unit,
    onToggleConfirmPasswordVisibility: () -> Unit,
    onSubmitClicked: () -> Unit
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .verticalScroll(scrollState)
            .imePadding()
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackClicked
            ),
            title = stringResource(R.string.change_password_title)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.change_password_subtitle),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Current Password
        Text(
            text = stringResource(R.string.current_password),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.currentPassword.text,
            onValueChange = onCurrentPasswordUpdated,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Password
            ),
            placeholder = stringResource(R.string.password_placeholder),
            singleLine = true,
            trailingIcon = IconModel(
                iconResId = R.drawable.ic_eye_off.takeIf { state.isCurrentPasswordShowing }
                    ?: R.drawable.ic_eye_on,
                onClick = onToggleCurrentPasswordVisibility
            ),
            visualTransformation = VisualTransformation.None.takeIf { state.isCurrentPasswordShowing }
                ?: PasswordVisualTransformation(),
            error = state.currentPassword.errorMessage?.value?.let { stringResource(it) },
            isError = state.currentPassword.errorMessage != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        // New Password
        Text(
            text = stringResource(R.string.new_password),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.newPassword.text,
            onValueChange = onNewPasswordUpdated,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Password
            ),
            placeholder = stringResource(R.string.create_password_placeholder),
            singleLine = true,
            trailingIcon = IconModel(
                iconResId = R.drawable.ic_eye_off.takeIf { state.isNewPasswordShowing }
                    ?: R.drawable.ic_eye_on,
                onClick = onToggleNewPasswordVisibility
            ),
            visualTransformation = VisualTransformation.None.takeIf { state.isNewPasswordShowing }
                ?: PasswordVisualTransformation(),
            error = state.newPassword.errorMessage?.value?.let { stringResource(it) },
            isError = state.newPassword.errorMessage != null
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Confirm New Password
        Text(
            text = stringResource(R.string.confirm_new_password),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.confirmNewPassword.text,
            onValueChange = onConfirmNewPasswordUpdated,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    focusManager.clearFocus()
                    onSubmitClicked()
                }
            ),
            placeholder = stringResource(R.string.create_password_placeholder),
            singleLine = true,
            trailingIcon = IconModel(
                iconResId = R.drawable.ic_eye_off.takeIf { state.isConfirmPasswordShowing }
                    ?: R.drawable.ic_eye_on,
                onClick = onToggleConfirmPasswordVisibility
            ),
            visualTransformation = VisualTransformation.None.takeIf { state.isConfirmPasswordShowing }
                ?: PasswordVisualTransformation(),
            error = state.confirmNewPassword.errorMessage?.value?.let { stringResource(it) },
            isError = state.confirmNewPassword.errorMessage != null
        )

        Spacer(modifier = Modifier.height(30.dp))

        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Default,
            buttonText = stringResource(R.string.update_password),
            onClick = onSubmitClicked
        )
    }
}

@Composable
@Preview
private fun ChangePasswordPreview() {
    ChangePasswordView(
        innerPadding = PaddingValues(10.dp),
        state = ChangePasswordState(),
        onBackClicked = {},
        onCurrentPasswordUpdated = {},
        onNewPasswordUpdated = {},
        onConfirmNewPasswordUpdated = {},
        onToggleCurrentPasswordVisibility = {},
        onToggleNewPasswordVisibility = {},
        onToggleConfirmPasswordVisibility = {},
        onSubmitClicked = {}
    )
}
