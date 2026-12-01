package com.paras.trackit.presentation.budget.create

import com.paras.trackit.R
import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField

data class InputFieldState<T>(
    val text: String = EMPTY,
    val data: T? = null,
    val isError: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val helpText: String? = null
)

data class CreateBudgetState(
    val isLoading: Boolean = false,
    val budgetId: String? = null,
    val errorMessage: FormattedField<Int?>? = null,
    val errorMessageResId: Int? = null,
    val budgetName: InputFieldState<String> = InputFieldState(),
    val budgetAmount: InputFieldState<Double> = InputFieldState(),
    val isCategoryDropDownVisible: Boolean = false,
    val budgetCategories: List<DropDownItemModel> = emptyList(),
    val budgetStartDate: InputFieldState<Long> = InputFieldState(),
    val budgetEndDate: InputFieldState<Long> = InputFieldState(),
    val isBudgetStartDatePickerVisible: Boolean = false,
    val isBudgetEndDatePickerVisible: Boolean = false,
    val hasChanges: Boolean = false,
    val ctaTextResId: Int = R.string.create_budget,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface CreateBudgetIntent : UiIntent {
    data class LoadData(val budgetId: String?) : CreateBudgetIntent
    object BackClicked : CreateBudgetIntent
    data class BudgetNameUpdated(val budgetName: String) : CreateBudgetIntent
    data class BudgetAmountUpdated(val budgetAmount: String) : CreateBudgetIntent
    data class BudgetCategorySelected(val categoryId: String) : CreateBudgetIntent
    data class BudgetStartDateSelected(val date: Long) : CreateBudgetIntent
    data class BudgetEndDateSelected(val date: Long) : CreateBudgetIntent
    object BudgetCategoryClicked : CreateBudgetIntent
    object DismissBudgetCategory : CreateBudgetIntent
    object BudgetStartDateClicked : CreateBudgetIntent
    object DismissBudgetStartDatePicker : CreateBudgetIntent
    object BudgetEndDateClicked : CreateBudgetIntent
    object DismissBudgetEndDatePicker : CreateBudgetIntent
    object SaveBudgetClicked : CreateBudgetIntent
}

sealed interface CreateBudgetEffect : UiEffect {
    object NavigateBack : CreateBudgetEffect
    data class ShowToast(val message: FormattedField<Int?>, val toastType: ToastType) :
        CreateBudgetEffect
}