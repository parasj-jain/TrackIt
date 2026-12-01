package com.paras.trackit.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.util.click

@Composable
fun FilterRemovableChip(
    leftIcon: IconModel? = null,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .padding(top = 20.dp)
            .border(
                width = 1.dp,
                color = Color.Gray,
                shape = RoundedCornerShape(10.dp)
            )
            .background(MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        leftIcon?.let {
            Icon(
                painter = painterResource(it.iconResId ?: 0),
                contentDescription = it.contentDescription,
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.onSurfaceVariant, CircleShape)
                    .size(16.dp)
                    .click(onClick = { it.onClick?.invoke() })
            )
        }
        content()
    }
}