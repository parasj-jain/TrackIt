package com.paras.trackit.domain.transaction

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.TransactionAddPageDomainModel
import com.paras.trackit.domain.repositories.PageRepository
import javax.inject.Inject

class FetchTransactionAddPageUseCase @Inject constructor(
    private val pageRepository: PageRepository
) {

    suspend operator fun invoke() : Resource<TransactionAddPageDomainModel?> = pageRepository.fetchTransactionAddPage()
}