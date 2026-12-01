package com.paras.trackit.presentation.categories.create

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState

data class CreateCategoryState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val categoryName: InputFieldState<String> = InputFieldState(),
    val categoryDescription: InputFieldState<String> = InputFieldState(),
    val type: TransactionType = TransactionType.Expense,
    val buttonText: Int,
    val isEdit: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

interface CreateCategoryIntent : UiIntent {
    data class LoadData(val categoryId: String) : CreateCategoryIntent
    object BackClicked : CreateCategoryIntent
    data class CreateButtonClicked(val categoryId: String?) : CreateCategoryIntent
    data class CategoryNameChanged(val name: String) : CreateCategoryIntent
    data class CategoryDescriptionChanged(val description: String) : CreateCategoryIntent
    data class TypeSelected(val type: TransactionType) : CreateCategoryIntent
}

interface CreateCategoryEffect : UiEffect {
    data class NavigateBack(val hasChanges: Boolean) : CreateCategoryEffect
    data class ShowToast(val message: FormattedField<Int?>, val toastType: ToastType) :
        CreateCategoryEffect
}