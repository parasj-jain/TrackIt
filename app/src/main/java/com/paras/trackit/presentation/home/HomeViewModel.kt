package com.paras.trackit.presentation.home

import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val userPreferencesManager: UserPreferencesManager,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<HomeState, HomeIntent, HomeEffect>() {

    val navigationItems = listOf(
        BottomNavItem(
            route = Route.DASHBOARD,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_dashboard),
                    contentDescription = stringResource(R.string.bottom_nav_dashboard)
                )
            },
            label = R.string.bottom_nav_dashboard
        ),
        BottomNavItem(
            route = Route.TransactionList,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_transactions),
                    contentDescription = stringResource(R.string.bottom_nav_transaction)
                )
            },
            label = R.string.bottom_nav_transaction
        ),
        BottomNavItem(
            route = Route.AddTransaction,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.bottom_nav_add)
                )
            },
            label = R.string.bottom_nav_add
        ),
        BottomNavItem(
            route = Route.Insight,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_insight),
                    contentDescription = stringResource(R.string.bottom_nav_insight)
                )
            },
            label = R.string.bottom_nav_insight
        ),
        BottomNavItem(
            route = Route.Profile,
            icon = {
                Icon(
                    painterResource(R.drawable.ic_profile),
                    contentDescription = stringResource(R.string.bottom_nav_profile)
                )
            },
            label = R.string.bottom_nav_profile
        )
    )

    init {
        observeNetworkState()
    }

    override fun initialState(): HomeState {
        return HomeState()
    }

    override suspend fun handleIntent(intent: HomeIntent) {
        when (intent) {
            is HomeIntent.LoadData -> {
                setState {
                    copy(
                        selectedRoute = when (userPreferencesManager.userPreferences.value.startDestination) {
                            Route.DASHBOARD.route -> Route.DASHBOARD
                            Route.TransactionList.route -> Route.TransactionList
                            Route.Insight.route -> Route.Insight
                            else -> Route.DASHBOARD
                        }.takeIf { currentState().isLoaded.not() } ?: currentState().selectedRoute,
                        isLoaded = true
                    )
                }
            }
            is HomeIntent.NavigateToAddExpense -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.HOME_SCREEN,
                    action = "fab_add_transaction_clicked",
                    componentType = AnalyticsComponentType.FAB,
                    componentName = "add_transaction_fab"
                )
                sendEffect(HomeEffect.NavigateToAddExpense)
            }
            is HomeIntent.ShowExitPopup -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.HOME_SCREEN,
                    action = "exit_app_popup_opened",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "exit_app_dialog"
                )
                setState { copy(isExitPopupVisible = true) }
            }

            is HomeIntent.DismissExitPopup -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.HOME_SCREEN,
                    action = "exit_app_cancelled",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "cancel_exit_button"
                )
                setState { copy(isExitPopupVisible = false) }
            }
            is HomeIntent.SelectTab -> {
                val actionName = when (intent.route) {
                    Route.DASHBOARD -> "dashboard_tab_clicked"
                    Route.TransactionList -> "transactions_tab_clicked"
                    Route.Insight -> "insight_tab_clicked"
                    Route.Profile -> "profile_tab_clicked"
                    else -> "tab_clicked"
                }
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.HOME_SCREEN,
                    action = actionName,
                    componentType = AnalyticsComponentType.TAB,
                    componentName = intent.route.route
                )
                setState { copy(selectedRoute = intent.route) }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                setState {
                    copy(networkState = state)
                }
            }
        }
    }

}