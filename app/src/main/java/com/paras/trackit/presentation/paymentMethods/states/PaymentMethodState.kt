package com.paras.trackit.presentation.paymentMethods.states

import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel

data class PaymentMethodState(
    val id: String = EMPTY,
    val type: PaymentMethodType = PaymentMethodType.Cash,
    val cardDetails: CardPaymentMethodDomainModel = CardPaymentMethodDomainModel(),
    val bankAccountDetails: BankAccountPaymentMethodDomainModel = BankAccountPaymentMethodDomainModel(),
    val upiDetails: UPIPaymentMethodDomainModel = UPIPaymentMethodDomainModel(),
    val walletDetails: WalletPaymentMethodDomainModel = WalletPaymentMethodDomainModel()
)