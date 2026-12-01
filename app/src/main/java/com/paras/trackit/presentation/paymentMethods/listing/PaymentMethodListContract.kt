package com.paras.trackit.presentation.paymentMethods.listing

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.presentation.paymentMethods.states.PaymentMethodState

data class PaymentMethodListState(
    val isLoading: Boolean = false,
    val state: Resource<Unit>? = null,
    val isRefreshing: Boolean = false,
    val errorMessage: FormattedField<Int?>? = null,
    val errorMessageResId: Int? = null,
    val paymentMethods: List<PaymentMethodState> = emptyList(),
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface PaymentMethodListIntent : UiIntent {
    object LoadData : PaymentMethodListIntent
    object Refresh : PaymentMethodListIntent
    object BackPressClicked: PaymentMethodListIntent
    object AddPaymentMethodClicked : PaymentMethodListIntent
    data class SetHasChanges(val hasChanges: Boolean) : PaymentMethodListIntent
    data class PaymentMethodClicked(
        val paymentMethodId: String
    ) : PaymentMethodListIntent
}

sealed interface PaymentMethodListEffect : UiEffect {
    data class ShowToast(
        val message: FormattedField<Int?>,
        val toastType: ToastType
    ) : PaymentMethodListEffect
    object NavigateBack : PaymentMethodListEffect
    object NavigateToAddPaymentMethodScreen : PaymentMethodListEffect
    data class NavigateToPaymentMethodDetail(
        val paymentMethodId: String
    ) : PaymentMethodListEffect
}