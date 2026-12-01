package com.paras.trackit.presentation.tag.details

import androidx.paging.PagingData
import app.cash.turbine.test
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.domain.tags.DeleteTagUseCase
import com.paras.trackit.domain.tags.UpdateTagUseCase
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.testutil.MainDispatcherRule
import com.paras.trackit.testutil.assertEventually
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TagDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchAllTransactions: FetchAllTransactionsUseCase = mockk()
    private val updateTagUseCase: UpdateTagUseCase = mockk()
    private val deleteTagUseCase: DeleteTagUseCase = mockk()
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: TagDetailViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        every {
            fetchAllTransactions(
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
        } returns flowOf(PagingData.empty())

        viewModel = TagDetailViewModel(
            analyticsTracker,
            fetchAllTransactions,
            updateTagUseCase,
            deleteTagUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates state with tagId and tagName`() = runTest {
        viewModel.sendIntent(TagDetailIntent.LoadData("t1", "Groceries"))

        assertEventually {
            assertEquals("t1", viewModel.state.value.tagId)
            assertEquals("Groceries", viewModel.state.value.tagName)
        }
    }

    @Test
    fun `OnBackClicked intent emits NavigateBack effect`() = runTest {
        viewModel.effect.test {
            viewModel.sendIntent(TagDetailIntent.OnBackClicked)
            val effect = awaitItem()
            assertTrue(effect is TagDetailEffect.NavigateBack)
        }
    }

    @Test
    fun `OnDeleteClicked and DismissDeleteConfirmationDialog update dialog visibility`() = runTest {
        viewModel.sendIntent(TagDetailIntent.OnDeleteClicked)
        assertEventually { assertTrue(viewModel.state.value.showDeleteConfirmationDialog) }

        viewModel.sendIntent(TagDetailIntent.DismissDeleteConfirmationDialog)
        assertEventually { assertFalse(viewModel.state.value.showDeleteConfirmationDialog) }
    }

    @Test
    fun `OnDeleteConfirmClicked deletes tag and navigates back`() = runTest {
        coEvery { deleteTagUseCase("t1") } returns Resource.Success(true)

        viewModel.sendIntent(TagDetailIntent.LoadData("t1", "Groceries"))
        assertEventually { assertEquals("t1", viewModel.state.value.tagId) }

        viewModel.effect.test {
            viewModel.sendIntent(TagDetailIntent.OnDeleteConfirmClicked)

            val effect1 = awaitItem()
            val effect2 = awaitItem()

            assertTrue(effect1 is TagDetailEffect.ShowToast)
            assertTrue(effect2 is TagDetailEffect.NavigateBack)
        }
    }

    @Test
    fun `OnEditConfirmedClick updates tag name on success`() = runTest {
        val updatedTagModel = TagDomainModel(id = "t1", name = "Updated Groceries")
        coEvery { updateTagUseCase("t1", "Updated Groceries") } returns Resource.Success(
            updatedTagModel
        )

        viewModel.sendIntent(TagDetailIntent.LoadData("t1", "Groceries"))
        assertEventually { assertEquals("t1", viewModel.state.value.tagId) }

        viewModel.sendIntent(TagDetailIntent.TagUpdatedText("Updated Groceries"))
        assertEventually {
            assertEquals(
                "Updated Groceries",
                viewModel.state.value.updateTagDialogState.tag.text
            )
        }

        viewModel.effect.test {
            viewModel.sendIntent(TagDetailIntent.OnEditConfirmedClick)

            val effect = awaitItem()
            assertTrue(effect is TagDetailEffect.ShowToast)
        }

        assertEventually {
            assertEquals("Updated Groceries", viewModel.state.value.tagName)
        }
    }
}
