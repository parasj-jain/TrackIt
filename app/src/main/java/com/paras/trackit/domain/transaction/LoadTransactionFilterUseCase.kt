package com.paras.trackit.domain.transaction

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.repositories.TransactionRepository
import javax.inject.Inject

class LoadTransactionFilterUseCase @Inject constructor(
    private val transactionRepository: TransactionRepository
) {

    suspend operator fun invoke(): Resource<FilterDomainModel?> =
        transactionRepository.loadTransactionFilters()
}