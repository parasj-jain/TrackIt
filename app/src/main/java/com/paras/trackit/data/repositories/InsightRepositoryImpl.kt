package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.data.models.toInsightDomainModel
import com.paras.trackit.domain.models.InsightDomainModel
import com.paras.trackit.domain.repositories.InsightRepository
import kotlinx.coroutines.Dispatchers

class InsightRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager
) : InsightRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint,
            formatterManager: FormatterManager
        ): InsightRepository {
            return InsightRepositoryImpl(apiEndPoint, formatterManager)
        }
    }

    override suspend fun fetchInsightPage(
        period: String,
        date: Long
    ): Resource<InsightDomainModel> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchInsightPage(period, date)
            if (response.success) {
                response.data?.toInsightDomainModel(formatterManager)
                    ?: throw Exception("No data found")
            } else {
                throw Exception(response.message)
            }
        })
    }
}