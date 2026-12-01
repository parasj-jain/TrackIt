package com.paras.trackit.domain.repositories

import androidx.paging.PagingData
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.FilterDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {

    suspend fun createTransaction(
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String? = null,
        merchantName: String? = null
    ): Resource<String?>

    suspend fun editTransaction(
        transactionId: String,
        amount: String,
        categoryId: String,
        type: String,
        date: Long,
        currency: String,
        paymentMethod: String,
        tags: List<String>,
        details: String? = null,
        merchantName: String? = null
    ) : Resource<String?>

    fun fetchTransactions(
        from: Long?,
        to: Long?,
        minAmount: Double?,
        maxAmount: Double?,
        type: String?,
        categories: List<String>,
        paymentMethods: List<String>,
        tags: List<String>,
        query: String? = null
    ): Flow<PagingData<TransactionDomainModel>>

    suspend fun loadTransactionFilters(): Resource<FilterDomainModel?>

    suspend fun fetchTransaction(
        transactionId: String
    ): Resource<TransactionDomainModel?>

    suspend fun deleteTransaction(
        transactionId: String
    ): Resource<Boolean>
}