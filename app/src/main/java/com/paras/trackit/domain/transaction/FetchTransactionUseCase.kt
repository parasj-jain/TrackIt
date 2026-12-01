package com.paras.trackit.domain.transaction

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.repositories.TransactionRepository
import javax.inject.Inject

class FetchTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    suspend operator fun invoke(transactionId: String): Resource<TransactionDomainModel?> {
        return transactionRepository.fetchTransaction(transactionId)
    }
}