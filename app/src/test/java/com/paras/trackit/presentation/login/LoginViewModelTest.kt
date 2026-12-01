package com.paras.trackit.presentation.login

import app.cash.turbine.test
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GetTokenResult
import com.paras.trackit.R
import com.paras.trackit.core.managers.GoogleSignInManager
import com.paras.trackit.core.managers.LaunchNavigationManager
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.SharedPrefConstants
import com.paras.trackit.domain.core.ValidatorUseCase
import com.paras.trackit.presentation.authentication.login.LoginEffect
import com.paras.trackit.presentation.authentication.login.LoginIntent
import com.paras.trackit.presentation.authentication.login.LoginViewModel
import com.paras.trackit.presentation.navigation.Route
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.Executor

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val validatorUseCase: ValidatorUseCase = mockk(relaxed = true)
    private val googleSignInManager: GoogleSignInManager = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: LoginViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel = LoginViewModel(
            analyticsTracker,
            firebaseAuth,
            validatorUseCase,
            googleSignInManager,
            sharedPref,
            launchNavigationManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `initial state is correct`() {
        val state = viewModel.state.value
        assertFalse(state.isLoading)
        assertEquals(EMPTY, state.email.text)
        assertEquals(EMPTY, state.password.text)
        assertFalse(state.isPasswordShowing)
    }

    @Test
    fun `UpdateEmail intent updates state email`() = runTest {
        viewModel.sendIntent(LoginIntent.UpdateEmail("new@email.com"))
        assertEventually {
            assertEquals("new@email.com", viewModel.state.value.email.text)
        }
    }

    @Test
    fun `UpdatePassword intent updates state password`() = runTest {
        viewModel.sendIntent(LoginIntent.UpdatePassword("newpass123"))
        assertEventually {
            assertEquals("newpass123", viewModel.state.value.password.text)
        }
    }

    @Test
    fun `TogglePasswordVisibility intent toggles visibility`() = runTest {
        assertFalse(viewModel.state.value.isPasswordShowing)
        viewModel.sendIntent(LoginIntent.TogglePasswordVisibility)
        assertEventually {
            assertTrue(viewModel.state.value.isPasswordShowing)
        }
    }

    @Test
    fun `Register intent emits NavigateToRegister effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(LoginIntent.Register)
            assertEquals(LoginEffect.NavigateToRegister, awaitItem())
        }
    }

    @Test
    fun `Login intent with invalid email and password sets errors`() = runTest {
        viewModel.sendIntent(LoginIntent.UpdateEmail("invalid-email"))
        viewModel.sendIntent(LoginIntent.UpdatePassword(""))

        val emailError: FormattedField<Int?> = FormattedField(EMPTY, R.string.error_email_invalid)
        val passwordError: FormattedField<Int?> =
            FormattedField(EMPTY, R.string.error_password_cannot_empty)

        every { validatorUseCase.validateEmail("invalid-email") } returns emailError
        every { validatorUseCase.validatePassword("") } returns passwordError

        viewModel.sendIntent(LoginIntent.Login)

        assertEventually {
            assertEquals(
                R.string.error_email_invalid,
                viewModel.state.value.email.errorMessage?.value
            )
            assertEquals(
                R.string.error_password_cannot_empty,
                viewModel.state.value.password.errorMessage?.value
            )
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `Login intent with valid credentials and successful auth logs user in`() = runTest {
        val email = "paras@gmail.com"
        val password = "password123"

        viewModel.sendIntent(LoginIntent.UpdateEmail(email))
        viewModel.sendIntent(LoginIntent.UpdatePassword(password))

        assertEventually {
            assertEquals(email, viewModel.state.value.email.text)
            assertEquals(password, viewModel.state.value.password.text)
        }

        every { validatorUseCase.validateEmail(email) } returns null
        every { validatorUseCase.validatePassword(password) } returns null
        every { launchNavigationManager.getInitialScreenRoute() } returns Route.Home

        val task: Task<AuthResult> = mockk(relaxed = true)
        val authResult: AuthResult = mockk(relaxed = true)
        val firebaseUser: FirebaseUser = mockk(relaxed = true)
        val tokenTask: Task<GetTokenResult> = mockk(relaxed = true)
        val tokenResult: GetTokenResult = mockk(relaxed = true)

        every { tokenResult.token } returns "user123"
        every { tokenTask.isSuccessful } returns true
        every { tokenTask.result } returns tokenResult
        every {
            tokenTask.addOnCompleteListener(any<com.google.android.gms.tasks.OnCompleteListener<GetTokenResult>>())
        } answers {
            val listener =
                firstArg<com.google.android.gms.tasks.OnCompleteListener<GetTokenResult>>()
            listener.onComplete(tokenTask)
            tokenTask
        }
        every {
            tokenTask.addOnCompleteListener(any<Executor>(), any())
        } answers {
            val listener =
                secondArg<com.google.android.gms.tasks.OnCompleteListener<GetTokenResult>>()
            listener.onComplete(tokenTask)
            tokenTask
        }
        every { firebaseUser.getIdToken(false) } returns tokenTask

        every { firebaseUser.uid } returns "user123"
        every { authResult.user } returns firebaseUser
        every { task.isSuccessful } returns true
        every { task.result } returns authResult

        every {
            task.addOnCompleteListener(any<Executor>(), any())
        } answers {
            val listener = secondArg<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>()
            listener.onComplete(task)
            task
        }
        every {
            task.addOnCompleteListener(any<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>())
        } answers {
            val listener = firstArg<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>()
            listener.onComplete(task)
            task
        }

        every { firebaseAuth.signInWithEmailAndPassword(email, password) } returns task

        viewModel.effect.test {
            viewModel.sendIntent(LoginIntent.Login)

            val effect1 = awaitItem()
            val effect2 = awaitItem()

            assertTrue(effect1 is LoginEffect.NavigateTo)
            assertEquals(Route.Home, (effect1 as LoginEffect.NavigateTo).route)
            assertTrue(effect2 is LoginEffect.ShowToast)
            assertEquals(ToastType.Success, (effect2 as LoginEffect.ShowToast).toastType)
        }

        assertEventually {
            verify { launchNavigationManager.setUserLoggedIn(true) }
            verify { sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, "user123") }
            assertNull(viewModel.state.value.email.errorMessage)
            assertNull(viewModel.state.value.password.errorMessage)
            assertFalse(viewModel.state.value.isLoading)
        }
    }
}
