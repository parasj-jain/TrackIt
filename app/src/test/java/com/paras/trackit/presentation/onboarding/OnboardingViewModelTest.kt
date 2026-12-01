package com.paras.trackit.presentation.onboarding

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OnboardingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private lateinit var viewModel: OnboardingViewModel

    @Before
    fun setUp() {
        viewModel = OnboardingViewModel(analyticsTracker, launchNavigationManager)
    }

    @Test
    fun `NextPage page 0 updates state to page 1`() = runTest {
        viewModel.sendIntent(OnboardingIntent.NextPage(0))

        assertEventually {
            assertEquals(1, viewModel.state.value.currentPage)
            assertTrue(viewModel.state.value.shouldShowSkip)
            assertEquals(R.string.next, viewModel.state.value.buttonText)
        }
    }

    @Test
    fun `NextPage page 1 updates state to page 2 and changes button text`() = runTest {
        viewModel.sendIntent(OnboardingIntent.NextPage(1))

        assertEventually {
            assertEquals(2, viewModel.state.value.currentPage)
            assertEquals(R.string.get_started, viewModel.state.value.buttonText)
        }
    }

    @Test
    fun `NextPage page 2 sets onboarding launched and navigates to home`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(OnboardingIntent.NextPage(2))

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            verify { launchNavigationManager.setOnboardingScreenLaunched(true) }
        }
    }

    @Test
    fun `Skip intent sets onboarding launched and navigates to home`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(OnboardingIntent.Skip)

            assertEquals(OnboardingEffect.NavigateToHome, awaitItem())
            verify { launchNavigationManager.setOnboardingScreenLaunched(true) }
        }
    }
}
