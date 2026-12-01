package com.paras.trackit.presentation.home

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.presentation.navigation.Route

data class HomeState(
    val isLoaded: Boolean = false,
    val isExitPopupVisible: Boolean = false,
    val selectedRoute: Route = Route.DASHBOARD,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface HomeIntent : UiIntent {
    object LoadData : HomeIntent
    object NavigateToAddExpense : HomeIntent
    object ShowExitPopup : HomeIntent
    object DismissExitPopup : HomeIntent
    data class SelectTab(val route: Route) : HomeIntent
}

sealed interface HomeEffect : UiEffect {
    object NavigateToAddExpense : HomeEffect
}