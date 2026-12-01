package com.paras.trackit.presentation.tag.listing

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.paras.trackit.core.ui.components.CreateOrUpdateTagBottomSheet
import com.paras.trackit.core.ui.components.ScreenHeaderCompose
import com.paras.trackit.core.ui.components.TagListItemCompose
import com.paras.trackit.core.ui.components.connectivity.NetworkConnectivityBanner
import com.paras.trackit.core.ui.components.generic.ConfirmationBottomSheetCompose
import com.paras.trackit.core.ui.components.generic.ErrorCompose
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.ui.components.generic.LoadingCompose
import com.paras.trackit.core.ui.components.generic.LoadingDialog
import com.paras.trackit.core.ui.components.generic.ScreenComposable
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.TagDomainModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun TagListScreen(
    navHostController: NavHostController,
    innerPadding: PaddingValues,
    viewModel: TagListViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    TrackScreenView(
        screenName = AnalyticsScreenNames.TAG_LIST_SCREEN,
        screenClass = AnalyticsScreenClasses.TAG_LIST_SCREEN,
        analyticsTracker = viewModel.analyticsTracker
    )

    BackHandler {
        viewModel.sendIntent(TagListIntent.OnBackPressed)
    }

    LaunchedEffect(Unit) {
        viewModel.sendIntent(TagListIntent.LoadData)
    }

    LaunchedEffect(navHostController) {
        navHostController.currentBackStackEntry
            ?.savedStateHandle
            ?.getStateFlow("hasChanges", false)
            ?.collectLatest {
                viewModel.sendIntent(TagListIntent.SetHasChanges(it))
                if (it) {
                    viewModel.sendIntent(TagListIntent.Refresh)
                }
            }
    }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is TagListEffect.NavigateBack -> {
                    navHostController.popBackStack()
                }

                is TagListEffect.ShowToast -> {
                    ToastManager.show(effect.message, effect.toastType)
                }

                is TagListEffect.NavigateToTagDetail -> {
                    navHostController.navigate("tags/${effect.tagId}/${effect.tagName}")
                }
            }
        }
    }

    ScreenComposable(
        modifier = Modifier.fillMaxSize(),
        content = {
            TagListView(
                innerPadding = innerPadding,
                state = state,
                onBackPressed = {
                    viewModel.sendIntent(TagListIntent.OnBackPressed)
                },
                onTagCreateClick = {
                    viewModel.sendIntent(TagListIntent.CreateTagClicked)
                },
                onTagDelete = { tagId ->
                    viewModel.sendIntent(TagListIntent.OnDeleteTagClicked(tagId))
                },
                onRefresh = {
                    viewModel.sendIntent(TagListIntent.Refresh)
                },
                onRetry = {
                    viewModel.sendIntent(TagListIntent.LoadData)
                },
                onTagClicked = { tagId, tagName ->
                    viewModel.sendIntent(TagListIntent.OnTagClicked(tagId, tagName))
                }
            )

            CreateOrUpdateTagBottomSheet(
                isEdit = false,
                showBottomSheet = state.createTagDialogState.isDialogVisible,
                tag = state.createTagDialogState.tag,
                onTagChange = { tag ->
                    viewModel.sendIntent(TagListIntent.UpdateNewTag(tag))
                },
                onCreateTag = {
                    viewModel.sendIntent(TagListIntent.CreateTagFromDialog)
                },
                onDismiss = {
                    viewModel.sendIntent(TagListIntent.DismissCreateTagDialog)
                }
            )

            ExpenseBottomSheet(
                showBottomSheet = state.showDeleteConfirmationDialog,
                onDismiss = {
                    viewModel.sendIntent(TagListIntent.DismissDeleteTagConfirmationDialog)
                }
            ) {
                ConfirmationBottomSheetCompose(
                    title = stringResource(R.string.delete_tag_sheet_title),
                    subtitle = htmlStringResource(R.string.delete_tag_sheet_subtitle),
                    negativeButton = stringResource(R.string.cancel),
                    positiveButton = stringResource(R.string.delete),
                    onPositiveButtonClicked = {
                        viewModel.sendIntent(TagListIntent.DeleteTag)
                    },
                    onNegativeButtonClicked = {
                        viewModel.sendIntent(TagListIntent.DismissDeleteTagConfirmationDialog)
                    }
                )
            }

            LoadingDialog(state.isLoadingDialog)
        },
        footer = {
            NetworkConnectivityBanner(state.networkState)
        }
    )
}

@Composable
private fun TagListView(
    innerPadding: PaddingValues,
    state: TagListState,
    onBackPressed: () -> Unit,
    onTagCreateClick: () -> Unit,
    onTagDelete: (String) -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onTagClicked: (String, String) -> Unit
) {
    val layoutDirection = LocalLayoutDirection.current
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredTags = remember(state.tags, searchQuery) {
        if (searchQuery.isBlank()) {
            state.tags
        } else {
            state.tags.filter { it.name.contains(searchQuery, ignoreCase = true) }
        }
    }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = innerPadding.calculateTopPadding(),
                bottom = innerPadding.calculateBottomPadding(),
                start = innerPadding.calculateStartPadding(layoutDirection),
                end = innerPadding.calculateEndPadding(layoutDirection)
            )
            .padding(16.dp)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
            .imePadding()
    ) {
        ScreenHeaderCompose(
            leftIcon = IconModel(
                iconResId = R.drawable.ic_close,
                onClick = onBackPressed
            ),
            title = stringResource(R.string.tags),
            rightIcons = listOf(
                IconModel(
                    iconResId = R.drawable.ic_add,
                    onClick = onTagCreateClick
                )
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isLoading) {
            LoadingCompose(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                title = stringResource(R.string.fetching_tags_title),
                subtitle = stringResource(R.string.fetching_tags_subtitle)
            )
        } else if (state.errorMessage != null) {
            ErrorCompose(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                title = stringResource(R.string.error_loading_tags_title),
                subtitle = state.errorMessage.formattedValue.takeIf { it.isNotEmpty() }
                    ?: state.errorMessage.value?.let { stringResource(it) },
                onRetry = onRetry
            )
        } else {
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Summary Banner Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_tag),
                                        contentDescription = null,
                                        modifier = Modifier.size(22.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.all_tags),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (state.tags.isEmpty()) {
                                        stringResource(R.string.empty_tags_title)
                                    } else {
                                        "${state.tags.size} ${if (state.tags.size == 1) "tag" else "tags"} created"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Search input field
                    if (state.tags.isNotEmpty() || searchQuery.isNotBlank()) {
                        ExpenseTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = stringResource(R.string.search_tags),
                            leadingIcon = IconModel(iconResId = R.drawable.ic_search),
                            trailingIcon = IconModel(iconResId = R.drawable.ic_close, onClick = {
                                searchQuery = EMPTY
                            }).takeIf { searchQuery.isNotEmpty() },
                            singleLine = true
                        )
                    }

                    // Content Area: Tags List or Empty State
                    if (state.tags.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                modifier = Modifier.size(80.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_tag),
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.empty_tags_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.empty_tags_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else if (filteredTags.isEmpty()) {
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
                                text = stringResource(R.string.no_tags_found),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 4.dp)
                        ) {
                            items(
                                items = filteredTags,
                                key = { it.id }
                            ) { tag ->
                                TagListItemCompose(
                                    tagDomainModel = tag,
                                    onTagClicked = onTagClicked,
                                    onDeleteClick = onTagDelete
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ExpenseButton(
                modifier = Modifier.fillMaxWidth(),
                buttonText = stringResource(R.string.create_new_tag),
                buttonType = ExpenseButtonType.Default,
                onClick = onTagCreateClick
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun TagListPopulatedPreview() {
    TagListView(
        innerPadding = PaddingValues(0.dp),
        state = TagListState(
            tags = listOf(
                TagDomainModel(id = "1", name = "Grocery", transactionCount = 12),
                TagDomainModel(id = "2", name = "Vacation", transactionCount = 3),
                TagDomainModel(id = "3", name = "Utilities", transactionCount = 8)
            )
        ),
        onBackPressed = {},
        onTagCreateClick = {},
        onTagDelete = {},
        onRefresh = {},
        onRetry = {},
        onTagClicked = { _, _ -> }
    )
}

@Composable
@Preview(showBackground = true)
private fun TagListEmptyPreview() {
    TagListView(
        innerPadding = PaddingValues(0.dp),
        state = TagListState(tags = emptyList()),
        onBackPressed = {},
        onTagCreateClick = {},
        onTagDelete = {},
        onRefresh = {},
        onRetry = {},
        onTagClicked = { _, _ -> }
    )
}
