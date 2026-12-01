package com.paras.trackit.presentation.about

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.paras.trackit.BuildConfig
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
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber

@Composable
fun AboutScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: AboutViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.ABOUT_SCREEN,
        screenClass = AnalyticsScreenClasses.ABOUT_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val activity = LocalActivity.current
    val shareSubject = stringResource(R.string.share_app_subject)
    val shareText = stringResource(R.string.share_app_text)
    val shareChooserTitle = stringResource(R.string.share_app_chooser_title)

    LaunchedEffect(Unit) {
        viewModel.sendIntent(AboutIntent.LoadData)
    }

    BackHandler {
        viewModel.sendIntent(AboutIntent.OnBackButtonClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is AboutEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is AboutEffect.OpenWebsite -> {
                    val intent =
                        Intent(Intent.ACTION_VIEW, BuildConfig.WEBSITE_URL.toUri())
                    try {
                        activity?.startActivity(intent)
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                    }
                }

                is AboutEffect.OpenPrivacyPolicy -> {
                    val intent =
                        Intent(Intent.ACTION_VIEW, BuildConfig.POLICIES_URL.toUri())
                    try {
                        activity?.startActivity(intent)
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                    }
                }

                is AboutEffect.OpenTermsOfService -> {
                    val intent =
                        Intent(Intent.ACTION_VIEW, BuildConfig.TERM_CONDITION_URL.toUri())
                    try {
                        activity?.startActivity(intent)
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                    }
                }

                is AboutEffect.ShareApp -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, shareSubject)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    try {
                        activity?.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                shareChooserTitle
                            )
                        )
                    } catch (e: Exception) {
                        Timber.d("Exception logged : ${e.message}")
                    }
                }

                is AboutEffect.RateApp -> {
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

                is AboutEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    AboutView(
        innerPadding = innerPadding,
        state = state,
        onBackClicked = {
            viewModel.sendIntent(AboutIntent.OnBackButtonClicked)
        },
        onOptionClicked = { type ->
            viewModel.sendIntent(AboutIntent.OnOptionClicked(type))
        }
    )
}

@Composable
private fun AboutView(
    innerPadding: PaddingValues,
    state: AboutState,
    onBackClicked: () -> Unit,
    onOptionClicked: (AboutItemType) -> Unit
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
            title = stringResource(R.string.about_trackit)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.trackit_logo),
                        contentDescription = null,
                        modifier = Modifier.size(80.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = stringResource(state.appName),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = htmlStringResource(state.appTagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Box(
                        modifier = Modifier
                            .background(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = state.appVersion,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.about_trackit),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(state.appDescription),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(state.options) { option ->
                AboutOptionItem(
                    option = option,
                    onClick = { onOptionClicked(option.type) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.about_developer_title),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AboutOptionItem(
    option: AboutOptionModel,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(12.dp)
            )
            .click(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(option.iconResId),
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = stringResource(option.titleResId),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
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
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AboutViewPreview() {
    MaterialTheme {
        AboutView(
            innerPadding = PaddingValues(0.dp),
            state = AboutState(),
            onBackClicked = {},
            onOptionClicked = {}
        )
    }
}
