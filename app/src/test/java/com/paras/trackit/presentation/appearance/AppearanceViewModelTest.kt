package com.paras.trackit.presentation.appearance

import app.cash.turbine.test
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.managers.UserPreferences
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.domain.users.UpdatePreferenceUseCase
import com.paras.trackit.testutil.MainDispatcherRule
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
class AppearanceViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: AnalyticsTracker = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val updatePreferenceUseCase: UpdatePreferenceUseCase = mockk(relaxed = true)

    private lateinit var viewModel: AppearanceViewModel

    @Before
    fun setUp() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(UserPreferences())
        viewModel =
            AppearanceViewModel(analyticsTracker, userPreferencesManager, updatePreferenceUseCase)
    }

    @Test
    fun `OnBackButtonClicked emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AppearanceIntent.OnBackButtonClicked)
            assertEquals(AppearanceEffect.NavigateBack, awaitItem())
        }
    }
}
