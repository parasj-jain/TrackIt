package com.paras.trackit.presentation.transactions.listing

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.FilterRemovableChip
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.TransactionCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.domain.models.TransactionDomainModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TransactionListScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: TransactionListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val transactions: LazyPagingItems<TransactionDomainModel> =
        viewModel.transactionsFlow.collectAsLazyPagingItems()

    TrackScreenView(
        screenName = AnalyticsScreenNames.TRANSACTION_LIST_SCREEN,
        screenClass = AnalyticsScreenClasses.TRANSACTION_LIST_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    val isAppendLoading = transactions.loadState.append is LoadState.Loading
    val isAppendError = transactions.loadState.append is LoadState.Error

    // Dismiss filter when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            viewModel.sendIntent(TransactionListIntent.CloseFilterView)
        }
    }

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(TransactionListIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(TransactionListIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(TransactionListIntent.LoadData)
    }

    LaunchedEffect(transactions.loadState.refresh) {
        if (transactions.loadState.refresh !is LoadState.Loading) {
            viewModel.sendIntent(TransactionListIntent.SetRefreshing(false))
        }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is TransactionListEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }

                is TransactionListEffect.NavigateToTransactionDetail -> {
                    navHostController.navigate("transaction/${it.transactionId}")
                }

                is TransactionListEffect.NavigateToBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }
            }
        }
    }

    val isInitialLoading =
        transactions.loadState.refresh is LoadState.Loading && transactions.itemCount == 0
    val isInitialError =
        transactions.loadState.refresh is LoadState.Error && transactions.itemCount == 0

    if (isInitialLoading) {
        LoadingCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.loading_transactions_title),
            subtitle = stringResource(R.string.loading_transactions_subtitle)
        )
    } else if (isInitialError) {
        ErrorCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.error_loading_transactions_title),
            subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) },
            onRetry = {
                transactions.retry()
            }
        )
    } else {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            TransactionListView(
                innerPadding = innerPadding,
                state = state,
                isAppendLoading = isAppendLoading,
                isAppendError = isAppendError,
                transactions = transactions,
                onFilterClicked = {
                    viewModel.sendIntent(TransactionListIntent.FilterClicked)
                },
                onSearchIconClicked = {
                    viewModel.sendIntent(TransactionListIntent.ToggleSearch)
                },
                onSearchQueryChanged = { query ->
                    viewModel.sendIntent(TransactionListIntent.OnSearchQueryChanged(query))
                },
                onClearSearch = {
                    viewModel.sendIntent(TransactionListIntent.ClearSearchQuery)
                },
                onTransactionClicked = { transactionId ->
                    viewModel.sendIntent(TransactionListIntent.TransactionClicked(transactionId))
                },
                clearDateFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearDateFilter(true))
                },
                clearAmountFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearAmountFilter(true))
                },
                clearTypeFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearTypeFilter(true))
                },
                clearCategoryFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearCategoryFilter(true))
                },
                clearPaymentMethodFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearPaymentMethodFilter(true))
                },
                clearTagsFilter = {
                    viewModel.sendIntent(TransactionListIntent.ClearTagsFilter(true))
                },
                clearAllFilters = {
                    viewModel.sendIntent(TransactionListIntent.ClearAllFilters)
                },
                onRefresh = {
                    viewModel.sendIntent(TransactionListIntent.SetRefreshing(true))
                    transactions.refresh()
                }
            )
            if (state.isFilterShowing) {
                FilterViewV2(
                    innerPadding = innerPadding,
                    filterState = state.filterState
                )
            }
        }
    }
}

@Composable
private fun TransactionListView(
    innerPadding: PaddingValues,
    state: TransactionListState,
    isAppendLoading: Boolean,
    isAppendError: Boolean,
    transactions: LazyPagingItems<TransactionDomainModel>,
    onFilterClicked: () -> Unit,
    onSearchIconClicked: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onClearSearch: () -> Unit,
    onTransactionClicked: (String) -> Unit,
    clearDateFilter: () -> Unit,
    clearAmountFilter: () -> Unit,
    clearTypeFilter: () -> Unit,
    clearCategoryFilter: () -> Unit,
    clearPaymentMethodFilter: () -> Unit,
    clearTagsFilter: () -> Unit,
    clearAllFilters: () -> Unit,
    onRefresh: () -> Unit
) {
    val hasActiveFilters = state.appliedFilterDomainModel?.let { filter ->
        filter.dateFilter.from != null || filter.dateFilter.to != null ||
                filter.amountFilter.minAmount != null || filter.amountFilter.maxAmount != null ||
                filter.typeFilter != null ||
                filter.categoryFilter.any { it.isSelected } ||
                filter.paymentMethodFilter.any { it.isSelected } ||
                filter.tags.any { it.isSelected }
    } ?: false

    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ScreenHeaderCompose(
                leftIcon = null,
                title = stringResource(R.string.transactions),
                rightIcons = listOf(
                    IconModel(
                        iconResId = R.drawable.ic_search,
                        contentDescription = stringResource(R.string.search),
                        onClick = onSearchIconClicked
                    ),
                    IconModel(
                        iconResId = R.drawable.ic_filter,
                        contentDescription = stringResource(R.string.filter),
                        onClick = onFilterClicked
                    )
                )
            )

            if (state.isSearchVisible) {
                Spacer(modifier = Modifier.height(12.dp))
                ExpenseTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = stringResource(R.string.search),
                    leadingIcon = IconModel(iconResId = R.drawable.ic_search),
                    trailingIcon = IconModel(
                        iconResId = R.drawable.ic_close,
                        onClick = onClearSearch
                    ).takeIf { state.searchQuery.isNotEmpty() },
                    singleLine = true
                )
            }

            if (hasActiveFilters) {
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        if (state.appliedFilterDomainModel.dateFilter.from != null ||
                            state.appliedFilterDomainModel.dateFilter.to != null
                        ) {
                            val chipText: String? = when {
                                (state.appliedFilterDomainModel.dateFilter.from != null &&
                                        state.appliedFilterDomainModel.dateFilter.to != null) ->
                                    "${state.filterState.dateFilter.from.formattedValue} - ${state.filterState.dateFilter.to.formattedValue}"

                                state.appliedFilterDomainModel.dateFilter.from != null ->
                                    "> ${state.filterState.dateFilter.from.formattedValue}"

                                state.appliedFilterDomainModel.dateFilter.to != null ->
                                    "< ${state.filterState.dateFilter.to.formattedValue}"

                                else -> null
                            }
                            chipText?.let {
                                FilterRemovableChip(
                                    leftIcon = IconModel(
                                        iconResId = R.drawable.ic_close_small,
                                        contentDescription = stringResource(R.string.clear_filter),
                                        onClick = clearDateFilter
                                    )
                                ) {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                    item {
                        if (state.appliedFilterDomainModel.amountFilter.minAmount != null ||
                            state.appliedFilterDomainModel.amountFilter.maxAmount != null
                        ) {
                            val chipText: String? = when {
                                (state.appliedFilterDomainModel.amountFilter.minAmount != null &&
                                        state.appliedFilterDomainModel.amountFilter.maxAmount != null) ->
                                    "${state.filterState.amountFilter.minAmount?.formattedValue} - ${state.filterState.amountFilter.maxAmount?.formattedValue}"

                                state.appliedFilterDomainModel.amountFilter.minAmount != null ->
                                    "> ${state.filterState.amountFilter.minAmount?.formattedValue}"

                                state.appliedFilterDomainModel.amountFilter.maxAmount != null ->
                                    "< ${state.filterState.amountFilter.maxAmount?.formattedValue}"

                                else -> null
                            }
                            chipText?.let {
                                FilterRemovableChip(
                                    leftIcon = IconModel(
                                        iconResId = R.drawable.ic_close_small,
                                        contentDescription = stringResource(R.string.clear_filter),
                                        onClick = clearAmountFilter
                                    )
                                ) {
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                    item {
                        state.appliedFilterDomainModel.typeFilter?.let {
                            FilterRemovableChip(
                                leftIcon = IconModel(
                                    iconResId = R.drawable.ic_close_small,
                                    contentDescription = stringResource(R.string.clear_filter),
                                    onClick = clearTypeFilter
                                )
                            ) {
                                Text(
                                    text = state.filterState.typeFilter?.replaceFirstChar {
                                        if (it.isLowerCase()) it.titlecase() else it.toString()
                                    } ?: "",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    item {
                        state.appliedFilterDomainModel.categoryFilter.firstOrNull { it.isSelected }?.title?.let {
                            FilterRemovableChip(
                                leftIcon = IconModel(
                                    iconResId = R.drawable.ic_close_small,
                                    contentDescription = stringResource(R.string.clear_filter),
                                    onClick = clearCategoryFilter
                                )
                            ) {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    item {
                        state.appliedFilterDomainModel.paymentMethodFilter.firstOrNull { it.isSelected }?.title?.let {
                            FilterRemovableChip(
                                leftIcon = IconModel(
                                    iconResId = R.drawable.ic_close_small,
                                    contentDescription = stringResource(R.string.clear_filter),
                                    onClick = clearPaymentMethodFilter
                                )
                            ) {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    item {
                        state.appliedFilterDomainModel.tags.filter { it.isSelected }
                            .takeIf { it.isNotEmpty() }
                            ?.let { tags ->
                                FilterRemovableChip(
                                    leftIcon = IconModel(
                                        iconResId = R.drawable.ic_close_small,
                                        contentDescription = stringResource(R.string.clear_filter),
                                        onClick = clearTagsFilter
                                    )
                                ) {
                                    Text(
                                        text = if (tags.size > 1) {
                                            "${tags.first().title} ${
                                                stringResource(
                                                    R.string.more_tags_format,
                                                    tags.size - 1
                                                )
                                            }"
                                        } else {
                                            tags.first().title
                                        },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                    }
                    item {
                        FilterRemovableChip(
                            leftIcon = IconModel(
                                iconResId = R.drawable.ic_close_small,
                                contentDescription = stringResource(R.string.reset),
                                onClick = clearAllFilters
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.reset),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                if (transactions.itemCount == 0 && transactions.loadState.refresh is LoadState.NotLoading) {
                    item(key = "empty_state") {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_transactions),
                                    contentDescription = null,
                                    modifier = Modifier.size(56.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.empty_transactions_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.empty_transactions_subtitle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (hasActiveFilters) {
                                    Spacer(modifier = Modifier.height(20.dp))
                                    ExpenseButton(
                                        buttonText = stringResource(R.string.reset),
                                        buttonType = ExpenseButtonType.Outlined,
                                        onClick = clearAllFilters
                                    )
                                }
                            }
                        }
                    }
                }

                items(
                    count = transactions.itemCount,
                    key = { index -> transactions.peek(index)?.id ?: index }
                ) { index ->
                    val transaction = transactions[index]
                    transaction?.let { transactionDomainModel ->
                        TransactionCompose(
                            transactionDomainModel = transactionDomainModel,
                            onTransactionClicked = onTransactionClicked,
                            updateBG = true,
                            isFirst = index == 0 || transactions.peek(index)?.header != null,
                            isLast = index == transactions.itemCount - 1 || (index + 1 < transactions.itemCount && transactions.peek(
                                index + 1
                            )?.header != null)
                        )
                    }
                }

                item(key = "append_state") {
                    if (isAppendLoading) {
                        LoadingCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.loading_transactions_title),
                            subtitle = stringResource(R.string.loading_transactions_subtitle),
                            isAppendLoading = true
                        )
                    } else if (isAppendError) {
                        ErrorCompose(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            title = stringResource(R.string.error_loading_transactions_title),
                            subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                            onRetry = {
                                transactions.retry()
                            },
                            isAppendError = true
                        )
                    }
                }
            }
        }
    }
}