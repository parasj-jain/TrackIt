package com.paras.trackit.presentation.helpsupport

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.testutil.MainDispatcherRule
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HelpSupportViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private lateinit var viewModel: HelpSupportViewModel

    @Before
    fun setUp() {
        viewModel = HelpSupportViewModel(analyticsTracker)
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
            viewModel.sendIntent(HelpSupportIntent.OnBackButtonClicked)
            assertEquals(HelpSupportEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with FAQS emits NavigateToFaq effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(HelpSupportIntent.OnOptionClicked(HelpSupportItemType.FAQS))
            assertEquals(HelpSupportEffect.NavigateToFaq, awaitItem())
        }
    }

    @Test
    fun `OnOptionClicked with Contact Support emits OpenSupportEmail effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(HelpSupportIntent.OnOptionClicked(HelpSupportItemType.CONTACT_SUPPORT))
            assertEquals(
                HelpSupportEffect.OpenSupportEmail(SupportEmailType.CONTACT_SUPPORT),
                awaitItem()
            )
        }
    }

    @Test
    fun `OnOptionClicked with Report Problem emits OpenSupportEmail effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(HelpSupportIntent.OnOptionClicked(HelpSupportItemType.REPORT_PROBLEM))
            assertEquals(
                HelpSupportEffect.OpenSupportEmail(SupportEmailType.REPORT_PROBLEM),
                awaitItem()
            )
        }
    }

    @Test
    fun `OnOptionClicked with Suggest Feature emits OpenSupportEmail effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(HelpSupportIntent.OnOptionClicked(HelpSupportItemType.SUGGEST_FEATURE))
            assertEquals(
                HelpSupportEffect.OpenSupportEmail(SupportEmailType.SUGGEST_FEATURE),
                awaitItem()
            )
        }
    }
}
