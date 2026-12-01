package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.models.TransactionType
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.htmlStringResource
import com.paras.trackit.domain.models.CategoryTransactionGraphDomainData
import ir.ehsannarmani.compose_charts.ColumnChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.Bars
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.LabelProperties

@Composable
fun CategoryDetailGraphCompose(
    categoryName: String,
    spends: List<CategoryTransactionGraphDomainData>,
    type: String
) {
    val barsData = spends.map {
        Bars(
            label = it.date,
            values = listOf(
                Bars.Data(
                    label = categoryName,
                    value = it.amount.toDouble(),
                    color = SolidColor(IncomeGreen.takeIf {
                        type == TransactionType.Income.type
                    } ?: ExpenseRed)
                )
            )
        )
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = htmlStringResource(R.string.total_income_in_category.takeIf {
                    type == TransactionType.Income.type
                } ?: R.string.total_expense_in_category, categoryName),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            ColumnChart(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                dividerProperties = DividerProperties(enabled = false),
                gridProperties = GridProperties(enabled = false),
                indicatorProperties = HorizontalIndicatorProperties(
                    textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
                ),
                labelHelperProperties = LabelHelperProperties(
                    enabled = false
                ),
                labelProperties = LabelProperties(
                    textStyle = MaterialTheme.typography.labelSmall
                        .copy(
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        ),
                    enabled = true
                ),
                data = barsData,
                animationMode = AnimationMode.OneByOne,
            )
        }
    }
}