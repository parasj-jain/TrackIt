package com.paras.trackit.presentation.splash

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.presentation.navigation.Route

data class SplashState(
    val data: String?
) : UiState

sealed interface SplashIntent : UiIntent {
    object LoadData : SplashIntent
}

sealed interface SplashEffect : UiEffect {
    data class Navigate(val route: Route) : SplashEffect
}