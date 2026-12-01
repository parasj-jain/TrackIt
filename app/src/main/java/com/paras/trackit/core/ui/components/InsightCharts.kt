package com.paras.trackit.core.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.core.util.getGraphColor
import com.paras.trackit.domain.models.CashFlowGraphDomainModel
import com.paras.trackit.domain.models.CategoryGraphDomainModel
import com.paras.trackit.domain.models.SpendingTrendGraphDomainModel
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.PieChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.Pie
import ir.ehsannarmani.compose_charts.models.PopupProperties
import ir.ehsannarmani.compose_charts.models.ZeroLineProperties

@Composable
fun InsightTotalExpenseLineChartCompose(
    expenseGraph: List<SpendingTrendGraphDomainModel>
) {
    LineChart(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        dividerProperties = DividerProperties(enabled = false),
        gridProperties = GridProperties(enabled = false),
        zeroLineProperties = ZeroLineProperties(enabled = false),
        indicatorProperties = HorizontalIndicatorProperties(
            enabled = false,
            textStyle = MaterialTheme.typography.bodySmall
        ),
        labelHelperProperties = LabelHelperProperties(
            enabled = false,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
        ),
        popupProperties = PopupProperties(
            textStyle = MaterialTheme.typography.bodySmall
        ),
        data = listOf(
            Line(
                label = stringResource(R.string.expense),
                values = expenseGraph.map { it.amount },
                color = SolidColor(ExpenseRed),
                firstGradientFillColor = ExpenseRed.copy(alpha = .5f),
                secondGradientFillColor = Color.Transparent,
                strokeAnimationSpec = tween(2000, easing = EaseInOutCubic),
                gradientAnimationDelay = 1000,
                drawStyle = DrawStyle.Stroke(width = 2.dp),
            )
        ),
        animationMode = AnimationMode.Together(delayBuilder = {
            it * 500L
        }),
    )
}

@Composable
fun InsightCashFlowLineChartCompose(
    cashFlowGraph: CashFlowGraphDomainModel?
) {
    cashFlowGraph ?: return
    LineChart(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        dividerProperties = DividerProperties(enabled = false),
        gridProperties = GridProperties(enabled = false),
        zeroLineProperties = ZeroLineProperties(enabled = false),
        indicatorProperties = HorizontalIndicatorProperties(
            enabled = false,
            textStyle = MaterialTheme.typography.bodySmall
        ),
        labelHelperProperties = LabelHelperProperties(
            enabled = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
        ),
        popupProperties = PopupProperties(
            textStyle = MaterialTheme.typography.bodySmall
        ),
        data = listOf(
            Line(
                label = stringResource(R.string.income),
                values = cashFlowGraph.income.map { it.amount },
                color = SolidColor(IncomeGreen),
                firstGradientFillColor = IncomeGreen.copy(alpha = .5f),
                secondGradientFillColor = Color.Transparent,
                strokeAnimationSpec = tween(2000, easing = EaseInOutCubic),
                gradientAnimationDelay = 1000,
                drawStyle = DrawStyle.Stroke(width = 2.dp),
            ),
            Line(
                label = stringResource(R.string.expense),
                values = cashFlowGraph.expense.map { it.amount },
                color = SolidColor(ExpenseRed),
                firstGradientFillColor = ExpenseRed.copy(alpha = .5f),
                secondGradientFillColor = Color.Transparent,
                strokeAnimationSpec = tween(2000, easing = EaseInOutCubic),
                gradientAnimationDelay = 1000,
                drawStyle = DrawStyle.Stroke(width = 2.dp),
            )
        ),
        animationMode = AnimationMode.Together(delayBuilder = {
            it * 500L
        }),
    )
}

@Composable
fun InsightTopCategoriesBarChartCompose(
    topCategories: List<CategoryGraphDomainModel>
) {
    val data = remember {
        mutableStateOf(
            topCategories.mapIndexed { index, model ->
                val color = getGraphColor(index)
                Pie(
                    label = model.categoryName,
                    data = model.percentage,
                    color = color,
                    selectedColor = color
                )
            }
        )
    }
    PieChart(
        modifier = Modifier.size(200.dp),
        data = data.value,
        onPieClick = {
            val pieIndex = data.value.indexOf(it)
            data.value =
                data.value.mapIndexed { mapIndex, pie -> pie.copy(selected = pieIndex == mapIndex) }
        },
        spaceDegree = 7f,
        selectedPaddingDegree = 4f,
        style = Pie.Style.Stroke(width = 35.dp),
        selectedScale = 1.2f,
        scaleAnimEnterSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        colorAnimEnterSpec = tween(300),
        colorAnimExitSpec = tween(300),
        scaleAnimExitSpec = tween(300),
        spaceDegreeAnimExitSpec = tween(300),
        labelHelperProperties = LabelHelperProperties(
            enabled = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
        )
    )
}