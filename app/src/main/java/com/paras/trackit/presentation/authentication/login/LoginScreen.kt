package com.paras.trackit.presentation.authentication.login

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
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
fun LoginScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: LoginViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.effect.collect {
            when (it) {
                is LoginEffect.NavigateToRegister -> {
                    navHostController.navigate(Route.Register.route) {
                        popUpTo(Route.Login.route) {
                            inclusive = true
                        }
                    }
                }

                is LoginEffect.NavigateToForgotPassword -> {
                    navHostController.navigate(Route.ForgotPassword.route)
                }

                is LoginEffect.NavigateTo -> {
                    navHostController.navigate(it.route.route) {
                        popUpTo(Route.Login.route) {
                            inclusive = true
                        }
                    }
                }

                is LoginEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }
            }
        }
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    TrackScreenView(
        screenName = AnalyticsScreenNames.LOGIN_SCREEN,
        screenClass = AnalyticsScreenClasses.LOGIN_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            LoginView(
                innerPadding = innerPadding,
                state = state,
                onEmailUpdated = {
                    viewModel.sendIntent(LoginIntent.UpdateEmail(it))
                },
                onPasswordUpdated = {
                    viewModel.sendIntent(LoginIntent.UpdatePassword(it))
                },
                onLoginClicked = {
                    viewModel.sendIntent(LoginIntent.Login)
                },
                onLoginWithGoogleClicked = {
                    viewModel.sendIntent(LoginIntent.LoginWithGoogle(context))
                },
                onRegisterClicked = {
                    viewModel.sendIntent(LoginIntent.Register)
                },
                onForgotPasswordClicked = {
                    viewModel.sendIntent(LoginIntent.ForgotPassword)
                },
                onPasswordVisibilityToggleClicked = {
                    viewModel.sendIntent(LoginIntent.TogglePasswordVisibility)
                }
            )
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )

    LoadingDialog(isLoading = state.isLoading)
}

@Composable
private fun LoginView(
    innerPadding: PaddingValues,
    state: LoginState,
    onEmailUpdated: (String) -> Unit,
    onPasswordUpdated: (String) -> Unit,
    onLoginClicked: () -> Unit,
    onLoginWithGoogleClicked: () -> Unit,
    onRegisterClicked: () -> Unit,
    onForgotPasswordClicked: () -> Unit,
    onPasswordVisibilityToggleClicked: () -> Unit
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
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.login_screen_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.login_screen_subtitle),
            style = MaterialTheme.typography.titleSmall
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
            onValueChange = {
                onEmailUpdated(it)
            },
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Email
            ),
            placeholder = stringResource(R.string.email_placeholder),
            singleLine = true,
            error = state.email.errorMessage?.value?.let { stringResource(it) },
            isError = state.email.errorMessage != null
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = stringResource(R.string.label_password),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))

        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.password.text,
            onValueChange = {
                onPasswordUpdated(it)
            },
            error = state.password.errorMessage?.value?.let { stringResource(it) },
            isError = state.password.errorMessage != null,
            trailingIcon = IconModel(
                iconResId = R.drawable.ic_eye_off.takeIf { state.isPasswordShowing }
                    ?: R.drawable.ic_eye_on,
                onClick = onPasswordVisibilityToggleClicked
            ),
            placeholder = stringResource(R.string.password_placeholder),
            singleLine = true,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            keyboardActions = KeyboardActions(
                onDone = { onLoginClicked() }
            ),
            visualTransformation = VisualTransformation.None.takeIf { state.isPasswordShowing }
                ?: PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(10.dp))
        ExpenseButton(
            modifier = Modifier.align(Alignment.End),
            buttonType = ExpenseButtonType.Text,
            buttonText = stringResource(R.string.forgot_password),
            onClick = onForgotPasswordClicked
        )

        Spacer(modifier = Modifier.height(20.dp))

        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Default,
            buttonText = stringResource(R.string.login),
            onClick = {
                onLoginClicked()
            }
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.capital_or),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonText = stringResource(R.string.login_with_google),
            buttonType = ExpenseButtonType.Outlined,
            onClick = {
                onLoginWithGoogleClicked()
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        val fullText = stringResource(R.string.register_here)
        val registerKeyword = "Register here"
        val registerIndex = fullText.indexOf(registerKeyword)
        val annotatedString = if (registerIndex != -1) {
            buildAnnotatedString {
                append(fullText.substring(0, registerIndex))
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(registerKeyword)
                }
                append(fullText.substring(registerIndex + registerKeyword.length))
            }
        } else {
            AnnotatedString(fullText)
        }
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .click(onClick = onRegisterClicked),
            text = annotatedString,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
@Preview
private fun LoginPreview() {
    LoginView(
        innerPadding = PaddingValues(10.dp),
        state = LoginState(false, InputFieldState(), InputFieldState(), false),
        onEmailUpdated = {},
        onPasswordUpdated = {},
        onLoginClicked = {},
        onLoginWithGoogleClicked = {},
        onRegisterClicked = {},
        onForgotPasswordClicked = {},
        onPasswordVisibilityToggleClicked = {}
    )
}