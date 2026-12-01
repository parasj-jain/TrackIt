package com.paras.trackit.core.managers

import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.presentation.navigation.Route
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LaunchNavigationManagerTest {

    private val sharedPref: SharedPref = mockk(relaxed = true)
    private lateinit var launchNavigationManager: LaunchNavigationManager

    @Before
    fun setUp() {
        launchNavigationManager = LaunchNavigationManager(sharedPref)
    }

    @Test
    fun `setUserLoggedIn saves value to shared preferences`() {
        launchNavigationManager.setUserLoggedIn(true)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_IS_USER_LOGGED_IN, true) }

        launchNavigationManager.setUserLoggedIn(false)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_IS_USER_LOGGED_IN, false) }
    }

    @Test
    fun `setOnboardingScreenLaunched saves value to shared preferences`() {
        launchNavigationManager.setOnboardingScreenLaunched(true)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN, true) }

        launchNavigationManager.setOnboardingScreenLaunched(false)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN, false) }
    }

    @Test
    fun `getInitialScreenRoute returns Home when user logged in and onboarding launched`() {
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns true
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN,
                false
            )
        } returns true

        val route = launchNavigationManager.getInitialScreenRoute()
        assertEquals(Route.Home, route)
    }

    @Test
    fun `getInitialScreenRoute returns Login when splash is launched but user not logged in`() {
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns false
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN,
                false
            )
        } returns true

        val route = launchNavigationManager.getInitialScreenRoute()
        assertEquals(Route.Login, route)
    }

    @Test
    fun `getInitialScreenRoute returns Onboarding when splash and login are done but onboarding is not`() {
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns true
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN,
                false
            )
        } returns false

        val route = launchNavigationManager.getInitialScreenRoute()
        assertEquals(Route.Onboarding, route)
    }

    @Test
    fun `getInitialScreenRoute returns Home when splash, login, and onboarding are all done`() {
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns true
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN,
                false
            )
        } returns true

        val route = launchNavigationManager.getInitialScreenRoute()
        assertEquals(Route.Home, route)
    }
}
