package com.paras.trackit.presentation.faq

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.rotate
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
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.util.click
import kotlinx.coroutines.flow.collectLatest

@Composable
fun FaqScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: FaqViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.FAQ_SCREEN,
        screenClass = AnalyticsScreenClasses.FAQ_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(FaqIntent.OnBackButtonClicked)
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(FaqIntent.LoadData)
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is FaqEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }
            }
        }
    }

    FaqView(
        innerPadding = innerPadding,
        state = state,
        onBackClicked = {
            viewModel.sendIntent(FaqIntent.OnBackButtonClicked)
        },
        onSearchQueryChanged = { query ->
            viewModel.sendIntent(FaqIntent.OnSearchQueryChanged(query))
        },
        onCategorySelected = { categoryResId ->
            viewModel.sendIntent(FaqIntent.OnCategorySelected(categoryResId))
        },
        onFaqItemToggled = { id ->
            viewModel.sendIntent(FaqIntent.OnFaqItemToggled(id))
        }
    )
}

@Composable
private fun FaqView(
    innerPadding: PaddingValues,
    state: FaqState,
    onBackClicked: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onCategorySelected: (Int) -> Unit,
    onFaqItemToggled: (Int) -> Unit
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
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackClicked
            ),
            title = stringResource(R.string.faq_title)
        )

        Spacer(modifier = Modifier.height(12.dp))

        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = state.searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = stringResource(R.string.faq_search_placeholder),
            leadingIcon = IconModel(iconResId = R.drawable.ic_search),
            trailingIcon = if (state.searchQuery.isNotEmpty()) {
                IconModel(
                    iconResId = R.drawable.ic_close,
                    isClearIcon = true,
                    onClick = { onSearchQueryChanged("") }
                )
            } else null,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.categories, key = { it.categoryResId }) { category ->
                FaqCategoryChip(
                    title = stringResource(category.categoryResId),
                    isSelected = category.isSelected,
                    onClick = { onCategorySelected(category.categoryResId) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_help),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.faq_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.faq_empty_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.filteredItems, key = { it.id }) { item ->
                    FaqItemCard(
                        item = item,
                        onToggle = { onFaqItemToggled(item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FaqCategoryChip(
    title: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(
                    alpha = 0.2f
                ),
                shape = RoundedCornerShape(20.dp)
            )
            .click(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FaqItemCard(
    item: FaqItemModel,
    onToggle: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(16.dp)
            )
            .animateContentSize()
            .click(onClick = onToggle)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_help),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = stringResource(item.questionResId),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                painter = painterResource(
                    R.drawable.ic_keyboard_down
                ),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(24.dp)
                    .rotate(if (item.isExpanded) 180f else 0f)
            )
        }
        if (item.isExpanded) {
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(
                color = MaterialTheme.colorScheme.surface,
                thickness = 1.dp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = stringResource(item.answerResId),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
@Preview
private fun FaqScreenPreview() {
    FaqView(
        innerPadding = PaddingValues(0.dp),
        state = FaqState(
            categories = listOf(
                FaqCategoryModel(R.string.faq_category_all, isSelected = true),
                FaqCategoryModel(R.string.faq_category_general, isSelected = false)
            ),
            filteredItems = listOf(
                FaqItemModel(
                    id = 1,
                    questionResId = R.string.faq_q_what_is_trackit,
                    answerResId = R.string.faq_a_what_is_trackit,
                    categoryResId = R.string.faq_category_general,
                    isExpanded = true
                )
            )
        ),
        onBackClicked = {},
        onSearchQueryChanged = {},
        onCategorySelected = {},
        onFaqItemToggled = {}
    )
}
