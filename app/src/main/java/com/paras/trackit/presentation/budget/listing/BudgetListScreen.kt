package com.paras.trackit.presentation.budget.listing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.BudgetItemCompose
import com.paras.trackit.core.ui.components.HorizonDivider
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.theme.success
import com.paras.trackit.core.ui.theme.warning
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.domain.models.BudgetDomainModel
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BudgetListScreen(
    navHostController: NavHostController,
    viewModel: BudgetListViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.BUDGET_LIST_SCREEN,
        screenClass = AnalyticsScreenClasses.BUDGET_LIST_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val previousBudgets: LazyPagingItems<BudgetDomainModel> =
        viewModel.previousBudgets.collectAsLazyPagingItems()

    BackHandler {
        viewModel.sendIntent(BudgetListIntent.BackButtonClicked)
    }

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(BudgetListIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(BudgetListIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is BudgetListEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is BudgetListEffect.NavigateToBudgetDetails -> {
                    navHostController.navigate(
                        Route.BudgetDetail.route.replace("{budgetId}", effect.budgetId),
                    )
                }

                is BudgetListEffect.NavigateToCreateBudget -> {
                    navHostController.navigate(Route.CreateBudget.route)
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.loading_budgets_title),
                    subtitle = stringResource(R.string.loading_budgets_subtitle),
                )
            } else if (state.isError) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.error_loading_budgets_title),
                    subtitle = state.errorMessage
                        ?: state.errorMessageResId?.let { stringResource(it) },
                ) {
                    viewModel.sendIntent(BudgetListIntent.LoadBudgets)
                }
            } else {
                Column {
                    BudgetListView(
                        state = state,
                        previousBudgets = previousBudgets,
                        onBackPressed = {
                            viewModel.sendIntent(BudgetListIntent.BackButtonClicked)
                        },
                        onCreateBudget = {
                            viewModel.sendIntent(BudgetListIntent.CreateBudgetClicked)
                        },
                        onBudgetClick = { budgetId ->
                            viewModel.sendIntent(BudgetListIntent.BudgetClicked(budgetId))
                        },
                        onRefresh = {
                            viewModel.sendIntent(BudgetListIntent.Refresh)
                        },
                    )
                }
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun BudgetListView(
    state: BudgetListState,
    previousBudgets: LazyPagingItems<BudgetDomainModel>,
    onBackPressed: () -> Unit,
    onCreateBudget: () -> Unit,
    onBudgetClick: (String) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackPressed),
            title = stringResource(R.string.budget),
            rightIcons = listOf(
                IconModel(
                    iconResId = R.drawable.ic_add,
                    onClick = onCreateBudget,
                    contentDescription = stringResource(R.string.create_budget),
                ),
            ),
        )

        Spacer(modifier = Modifier.height(16.dp))

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (state.isLoading.not() && state.activeBudgets.isEmpty() &&
                    state.upcomingBudgets.isEmpty()
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
                                modifier = Modifier.size(80.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_budget),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.empty_budgets_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_budgets_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                if (state.activeBudgets.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.active_budgets),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    if (state.activeBudgets.isNotEmpty()) {
                        items(
                            items = state.activeBudgets,
                            key = { budget -> budget.id },
                        ) { budget ->
                            BudgetCardItem(
                                budget = budget,
                                onBudgetClick = onBudgetClick,
                            )
                        }
                    }
                }

                if (state.upcomingBudgets.isNotEmpty()) {
                    item {
                        HorizonDivider()
                        Text(
                            text = stringResource(R.string.upcoming_budgets),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (state.upcomingBudgets.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(20.dp))
                            LazyRow {
                                items(
                                    items = state.upcomingBudgets,
                                    key = { budget -> budget.id },
                                ) { budget ->
                                    BudgetItemCompose(
                                        budgetDomainModel = budget,
                                        onClick = { onBudgetClick(budget.id) },
                                    )
                                }
                            }
                        }
                    }
                }

                if (previousBudgets.itemCount > 0) {
                    item {
                        HorizonDivider()
                        Text(
                            text = stringResource(R.string.previous_budgets),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        LazyRow {
                            items(
                                count = previousBudgets.itemCount,
                                key = { index -> previousBudgets.peek(index)?.id ?: index }
                            ) { index ->
                                val budgets = previousBudgets[index]
                                budgets?.let { transactionDomainModel ->
                                    BudgetItemCompose(
                                        budgetDomainModel = transactionDomainModel,
                                        onClick = { onBudgetClick(transactionDomainModel.id) },
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Default,
            buttonText = stringResource(R.string.create_budget),
            onClick = onCreateBudget,
        )
    }
}

@Composable
private fun BudgetCardItem(
    budget: BudgetDomainModel,
    onBudgetClick: (String) -> Unit,
) {
    val textOf = stringResource(R.string.text_of)

    val progressColor = when {
        budget.isExceeded -> MaterialTheme.colorScheme.error
        budget.percentUsed.value > 85.0 -> MaterialTheme.colorScheme.warning
        else -> MaterialTheme.colorScheme.success
    }

    val progressBgColor = when {
        budget.isExceeded -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
        budget.percentUsed.value > 85.0 -> MaterialTheme.colorScheme.warning.copy(alpha = 0.15f)
        else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .click { onBudgetClick(budget.id) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = progressBgColor,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        AsyncImage(
                            modifier = Modifier.fillMaxSize(),
                            model = budget.icon,
                            error = painterResource(R.drawable.ic_budget),
                            placeholder = painterResource(R.drawable.ic_budget),
                            contentDescription = budget.name
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = budget.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = budget.categoryName
                            ?: stringResource(R.string.text_all_expenses),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (budget.startDate.formattedValue.isNotEmpty() && budget.endDate.formattedValue.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_date),
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            )
                            Text(
                                text = "${budget.startDate.formattedValue} - ${budget.endDate.formattedValue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = progressBgColor,
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        text = budget.percentUsed.formattedValue,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = progressColor,
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = progressColor,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            ) {
                                append(budget.spent.formattedValue)
                            }
                            withStyle(
                                SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            ) {
                                append(" ")
                                append(textOf)
                                append(" ")
                                append(budget.amount.formattedValue)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                    )

                    if (budget.remaining.formattedValue.isNotEmpty()) {
                        Text(
                            text = budget.remaining.formattedValue,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { (budget.percentUsed.value / 100.0).toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun BudgetComposePreview() {
    MaterialTheme {
        BudgetCardItem(
            budget = BudgetDomainModel(
                id = "1",
                name = "Monthly Budget",
                categoryId = null,
                categoryName = "Food & Dining",
                icon = null,
                amount = FormattedField(formattedValue = "$1,000.00", value = 1000.0),
                spent = FormattedField(formattedValue = "$500.00", value = 500.0),
                remaining = FormattedField(formattedValue = "$500.00 left", value = 500.0),
                percentUsed = FormattedField(formattedValue = "50%", value = 50.0),
                isExceeded = false,
                startDate = FormattedField(formattedValue = "2024-01-01", value = 0),
                endDate = FormattedField(formattedValue = "2024-01-31", value = 0),
            ),
        ) { _ -> }
    }
}
