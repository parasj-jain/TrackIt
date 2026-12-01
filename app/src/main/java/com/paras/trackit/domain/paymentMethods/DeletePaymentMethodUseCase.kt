package com.paras.trackit.domain.paymentMethods

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import javax.inject.Inject

class DeletePaymentMethodUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository
) {

    suspend operator fun invoke(paymentMethodId: String): Resource<Any?> {
        return paymentMethodRepository.deletePaymentMethod(paymentMethodId)
    }
}