package com.paras.trackit.data.repositories

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.paras.trackit.core.managers.FormatterManager
import com.paras.trackit.core.network.ApiEndPoint
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.models.CreateTransactionRequest
import com.paras.trackit.core.network.safeApiCall
import com.paras.trackit.core.paging3.TransactionPagingSource
import com.paras.trackit.data.models.toFilterDomainModel
import com.paras.trackit.data.models.toTransactionDomainModel
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.repositories.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow

class TransactionRepositoryImpl private constructor(
    private val apiEndPoint: ApiEndPoint,
    private val formatterManager: FormatterManager
) : TransactionRepository {

    companion object {
        fun getInstance(
            apiEndPoint: ApiEndPoint,
            formatterManager: FormatterManager
        ) : TransactionRepository {
            return TransactionRepositoryImpl(
                apiEndPoint = apiEndPoint,
                formatterManager = formatterManager
            )
        }
    }

    override suspend fun createTransaction(
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String?,
        merchantName: String?
    ) : Resource<String?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.createTransaction(
                CreateTransactionRequest(
                    amount = amount,
                    categoryId = categoryId,
                    type = type,
                    occurredAt = date,
                    currency = currency,
                    paymentMethodId = paymentMethod,
                    notes = details,
                    merchant = merchantName,
                    tagIds = tags
                )
            )
            if (response.success) {
                response.message
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override suspend fun editTransaction(
        transactionId: String,
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String?,
        merchantName: String?
    ): Resource<String?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.updateTransaction(
                transactionId = transactionId,
                CreateTransactionRequest(
                    amount = amount,
                    categoryId = categoryId,
                    type = type,
                    occurredAt = date,
                    currency = currency,
                    paymentMethodId = paymentMethod,
                    notes = details,
                    merchant = merchantName,
                    tagIds = tags
                )
            )
            if (response.success) {
                response.message
            } else {
                throw Exception(response.message)
            }
        }, null)
    }

    override fun fetchTransactions(
        from: Long?,
        to: Long?,
        minAmount: Double?,
        maxAmount: Double?,
        type: String?,
        categories: List<String>,
        paymentMethods: List<String>,
        tags: List<String>,
        query: String?
    ): Flow<PagingData<TransactionDomainModel>> = Pager(
        config = PagingConfig(
            pageSize = 10,
            prefetchDistance = 2,
            enablePlaceholders = false
        ),
        pagingSourceFactory = {
            TransactionPagingSource(
                apiEndPoint = apiEndPoint,
                formatterManager = formatterManager,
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
    ).flow

    override suspend fun loadTransactionFilters(): Resource<FilterDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchTransactionFilters()
            if (response.success) {
                response.data?.toFilterDomainModel()
            } else {
                throw Exception(response.message)
            }
        })
    }

    override suspend fun fetchTransaction(transactionId: String): Resource<TransactionDomainModel?> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.fetchTransaction(transactionId)
            if (response.success) {
                response.data?.toTransactionDomainModel(
                    formatterManager = formatterManager
                )
            } else {
                throw Exception(response.message)
            }
        })
    }

    override suspend fun deleteTransaction(transactionId: String): Resource<Boolean> {
        return safeApiCall(Dispatchers.IO, {
            val response = apiEndPoint.deleteTransaction(transactionId)
            response.success
        })
    }
}