package com.paras.trackit.presentation.about

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.testutil.MainDispatcherRule
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AboutViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: AnalyticsTracker = mockk(relaxed = true)
    private lateinit var viewModel: AboutViewModel

    @Before
    fun setUp() {
        viewModel = AboutViewModel(analyticsTracker)
    }

    @Test
    fun `initial state has default options and app details`() = runTest {
        val state = viewModel.state.value
        assertEquals(5, state.options.size)
        assertEquals(R.string.app_name, state.appName)
    }

    @Test
    fun `OnBackButtonClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnBackButtonClicked)
            assertEquals(AboutEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with WEBSITE emits OpenWebsite effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnOptionClicked(AboutItemType.WEBSITE))
            assertEquals(AboutEffect.OpenWebsite, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with PRIVACY_POLICY emits OpenPrivacyPolicy effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnOptionClicked(AboutItemType.PRIVACY_POLICY))
            assertEquals(AboutEffect.OpenPrivacyPolicy, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with TERMS_OF_SERVICE emits OpenTermsOfService effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnOptionClicked(AboutItemType.TERMS_OF_SERVICE))
            assertEquals(AboutEffect.OpenTermsOfService, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with SHARE_APP emits ShareApp effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnOptionClicked(AboutItemType.SHARE_APP))
            assertEquals(AboutEffect.ShareApp, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with RATE_APP emits RateApp effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(AboutIntent.OnOptionClicked(AboutItemType.RATE_APP))
            assertEquals(AboutEffect.RateApp, awaitItem())
        }
    }
}
