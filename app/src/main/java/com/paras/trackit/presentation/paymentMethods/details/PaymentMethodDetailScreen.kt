package com.paras.trackit.presentation.paymentMethods.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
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
import com.paras.trackit.core.ui.components.PaymentMethodCard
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
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PaymentMethodDetailScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    paymentMethodId: String,
    viewModel: PaymentMethodDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.PAYMENT_METHOD_DETAIL_SCREEN,
        screenClass = AnalyticsScreenClasses.PAYMENT_METHOD_DETAIL_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    val transactions = viewModel.transactionsFlow.collectAsLazyPagingItems()
    BackHandler {
        viewModel.sendIntent(PaymentMethodDetailIntent.OnBackClicked)
    }

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(PaymentMethodDetailIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(PaymentMethodDetailIntent.Refresh)
                }
            }
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is PaymentMethodDetailEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", it.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is PaymentMethodDetailEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }

                is PaymentMethodDetailEffect.NavigateToTransactionDetail -> {
                    navHostController.navigate(
                        Route.TransactionDetail.route
                            .replace("{transactionId}", it.transactionId)
                    )
                }

                is PaymentMethodDetailEffect.NavigateToPaymentMethodEdit -> {
                    navHostController.navigate(
                        Route.UpdatePaymentMethod.route
                            .replace("{paymentMethodId}", it.paymentMethodId)
                    )
                }
            }
        }
    }
    val isAppendLoading = transactions.loadState.append is LoadState.Loading
    val isAppendError = transactions.loadState.append is LoadState.Error
    val isRefreshLoading = transactions.loadState.refresh is LoadState.Loading
    val isRefreshError = transactions.loadState.refresh is LoadState.Error
    LaunchedEffect(paymentMethodId) {
        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.loading_payment_method_title),
                    subtitle = stringResource(R.string.loading_payment_method_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.error_loading_payment_method_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) },
                    onRetry = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.LoadData(paymentMethodId))
                        transactions.retry()
                    }
                )
            } else {
                PaymentMethodDetailView(
                    innerPadding = innerPadding,
                    state = state,
                    isAppendLoading = isAppendLoading || isRefreshLoading,
                    isAppendError = isAppendError || isRefreshError,
                    transactions = transactions,
                    onBackClicked = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.OnBackClicked)
                    },
                    onRefresh = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.Refresh)
                    },
                    onEditPaymentMethodClicked = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.OnEditClicked)
                    },
                    onDeletePaymentMethodClicked = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteClicked)
                    },
                    onTransactionClicked = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.OnTransactionClicked(it))
                    }
                )
                ExpenseBottomSheet(
                    showBottomSheet = state.showDeleteConfirmationBottomSheet,
                    onDismiss = {
                        viewModel.sendIntent(PaymentMethodDetailIntent.OnDismissDeleteConfirmation)
                    }
                ) {
                    ConfirmationBottomSheetCompose(
                        title = stringResource(R.string.delete_payment_method_sheet_title),
                        subtitle = htmlStringResource(R.string.delete_payment_method_sheet_subtitle),
                        negativeButton = stringResource(R.string.cancel),
                        positiveButton = stringResource(R.string.delete),
                        onPositiveButtonClicked = {
                            viewModel.sendIntent(PaymentMethodDetailIntent.OnDeleteConfirmedClick)
                        },
                        onNegativeButtonClicked = {
                            viewModel.sendIntent(PaymentMethodDetailIntent.OnDismissDeleteConfirmation)
                        }
                    )
                }
                LoadingDialog(
                    isLoading = state.isLoadingDialog
                )
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun PaymentMethodDetailView(
    innerPadding: PaddingValues,
    state: PaymentMethodDetailState,
    isAppendLoading: Boolean,
    isAppendError: Boolean,
    transactions: LazyPagingItems<TransactionDomainModel>,
    onBackClicked: () -> Unit,
    onRefresh: () -> Unit,
    onEditPaymentMethodClicked: () -> Unit,
    onDeletePaymentMethodClicked: () -> Unit,
    onTransactionClicked: (String) -> Unit
) {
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
                leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackClicked),
                title = stringResource(R.string.payment_method),
                rightIcons = listOf(
                    IconModel(
                        iconResId = R.drawable.ic_edit,
                        onClick = onEditPaymentMethodClicked
                    ),
                    IconModel(
                        iconResId = R.drawable.ic_delete,
                        onClick = onDeletePaymentMethodClicked
                    )
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 16.dp)
            ) {
                state.paymentMethodState.let { paymentMethod ->
                    item(key = "payment_method_detail_card") {
                        PaymentMethodCard(state = paymentMethod)
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                item(key = "transaction_title") {
                    if (transactions.itemCount > 0) {
                        SectionHeaderCompose(
                            leftIconResId = R.drawable.ic_transactions,
                            sectionTitle = stringResource(R.string.transactions)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                if (transactions.itemCount > 0) {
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
                                isLast = index == transactions.itemCount - 1 || transactions.peek(
                                    index + 1
                                )?.header != null
                            )
                        }
                    }
                } else if (!isAppendLoading && !isAppendError) {
                    item(key = "empty_transactions") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_transactions),
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.empty_transactions_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = stringResource(R.string.empty_transactions_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item(key = "loader_append") {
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
                            onRetry = {
                                transactions.retry()
                            }
                        )
                    }
                }
            }
        }
    }
}
