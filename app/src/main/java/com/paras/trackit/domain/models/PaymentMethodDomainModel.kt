package com.paras.trackit.domain.models

import com.paras.trackit.R
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.presentation.budget.create.InputFieldState

data class PaymentMethodDomainModel(
    val id: String,
    val name: String,
    val type: String,
    val iconUrl: String?,
    val cardPaymentMethod: CardPaymentMethodDomainModel? = null,
    val bankPaymentMethod: BankAccountPaymentMethodDomainModel? = null,
    val upiPaymentMethod: UPIPaymentMethodDomainModel? = null,
    val walletPaymentMethod: WalletPaymentMethodDomainModel? = null,
    val isSelected: Boolean = false
)

data class CardPaymentMethodDomainModel(
    val cardNumber: InputFieldState<String> = InputFieldState(),
    val cardNickName: InputFieldState<String> = InputFieldState()
)

data class BankAccountPaymentMethodDomainModel(
    val accountNumber: InputFieldState<String> = InputFieldState(),
    val accountNickName: InputFieldState<String> = InputFieldState()
)

data class UPIPaymentMethodDomainModel(
    val upiId: InputFieldState<String> = InputFieldState(),
    val upiProvider: InputFieldState<String> = InputFieldState()
)

data class WalletPaymentMethodDomainModel(
    val walletProvider: InputFieldState<String> = InputFieldState()
)

fun PaymentMethodDomainModel.toDropDownItemModel(): DropDownItemModel {
    return DropDownItemModel(
        id = this.id,
        header = this.name,
        title = when (this.type) {
            PaymentMethodType.CreditCard.type,
            PaymentMethodType.DebitCard.type -> cardPaymentMethod?.cardNickName?.text ?: EMPTY

            PaymentMethodType.BankAccount.type -> bankPaymentMethod?.accountNickName?.text ?: EMPTY
            PaymentMethodType.Upi.type -> upiPaymentMethod?.upiId?.text ?: EMPTY
            PaymentMethodType.Wallet.type -> walletPaymentMethod?.walletProvider?.text ?: EMPTY
            else -> this.name
        },
        type = this.type,
        icon = this.iconUrl,
        iconPlaceholderResId = R.drawable.ic_card,
        isSelected = false
    )
}