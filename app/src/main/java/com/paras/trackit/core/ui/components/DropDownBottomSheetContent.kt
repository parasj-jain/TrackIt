package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.models.DropDownBottomSheetModel
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.FormattedField

@Composable
fun DropDownBottomSheetContent(
    dropDownBottomSheetModel: DropDownBottomSheetModel,
    onItemSelected: (itemId: String) -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)
    ) {
        val focusManager = LocalFocusManager.current
        var searchQuery by rememberSaveable { mutableStateOf(EMPTY) }
        val filteredCategories = remember(dropDownBottomSheetModel.items, searchQuery) {
            if (searchQuery.isBlank()) {
                dropDownBottomSheetModel.items
            } else {
                dropDownBottomSheetModel.items.filter {
                    it.title.contains(
                        searchQuery,
                        ignoreCase = true
                    )
                }
            }
        }
        ScreenHeaderCompose(
            leftIcon = IconModel(
                iconResId = dropDownBottomSheetModel.leftIcon?.iconResId ?: R.drawable.ic_close,
                onClick = {
                    dropDownBottomSheetModel.leftIcon?.onClick?.invoke() ?: onDismiss()
                }
            ),
            title = dropDownBottomSheetModel.title.formattedValue.takeIf { it.isNotEmpty() }
                ?: stringResource(dropDownBottomSheetModel.title.value),
            subtitle = dropDownBottomSheetModel.subtitle?.let { AnnotatedString(it) },
            rightIcons = dropDownBottomSheetModel.rightIcon?.let {
                listOf(
                    IconModel(
                        iconResId = it.iconResId,
                        onClick = it.onClick,
                        contentDescription = it.contentDescription
                    )
                )
            } ?: emptyList()
        )
        if (dropDownBottomSheetModel.hasSearchQuery && dropDownBottomSheetModel.items.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            ExpenseTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = stringResource(R.string.search),
                leadingIcon = IconModel(iconResId = R.drawable.ic_search),
                trailingIcon = IconModel(iconResId = R.drawable.ic_close, onClick = {
                    focusManager.clearFocus()
                    searchQuery = EMPTY
                }).takeIf { searchQuery.isNotEmpty() },
                singleLine = true
            )

        }
        if (dropDownBottomSheetModel.items.isNotEmpty()) {
            if (dropDownBottomSheetModel.hasSearchQuery && filteredCategories.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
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
                        text = stringResource(R.string.no_matching_item_found),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
                LazyColumn {
                    items(
                        items = filteredCategories,
                        key = { it.id }
                    ) { item ->
                        DropDownItemCompose(item) {
                            onItemSelected(item.id)
                        }
                    }
                }
            }
        }
    }
}

@Composable
@Preview
private fun DropDownBottomSheetPreview() {
    DropDownBottomSheetContent(
        dropDownBottomSheetModel = DropDownBottomSheetModel(
            leftIcon = null,
            rightIcon = null,
            title = FormattedField(EMPTY, R.string.onboarding_title_1),
            subtitle = stringResource(R.string.onboarding_subtitle_1),
            hasSearchQuery = true,
            items =
                (0..4).map {
                    DropDownItemModel(
                        id = "id_$it",
                        title = "Title $it",
                        iconPlaceholderResId = R.drawable.ic_category,
                        isSelected = false
                    )
                }
        ),
        onDismiss = {

        },
        onItemSelected = {

        }
    )
}