package com.paras.trackit.presentation.register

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
import com.paras.trackit.presentation.authentication.register.RegisterEffect
import com.paras.trackit.presentation.authentication.register.RegisterIntent
import com.paras.trackit.presentation.authentication.register.RegisterViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.util.concurrent.Executor

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)
    private val validatorUseCase: ValidatorUseCase = mockk()
    private val googleSignInManager: GoogleSignInManager = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private val launchNavigationManager: LaunchNavigationManager = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel = RegisterViewModel(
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
        assertTrue(state.name.text.isEmpty())
        assertTrue(state.email.text.isEmpty())
        assertTrue(state.password.text.isEmpty())
    }

    @Test
    fun `UpdateName, UpdateEmail, UpdatePassword intents update state`() = runTest {
        viewModel.sendIntent(RegisterIntent.UpdateName("John"))
        viewModel.sendIntent(RegisterIntent.UpdateEmail("john@example.com"))
        viewModel.sendIntent(RegisterIntent.UpdatePassword("pass123"))

        assertEventually {
            assertEquals("John", viewModel.state.value.name.text)
            assertEquals("john@example.com", viewModel.state.value.email.text)
            assertEquals("pass123", viewModel.state.value.password.text)
        }
    }

    @Test
    fun `Login and CloseButtonClicked intents emit NavigateToLogin effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(RegisterIntent.Login)
            assertEquals(RegisterEffect.NavigateToLogin, awaitItem())

            viewModel.sendIntent(RegisterIntent.CloseButtonClicked)
            assertEquals(RegisterEffect.NavigateToLogin, awaitItem())
        }
    }

    @Test
    fun `Register intent with invalid input sets error fields`() = runTest {
        viewModel.sendIntent(RegisterIntent.UpdateName(""))
        viewModel.sendIntent(RegisterIntent.UpdateEmail("bademail"))
        viewModel.sendIntent(RegisterIntent.UpdatePassword(""))

        val nameError: FormattedField<Int?> =
            FormattedField(EMPTY, R.string.error_name_cannot_empty)
        val emailError: FormattedField<Int?> = FormattedField(EMPTY, R.string.error_email_invalid)
        val passwordError: FormattedField<Int?> =
            FormattedField(EMPTY, R.string.error_password_cannot_empty)

        every { validatorUseCase.validateName("") } returns nameError
        every { validatorUseCase.validateEmail("bademail") } returns emailError
        every { validatorUseCase.validatePassword("") } returns passwordError

        viewModel.sendIntent(RegisterIntent.Register)

        assertEventually {
            assertEquals(
                R.string.error_name_cannot_empty,
                viewModel.state.value.name.errorMessage?.value
            )
            assertEquals(
                R.string.error_email_invalid,
                viewModel.state.value.email.errorMessage?.value
            )
            assertEquals(
                R.string.error_password_cannot_empty,
                viewModel.state.value.password.errorMessage?.value
            )
        }
    }

    @Test
    fun `Register intent with valid input and success response navigates and shows toast`() =
        runTest {
            val name = "John"
            val email = "john@example.com"
            val password = "password123"

            viewModel.sendIntent(RegisterIntent.UpdateName(name))
            viewModel.sendIntent(RegisterIntent.UpdateEmail(email))
            viewModel.sendIntent(RegisterIntent.UpdatePassword(password))

            assertEventually {
                assertEquals(name, viewModel.state.value.name.text)
                assertEquals(email, viewModel.state.value.email.text)
                assertEquals(password, viewModel.state.value.password.text)
            }

            every { validatorUseCase.validateName(name) } returns null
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
                val listener =
                    secondArg<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>()
                listener.onComplete(task)
                task
            }
            every {
                task.addOnCompleteListener(any<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>())
            } answers {
                val listener =
                    firstArg<com.google.android.gms.tasks.OnCompleteListener<AuthResult>>()
                listener.onComplete(task)
                task
            }

            every { firebaseAuth.createUserWithEmailAndPassword(email, password) } returns task

            viewModel.effect.test {
                viewModel.sendIntent(RegisterIntent.Register)

                val effect1 = awaitItem()
                val effect2 = awaitItem()

                assertTrue(effect1 is RegisterEffect.NavigateTo)
                assertEquals(Route.Home, (effect1 as RegisterEffect.NavigateTo).route)
                assertTrue(effect2 is RegisterEffect.ShowToast)
                assertEquals(ToastType.Success, (effect2 as RegisterEffect.ShowToast).toastType)
            }

            assertEventually {
                verify { launchNavigationManager.setUserLoggedIn(true) }
                verify { sharedPref.putString(SharedPrefConstants.KEY_ACCESS_TOKEN, "user123") }
            }
        }
}
