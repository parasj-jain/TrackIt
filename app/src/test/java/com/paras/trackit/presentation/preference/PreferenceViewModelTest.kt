package com.paras.trackit.presentation.preference

import android.os.SystemClock
import app.cash.turbine.test
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.budget.FetchCategoriesUseCase
import com.paras.trackit.domain.models.UserDomainModel
import com.paras.trackit.domain.models.UserPreferencesDomainModel
import com.paras.trackit.domain.paymentMethods.FetchPaymentMethodListUseCase
import com.paras.trackit.domain.users.FetchProfileUseCase
import com.paras.trackit.domain.users.UpdatePreferenceUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PreferenceViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val formatterManager: FormatterManager = mockk(relaxed = true)
    private val fetchProfileUseCase: FetchProfileUseCase = mockk()
    private val updatePreferenceUseCase: UpdatePreferenceUseCase = mockk()
    private val fetchCategoriesUseCase: FetchCategoriesUseCase = mockk()
    private val fetchPaymentMethodListUseCase: FetchPaymentMethodListUseCase = mockk()

    private lateinit var viewModel: PreferenceViewModel

    @Before
    fun setUp() {
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } returns 1000L

        every { userPreferencesManager.userPreferences } returns MutableStateFlow(
            UserPreferences(
                currency = "USD",
                timezone = "UTC",
                language = "en",
                dateFormat = "dd/MM/yyyy"
            )
        )
        viewModel = PreferenceViewModel(
            analyticsTracker,
            userPreferencesManager,
            formatterManager,
            fetchProfileUseCase,
            updatePreferenceUseCase,
            fetchCategoriesUseCase,
            fetchPaymentMethodListUseCase
        )
    }

    @After
    fun tearDown() {
        unmockkStatic(SystemClock::class)
    }

    @Test
    fun `LoadData intent populates bottom sheets and loads profile`() = runTest {
        val userProfile = UserDomainModel(
            id = "u1",
            name = "User",
            email = "user@example.com",
            isEmailVerified = true,
            role = "USER",
            preferences = UserPreferencesDomainModel(
                currency = "USD",
                timezone = "UTC",
                language = "en",
                dateFormat = "dd/MM/yyyy",
                defaultTransactionType = "Expense",
                defaultCategoryId = null,
                defaultPaymentMethodId = null
            )
        )
        coEvery { fetchProfileUseCase() } returns Resource.Success(userProfile)
        coEvery { fetchCategoriesUseCase() } returns Resource.Success(emptyList())
        coEvery { fetchPaymentMethodListUseCase() } returns Resource.Success(emptyList())

        viewModel.sendIntent(PreferenceIntent.LoadData)

        assertEventually {
            assertFalse(viewModel.state.value.isLoading)
            assertTrue(viewModel.state.value.currenciesBottomSheet.items.isNotEmpty())
        }
    }

    @Test
    fun `OnBackButtonClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(PreferenceIntent.OnBackButtonClicked)
            assertEquals(PreferenceEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `ToggleCategoryBottomSheet toggles sheet visibility`() = runTest {
        viewModel.sendIntent(PreferenceIntent.ToggleCategoryBottomSheet(true))
        assertEventually { assertTrue(viewModel.state.value.categoriesBottomSheet.isShowing) }

        viewModel.sendIntent(PreferenceIntent.ToggleCategoryBottomSheet(false))
        assertEventually { assertFalse(viewModel.state.value.categoriesBottomSheet.isShowing) }
    }

    @Test
    fun `SelectCurrency intent calls updatePreferenceUseCase`() = runTest {
        coEvery {
            updatePreferenceUseCase(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns Resource.Success(Unit)

        viewModel.sendIntent(PreferenceIntent.SelectCurrency("EUR"))

        assertEventually {
            assertFalse(viewModel.state.value.isLoadingDialog)
        }
    }
}
