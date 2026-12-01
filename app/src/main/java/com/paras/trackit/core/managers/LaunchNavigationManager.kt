package com.paras.trackit.core.managers

import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.presentation.navigation.Route
import timber.log.Timber
import javax.inject.Inject

class LaunchNavigationManager @Inject constructor(
    private val sharedPref: SharedPref
) {

    private fun isOnboardingScreenLaunched(): Boolean {
        return sharedPref.getBoolean(SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN, false)
    }

    fun isUserLoggedIn(): Boolean {
        return sharedPref.getBoolean(SharedPrefConstants.KEY_IS_USER_LOGGED_IN, false)
    }

    fun setUserLoggedIn(loggedIn: Boolean) {
        Timber.d("setUserLoggedIn: %b", loggedIn)
        sharedPref.putBoolean(SharedPrefConstants.KEY_IS_USER_LOGGED_IN, loggedIn)
    }

    fun setOnboardingScreenLaunched(launched: Boolean) {
        Timber.d("setOnboardingScreenLaunched: %b", launched)
        sharedPref.putBoolean(SharedPrefConstants.KEY_IS_ONBOARDING_SCREEN_SHOWN, launched)
    }

    fun getInitialScreenRoute(): Route {
        val route = when {
            !isUserLoggedIn() -> {
                Route.Login
            }

            !isOnboardingScreenLaunched() -> {
                Route.Onboarding
            }

            isUserLoggedIn() && isOnboardingScreenLaunched() -> {
                Route.Home
            }

            else -> Route.Home
        }
        Timber.d("Determined initial screen route: %s", route)
        return route
    }

}