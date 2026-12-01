package com.paras.trackit.domain.transaction

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.TransactionRepository
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    suspend fun invoke(
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String? = null,
        merchantName: String? = null
    ) : Resource<String?> {
        return transactionRepository.createTransaction(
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