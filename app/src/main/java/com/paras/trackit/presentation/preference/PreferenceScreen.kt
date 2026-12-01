package com.paras.trackit.presentation.preference

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.getCurrencySymbol
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PreferenceScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: PreferenceViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.PREFERENCE_SCREEN,
        screenClass = AnalyticsScreenClasses.PREFERENCE_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(PreferenceIntent.OnBackButtonClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is PreferenceEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is PreferenceEffect.ShowToast -> {
                    ToastManager.show(it.message, it.toastType)
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(PreferenceIntent.LoadData)
    }

    if (state.isLoading) {
        LoadingCompose(
            modifier = Modifier.fillMaxSize()
        )
    } else if (state.errorMessage != null) {
        ErrorCompose(
            modifier = Modifier.fillMaxSize(),
            title = stringResource(R.string.common_error_title),
            subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) },
            onRetry = {
                viewModel.sendIntent(PreferenceIntent.LoadData)
            }
        )
    } else {
        PreferenceView(
            innerPadding = innerPadding,
            state = state,
            onBackClicked = {
                viewModel.sendIntent(PreferenceIntent.OnBackButtonClicked)
            },
            onCurrencyClicked = {
                viewModel.sendIntent(PreferenceIntent.ToggleCurrencyBottomSheet(true))
            },
            onDefaultTransactionTypeClicked = {
                viewModel.sendIntent(PreferenceIntent.ToggleTransactionTypeBottomSheet(true))
            },
            onDefaultCategoryClicked = {
                viewModel.sendIntent(PreferenceIntent.ToggleCategoryBottomSheet(true))
            },
            onDefaultPaymentMethodClicked = {
                viewModel.sendIntent(PreferenceIntent.TogglePaymentMethodBottomSheet(true))
            },
            onDateFormatClicked = {
                viewModel.sendIntent(PreferenceIntent.ToggleDateFormatBottomSheet(true))
            }
        )

        val dropDownBottomSheetModel = when {
            state.currenciesBottomSheet.isShowing -> state.currenciesBottomSheet
            state.transactionTypesBottomSheet.isShowing -> state.transactionTypesBottomSheet
            state.categoriesBottomSheet.isShowing -> state.categoriesBottomSheet
            state.paymentMethodBottomSheet.isShowing -> state.paymentMethodBottomSheet
            else -> state.dateFormatsBottomSheet
        }

        ExpenseBottomSheet(
            showBottomSheet = state.currenciesBottomSheet.isShowing
                    || state.categoriesBottomSheet.isShowing
                    || state.transactionTypesBottomSheet.isShowing
                    || state.paymentMethodBottomSheet.isShowing
                    || state.dateFormatsBottomSheet.isShowing,
            onDismiss = {
                viewModel.sendIntent(PreferenceIntent.ToggleCurrencyBottomSheet(false))
                viewModel.sendIntent(PreferenceIntent.ToggleTransactionTypeBottomSheet(false))
                viewModel.sendIntent(PreferenceIntent.ToggleCategoryBottomSheet(false))
                viewModel.sendIntent(PreferenceIntent.TogglePaymentMethodBottomSheet(false))
                viewModel.sendIntent(PreferenceIntent.ToggleDateFormatBottomSheet(false))
            }
        ) {
            DropDownBottomSheetContent(
                dropDownBottomSheetModel = DropDownBottomSheetModel(
                    title = dropDownBottomSheetModel.title,
                    items = dropDownBottomSheetModel.items
                ),
                onItemSelected = {
                    when {
                        state.currenciesBottomSheet.isShowing ->
                            viewModel.sendIntent(PreferenceIntent.SelectCurrency(it))

                        state.transactionTypesBottomSheet.isShowing ->
                            viewModel.sendIntent(PreferenceIntent.SelectTransactionType(it))

                        state.categoriesBottomSheet.isShowing ->
                            viewModel.sendIntent(PreferenceIntent.SelectCategory(it))

                        state.paymentMethodBottomSheet.isShowing ->
                            viewModel.sendIntent(PreferenceIntent.SelectPaymentMethod(it))

                        state.dateFormatsBottomSheet.isShowing ->
                            viewModel.sendIntent(PreferenceIntent.SelectDateFormat(it))
                    }
                },
                onDismiss = {
                    viewModel.sendIntent(PreferenceIntent.ToggleCurrencyBottomSheet(false))
                    viewModel.sendIntent(PreferenceIntent.ToggleTransactionTypeBottomSheet(false))
                    viewModel.sendIntent(PreferenceIntent.ToggleCategoryBottomSheet(false))
                    viewModel.sendIntent(PreferenceIntent.TogglePaymentMethodBottomSheet(false))
                    viewModel.sendIntent(PreferenceIntent.ToggleDateFormatBottomSheet(false))
                }
            )
        }

        LoadingDialog(isLoading = state.isLoadingDialog)
    }
}

@Composable
private fun PreferenceView(
    innerPadding: PaddingValues,
    state: PreferenceState,
    onBackClicked: (() -> Unit)? = null,
    onCurrencyClicked: () -> Unit = {},
    onDefaultTransactionTypeClicked: () -> Unit = {},
    onDefaultCategoryClicked: () -> Unit = {},
    onDefaultPaymentMethodClicked: () -> Unit = {},
    onDateFormatClicked: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = innerPadding.calculateBottomPadding())
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = onBackClicked?.let {
                IconModel(
                    iconResId = R.drawable.ic_close,
                    onClick = it
                )
            },
            title = stringResource(R.string.preference)
        )
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 16.dp)
                ) {
                    PreferenceItem(
                        iconText = state.currenciesBottomSheet.items.firstOrNull { it.isSelected }
                            ?.id?.let { stringResource(getCurrencySymbol(it) ?: 0) } ?: EMPTY,
                        title = stringResource(R.string.currency),
                        subtitle = state.currenciesBottomSheet.items.firstOrNull { it.isSelected }
                            ?.title ?: EMPTY,
                        onClick = onCurrencyClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    PreferenceItem(
                        iconRes = R.drawable.ic_wallet,
                        title = stringResource(R.string.default_transaction_type),
                        subtitle = state.transactionTypesBottomSheet.items.firstOrNull { it.isSelected }
                            ?.title ?: EMPTY,
                        onClick = onDefaultTransactionTypeClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    PreferenceItem(
                        iconRes = R.drawable.ic_category,
                        title = stringResource(R.string.default_category),
                        subtitle = state.categoriesBottomSheet.items.firstOrNull { it.isSelected }
                            ?.title ?: EMPTY,
                        onClick = onDefaultCategoryClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    PreferenceItem(
                        iconRes = R.drawable.ic_card,
                        title = stringResource(R.string.default_payment_method),
                        subtitle = state.paymentMethodBottomSheet.items.firstOrNull { it.isSelected }
                            ?.title ?: EMPTY,
                        onClick = onDefaultPaymentMethodClicked
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.surface
                    )
                    PreferenceItem(
                        iconRes = R.drawable.ic_date,
                        title = stringResource(R.string.date_format),
                        subtitle = state.dateFormatsBottomSheet.items.firstOrNull { it.isSelected }
                            ?.title ?: EMPTY,
                        onClick = onDateFormatClicked
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceItem(
    iconRes: Int? = null,
    iconText: String? = null,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            if (iconText != null) {
                Text(
                    text = iconText,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            } else if (iconRes != null) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
@Preview
private fun PreferenceScreenPreview() {
    PreferenceView(
        innerPadding = PaddingValues(10.dp),
        state = PreferenceState(
            currenciesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_currency)
            ),
            transactionTypesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.default_transaction_type)
            ),
            categoriesBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.select_category)
            ),
            dateFormatsBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.settings_date_format)
            ),
            paymentMethodBottomSheet = DropDownBottomSheetModel(
                title = FormattedField(EMPTY, R.string.select_payment_method)
            )
        )
    )
}
