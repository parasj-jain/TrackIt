package com.paras.trackit.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.util.EMPTY
import com.paras.trackit.core.util.click
import com.paras.trackit.domain.models.CategoryDomainModel

@Composable
fun CategoryCompose(
    categoryDomainModel: CategoryDomainModel,
    onClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .width(76.dp)
            .click(onClick = { onClick(categoryDomainModel.id) }),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize(),
                    model = categoryDomainModel.iconUrl,
                    error = painterResource(R.drawable.ic_category),
                    placeholder = painterResource(R.drawable.ic_category),
                    contentDescription = categoryDomainModel.name
                )
            }
        }
        Text(
            text = categoryDomainModel.name,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
@Preview(showBackground = true)
private fun CategoryComposePreview() {
    CategoryCompose(
        CategoryDomainModel(
            id = EMPTY,
            name = "Shopping",
            description = EMPTY,
            type = TransactionType.Expense.type,
            totalAmount = "$ 99.99",
            iconUrl = EMPTY
        ),
        onClick = {}
    )
}