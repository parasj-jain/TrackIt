package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BudgetsDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class FetchBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {

    suspend operator fun invoke(): Resource<BudgetsDomainModel?> {
        return budgetRepository.fetchBudgets()
    }
}