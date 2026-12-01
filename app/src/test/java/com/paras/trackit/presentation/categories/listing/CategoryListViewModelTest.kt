package com.paras.trackit.presentation.categories.listing

import app.cash.turbine.test
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.domain.categories.FetchCategoryListUseCase
import com.paras.trackit.domain.models.CategoryDomainModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchAllCategoryListUseCase: FetchCategoryListUseCase = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: CategoryListViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel = CategoryListViewModel(
            analyticsTracker,
            fetchAllCategoryListUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent loads categories and filters UI categories on success`() = runTest {
        val categories = listOf(
            CategoryDomainModel("c1", "Food", "EXPENSE", "Desc", null, "$100"),
            CategoryDomainModel("c2", "Salary", "INCOME", "Desc", null, "$1000")
        )
        coEvery { fetchAllCategoryListUseCase() } returns Resource.Success(categories)

        viewModel.sendIntent(CategoryIntent.LoadData)

        assertEventually {
            assertEquals(categories, viewModel.state.value.categories)
            assertEquals(1, viewModel.state.value.uiCategories.size)
            assertEquals("c1", viewModel.state.value.uiCategories.first().id)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `LoadData intent sets error on failure`() = runTest {
        coEvery { fetchAllCategoryListUseCase() } returns Resource.Error(ErrorResponse(error = "Error loading list"))

        viewModel.sendIntent(CategoryIntent.LoadData)

        assertEventually {
            assertEquals("Error loading list", viewModel.state.value.errorMessage?.formattedValue)
            assertFalse(viewModel.state.value.isLoading)
        }
    }

    @Test
    fun `OnTypeSelected updates selected type and filters uiCategories`() = runTest {
        val categories = listOf(
            CategoryDomainModel("c1", "Food", "EXPENSE", "Desc", null, "$100"),
            CategoryDomainModel("c2", "Salary", "INCOME", "Desc", null, "$1000")
        )
        coEvery { fetchAllCategoryListUseCase() } returns Resource.Success(categories)
        viewModel.sendIntent(CategoryIntent.LoadData)

        viewModel.sendIntent(CategoryIntent.OnTypeSelected("INCOME"))

        assertEventually {
            assertEquals("INCOME", viewModel.state.value.selectedType)
            assertEquals(1, viewModel.state.value.uiCategories.size)
            assertEquals("c2", viewModel.state.value.uiCategories.first().id)
        }
    }

    @Test
    fun `Category navigation intents emit expected effects`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(CategoryIntent.OnCategoryClick("c1"))
            val effect1 = awaitItem()
            assertTrue(effect1 is CategoryEffect.NavigateToCategoryDetail)
            assertEquals("c1", (effect1 as CategoryEffect.NavigateToCategoryDetail).categoryId)

            viewModel.sendIntent(CategoryIntent.OnAddCategoryClick)
            assertEquals(CategoryEffect.NavigateToAddCategory, awaitItem())
        }
    }
}
