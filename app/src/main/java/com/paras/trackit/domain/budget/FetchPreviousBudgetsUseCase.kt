package com.paras.trackit.domain.budget

import com.paras.trackit.domain.repositories.BudgetRepository
import javax.inject.Inject

class FetchPreviousBudgetsUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository
) {

    suspend operator fun invoke() = budgetRepository.fetchPreviousBudgets()

}