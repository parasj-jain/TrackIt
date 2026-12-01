package com.paras.trackit.presentation.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.ui.components.BudgetItemCompose
import com.paras.trackit.core.ui.components.CardHeaderRow
import com.paras.trackit.core.ui.components.CategorySectionCompose
import com.paras.trackit.core.ui.components.DashboardCashFlowChart
import com.paras.trackit.core.ui.components.ExpenseIncomeCardCompose
import com.paras.trackit.core.ui.components.TransactionCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.SectionHeaderCompose
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun DashboardScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    onViewAllTransactionClicked: () -> Unit,
    dashboardViewModel: DashboardViewModel = hiltViewModel()
) {
    val state by dashboardViewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.DASHBOARD_SCREEN,
        screenClass = AnalyticsScreenClasses.DASHBOARD_SCREEN,
        analyticsTracker = dashboardViewModel.analyticsTracker
    )

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                if (it) {
                    dashboardViewModel.sendIntent(DashboardIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        dashboardViewModel.sendIntent(DashboardIntent.LoadData)
        dashboardViewModel.effect.collectLatest { effect ->
            when (effect) {
                is DashboardEffect.NavigateToCategory -> {
                    navHostController.navigate(
                        Route.CategoryDetails.route
                            .replace("{categoryId}", effect.categoryId)
                    )
                }

                is DashboardEffect.NavigateToTransaction -> {
                    navHostController.navigate(
                        Route.TransactionDetail.route
                            .replace("{transactionId}", effect.transactionId)
                    )
                }

                is DashboardEffect.NavigateToBudget -> {
                    navHostController.navigate(
                        Route.BudgetDetail.route
                            .replace("{budgetId}", effect.budgetId)
                    )
                }

                is DashboardEffect.NavigateToCategoryList -> {
                    navHostController.navigate(Route.CategoryList.route)
                }

                is DashboardEffect.NavigateToBudgetList -> {
                    navHostController.navigate(Route.BudgetList.route)
                }

                is DashboardEffect.NavigateToTransactionList -> {
                    onViewAllTransactionClicked()
                }

                is DashboardEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    if (state.isError) {
        ErrorCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.common_error_title),
            subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: state.errorMessage?.value?.let { stringResource(it) },
            onRetry = {
                dashboardViewModel.sendIntent(DashboardIntent.Retry)
            }
        )
    } else {
        DashboardView(
            innerPadding = innerPadding,
            state = state,
            onTransactionListClicked = {
                dashboardViewModel.sendIntent(DashboardIntent.TransactionSeeAllClicked)
            },
            onBudgetListClicked = {
                dashboardViewModel.sendIntent(DashboardIntent.BudgetSeeAllClicked)
            },
            onCategoryListClicked = {
                dashboardViewModel.sendIntent(DashboardIntent.CategorySeeAllClicked)
            },
            onCategoryClicked = { categoryId ->
                dashboardViewModel.sendIntent(DashboardIntent.CategoryClicked(categoryId))
            },
            onBudgetClicked = { budgetId ->
                dashboardViewModel.sendIntent(DashboardIntent.BudgetClicked(budgetId))
            },
            onTransactionClicked = { transactionId ->
                dashboardViewModel.sendIntent(DashboardIntent.TransactionClicked(transactionId))
            },
            onRefresh = {
                dashboardViewModel.sendIntent(DashboardIntent.Refresh)
            }
        )
    }
}

@Composable
private fun DashboardView(
    innerPadding: PaddingValues,
    state: DashboardState,
    onTransactionListClicked: () -> Unit,
    onBudgetListClicked: () -> Unit,
    onCategoryListClicked: () -> Unit,
    onCategoryClicked: (String) -> Unit,
    onBudgetClicked: (String) -> Unit,
    onTransactionClicked: (String) -> Unit,
    onRefresh: () -> Unit
) {
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = 16.dp,
                bottom = innerPadding.calculateBottomPadding() + 16.dp,
                start = 16.dp,
                end = 16.dp
            )
        ) {
            item {
                ExpenseIncomeCardCompose(
                    isLoading = state.isLoading,
                    currentMonth = state.expenseSummaryDomain?.currentMonth ?: EMPTY,
                    totalBalance = state.expenseSummaryDomain?.totalBalance?.formattedValue,
                    totalIncome = state.expenseSummaryDomain?.totalIncome?.formattedValue,
                    totalExpense = state.expenseSummaryDomain?.totalExpense?.formattedValue
                )
            }

            item {
                if (state.monthChart.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            CardHeaderRow(
                                iconResId = R.drawable.ic_wallet,
                                title = stringResource(R.string.cash_flow),
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            DashboardCashFlowChart(state.monthChart)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))

                CategorySectionCompose(
                    isLoading = state.isLoading,
                    categories = state.categories,
                    onSeeAllClicked = onCategoryListClicked,
                    onCategoryClicked = onCategoryClicked
                )
            }

            if (state.budgets.isNotEmpty() || state.isLoading) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))

                    SectionHeaderCompose(
                        isLoading = state.isLoading,
                        leftIconResId = R.drawable.ic_budget,
                        sectionTitle = stringResource(R.string.budgets),
                        rightText = stringResource(R.string.see_all),
                        onRightIconClicked = onBudgetListClicked
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.budgets,
                            key = { item -> item.id }
                        ) { budget ->
                            BudgetItemCompose(
                                budgetDomainModel = budget,
                                onClick = { onBudgetClicked(budget.id) }
                            )
                        }
                    }
                }
            }

            if (state.transactions.isNotEmpty() || state.isLoading) {
                item {
                    Spacer(modifier = Modifier.height(24.dp))

                    SectionHeaderCompose(
                        isLoading = state.isLoading,
                        leftIconResId = R.drawable.ic_transactions,
                        sectionTitle = stringResource(R.string.recent_transactions),
                        rightText = stringResource(R.string.see_all),
                        onRightIconClicked = onTransactionListClicked
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                itemsIndexed(
                    items = state.transactions,
                    key = { _, item -> item.id }
                ) { index, transaction ->
                    TransactionCompose(
                        transactionDomainModel = transaction,
                        onTransactionClicked = onTransactionClicked,
                        updateBG = true,
                        isFirst = index == 0,
                        isLast = index == state.transactions.lastIndex
                    )
                }
            }
        }
    }
}

@Composable
@Preview(showSystemUi = true)
private fun DashboardPreview() {
    DashboardView(
        innerPadding = PaddingValues(10.dp),
        state = preview1,
        onTransactionListClicked = {},
        onBudgetListClicked = {},
        onCategoryListClicked = {},
        onCategoryClicked = {},
        onBudgetClicked = {},
        onTransactionClicked = {},
        onRefresh = {}
    )
}