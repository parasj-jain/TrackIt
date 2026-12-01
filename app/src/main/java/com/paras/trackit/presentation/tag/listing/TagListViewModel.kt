package com.paras.trackit.presentation.tag.listing

import androidx.lifecycle.viewModelScope
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.tags.CreateTagUseCase
import com.paras.trackit.domain.tags.DeleteTagUseCase
import com.paras.trackit.domain.tags.FetchTagsUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TagListViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchTagsUseCase: FetchTagsUseCase,
    private val createTagUseCase: CreateTagUseCase,
    private val deleteTagUseCase: DeleteTagUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<TagListState, TagListIntent, TagListEffect>() {
    override fun initialState(): TagListState {
        return TagListState()
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: TagListIntent) {
        when (intent) {
            is TagListIntent.LoadData -> {
                setState { copy(isLoading = true) }
                loadData()
            }

            is TagListIntent.Refresh -> {
                setState { copy(isRefreshing = true) }
                loadData(isForceRefresh = true)
            }

            is TagListIntent.OnBackPressed -> {
                sendEffect(TagListEffect.NavigateBack)
            }

            is TagListIntent.OnDeleteTagClicked -> {
                setState {
                    copy(
                        showDeleteConfirmationDialog = true,
                        toBeDeleteTagId = intent.tagId
                    )
                }
            }

            is TagListIntent.DeleteTag -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_LIST_SCREEN,
                    action = "delete_tag_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_tag_button"
                )
                currentState().toBeDeleteTagId?.let {
                    deleteTag(it)
                }
            }

            is TagListIntent.DismissDeleteTagConfirmationDialog -> {
                setState {
                    copy(
                        showDeleteConfirmationDialog = false,
                        toBeDeleteTagId = null
                    )
                }
            }

            is TagListIntent.SetHasChanges -> {
                setState {
                    copy(
                        hasChanges = intent.hasChanges
                    )
                }
            }

            is TagListIntent.CreateTagClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_LIST_SCREEN,
                    action = "create_tag_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "create_tag_button"
                )
                setState {
                    copy(
                        createTagDialogState = currentState().createTagDialogState.copy(
                            isDialogVisible = true
                        )
                    )
                }
            }

            is TagListIntent.DismissCreateTagDialog -> {
                setState {
                    copy(
                        createTagDialogState = currentState().createTagDialogState.copy(
                            isDialogVisible = false,
                            tag = currentState().createTagDialogState.tag.copy(
                                text = EMPTY,
                                data = EMPTY
                            )
                        ),
                    )
                }
            }

            is TagListIntent.UpdateNewTag -> {
                setState {
                    copy(
                        createTagDialogState = currentState().createTagDialogState.copy(
                            tag = currentState().createTagDialogState.tag.copy(
                                text = intent.tag,
                                data = intent.tag,
                                errorMessage = currentState().createTagDialogState.tag.errorMessage.takeIf { intent.tag.isEmpty() }
                            )
                        ),
                    )
                }
            }

            is TagListIntent.CreateTagFromDialog -> {
                analyticsTracker.logScreenClicked(
                    screenName = "tag_list_screen",
                    action = "save_tag_clicked",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "save_tag_dialog_button"
                )
                currentState().createTagDialogState.tag.text.takeIf { it.isNotEmpty() }?.let {
                    createTag()
                } ?: run {
                    setState {
                        copy(
                            createTagDialogState = currentState().createTagDialogState.copy(
                                tag = currentState().createTagDialogState.tag.copy(
                                    errorMessage = FormattedField(EMPTY, R.string.error_empty_tag)
                                )
                            )
                        )
                    }
                }
            }

            is TagListIntent.OnTagClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = "tag_list_screen",
                    action = "tag_item_clicked",
                    componentType = AnalyticsComponentType.CARD,
                    componentName = intent.tagId
                )
                sendEffect(TagListEffect.NavigateToTagDetail(intent.tagId, intent.tagName))
            }
        }
    }

    private fun loadData(isForceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            if (!isForceRefresh &&
                (currentState().state is Resource.Success ||
                        currentState().state is Resource.Loading)
            ) {
                setState {
                    copy(
                        isLoading = false,
                        isRefreshing = false
                    )
                }
                return@launch
            }
            setState {
                copy(
                    errorMessage = null,
                    state = Resource.Loading()
                )
            }
            when (val result = fetchTagsUseCase()) {
                is Resource.Loading -> {

                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Error(result.error),
                            errorMessage = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.error_loading_tags_subtitle
                            )
                        )
                    }
                }

                is Resource.Success -> {
                    setState {
                        copy(
                            isLoading = false,
                            isRefreshing = false,
                            state = Resource.Success(Unit),
                            errorMessage = null,
                            tags = result.data
                        )
                    }
                }
            }
        }
    }

    private fun createTag() {
        viewModelScope.launch(Dispatchers.IO) {
            currentState().createTagDialogState.tag.text.takeIf { it.isNotEmpty() }?.let {
                setState {
                    copy(
                        isLoadingDialog = true,
                        createTagDialogState = currentState().createTagDialogState.copy(
                            tag = currentState().createTagDialogState.tag.copy(
                                errorMessage = null
                            )
                        )
                    )
                }
                when (val result = createTagUseCase(it)) {
                    is Resource.Success -> {
                        setState {
                            copy(
                                isLoadingDialog = false,
                                createTagDialogState = currentState().createTagDialogState.copy(
                                    isDialogVisible = false,
                                    tag = InputFieldState()
                                ),
                                hasChanges = true
                            )
                        }
                        loadData(true)
                        sendEffect(
                            TagListEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = EMPTY,
                                    value = R.string.tag_created_success
                                ),
                                toastType = ToastType.Success
                            )
                        )
                    }

                    is Resource.Error -> {
                        setState {
                            copy(
                                isLoadingDialog = false
                            )
                        }
                        sendEffect(
                            TagListEffect.ShowToast(
                                message = FormattedField(
                                    formattedValue = result.error.error ?: EMPTY,
                                    value = R.string.tag_created_failed
                                ),
                                toastType = ToastType.Error
                            )
                        )
                    }

                    is Resource.Loading -> {

                    }
                }
            }
        }
    }

    private fun deleteTag(tagId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true
                )
            }
            when (val result = deleteTagUseCase(tagId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            hasChanges = true,
                            toBeDeleteTagId = null,
                            showDeleteConfirmationDialog = false
                        )
                    }
                    sendEffect(
                        TagListEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = EMPTY,
                                value = R.string.tag_deleted_success
                            ),
                            toastType = ToastType.Success
                        )
                    )
                    loadData(true)
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            showDeleteConfirmationDialog = false
                        )
                    }
                    sendEffect(
                        TagListEffect.ShowToast(
                            message = FormattedField(
                                formattedValue = result.error.error ?: EMPTY,
                                value = R.string.tag_deleted_failed
                            ),
                            toastType = ToastType.Error
                        )
                    )
                }

                is Resource.Loading -> {

                }
            }
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                if (state is NetworkState.Available && currentState().state !is Resource.Success) {
                    loadData(true)
                }
                setState {
                    copy(networkState = state)
                }
            }
        }
    }
}