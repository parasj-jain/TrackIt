package com.paras.trackit.presentation.categories.listing

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import com.paras.trackit.core.ui.components.CategoryVerticalItemCompose
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.click
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.presentation.navigation.Route
import kotlinx.coroutines.flow.collectLatest

@Composable
fun CategoryListScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: CategoryListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.CATEGORY_LIST_SCREEN,
        screenClass = AnalyticsScreenClasses.CATEGORY_LIST_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )
    BackHandler {
        viewModel.sendIntent(CategoryIntent.OnBackButtonClicked)
    }
    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(CategoryIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(CategoryIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(CategoryIntent.LoadData)
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is CategoryEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }
                is CategoryEffect.NavigateToAddCategory -> {
                    navHostController.navigate(Route.CreateCategory.route)
                }
                is CategoryEffect.NavigateToCategoryDetail -> {
                    navHostController.navigate(
                        Route.CategoryDetails.route.replace("{categoryId}", effect.categoryId)
                    )
                }
                is CategoryEffect.NavigateBack -> {
                    navHostController.previousBackStackEntry?.savedStateHandle?.set(
                        "hasChanges", state.hasChanges
                    )
                    navHostController.popBackStack()
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxWidth(),
        content = {
            if (state.isLoading) {
                LoadingCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    title = stringResource(R.string.loading_categories_title),
                    subtitle = stringResource(R.string.loading_categories_subtitle)
                )
            } else if (state.errorMessage != null) {
                ErrorCompose(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    title = stringResource(R.string.error_loading_categories_title),
                    subtitle = state.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                        ?: state.errorMessage?.value?.let { stringResource(it) },
                    onRetry = {
                        viewModel.sendIntent(CategoryIntent.LoadData)
                    }
                )
            } else {
                CategoryListView(
                    innerPadding = innerPadding,
                    selectedType = state.selectedType,
                    categories = state.uiCategories,
                    isRefreshing = state.isRefreshing,
                    onBackPressed = {
                        viewModel.sendIntent(CategoryIntent.OnBackButtonClicked)
                    },
                    onCategoryAddClick = {
                        viewModel.sendIntent(CategoryIntent.OnAddCategoryClick)
                    },
                    onCategoryClick = { categoryId ->
                        viewModel.sendIntent(CategoryIntent.OnCategoryClick(categoryId))
                    },
                    onTypeSelected = { type ->
                        viewModel.sendIntent(CategoryIntent.OnTypeSelected(type))
                    },
                    onRefresh = {
                        viewModel.sendIntent(CategoryIntent.Refresh)
                    }
                )
            }
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun CategoryListView(
    innerPadding: PaddingValues,
    selectedType: String,
    isRefreshing: Boolean = false,
    categories: List<CategoryDomainModel>,
    onBackPressed: () -> Unit,
    onCategoryAddClick: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onTypeSelected: (String) -> Unit,
    onRefresh: () -> Unit
) {
    val layoutDirection = LocalLayoutDirection.current
    val focusManager = LocalFocusManager.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredCategories = remember(categories, searchQuery) {
        if (searchQuery.isBlank()) {
            categories
        } else {
            categories.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }
    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding(),
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection)
            ),
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                }
                .imePadding()
        ) {
            ScreenHeaderCompose(
                leftIcon = IconModel(iconResId = R.drawable.ic_close, onClick = onBackPressed),
                title = stringResource(R.string.categories),
                rightIcons = listOf(
                    IconModel(
                        iconResId = R.drawable.ic_add,
                        onClick = onCategoryAddClick
                    )
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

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
                    val isExpense = selectedType == TransactionType.Expense.type
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .click {
                                onTypeSelected(TransactionType.Expense.type)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExpense) ExpenseRed.copy(alpha = 0.15f) else Color.Transparent,
                        border = if (isExpense) BorderStroke(
                            1.dp,
                            ExpenseRed.copy(alpha = 0.3f)
                        ) else null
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

                    val isIncome = selectedType == TransactionType.Income.type
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .click {
                                onTypeSelected(TransactionType.Income.type)
                            },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isIncome) IncomeGreen.copy(alpha = 0.15f) else Color.Transparent,
                        border = if (isIncome) BorderStroke(
                            1.dp,
                            IncomeGreen.copy(alpha = 0.3f)
                        ) else null,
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

            Spacer(modifier = Modifier.height(16.dp))

            if (categories.isNotEmpty()) {
                ExpenseTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = stringResource(R.string.search_categories),
                    leadingIcon = IconModel(iconResId = R.drawable.ic_search),
                    trailingIcon = IconModel(iconResId = R.drawable.ic_close, onClick = {
                        searchQuery = EMPTY
                    }).takeIf { searchQuery.isNotEmpty() },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )
            ) {
                if (categories.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_category),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.empty_category_data),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                } else if (filteredCategories.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_search),
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.no_categories_found),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        itemsIndexed(
                            items = filteredCategories,
                            key = { _, item -> item.id }
                        ) { index, category ->
                            CategoryVerticalItemCompose(
                                categoryId = category.id,
                                name = category.name,
                                type = category.type,
                                iconUrl = category.iconUrl ?: EMPTY,
                                transactionCount = category.transactionCount,
                                totalAmount = category.totalAmount,
                                onClick = onCategoryClick
                            )
                            if (index < categories.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonText = stringResource(R.string.add_category),
                buttonType = ExpenseButtonType.Default,
                onClick = onCategoryAddClick
            )
        }
    }
}

@Composable
@Preview
private fun CategoryListScreenPreview() {
    CategoryListView(
        innerPadding = PaddingValues(10.dp),
        selectedType = TransactionType.Expense.type,
        categories = emptyList(),
        onBackPressed = {},
        onCategoryAddClick = {},
        onCategoryClick = {},
        onTypeSelected = {},
        onRefresh = {}
    )
}
