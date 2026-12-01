package com.paras.trackit.presentation.transactions.details

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField

data class TransactionDetailState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val shouldShowDeleteConfirmationDialog: Boolean = false,
    val transactionId: String = EMPTY,
    val merchant: String = EMPTY,
    val notes: String = EMPTY,
    val icon: String = EMPTY,
    val type: String = TransactionType.Expense.type,
    val amount: FormattedField<Double>,
    val date: FormattedField<Long>,
    val category: String = EMPTY,
    val paymentMethod: String = EMPTY,
    val tags: List<DropDownItemModel> = emptyList(),
    val state: Resource<Unit>? = null,
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface TransactionDetailIntent : UiIntent {
    data class LoadData(val transactionId: String) : TransactionDetailIntent
    object Refresh : TransactionDetailIntent
    object BackButtonClicked : TransactionDetailIntent
    object EditButtonClicked : TransactionDetailIntent
    object DeleteButtonClicked : TransactionDetailIntent
    object DeleteTransaction : TransactionDetailIntent
    data class SetHasChanges(val hasChanges: Boolean) : TransactionDetailIntent
    object DismissDeleteTransactionBottomSheet : TransactionDetailIntent
}

sealed interface TransactionDetailEffect : UiEffect {
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : TransactionDetailEffect
    object NavigateBack : TransactionDetailEffect
    data class NavigateEditTransaction(val transactionId: String) : TransactionDetailEffect
}