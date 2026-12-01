package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class UpdateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {
    suspend operator fun invoke(
        budgetId: String,
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?> {
        return budgetRepository.updateBudget(budgetId, name, amount, categoryId, startDate, endDate)
    }
}