package com.paras.trackit.presentation.preference

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField

data class PreferenceState(
    val isLoading: Boolean = true,
    val isLoadingDialog: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val currenciesBottomSheet: DropDownBottomSheetModel,
    val transactionTypesBottomSheet: DropDownBottomSheetModel,
    val categoriesBottomSheet: DropDownBottomSheetModel,
    val paymentMethodBottomSheet: DropDownBottomSheetModel,
    val dateFormatsBottomSheet: DropDownBottomSheetModel,
) : UiState

sealed interface PreferenceIntent : UiIntent {
    object LoadData : PreferenceIntent
    object OnBackButtonClicked : PreferenceIntent
    data class SelectCurrency(val id: String) : PreferenceIntent
    data class SelectTransactionType(val id: String) : PreferenceIntent
    data class SelectCategory(val id: String) : PreferenceIntent
    data class SelectPaymentMethod(val id: String) : PreferenceIntent
    data class SelectDateFormat(val id: String) : PreferenceIntent
    data class ToggleCurrencyBottomSheet(val show: Boolean) : PreferenceIntent
    data class ToggleTransactionTypeBottomSheet(val show: Boolean) : PreferenceIntent
    data class ToggleCategoryBottomSheet(val show: Boolean) : PreferenceIntent
    data class TogglePaymentMethodBottomSheet(val show: Boolean) : PreferenceIntent
    data class ToggleDateFormatBottomSheet(val show: Boolean) : PreferenceIntent
}

sealed interface PreferenceEffect : UiEffect {
    object NavigateBack : PreferenceEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : PreferenceEffect
}