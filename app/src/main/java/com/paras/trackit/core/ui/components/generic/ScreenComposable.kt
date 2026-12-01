package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun ScreenComposable(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
    header: @Composable () -> Unit = {},
    footer: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
    ) {
        header()
        Column(modifier = Modifier.weight(1f, fill = true)) {
            content()
        }
        footer()
    }
}