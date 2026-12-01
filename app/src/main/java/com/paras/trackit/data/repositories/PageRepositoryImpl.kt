package com.paras.trackit.data.repositories

import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.data.models.toDashboardPageDomainModel
import com.paras.trackit.data.models.toDropDownItemModel
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.models.TransactionAddPageDomainModel
import com.paras.trackit.domain.models.toTransactionAddPageDomainModel
import com.paras.trackit.domain.repositories.PageRepository
import kotlinx.coroutines.Dispatchers

class PageRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager
) : PageRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint,
            formatterManager: FormatterManager
        ): PageRepository {
            return PageRepositoryImpl(apiEndPoint, formatterManager)
        }
    }

    override suspend fun fetchDashboardPage(): Resource<DashboardPageDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchDashboardPageData()
            if (response.success) {
                response.data?.toDashboardPageDomainModel(formatterManager)
            } else {
                throw Exception(response.message)
            }
        })
    }

    override suspend fun fetchTransactionAddPage(): Resource<TransactionAddPageDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchTransactionAddPageData()
            if (response.success) {
                response.data?.toTransactionAddPageDomainModel()
            } else {
                throw Exception(response.message)
            }
        })
    }

    override suspend fun fetchCreateCategoryPage(): Resource<List<DropDownItemModel>> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchCategoryCreatePageData()
            if (response.success) {
                response.data?.categories?.map { it.toDropDownItemModel() } ?: emptyList()
            } else {
                throw Exception(response.message)
            }
        })
    }

}