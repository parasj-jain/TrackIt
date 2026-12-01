package com.paras.trackit.domain.repositories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.InsightDomainModel

interface InsightRepository {

    suspend fun fetchInsightPage(period: String, date: Long): Resource<InsightDomainModel>
}