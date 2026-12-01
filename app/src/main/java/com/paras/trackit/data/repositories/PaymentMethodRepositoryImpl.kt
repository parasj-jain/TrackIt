package com.paras.trackit.data.repositories

import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.core.util.PaymentMethodType
import com.paras.trackit.data.models.CreatePaymentMethodRequestModel
import com.paras.trackit.data.models.toPaymentMethodDomainModel
import com.paras.trackit.domain.models.BankAccountPaymentMethodDomainModel
import com.paras.trackit.domain.models.CardPaymentMethodDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.domain.models.WalletPaymentMethodDomainModel
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import kotlinx.coroutines.Dispatchers

class PaymentMethodRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint
) : PaymentMethodRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint
        ): PaymentMethodRepository {
            return PaymentMethodRepositoryImpl(
                apiEndPoint = apiEndPoint
            )
        }
    }

    override suspend fun createPaymentMethod(
        name: String,
        type: String,
        cardDetails: CardPaymentMethodDomainModel?,
        bankAccountDetails: BankAccountPaymentMethodDomainModel?,
        upiDetails: UPIPaymentMethodDomainModel?,
        walletDetails: WalletPaymentMethodDomainModel?
    ): Resource<String?> {
        return safeApiCall(Dispatchers.IO, {
            val createPaymentMethodRequestModel = CreatePaymentMethodRequestModel(
                name = name,
                type = type,
                details = when (type) {
                    PaymentMethodType.CreditCard.type,
                    PaymentMethodType.DebitCard.type -> mapOf(
                        "cardNumber" to cardDetails?.cardNumber?.text,
                        "cardNickName" to cardDetails?.cardNickName?.text
                    )

                    PaymentMethodType.BankAccount.type -> mapOf(
                        "accountNumber" to bankAccountDetails?.accountNumber?.text,
                        "accountNickName" to bankAccountDetails?.accountNickName?.text
                    )

                    PaymentMethodType.Upi.type -> mapOf(
                        "upiId" to upiDetails?.upiId?.text,
                        "upiProvider" to upiDetails?.upiProvider?.text
                    )

                    PaymentMethodType.Wallet.type -> mapOf(
                        "walletProvider" to walletDetails?.walletProvider?.text
                    )
                    else -> null
                }
            )
            val response = apiEndPoint.createPaymentMethod(createPaymentMethodRequestModel)
            if (response.success) {
                response.message
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override suspend fun getPaymentMethod(paymentMethodId: String): Resource<PaymentMethodDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.getPaymentMethod(paymentMethodId)
            if (response.success && response.data != null) {
                response.data.toPaymentMethodDomainModel()
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override suspend fun deletePaymentMethod(paymentMethodId: String): Resource<Any?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.deletePaymentMethod(paymentMethodId)
            if (response.success) {
                response.message
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override suspend fun fetchAllPaymentMethods(): Resource<List<PaymentMethodDomainModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchAllPaymentMethods()
            if (response.success) {
                response.data?.map { it.toPaymentMethodDomainModel() } ?: emptyList()
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override suspend fun updatePaymentMethod(
        paymentMethodId: String,
        name: String,
        type: String,
        cardDetails: CardPaymentMethodDomainModel?,
        bankAccountDetails: BankAccountPaymentMethodDomainModel?,
        upiDetails: UPIPaymentMethodDomainModel?,
        walletDetails: WalletPaymentMethodDomainModel?
    ): Resource<String?> {
        return safeApiCall(Dispatchers.IO, {
            val createPaymentMethodRequestModel = CreatePaymentMethodRequestModel(
                name = name,
                type = type,
                details = when (type) {
                    PaymentMethodType.CreditCard.type,
                    PaymentMethodType.DebitCard.type -> mapOf(
                        "cardNumber" to cardDetails?.cardNumber?.text,
                        "cardNickName" to cardDetails?.cardNickName?.text
                    )

                    PaymentMethodType.BankAccount.type -> mapOf(
                        "accountNumber" to bankAccountDetails?.accountNumber?.text,
                        "accountNickName" to bankAccountDetails?.accountNickName?.text
                    )

                    PaymentMethodType.Upi.type -> mapOf(
                        "upiId" to upiDetails?.upiId?.text,
                        "upiProvider" to upiDetails?.upiProvider?.text
                    )

                    PaymentMethodType.Wallet.type -> mapOf(
                        "walletProvider" to walletDetails?.walletProvider?.text
                    )

                    else -> null
                }
            )
            val response = apiEndPoint.updatePaymentMethod(
                paymentMethodId = paymentMethodId,
                createPaymentMethodRequestModel = createPaymentMethodRequestModel
            )
            if (response.success) {
                response.message
            } else {
                throw Exception(response.message)
            }
        }, null)
    }
}