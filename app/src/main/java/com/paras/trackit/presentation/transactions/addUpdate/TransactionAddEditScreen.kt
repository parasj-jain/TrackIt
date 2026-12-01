package com.paras.trackit.presentation.transactions.addUpdate

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.components.CreateOrUpdateTagBottomSheet
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.DropDownItemModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest
import java.util.Calendar
import java.util.TimeZone

@Composable
fun TransactionAddEditScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    transactionId: String? = null,
    viewModel: TransactionAddEditViewModel = hiltViewModel()
) {
    BackHandler {
        viewModel.sendIntent(TransactionAddEditIntent.OnBackClicked)
    }
    LaunchedEffect(transactionId) {
        viewModel.sendIntent(TransactionAddEditIntent.LoadData(transactionId = transactionId))
    }
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = if (transactionId != null) AnalyticsScreenNames.EDIT_TRANSACTION_SCREEN else AnalyticsScreenNames.ADD_TRANSACTION_SCREEN,
        screenClass = AnalyticsScreenClasses.TRANSACTION_ADD_EDIT_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(TransactionAddEditIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(TransactionAddEditIntent.LoadData(transactionId))
                }
            }
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is TransactionAddEditEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }
                is TransactionAddEditEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
                is TransactionAddEditEffect.NavigateCreateCategory -> {
                    navHostController.navigate(Route.CreateCategory.route)
                }
                is TransactionAddEditEffect.NavigateCreatePaymentMethod -> {
                    navHostController.navigate(Route.CreatePaymentMethod.route)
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
                    title = stringResource(R.string.loading),
                    subtitle = stringResource(R.string.loading_transaction_meta)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier.fillMaxSize(),
                    title = stringResource(R.string.common_error_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) },
                    onRetry = {
                        viewModel.sendIntent(TransactionAddEditIntent.LoadData(transactionId = transactionId))
                    }
                )
            } else {
                TransactionAddEditView(
                    innerPadding = innerPadding,
                    state = state,
                    onBack = {
                        viewModel.sendIntent(TransactionAddEditIntent.OnBackClicked)
                    },
                    onAmountChange = {
                        viewModel.sendIntent(TransactionAddEditIntent.SetAmount(it))
                    },
                    onDateClicked = {
                        viewModel.sendIntent(TransactionAddEditIntent.OnDateClicked)
                    },
                    onCategoryClicked = {
                        viewModel.sendIntent(TransactionAddEditIntent.OnCategoryClicked)
                    },
                    onPaymentMethodClicked = {
                        viewModel.sendIntent(TransactionAddEditIntent.OnPaymentMethodClicked)
                    },
                    onTagClicked = {
                        viewModel.sendIntent(TransactionAddEditIntent.OnTagClicked)
                    },
                    onSaveClicked = {
                        viewModel.sendIntent(TransactionAddEditIntent.SaveClicked)
                    },
                    onTransactionTypeChange = { type ->
                        viewModel.sendIntent(TransactionAddEditIntent.SetTransactionType(type))
                    },
                    onDetailChanged = {
                        viewModel.sendIntent(TransactionAddEditIntent.SetDetails(it))
                    },
                    onMerchantNameChanged = {
                        viewModel.sendIntent(TransactionAddEditIntent.SetMerchantName(it))
                    }
                )
                if (state.date.isDatePickerVisible) {
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = state.date.date?.value
                    )
                    DatePickerDialog(
                        onDismissRequest = {
                            viewModel.sendIntent(TransactionAddEditIntent.DismissDatePicker)
                        },
                        confirmButton = {
                            ExpenseButton(
                                buttonText = stringResource(R.string.select_date),
                                buttonType = ExpenseButtonType.Text,
                                onClick = {
                                    datePickerState.selectedDateMillis?.let { selectedTimestamp ->
                                        val utcTimeZone = TimeZone.getTimeZone("UTC")
                                        val utcTime = Calendar.getInstance(utcTimeZone).apply {
                                            timeInMillis = selectedTimestamp
                                        }
                                        val currentCalendar = Calendar.getInstance(utcTimeZone)
                                        val finalTimeStamp =
                                            Calendar.getInstance(utcTimeZone).apply {
                                                set(Calendar.YEAR, utcTime[Calendar.YEAR])
                                                set(Calendar.MONTH, utcTime[Calendar.MONTH])
                                                set(
                                                    Calendar.DAY_OF_MONTH,
                                                    utcTime[Calendar.DAY_OF_MONTH]
                                                )
                                                set(
                                                    Calendar.HOUR_OF_DAY,
                                                    currentCalendar[Calendar.HOUR_OF_DAY]
                                                )
                                                set(
                                                    Calendar.MINUTE,
                                                    currentCalendar[Calendar.MINUTE]
                                                )
                                                set(
                                                    Calendar.SECOND,
                                                    currentCalendar[Calendar.SECOND]
                                                )
                                                set(
                                                    Calendar.MILLISECOND,
                                                    currentCalendar[Calendar.MILLISECOND]
                                                )
                                            }.timeInMillis
                                        viewModel.sendIntent(
                                            TransactionAddEditIntent.SetDate(
                                                finalTimeStamp
                                            )
                                        )
                                        viewModel.sendIntent(TransactionAddEditIntent.DismissDatePicker)
                                    }
                                }
                            )
                        },
                        dismissButton = {
                            ExpenseButton(
                                buttonType = ExpenseButtonType.Text,
                                buttonText = stringResource(R.string.cancel),
                                onClick = {
                                    viewModel.sendIntent(TransactionAddEditIntent.DismissDatePicker)
                                }
                            )
                        }
                    ) {
                        DatePicker(datePickerState)
                    }
                }
                ExpenseBottomSheet(
                    showBottomSheet = (state.category.isBottomSheetVisible ||
                            state.paymentMethod.isBottomSheetVisible ||
                            state.tags.isBottomSheetVisible),
                    onDismiss = {
                        viewModel.sendIntent(TransactionAddEditIntent.DismissCategoryBottomSheet)
                        viewModel.sendIntent(TransactionAddEditIntent.DismissPaymentMethodBottomSheet)
                        viewModel.sendIntent(TransactionAddEditIntent.DismissTagBottomSheet)
                    }
                ) {
                    DropDownBottomSheetContent(
                        dropDownBottomSheetModel = DropDownBottomSheetModel(
                            title = when {
                                state.category.isBottomSheetVisible -> FormattedField(
                                    EMPTY,
                                    R.string.categories
                                )

                                state.paymentMethod.isBottomSheetVisible -> FormattedField(
                                    EMPTY,
                                    R.string.payment_methods
                                )

                                state.tags.isBottomSheetVisible -> FormattedField(
                                    EMPTY,
                                    R.string.tags
                                )

                                else -> FormattedField(EMPTY, R.string.category)
                            },
                            items = remember(
                                state.paymentMethod.isBottomSheetVisible,
                                state.tags.isBottomSheetVisible,
                                state.paymentMethod.entities,
                                state.tags.entities,
                                state.category.entities,
                                state.transactionType.type
                            ) {
                                when {
                                    state.paymentMethod.isBottomSheetVisible -> state.paymentMethod.entities
                                    state.tags.isBottomSheetVisible -> state.tags.entities
                                    else -> state.category.entities.filter { it.type == state.transactionType.type }
                                }
                            },
                            hasSearchQuery = true,
                            rightIcon = IconModel(
                                iconResId = R.drawable.ic_add,
                                contentDescription = stringResource(R.string.bottom_nav_add),
                                onClick = {
                                    when {
                                        state.paymentMethod.isBottomSheetVisible ->
                                            viewModel.sendIntent(TransactionAddEditIntent.CreatePaymentMethod)

                                        state.tags.isBottomSheetVisible ->
                                            viewModel.sendIntent(TransactionAddEditIntent.CreateTag)

                                        else ->
                                            viewModel.sendIntent(TransactionAddEditIntent.CreateCategory)
                                    }
                                }
                            )
                        ),
                        onItemSelected = { entityId ->
                            when {
                                state.paymentMethod.isBottomSheetVisible -> {
                                    viewModel.sendIntent(
                                        TransactionAddEditIntent.SelectPaymentMethod(
                                            entityId
                                        )
                                    )
                                    viewModel.sendIntent(TransactionAddEditIntent.DismissPaymentMethodBottomSheet)
                                }

                                state.tags.isBottomSheetVisible -> {
                                    viewModel.sendIntent(TransactionAddEditIntent.SelectTag(entityId))
                                }

                                else -> {
                                    viewModel.sendIntent(
                                        TransactionAddEditIntent.SelectCategory(
                                            entityId
                                        )
                                    )
                                    viewModel.sendIntent(TransactionAddEditIntent.DismissCategoryBottomSheet)
                                }
                            }
                        },
                        onDismiss = {
                            viewModel.sendIntent(TransactionAddEditIntent.DismissCategoryBottomSheet)
                            viewModel.sendIntent(TransactionAddEditIntent.DismissPaymentMethodBottomSheet)
                            viewModel.sendIntent(TransactionAddEditIntent.DismissTagBottomSheet)
                        },
                    )
                }

                CreateOrUpdateTagBottomSheet(
                    isEdit = false,
                    showBottomSheet = state.createTagState.isDialogVisible,
                    tag = state.createTagState.tag,
                    onTagChange = { tag ->
                        viewModel.sendIntent(TransactionAddEditIntent.UpdateNewTag(tag))
                    },
                    onCreateTag = {
                        viewModel.sendIntent(TransactionAddEditIntent.CreateTagFromDialog)
                    },
                    onDismiss = {
                        viewModel.sendIntent(TransactionAddEditIntent.DismissCreateTagDialog)
                    }
                )
                LoadingDialog(state.isLoadingDialog)
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TransactionAddEditView(
    innerPadding: PaddingValues,
    state: TransactionAddEditState,
    onBack: () -> Unit,
    onAmountChange: (String) -> Unit,
    onDetailChanged: (String) -> Unit,
    onMerchantNameChanged: (String) -> Unit,
    onDateClicked: () -> Unit,
    onCategoryClicked: () -> Unit,
    onPaymentMethodClicked: () -> Unit,
    onTagClicked: () -> Unit,
    onSaveClicked: () -> Unit,
    onTransactionTypeChange: (TransactionType) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = innerPadding.calculateTopPadding())
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ScreenHeaderCompose(
                leftIcon = IconModel(
                    iconResId = R.drawable.ic_close,
                    onClick = onBack
                ),
                title = stringResource(
                    if (state.isEdit) R.string.edit_transaction else R.string.add_transaction
                )
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                TransactionTypeSelector(
                    selectedType = state.transactionType,
                    onTypeSelected = onTransactionTypeChange
                )
            }

            // Amount Hero Card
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.amount).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Text(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    text = state.currency,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        ExpenseTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.amount ?: EMPTY,
                            onValueChange = onAmountChange,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            prefix = state.currencySymbol?.let { stringResource(it) } ?: EMPTY,
                            textStyle = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            placeholder = "0.00",
                            isError = false
                        )
                    }
                }
            }

            // Attributes Card (Category, Date, Payment Method, Tags)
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FormSelectableRow(
                            label = stringResource(R.string.category),
                            value = state.category.entities.firstOrNull { it.isSelected }?.title
                                ?: stringResource(R.string.select_category),
                            isSelected = state.category.entities.any { it.isSelected },
                            iconUrl = state.category.entities.firstOrNull { it.isSelected }?.icon,
                            defaultIconResId = R.drawable.ic_category,
                            onClick = onCategoryClicked
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        FormSelectableRow(
                            label = stringResource(R.string.date),
                            value = state.date.date?.formattedValue ?: EMPTY,
                            isSelected = state.date.date?.formattedValue != null,
                            defaultIconResId = R.drawable.ic_date,
                            onClick = onDateClicked
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        FormSelectableRow(
                            label = stringResource(R.string.payment_methods),
                            value = state.paymentMethod.entities.firstOrNull { it.isSelected }?.title
                                ?: stringResource(R.string.select_payment_method),
                            isSelected = state.paymentMethod.entities.any { it.isSelected },
                            iconUrl = state.paymentMethod.entities.firstOrNull { it.isSelected }?.icon,
                            defaultIconResId = R.drawable.ic_card,
                            onClick = onPaymentMethodClicked
                        )

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        val selectedTags = remember(state.tags.entities) {
                            state.tags.entities.filter { it.isSelected }
                        }

                        FormTagsRow(
                            selectedTags = selectedTags,
                            onClick = onTagClicked
                        )
                    }
                }
            }

            // Additional Notes Card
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.merchant_name).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ExpenseTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = state.merchant.text,
                                leadingIcon = IconModel(iconResId = R.drawable.ic_merchant),
                                onValueChange = onMerchantNameChanged,
                                placeholder = stringResource(R.string.merchant_or_payee_name),
                                keyboardOptions = KeyboardOptions.Default,
                                isError = false
                            )
                        }

                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.details_optional).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            ExpenseTextField(
                                modifier = Modifier.fillMaxWidth(),
                                value = state.details.text,
                                onValueChange = onDetailChanged,
                                placeholder = stringResource(R.string.details_placeholder),
                                keyboardOptions = KeyboardOptions.Default,
                                isError = false,
                                minLines = 3
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 3.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                ExpenseButton(
                    modifier = Modifier.fillMaxWidth(),
                    buttonText = stringResource(
                        if (state.isEdit) R.string.update_transaction else R.string.add_transaction
                    ),
                    onClick = onSaveClicked,
                    buttonType = ExpenseButtonType.Default
                )
            }
        }
    }
}

@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val isExpense = selectedType == TransactionType.Expense
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .click { onTypeSelected(TransactionType.Expense) },
                shape = RoundedCornerShape(12.dp),
                color = if (isExpense) ExpenseRed.copy(alpha = 0.15f) else Color.Transparent,
                border = if (isExpense) BorderStroke(1.dp, ExpenseRed.copy(alpha = 0.3f)) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_down_small),
                        contentDescription = null,
                        tint = if (isExpense) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.expense),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isExpense) FontWeight.Bold else FontWeight.Medium,
                        color = if (isExpense) ExpenseRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            val isIncome = selectedType == TransactionType.Income
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .click { onTypeSelected(TransactionType.Income) },
                shape = RoundedCornerShape(12.dp),
                color = if (isIncome) IncomeGreen.copy(alpha = 0.15f) else Color.Transparent,
                border = if (isIncome) BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.3f)) else null
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_right),
                        contentDescription = null,
                        tint = if (isIncome) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.income),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = if (isIncome) FontWeight.Bold else FontWeight.Medium,
                        color = if (isIncome) IncomeGreen else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FormSelectableRow(
    label: String,
    value: String,
    isSelected: Boolean,
    iconUrl: String? = null,
    defaultIconResId: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            if (!iconUrl.isNullOrEmpty()) {
                AsyncImage(
                    modifier = Modifier.size(24.dp),
                    model = iconUrl,
                    contentDescription = label,
                    error = painterResource(defaultIconResId),
                    placeholder = painterResource(defaultIconResId)
                )
            } else {
                Icon(
                    modifier = Modifier.size(22.dp),
                    painter = painterResource(defaultIconResId),
                    contentDescription = label,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            painter = painterResource(R.drawable.ic_keyboard_down),
            contentDescription = label,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormTagsRow(
    selectedTags: List<DropDownItemModel>,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                modifier = Modifier.size(22.dp),
                painter = painterResource(R.drawable.ic_tag),
                contentDescription = stringResource(R.string.tags),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.tags).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (selectedTags.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedTags.forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                        ) {
                            Text(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                text = tag.title,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.all_tags),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            painter = painterResource(R.drawable.ic_keyboard_down),
            contentDescription = stringResource(R.string.tags),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
@Preview
private fun TransactionAddEditScreenPreview() {
    TransactionAddEditView(
        innerPadding = PaddingValues(10.dp),
        state = TransactionAddEditState(
            transactionType = TransactionType.Expense,
            isEdit = false
        ),
        onBack = {},
        onAmountChange = {},
        onDetailChanged = {},
        onMerchantNameChanged = {},
        onDateClicked = {},
        onCategoryClicked = {},
        onPaymentMethodClicked = {},
        onTagClicked = {},
        onSaveClicked = {},
        onTransactionTypeChange = {}
    )
}