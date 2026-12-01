package com.paras.trackit.presentation.tag.details

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.transactions.addUpdate.CreateTagDialogState

data class TagDetailState(
    val isLoading: Boolean,
    val isLoadingDialog: Boolean = false,
    val tagId: String,
    val tagName: String,
    val showDeleteConfirmationDialog: Boolean = false,
    val updateTagDialogState: CreateTagDialogState = CreateTagDialogState(),
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface TagDetailIntent : UiIntent {
    data class LoadData(val tagId: String, val tagName: String) : TagDetailIntent
    object OnBackClicked : TagDetailIntent
    object OnEditClicked : TagDetailIntent
    object DismissUpdateTagDialog : TagDetailIntent
    object OnEditConfirmedClick : TagDetailIntent
    data class TagUpdatedText(val updatedTag: String) : TagDetailIntent
    object OnDeleteClicked : TagDetailIntent
    object OnDeleteConfirmClicked : TagDetailIntent
    object DismissDeleteConfirmationDialog : TagDetailIntent
    data class OnTransactionClicked(val transactionId: String) : TagDetailIntent
}

sealed interface TagDetailEffect : UiEffect {
    data class NavigateBack(val hasChanges: Boolean) : TagDetailEffect
    data class NavigateToTransactionDetail(val transactionId: String) : TagDetailEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : TagDetailEffect
}