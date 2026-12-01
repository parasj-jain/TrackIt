package com.paras.trackit.presentation.paymentMethods.details

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState

data class PaymentMethodDetailState(
    val isLoading: Boolean,
    val isLoadingDialog: Boolean = false,
    val isRefreshing: Boolean,
    val paymentMethodId: String,
    val errorMessage: FormattedField<Int>? = null,
    val state: Resource<Unit>? = null,
    val paymentMethodState: PaymentMethodState = PaymentMethodState(),
    val showDeleteConfirmationBottomSheet: Boolean = false,
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface PaymentMethodDetailIntent : UiIntent {
    data class LoadData(
        val paymentMethodId: String
    ) : PaymentMethodDetailIntent
    object Refresh : PaymentMethodDetailIntent
    object OnBackClicked : PaymentMethodDetailIntent
    object OnEditClicked : PaymentMethodDetailIntent
    data class SetHasChanges(val hasChanges: Boolean) : PaymentMethodDetailIntent
    object OnDeleteClicked : PaymentMethodDetailIntent
    object OnDismissDeleteConfirmation : PaymentMethodDetailIntent
    object OnDeleteConfirmedClick : PaymentMethodDetailIntent
    data class OnTransactionClicked(val transactionId: String) : PaymentMethodDetailIntent
}

sealed interface PaymentMethodDetailEffect : UiEffect {
    data class NavigateBack(val hasChanges: Boolean) : PaymentMethodDetailEffect
    data class NavigateToPaymentMethodEdit(val paymentMethodId: String) : PaymentMethodDetailEffect
    data class NavigateToTransactionDetail(val transactionId: String) : PaymentMethodDetailEffect
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : PaymentMethodDetailEffect
}