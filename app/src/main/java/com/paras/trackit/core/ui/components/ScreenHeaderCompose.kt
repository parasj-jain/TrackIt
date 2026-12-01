package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.click

@Composable
fun ScreenHeaderCompose(
    modifier: Modifier = Modifier,
    leftIcon: IconModel? = null,
    title: String,
    rightIcons: List<IconModel> = emptyList(),
    subtitle: AnnotatedString? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        leftIcon?.let {
            Icon(
                painter = painterResource(it.iconResId ?: 0),
                contentDescription = it.contentDescription,
                modifier = Modifier
                    .size(44.dp)
                    .click(onClick = { it.onClick?.invoke() })
                    .padding(vertical = 10.dp)
                    .padding(end = 20.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f, fill = true)
                .padding(vertical = 10.dp)
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            subtitle?.let {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = it,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            rightIcons.forEach { icon ->
                Icon(
                    painter = painterResource(icon.iconResId ?: 0),
                    contentDescription = icon.contentDescription,
                    modifier = Modifier
                        .size(44.dp)
                        .click(onClick = { icon.onClick?.invoke() })
                        .padding(10.dp)
                )
            }
        }
    }
}

@Composable
@Preview
private fun ScreenHeaderPreview() {
    ScreenHeaderCompose(
        leftIcon = IconModel(R.drawable.ic_close, EMPTY),
        title = "Transaction Detail",
        subtitle = AnnotatedString("nfjavsjkf vhv sakjf dfhj dfkaj; djhf djksaf dfj hksaflj hjdf hdfajl"),
        rightIcons = listOf(IconModel(R.drawable.ic_edit, EMPTY))
    )
}