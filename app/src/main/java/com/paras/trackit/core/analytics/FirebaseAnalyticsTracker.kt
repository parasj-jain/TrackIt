package com.paras.trackit.core.analytics

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.paras.trackit.BuildConfig
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAnalyticsTracker @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val firebaseAnalytics: FirebaseAnalytics,
    private val sharedPref: SharedPref
) : AnalyticsTracker {

    var bundleProvider: () -> Bundle = { Bundle() }

    private val cachedDeviceParams by lazy {
        mapOf(
            AnalyticsParams.DEVICE_MANUFACTURER to Build.MANUFACTURER,
            AnalyticsParams.DEVICE_MODEL to Build.MODEL,
            AnalyticsParams.DEVICE_BRAND to Build.BRAND,
            AnalyticsParams.ANDROID_VERSION to Build.VERSION.RELEASE,
            AnalyticsParams.SDK_VERSION to Build.VERSION.SDK_INT.toString(),
            AnalyticsParams.APP_VERSION to BuildConfig.VERSION_NAME,
            AnalyticsParams.APP_BUILD_NUMBER to BuildConfig.VERSION_CODE.toString(),
            AnalyticsParams.DEVICE_TYPE to "mobile",
            AnalyticsParams.APP_ENVIRONMENT to if (BuildConfig.DEBUG) "development" else "production"
        )
    }

    private val connectivityManager: ConnectivityManager? by lazy {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }

    override fun logScreenView(screenName: String, screenClass: String) {
        try {
            val bundle = bundleProvider().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
                putString(AnalyticsParams.SCREEN_NAME, screenName)
                putString(AnalyticsParams.SCREEN_CLASS, screenClass)
                attachCommonParameters(this)
            }
            firebaseAnalytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
            Timber.d(
                "Analytics screen_view logged: screen_name=%s, screen_class=%s",
                screenName,
                screenClass
            )
        } catch (e: Exception) {
            Timber.e(e, "Error logging screen_view event")
        }
    }

    override fun logScreenClicked(
        screenName: String,
        action: String,
        componentType: String?,
        componentName: String?
    ) {
        try {
            val bundle = bundleProvider().apply {
                putString(AnalyticsParams.SCREEN_NAME, screenName)
                putString(AnalyticsParams.ACTION, action)
                componentType?.let { putString(AnalyticsParams.COMPONENT_TYPE, it) }
                componentName?.let { putString(AnalyticsParams.COMPONENT_NAME, it) }
                attachCommonParameters(this)
            }
            firebaseAnalytics.logEvent(AnalyticsEvents.SCREEN_CLICKED, bundle)
            Timber.d(
                "Analytics screen_clicked logged: screen_name=%s, action=%s, component_type=%s, component_name=%s",
                screenName, action, componentType, componentName
            )
        } catch (e: Exception) {
            Timber.e(e, "Error logging screen_clicked event")
        }
    }

    private fun attachCommonParameters(bundle: Bundle) {
        cachedDeviceParams.forEach { (key, value) ->
            bundle.putString(key, value)
        }

        val (networkType, networkConnected) = getNetworkStatus()
        bundle.putString(AnalyticsParams.NETWORK_TYPE, networkType)
        bundle.putBoolean(AnalyticsParams.NETWORK_CONNECTED, networkConnected)

        val isAuthenticated =
            sharedPref.getString(SharedPrefConstants.KEY_ACCESS_TOKEN, "")?.isNotBlank() == true
        bundle.putString(
            AnalyticsParams.USER_STATUS,
            if (isAuthenticated) "authenticated" else "unauthenticated"
        )
    }

    private fun getNetworkStatus(): Pair<String, Boolean> {
        val cm = connectivityManager ?: return Pair("unknown", false)
        val activeNetwork = cm.activeNetwork ?: return Pair("none", false)
        val capabilities = cm.getNetworkCapabilities(activeNetwork) ?: return Pair("none", false)
        val isConnected = capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)

        val networkType = when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ethernet"
            else -> "unknown"
        }
        return Pair(networkType, isConnected)
    }
}
