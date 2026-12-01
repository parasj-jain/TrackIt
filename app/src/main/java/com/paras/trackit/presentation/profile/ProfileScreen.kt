package com.paras.trackit.presentation.profile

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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun ProfileScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.PROFILE_SCREEN,
        screenClass = AnalyticsScreenClasses.PROFILE_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    LaunchedEffect(Unit) {
        viewModel.sendIntent(ProfileIntent.FetchProfile)
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is ProfileEffect.NavigateToPreference -> {
                    navHostController.navigate(Route.Preference.route)
                }

                is ProfileEffect.NavigateToCategories -> {
                    navHostController.navigate(Route.CategoryList.route)
                }

                is ProfileEffect.NavigateToPaymentMethods -> {
                    navHostController.navigate(Route.PaymentMethodList.route)
                }

                is ProfileEffect.NavigateToBudgets -> {
                    navHostController.navigate(Route.BudgetList.route)
                }

                is ProfileEffect.NavigateToTags -> {
                    navHostController.navigate(Route.TagList.route)
                }

                is ProfileEffect.NavigateToSmartFeatures -> {

                }

                is ProfileEffect.NavigateToAppearance -> {
                    navHostController.navigate(Route.Appearance.route)
                }

                is ProfileEffect.NavigateToSecurity -> {
                    navHostController.navigate(Route.Security.route)
                }

                is ProfileEffect.NavigateToHelpAndSupport -> {
                    navHostController.navigate(Route.HelpSupport.route)
                }

                is ProfileEffect.NavigateToAbout -> {
                    navHostController.navigate(Route.About.route)
                }
            }
        }
    }
    ProfileView(
        innerPadding = innerPadding,
        state = state,
        onFinancialSettingsClicked = {
            viewModel.sendIntent(ProfileIntent.PreferenceClicked)
        },
        onCategoriesClicked = {
            viewModel.sendIntent(ProfileIntent.CategoriesClicked)
        },
        onPaymentMethodsClicked = {
            viewModel.sendIntent(ProfileIntent.PaymentMethodsClicked)
        },
        onBudgetClicked = {
            viewModel.sendIntent(ProfileIntent.BudgetsClicked)
        },
        onTagsClicked = {
            viewModel.sendIntent(ProfileIntent.TagsClicked)
        },
        onSmartFeaturesClicked = {

        },
        onAppearanceClicked = {
            viewModel.sendIntent(ProfileIntent.AppearanceClicked)
        },
        onSecurityClicked = {
            viewModel.sendIntent(ProfileIntent.SecurityClicked)
        },
        onHelpClicked = {
            viewModel.sendIntent(ProfileIntent.HelpAndSupportClicked)
        },
        onAboutClicked = {
            viewModel.sendIntent(ProfileIntent.AboutClicked)
        },
        onLogoutClicked = {
            viewModel.sendIntent(ProfileIntent.SignOutClicked)
        }
    )
    ExpenseBottomSheet(
        showBottomSheet = state.signOutBottomSheetVisible,
        onDismiss = { viewModel.sendIntent(ProfileIntent.LogoutCancelled) }
    ) {
        ConfirmationBottomSheetCompose(
            title = stringResource(R.string.logout_confirmation_title),
            subtitle = htmlStringResource(R.string.logout_confirmation_subtitle),
            negativeButton = stringResource(R.string.cancel),
            positiveButton = stringResource(R.string.logout),
            onPositiveButtonClicked = {
                viewModel.sendIntent(ProfileIntent.LogoutConfirmed)
            },
            onNegativeButtonClicked = {
                viewModel.sendIntent(ProfileIntent.LogoutCancelled)
            },
            leftIcon = IconModel(iconResId = R.drawable.ic_logout)
        )
    }
}

@Composable
private fun ProfileView(
    innerPadding: PaddingValues,
    state: ProfileState,
    onFinancialSettingsClicked: () -> Unit = {},
    onCategoriesClicked: () -> Unit = {},
    onPaymentMethodsClicked: () -> Unit = {},
    onBudgetClicked: () -> Unit = {},
    onTagsClicked: () -> Unit = {},
    onSmartFeaturesClicked: () -> Unit = {},
    onAppearanceClicked: () -> Unit = {},
    onSecurityClicked: () -> Unit = {},
    onHelpClicked: () -> Unit = {},
    onAboutClicked: () -> Unit = {},
    onLogoutClicked: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = null,
            title = stringResource(R.string.account)
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape),
                        model = state.profileImage,
                        contentDescription = stringResource(R.string.profile),
                        error = painterResource(R.drawable.ic_person),
                        placeholder = painterResource(R.drawable.ic_person)
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = state.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = state.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.verified
                                    .takeIf { state.emailVerified }
                                    ?: R.string.not_verified),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    ProfileActionItem(
                        R.drawable.ic_settings,
                        stringResource(R.string.preference),
                        onFinancialSettingsClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_category,
                        stringResource(R.string.categories),
                        onCategoriesClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_card,
                        stringResource(R.string.payment_methods),
                        onPaymentMethodsClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_budget,
                        stringResource(R.string.budget),
                        onBudgetClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_tag,
                        stringResource(R.string.tags),
                        onTagsClicked
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    ProfileActionItem(
                        R.drawable.ic_smart_features,
                        stringResource(R.string.smart_features),
                        onSmartFeaturesClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_appearance,
                        stringResource(R.string.appearance),
                        onAppearanceClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_security,
                        stringResource(R.string.security),
                        onSecurityClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_help,
                        stringResource(R.string.help_and_support),
                        onHelpClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_info,
                        stringResource(R.string.about_trackit),
                        onAboutClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    ProfileActionItem(
                        R.drawable.ic_logout,
                        stringResource(R.string.logout),
                        onLogoutClicked
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileActionItem(
    icon: Int,
    text: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            modifier = Modifier.weight(1f, fill = true),
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
@Preview
private fun ProfileScreenPreview() {
    ProfileView(
        innerPadding = PaddingValues(10.dp),
        state = ProfileState(
            name = "Alex Johnson",
            email = ""
        )
    )
}
