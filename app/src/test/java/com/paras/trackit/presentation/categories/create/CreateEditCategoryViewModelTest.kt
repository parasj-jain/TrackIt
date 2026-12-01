package com.paras.trackit.presentation.categories.create

import app.cash.turbine.test
import com.paras.trackit.R
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.domain.categories.CreateCategoryUseCase
import com.paras.trackit.domain.categories.FetchCategoryDetailUseCase
import com.paras.trackit.domain.categories.UpdateCategoryUseCase
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.repositories.CategoryRepository
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CreateEditCategoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val categoryRepository: CategoryRepository = mockk(relaxed = true)
    private val createCategoryUseCase: CreateCategoryUseCase =
        CreateCategoryUseCase(categoryRepository)
    private val fetchCategoryDetailUseCase: FetchCategoryDetailUseCase = mockk(relaxed = true)
    private val updateCategoryUseCase: UpdateCategoryUseCase = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk(relaxed = true)

    private lateinit var viewModel: CreateEditCategoryViewModel

    @Before
    fun setUp() {
        viewModel = CreateEditCategoryViewModel(
            analyticsTracker,
            createCategoryUseCase,
            fetchCategoryDetailUseCase,
            updateCategoryUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `CreateButtonClicked with empty inputs emits SnackBar effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(CreateCategoryIntent.CreateButtonClicked(null))

            assertEventually {
                assertEquals(
                    R.string.error_category_name_empty,
                    viewModel.state.value.categoryName.errorMessage?.value
                )
            }
        }
    }

    @Test
    fun `CreateButtonClicked with valid inputs calls use case`() = runTest {
        val dummyCategory =
            CategoryDomainModel("c1", "Snacks", "EXPENSE", "Evening snacks", null, "$0")
        coEvery {
            categoryRepository.createCategory(any(), any(), any())
        } returns Resource.Success(dummyCategory)

        viewModel.sendIntent(CreateCategoryIntent.CategoryNameChanged("Snacks"))
        viewModel.sendIntent(CreateCategoryIntent.CategoryDescriptionChanged("Evening snacks"))
        testScheduler.advanceUntilIdle()

        viewModel.sendIntent(CreateCategoryIntent.CreateButtonClicked(null))
        testScheduler.advanceUntilIdle()

        assertEventually {
            coVerify { categoryRepository.createCategory(any(), any(), any()) }
        }
    }
}
