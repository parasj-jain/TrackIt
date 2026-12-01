package com.paras.trackit.presentation.tag.listing

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.TagDomainModel
import com.paras.trackit.presentation.transactions.addUpdate.CreateTagDialogState

data class TagListState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val state: Resource<Unit>? = null,
    val toBeDeleteTagId: String? = null,
    val showDeleteConfirmationDialog: Boolean = false,
    val createTagDialogState: CreateTagDialogState = CreateTagDialogState(),
    val tags: List<TagDomainModel> = emptyList(),
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface TagListIntent : UiIntent {
    object LoadData : TagListIntent
    object Refresh : TagListIntent
    object OnBackPressed : TagListIntent
    data class OnDeleteTagClicked(val tagId: String) : TagListIntent
    object DeleteTag : TagListIntent
    object DismissDeleteTagConfirmationDialog : TagListIntent
    object CreateTagClicked : TagListIntent
    object DismissCreateTagDialog : TagListIntent
    data class UpdateNewTag(val tag: String) : TagListIntent
    object CreateTagFromDialog : TagListIntent
    data class OnTagClicked(val tagId: String, val tagName: String) : TagListIntent
    data class SetHasChanges(val hasChanges: Boolean) : TagListIntent
}

sealed interface TagListEffect : UiEffect {
    object NavigateBack : TagListEffect
    data class NavigateToTagDetail(val tagId: String, val tagName: String) : TagListEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : TagListEffect
}