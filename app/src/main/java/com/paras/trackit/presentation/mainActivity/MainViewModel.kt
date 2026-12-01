package com.paras.trackit.presentation.mainActivity

import androidx.lifecycle.viewModelScope
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.presentation.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val launchNavigationManager: LaunchNavigationManager,
    userPreferencesManager: UserPreferencesManager
) : BaseViewModel<MainState, MainIntent, MainEffect>() {

    val userPreferences: StateFlow<UserPreferences> = userPreferencesManager.userPreferences

    override fun initialState(): MainState {
        return MainState(Route.None)
    }

    override suspend fun handleIntent(intent: MainIntent) {
    }

    init {
        determineStartDestination()
    }

    private fun determineStartDestination() {
        viewModelScope.launch(Dispatchers.Main) {
            val route = launchNavigationManager.getInitialScreenRoute()
            setState {
                copy(startDestination = route)
            }
        }
    }
}
