package com.paras.trackit.presentation.authentication.forgot

import app.cash.turbine.test
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.domain.core.ValidatorUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val validatorUseCase: ValidatorUseCase = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)

    private lateinit var viewModel: ForgotPasswordViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns MutableStateFlow(NetworkState.Available())
        viewModel =
            ForgotPasswordViewModel(
                analyticsTracker,
                firebaseAuth,
                validatorUseCase,
                networkConnectivityObserver
            )
    }

    @Test
    fun `UpdateEmail intent updates email state`() = runTest {
        viewModel.sendIntent(ForgotPasswordIntent.UpdateEmail("test@example.com"))

        assertEventually {
            assertEquals("test@example.com", viewModel.state.value.email.text)
        }
    }

    @Test
    fun `BackToLogin intent emits NavigateToLogin effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(ForgotPasswordIntent.BackToLogin)
            assertEquals(ForgotPasswordEffect.NavigateToLogin, awaitItem())
        }
    }
}
