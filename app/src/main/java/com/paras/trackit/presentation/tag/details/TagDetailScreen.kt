package com.paras.trackit.presentation.tag.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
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
import com.paras.trackit.core.ui.components.CreateOrUpdateTagBottomSheet
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.TransactionCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.TransactionDomainModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TagDetailScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    tagId: String,
    tagName: String,
    viewModel: TagDetailViewModel = hiltViewModel()
) {

    BackHandler {
        viewModel.sendIntent(TagDetailIntent.OnBackClicked)
    }

    val state by viewModel.state.collectAsStateWithLifecycle()
    val transactions = viewModel.transactionsFlow.collectAsLazyPagingItems()

    TrackScreenView(
        screenName = AnalyticsScreenNames.TAG_DETAIL_SCREEN,
        screenClass = AnalyticsScreenClasses.TAG_DETAIL_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    LaunchedEffect(tagId) {
        viewModel.sendIntent(TagDetailIntent.LoadData(tagId, tagName))
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is TagDetailEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is TagDetailEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }

                is TagDetailEffect.NavigateToTransactionDetail -> {
                    navHostController.navigate("transaction/${it.transactionId}")
                }
            }
        }
    }
    when (transactions.loadState.refresh) {
        is LoadState.Error -> {
            ErrorCompose(
                modifier = Modifier.fillMaxSize(),
                title = stringResource(R.string.error_loading_transactions_title),
                subtitle = stringResource(R.string.error_loading_transactions_subtitle),
                onRetry = {
                    transactions.retry()
                }
            )
        }

        is LoadState.Loading -> {
            LoadingCompose(
                modifier = Modifier.fillMaxSize(),
                title = stringResource(R.string.loading_transactions_title),
                subtitle = stringResource(R.string.loading_transactions_subtitle)
            )
        }

        else -> {}
    }
    val isAppendLoading = transactions.loadState.append is LoadState.Loading
    val isAppendError = transactions.loadState.append is LoadState.Error

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            TagDetailView(
                innerPadding = innerPadding,
                state = state,
                isAppendLoading = isAppendLoading,
                isAppendError = isAppendError,
                transactions = transactions,
                onBackButton = {
                    viewModel.sendIntent(TagDetailIntent.OnBackClicked)
                },
                onEditTagClicked = {
                    viewModel.sendIntent(TagDetailIntent.OnEditClicked)
                },
                onDeleteTagClicked = {
                    viewModel.sendIntent(TagDetailIntent.OnDeleteClicked)
                },
                onTransactionClicked = {
                    viewModel.sendIntent(TagDetailIntent.OnTransactionClicked(it))
                }
            )
            CreateOrUpdateTagBottomSheet(
                isEdit = true,
                showBottomSheet = state.updateTagDialogState.isDialogVisible,
                tag = state.updateTagDialogState.tag,
                onTagChange = { tag ->
                    viewModel.sendIntent(TagDetailIntent.TagUpdatedText(tag))
                },
                onCreateTag = {
                    viewModel.sendIntent(TagDetailIntent.OnEditConfirmedClick)
                },
                onDismiss = {
                    viewModel.sendIntent(TagDetailIntent.DismissUpdateTagDialog)
                }
            )

            ExpenseBottomSheet(
                showBottomSheet = state.showDeleteConfirmationDialog,
                onDismiss = {
                    viewModel.sendIntent(TagDetailIntent.DismissDeleteConfirmationDialog)
                }
            ) {
                ConfirmationBottomSheetCompose(
                    title = stringResource(R.string.delete_tag_sheet_title),
                    subtitle = htmlStringResource(R.string.delete_tag_sheet_subtitle),
                    negativeButton = stringResource(R.string.cancel),
                    positiveButton = stringResource(R.string.delete),
                    onPositiveButtonClicked = {
                        viewModel.sendIntent(TagDetailIntent.OnDeleteConfirmClicked)
                    },
                    onNegativeButtonClicked = {
                        viewModel.sendIntent(TagDetailIntent.DismissDeleteConfirmationDialog)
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
private fun TagDetailView(
    innerPadding: PaddingValues,
    state: TagDetailState,
    isAppendLoading: Boolean,
    isAppendError: Boolean,
    transactions: LazyPagingItems<TransactionDomainModel>,
    onBackButton: () -> Unit,
    onEditTagClicked: () -> Unit,
    onDeleteTagClicked: () -> Unit,
    onTransactionClicked: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackButton),
            title = state.tagName,
            rightIcons = listOf(
                IconModel(
                    iconResId = R.drawable.ic_edit,
                    onClick = onEditTagClicked
                ),
                IconModel(
                    iconResId = R.drawable.ic_delete,
                    onClick = onDeleteTagClicked
                )
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        LazyColumn(
            modifier = Modifier
                .padding(bottom = 16.dp)
        ) {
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
                        onRetry = {
                            transactions.retry()
                        }
                    )
                }
            }
        }
    }
}