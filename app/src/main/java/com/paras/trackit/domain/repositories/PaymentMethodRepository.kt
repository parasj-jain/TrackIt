package com.paras.trackit.domain.repositories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel

interface PaymentMethodRepository {

    suspend fun createPaymentMethod(
        name: String,
        type: String,
        cardDetails: CardPaymentMethodDomainModel? = null,
        bankAccountDetails: BankAccountPaymentMethodDomainModel? = null,
        upiDetails: UPIPaymentMethodDomainModel? = null,
        walletDetails: WalletPaymentMethodDomainModel? = null
    ) : Resource<String?>

    suspend fun deletePaymentMethod(paymentMethodId: String): Resource<Any?>
    suspend fun getPaymentMethod(paymentMethodId: String): Resource<PaymentMethodDomainModel>

    suspend fun fetchAllPaymentMethods() : Resource<List<PaymentMethodDomainModel>>

    suspend fun updatePaymentMethod(
        paymentMethodId: String,
        name: String,
        type: String,
        cardDetails: CardPaymentMethodDomainModel? = null,
        bankAccountDetails: BankAccountPaymentMethodDomainModel? = null,
        upiDetails: UPIPaymentMethodDomainModel? = null,
        walletDetails: WalletPaymentMethodDomainModel? = null
    ): Resource<String?>

}