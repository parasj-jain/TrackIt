package com.paras.trackit.presentation.security

import app.cash.turbine.test
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SecurityViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private lateinit var viewModel: SecurityViewModel

    @Before
    fun setUp() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(
            UserPreferences(isAppLockEnabled = true, autoLockDuration = "5")
        )
        viewModel = SecurityViewModel(analyticsTracker, userPreferencesManager)
    }

    @Test
    fun `LoadData intent populates security state and auto lock items`() = runTest {
        viewModel.sendIntent(SecurityIntent.LoadData)

        assertEventually {
            val state = viewModel.state.value
            assertTrue(state.isAppLockEnabled)
            assertEquals(6, state.autoLockBottomSheet.items.size)
        }
    }

    @Test
    fun `BackClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(SecurityIntent.BackClicked)
            assertEquals(SecurityEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `ToggleAppLock intent updates app lock setting`() = runTest {
        viewModel.sendIntent(SecurityIntent.ToggleAppLock(false))

        assertEventually {
            assertFalse(viewModel.state.value.isAppLockEnabled)
            verify { userPreferencesManager.updateAppLockEnabled(false) }
        }
    }

    @Test
    fun `AutoLockClicked and DismissBottomSheet toggle bottom sheet visibility`() = runTest {
        viewModel.sendIntent(SecurityIntent.AutoLockClicked)
        assertEventually { assertTrue(viewModel.state.value.autoLockBottomSheet.isShowing) }

        viewModel.sendIntent(SecurityIntent.DismissBottomSheet)
        assertEventually { assertFalse(viewModel.state.value.autoLockBottomSheet.isShowing) }
    }

    @Test
    fun `SelectAutoLockDuration intent updates auto lock duration`() = runTest {
        viewModel.sendIntent(SecurityIntent.LoadData)
        viewModel.sendIntent(SecurityIntent.SelectAutoLockDuration("15"))

        assertEventually {
            verify { userPreferencesManager.updateAutoLockDuration("15") }
            assertFalse(viewModel.state.value.autoLockBottomSheet.isShowing)
        }
    }
}
