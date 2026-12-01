package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.shimmer

@Composable
fun SectionHeaderCompose(
    isLoading: Boolean = false,
    leftIconResId: Int? = null,
    sectionTitle: String,
    rightText: String? = null,
    rightIconResId: Int? = null,
    onRightIconClicked: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leftIconResId?.let { iconRes ->
            Icon(
                modifier = Modifier.shimmer(isLoading),
                painter = painterResource(iconRes),
                contentDescription = sectionTitle,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .shimmer(isLoading)
                .weight(1f, fill = true)
        )
        Spacer(modifier = Modifier.width(8.dp))
        rightText?.let { text ->
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .shimmer(isLoading)
                    .click(!isLoading, onClick = {
                        onRightIconClicked?.invoke()
                    })
                    .padding(vertical = 4.dp, horizontal = 6.dp)
            )
        } ?: run {
            rightIconResId?.let { iconRes ->
                Icon(
                    modifier = Modifier
                        .shimmer(isLoading)
                        .click(onClick = {
                            onRightIconClicked?.invoke()
                        }),
                    painter = painterResource(iconRes),
                    contentDescription = sectionTitle
                )
            }
        }
    }
}