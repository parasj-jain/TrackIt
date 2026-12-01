package com.paras.trackit.presentation.categories.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.components.BudgetItemCompose
import com.paras.trackit.core.ui.components.CategoryDetailGraphCompose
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
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest


@Composable
fun CategoryDetailScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    categoryId: String,
    viewModel: CategoryDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.CATEGORY_DETAIL_SCREEN,
        screenClass = AnalyticsScreenClasses.CATEGORY_DETAIL_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(CategoryDetailIntent.OnBackPressed)
    }


    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(CategoryDetailIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(CategoryDetailIntent.Refresh)
                }
            }
    }
    val transactions: LazyPagingItems<TransactionDomainModel> =
        viewModel.transactionsFlow.collectAsLazyPagingItems()
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is CategoryDetailEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is CategoryDetailEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }

                is CategoryDetailEffect.NavigateToTransactionDetail -> {
                    navHostController.navigate("transaction/${it.transactionId}")
                }

                is CategoryDetailEffect.NavigateToBudgetList -> {
                    navHostController.navigate(Route.BudgetList.route)
                }

                is CategoryDetailEffect.NavigateToEditCategory -> {
                    navHostController.navigate(
                        Route.EditCategory.route.replace("{categoryId}", it.categoryId)
                    )
                }
            }
        }
    }

    val isAppendLoading = transactions.loadState.append is LoadState.Loading
    val isAppendError = transactions.loadState.append is LoadState.Error

    LaunchedEffect(categoryId) {
        viewModel.sendIntent(CategoryDetailIntent.LoadData(categoryId))
    }

    ScreenComposable(
        modifier = Modifier.fillMaxWidth(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    title = stringResource(R.string.fetching_category_details_title),
                    subtitle = stringResource(R.string.fetching_category_details_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    title = stringResource(R.string.error_fetching_category_detail_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: (state.errorMessage?.value?.takeIf { it > 0 }
                            ?.let { stringResource(it) })
                ) {
                    viewModel.sendIntent(CategoryDetailIntent.LoadData(categoryId))
                }
            } else {
                CategoryDetailView(
                    innerPadding = innerPadding,
                    state = state,
                    isAppendLoading = isAppendLoading,
                    isAppendError = isAppendError,
                    transactions = transactions,
                    onBackPressed = {
                        viewModel.sendIntent(CategoryDetailIntent.OnBackPressed)
                    },
                    onEditCategoryClicked = {
                        viewModel.sendIntent(CategoryDetailIntent.OnEditCategoryClicked)
                    },
                    onDeleteCategoryClicked = {
                        viewModel.sendIntent(CategoryDetailIntent.OnDeleteCategoryClicked)
                    },
                    onTransactionClicked = {
                        viewModel.sendIntent(CategoryDetailIntent.OnTransactionClick(it))
                    },
                    onBudgetSeeAllClicked = {
                        viewModel.sendIntent(CategoryDetailIntent.OnBudgetSeeAllClicked)
                    },
                    onRefresh = {
                        viewModel.sendIntent(CategoryDetailIntent.Refresh)
                        transactions.refresh()
                    })
                ExpenseBottomSheet(
                    showBottomSheet = state.isDeleteConfirmationDialogVisible,
                    onDismiss = {
                        viewModel.sendIntent(CategoryDetailIntent.DismissDeleteCategoryBottomSheet)
                    }
                ) {
                    ConfirmationBottomSheetCompose(
                        title = stringResource(R.string.delete_category_sheet_title),
                        subtitle = htmlStringResource(R.string.delete_category_sheet_subtitle),
                        positiveButton = stringResource(R.string.delete),
                        negativeButton = stringResource(R.string.cancel),
                        onPositiveButtonClicked = {
                            viewModel.sendIntent(CategoryDetailIntent.OnDeleteCategoryConfirmClicked)
                        },
                        onNegativeButtonClicked = {
                            viewModel.sendIntent(CategoryDetailIntent.DismissDeleteCategoryBottomSheet)
                        }
                    )
                }
                LoadingDialog(isLoading = state.isLoadingDialog)
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun CategoryDetailView(
    innerPadding: PaddingValues,
    state: CategoryDetailState,
    isAppendLoading: Boolean,
    isAppendError: Boolean,
    transactions: LazyPagingItems<TransactionDomainModel>,
    onBackPressed: () -> Unit,
    onEditCategoryClicked: () -> Unit,
    onDeleteCategoryClicked: () -> Unit,
    onTransactionClicked: (String) -> Unit,
    onBudgetSeeAllClicked: () -> Unit,
    onRefresh: () -> Unit
) {
    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            ), isRefreshing = state.isRefreshing, onRefresh = onRefresh
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            ScreenHeaderCompose(
                leftIcon = IconModel(
                    iconResId = R.drawable.ic_close,
                    contentDescription = stringResource(R.string.category_details),
                    onClick = onBackPressed
                ), title = stringResource(R.string.category_details), rightIcons = listOf(
                    IconModel(
                        iconResId = R.drawable.ic_edit,
                        contentDescription = stringResource(R.string.edit_category),
                        onClick = onEditCategoryClicked
                    ),
                    IconModel(
                        iconResId = R.drawable.ic_delete,
                        contentDescription = stringResource(R.string.delete_category),
                        onClick = onDeleteCategoryClicked
                    )
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Category Hero Header Card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme.primaryContainer.copy(
                                            alpha = 0.4f
                                        )
                                    ), contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = state.categoryIconUrl,
                                    placeholder = painterResource(R.drawable.ic_category),
                                    error = painterResource(R.drawable.ic_category),
                                    contentDescription = state.categoryName,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = state.categoryName,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            if (!state.categoryDescription.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = state.categoryDescription,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // Total Spend Display Box
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = (IncomeGreen.takeIf { state.categoryType == TransactionType.Income.type }
                                    ?: ExpenseRed).copy(
                                    alpha = 0.3f
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = stringResource(R.string.total_income.takeIf {
                                            state.categoryType == TransactionType.Income.type
                                        } ?: R.string.total_expense).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold, letterSpacing = 1.sp
                                        ),
                                        color = IncomeGreen.takeIf {
                                            state.categoryType == TransactionType.Income.type
                                        } ?: ExpenseRed
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = state.totalAmount,
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = IncomeGreen.takeIf {
                                            state.categoryType == TransactionType.Income.type
                                        } ?: ExpenseRed
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Category Spend Analytics / Chart
                if (state.spends.isNotEmpty()) {
                    item {
                        CategoryDetailGraphCompose(
                            state.categoryName,
                            state.spends,
                            state.categoryType
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Associated Budgets Section
                if (state.budgets.isNotEmpty()) {
                    item {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SectionHeaderCompose(
                                leftIconResId = R.drawable.ic_budget,
                                sectionTitle = stringResource(R.string.budgets),
                                rightText = stringResource(R.string.see_all),
                                onRightIconClicked = onBudgetSeeAllClicked
                            )

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(horizontal = 2.dp)
                            ) {
                                items(
                                    items = state.budgets, key = { it.id }) { budget ->
                                    BudgetItemCompose(budget)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                // Transactions Section
                item {
                    SectionHeaderCompose(
                        leftIconResId = R.drawable.ic_transactions,
                        sectionTitle = stringResource(R.string.transactions)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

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
                                        .background(
                                            MaterialTheme.colorScheme.surfaceVariant
                                        ), contentAlignment = Alignment.Center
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
                                    text = stringResource(R.string.no_transactions_in_category_title),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = stringResource(R.string.no_transactions_in_category_subtitle),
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
                            title = stringResource(
                                R.string.fetching_transaction_for_category,
                                state.categoryName
                            ),
                            subtitle = stringResource(R.string.loading_transactions_subtitle)
                        )
                    }
                } else if (transactions.loadState.refresh is LoadState.Error) {
                    item {
                        ErrorCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(
                                R.string.error_loading_transactions_for_category,
                                state.categoryName
                            ),
                            subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                            onRetry = {
                                transactions.retry()
                            })
                    }
                }

                items(
                    count = transactions.itemCount,
                    key = { index -> transactions.peek(index)?.id ?: index }) { index ->
                    val transaction = transactions[index]
                    transaction?.let { transactionDomainModel ->
                        TransactionCompose(
                            transactionDomainModel = transactionDomainModel,
                            onTransactionClicked = onTransactionClicked,
                            updateBG = true,
                            isFirst = index == 0 || transactions.peek(index)?.header != null,
                            isLast = index == transactions.itemCount - 1 || transactions.peek(
                                index + 1
                            )?.header != null
                        )
                    }
                }

                item {
                    if (isAppendLoading) {
                        LoadingCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(
                                R.string.fetching_transaction_for_category,
                                state.categoryName
                            ),
                            subtitle = stringResource(R.string.loading_transactions_subtitle)
                        )
                    } else if (isAppendError) {
                        ErrorCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(
                                R.string.error_loading_transactions_for_category,
                                state.categoryName
                            ),
                            subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                            onRetry = {
                                transactions.retry()
                            })
                    }
                }
            }
        }
    }
}