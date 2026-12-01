package com.paras.trackit.core.analytics

interface AnalyticsTracker {

    fun logScreenView(
        screenName: String,
        screenClass: String
    )

    fun logScreenClicked(
        screenName: String,
        action: String,
        componentType: String? = null,
        componentName: String? = null
    )
}
