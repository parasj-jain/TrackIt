package com.paras.trackit.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.ui.theme.success
import com.paras.trackit.core.ui.theme.warning
import com.paras.trackit.core.util.FormattedField
import kotlinx.coroutines.delay
import kotlin.time.DurationUnit
import kotlin.time.toDuration

sealed class ToastDuration(val durationMillis: Long) {
    object Short : ToastDuration(2000L)
    object LongDuration : ToastDuration(4000L)
}

sealed interface ToastType {
    object Success : ToastType
    object Error : ToastType
    object Warning : ToastType
}

@Composable
fun ToastCompose(
    message: FormattedField<Int?>,
    duration: ToastDuration = ToastDuration.Short,
    type: ToastType = ToastType.Success,
    onDismiss: () -> Unit = {}
) {
    val plainMessage = message.formattedValue.takeIf { it.isNotEmpty() }
        ?: (message.value?.let { stringResource(it) } ?: return)
    LaunchedEffect(message) {
        delay(duration.durationMillis.toDuration(DurationUnit.MILLISECONDS))
        onDismiss()
    }

    val bgColor = when (type) {
        ToastType.Success -> MaterialTheme.colorScheme.success
        ToastType.Error -> MaterialTheme.colorScheme.error
        ToastType.Warning -> MaterialTheme.colorScheme.warning
    }

    val contentColor = when (type) {
        ToastType.Success -> MaterialTheme.colorScheme.onPrimary
        ToastType.Error -> MaterialTheme.colorScheme.onError
        ToastType.Warning -> MaterialTheme.colorScheme.onPrimary
    }

    val iconRes = when (type) {
        ToastType.Success -> R.drawable.ic_check
        ToastType.Error -> R.drawable.ic_error
        ToastType.Warning -> R.drawable.ic_error
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(bgColor, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                painter = painterResource(iconRes),
                tint = contentColor,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                modifier = Modifier.weight(1f, fill = true),
                text = plainMessage,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium.copy(color = contentColor)
            )
        }
    }
}

@Composable
@Preview
private fun ToastComposePreviewSuccess() {
    ToastCompose(
        message = FormattedField("Operation completed successfully!", null),
        duration = ToastDuration.Short,
        type = ToastType.Success
    )
}

@Composable
@Preview
private fun ToastComposePreviewError() {
    ToastCompose(
        message = FormattedField("An error occurred while processing.", null),
        duration = ToastDuration.Short,
        type = ToastType.Error
    )
}

@Composable
@Preview
private fun ToastComposePreviewWarning() {
    ToastCompose(
        message = FormattedField("Please check your inputs carefully.", null),
        duration = ToastDuration.Short,
        type = ToastType.Warning
    )
}
