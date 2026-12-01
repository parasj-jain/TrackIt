package com.paras.trackit.domain.repositories

import androidx.paging.PagingData
import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.models.BudgetsDomainModel
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun createBudget(
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?>

    suspend fun updateBudget(
        budgetId: String,
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?>

    suspend fun fetchBudgets(): Resource<BudgetsDomainModel?>

    suspend fun fetchBudget(budgetId: String): Resource<BudgetDomainModel?>

    suspend fun deleteBudget(budgetId: String): Resource<Unit>
    suspend fun fetchPreviousBudgets(): Flow<PagingData<BudgetDomainModel>>

}