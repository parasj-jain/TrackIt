package com.paras.trackit.domain.paymentMethods

import com.paras.trackit.domain.repositories.PaymentMethodRepository
import javax.inject.Inject

class FetchPaymentMethodListUseCase @Inject constructor(
    private val paymentMethodRepository: PaymentMethodRepository
) {
    suspend operator fun invoke() = paymentMethodRepository.fetchAllPaymentMethods()
}