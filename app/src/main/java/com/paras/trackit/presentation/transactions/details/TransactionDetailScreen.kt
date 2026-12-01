package com.paras.trackit.presentation.transactions.details

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TransactionDetailScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    transactionId: String,
    viewModel: TransactionDetailViewModel = hiltViewModel()
) {
    BackHandler {
        viewModel.sendIntent(TransactionDetailIntent.BackButtonClicked)
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.TRANSACTION_DETAIL_SCREEN,
        screenClass = AnalyticsScreenClasses.TRANSACTION_DETAIL_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(TransactionDetailIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(TransactionDetailIntent.Refresh)
                }
            }
    }
    LaunchedEffect(Unit) {
        viewModel.sendIntent(TransactionDetailIntent.LoadData(transactionId))
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is TransactionDetailEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }

                is TransactionDetailEffect.NavigateEditTransaction -> {
                    navHostController.navigate(
                        Route.EditTransaction.route
                            .replace("{transactionId}", it.transactionId)
                    )
                }

                is TransactionDetailEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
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
                    title = stringResource(R.string.loading_transaction_details_title),
                    subtitle = stringResource(R.string.loading_transaction_details_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.error_loading_transaction_details_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) }
                ) {
                    viewModel.sendIntent(TransactionDetailIntent.LoadData(transactionId))
                }
            } else {
                TransactionDetailView(
                    innerPadding = innerPadding,
                    state = state,
                    onBackClicked = {
                        viewModel.sendIntent(TransactionDetailIntent.BackButtonClicked)
                    },
                    onEditClicked = {
                        viewModel.sendIntent(TransactionDetailIntent.EditButtonClicked)
                    },
                    onDeleteClicked = {
                        viewModel.sendIntent(TransactionDetailIntent.DeleteButtonClicked)
                    }
                )
                ExpenseBottomSheet(
                    showBottomSheet = state.shouldShowDeleteConfirmationDialog,
                    onDismiss = {
                        viewModel.sendIntent(TransactionDetailIntent.DismissDeleteTransactionBottomSheet)
                    }
                ) {
                    ConfirmationBottomSheetCompose(
                        title = stringResource(R.string.delete_transaction_title),
                        subtitle = htmlStringResource(R.string.delete_transaction_confirmation_message),
                        positiveButton = stringResource(R.string.delete),
                        negativeButton = stringResource(R.string.cancel),
                        onPositiveButtonClicked = {
                            viewModel.sendIntent(TransactionDetailIntent.DeleteTransaction)
                        },
                        onNegativeButtonClicked = {
                            viewModel.sendIntent(TransactionDetailIntent.DismissDeleteTransactionBottomSheet)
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
private fun TransactionDetailView(
    innerPadding: PaddingValues,
    state: TransactionDetailState,
    onBackClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit
) {
    val isIncome = state.type == TransactionType.Income.type
    val typeColor = if (isIncome) IncomeGreen else ExpenseRed
    val typeContainerColor = typeColor.copy(alpha = 0.12f)
    val formattedType =
        state.type.lowercase().replaceFirstChar { it.titlecase(LocalLocale.current.platformLocale) }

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
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackClicked
            ),
            title = stringResource(R.string.transaction_details)
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = true),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Hero Card: Merchant, Avatar, Notes, Amount & Type Badge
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
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape),
                                model = state.icon,
                                contentDescription = state.merchant.ifEmpty { stringResource(R.string.transaction_details) }
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = state.merchant.ifEmpty { stringResource(R.string.transaction_details) },
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            textAlign = TextAlign.Center
                        )
                        if (state.notes.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = state.notes,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = state.amount.formattedValue,
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = typeContainerColor
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                text = formattedType,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = typeColor
                            )
                        }
                    }
                }
            }

            // Details Card: Date, Category, Payment Method, Tags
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
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        DetailRow(
                            label = stringResource(R.string.date),
                            value = state.date.formattedValue
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = 0.5f
                            )
                        )

                        DetailRowWithChip(
                            label = stringResource(R.string.category),
                            value = state.category
                        )

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = 0.5f
                            )
                        )

                        DetailRowWithChip(
                            label = stringResource(R.string.payment_method),
                            value = state.paymentMethod
                        )

                        if (state.tags.isNotEmpty()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(
                                    alpha = 0.5f
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    modifier = Modifier.weight(0.4f),
                                    text = stringResource(R.string.tags),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    modifier = Modifier.weight(0.6f),
                                    horizontalArrangement = Arrangement.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    state.tags.forEach { tag ->
                                        Surface(
                                            modifier = Modifier.padding(start = 6.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                modifier = Modifier.padding(
                                                    horizontal = 10.dp,
                                                    vertical = 5.dp
                                                ),
                                                text = tag.title,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fixed Action Bar at Bottom
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExpenseButton(
                modifier = Modifier.weight(1f),
                buttonType = ExpenseButtonType.Outlined,
                buttonText = stringResource(R.string.edit),
                onClick = onEditClicked
            )
            ExpenseButton(
                modifier = Modifier.weight(1f),
                buttonType = ExpenseButtonType.Default,
                buttonText = stringResource(R.string.delete),
                onClick = onDeleteClicked
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DetailRowWithChip(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Text(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun TransactionDetailPreview() {
    TransactionDetailView(
        innerPadding = PaddingValues(0.dp),
        state = TransactionDetailState(
            merchant = "Netflix Subscription",
            notes = "Monthly Premium plan",
            amount = FormattedField("$19.99", 19.99),
            date = FormattedField("10 Sep 2026", 1725984000),
            type = TransactionType.Expense.type,
            category = "Entertainment",
            paymentMethod = "Credit Card",
            tags = listOf(
                DropDownItemModel(
                    id = "1",
                    title = "Subscription",
                    iconPlaceholderResId = 0,
                    isSelected = false
                ),
                DropDownItemModel(
                    id = "2",
                    title = "Monthly",
                    iconPlaceholderResId = 0,
                    isSelected = false
                )
            )
        ),
        onBackClicked = {},
        onEditClicked = {},
        onDeleteClicked = {}
    )
}
