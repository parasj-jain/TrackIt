package com.paras.trackit.presentation.transactions.listing

import com.paras.trackit.R
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.managers.UserPreferencesManager
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.AmountFilterModel
import com.paras.trackit.domain.models.DateFilterModel
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.domain.transaction.LoadTransactionFilterUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TransactionListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchAllTransactionsUseCase: FetchAllTransactionsUseCase = mockk()
    private val loadTransactionFilterUseCase: LoadTransactionFilterUseCase = mockk()
    private val formatterManager: FormatterManager = mockk(relaxed = true)
    private val userPreferencesManager: UserPreferencesManager = mockk()

    private lateinit var viewModel: TransactionListViewModel

    @Before
    fun setUp() {
        val userPrefsFlow =
            kotlinx.coroutines.flow.MutableStateFlow(com.paras.trackit.core.managers.UserPreferences())
        every { userPreferencesManager.userPreferences } returns userPrefsFlow
        every {
            fetchAllTransactionsUseCase(
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any(),
                any()
            )
        } returns emptyFlow()

        viewModel = TransactionListViewModel(
            analyticsTracker,
            fetchAllTransactionsUseCase,
            loadTransactionFilterUseCase,
            formatterManager,
            userPreferencesManager
        )
    }

    @Test
    fun `LoadData intent loads filters and updates state correctly`() = runTest {
        val filterDomainModel = FilterDomainModel(
            dateFilter = DateFilterModel(from = 1600000000L, to = 1600000000L),
            amountFilter = AmountFilterModel(minAmount = 10.0, maxAmount = 100.0),
            typeFilter = "EXPENSE",
            categoryFilter = emptyList(),
            paymentMethodFilter = emptyList(),
            tags = emptyList()
        )

        every { formatterManager.formatDate(any()) } returns "Jan 1, 2021"
        every { formatterManager.formatAmount(any()) } returns "₹ 10"

        coEvery { loadTransactionFilterUseCase() } returns Resource.Success(filterDomainModel)

        viewModel.sendIntent(TransactionListIntent.LoadData)

        assertEventually {
            val state = viewModel.state.value
            assertFalse(state.isLoading)
            assertFalse(state.isError)
            assertEquals(filterDomainModel, state.appliedFilterDomainModel)

            // Check formatted filter state
            val filterState = state.filterState
            assertEquals("EXPENSE", filterState.typeFilter)
            assertEquals("Jan 1, 2021", filterState.dateFilter.from.formattedValue)
        }
    }

    @Test
    fun `OnDateFilterApplied sets correct date when from is earlier than to`() = runTest {
        // First set "From" popup visible
        viewModel.sendIntent(TransactionListIntent.OnFromDateClicked)
        viewModel.sendIntent(TransactionListIntent.OnDateFilterApplied(1000L))

        // Then set "To" popup visible
        viewModel.sendIntent(TransactionListIntent.OnToDateClicked)
        viewModel.sendIntent(TransactionListIntent.OnDateFilterApplied(2000L))

        assertEventually {
            val filterState = viewModel.state.value.filterState
            assertEquals(1000L, filterState.dateFilter.from.value)
            assertEquals(2000L, filterState.dateFilter.to.value)
            assertNull(filterState.dateFilter.errorResId)
        }
    }

    @Test
    fun `OnDateFilterApplied sets error when from is later than to`() = runTest {
        // First set "From" popup visible
        viewModel.sendIntent(TransactionListIntent.OnFromDateClicked)
        viewModel.sendIntent(TransactionListIntent.OnDateFilterApplied(2000L))

        // Then set "To" popup visible
        viewModel.sendIntent(TransactionListIntent.OnToDateClicked)
        viewModel.sendIntent(TransactionListIntent.OnDateFilterApplied(1000L))

        assertEventually {
            val filterState = viewModel.state.value.filterState
            assertEquals(2000L, filterState.dateFilter.from.value)
            assertEquals(1000L, filterState.dateFilter.to.value)
            assertEquals(R.string.error_filter_date_invalid, filterState.dateFilter.errorResId)
        }
    }

    @Test
    fun `OnAmountFilterApplied sets error when min is greater than max`() = runTest {
        viewModel.sendIntent(TransactionListIntent.OnAmountFilterApplied(min = 100.0, max = 50.0))

        assertEventually {
            val filterState = viewModel.state.value.filterState
            assertEquals(100.0, filterState.amountFilter.minAmount?.value)
            assertEquals(50.0, filterState.amountFilter.maxAmount?.value)
            assertEquals(R.string.error_filter_amount_invalid, filterState.amountFilter.errorResId)
        }
    }

    @Test
    fun `ApplyFilter updates appliedFilterDomainModel and hides filter view when valid`() =
        runTest {
            viewModel.sendIntent(TransactionListIntent.ShowFilterView)
        viewModel.sendIntent(TransactionListIntent.OnTypeFilterApplied("INCOME"))
            viewModel.sendIntent(TransactionListIntent.ApplyFilter)

        assertEventually {
            val state = viewModel.state.value
            assertFalse(state.isFilterShowing)
            assertEquals("INCOME", state.appliedFilterDomainModel?.typeFilter)
        }
    }

    @Test
    fun `ClearTypeFilter clears type filter correctly`() = runTest {
        viewModel.sendIntent(TransactionListIntent.OnTypeFilterApplied("EXPENSE"))
        viewModel.sendIntent(TransactionListIntent.ApplyFilter)

        assertEventually {
            assertEquals("EXPENSE", viewModel.state.value.appliedFilterDomainModel?.typeFilter)
        }

        viewModel.sendIntent(TransactionListIntent.ClearTypeFilter(clearApplied = true))

        assertEventually {
            val state = viewModel.state.value
            assertNull(state.filterState.typeFilter)
            assertNull(state.appliedFilterDomainModel?.typeFilter)
        }
    }

    @Test
    fun `ToggleSearch toggles search visibility and clears query when hiding`() = runTest {
        viewModel.sendIntent(TransactionListIntent.ToggleSearch)
        assertEventually {
            assertTrue(viewModel.state.value.isSearchVisible)
        }

        viewModel.sendIntent(TransactionListIntent.OnSearchQueryChanged("Coffee"))
        assertEventually {
            assertEquals("Coffee", viewModel.state.value.searchQuery)
        }

        viewModel.sendIntent(TransactionListIntent.ToggleSearch)
        assertEventually {
            assertFalse(viewModel.state.value.isSearchVisible)
            assertEquals("", viewModel.state.value.searchQuery)
        }
    }

    @Test
    fun `ClearSearchQuery clears the search query`() = runTest {
        viewModel.sendIntent(TransactionListIntent.OnSearchQueryChanged("Lunch"))
        assertEventually {
            assertEquals("Lunch", viewModel.state.value.searchQuery)
        }

        viewModel.sendIntent(TransactionListIntent.ClearSearchQuery)
        assertEventually {
            assertEquals("", viewModel.state.value.searchQuery)
        }
    }
}
