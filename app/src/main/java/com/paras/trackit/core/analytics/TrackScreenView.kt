package com.paras.trackit.core.analytics

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun TrackScreenView(
    screenName: String,
    screenClass: String,
    analyticsTracker: AnalyticsTracker
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentScreenName by rememberUpdatedState(screenName)
    val currentScreenClass by rememberUpdatedState(screenClass)
    val currentAnalyticsTracker by rememberUpdatedState(analyticsTracker)

    DisposableEffect(lifecycleOwner, currentScreenName) {
        var isInitialLogged = false
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            currentAnalyticsTracker.logScreenView(
                screenName = currentScreenName,
                screenClass = currentScreenClass
            )
            isInitialLogged = true
        }

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (!isInitialLogged) {
                    currentAnalyticsTracker.logScreenView(
                        screenName = currentScreenName,
                        screenClass = currentScreenClass
                    )
                }
                isInitialLogged = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
}
