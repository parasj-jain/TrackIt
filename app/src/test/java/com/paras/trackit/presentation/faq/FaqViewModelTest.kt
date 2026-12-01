package com.paras.trackit.presentation.faq

import android.content.Context
import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FaqViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val context: Context = mockk(relaxed = true)
    private lateinit var viewModel: FaqViewModel

    @Before
    fun setUp() {
        every { context.getString(any()) } answers { "Text for ${firstArg<Int>()}" }
        viewModel = FaqViewModel(analyticsTracker, context)
    }

    @Test
    fun `initialState loads static categories and FAQ items`() {
        val state = viewModel.state.value
        assertEquals(5, state.categories.size)
        assertEquals(10, state.faqItems.size)
        assertEquals(10, state.filteredItems.size)
    }

    @Test
    fun `OnBackButtonClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(FaqIntent.OnBackButtonClicked)
            assertEquals(FaqEffect.NavigateBack, awaitItem())
        }
    }

    @Test
    fun `OnCategorySelected filters items by category`() = runTest {
        viewModel.sendIntent(FaqIntent.OnCategorySelected(R.string.faq_category_general))

        assertEventually {
            val state = viewModel.state.value
            assertEquals(R.string.faq_category_general, state.selectedCategoryResId)
            assertEquals(2, state.filteredItems.size)
        }
    }

    @Test
    fun `OnFaqItemToggled toggles isExpanded for specified item`() = runTest {
        viewModel.sendIntent(FaqIntent.OnFaqItemToggled(1))

        assertEventually {
            val item = viewModel.state.value.filteredItems.find { it.id == 1 }
            assertTrue(item?.isExpanded == true)
        }
    }
}
