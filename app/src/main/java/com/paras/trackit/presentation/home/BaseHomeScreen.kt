package com.paras.trackit.presentation.home

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.dashboard.DashboardScreen
import com.paras.trackit.presentation.insight.InsightScreen
import com.paras.trackit.presentation.navigation.Route
import com.paras.trackit.presentation.profile.ProfileScreen
import com.paras.trackit.presentation.transactions.listing.TransactionListScreen
import kotlinx.coroutines.flow.collectLatest

@Composable
fun HomeScreen(
    appNavHostController: NavHostController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val activity = LocalActivity.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.sendIntent(HomeIntent.LoadData)
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is HomeEffect.NavigateToAddExpense -> {
                    appNavHostController.navigate(Route.AddTransaction.route)
                }
            }
        }
    }
    BackHandler(true) {
        if (state.selectedRoute != Route.DASHBOARD) {
            viewModel.sendIntent(HomeIntent.SelectTab(Route.DASHBOARD))
        } else {
            viewModel.sendIntent(HomeIntent.ShowExitPopup)
        }
    }
    TrackScreenView(
        screenName = when (state.selectedRoute) {
            Route.DASHBOARD -> AnalyticsScreenNames.DASHBOARD_SCREEN
            Route.TransactionList -> AnalyticsScreenNames.TRANSACTION_LIST_SCREEN
            Route.Insight -> AnalyticsScreenNames.INSIGHT_SCREEN
            Route.Profile -> AnalyticsScreenNames.PROFILE_SCREEN
            else -> AnalyticsScreenNames.HOME_SCREEN
        },
        screenClass = AnalyticsScreenClasses.HOME_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    CustomBottomNavigation(
        appNavHostController = appNavHostController,
        navItems = viewModel.navigationItems,
        networkState = state.networkState,
        selectedRoute = state.selectedRoute,
        onTabSelect = {
            if (it == Route.AddTransaction) {
                viewModel.sendIntent(HomeIntent.NavigateToAddExpense)
            } else {
                viewModel.sendIntent(HomeIntent.SelectTab(it))
            }
        }
    )

    ExpenseBottomSheet(
        showBottomSheet = state.isExitPopupVisible,
        onDismiss = { viewModel.sendIntent(HomeIntent.DismissExitPopup) }
    ) {
        ConfirmationBottomSheetCompose(
            title = stringResource(R.string.exit_application_title),
            subtitle = htmlStringResource(R.string.exit_application_subtitle),
            negativeButton = stringResource(R.string.cancel),
            positiveButton = stringResource(R.string.exit),
            onPositiveButtonClicked = {
                viewModel.analyticsTracker.logScreenClicked(
                    screenName = "home_screen",
                    action = "exit_app_confirmed",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "exit_confirm_button"
                )
                activity?.finishAndRemoveTask()
            },
            onNegativeButtonClicked = {
                viewModel.sendIntent(HomeIntent.DismissExitPopup)
            }
        )
    }
}

data class BottomNavItem(
    val route: Route,
    val icon: @Composable () -> Unit,
    val label: Int
)

@Composable
fun CustomBottomNavigation(
    appNavHostController: NavHostController,
    navItems: List<BottomNavItem>,
    networkState: NetworkState,
    selectedRoute: Route,
    onTabSelect: (Route) -> Unit
) {
    Scaffold(
        bottomBar = {
            Box {
                Column {
                    NetworkConnectivityBanner(
                        networkState = networkState
                    )
                    NavigationBar(
                        modifier = Modifier,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        navItems.forEachIndexed { index, item ->
                            if (index == 2) {
                                Box(modifier = Modifier.weight(1f))
                            } else {
                                NavigationBarItem(
                                    selected = selectedRoute.route == item.route.route,
                                    onClick = { onTabSelect(item.route) },
                                    icon = { item.icon() },
                                    label = { Text(stringResource(item.label)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(
                                            alpha = 0.2f
                                        )
                                    )
                                )
                            }
                        }
                    }
                }

                // Middle Floating Button
                FloatingActionButton(
                    onClick = {
                        onTabSelect(Route.AddTransaction)
                    },
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(70.dp)
                        .offset(y = (-15).dp)
                        .shadow(12.dp, CircleShape),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    shape = CircleShape
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_add),
                        contentDescription = stringResource(R.string.bottom_nav_add),
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }
        }
    ) { padding ->
        when (selectedRoute.route) {
            Route.DASHBOARD.route -> {
                DashboardScreen(
                    navHostController = appNavHostController,
                    innerPadding = padding,
                    onViewAllTransactionClicked = {
                        onTabSelect(Route.TransactionList)
                    }
                )
            }

            Route.TransactionList.route -> {
                TransactionListScreen(
                    navHostController = appNavHostController,
                    innerPadding = padding
                )
            }

            Route.Insight.route -> {
                InsightScreen(
                    navHostController = appNavHostController,
                    innerPadding = padding
                )
            }

            Route.Profile.route -> {
                ProfileScreen(
                    navHostController = appNavHostController,
                    innerPadding = padding
                )
            }

            else -> Box { }
        }
    }
}