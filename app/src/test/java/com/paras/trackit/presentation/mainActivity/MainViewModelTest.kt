package com.paras.trackit.presentation.mainActivity

import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.presentation.navigation.Route
import com.paras.trackit.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)

    @Test
    fun `init determines start destination from launchNavigationManager`() = runTest {
        every { launchNavigationManager.getInitialScreenRoute() } returns Route.Home
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())

        val viewModel = MainViewModel(launchNavigationManager, userPreferencesManager)

        assertEquals(Route.Home, viewModel.state.value.startDestination)
    }
}
