package com.paras.trackit.presentation.budget.create

import android.content.res.Configuration
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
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
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.DropDownBottomSheetContent
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CreateBudgetScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    budgetId: String? = null,
    viewModel: CreateBudgetViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = if (budgetId != null) AnalyticsScreenNames.EDIT_BUDGET_SCREEN else AnalyticsScreenNames.CREATE_BUDGET_SCREEN,
        screenClass = AnalyticsScreenClasses.CREATE_BUDGET_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(CreateBudgetIntent.BackClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(CreateBudgetIntent.LoadData(budgetId))
    }
    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is CreateBudgetEffect.NavigateBack -> {
                    if (state.hasChanges) {
                        navHostController.previousBackStackEntry?.savedStateHandle?.set(
                            "hasChanges", true
                        )
                    }
                    navHostController.popBackStack()
                }

                is CreateBudgetEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            if (state.isLoading && state.budgetCategories.isEmpty()) {
                LoadingCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                )
            } else {
                CreateBudgetView(
                    innerPadding = innerPadding,
                    state = state,
                    onBackPressed = {
                        viewModel.sendIntent(CreateBudgetIntent.BackClicked)
                    },
                    onCategoryClicked = {
                        viewModel.sendIntent(CreateBudgetIntent.BudgetCategoryClicked)
                    },
                    onBudgetNameChanged = { name ->
                        viewModel.sendIntent(CreateBudgetIntent.BudgetNameUpdated(name))
                    },
                    onBudgetAmountChanged = { amount ->
                        viewModel.sendIntent(CreateBudgetIntent.BudgetAmountUpdated(amount))
                    },
                    onBudgetStartDateClicked = {
                        viewModel.sendIntent(CreateBudgetIntent.BudgetStartDateClicked)
                    },
                    onBudgetEndDateClicked = {
                        viewModel.sendIntent(CreateBudgetIntent.BudgetEndDateClicked)
                    },
                    onCreateBudget = {
                        viewModel.sendIntent(CreateBudgetIntent.SaveBudgetClicked)
                    }
                )
                ExpenseBottomSheet(
                    showBottomSheet = state.isCategoryDropDownVisible,
                    onDismiss = {
                        viewModel.sendIntent(CreateBudgetIntent.DismissBudgetCategory)
                    }
                ) {
                    DropDownBottomSheetContent(
                        dropDownBottomSheetModel = DropDownBottomSheetModel(
                            title = FormattedField(EMPTY, R.string.categories),
                            items = state.budgetCategories,
                            hasSearchQuery = true
                        ),
                        onItemSelected = { entityId ->
                            viewModel.sendIntent(CreateBudgetIntent.BudgetCategorySelected(entityId))
                            viewModel.sendIntent(CreateBudgetIntent.DismissBudgetCategory)
                        },
                        onDismiss = {
                            viewModel.sendIntent(CreateBudgetIntent.DismissBudgetCategory)
                        }
                    )
                }
                if (state.isBudgetStartDatePickerVisible || state.isBudgetEndDatePickerVisible) {
                    val initialDate = if (state.isBudgetStartDatePickerVisible) {
                        state.budgetStartDate.data
                    } else {
                        state.budgetEndDate.data
                    }
                    val datePickerState = rememberDatePickerState(
                        initialSelectedDateMillis = initialDate
                    )
                    DatePickerDialog(
                        onDismissRequest = {
                            if (state.isBudgetStartDatePickerVisible) {
                                viewModel.sendIntent(CreateBudgetIntent.DismissBudgetStartDatePicker)
                            } else {
                                viewModel.sendIntent(CreateBudgetIntent.DismissBudgetEndDatePicker)
                            }
                        },
                        confirmButton = {
                            ExpenseButton(
                                buttonText = stringResource(R.string.select_date),
                                buttonType = ExpenseButtonType.Default,
                                onClick = {
                                    val selectedMillis = datePickerState.selectedDateMillis
                                        ?: initialDate
                                        ?: SystemClock.elapsedRealtime()
                                    if (state.isBudgetStartDatePickerVisible) {
                                        viewModel.sendIntent(
                                            CreateBudgetIntent.BudgetStartDateSelected(
                                                date = selectedMillis
                                            )
                                        )
                                        viewModel.sendIntent(CreateBudgetIntent.DismissBudgetStartDatePicker)
                                    } else {
                                        viewModel.sendIntent(
                                            CreateBudgetIntent.BudgetEndDateSelected(
                                                date = selectedMillis
                                            )
                                        )
                                        viewModel.sendIntent(CreateBudgetIntent.DismissBudgetEndDatePicker)
                                    }
                                }
                            )
                        },
                        dismissButton = {
                            ExpenseButton(
                                buttonType = ExpenseButtonType.Outlined,
                                buttonText = stringResource(R.string.cancel),
                                onClick = {
                                    if (state.isBudgetStartDatePickerVisible) {
                                        viewModel.sendIntent(CreateBudgetIntent.DismissBudgetStartDatePicker)
                                    } else {
                                        viewModel.sendIntent(CreateBudgetIntent.DismissBudgetEndDatePicker)
                                    }
                                }
                            )
                        }
                    ) {
                        DatePicker(datePickerState)
                    }
                }
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun CreateBudgetView(
    innerPadding: PaddingValues,
    state: CreateBudgetState,
    onBackPressed: () -> Unit,
    onCategoryClicked: () -> Unit,
    onBudgetNameChanged: (String) -> Unit,
    onBudgetAmountChanged: (String) -> Unit,
    onBudgetStartDateClicked: () -> Unit,
    onBudgetEndDateClicked: () -> Unit,
    onCreateBudget: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding()
            )
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .imePadding()
    ) {
        // Header
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            ScreenHeaderCompose(
                leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackPressed),
                title = stringResource(state.ctaTextResId)
            )
        }

        // Main Scrollable Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Live Budget Preview Card
            BudgetPreviewCard(state = state)

            // Form Fields Container Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Budget Name Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.budget_name),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        ExpenseTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.budgetName.text,
                            enabled = !state.isLoading,
                            onValueChange = onBudgetNameChanged,
                            singleLine = true,
                            placeholder = stringResource(R.string.budget_name_placeholder),
                            leadingIcon = IconModel(iconResId = R.drawable.ic_budget),
                            trailingIcon = if (state.budgetName.text.isNotEmpty()) {
                                IconModel(
                                    iconResId = R.drawable.ic_close,
                                    isClearIcon = true
                                )
                            } else null,
                            keyboardOptions = KeyboardOptions.Default,
                            isError = state.budgetName.errorMessage != null,
                            error = state.budgetName.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                                ?: (state.budgetName.errorMessage?.value?.takeIf { it > 0 }?.let {
                                    stringResource(it)
                                } ?: EMPTY),
                            debounceMs = 0L
                        )
                    }

                    // Category Selection Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.category),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val selectedCategory = state.budgetCategories.firstOrNull { it.isSelected }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .click(enabled = !state.isLoading, onClick = onCategoryClicked),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    modifier = Modifier.size(28.dp),
                                    model = selectedCategory?.icon,
                                    contentDescription = selectedCategory?.title
                                        ?: stringResource(R.string.category),
                                    error = painterResource(R.drawable.ic_category),
                                    placeholder = painterResource(R.drawable.ic_category)
                                )
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = selectedCategory?.title
                                        ?: stringResource(R.string.category),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (selectedCategory != null) FontWeight.Medium else FontWeight.Normal,
                                    color = if (selectedCategory != null) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                                Icon(
                                    painter = painterResource(R.drawable.ic_keyboard_down),
                                    contentDescription = stringResource(R.string.category),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Budget Amount Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.budget_amount),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        ExpenseTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.budgetAmount.text,
                            enabled = !state.isLoading,
                            onValueChange = onBudgetAmountChanged,
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            placeholder = stringResource(R.string.budget_amount_placeholder),
                            isError = state.budgetAmount.errorMessage != null,
                            error = state.budgetAmount.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                                ?: (state.budgetAmount.errorMessage?.value?.takeIf { it > 0 }?.let {
                                    stringResource(it)
                                } ?: EMPTY),
                            trailingIcon = if (state.budgetAmount.text.isNotEmpty()) {
                                IconModel(
                                    iconResId = R.drawable.ic_close,
                                    isClearIcon = true
                                )
                            } else null,
                            debounceMs = 0L
                        )
                    }

                    // Budget Start Date Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.budget_start_date),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .click(
                                    enabled = !state.isLoading,
                                    onClick = onBudgetStartDateClicked
                                ),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (state.budgetStartDate.errorMessage != null) MaterialTheme.colorScheme.error.copy(
                                    alpha = 0.5f
                                )
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_date),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = state.budgetStartDate.text.ifEmpty { stringResource(R.string.budget_start_date) },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (state.budgetStartDate.text.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                                    color = if (state.budgetStartDate.text.isNotEmpty()) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                            }
                        }
                        if (state.budgetStartDate.errorMessage != null) {
                            Text(
                                text = state.budgetStartDate.errorMessage.formattedValue.takeIf { it.isNotEmpty() }
                                    ?: (state.budgetStartDate.errorMessage.value?.takeIf { it > 0 }
                                        ?.let {
                                            stringResource(it)
                                        } ?: EMPTY),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }

                    // Budget End Date Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.budget_end_date),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "*",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .click(
                                    enabled = !state.isLoading,
                                    onClick = onBudgetEndDateClicked
                                ),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(
                                1.dp,
                                if (state.budgetEndDate.errorMessage != null) MaterialTheme.colorScheme.error.copy(
                                    alpha = 0.5f
                                )
                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_date),
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    modifier = Modifier.weight(1f),
                                    text = state.budgetEndDate.text.ifEmpty { stringResource(R.string.budget_end_date) },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (state.budgetEndDate.text.isNotEmpty()) FontWeight.Medium else FontWeight.Normal,
                                    color = if (state.budgetEndDate.text.isNotEmpty()) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    }
                                )
                            }
                        }
                        if (state.budgetEndDate.errorMessage != null) {
                            Text(
                                text = state.budgetEndDate.errorMessage.formattedValue.takeIf { it.isNotEmpty() }
                                    ?: (state.budgetEndDate.errorMessage.value?.takeIf { it > 0 }
                                        ?.let {
                                            stringResource(it)
                                        } ?: EMPTY),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(start = 4.dp)
                            )
                        }
                    }
                }
            }

            // Global Error Banner
            AnimatedVisibility(
                visible = state.errorMessage != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_error),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                                ?: (state.errorMessage?.value?.takeIf { it > 0 }?.let {
                                    stringResource(it)
                                } ?: EMPTY),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Sticky Bottom Action Container
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
            )
        ) {
            Box(modifier = Modifier.padding(16.dp)) {
                ExpenseButton(
                    modifier = Modifier.fillMaxWidth(),
                    buttonType = ExpenseButtonType.Default,
                    buttonText = stringResource(state.ctaTextResId),
                    isLoading = state.isLoading,
                    enabled = !state.isLoading,
                    onClick = onCreateBudget
                )
            }
        }
    }
}

@Composable
private fun BudgetPreviewCard(
    state: CreateBudgetState
) {
    val selectedCategory = state.budgetCategories.firstOrNull { it.isSelected }
    val primaryColor = MaterialTheme.colorScheme.primary
    val containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = primaryColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedCategory?.icon != null) {
                        AsyncImage(
                            modifier = Modifier.size(30.dp),
                            model = selectedCategory.icon,
                            contentDescription = null,
                            error = painterResource(R.drawable.ic_budget),
                            placeholder = painterResource(R.drawable.ic_budget)
                        )
                    } else {
                        Icon(
                            painter = painterResource(R.drawable.ic_budget),
                            contentDescription = null,
                            tint = primaryColor,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details Section
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = state.budgetName.text.ifBlank { stringResource(R.string.budget_name) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state.budgetName.text.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val dateRangeText = when {
                        state.budgetStartDate.text.isNotEmpty() && state.budgetEndDate.text.isNotEmpty() ->
                            "${state.budgetStartDate.text} - ${state.budgetEndDate.text}"

                        state.budgetStartDate.text.isNotEmpty() -> state.budgetStartDate.text
                        else -> null
                    }

                    if (dateRangeText != null) {
                        Text(
                            text = dateRangeText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    } else {
                        Text(
                            text = selectedCategory?.title ?: stringResource(R.string.category),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Amount Badge
            if (state.budgetAmount.text.isNotEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = primaryColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.3f))
                ) {
                    Text(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        text = state.budgetAmount.text,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = primaryColor
                    )
                }
            }
        }
    }
}

@Composable
@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
private fun CreateBudgetScreenPreview() {
    CreateBudgetView(
        innerPadding = PaddingValues(0.dp),
        state = CreateBudgetState(
            budgetName = InputFieldState("Monthly Grocery"),
            budgetAmount = InputFieldState("500"),
            budgetStartDate = InputFieldState("01/09/2026"),
            budgetEndDate = InputFieldState("30/09/2026")
        ),
        onBackPressed = {},
        onCategoryClicked = {},
        onBudgetNameChanged = {},
        onBudgetAmountChanged = {},
        onBudgetStartDateClicked = {},
        onBudgetEndDateClicked = {},
        onCreateBudget = {}
    )
}
