package com.paras.trackit.presentation.home

import app.cash.turbine.test
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.presentation.navigation.Route
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.every
import io.mockk.mockk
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
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Available())
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()
    private val userPreferencesManager: com.paras.trackit.core.managers.UserPreferencesManager =
        mockk(relaxed = true)

    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel =
            HomeViewModel(analyticsTracker, userPreferencesManager, networkConnectivityObserver)
    }

    @Test
    fun `initial state collects network state`() {
        assertEquals(NetworkState.Available(), viewModel.state.value.networkState)
        assertEquals(5, viewModel.navigationItems.size)
    }

    @Test
    fun `NavigateToAddExpense intent emits NavigateToAddExpense effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(HomeIntent.NavigateToAddExpense)
            assertEquals(HomeEffect.NavigateToAddExpense, awaitItem())
        }
    }

    @Test
    fun `ShowExitPopup and DismissExitPopup update state`() = runTest {
        viewModel.sendIntent(HomeIntent.ShowExitPopup)
        assertEventually {
            assertTrue(viewModel.state.value.isExitPopupVisible)
        }

        viewModel.sendIntent(HomeIntent.DismissExitPopup)
        assertEventually {
            assertFalse(viewModel.state.value.isExitPopupVisible)
        }
    }

    @Test
    fun `SelectTab updates selectedRoute`() = runTest {
        viewModel.sendIntent(HomeIntent.SelectTab(Route.Insight))
        assertEventually {
            assertEquals(Route.Insight, viewModel.state.value.selectedRoute)
        }
    }
}
