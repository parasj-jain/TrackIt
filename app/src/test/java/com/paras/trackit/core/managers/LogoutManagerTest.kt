package com.paras.trackit.core.managers

import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import okhttp3.Cache
import org.junit.Before
import org.junit.Test

class LogoutManagerTest {

    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private val cache: Cache = mockk(relaxed = true)

    private lateinit var logoutManager: LogoutManager

    @Before
    fun setUp() {
        logoutManager = LogoutManager(
            firebaseAuth,
            launchNavigationManager,
            userPreferencesManager,
            sharedPref,
            cache
        )
    }

    @Test
    fun `performLogout clears user session, preferences, tokens, cache and firebase auth`() {
        logoutManager.performLogout()

        verify { launchNavigationManager.setUserLoggedIn(false) }
        verify { userPreferencesManager.clearPreferences() }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_ACCESS_TOKEN) }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_REFRESH_TOKEN) }
        verify { cache.evictAll() }
        verify { firebaseAuth.signOut() }
    }

    @Test
    fun `performLogout handles exceptions in cache and firebase auth gracefully`() {
        every { cache.evictAll() } throws RuntimeException("Cache error")
        every { firebaseAuth.signOut() } throws RuntimeException("Auth error")

        logoutManager.performLogout()

        verify { launchNavigationManager.setUserLoggedIn(false) }
        verify { userPreferencesManager.clearPreferences() }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_ACCESS_TOKEN) }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_REFRESH_TOKEN) }
    }
}
