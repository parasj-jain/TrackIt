package com.paras.trackit.presentation.appearance

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppearanceScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: AppearanceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.APPEARANCE_SCREEN,
        screenClass = AnalyticsScreenClasses.APPEARANCE_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(AppearanceIntent.OnBackButtonClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(AppearanceIntent.LoadData)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is AppearanceEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is AppearanceEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    AppearanceView(
        innerPadding = innerPadding,
        state = state,
        onBackClicked = {
            viewModel.sendIntent(AppearanceIntent.OnBackButtonClicked)
        },
        onThemeSelected = { themeOption ->
            viewModel.sendIntent(AppearanceIntent.SelectTheme(themeOption))
        },
        onLanguageClicked = {
            viewModel.sendIntent(AppearanceIntent.LanguageClicked)
        },
        onHomeScreenClicked = {
            viewModel.sendIntent(AppearanceIntent.HomeScreenClicked)
        }
    )
    ExpenseBottomSheet(
        showBottomSheet = state.languageBottomSheet.isShowing ||
                state.homeScreenBottomSheet.isShowing,
        onDismiss = {
            viewModel.sendIntent(AppearanceIntent.DismissBottomSheet)
        }
    ) {
        DropDownBottomSheetContent(
            dropDownBottomSheetModel = DropDownBottomSheetModel(
                title = when {
                    state.languageBottomSheet.isShowing -> state.languageBottomSheet.title
                    else -> state.homeScreenBottomSheet.title
                },
                items = when {
                    state.languageBottomSheet.isShowing -> state.languageBottomSheet.items
                    state.homeScreenBottomSheet.isShowing -> state.homeScreenBottomSheet.items
                    else -> emptyList()
                }
            ),
            onItemSelected = { id ->
                if (state.homeScreenBottomSheet.isShowing) {
                    viewModel.sendIntent(AppearanceIntent.SelectHomeScreen(id))
                } else if (state.languageBottomSheet.isShowing) {
                    viewModel.sendIntent(AppearanceIntent.SelectLanguage(id))
                }
            },
            onDismiss = {
                viewModel.sendIntent(AppearanceIntent.DismissBottomSheet)
            }
        )
    }
    LoadingDialog(isLoading = state.isLoadingDialog)
}

@Composable
private fun AppearanceView(
    innerPadding: PaddingValues,
    state: AppearanceState,
    onBackClicked: () -> Unit,
    onThemeSelected: (ThemeOption) -> Unit,
    onLanguageClicked: () -> Unit,
    onHomeScreenClicked: () -> Unit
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
            title = stringResource(R.string.appearance)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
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
                    // Theme Section
                    Text(
                        text = stringResource(R.string.settings_theme),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ThemeOptionItem(
                            modifier = Modifier.weight(1f),
                            iconRes = R.drawable.ic_light_mode,
                            title = stringResource(R.string.settings_theme_light),
                            isSelected = state.selectedTheme == ThemeOption.LIGHT,
                            onClick = { onThemeSelected(ThemeOption.LIGHT) }
                        )

                        ThemeOptionItem(
                            modifier = Modifier.weight(1f),
                            iconRes = R.drawable.ic_dark_mode,
                            title = stringResource(R.string.settings_theme_dark),
                            isSelected = state.selectedTheme == ThemeOption.DARK,
                            onClick = { onThemeSelected(ThemeOption.DARK) }
                        )

                        ThemeOptionItem(
                            modifier = Modifier.weight(1f),
                            iconRes = R.drawable.ic_system_mode,
                            title = stringResource(R.string.settings_theme_system),
                            isSelected = state.selectedTheme == ThemeOption.SYSTEM,
                            onClick = { onThemeSelected(ThemeOption.SYSTEM) }
                        )
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    )

                    // Language Item
                    AppearanceListItem(
                        iconRes = R.drawable.ic_language,
                        title = stringResource(R.string.settings_language),
                        value = state.languageBottomSheet.items.firstOrNull { it.isSelected }?.title
                            ?: EMPTY,
                        onClick = onLanguageClicked
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    )

                    // Home Screen Item
                    AppearanceListItem(
                        iconRes = R.drawable.ic_home_outline,
                        title = stringResource(R.string.home_screen),
                        value = state.homeScreenBottomSheet.items.firstOrNull { it.isSelected }?.title
                            ?: EMPTY,
                        onClick = onHomeScreenClicked
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionItem(
    modifier: Modifier = Modifier,
    iconRes: Int,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val contentColor =
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                shape = RoundedCornerShape(12.dp)
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(12.dp)
            )
            .click(onClick = onClick)
            .padding(vertical = 14.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = contentColor
            )
        }
    }
}

@Composable
private fun AppearanceListItem(
    iconRes: Int,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = title,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(24.dp)
        )
        Text(
            modifier = Modifier.weight(1f),
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
@Preview
private fun AppearanceScreenPreview() {
    AppearanceView(
        innerPadding = PaddingValues(10.dp),
        state = AppearanceState(
            languageBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_language)
            ),
            homeScreenBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.home_screen)
            )
        ),
        onBackClicked = {},
        onThemeSelected = {},
        onLanguageClicked = {},
        onHomeScreenClicked = {}
    )
}
