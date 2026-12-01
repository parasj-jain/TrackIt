package com.paras.trackit.core.ui.components

import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.ui.theme.ExpenseRed
import com.paras.trackit.core.ui.theme.IncomeGreen
import com.paras.trackit.domain.models.MonthChartDomainModel
import ir.ehsannarmani.compose_charts.LineChart
import ir.ehsannarmani.compose_charts.models.AnimationMode
import ir.ehsannarmani.compose_charts.models.DividerProperties
import ir.ehsannarmani.compose_charts.models.DrawStyle
import ir.ehsannarmani.compose_charts.models.GridProperties
import ir.ehsannarmani.compose_charts.models.HorizontalIndicatorProperties
import ir.ehsannarmani.compose_charts.models.LabelHelperProperties
import ir.ehsannarmani.compose_charts.models.Line
import ir.ehsannarmani.compose_charts.models.PopupProperties
import ir.ehsannarmani.compose_charts.models.ZeroLineProperties

@Composable
fun DashboardCashFlowChart(
    monthChart: List<MonthChartDomainModel>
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
            enabled = true,
            textStyle = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSecondaryContainer)
        ),
        popupProperties = PopupProperties(
            textStyle = MaterialTheme.typography.bodySmall
        ),
        data = listOf(
            Line(
                label = stringResource(R.string.income),
                values = monthChart.map { it.income },
                color = SolidColor(IncomeGreen),
                firstGradientFillColor = IncomeGreen.copy(alpha = .5f),
                secondGradientFillColor = Color.Transparent,
                strokeAnimationSpec = tween(2000, easing = EaseInOutCubic),
                gradientAnimationDelay = 1000,
                drawStyle = DrawStyle.Stroke(width = 2.dp),
            ),
            Line(
                label = stringResource(R.string.expense),
                values = monthChart.map { it.expense },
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