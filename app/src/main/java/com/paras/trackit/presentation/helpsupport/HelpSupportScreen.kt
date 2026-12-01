package com.paras.trackit.presentation.helpsupport

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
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
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber

@Composable
fun HelpSupportScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: HelpSupportViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.HELP_SUPPORT_SCREEN,
        screenClass = AnalyticsScreenClasses.HELP_SUPPORT_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val activity = LocalActivity.current

    LaunchedEffect(Unit) {
        viewModel.sendIntent(HelpSupportIntent.LoadData)
    }

    BackHandler {
        viewModel.sendIntent(HelpSupportIntent.OnBackButtonClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is HelpSupportEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is HelpSupportEffect.NavigateToFaq -> {
                    navHostController.navigate(Route.Faq.route)
                }

                is HelpSupportEffect.OpenSupportEmail -> {
                    val uriString =
                        "mailto:paraslaba89@gmail.com?subject=${Uri.encode(effect.subject)}&body=${
                            Uri.encode(
                                effect.body
                            )
                        }"
                    val intent = Intent(Intent.ACTION_SENDTO, uriString.toUri())
                    try {
                        activity?.startActivity(
                            Intent.createChooser(
                                intent,
                                effect.chooserTitle
                            )
                        )
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                        ToastManager.show(
                            FormattedField(value = R.string.error_default_unexpected_message),
                            ToastType.Error
                        )
                    }
                }

                is HelpSupportEffect.NavigateToRateApp -> {
                    val packageName = activity?.packageName ?: return@collectLatest
                    val uriString = "market://details?id=$packageName"
                    val intent = Intent(Intent.ACTION_VIEW, uriString.toUri())
                    try {
                        activity.startActivity(intent)
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                        ToastManager.show(
                            FormattedField(value = R.string.error_default_unexpected_message),
                            ToastType.Error
                        )
                    }
                }

                is HelpSupportEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    HelpSupportView(
        innerPadding = innerPadding,
        state = state,
        onBackClicked = {
            viewModel.sendIntent(HelpSupportIntent.OnBackButtonClicked)
        },
        onOptionClicked = { type ->
            viewModel.sendIntent(HelpSupportIntent.OnOptionClicked(type))
        },
        onPrivacyPolicyClicked = {
            viewModel.sendIntent(HelpSupportIntent.OnPrivacyPolicyClicked)
        }
    ) {
        viewModel.sendIntent(HelpSupportIntent.OnTermsOfServiceClicked)
    }
}

@Composable
private fun HelpSupportView(
    innerPadding: PaddingValues,
    state: HelpSupportState,
    onBackClicked: () -> Unit,
    onOptionClicked: (HelpSupportItemType) -> Unit,
    onPrivacyPolicyClicked: () -> Unit,
    onTermsOfServiceClicked: () -> Unit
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
            title = stringResource(R.string.help_and_support_title)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    state.options.forEachIndexed { index, option ->
                        HelpSupportOptionItem(
                            option = option,
                            onClick = { onOptionClicked(option.type) }
                        )

                        if (index < (state.options.size - 1)) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                                thickness = 1.dp
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.trackit_logo),
                        contentDescription = stringResource(state.appName),
                        modifier = Modifier.size(52.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(state.appName),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = htmlStringResource(state.appTagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = state.appVersion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = stringResource(R.string.privacy_policy),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.click(onClick = onPrivacyPolicyClicked)
                        )

                        Text(
                            text = "  |  ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )

                        Text(
                            text = stringResource(R.string.terms_of_service),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.click(onClick = onTermsOfServiceClicked)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpSupportOptionItem(
    option: HelpSupportOptionModel,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(option.iconResId),
                contentDescription = stringResource(option.titleResId),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(option.titleResId),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(option.subtitleResId),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun HelpSupportScreenPreview() {
    HelpSupportView(
        innerPadding = PaddingValues(0.dp),
        state = HelpSupportState(),
        onBackClicked = {},
        onOptionClicked = {},
        onPrivacyPolicyClicked = {},
        onTermsOfServiceClicked = {}
    )
}
