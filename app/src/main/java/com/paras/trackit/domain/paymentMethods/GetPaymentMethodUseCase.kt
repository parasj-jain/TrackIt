package com.paras.trackit.domain.paymentMethods

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.repositories.PaymentMethodRepository
import javax.inject.Inject

class GetPaymentMethodUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository
) {

    suspend operator fun invoke(paymentMethodId: String): Resource<PaymentMethodDomainModel> {
        return paymentMethodRepository.getPaymentMethod(paymentMethodId)
    }

}