package com.paras.trackit.presentation.profile

import app.cash.turbine.test
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.paras.trackit.core.managers.LogoutManager
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val logoutManager: LogoutManager = mockk(relaxed = true)
    private val firebaseAuth: FirebaseAuth = mockk(relaxed = true)

    private lateinit var viewModel: ProfileViewModel

    @Before
    fun setUp() {
        viewModel = ProfileViewModel(analyticsTracker, logoutManager, firebaseAuth)
    }

    @Test
    fun `FetchProfile intent populates state from currentUser`() = runTest {
        val user: FirebaseUser = mockk(relaxed = true)
        val uri: android.net.Uri = mockk(relaxed = true)
        every { uri.path } returns "/path/to/image.jpg"
        every { user.displayName } returns "Paras"
        every { user.email } returns "paras@example.com"
        every { user.isEmailVerified } returns true
        every { user.photoUrl } returns uri
        every { firebaseAuth.currentUser } returns user

        viewModel.sendIntent(ProfileIntent.FetchProfile)

        assertEventually {
            assertEquals("Paras", viewModel.state.value.name)
            assertEquals("paras@example.com", viewModel.state.value.email)
            assertTrue(viewModel.state.value.emailVerified)
            assertEquals("/path/to/image.jpg", viewModel.state.value.profileImage)
        }
    }

    @Test
    fun `Navigation intents emit corresponding effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(ProfileIntent.PreferenceClicked)
            assertEquals(ProfileEffect.NavigateToPreference, awaitItem())

            viewModel.sendIntent(ProfileIntent.CategoriesClicked)
            assertEquals(ProfileEffect.NavigateToCategories, awaitItem())

            viewModel.sendIntent(ProfileIntent.PaymentMethodsClicked)
            assertEquals(ProfileEffect.NavigateToPaymentMethods, awaitItem())

            viewModel.sendIntent(ProfileIntent.BudgetsClicked)
            assertEquals(ProfileEffect.NavigateToBudgets, awaitItem())

            viewModel.sendIntent(ProfileIntent.TagsClicked)
            assertEquals(ProfileEffect.NavigateToTags, awaitItem())

            viewModel.sendIntent(ProfileIntent.SmartFeaturesClicked)
            assertEquals(ProfileEffect.NavigateToSmartFeatures, awaitItem())

            viewModel.sendIntent(ProfileIntent.AppearanceClicked)
            assertEquals(ProfileEffect.NavigateToAppearance, awaitItem())

            viewModel.sendIntent(ProfileIntent.SecurityClicked)
            assertEquals(ProfileEffect.NavigateToSecurity, awaitItem())

            viewModel.sendIntent(ProfileIntent.HelpAndSupportClicked)
            assertEquals(ProfileEffect.NavigateToHelpAndSupport, awaitItem())

            viewModel.sendIntent(ProfileIntent.AboutClicked)
            assertEquals(ProfileEffect.NavigateToAbout, awaitItem())
        }
    }

    @Test
    fun `SignOutClicked and LogoutCancelled show and hide logout sheet`() = runTest {
        viewModel.sendIntent(ProfileIntent.SignOutClicked)
        assertEventually { assertTrue(viewModel.state.value.signOutBottomSheetVisible) }

        viewModel.sendIntent(ProfileIntent.LogoutCancelled)
        assertEventually { assertFalse(viewModel.state.value.signOutBottomSheetVisible) }
    }

    @Test
    fun `LogoutConfirmed performs logout`() = runTest {
        viewModel.sendIntent(ProfileIntent.LogoutConfirmed)

        assertEventually {
            verify { logoutManager.performLogout() }
            assertFalse(viewModel.state.value.signOutBottomSheetVisible)
        }
    }
}
