package com.paras.trackit.data.repositories

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.CreateBudgetRequestModel
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.core.paging3.BudgetPagingSource
import com.paras.trackit.data.models.toBudgetDomainModel
import com.paras.trackit.data.models.toBudgetsDomainModel
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.BudgetsDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

class BudgetRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager
) : BudgetRepository {

    companion object {
        @Volatile
        private var instance: BudgetRepositoryImpl? = null

        fun getInstance(
            apiEndPoint: ApiEndPoint,
            formatterManager: FormatterManager
        ): BudgetRepositoryImpl {
            return instance ?: synchronized(this) {
                instance ?: BudgetRepositoryImpl(apiEndPoint, formatterManager).also {
                    instance = it
                }
            }
        }

        @androidx.annotation.VisibleForTesting
        fun clearInstance() {
            instance = null
        }
    }

    override suspend fun createBudget(
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            apiEndPoint.createBudget(
                CreateBudgetRequestModel(
                    name = name,
                    amount = amount.toString(),
                    categoryId = categoryId,
                    startDate = startDate,
                    endDate = endDate
                )
            ).data?.toBudgetDomainModel(formatterManager)
        })
    }

    override suspend fun updateBudget(
        budgetId: String,
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            apiEndPoint.updateBudget(
                budgetId = budgetId,
                budgetRequest = CreateBudgetRequestModel(
                    name = name,
                    amount = amount.toString(),
                    categoryId = categoryId,
                    startDate = startDate,
                    endDate = endDate
                )
            ).data?.toBudgetDomainModel(formatterManager)
        })
    }

    override suspend fun fetchBudgets(): Resource<BudgetsDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            apiEndPoint.fetchBudgets().data?.toBudgetsDomainModel(formatterManager)
        })
    }

    override suspend fun fetchBudget(budgetId: String): Resource<BudgetDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            apiEndPoint.fetchBudget(budgetId).data?.toBudgetDomainModel(formatterManager)
        })
    }

    override suspend fun fetchPreviousBudgets(): Flow<PagingData<BudgetDomainModel>> = Pager(
        config = PagingConfig(
            pageSize = 10,
            prefetchDistance = 2,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            BudgetPagingSource(
                apiEndPoint = apiEndPoint,
                formatterManager = formatterManager
            )
        }
    ).flow

    override suspend fun deleteBudget(budgetId: String): Resource<Unit> {
        return safeApiCall(Dispatchers.IO, {
            apiEndPoint.deleteBudget(budgetId)
        })
    }
}