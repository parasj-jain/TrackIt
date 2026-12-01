package com.paras.trackit.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.ui.theme.success
import com.paras.trackit.core.ui.theme.warning
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.entranceAnimation
import com.paras.trackit.domain.models.BudgetDomainModel

@Composable
fun BudgetItemCompose(
    budgetDomainModel: BudgetDomainModel,
    onClick: (() -> Unit)? = null
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (budgetDomainModel.percentUsed.value / 100).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "budget_progress"
    )

    Card(
        modifier = Modifier
            .width(290.dp)
            .entranceAnimation(delayMillis = 100)
            .click { onClick?.invoke() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        modifier = Modifier.fillMaxSize(),
                        model = budgetDomainModel.icon,
                        contentDescription = budgetDomainModel.name,
                        placeholder = painterResource(R.drawable.ic_budget),
                        error = painterResource(R.drawable.ic_budget)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = budgetDomainModel.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (budgetDomainModel.spent.formattedValue.isNotEmpty() && budgetDomainModel.amount.formattedValue.isNotEmpty()) {
                    Text(
                        text = "${budgetDomainModel.spent.formattedValue} / ${budgetDomainModel.amount.formattedValue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text(
                        text = "${budgetDomainModel.startDate.formattedValue} - ${budgetDomainModel.endDate.formattedValue}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(50.dp)
            ) {
                CircularProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.size(50.dp),
                    strokeWidth = 5.dp,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    color = when {
                        budgetDomainModel.isExceeded -> MaterialTheme.colorScheme.error
                        budgetDomainModel.percentUsed.value > 85.0 -> MaterialTheme.colorScheme.warning
                        else -> MaterialTheme.colorScheme.success
                    }
                )
                Text(
                    modifier = Modifier.padding(2.dp),
                    text = budgetDomainModel.percentUsed.formattedValue,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
@Preview(showSystemUi = true)
private fun BudgetItemPreview() {
    BudgetItemCompose(
        BudgetDomainModel(
            id = "1",
            name = "Shopping",
            amount = FormattedField("$ 10,000.00", 10000.0),
            icon = null,
            categoryId = null,
            categoryName = null,
            spent = FormattedField("$ 1,000.00", 1000.0),
            remaining = FormattedField("$ 9,000.00", 9000.0),
            percentUsed = FormattedField("10.00%", 10.0),
            isExceeded = false,
            startDate = FormattedField("01/09/2026", 0),
            endDate = FormattedField("30/09/2026", 0)
        )
    )
}
