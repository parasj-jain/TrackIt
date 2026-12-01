package com.paras.trackit.presentation.transactions.addUpdate

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.budget.create.InputFieldState

data class TransactionAddEditEntityState(
    val isBottomSheetVisible: Boolean = false,
    val selectedEntityIds: List<String> = emptyList(),
    val entities: List<DropDownItemModel> = emptyList()
)

data class TransactionAddEditDateState(
    val isDatePickerVisible: Boolean = false,
    val date: FormattedField<Long>? = null
)

data class CreateTagDialogState(
    val isDialogVisible: Boolean = false,
    val tag: InputFieldState<String> = InputFieldState()
)

data class TransactionAddEditState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val details: InputFieldState<String?> = InputFieldState(),
    val merchant: InputFieldState<String> = InputFieldState(),
    val isEdit: Boolean = false,
    val currency: String = EMPTY,
    val currencySymbol: Int? = null,
    val createTagState: CreateTagDialogState = CreateTagDialogState(),
    val category: TransactionAddEditEntityState = TransactionAddEditEntityState(),
    val paymentMethod: TransactionAddEditEntityState = TransactionAddEditEntityState(),
    val tags: TransactionAddEditEntityState = TransactionAddEditEntityState(),
    val date: TransactionAddEditDateState = TransactionAddEditDateState(),
    val amount: String? = null,
    val transactionId: String? = null,
    val transactionType: TransactionType = TransactionType.Expense,
    val invoiceUrl: String? = null,
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface TransactionAddEditIntent : UiIntent {
    class LoadData(val transactionId: String?) : TransactionAddEditIntent
    object OnBackClicked : TransactionAddEditIntent
    object OnDateClicked : TransactionAddEditIntent
    object OnCategoryClicked : TransactionAddEditIntent
    object OnPaymentMethodClicked : TransactionAddEditIntent
    object OnTagClicked : TransactionAddEditIntent
    object SaveClicked : TransactionAddEditIntent
    object DismissDatePicker : TransactionAddEditIntent
    class SetDate(val date: Long?) : TransactionAddEditIntent
    class SetAmount(val amount: String) : TransactionAddEditIntent
    class SetDetails(val details: String) : TransactionAddEditIntent
    class SetMerchantName(val merchantName: String) : TransactionAddEditIntent
    object DismissCategoryBottomSheet : TransactionAddEditIntent
    object DismissPaymentMethodBottomSheet : TransactionAddEditIntent
    object DismissTagBottomSheet : TransactionAddEditIntent
    class SelectCategory(val id: String) : TransactionAddEditIntent
    class SelectPaymentMethod(val id: String) : TransactionAddEditIntent
    class SelectTag(val id: String) : TransactionAddEditIntent
    class SetTransactionType(val transactionType: TransactionType) : TransactionAddEditIntent
    object CreateCategory : TransactionAddEditIntent
    object CreatePaymentMethod : TransactionAddEditIntent
    object CreateTag : TransactionAddEditIntent
    object CreateTagFromDialog : TransactionAddEditIntent
    data class UpdateNewTag(val tag: String) : TransactionAddEditIntent
    object DismissCreateTagDialog : TransactionAddEditIntent
    data class SetHasChanges(val hasChanges: Boolean) : TransactionAddEditIntent
}

sealed interface TransactionAddEditEffect : UiEffect {
    object NavigateBack : TransactionAddEditEffect
    object NavigateCreateCategory : TransactionAddEditEffect
    object NavigateCreatePaymentMethod : TransactionAddEditEffect
    class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : TransactionAddEditEffect
}