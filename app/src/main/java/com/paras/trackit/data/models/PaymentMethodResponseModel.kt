package com.paras.trackit.data.models

import com.paras.trackit.R
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.presentation.budget.create.InputFieldState

data class CreatePaymentMethodRequestModel(
    val name: String,
    val type: String,
    val details: Any? = null
)

data class PaymentMethodResponseModel(
    val id: String,
    val name: String,
    val type: String,
    val iconUrl: String? = null,
    val details: Map<String, String>,
    val isSelected: Boolean = false
)

fun PaymentMethodResponseModel.toDropDownItemModel(): DropDownItemModel {
    val header: String? = when (this.type) {
        PaymentMethodType.CreditCard.type,
        PaymentMethodType.DebitCard.type,
        PaymentMethodType.BankAccount.type,
        PaymentMethodType.Upi.type,
        PaymentMethodType.Wallet.type -> this.name

        else -> null
    }
    val title = when (this.type) {
        PaymentMethodType.Cash.type -> name
        PaymentMethodType.CreditCard.type -> this.details["cardNickName"] ?: ""
        PaymentMethodType.DebitCard.type -> this.details["cardNickName"] ?: ""
        PaymentMethodType.BankAccount.type -> this.details["accountNickName"] ?: ""
        PaymentMethodType.Upi.type -> this.details["upiProvider"] ?: ""
        PaymentMethodType.Wallet.type -> this.details["walletProvider"] ?: ""
        else -> ""
    }
    return DropDownItemModel(
        id = this.id,
        header = header,
        title = title,
        icon = iconUrl,
        iconPlaceholderResId = R.drawable.ic_card,
        isSelected = this.isSelected
    )
}

fun PaymentMethodResponseModel.toPaymentMethodDomainModel() : PaymentMethodDomainModel {
    return PaymentMethodDomainModel(
        id = this.id,
        name = this.name,
        type = this.type,
        iconUrl = this.iconUrl,
        isSelected = this.isSelected,
        cardPaymentMethod = if (type == PaymentMethodType.CreditCard.type || type == PaymentMethodType.DebitCard.type) {
            CardPaymentMethodDomainModel(
                cardNumber = InputFieldState(text = details["cardNumber"] ?: ""),
                cardNickName = InputFieldState(text = details["cardNickName"] ?: "")
            )
        } else null,
        bankPaymentMethod = if (type == PaymentMethodType.BankAccount.type) {
            BankAccountPaymentMethodDomainModel(
                accountNumber = InputFieldState(text = details["accountNumber"] ?: ""),
                accountNickName = InputFieldState(text = details["accountNickName"] ?: "")
            )
        } else null,
        upiPaymentMethod = if (type == PaymentMethodType.Upi.type) {
            UPIPaymentMethodDomainModel(
                upiId = InputFieldState(text = details["upiId"] ?: ""),
                upiProvider = InputFieldState(text = details["upiProvider"] ?: "")
            )
        } else null,
        walletPaymentMethod = if (type == PaymentMethodType.Wallet.type) {
            WalletPaymentMethodDomainModel(
                walletProvider = InputFieldState(text = details["walletProvider"] ?: "")
            )
        } else null
    )
}
