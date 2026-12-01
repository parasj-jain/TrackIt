package com.paras.trackit.presentation.security

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.BiometricPromptManager
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.findFragmentActivity
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SecurityScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: SecurityViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.SECURITY_SCREEN,
        screenClass = AnalyticsScreenClasses.SECURITY_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val context = LocalContext.current

    val deviceLockVerificationTitle = stringResource(R.string.device_lock_verification)
    val deviceLockSubtitle = stringResource(R.string.device_lock_subtitle)
    val noDeviceScreenLockMsg = stringResource(R.string.no_device_screen_lock)
    val noActivityFoundMsg = stringResource(R.string.no_activity_found)

    BackHandler {
        viewModel.sendIntent(SecurityIntent.BackClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(SecurityIntent.LoadData)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is SecurityEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is SecurityEffect.NavigateToChangePassword -> {
                    navHostController.navigate(Route.ChangePassword.route)
                }

                is SecurityEffect.TriggerDeviceLockPrompt -> {
                    val activity = context.findFragmentActivity()
                    if (activity != null) {
                        val biometricPromptManager =
                            BiometricPromptManager(context.applicationContext)
                        if (biometricPromptManager.isDeviceLockAvailable()) {
                            biometricPromptManager.showDeviceLockPrompt(
                                activity = activity,
                                title = deviceLockVerificationTitle,
                                subtitle = deviceLockSubtitle,
                                onSuccess = {
                                    ToastManager.show(
                                        FormattedField(EMPTY, R.string.device_lock_successful),
                                        ToastType.Success
                                    )
                                },
                                onError = { errorMsgResId ->
                                    ToastManager.show(
                                        FormattedField(
                                            formattedValue = EMPTY,
                                            value = errorMsgResId
                                        ),
                                        ToastType.Error
                                    )
                                }
                            )
                        } else {
                            ToastManager.show(
                                FormattedField(
                                    formattedValue = noDeviceScreenLockMsg,
                                    value = null
                                ),
                                ToastType.Warning
                            )
                        }
                    } else {
                        ToastManager.show(
                            FormattedField(
                                formattedValue = noActivityFoundMsg,
                                value = null
                            ),
                            ToastType.Warning
                        )
                    }
                }

                is SecurityEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    SecurityView(
        innerPadding = innerPadding,
        state = state,
        onBackClicked = {
            viewModel.sendIntent(SecurityIntent.BackClicked)
        },
        onToggleAppLock = { enabled ->
            viewModel.sendIntent(SecurityIntent.ToggleAppLock(enabled))
        },
        onTestDeviceLockClicked = {
            viewModel.sendIntent(SecurityIntent.TestDeviceLockClicked)
        },
        onAutoLockClicked = {
            viewModel.sendIntent(SecurityIntent.AutoLockClicked)
        },
        onChangePasswordClicked = {
            viewModel.sendIntent(SecurityIntent.ChangePasswordClicked)
        }
    )

    ExpenseBottomSheet(
        showBottomSheet = state.autoLockBottomSheet.isShowing,
        onDismiss = {
            viewModel.sendIntent(SecurityIntent.DismissBottomSheet)
        }
    ) {
        DropDownBottomSheetContent(
            dropDownBottomSheetModel = state.autoLockBottomSheet,
            onItemSelected = { selectedDuration ->
                viewModel.sendIntent(SecurityIntent.SelectAutoLockDuration(selectedDuration))
            },
            onDismiss = {
                viewModel.sendIntent(SecurityIntent.DismissBottomSheet)
            }
        )
    }
}

@Composable
private fun SecurityView(
    innerPadding: PaddingValues,
    state: SecurityState,
    onBackClicked: () -> Unit,
    onToggleAppLock: (Boolean) -> Unit,
    onTestDeviceLockClicked: () -> Unit,
    onAutoLockClicked: () -> Unit,
    onChangePasswordClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackClicked
            ),
            title = stringResource(R.string.security)
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // App Lock Row Card
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_app_lock),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_lock),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.app_lock_description),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = state.isAppLockEnabled,
                        onCheckedChange = onToggleAppLock,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                            uncheckedThumbColor = Color.LightGray,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }
            }

            // Native Device Authentication Info Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_security),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 14.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.device_authentication),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.device_authentication_description),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ExpenseButton(
                        modifier = Modifier.fillMaxWidth(),
                        buttonType = ExpenseButtonType.Outlined,
                        buttonText = stringResource(R.string.test_device_lock),
                        onClick = onTestDeviceLockClicked
                    )
                }
            }

            // Security Options Section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    // Auto Lock
                    SecurityActionItem(
                        iconRes = R.drawable.ic_app_lock,
                        title = stringResource(R.string.auto_lock),
                        value = state.autoLockBottomSheet.items.firstOrNull { it.isSelected }?.title
                            ?: EMPTY,
                        onClick = onAutoLockClicked
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    )

                    // Change Password
                    SecurityActionItem(
                        iconRes = R.drawable.ic_security,
                        title = stringResource(R.string.change_password_title),
                        onClick = onChangePasswordClicked
                    )
                }
            }
        }
    }
}

@Composable
private fun SecurityActionItem(
    iconRes: Int,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = title,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            subtitle?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        value?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(end = 8.dp)
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
@Preview(showSystemUi = true)
private fun SecurityScreenPreview() {
    com.paras.trackit.core.ui.theme.ExpenseTrackerTheme(
        theme = com.paras.trackit.presentation.appearance.ThemeOption.DARK
    ) {
        androidx.compose.material3.Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SecurityView(
                innerPadding = PaddingValues(10.dp),
                state = SecurityState(),
                onBackClicked = {},
                onToggleAppLock = {},
                onTestDeviceLockClicked = {},
                onAutoLockClicked = {},
                onChangePasswordClicked = {}
            )
        }
    }
}
