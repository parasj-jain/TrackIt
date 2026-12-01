package com.paras.trackit.presentation.categories.create

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.paras.trackit.R
import com.paras.trackit.core.analytics.AnalyticsScreenClasses
import com.paras.trackit.core.analytics.AnalyticsScreenNames
import com.paras.trackit.core.analytics.TrackScreenView
import com.paras.trackit.core.managers.ToastManager
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.click
import com.paras.trackit.presentation.budget.create.InputFieldState
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CreateEditCategoryScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    categoryId: String? = null,
    viewModel: CreateEditCategoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = if (categoryId != null) AnalyticsScreenNames.EDIT_CATEGORY_SCREEN else AnalyticsScreenNames.CREATE_CATEGORY_SCREEN,
        screenClass = AnalyticsScreenClasses.CREATE_EDIT_CATEGORY_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(CreateCategoryIntent.BackClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest {
            when (it) {
                is CreateCategoryEffect.NavigateBack -> {
                    if (it.hasChanges) {
                        navHostController.previousBackStackEntry?.savedStateHandle?.set(
                            "hasChanges", true
                        )
                    }
                    navHostController.popBackStack()
                }

                is CreateCategoryEffect.ShowToast -> {
                    ToastManager.show(it.message)
                }
            }
        }
    }
    categoryId?.let {
        LaunchedEffect(it) {
            viewModel.sendIntent(CreateCategoryIntent.LoadData(it))
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxWidth(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    title = stringResource(R.string.fetching_category_details_title),
                    subtitle = stringResource(R.string.fetching_category_details_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    title = stringResource(R.string.error_fetching_category_detail_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) }
                ) {
                    categoryId?.let { viewModel.sendIntent(CreateCategoryIntent.LoadData(it)) }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    CreateCategoryView(
                        innerPadding = innerPadding,
                        state = state,
                        onBackClicked = {
                            viewModel.sendIntent(CreateCategoryIntent.BackClicked)
                        },
                        onCategoryNameChanged = {
                            viewModel.sendIntent(CreateCategoryIntent.CategoryNameChanged(it))
                        },
                        onCategoryDescriptionChanged = {
                            viewModel.sendIntent(CreateCategoryIntent.CategoryDescriptionChanged(it))
                        },
                        onCreateClicked = {
                            viewModel.sendIntent(CreateCategoryIntent.CreateButtonClicked(categoryId))
                        },
                        onTypeSelected = {
                            viewModel.sendIntent(CreateCategoryIntent.TypeSelected(it))
                        },
                    )
                    LoadingDialog(
                        isLoading = state.isLoadingDialog
                    )
                }
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun CreateCategoryView(
    innerPadding: PaddingValues,
    state: CreateCategoryState,
    onBackClicked: () -> Unit,
    onCategoryNameChanged: (String) -> Unit,
    onCategoryDescriptionChanged: (String) -> Unit,
    onCreateClicked: () -> Unit,
    onTypeSelected: (TransactionType) -> Unit,
) {
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current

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
                leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackClicked),
                title = stringResource(R.string.create_category)
            )
        }

        // Main Scrollable Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Spacer(modifier = Modifier.height(4.dp))

            // Live Category Preview Card
            CategoryPreviewCard(state = state)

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
                    // Category Name Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.category_name),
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
                            value = state.categoryName.text,
                            enabled = !state.isLoading,
                            onValueChange = onCategoryNameChanged,
                            placeholder = stringResource(R.string.category_name),
                            leadingIcon = IconModel(iconResId = R.drawable.ic_category),
                            trailingIcon = if (state.categoryName.text.isNotEmpty()) {
                                IconModel(
                                    iconResId = R.drawable.ic_close,
                                    isClearIcon = true
                                )
                            } else null,
                            singleLine = true,
                            error = state.categoryName.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                                ?: (state.categoryName.errorMessage?.value?.takeIf { it > 0 }?.let {
                                    stringResource(it)
                                }),
                            isError = state.categoryName.errorMessage != null
                        )
                    }

                    // Category Description Field
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.category_description),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        ExpenseTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.categoryDescription.text,
                            enabled = !state.isLoading,
                            onValueChange = onCategoryDescriptionChanged,
                            placeholder = stringResource(R.string.category_description),
                            leadingIcon = IconModel(iconResId = R.drawable.ic_edit),
                            trailingIcon = if (state.categoryDescription.text.isNotEmpty()) {
                                IconModel(
                                    iconResId = R.drawable.ic_close,
                                    isClearIcon = true
                                )
                            } else null,
                            minLines = 2,
                            singleLine = false,
                            error = state.categoryDescription.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                                ?: (state.categoryDescription.errorMessage?.value?.takeIf { it > 0 }
                                    ?.let {
                                        stringResource(it)
                                    }),
                            isError = state.categoryDescription.errorMessage != null
                        )
                    }

                    // Category Type Selection Section
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.category_type),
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
                        CategoryTypeSelectorRow(
                            selectedType = state.type,
                            enabled = !state.isLoading,
                            onTypeSelected = onTypeSelected
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Sticky Bottom Action Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonType = ExpenseButtonType.Default,
                buttonText = stringResource(state.buttonText),
                isLoading = state.isLoading,
                enabled = !state.isLoading,
                onClick = onCreateClicked
            )
        }
    }
}

@Composable
private fun CategoryPreviewCard(
    state: CreateCategoryState
) {
    val accentColor = when (state.type) {
        TransactionType.Expense -> ExpenseRed
        TransactionType.Income -> IncomeGreen
    }

    val containerColor = when (state.type) {
        TransactionType.Expense -> ExpenseRed.copy(alpha = 0.08f)
        TransactionType.Income -> IncomeGreen.copy(alpha = 0.08f)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = accentColor.copy(alpha = 0.15f),
                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_category),
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details Section
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = state.categoryName.text.ifBlank { stringResource(R.string.category_name) },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (state.categoryName.text.isBlank()) {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = state.categoryDescription.text.ifBlank {
                        stringResource(R.string.category_description)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Type Badge
            state.type.let { type ->
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                        )
                        Text(
                            text = stringResource(
                                if (type == TransactionType.Expense) R.string.expense else R.string.income
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = accentColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryTypeSelectorRow(
    selectedType: TransactionType?,
    enabled: Boolean,
    onTypeSelected: (TransactionType) -> Unit,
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
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val isExpense = selectedType == TransactionType.Expense
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .click(enabled = enabled) {
                        onTypeSelected(TransactionType.Expense)
                    },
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
                    .click(enabled = enabled) {
                        onTypeSelected(TransactionType.Income)
                    },
                shape = RoundedCornerShape(12.dp),
                color = if (isIncome) IncomeGreen.copy(alpha = 0.15f) else Color.Transparent,
                border = if (isIncome) BorderStroke(1.dp, IncomeGreen.copy(alpha = 0.3f)) else null,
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
@Preview(name = "Light Mode", showBackground = true)
@Preview(name = "Dark Mode", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
private fun CreateCategoryScreenPreview() {
    CreateCategoryView(
        innerPadding = PaddingValues(0.dp),
        state = CreateCategoryState(
            categoryName = InputFieldState(text = "Groceries"),
            categoryDescription = InputFieldState(text = "Monthly grocery & household purchases"),
            type = TransactionType.Expense,
            buttonText = R.string.create
        ),
        onBackClicked = {},
        onCategoryNameChanged = {},
        onCategoryDescriptionChanged = {},
        onCreateClicked = {},
        onTypeSelected = {},
    )
}