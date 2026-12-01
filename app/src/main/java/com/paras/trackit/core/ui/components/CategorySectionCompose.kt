package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.ui.components.generic.SectionHeaderCompose
import com.paras.trackit.domain.models.CategoryDomainModel

@Composable
fun CategorySectionCompose(
    isLoading: Boolean,
    categories: List<CategoryDomainModel>,
    onCategoryClicked: (String) -> Unit,
    onSeeAllClicked: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        SectionHeaderCompose(
            isLoading = isLoading,
            leftIconResId = R.drawable.ic_category,
            sectionTitle = stringResource(R.string.categories),
            rightText = stringResource(R.string.see_all),
            onRightIconClicked = onSeeAllClicked
        )
        LazyRow(
            modifier = Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = categories,
                key = { it.id }
            ) {
                CategoryCompose(
                    categoryDomainModel = it,
                    onClick = onCategoryClicked
                )
            }
        }
    }
}

@Composable
@Preview
private fun CategorySectionPreview() {
    CategorySectionCompose(false, emptyList(), {}, {})
}