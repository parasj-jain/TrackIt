package com.paras.trackit.presentation.paymentMethods.addUpdate

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState

data class PaymentMethodCreateEditState(
    val isLoading: Boolean = false,
    val isLoadingDialog: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val isEdit: Boolean = false,
    val paymentMethodTypes: List<DropDownItemModel> = emptyList(),
    val isPaymentTypeSelectorBottomSheetVisible: Boolean = false,
    val paymentMethodState: PaymentMethodState,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface PaymentMethodCreateEditIntent : UiIntent {
    data class LoadData(val paymentMethodId: String?, val isEdit: Boolean) :
        PaymentMethodCreateEditIntent
    object BackClicked: PaymentMethodCreateEditIntent
    data class TypeUpdated(val type: String): PaymentMethodCreateEditIntent
    data class UpdateCardDetails(val cardNickName: String, val cardNumber: String) : PaymentMethodCreateEditIntent
    data class UpdateBankAccountDetails(val accountNickName: String, val accountNumber: String) : PaymentMethodCreateEditIntent
    data class UpdateUPIDetails(val upiProvider: String, val upiId: String) : PaymentMethodCreateEditIntent
    data class UpdateWalletDetails(val walletProvider: String) : PaymentMethodCreateEditIntent
    object TypeSelectorClicked: PaymentMethodCreateEditIntent
    object SavePaymentMethod: PaymentMethodCreateEditIntent
    object DismissPaymentTypeSelectorBottomSheet: PaymentMethodCreateEditIntent
}

sealed interface PaymentMethodCreateEditEffect : UiEffect {
    data class NavigateBack(val hasChanges: Boolean) : PaymentMethodCreateEditEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : PaymentMethodCreateEditEffect
}