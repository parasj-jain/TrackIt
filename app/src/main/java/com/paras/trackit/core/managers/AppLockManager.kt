package com.paras.trackit.core.managers

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppLockManager @Inject constructor(
    private val userPreferencesManager: UserPreferencesManager,
    private val sharedPref: SharedPref
) : Application.ActivityLifecycleCallbacks {

    private var startedActivityCount = 0

    private val _isLocked = MutableStateFlow(false)
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityStarted(activity: Activity) {
        startedActivityCount++
        if (startedActivityCount == 1) {
            // App came to foreground
            if (isUserLoggedIn() && userPreferencesManager.userPreferences.value.isAppLockEnabled) {
                val prefs = userPreferencesManager.userPreferences.value
                val backgroundTimestamp =
                    sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L)
                if (shouldLock(prefs.autoLockDuration, backgroundTimestamp)) {
                    _isLocked.value = true
                }
            }
        }
    }

    override fun onActivityStopped(activity: Activity) {
        startedActivityCount--
        if (startedActivityCount == 0) {
            // App went to background
            if (isUserLoggedIn() && userPreferencesManager.userPreferences.value.isAppLockEnabled) {
                val timestamp = SystemClock.elapsedRealtime()
                sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, timestamp)
            }
        }
    }

    override fun onActivityPaused(activity: Activity) {
        if (startedActivityCount == 0 || startedActivityCount == 1) {
            if (isUserLoggedIn() && userPreferencesManager.userPreferences.value.isAppLockEnabled) {
                val current = sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L)
                if (current == 0L) {
                    sharedPref.putLong(
                        SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP,
                        SystemClock.elapsedRealtime()
                    )
                }
            }
        }
    }

    override fun onActivityResumed(activity: Activity) {
        sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}

    fun unlockApp() {
        _isLocked.value = false
        sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L)
    }

    private fun isUserLoggedIn(): Boolean {
        return sharedPref.getBoolean(SharedPrefConstants.KEY_IS_USER_LOGGED_IN, false)
    }

    private fun shouldLock(autoLockDuration: String, backgroundTime: Long): Boolean {
        if (backgroundTime == 0L) return false
        val elapsedMillis = SystemClock.elapsedRealtime() - backgroundTime
        val elapsedMinutes = elapsedMillis / (1000 * 60)

        val thresholdMinutes = when (autoLockDuration) {
            "Immediately", "0" -> 0L
            "After 1 minute", "1" -> 1L
            "After 5 minutes", "5" -> 5L
            "After 15 minutes", "15" -> 15L
            "After 30 minutes", "30" -> 30L
            "Never", "-1" -> return false
            else -> 5L
        }

        return elapsedMinutes >= thresholdMinutes
    }
}
