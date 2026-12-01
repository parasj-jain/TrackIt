package com.paras.trackit.presentation.budget.details

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.BudgetDomainModel

data class BudgetDetailState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val isRefreshing: Boolean = false,
    val state: Resource<Unit>? = null,
    val errorMessage: String? = null,
    val budgetId: String,
    val budget: BudgetDomainModel? = null,
    val hasChanges: Boolean = false,
    val isDeleteBudgetConfirmationDialogVisible: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface BudgetDetailIntent : UiIntent {
    data class LoadData(val budgetId: String) : BudgetDetailIntent
    object Refresh : BudgetDetailIntent
    object OnBackPressed : BudgetDetailIntent
    data class OnTransactionClick(val transactionId: String) : BudgetDetailIntent
    data class SetHasChanges(val hasChanges: Boolean) : BudgetDetailIntent
    object OnBudgetEditClick : BudgetDetailIntent
    object OnBudgetDeleteClick : BudgetDetailIntent
    object DismissBudgetDeleteDialog : BudgetDetailIntent
    object OnBudgetDeleteConfirm : BudgetDetailIntent
}

sealed interface BudgetDetailEffect : UiEffect {
    object NavigateBack : BudgetDetailEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : BudgetDetailEffect

    data class NavigateToTransactionDetail(val transactionId: String) : BudgetDetailEffect
    data class NavigateToEditBudgetScreen(val budgetId: String) : BudgetDetailEffect
}
