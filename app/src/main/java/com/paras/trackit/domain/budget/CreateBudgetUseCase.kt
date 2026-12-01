package com.paras.trackit.domain.budget

import com.paras.trackit.core.network.Resource
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class CreateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {

    suspend operator fun invoke(
        name: String,
        amount: Double,
        categoryId: String?,
        startDate: Long,
        endDate: Long
    ): Resource<BudgetDomainModel?> {
        return budgetRepository.createBudget(
            name = name,
            amount = amount,
            categoryId = categoryId,
            startDate = startDate,
            endDate = endDate
        )
    }
}