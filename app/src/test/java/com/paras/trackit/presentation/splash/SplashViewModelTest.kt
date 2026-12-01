package com.paras.trackit.presentation.splash

import app.cash.turbine.test
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.domain.users.FetchProfileUseCase
import com.paras.trackit.presentation.navigation.Route
import com.paras.trackit.testutil.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SplashViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchProfileUseCase: FetchProfileUseCase = mockk(relaxed = true)
    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)

    private lateinit var viewModel: SplashViewModel

    @Before
    fun setUp() {
        every { launchNavigationManager.isUserLoggedIn() } returns false
        every { launchNavigationManager.getInitialScreenRoute() } returns Route.Login
        viewModel =
            SplashViewModel(
                analyticsTracker,
                fetchProfileUseCase,
                launchNavigationManager,
                userPreferencesManager
            )
    }

    @Test
    fun `LoadData intent emits Navigate effect with initial screen route`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(SplashIntent.LoadData)
            val effect = awaitItem()
            assertEquals(SplashEffect.Navigate(Route.Login), effect)
        }
    }
}
