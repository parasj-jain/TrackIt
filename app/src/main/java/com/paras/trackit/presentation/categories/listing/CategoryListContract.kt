package com.paras.trackit.presentation.categories.listing

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.domain.models.CategoryDomainModel

data class CategoryListState(
    val selectedType: String = TransactionType.Expense.type,
    val state: Resource<Unit>? = null,
    val categories: List<CategoryDomainModel> = emptyList(),
    val uiCategories: List<CategoryDomainModel> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface CategoryIntent : UiIntent {
    object LoadData : CategoryIntent
    object Refresh : CategoryIntent
    object OnBackButtonClicked : CategoryIntent
    data class OnCategoryClick(val categoryId: String) : CategoryIntent
    object OnAddCategoryClick : CategoryIntent
    data class OnDeleteCategoryClick(val categoryId: String) : CategoryIntent
    data class OnEditCategoryClick(val categoryId: String) : CategoryIntent
    data class OnTypeSelected(val type: String) : CategoryIntent
    data class SetHasChanges(val hasChange: Boolean) : CategoryIntent
}

sealed interface CategoryEffect : UiEffect {
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : CategoryEffect
    data class NavigateToCategoryDetail(val categoryId: String) : CategoryEffect
    object NavigateToAddCategory : CategoryEffect
    object NavigateBack : CategoryEffect
}