package com.paras.trackit.domain.insights

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.InsightDomainModel
import com.paras.trackit.domain.repositories.InsightRepository
import javax.inject.Inject

class FetchInsightUseCase @Inject constructor(
    private val insightRepository: InsightRepository
) {

    suspend operator fun invoke(period: String, date: Long): Resource<InsightDomainModel> {
        return insightRepository.fetchInsightPage(period, date)
    }
}