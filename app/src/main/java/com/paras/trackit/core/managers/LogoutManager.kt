package com.paras.trackit.core.managers

import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import okhttp3.Cache
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LogoutManager @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val launchNavigationManager: LaunchNavigationManager,
    private val userPreferencesManager: UserPreferencesManager,
    private val sharedPref: SharedPref,
    private val cache: Cache
) {
    fun performLogout() {
        launchNavigationManager.setUserLoggedIn(false)
        userPreferencesManager.clearPreferences()
        sharedPref.removeKey(SharedPrefConstants.KEY_ACCESS_TOKEN)
        sharedPref.removeKey(SharedPrefConstants.KEY_REFRESH_TOKEN)
        try {
            cache.evictAll()
            Timber.d("OkHttp cache evicted successfully on logout")
        } catch (e: Exception) {
            Timber.e(e, "Failed to evict OkHttp cache on logout")
        }
        try {
            firebaseAuth.signOut()
        } catch (e: Exception) {
            Timber.e(e, "Failed to sign out from Firebase")
        }
    }
}
