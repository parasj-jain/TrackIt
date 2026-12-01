package com.paras.trackit.presentation.budget.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.TransactionCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.components.generic.SectionHeaderCompose
import com.paras.trackit.core.ui.theme.success
import com.paras.trackit.core.ui.theme.warning
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun BudgetDetailScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    budgetId: String,
    viewModel: BudgetDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.BUDGET_DETAIL_SCREEN,
        screenClass = AnalyticsScreenClasses.BUDGET_DETAIL_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val transactions: LazyPagingItems<TransactionDomainModel> =
        viewModel.transactionsFlow.collectAsLazyPagingItems()

    BackHandler {
        viewModel.sendIntent(BudgetDetailIntent.OnBackPressed)
    }

    val isAppendLoading = transactions.loadState.append is LoadState.Loading
    val isAppendError = transactions.loadState.append is LoadState.Error

    LaunchedEffect(budgetId) {
        viewModel.sendIntent(BudgetDetailIntent.LoadData(budgetId))
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is BudgetDetailEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is BudgetDetailEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }

                is BudgetDetailEffect.NavigateToTransactionDetail -> {
                    navHostController.navigate(
                        Route.TransactionDetail.route.replace(
                            "{transactionId}",
                            effect.transactionId
                        )
                    )
                }

                is BudgetDetailEffect.NavigateToEditBudgetScreen -> {
                    navHostController.navigate(
                        Route.EditBudget.route.replace("{budgetId}", effect.budgetId),
                    )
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
                    subtitle = stringResource(R.string.loading_budgets_subtitle)
                )
            } else if (state.errorMessage != null && state.budget == null) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.error_loading_budgets_title),
                    subtitle = state.errorMessage
                ) {
                    viewModel.sendIntent(BudgetDetailIntent.LoadData(budgetId))
                }
            } else {
                BudgetDetailView(
                    innerPadding = innerPadding,
                    state = state,
                    isAppendLoading = isAppendLoading,
                    isAppendError = isAppendError,
                    transactions = transactions,
                    onBackPressed = remember {
                        {
                        viewModel.sendIntent(BudgetDetailIntent.OnBackPressed)
                        }
                    },
                    onTransactionClicked = remember {
                        { txId ->
                        viewModel.sendIntent(BudgetDetailIntent.OnTransactionClick(txId))
                        }
                    },
                    onBudgetEditClicked = remember {
                        {
                        viewModel.sendIntent(BudgetDetailIntent.OnBudgetEditClick)
                        }
                    },
                    onBudgetDeleteClicked = remember {
                        {
                        viewModel.sendIntent(BudgetDetailIntent.OnBudgetDeleteClick)
                        }
                    },
                    onRefresh = remember {
                        {
                        viewModel.sendIntent(BudgetDetailIntent.Refresh)
                        transactions.refresh()
                        }
                    }
                )
            }
            ExpenseBottomSheet(
                showBottomSheet = state.isDeleteBudgetConfirmationDialogVisible,
                onDismiss = {
                    viewModel.sendIntent(BudgetDetailIntent.DismissBudgetDeleteDialog)
                }
            ) {
                ConfirmationBottomSheetCompose(
                    title = stringResource(R.string.delete_budget_sheet_title),
                    subtitle = htmlStringResource(R.string.delete_budget_sheet_subtitle),
                    positiveButton = stringResource(R.string.delete),
                    negativeButton = stringResource(R.string.cancel),
                    onPositiveButtonClicked = {
                        viewModel.sendIntent(BudgetDetailIntent.OnBudgetDeleteConfirm)
                    },
                    onNegativeButtonClicked = {
                        viewModel.sendIntent(BudgetDetailIntent.DismissBudgetDeleteDialog)
                    }
                )
            }
            LoadingDialog(isLoading = state.isLoadingDialog)
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun BudgetDetailView(
    innerPadding: PaddingValues,
    state: BudgetDetailState,
    isAppendLoading: Boolean,
    isAppendError: Boolean,
    transactions: LazyPagingItems<TransactionDomainModel>,
    onBackPressed: () -> Unit,
    onTransactionClicked: (String) -> Unit,
    onBudgetEditClicked: () -> Unit,
    onBudgetDeleteClicked: () -> Unit,
    onRefresh: () -> Unit
) {
    val textOf = stringResource(R.string.text_of)

    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            ),
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            ScreenHeaderCompose(
                leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackPressed),
                title = state.budget?.name ?: stringResource(R.string.budget),
                rightIcons = listOf(
                    IconModel(iconResId = R.drawable.ic_edit, onClick = onBudgetEditClicked),
                    IconModel(iconResId = R.drawable.ic_delete, onClick = onBudgetDeleteClicked)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Budget Overview Card
                state.budget?.let { budget ->
                    item {
                        val progressColor = when {
                            budget.isExceeded -> MaterialTheme.colorScheme.error
                            budget.percentUsed.value > 85.0 -> MaterialTheme.colorScheme.warning
                            else -> MaterialTheme.colorScheme.success
                        }

                        val progressBgColor = when {
                            budget.isExceeded -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f)
                            budget.percentUsed.value > 85.0 -> MaterialTheme.colorScheme.warning.copy(
                                alpha = 0.15f
                            )

                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        modifier = Modifier.size(56.dp),
                                        shape = RoundedCornerShape(16.dp),
                                        color = progressBgColor
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(12.dp),
                                            contentAlignment = Alignment.Center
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
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = budget.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = budget.categoryName
                                                ?: stringResource(R.string.text_all_expenses),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (budget.startDate.formattedValue.isNotEmpty() && budget.endDate.formattedValue.isNotEmpty()) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    painter = painterResource(R.drawable.ic_date),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                        alpha = 0.7f
                                                    )
                                                )
                                                Text(
                                                    text = "${budget.startDate.formattedValue} - ${budget.endDate.formattedValue}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                                        alpha = 0.8f
                                                    ),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = progressBgColor
                                    ) {
                                        Text(
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 6.dp
                                            ),
                                            text = budget.percentUsed.formattedValue,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = progressColor
                                        )
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = buildAnnotatedString {
                                                withStyle(
                                                    SpanStyle(
                                                        color = progressColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append(budget.spent.formattedValue)
                                                }
                                                withStyle(
                                                    SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                ) {
                                                    append(" ")
                                                    append(textOf)
                                                    append(" ")
                                                    append(budget.amount.formattedValue)
                                                }
                                            },
                                            style = MaterialTheme.typography.bodyMedium
                                        )

                                        if (budget.remaining.formattedValue.isNotEmpty()) {
                                            Text(
                                                text = budget.remaining.formattedValue,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    LinearProgressIndicator(
                                        progress = {
                                            (budget.percentUsed.value / 100.0).toFloat()
                                                .coerceIn(0f, 1f)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(RoundedCornerShape(5.dp)),
                                        color = progressColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // Transactions Header
                item {
                    SectionHeaderCompose(
                        leftIconResId = R.drawable.ic_transactions,
                        sectionTitle = stringResource(R.string.transactions)
                    )
                }

                // Transactions List / Empty State
                if (transactions.itemCount == 0 && transactions.loadState.refresh is LoadState.NotLoading) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_transactions),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = stringResource(R.string.empty_transactions_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.empty_transactions_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else if (transactions.loadState.refresh is LoadState.Loading) {
                    item {
                        LoadingCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.loading_transactions_title),
                            subtitle = stringResource(R.string.loading_transactions_subtitle)
                        )
                    }
                } else if (transactions.loadState.refresh is LoadState.Error) {
                    item {
                        ErrorCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.error_loading_transactions_title),
                            subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                            onRetry = { transactions.retry() }
                        )
                    }
                }

                items(
                    count = transactions.itemCount,
                    key = transactions.itemKey { it.id },
                    contentType = transactions.itemContentType { "Transaction" }
                ) { index ->
                    val transaction = transactions[index]
                    transaction?.let { transactionDomainModel ->
                        TransactionCompose(
                            transactionDomainModel = transactionDomainModel,
                            onTransactionClicked = onTransactionClicked,
                            updateBG = true,
                            isFirst = index == 0 || transactions.peek(index)?.header != null,
                            isLast = index == transactions.itemCount - 1 || transactions.peek(index + 1)?.header != null
                        )
                    }
                }

                item {
                    if (isAppendLoading) {
                        LoadingCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.loading_transactions_title),
                            subtitle = stringResource(R.string.loading_transactions_subtitle)
                        )
                    } else if (isAppendError) {
                        ErrorCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.error_loading_transactions_title),
                            subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                            onRetry = { transactions.retry() }
                        )
                    }
                }
            }
        }
    }
}
