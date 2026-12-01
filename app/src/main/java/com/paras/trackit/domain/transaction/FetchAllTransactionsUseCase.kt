package com.paras.trackit.domain.transaction

import androidx.paging.PagingData
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.repositories.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FetchAllTransactionsUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    operator fun invoke(
        from: Long?,
        to: Long?,
        minAmount: Double?,
        maxAmount: Double?,
        type: String?,
        categories: List<String>,
        paymentMethods: List<String>,
        tags: List<String>,
        query: String? = null
    ): Flow<PagingData<TransactionDomainModel>> = transactionRepository.fetchTransactions(
        from = from,
        to = to,
        minAmount = minAmount,
        maxAmount = maxAmount,
        type = type,
        categories = categories,
        paymentMethods = paymentMethods,
        tags = tags,
        query = query
    )
}