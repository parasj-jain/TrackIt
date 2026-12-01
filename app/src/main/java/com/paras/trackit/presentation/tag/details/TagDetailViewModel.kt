package com.paras.trackit.presentation.tag.details

import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsComponentType
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.AnalyticsTracker
import com.paras.trackit.core.base.BaseViewModel
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkConnectivityObserver
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.tags.DeleteTagUseCase
import com.paras.trackit.domain.tags.UpdateTagUseCase
import com.paras.trackit.domain.transaction.FetchAllTransactionsUseCase
import com.paras.trackit.presentation.budget.create.InputFieldState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TagDetailViewModel @Inject constructor(
    val analyticsTracker: AnalyticsTracker,
    private val fetchAllTransactions: FetchAllTransactionsUseCase,
    private val updateTagUseCase: UpdateTagUseCase,
    private val deleteTagUseCase: DeleteTagUseCase,
    private val networkConnectivityObserver: NetworkConnectivityObserver
) : BaseViewModel<TagDetailState, TagDetailIntent, TagDetailEffect>() {
    override fun initialState(): TagDetailState {
        return TagDetailState(
            isLoading = false,
            tagId = "",
            tagName = ""
        )
    }

    init {
        observeNetworkState()
    }

    override suspend fun handleIntent(intent: TagDetailIntent) {
        when (intent) {
            is TagDetailIntent.LoadData -> {
                loadData(intent.tagId, intent.tagName)
            }

            is TagDetailIntent.OnBackClicked -> {
                sendEffect(TagDetailEffect.NavigateBack(false))
            }

            is TagDetailIntent.OnDeleteClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_DETAIL_SCREEN,
                    action = "delete_tag_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "delete_button"
                )
                setState {
                    copy(
                        showDeleteConfirmationDialog = true
                    )
                }
            }

            is TagDetailIntent.OnDeleteConfirmClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_DETAIL_SCREEN,
                    action = "delete_tag_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_delete_tag_button"
                )
                deleteTag()
            }

            is TagDetailIntent.DismissDeleteConfirmationDialog -> {
                setState {
                    copy(
                        showDeleteConfirmationDialog = false
                    )
                }
            }

            is TagDetailIntent.OnEditClicked -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_DETAIL_SCREEN,
                    action = "edit_tag_clicked",
                    componentType = AnalyticsComponentType.BUTTON,
                    componentName = "edit_button"
                )
                setState {
                    copy(
                        updateTagDialogState = currentState().updateTagDialogState.copy(
                            isDialogVisible = true,
                            tag = currentState().updateTagDialogState.tag.copy(
                                text = currentState().tagName,
                                data = currentState().tagName
                            )
                        )
                    )
                }
            }

            is TagDetailIntent.OnEditConfirmedClick -> {
                analyticsTracker.logScreenClicked(
                    screenName = AnalyticsScreenNames.TAG_DETAIL_SCREEN,
                    action = "update_tag_confirmed",
                    componentType = AnalyticsComponentType.DIALOG_BUTTON,
                    componentName = "confirm_update_tag_button"
                )
                updateTag()
            }

            is TagDetailIntent.TagUpdatedText -> {
                setState {
                    copy(
                        updateTagDialogState = currentState().updateTagDialogState.copy(
                            tag = currentState().updateTagDialogState.tag.copy(
                                text = intent.updatedTag,
                                data = intent.updatedTag,
                                errorMessage = currentState().updateTagDialogState.tag.errorMessage?.takeIf {
                                    intent.updatedTag.isEmpty()
                                }
                            )
                        )
                    )
                }
            }

            is TagDetailIntent.DismissUpdateTagDialog -> {
                setState {
                    copy(
                        updateTagDialogState = currentState().updateTagDialogState.copy(
                            isDialogVisible = false,
                            tag = InputFieldState()
                        )
                    )
                }
            }

            is TagDetailIntent.OnTransactionClicked -> {
                sendEffect(TagDetailEffect.NavigateToTransactionDetail(intent.transactionId))
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val transactionsFlow: Flow<PagingData<TransactionDomainModel>> = state
        .map { it.tagId }
        .distinctUntilChanged()
        .flatMapLatest { _ ->
            fetchAllTransactions(
                from = null,
                to = null,
                minAmount = null,
                maxAmount = null,
                type = null,
                categories = emptyList(),
                paymentMethods = emptyList(),
                tags = listOf(currentState().tagId)
            ).cachedIn(viewModelScope)
        }

    private fun updateTag() {
        viewModelScope.launch(Dispatchers.IO) {
            if (currentState().updateTagDialogState.tag.text.isEmpty()) {
                setState {
                    copy(
                        updateTagDialogState = currentState().updateTagDialogState.copy(
                            tag = currentState().updateTagDialogState.tag.copy(
                                errorMessage = FormattedField(
                                    EMPTY,
                                    R.string.error_empty_tag
                                )
                            )
                        )
                    )
                }
                return@launch
            }
            setState {
                copy(
                    isLoadingDialog = true
                )
            }
            when (val result = updateTagUseCase(
                currentState().tagId,
                currentState().updateTagDialogState.tag.text
            )) {
                is Resource.Success -> {
                    setState {
                        copy(
                            tagName = result.data.name,
                            isLoadingDialog = false,
                            hasChanges = true,
                            updateTagDialogState = currentState().updateTagDialogState.copy(
                                isDialogVisible = false,
                                tag = InputFieldState()
                            )
                        )
                    }
                    sendEffect(
                        TagDetailEffect.ShowToast(
                            message = FormattedField(EMPTY, R.string.tag_updated_success),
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
                        TagDetailEffect.ShowToast(
                            message = FormattedField(EMPTY, R.string.tag_updated_failed),
                            toastType = ToastType.Error
                        )
                    )
                }

                else -> {

                }
            }
        }
    }

    private fun deleteTag() {
        viewModelScope.launch(Dispatchers.IO) {
            setState {
                copy(
                    isLoadingDialog = true
                )
            }
            when (deleteTagUseCase(currentState().tagId)) {
                is Resource.Success -> {
                    setState {
                        copy(
                            isLoadingDialog = false,
                            hasChanges = true,
                            updateTagDialogState = currentState().updateTagDialogState.copy(
                                isDialogVisible = false,
                                tag = InputFieldState()
                            )
                        )
                    }
                    sendEffect(
                        TagDetailEffect.ShowToast(
                            message = FormattedField(EMPTY, R.string.tag_deleted_success),
                            toastType = ToastType.Success
                        )
                    )
                    sendEffect(TagDetailEffect.NavigateBack(true))
                }

                is Resource.Error -> {
                    setState {
                        copy(
                            isLoadingDialog = false
                        )
                    }
                    sendEffect(
                        TagDetailEffect.ShowToast(
                            message = FormattedField(EMPTY, R.string.tag_deleted_failed),
                            toastType = ToastType.Error
                        )
                    )
                }

                else -> {

                }
            }
        }
    }

    fun loadData(tagId: String, tagName: String) {
        setState {
            copy(
                tagId = tagId,
                tagName = tagName
            )
        }
    }

    private fun observeNetworkState() {
        viewModelScope.launch(Dispatchers.Main) {
            networkConnectivityObserver.networkState.collectLatest { state ->
                setState {
                    copy(networkState = state)
                }
            }
        }
    }


}