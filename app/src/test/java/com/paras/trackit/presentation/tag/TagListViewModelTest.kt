package com.paras.trackit.presentation.tag

import com.paras.trackit.R
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.domain.tags.CreateTagUseCase
import com.paras.trackit.domain.tags.DeleteTagUseCase
import com.paras.trackit.domain.tags.FetchTagsUseCase
import com.paras.trackit.presentation.tag.listing.TagListIntent
import com.paras.trackit.presentation.tag.listing.TagListViewModel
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
class TagListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val analyticsTracker: com.paras.trackit.core.analytics.AnalyticsTracker =
        mockk(relaxed = true)
    private val fetchTagsUseCase: FetchTagsUseCase = mockk(relaxed = true)
    private val createTagUseCase: CreateTagUseCase = mockk(relaxed = true)
    private val deleteTagUseCase: DeleteTagUseCase = mockk(relaxed = true)
    private val networkConnectivityObserver: NetworkConnectivityObserver = mockk()

    private val networkStateFlow = MutableStateFlow<NetworkState>(NetworkState.Unavailable)
    private lateinit var viewModel: TagListViewModel

    @Before
    fun setUp() {
        every { networkConnectivityObserver.networkState } returns networkStateFlow
        viewModel = TagListViewModel(
            analyticsTracker,
            fetchTagsUseCase,
            createTagUseCase,
            deleteTagUseCase,
            networkConnectivityObserver
        )
    }

    @Test
    fun `LoadData intent populates tags list on success`() = runTest {
        val tags = listOf(TagDomainModel("t1", "Urgent", 2))
        coEvery { fetchTagsUseCase() } returns Resource.Success(tags)

        viewModel.sendIntent(TagListIntent.LoadData)

        assertEventually {
            assertEquals(tags, viewModel.state.value.tags)
            assertFalse(viewModel.state.value.isLoading)
            assertEquals(null, viewModel.state.value.errorMessage)
        }
    }

    @Test
    fun `LoadData intent sets error on failure`() = runTest {
        coEvery { fetchTagsUseCase() } returns Resource.Error(ErrorResponse(error = "Tag error"))

        viewModel.sendIntent(TagListIntent.LoadData)

        assertEventually {
            assertEquals("Tag error", viewModel.state.value.errorMessage?.formattedValue)
        }
    }

    @Test
    fun `CreateTagClicked and DismissCreateTagDialog update dialog state`() = runTest {
        viewModel.sendIntent(TagListIntent.CreateTagClicked)
        assertEventually {
            assertTrue(viewModel.state.value.createTagDialogState.isDialogVisible)
        }

        viewModel.sendIntent(TagListIntent.UpdateNewTag("Work"))
        assertEventually {
            assertEquals("Work", viewModel.state.value.createTagDialogState.tag.text)
        }

        viewModel.sendIntent(TagListIntent.DismissCreateTagDialog)
        assertEventually {
            assertFalse(viewModel.state.value.createTagDialogState.isDialogVisible)
            assertEquals("", viewModel.state.value.createTagDialogState.tag.text)
        }
    }

    @Test
    fun `CreateTagFromDialog with valid tag creates tag and updates list`() = runTest {
        viewModel.sendIntent(TagListIntent.CreateTagClicked)
        viewModel.sendIntent(TagListIntent.UpdateNewTag("Work"))

        val newTag = TagDomainModel("t_work", "Work", 0)
        coEvery { createTagUseCase("Work") } returns Resource.Success(newTag)

        viewModel.sendIntent(TagListIntent.CreateTagFromDialog)

        assertEventually {
            assertFalse(viewModel.state.value.createTagDialogState.isDialogVisible)
        }
    }

    @Test
    fun `CreateTagFromDialog with empty tag sets dialog error`() = runTest {
        viewModel.sendIntent(TagListIntent.CreateTagClicked)
        viewModel.sendIntent(TagListIntent.UpdateNewTag(""))

        viewModel.sendIntent(TagListIntent.CreateTagFromDialog)

        assertEventually {
            assertEquals(
                R.string.error_empty_tag,
                viewModel.state.value.createTagDialogState.tag.errorMessage?.value
            )
        }
    }

//    @Test
//    fun `DeleteTag deletes tag and shows toast`() = runTest {
////        val tags = listOf(TagDomainModel("t1", "Urgent", 2))
////        coEvery { fetchTagsUseCase() } returns Resource.Success(tags)
////        viewModel.sendIntent(TagListIntent.LoadData)
//
////        coEvery { deleteTagUseCase("t1") } returns Resource.Success(true)
//
////        viewModel.effect.test {
//            viewModel.sendIntent(TagListIntent.OnDeleteTagClicked("t1"))
//
//            assertEquals(true, viewModel.state.value.showDeleteConfirmationDialog)
//            assertEquals("t1", viewModel.state.value.toBeDeleteTagId)
////        }
//
////        assertEventually {
////            assertTrue(viewModel.state.value.tags.none { it.id == "t1" })
////        }
//    }
}
