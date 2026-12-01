package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.ui.components.ScreenHeaderCompose

@Composable
fun ConfirmationBottomSheetCompose(
    title: String,
    subtitle: AnnotatedString,
    positiveButton: String,
    negativeButton: String,
    onPositiveButtonClicked: () -> Unit,
    onNegativeButtonClicked: () -> Unit,
    leftIcon: IconModel? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        ScreenHeaderCompose(
            leftIcon = leftIcon,
            title = title
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(20.dp))
        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Default,
            buttonText = positiveButton,
            onClick = onPositiveButtonClicked
        )
        Spacer(modifier = Modifier.height(10.dp))
        ExpenseButton(
            modifier = Modifier.fillMaxWidth(),
            buttonType = ExpenseButtonType.Outlined,
            buttonText = negativeButton,
            onClick = onNegativeButtonClicked
        )
    }
}

@Composable
@Preview
private fun ConfirmationBottomSheetPreview() {
    ConfirmationBottomSheetCompose(
        title = "Confirm",
        subtitle = AnnotatedString("Are you sure?"),
        positiveButton = "Confirm",
        negativeButton = "Cancel",
        onPositiveButtonClicked = {

        },
        onNegativeButtonClicked = {

        }
    )
}