package com.paras.trackit.presentation.transactions.listing

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import java.util.Calendar

@Composable
fun FilterViewV2(
    innerPadding: PaddingValues,
    filterState: FilterState,
    viewModel: TransactionListViewModel = hiltViewModel()
) {
    FilterViewV2Content(
        innerPadding = innerPadding,
        filterState = filterState,
        onIntent = viewModel::sendIntent
    )
}

@Composable
fun FilterViewV2Content(
    innerPadding: PaddingValues,
    filterState: FilterState,
    onIntent: (TransactionListIntent) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val activeCount = remember(filterState) { calculateActiveFilterCount(filterState) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                bottom = innerPadding.calculateBottomPadding()
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ScreenHeaderCompose(
                leftIcon = IconModel(
                    iconResId = R.drawable.ic_close,
                    contentDescription = stringResource(R.string.close),
                    onClick = {
                        onIntent(TransactionListIntent.CloseFilterView)
                    }
                ),
                title = stringResource(R.string.filter),
                rightIcons = listOf(
                    IconModel(
                        iconResId = R.drawable.ic_reset_filter,
                        contentDescription = stringResource(R.string.reset),
                        onClick = {
                            onIntent(TransactionListIntent.ClearAllFilters)
                        }
                    ),
                    IconModel(
                        iconResId = R.drawable.ic_check,
                        contentDescription = stringResource(R.string.apply_filter),
                        onClick = {
                            onIntent(TransactionListIntent.ApplyFilter)
                        }
                    )
                )
            )

            if (activeCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ) {
                        Text(
                            text = "$activeCount filter${if (activeCount > 1) "s" else ""} active",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.clear),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.click {
                            onIntent(TransactionListIntent.ClearAllFilters)
                        }
                    )
                }
            }
        }

        // Scrollable Filter Sections
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Date Filter Section
            item {
                val isDateActive =
                    filterState.dateFilter.from.value > 0 || filterState.dateFilter.to.value > 0
                FilterCardContainer(
                    title = stringResource(R.string.date_range),
                    iconResId = R.drawable.ic_date,
                    isFilterActive = isDateActive,
                    onClear = {
                        onIntent(TransactionListIntent.ClearDateFilter(false))
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isFromSelected =
                            filterState.dateFilter.from.value > 0 && filterState.dateFilter.from.formattedValue.isNotEmpty()
                        val fromText =
                            if (isFromSelected) filterState.dateFilter.from.formattedValue else stringResource(
                                R.string.from
                            )

                        DateSelectionBox(
                            modifier = Modifier.weight(1f),
                            label = stringResource(R.string.from),
                            dateText = fromText,
                            isSelected = isFromSelected,
                            isError = filterState.dateFilter.errorResId != null,
                            onClick = { onIntent(TransactionListIntent.OnFromDateClicked) }
                        )

                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )

                        val isToSelected =
                            filterState.dateFilter.to.value > 0 && filterState.dateFilter.to.formattedValue.isNotEmpty()
                        val toText =
                            if (isToSelected) filterState.dateFilter.to.formattedValue else stringResource(
                                R.string.to
                            )

                        DateSelectionBox(
                            modifier = Modifier.weight(1f),
                            label = stringResource(R.string.to),
                            dateText = toText,
                            isSelected = isToSelected,
                            isError = filterState.dateFilter.errorResId != null,
                            onClick = { onIntent(TransactionListIntent.OnToDateClicked) }
                        )
                    }

                    filterState.dateFilter.errorResId?.let {
                        Text(
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                            text = stringResource(it),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Amount Filter Section
            item {
                val isAmountActive =
                    filterState.amountFilter.minAmount?.value != null || filterState.amountFilter.maxAmount?.value != null
                FilterCardContainer(
                    title = stringResource(R.string.amount_range),
                    iconResId = R.drawable.ic_wallet,
                    isFilterActive = isAmountActive,
                    onClear = {
                        focusManager.clearFocus()
                        onIntent(TransactionListIntent.ClearAmountFilter(false))
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AmountFilterTextField(
                            modifier = Modifier.weight(1f),
                            amount = filterState.amountFilter.minAmount,
                            onValueChange = { input ->
                                val newMin = parseAmount(input)
                                onIntent(
                                    TransactionListIntent.OnAmountFilterApplied(
                                        newMin,
                                        filterState.amountFilter.maxAmount?.value
                                    )
                                )
                            },
                            placeholder = stringResource(R.string.min)
                        )

                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_right),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )

                        AmountFilterTextField(
                            modifier = Modifier.weight(1f),
                            amount = filterState.amountFilter.maxAmount,
                            onValueChange = { input ->
                                val newMax = parseAmount(input)
                                onIntent(
                                    TransactionListIntent.OnAmountFilterApplied(
                                        filterState.amountFilter.minAmount?.value,
                                        newMax
                                    )
                                )
                            },
                            placeholder = stringResource(R.string.max)
                        )
                    }

                    filterState.amountFilter.errorResId?.let {
                        Text(
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                            text = stringResource(it),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Type Filter Section
            item {
                val isTypeActive = filterState.typeFilter != null
                FilterCardContainer(
                    title = stringResource(R.string.type),
                    iconResId = R.drawable.ic_transactions,
                    isFilterActive = isTypeActive,
                    onClear = {
                        onIntent(TransactionListIntent.ClearTypeFilter(false))
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // All Option
                        val isAllSelected = filterState.typeFilter == null
                        TypeChipOption(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.all),
                            isSelected = isAllSelected,
                            iconResId = R.drawable.ic_check,
                            badgeColor = MaterialTheme.colorScheme.primaryContainer,
                            badgeIconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedBorderColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            onClick = {
                                onIntent(TransactionListIntent.OnTypeFilterApplied(null))
                            }
                        )

                        // Expense Option
                        val isExpenseSelected =
                            filterState.typeFilter == TransactionType.Expense.type
                        TypeChipOption(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.expense),
                            isSelected = isExpenseSelected,
                            iconResId = R.drawable.ic_arrow_down_small,
                            badgeColor = ExpenseRed,
                            badgeIconTint = Color.White,
                            selectedBorderColor = ExpenseRed,
                            selectedTextColor = ExpenseRed,
                            onClick = {
                                if (isExpenseSelected.not()) {
                                onIntent(
                                    TransactionListIntent.OnTypeFilterApplied(
                                        TransactionType.Expense.type
                                    )
                                )
                                }
                            }
                        )

                        // Income Option
                        val isIncomeSelected = filterState.typeFilter == TransactionType.Income.type
                        TypeChipOption(
                            modifier = Modifier.weight(1f),
                            title = stringResource(R.string.income),
                            isSelected = isIncomeSelected,
                            iconResId = R.drawable.ic_arrow_down_small,
                            iconRotation = 180f,
                            badgeColor = IncomeGreen,
                            badgeIconTint = Color.White,
                            selectedBorderColor = IncomeGreen,
                            selectedTextColor = IncomeGreen,
                            onClick = {
                                if (isIncomeSelected.not()) {
                                    onIntent(
                                        TransactionListIntent.OnTypeFilterApplied(
                                            TransactionType.Income.type
                                        )
                                    )
                                }
                            }
                        )
                    }
                }
            }

            // Category Filter Section
            item {
                val selectedCategory =
                    filterState.categoryFilter.options.firstOrNull { it.isSelected }
                val isCategoryActive = selectedCategory != null
                FilterCardContainer(
                    title = stringResource(R.string.categories),
                    iconResId = R.drawable.ic_category,
                    isFilterActive = isCategoryActive,
                    onClear = {
                        onIntent(TransactionListIntent.ClearCategoryFilter(false))
                    }
                ) {
                    DropdownSelectorCard(
                        iconModel = selectedCategory?.icon,
                        fallbackIconResId = R.drawable.ic_category,
                        title = selectedCategory?.title ?: stringResource(R.string.all_categories),
                        isSelected = isCategoryActive,
                        onClick = {
                            onIntent(TransactionListIntent.CategoryFilterClicked)
                        }
                    )
                }
            }

            // Payment Method Filter Section
            item {
                val selectedPayment =
                    filterState.paymentMethodFilter.options.firstOrNull { it.isSelected }
                val isPaymentActive = selectedPayment != null
                FilterCardContainer(
                    title = stringResource(R.string.payment_methods),
                    iconResId = R.drawable.ic_card,
                    isFilterActive = isPaymentActive,
                    onClear = {
                        onIntent(TransactionListIntent.ClearPaymentMethodFilter(false))
                    }
                ) {
                    DropdownSelectorCard(
                        iconModel = selectedPayment?.icon,
                        fallbackIconResId = R.drawable.ic_card,
                        title = selectedPayment?.title
                            ?: stringResource(R.string.all_payment_methods),
                        isSelected = isPaymentActive,
                        onClick = {
                            onIntent(TransactionListIntent.PaymentMethodFilterClicked)
                        }
                    )
                }
            }

            // Tags Filter Section
            item {
                val selectedTags = remember(filterState.tagsFilter.options) {
                    filterState.tagsFilter.options.filter { it.isSelected }
                }
                val isTagsActive = selectedTags.isNotEmpty()
                FilterCardContainer(
                    title = stringResource(R.string.tags),
                    iconResId = R.drawable.ic_tag,
                    isFilterActive = isTagsActive,
                    onClear = {
                        onIntent(TransactionListIntent.ClearTagsFilter(false))
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isTagsActive) MaterialTheme.colorScheme.primaryContainer.copy(
                                    alpha = 0.2f
                                )
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                            .border(
                                width = 1.dp,
                                color = if (isTagsActive) MaterialTheme.colorScheme.primary.copy(
                                    alpha = 0.5f
                                )
                                else Color.Transparent,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .click(onClick = {
                                onIntent(TransactionListIntent.TagsFilterClicked)
                            })
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tag),
                            contentDescription = stringResource(R.string.tags),
                            tint = if (isTagsActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )

                        if (selectedTags.isEmpty()) {
                            Text(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp),
                                text = stringResource(R.string.all_tags),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            FlowRow(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                selectedTags.forEach { tag ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                        )
                                    ) {
                                        Text(
                                            text = tag.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 4.dp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Icon(
                            painter = painterResource(R.drawable.ic_keyboard_down),
                            contentDescription = stringResource(R.string.tags),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Dialogs & Bottom Sheets
    if (
        filterState.dateFilter.isFromDatePopupVisible ||
        filterState.dateFilter.isToDatePopupVisible
    ) {
        val initialDateMillis = when {
            filterState.dateFilter.isFromDatePopupVisible && filterState.dateFilter.from.value > 0 -> filterState.dateFilter.from.value
            filterState.dateFilter.isToDatePopupVisible && filterState.dateFilter.to.value > 0 -> filterState.dateFilter.to.value
            else -> null
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialDateMillis,
            yearRange = IntRange(1900, Calendar.getInstance().get(Calendar.YEAR)),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return if (filterState.dateFilter.isFromDatePopupVisible) {
                        utcTimeMillis <= (filterState.dateFilter.to.value.takeIf { it > 0 }
                            ?: SystemClock.elapsedRealtime())
                    } else {
                        utcTimeMillis >= (filterState.dateFilter.from.value.takeIf { it > 0 } ?: 0L)
                                && utcTimeMillis <= SystemClock.elapsedRealtime()
                    }
                }
            }
        )
        DatePickerDialog(
            onDismissRequest = {
                onIntent(TransactionListIntent.DismissDatePicker)
            },
            confirmButton = {
                ExpenseButton(
                    buttonText = stringResource(R.string.select_date),
                    buttonType = ExpenseButtonType.Text,
                    onClick = {
                        onIntent(
                            TransactionListIntent.OnDateFilterApplied(
                                datePickerState.selectedDateMillis
                            )
                        )
                        onIntent(TransactionListIntent.DismissDatePicker)
                    }
                )
            },
            dismissButton = {
                ExpenseButton(
                    buttonType = ExpenseButtonType.Text,
                    buttonText = stringResource(R.string.cancel),
                    onClick = {
                        onIntent(TransactionListIntent.DismissDatePicker)
                    }
                )
            }
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                        text = if (filterState.dateFilter.isFromDatePopupVisible) {
                            stringResource(R.string.from)
                        } else {
                            stringResource(R.string.to)
                        },
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            )
        }
    }

    if (filterState.categoryFilter.isBottomSheetVisible ||
        filterState.paymentMethodFilter.isBottomSheetVisible ||
        filterState.tagsFilter.isBottomSheetVisible
    ) {
        val values = remember(
            filterState.categoryFilter.isBottomSheetVisible,
            filterState.categoryFilter.options,
            filterState.typeFilter,
            filterState.paymentMethodFilter.isBottomSheetVisible,
            filterState.paymentMethodFilter.options,
            filterState.tagsFilter.isBottomSheetVisible,
            filterState.tagsFilter.options
        ) {
            when {
                filterState.categoryFilter.isBottomSheetVisible -> filterState.categoryFilter.options
                    .takeIf { filterState.typeFilter == null }
                    ?: filterState.categoryFilter.options.filter { it.type == filterState.typeFilter }

                filterState.paymentMethodFilter.isBottomSheetVisible -> filterState.paymentMethodFilter.options
                filterState.tagsFilter.isBottomSheetVisible -> filterState.tagsFilter.options
                else -> emptyList()
            }
        }
        ExpenseBottomSheet(
            showBottomSheet = filterState.categoryFilter.isBottomSheetVisible ||
                    filterState.paymentMethodFilter.isBottomSheetVisible ||
                    filterState.tagsFilter.isBottomSheetVisible,
            onDismiss = {
                onIntent(TransactionListIntent.DismissFilterBottomSheet)
            }
        ) {
            DropDownBottomSheetContent(
                dropDownBottomSheetModel = DropDownBottomSheetModel(
                    title = when {
                        filterState.categoryFilter.isBottomSheetVisible -> FormattedField(
                            EMPTY,
                            R.string.categories
                        )

                        filterState.paymentMethodFilter.isBottomSheetVisible -> FormattedField(
                            EMPTY,
                            R.string.payment_methods
                        )

                        filterState.tagsFilter.isBottomSheetVisible -> FormattedField(
                            EMPTY,
                            R.string.tags
                        )

                        else -> FormattedField(EMPTY, 0)
                    },
                    items = values,
                    hasSearchQuery = true
                ),
                onItemSelected = { itemId ->
                    if (filterState.categoryFilter.isBottomSheetVisible) {
                        onIntent(
                            TransactionListIntent.OnCategoryFilterClicked(itemId)
                        )
                    } else if (filterState.paymentMethodFilter.isBottomSheetVisible) {
                        onIntent(
                            TransactionListIntent.OnPaymentMethodFilterClicked(itemId)
                        )
                    } else if (filterState.tagsFilter.isBottomSheetVisible) {
                        onIntent(
                            TransactionListIntent.OnTagFilterClicked(itemId)
                        )
                    }
                },
                onDismiss = {
                    onIntent(TransactionListIntent.DismissFilterBottomSheet)
                }
            )
        }
    }
}

@Composable
private fun FilterCardContainer(
    title: String,
    iconResId: Int,
    isFilterActive: Boolean,
    onClear: () -> Unit,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            1.dp,
            if (isFilterActive) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(
                                if (isFilterActive) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.secondaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(iconResId),
                            contentDescription = null,
                            tint = if (isFilterActive) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                AnimatedVisibility(
                    visible = isFilterActive,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = stringResource(R.string.clear),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.click { onClear() }
                    )
                }
            }

            content()
        }
    }
}

@Composable
private fun DateSelectionBox(
    modifier: Modifier = Modifier,
    label: String,
    dateText: String,
    isSelected: Boolean,
    isError: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 1.dp,
                color = when {
                    isError -> MaterialTheme.colorScheme.error
                    isSelected -> MaterialTheme.colorScheme.primary
                    else -> Color.Transparent
                },
                shape = RoundedCornerShape(12.dp)
            )
            .click(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_date),
            contentDescription = null,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = dateText,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TypeChipOption(
    modifier: Modifier = Modifier,
    title: String,
    isSelected: Boolean,
    iconResId: Int,
    iconRotation: Float = 0f,
    badgeColor: Color,
    badgeIconTint: Color,
    selectedBorderColor: Color,
    selectedTextColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) selectedBorderColor.copy(alpha = 0.12f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 1.dp,
                color = if (isSelected) selectedBorderColor else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .click(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(badgeColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconResId),
                contentDescription = null,
                tint = badgeIconTint,
                modifier = Modifier
                    .size(12.dp)
                    .rotate(iconRotation)
            )
        }

        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = if (isSelected) selectedTextColor else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun DropdownSelectorCard(
    iconModel: String?,
    fallbackIconResId: Int,
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f)
                else MaterialTheme.colorScheme.surfaceVariant
            )
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            )
            .click(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        AsyncImage(
            modifier = Modifier.size(24.dp),
            model = iconModel,
            contentDescription = title,
            error = painterResource(fallbackIconResId),
            placeholder = painterResource(fallbackIconResId)
        )

        Text(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 12.dp),
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Icon(
            painter = painterResource(R.drawable.ic_keyboard_down),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun AmountFilterTextField(
    modifier: Modifier = Modifier,
    amount: FormattedField<Double?>?,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    var isFocused by remember { mutableStateOf(false) }
    var rawInput by remember { mutableStateOf(amount?.value?.toString() ?: EMPTY) }

    LaunchedEffect(amount) {
        if (!isFocused) {
            rawInput = amount?.formattedValue ?: EMPTY
        }
    }

    val displayValue = if (isFocused) {
        rawInput
    } else {
        amount?.formattedValue ?: EMPTY
    }

    ExpenseTextField(
        modifier = modifier.onFocusChanged { focusState ->
            if (isFocused != focusState.isFocused) {
                isFocused = focusState.isFocused
                if (focusState.isFocused) {
                    rawInput = amount?.value?.toString() ?: EMPTY
                }
            }
        },
        value = displayValue,
        onValueChange = { newValue ->
            rawInput = newValue
            onValueChange(newValue)
        },
        placeholder = placeholder,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        )
    )
}

private fun calculateActiveFilterCount(filterState: FilterState): Int {
    var count = 0
    if (filterState.dateFilter.from.value > 0 || filterState.dateFilter.to.value > 0) count++
    if (filterState.amountFilter.minAmount?.value != null || filterState.amountFilter.maxAmount?.value != null) count++
    if (filterState.typeFilter != null) count++
    if (filterState.categoryFilter.options.any { it.isSelected }) count++
    if (filterState.paymentMethodFilter.options.any { it.isSelected }) count++
    if (filterState.tagsFilter.options.any { it.isSelected }) count++
    return count
}

private fun parseAmount(input: String): Double? {
    val clean = input.replace(Regex("[^\\d.]"), "")
    return clean.toDoubleOrNull()
}

@Composable
@Preview
private fun FilterViewV2Preview() {
    FilterViewV2Content(
        innerPadding = PaddingValues(0.dp),
        filterState = FilterState(
            isDatePopupVisible = false,
            dateSelection = null,
            dateFilter = DateFilterState(
                from = FormattedField(
                    formattedValue = "01 Jan 2026",
                    value = 1767225600000
                ),
                to = FormattedField(
                    formattedValue = "",
                    value = 0
                )
            ),
            amountFilter = AmountFilterState(
                minAmount = FormattedField(
                    formattedValue = "$10.00",
                    value = 10.0
                ),
                maxAmount = null,
                errorResId = null
            ),
            typeFilter = TransactionType.Expense.type,
            paymentMethodFilter = CategoryPaymentMethodFilterState(
                options = emptyList()
            ),
            categoryFilter = CategoryPaymentMethodFilterState(
                options = emptyList()
            ),
            tagsFilter = CategoryPaymentMethodFilterState(
                options = emptyList()
            )
        ),
        onIntent = {}
    )
}