package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseBottomSheet(
    showBottomSheet: Boolean = false,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    if (showBottomSheet) {
        val sheetState = rememberModalBottomSheetState()
        ModalBottomSheet(
            modifier = Modifier.padding(horizontal = 16.dp),
            onDismissRequest = {
                onDismiss()
            },
            containerColor = MaterialTheme.colorScheme.background,
            sheetState = sheetState
        ) {
            content()
        }
    }
}