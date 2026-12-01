package com.paras.trackit.presentation.mainActivity

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.presentation.navigation.Route

data class MainState(
    val startDestination: Route = Route.None,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface MainIntent : UiIntent

sealed interface MainEffect : UiEffect
