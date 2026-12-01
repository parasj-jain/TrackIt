package com.paras.trackit.domain.paymentMethods

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import javax.inject.Inject

class CreatePaymentMethodUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository
) {

    suspend operator fun invoke(
        name: String,
        type: String,
        cardDetails: CardPaymentMethodDomainModel? = null,
        bankAccountDetails: BankAccountPaymentMethodDomainModel? = null,
        upiDetails: UPIPaymentMethodDomainModel? = null,
        walletDetails: WalletPaymentMethodDomainModel? = null
    ) : Resource<String?> {
        return paymentMethodRepository.createPaymentMethod(
            name = name,
            type = type,
            cardDetails = cardDetails,
            bankAccountDetails = bankAccountDetails,
            upiDetails = upiDetails,
            walletDetails = walletDetails
        )
    }
}