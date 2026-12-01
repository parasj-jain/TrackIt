package com.paras.trackit.presentation.authentication.register

import androidx.activity.compose.BackHandler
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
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
fun RegisterScreen(
    navHostController: NavHostController? = null,
    innerPadding: PaddingValues,
    viewModel: RegisterViewModel = hiltViewModel()
) {

    LaunchedEffect(Unit) {
        viewModel.effect.collect {
            when (it) {
                is RegisterEffect.NavigateToLogin -> {
                    navHostController?.navigate(Route.Login.route) {
                        popUpTo(Route.Register.route) {
                            inclusive = true
                        }
                    }
                }

                is RegisterEffect.NavigateTo -> {
                    navHostController?.navigate(it.route.route) {
                        popUpTo(Route.Register.route) {
                            inclusive = true
                        }
                    }
                }

                is RegisterEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }
            }
        }
    }

    BackHandler(true) {
        viewModel.sendIntent(RegisterIntent.Login)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    TrackScreenView(
        screenName = AnalyticsScreenNames.REGISTER_SCREEN,
        screenClass = AnalyticsScreenClasses.REGISTER_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            RegisterView(
                innerPadding = innerPadding,
                state = state,
                onNameUpdated = {
                    viewModel.sendIntent(RegisterIntent.UpdateName(it))
                },
                onEmailUpdated = {
                    viewModel.sendIntent(RegisterIntent.UpdateEmail(it))
                },
                onPasswordUpdated = {
                    viewModel.sendIntent(RegisterIntent.UpdatePassword(it))
                },
                onRegisterClicked = {
                    viewModel.sendIntent(RegisterIntent.Register)
                },
                onRegisterWithGoogleClicked = {
                    viewModel.sendIntent(RegisterIntent.LoginWithGoogle(context))
                },
                onLoginClicked = {
                    viewModel.sendIntent(RegisterIntent.Login)
                },
                onPasswordVisibilityToggleClicked = {
                    viewModel.sendIntent(RegisterIntent.TogglePasswordVisibility)
                },
                onCloseClicked = {
                    viewModel.sendIntent(RegisterIntent.CloseButtonClicked)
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
private fun RegisterView(
    innerPadding: PaddingValues,
    state: RegisterState,
    onNameUpdated: (String) -> Unit,
    onEmailUpdated: (String) -> Unit,
    onPasswordUpdated: (String) -> Unit,
    onRegisterClicked: () -> Unit,
    onRegisterWithGoogleClicked: () -> Unit,
    onLoginClicked: () -> Unit,
    onPasswordVisibilityToggleClicked: () -> Unit,
    onCloseClicked: () -> Unit
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .verticalScroll(scrollState)
            .imePadding()
            .padding(16.dp)
    ) {
        Icon(
            modifier = Modifier
                .click(
                    onClick = onCloseClicked
                ),
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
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
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.register_screen_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.register_screen_subtitle),
            style = MaterialTheme.typography.titleSmall
        )
        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = stringResource(R.string.label_full_name),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.name.text,
            onValueChange = {
                onNameUpdated(it)
            },
            placeholder = stringResource(R.string.full_name_placeholder),
            singleLine = true,
            error = state.name.errorMessage?.value?.let { stringResource(it) },
            isError = state.name.errorMessage != null,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            )
        )
        Spacer(modifier = Modifier.height(20.dp))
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
            placeholder = stringResource(R.string.email_placeholder),
            singleLine = true,
            error = state.email.errorMessage?.value?.let { stringResource(it) },
            isError = state.email.errorMessage != null,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Email
            )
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
            placeholder = stringResource(R.string.create_password_placeholder),
            singleLine = true,
            error = state.password.errorMessage?.value?.let { stringResource(it) },
            isError = state.password.errorMessage != null,
            trailingIcon = IconModel(
                iconResId = R.drawable.ic_eye_off.takeIf { state.isPasswordShowing }
                    ?: R.drawable.ic_eye_on,
                onClick = onPasswordVisibilityToggleClicked
            ),
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = ImeAction.Done,
                keyboardType = KeyboardType.Password
            ),
            keyboardActions = KeyboardActions(
                onDone = { onRegisterClicked() }
            ),
            visualTransformation = VisualTransformation.None.takeIf { state.isPasswordShowing }
                ?: PasswordVisualTransformation()
        )
        Spacer(modifier = Modifier.height(20.dp))

        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Default,
            buttonText = stringResource(R.string.create_account),
            onClick = {
                onRegisterClicked()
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
            buttonText = stringResource(R.string.register_with_google),
            buttonType = ExpenseButtonType.Outlined,
            onClick = {
                onRegisterWithGoogleClicked()
            }
        )
        Spacer(modifier = Modifier.height(20.dp))
        val fullText = stringResource(R.string.login_here)
        val loginKeyword = "Login"
        val loginIndex = fullText.indexOf(loginKeyword)
        val annotatedString = if (loginIndex != -1) {
            buildAnnotatedString {
                append(fullText.substring(0, loginIndex))
                withStyle(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(loginKeyword)
                }
                append(fullText.substring(loginIndex + loginKeyword.length))
            }
        } else {
            AnnotatedString(fullText)
        }
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .click(onClick = onLoginClicked),
            text = annotatedString,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
@Preview
private fun RegisterPreview() {
    RegisterView(
        innerPadding = PaddingValues(10.dp),
        state = RegisterState(
            false,
            InputFieldState(),
            InputFieldState(),
            InputFieldState(),
            false
        ),
        onNameUpdated = {},
        onEmailUpdated = {},
        onPasswordUpdated = {},
        onRegisterClicked = {},
        onRegisterWithGoogleClicked = {},
        onLoginClicked = {},
        onPasswordVisibilityToggleClicked = {},
        onCloseClicked = {}
    )
}
