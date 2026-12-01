package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.click

@Composable
fun CategoryVerticalItemCompose(
    categoryId: String,
    name: String,
    type: String,
    iconUrl: String,
    transactionCount: Int,
    totalAmount: String,
    onClick: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .click { onClick(categoryId) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(52.dp),
            shape = RoundedCornerShape(16.dp),
            color = (IncomeGreen.takeIf { type == TransactionType.Income.type } ?: ExpenseRed).copy(
                alpha = 0.4f
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = iconUrl,
                    placeholder = painterResource(R.drawable.ic_category),
                    error = painterResource(R.drawable.ic_category),
                    contentDescription = name
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = pluralStringResource(
                    R.plurals.x_transactions,
                    transactionCount,
                    transactionCount
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = totalAmount,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = IncomeGreen.takeIf { type == TransactionType.Income.type } ?: ExpenseRed
            )
            Icon(
                modifier = Modifier
                    .size(20.dp)
                    .rotate(270f),
                painter = painterResource(R.drawable.ic_keyboard_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun CategoryVerticalItemPreview() {
    CategoryVerticalItemCompose(
        categoryId = EMPTY,
        name = "Food & Dining",
        type = TransactionType.Expense.type,
        iconUrl = EMPTY,
        transactionCount = 5,
        totalAmount = "$ 99.99",
        onClick = {}
    )
}
