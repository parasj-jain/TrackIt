package com.paras.trackit.presentation.authentication.forgot

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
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
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.click
import com.paras.trackit.presentation.budget.create.InputFieldState
import com.paras.trackit.presentation.navigation.Route

@Composable
fun ForgotPasswordScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: ForgotPasswordViewModel = hiltViewModel()
) {
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ForgotPasswordEffect.NavigateToLogin -> {
                    navHostController.navigate(Route.Login.route) {
                        popUpTo(Route.ForgotPassword.route) {
                            inclusive = true
                        }
                    }
                }

                is ForgotPasswordEffect.NavigateTo -> {
                    navHostController.navigate(effect.route.route) {
                        popUpTo(Route.ForgotPassword.route) {
                            inclusive = true
                        }
                    }
                }

                is ForgotPasswordEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.FORGOT_PASSWORD_SCREEN,
        screenClass = AnalyticsScreenClasses.FORGOT_PASSWORD_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            ForgotPasswordView(
                innerPadding = innerPadding,
                state = state,
                onEmailUpdated = { viewModel.sendIntent(ForgotPasswordIntent.UpdateEmail(it)) },
                onSubmitClicked = { viewModel.sendIntent(ForgotPasswordIntent.SubmitForgotPassword) },
                onBackToLoginClicked = { viewModel.sendIntent(ForgotPasswordIntent.BackToLogin) }
            )
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )

    LoadingDialog(isLoading = state.isLoading)
}

@Composable
private fun ForgotPasswordView(
    innerPadding: PaddingValues,
    state: ForgotPasswordState,
    onEmailUpdated: (String) -> Unit,
    onSubmitClicked: () -> Unit,
    onBackToLoginClicked: () -> Unit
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
        Icon(
            modifier = Modifier
                .click(onClick = onBackToLoginClicked)
                .rotate(180f),
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = stringResource(R.string.back_to_login),
            tint = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(30.dp))

        if (!state.isEmailSent) {
            Text(
                text = stringResource(R.string.forgot_password_screen_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.forgot_password_screen_subtitle),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = stringResource(R.string.label_email),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            ExpenseTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.email.text,
                onValueChange = onEmailUpdated,
                keyboardOptions = KeyboardOptions.Default.copy(
                    imeAction = ImeAction.Done,
                    keyboardType = KeyboardType.Email
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        onSubmitClicked()
                    }
                ),
                placeholder = stringResource(R.string.email_placeholder),
                singleLine = true,
                error = state.email.errorMessage?.value?.let { stringResource(it) },
                isError = state.email.errorMessage != null
            )

            Spacer(modifier = Modifier.height(24.dp))

            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonType = ExpenseButtonType.Default,
                buttonText = stringResource(R.string.forgot_password_send_button),
                onClick = onSubmitClicked
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonType = ExpenseButtonType.Text,
                buttonText = stringResource(R.string.back_to_login),
                onClick = onBackToLoginClicked
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_mail),
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = stringResource(R.string.forgot_password_success_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = stringResource(
                        R.string.forgot_password_success_message,
                        state.email.text
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(30.dp))

                ExpenseButton(
                    modifier = Modifier.fillMaxWidth(),
                    buttonType = ExpenseButtonType.Outlined,
                    buttonText = stringResource(R.string.forgot_password_resend_button),
                    onClick = onSubmitClicked
                )

                Spacer(modifier = Modifier.height(12.dp))

                ExpenseButton(
                    modifier = Modifier.fillMaxWidth(),
                    buttonType = ExpenseButtonType.Default,
                    buttonText = stringResource(R.string.back_to_login),
                    onClick = onBackToLoginClicked
                )
            }
        }
    }
}

@Composable
@Preview
private fun ForgotPasswordPreview() {
    ForgotPasswordView(
        innerPadding = PaddingValues(10.dp),
        state = ForgotPasswordState(
            isLoading = false,
            email = InputFieldState(text = "john.doe@example.com"),
            isEmailSent = false
        ),
        onEmailUpdated = {},
        onSubmitClicked = {},
        onBackToLoginClicked = {}
    )
}

@Composable
@Preview
private fun ForgotPasswordSuccessPreview() {
    ForgotPasswordView(
        innerPadding = PaddingValues(10.dp),
        state = ForgotPasswordState(
            isLoading = false,
            email = InputFieldState(text = "john.doe@example.com"),
            isEmailSent = true
        ),
        onEmailUpdated = {},
        onSubmitClicked = {},
        onBackToLoginClicked = {}
    )
}
