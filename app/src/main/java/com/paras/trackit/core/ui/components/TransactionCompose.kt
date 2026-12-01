package com.paras.trackit.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.paras.trackit.R
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.FormattedField
import com.paras.trackit.core.util.click
import com.paras.trackit.core.util.conditional
import com.paras.trackit.domain.models.CategoryDomainModel
import com.paras.trackit.domain.models.PaymentMethodDomainModel
import com.paras.trackit.domain.models.TransactionDomainModel
import com.paras.trackit.domain.models.UPIPaymentMethodDomainModel
import com.paras.trackit.presentation.budget.create.InputFieldState

@Composable
fun TransactionCompose(
    transactionDomainModel: TransactionDomainModel,
    onTransactionClicked: (String) -> Unit,
    updateBG: Boolean = false,
    isFirst: Boolean = false,
    isLast: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        transactionDomainModel.header?.formattedValue?.let { headerText ->
            Text(
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp, start = 4.dp),
                text = headerText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .conditional(updateBG, {
                    background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            topStart = if (isFirst) 16.dp else 0.dp,
                            topEnd = if (isFirst) 16.dp else 0.dp,
                            bottomStart = if (isLast) 16.dp else 0.dp,
                            bottomEnd = if (isLast) 16.dp else 0.dp
                        )
                    )
                })
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .click(onClick = {
                        onTransactionClicked(transactionDomainModel.id)
                    })
                    .padding(
                        vertical = 14.dp,
                        horizontal = if (updateBG) 16.dp else 0.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        modifier = Modifier.size(24.dp),
                        model = transactionDomainModel.category.iconUrl,
                        contentDescription = transactionDomainModel.category.name,
                        placeholder = painterResource(R.drawable.ic_category),
                        error = painterResource(R.drawable.ic_category)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = transactionDomainModel.merchant.ifEmpty { transactionDomainModel.category.name },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append(transactionDomainModel.category.name)
                            if (transactionDomainModel.paymentMethod.name.isNotEmpty()) {
                                append(" • ")
                                append(transactionDomainModel.paymentMethod.name)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = transactionDomainModel.amount.formattedValue,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (transactionDomainModel.type == TransactionType.Income.type) IncomeGreen else ExpenseRed
                    )
                    if (transactionDomainModel.time.isNotEmpty()) {
                        Text(
                            text = transactionDomainModel.time,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (!isLast && updateBG) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                )
            }
        }
    }
}

@Composable
@Preview
private fun TransactionComposePreview() {
    TransactionCompose(
        transactionDomainModel = TransactionDomainModel(
            id = "1",
            amount = FormattedField("₹ 250.00", 250.0),
            category = CategoryDomainModel(
                iconUrl = "",
                description = "",
                type = TransactionType.Expense.type,
                id = "1",
                name = "Food & Dining",
                totalAmount = "250",
                isSelected = false
            ),
            type = "expense",
            date = FormattedField("Sep 10, 2026", 0),
            header = FormattedField("Today", 0),
            time = "03:28 PM",
            notes = null,
            tags = emptyList(),
            attachments = emptyList(),
            currency = "INR",
            paymentMethod = PaymentMethodDomainModel(
                id = "1",
                name = "Credit Card",
                type = "card",
                upiPaymentMethod = UPIPaymentMethodDomainModel(
                    upiId = InputFieldState(), upiProvider = InputFieldState()
                ),
                iconUrl = "",
                isSelected = false
            ),
            icon = null,
            merchant = "Starbucks",
            toastMessage = ""
        ),
        onTransactionClicked = {},
        updateBG = true,
        isFirst = true,
        isLast = true
    )
}