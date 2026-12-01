package com.paras.trackit.presentation.budget.listing

import com.paras.trackit.core.base.UiEffect
import com.paras.trackit.core.base.UiIntent
import com.paras.trackit.core.base.UiState
import com.paras.trackit.core.network.Resource
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.domain.models.BudgetDomainModel

data class BudgetListState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val state: Resource<Unit>? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val errorMessageResId: Int? = null,
    val activeBudgets: List<BudgetDomainModel> = emptyList(),
    val upcomingBudgets: List<BudgetDomainModel> = emptyList(),
    val budgets: List<BudgetDomainModel> = emptyList(),
    val hasChanges: Boolean = false,
    val networkState: NetworkState = NetworkState.Available()
) : UiState

sealed interface BudgetListIntent : UiIntent {
    object BackButtonClicked : BudgetListIntent
    object LoadBudgets : BudgetListIntent
    object Refresh : BudgetListIntent
    data class BudgetClicked(val budgetId: String) : BudgetListIntent
    object CreateBudgetClicked : BudgetListIntent
    data class SetHasChanges(val hasChanges: Boolean) : BudgetListIntent
}

sealed interface BudgetListEffect : UiEffect {
    object NavigateBack : BudgetListEffect
    object NavigateToCreateBudget : BudgetListEffect
    data class NavigateToBudgetDetails(val budgetId: String) : BudgetListEffect
}