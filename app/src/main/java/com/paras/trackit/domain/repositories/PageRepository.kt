package com.paras.trackit.domain.repositories

import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.domain.models.DashboardPageDomainModel
import com.paras.trackit.domain.models.TransactionAddPageDomainModel

interface PageRepository {
    suspend fun fetchDashboardPage(): Resource<DashboardPageDomainModel?>
    suspend fun fetchTransactionAddPage(): Resource<TransactionAddPageDomainModel?>
    suspend fun fetchCreateCategoryPage(): Resource<List<DropDownItemModel>>
}