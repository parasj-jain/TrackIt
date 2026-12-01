package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class DeleteBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {

    suspend operator fun invoke(budgetId: String): Resource<Unit> {
        return budgetRepository.deleteBudget(budgetId)
    }

}