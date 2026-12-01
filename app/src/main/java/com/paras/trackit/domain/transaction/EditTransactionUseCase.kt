package com.paras.trackit.domain.transaction

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.TransactionRepository
import javax.inject.Inject

class EditTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    suspend operator fun invoke(
        transactionId: String,
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String? = null,
        merchantName: String? = null
    ): Resource<String?> {
        return transactionRepository.editTransaction(
            transactionId,
            amount,
            categoryId,
            type,
            date,
            currency,
            paymentMethod,
            tags,
            details,
            merchantName
        )
    }

}