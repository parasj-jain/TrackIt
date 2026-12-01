package com.paras.trackit.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.conditional

data class DropDownItemModel(
    val id: String,
    val header: String? = null,
    val title: String,
    val type: String? = null,
    val icon: String? = null,
    val iconText: String? = null,
    val iconPlaceholderResId: Int,
    val isSelected: Boolean
)

@Composable
fun DropDownItemCompose(
    dropDownItemModel: DropDownItemModel,
    onItemClicked: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click(onClick = { onItemClicked(dropDownItemModel.id) })
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (dropDownItemModel.icon?.isNotEmpty() == true || dropDownItemModel.iconPlaceholderResId > 0) {
            AsyncImage(
                modifier = Modifier
                    .size(44.dp)
                    .conditional(dropDownItemModel.icon == null, {
                        background(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ).padding(8.dp)
                    })
                    .conditional(dropDownItemModel.icon != null, {
                        clip(CircleShape).padding(8.dp)
                    }),
                model = dropDownItemModel.icon,
                contentDescription = dropDownItemModel.title,
                error = painterResource(dropDownItemModel.iconPlaceholderResId),
                placeholder = painterResource(dropDownItemModel.iconPlaceholderResId)
            )
        } else if (dropDownItemModel.iconText != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = dropDownItemModel.iconText,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            dropDownItemModel.header?.let {
                Text(
                    modifier = Modifier
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(vertical = 2.dp, horizontal = 8.dp),
                    text = it,
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelSmall
                )
            }
            Text(
                text = dropDownItemModel.title,
                color = MaterialTheme.colorScheme.primary.takeIf { dropDownItemModel.isSelected }
                    ?: Color.Unspecified,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        if (dropDownItemModel.isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_check),
                contentDescription = null
            )
        }
    }
}

@Composable
@Preview
private fun DropDownItemPreview() {
    DropDownItemCompose(
        DropDownItemModel(
            "",
            null,
            "",
            "",
            "",
            "",
            R.drawable.ic_category,
            false
        )
    ) {

    }
}