package com.paras.trackit.domain.transaction

import com.paras.trackit.domain.repositories.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    suspend operator fun invoke(transactionId: String) =
        transactionRepository.deleteTransaction(transactionId)
}