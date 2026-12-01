package com.paras.trackit.presentation.insight

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.paras.trackit.core.ui.components.CardHeaderRow
import com.paras.trackit.core.ui.components.InsightCashFlowLineChartCompose
import com.paras.trackit.core.ui.components.InsightTopCategoriesBarChartCompose
import com.paras.trackit.core.ui.components.InsightTotalExpenseLineChartCompose
import com.paras.trackit.core.ui.components.OneLineInsightsCompose
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.TransactionCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.SectionHeaderCompose
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.InsightPeriod
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.CategoryGraphDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel

@Composable
fun InsightScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: InsightViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.INSIGHT_SCREEN,
        screenClass = AnalyticsScreenClasses.INSIGHT_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    LaunchedEffect(Unit) {
        viewModel.sendIntent(InsightIntent.LoadData)
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is InsightEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }

                is InsightEffect.NavigateTransactionDetail -> {
                    navHostController.navigate("transaction/${effect.transactionId}")
                }
            }
        }
    }
    if (state.isLoading) {
        LoadingCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.loading_insight_data_title),
            subtitle = stringResource(R.string.loading_insight_data_subtitle)
        )
    } else if (state.isError) {
        ErrorCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.error_loading_insight_data_title),
            subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) }
        ) {
            viewModel.sendIntent(InsightIntent.LoadData)
        }
    } else {
        InsightView(
            innerPadding = innerPadding,
            state = state,
            onPeriodSelected = { period ->
                viewModel.sendIntent(InsightIntent.PeriodSelected(period))
            },
            onPrevClicked = {
                viewModel.sendIntent(InsightIntent.PrevPeriodClicked)
            },
            onNextClicked = {
                viewModel.sendIntent(InsightIntent.NextPeriodClicked)
            },
        ) {
            viewModel.sendIntent(InsightIntent.TransactionClicked(it))
        }
    }
}

@Composable
private fun InsightView(
    innerPadding: PaddingValues,
    state: InsightState,
    onPeriodSelected: (InsightPeriod) -> Unit,
    onPrevClicked: () -> Unit,
    onNextClicked: () -> Unit,
    onTransactionClicked: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                bottom = innerPadding.calculateBottomPadding(),
            )
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        ScreenHeaderCompose(
            leftIcon = null,
            title = stringResource(R.string.insight),
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Period Segmented Control Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InsightPeriodTab(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.week),
                    isSelected = state.selectedPeriod == InsightPeriod.Weekly,
                    onClick = { onPeriodSelected(InsightPeriod.Weekly) },
                )
                InsightPeriodTab(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.month),
                    isSelected = state.selectedPeriod == InsightPeriod.Monthly,
                    onClick = { onPeriodSelected(InsightPeriod.Monthly) },
                )
                InsightPeriodTab(
                    modifier = Modifier.weight(1f),
                    text = stringResource(R.string.year),
                    isSelected = state.selectedPeriod == InsightPeriod.Yearly,
                    onClick = { onPeriodSelected(InsightPeriod.Yearly) },
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f, fill = true)
                .padding(top = 16.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                // Date Range Navigator
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(36.dp)
                                .click(onClick = onPrevClicked),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_keyboard_down),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(90f),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    contentDescription = stringResource(R.string.previous_period),
                                )
                            }
                        }
                        Text(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            text = state.rangeText,
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(36.dp)
                                .click(
                                    enabled = state.isNextButtonDisabled.not(),
                                    onClick = onNextClicked
                                ),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_keyboard_down),
                                    modifier = Modifier
                                        .size(20.dp)
                                        .rotate(270f),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = .3f.takeIf { state.isNextButtonDisabled } ?: 1f
                                    ),
                                    contentDescription = stringResource(R.string.next_period),
                                )
                            }
                        }
                    }
                }
            }
            item {
                TotalExpenseCardReportCompose(
                    period = state.selectedPeriod,
                    totalExpenseChart = state.totalExpenseChart,
                )
            }
            item {
                CategoryCardReportCompose(categoryGraph = state.topCategories)
            }
            item {
                CashFlowReportCompose(cashFlowGraph = state.cashFlowChart)
            }
            if (state.top5Expense.isNotEmpty()) {
                item {
                    TopSpendingReportCompose(
                        topSpending = state.top5Expense,
                        onTransactionClicked = onTransactionClicked,
                    )
                }
            }
            if (state.insights.isNotEmpty()) {
                item {
                    Column {
                        SectionHeaderCompose(
                            leftIconResId = R.drawable.ic_key_points,
                            sectionTitle = stringResource(R.string.key_points),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        state.insights.forEach {
                            Spacer(modifier = Modifier.height(10.dp))
                            OneLineInsightsCompose(it)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightPeriodTab(
    modifier: Modifier = Modifier,
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = modifier
            .click(enabled = true, onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        border = if (isSelected) BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
        ) else null,
    ) {
        Text(
            modifier = Modifier.padding(vertical = 10.dp),
            text = text,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
        )
    }
}

@Composable
private fun getExpenseCardSubtitle(
    period: InsightPeriod,
    percentage: Double,
): AnnotatedString {
    return when (period) {
        InsightPeriod.Yearly -> {
            if (percentage > 0) {
                htmlStringResource(R.string.yearly_spending_more_text, percentage)
            } else {
                htmlStringResource(R.string.yearly_spending_less_text, -percentage)
            }
        }

        InsightPeriod.Monthly -> {
            if (percentage > 0) {
                htmlStringResource(R.string.monthly_spending_more_text, percentage)
            } else {
                htmlStringResource(R.string.monthly_spending_less_text, -percentage)
            }
        }

        InsightPeriod.Weekly -> {
            if (percentage > 0) {
                htmlStringResource(R.string.weekly_spending_more_text, percentage)
            } else {
                htmlStringResource(R.string.weekly_spending_less_text, -percentage)
            }
        }
    }
}

@Composable
private fun TotalExpenseCardReportCompose(
    period: InsightPeriod,
    totalExpenseChart: TotalExpenseChart?,
) {
    totalExpenseChart ?: return
    val isExpenseHappened = totalExpenseChart.totalExpenseGraph.any { it.amount > 0 }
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
                iconResId = R.drawable.ic_transactions,
                title = stringResource(R.string.total_expense),
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = totalExpenseChart.totalExpense,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (isExpenseHappened) {
                val isMore = totalExpenseChart.expenseChangePercent > 0
                val badgeColor = if (isMore) ExpenseRed else IncomeGreen

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeColor.copy(alpha = 0.12f),
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        text = getExpenseCardSubtitle(
                            period,
                            totalExpenseChart.expenseChangePercent,
                        ),
                        color = badgeColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                InsightTotalExpenseLineChartCompose(totalExpenseChart.totalExpenseGraph)
            } else {
                EmptyCardText(
                    text = stringResource(R.string.empty_expense_data),
                    iconResId = R.drawable.ic_insight,
                )
            }
        }
    }
}

@Composable
private fun EmptyCardText(
    text: String,
    iconResId: Int = R.drawable.ic_insight,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(iconResId),
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = text,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CategoryCardReportCompose(
    categoryGraph: List<CategoryGraphDomainModel>,
) {
    val hasCategories = categoryGraph.any { it.percentage > 0.0 }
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
                iconResId = R.drawable.ic_category,
                title = stringResource(R.string.top_categories),
            )
            if (hasCategories) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    InsightTopCategoriesBarChartCompose(categoryGraph)
                }
            } else {
                EmptyCardText(
                    text = stringResource(R.string.empty_category_data),
                    iconResId = R.drawable.ic_category,
                )
            }
        }
    }
}

@Composable
private fun CashFlowReportCompose(
    cashFlowGraph: CashFlowChart?,
) {
    cashFlowGraph ?: return
    val isCashFlowHappened = cashFlowGraph.cashFlowGraph.income.any { it.amount > 0 } ||
            cashFlowGraph.cashFlowGraph.expense.any { it.amount > 0 }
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
            if (isCashFlowHappened) {
                Text(
                    text = cashFlowGraph.cashFlow,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(16.dp))
                InsightCashFlowLineChartCompose(cashFlowGraph.cashFlowGraph)
            } else {
                EmptyCardText(
                    text = stringResource(R.string.empty_cash_flow_data),
                    iconResId = R.drawable.ic_wallet,
                )
            }
        }
    }
}

@Composable
private fun TopSpendingReportCompose(
    topSpending: List<TransactionDomainModel>,
    onTransactionClicked: (String) -> Unit,
) {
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
                iconResId = R.drawable.ic_transactions,
                title = stringResource(R.string.top_spending)
            )
            Spacer(modifier = Modifier.height(16.dp))
            topSpending.forEachIndexed { index, transaction ->
                if (index > 0) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                }
                TransactionCompose(transaction, onTransactionClicked)
            }
        }
    }
}

@Composable
@Preview
private fun InsightPreview() {
    InsightView(
        innerPadding = PaddingValues(10.dp),
        state = InsightState(),
        onPeriodSelected = {

        },
        onPrevClicked = {

        },
        onNextClicked = {

        },
    ) {

    }
}
