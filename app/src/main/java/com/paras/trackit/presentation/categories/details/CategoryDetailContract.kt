package com.paras.trackit.presentation.categories.details

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.CategoryTransactionGraphDomainData
import com.paras.trackit.domain.models.TransactionDomainModel

data class CategoryDetailState(
    val isLoading: Boolean,
    val isLoadingDialog: Boolean = false,
    val isRefreshing: Boolean = false,
    val state: Resource<Unit>? = null,
    val errorMessage: FormattedField<Int?>?,
    val categoryId: String,
    val categoryName: String,
    val categoryType: String,
    val categoryDescription: String?,
    val categoryIconUrl: String? = null,
    val totalAmount: String,
    val spends: List<CategoryTransactionGraphDomainData>,
    val transactions: List<TransactionDomainModel> = emptyList(),
    val budgets: List<BudgetDomainModel> = emptyList(),
    val hasChanges: Boolean = false,
    val isDeleteConfirmationDialogVisible: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface CategoryDetailIntent : UiIntent {
    data class LoadData(val categoryId: String) : CategoryDetailIntent
    object Refresh : CategoryDetailIntent
    data class OnTransactionClick(val transactionId: String) : CategoryDetailIntent
    object OnBudgetSeeAllClicked : CategoryDetailIntent
    object OnBackPressed : CategoryDetailIntent
    object OnEditCategoryClicked : CategoryDetailIntent
    object OnDeleteCategoryClicked : CategoryDetailIntent
    object DismissDeleteCategoryBottomSheet : CategoryDetailIntent
    object OnDeleteCategoryConfirmClicked : CategoryDetailIntent
    data class SetHasChanges(val hasChanges: Boolean) : CategoryDetailIntent
}

sealed interface CategoryDetailEffect : UiEffect {
    object NavigateBack : CategoryDetailEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : CategoryDetailEffect

    data class NavigateToTransactionDetail(val transactionId: String) : CategoryDetailEffect
    object NavigateToBudgetList : CategoryDetailEffect
    data class NavigateToEditCategory(val categoryId: String) : CategoryDetailEffect
}