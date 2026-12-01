package com.paras.trackit.presentation.security.changepassword

import app.cash.turbine.test
import com.google.firebase.auth.FirebaseAuth
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.domain.core.ValidatorUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val validatorUseCase: ValidatorUseCase = mockk(relaxed = true)

    private lateinit var viewModel: ChangePasswordViewModel

    @Before
    fun setUp() {
        viewModel = ChangePasswordViewModel(analyticsTracker, firebaseAuth, validatorUseCase)
    }

    @Test
    fun `BackClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(ChangePasswordIntent.BackClicked)
            assertEquals(ChangePasswordEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `Update password intents update state`() = runTest {
        viewModel.sendIntent(ChangePasswordIntent.UpdateCurrentPassword("pass1"))
        viewModel.sendIntent(ChangePasswordIntent.UpdateNewPassword("pass2"))
        viewModel.sendIntent(ChangePasswordIntent.UpdateConfirmNewPassword("pass2"))

        assertEventually {
            assertEquals("pass1", viewModel.state.value.currentPassword.text)
            assertEquals("pass2", viewModel.state.value.newPassword.text)
            assertEquals("pass2", viewModel.state.value.confirmNewPassword.text)
        }
    }

    @Test
    fun `Toggle password visibility intents update visibility state`() = runTest {
        viewModel.sendIntent(ChangePasswordIntent.ToggleCurrentPasswordVisibility)
        assertEventually { assertTrue(viewModel.state.value.isCurrentPasswordShowing) }

        viewModel.sendIntent(ChangePasswordIntent.ToggleNewPasswordVisibility)
        assertEventually { assertTrue(viewModel.state.value.isNewPasswordShowing) }

        viewModel.sendIntent(ChangePasswordIntent.ToggleConfirmPasswordVisibility)
        assertEventually { assertTrue(viewModel.state.value.isConfirmPasswordShowing) }
    }

    @Test
    fun `SubmitChangePassword shows warning toast when fields are blank`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(ChangePasswordIntent.SubmitChangePassword)
            val effect = awaitItem()
            assertTrue(effect is ChangePasswordEffect.ShowToast)
            assertEquals(ToastType.Warning, (effect as ChangePasswordEffect.ShowToast).toastType)
        }
    }
}
