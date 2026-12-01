package com.paras.trackit.presentation.categories.details

import app.cash.turbine.test
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.domain.categories.DeleteCategoryUseCase
import com.paras.trackit.domain.categories.FetchCategoryDetailPageUseCase
import com.paras.trackit.domain.models.CategoryDetailDomainModel
import com.paras.trackit.domain.models.CategoryOverviewDomainModel
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchCategoryDetailPageUseCase: FetchCategoryDetailPageUseCase = mockk()
    private val fetchAllTransactions: FetchAllTransactionsUseCase = mockk()
    private val deleteCategoryUseCase: DeleteCategoryUseCase = mockk()
    private val formatterManager: FormatterManager = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: CategoryDetailViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        
        viewModel = CategoryDetailViewModel(
            analyticsTracker,
            fetchAllTransactions,
            fetchCategoryDetailPageUseCase,
            deleteCategoryUseCase,
            formatterManager,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates state on success`() = runTest {
        val detail = CategoryDetailDomainModel(
            overview = CategoryOverviewDomainModel(
                "c1",
                "Food",
                TransactionType.Expense.type,
                "icon.png",
                "Food desc"
            ),
            graphData = emptyList(),
            budgets = emptyList()
        )
        coEvery { fetchCategoryDetailPageUseCase("c1") } returns Resource.Success(detail)

        viewModel.sendIntent(CategoryDetailIntent.LoadData("c1"))

        assertEventually {
            assertEquals("c1", viewModel.state.value.categoryId)
            assertEquals("Food", viewModel.state.value.categoryName)
            assertEquals("icon.png", viewModel.state.value.categoryIconUrl)
            assertEquals("Food desc", viewModel.state.value.categoryDescription)
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(null, viewModel.state.value.errorMessage)
        }
    }

    @Test
    fun `LoadData intent sets error state on failure`() = runTest {
        coEvery { fetchCategoryDetailPageUseCase("c1") } returns Resource.Error(ErrorResponse(error = "Category not found"))

        viewModel.sendIntent(CategoryDetailIntent.LoadData("c1"))

        assertEventually {
            assertEquals("Category not found", viewModel.state.value.errorMessage?.formattedValue)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `OnBackPressed intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(CategoryDetailIntent.OnBackPressed)
            assertEquals(CategoryDetailEffect.NavigateBack, awaitItem())
        }
    }
}
