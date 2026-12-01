package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class FetchBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {
    suspend operator fun invoke(budgetId: String): Resource<BudgetDomainModel?> {
        return budgetRepository.fetchBudget(budgetId)
    }
}