package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.network.errors.AppError
import com.paras.trackit.core.network.errors.ErrorFormatter
import com.paras.trackit.core.network.models.ErrorResponse
import com.paras.trackit.core.util.EMPTY

@Composable
fun ErrorCompose(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    isAppendError: Boolean = false,
    onRetry: () -> Unit
) {
    val errorSubtitle =
        if (subtitle?.isNotEmpty() == true) subtitle else stringResource(R.string.error_default_unexpected_message)
    Box(
        modifier = modifier
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                modifier = Modifier.size(40.dp),
                painter = painterResource(R.drawable.ic_error),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = title,
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleMedium
            )
            if (isAppendError.not()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorSubtitle,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            ExpenseButton(
                buttonText = stringResource(R.string.retry),
                buttonType = ExpenseButtonType.Default,
                onClick = onRetry
            )
        }
    }
}

@Composable
fun ErrorCompose(
    modifier: Modifier = Modifier,
    appError: AppError,
    onRetry: () -> Unit
) {
    val title = stringResource(ErrorFormatter.formatTitleRes(appError))
    val msg = appError.message ?: stringResource(R.string.error_default_unexpected_message)
    val hint = stringResource(ErrorFormatter.formatUserActionHintRes(appError))
    ErrorCompose(
        modifier = modifier,
        title = title,
        subtitle = "$msg\n$hint",
        onRetry = onRetry
    )
}

@Composable
fun ErrorCompose(
    modifier: Modifier = Modifier,
    errorResponse: ErrorResponse,
    onRetry: () -> Unit
) {
    val appError = ErrorFormatter.getAppError(errorResponse)
    ErrorCompose(
        modifier = modifier,
        appError = appError,
        onRetry = onRetry
    )
}

@Composable
@Preview(showSystemUi = true)
private fun ErrorComposePreview() {
    ErrorCompose(
        modifier = Modifier.fillMaxSize(),
        title = EMPTY,
        subtitle = EMPTY,
        onRetry = {}
    )
}
