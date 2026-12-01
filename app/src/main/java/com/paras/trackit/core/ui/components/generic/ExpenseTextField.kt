package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.paras.trackit.core.models.IconModel
import com.paras.trackit.core.util.EMPTY
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun ExpenseTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    placeholder: String? = null,
    prefix: String? = null,
    suffix: String? = null,
    isError: Boolean = false,
    error: String? = null,
    supportingText: String? = null,
    leadingIcon: IconModel? = null,
    trailingIcon: IconModel? = null,
    singleLine: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    minLines: Int = 1,
    debounceMs: Long = 300,
    readOnly: Boolean = false,
    enabled: Boolean = true
) {
    val valueState = remember { mutableStateOf(TextFieldValue(value)) }
    val debounceJob = remember { mutableStateOf<Job?>(null) }
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(value) {
        if (value != valueState.value.text) {
            valueState.value = TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    val leadingIconComposable = createIconComposable(leadingIcon, enabled)
    val trailingIconComposable = createIconComposable(
        iconModel = trailingIcon,
        enabled = enabled,
        isTrailing = true,
        onClear = {
            valueState.value = TextFieldValue(EMPTY)
            debounceJob.value?.cancel()
            onValueChange(EMPTY)
        }
    )

    val labelComposable = createTextComposable(label, textStyle)
    val placeholderComposable = createTextComposable(placeholder, textStyle)
    val prefixComposable = createTextComposable(prefix, textStyle)
    val suffixComposable = createTextComposable(suffix, textStyle)
    val errorTextComposable: @Composable (() -> Unit)? = error?.let {
        {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
    val supportingTextComposable: @Composable (() -> Unit)? = supportingText?.let {
        {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }

    OutlinedTextField(
        modifier = modifier,
        value = valueState.value,
        onValueChange = { tfv ->
            valueState.value = tfv
            debounceJob.value?.cancel()
            if (debounceMs > 0) {
                debounceJob.value = coroutineScope.launch {
                    delay(debounceMs.milliseconds)
                    onValueChange(tfv.text)
                }
            } else {
                onValueChange(tfv.text)
            }
        },
        textStyle = textStyle,
        label = labelComposable,
        placeholder = placeholderComposable,
        isError = isError,
        supportingText = errorTextComposable.takeIf { isError } ?: supportingTextComposable,
        visualTransformation = visualTransformation,
        singleLine = singleLine,
        prefix = prefixComposable,
        suffix = suffixComposable,
        minLines = minLines,
        shape = RoundedCornerShape(10.dp),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        leadingIcon = leadingIconComposable,
        trailingIcon = trailingIconComposable,
        readOnly = readOnly,
        enabled = enabled,
        colors = OutlinedTextFieldDefaults.colors(
            errorBorderColor = MaterialTheme.colorScheme.error,
            focusedBorderColor = MaterialTheme.colorScheme.outline,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            errorContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
        )
    )
}

@Composable
private fun createTextComposable(
    text: String?,
    textStyle: TextStyle
): (@Composable (() -> Unit))? = text?.let {
    {
        Text(
            text = it,
            style = textStyle
        )
    }
}

@Composable
private fun createIconComposable(
    iconModel: IconModel?,
    enabled: Boolean = true,
    isTrailing: Boolean = false,
    onClear: () -> Unit = {}
): (@Composable (() -> Unit))? = iconModel?.iconResId?.let { iconResId ->
    {
        if (iconModel.onClick != null || (isTrailing && iconModel.isClearIcon)) {
            IconButton(
                onClick = {
                    if (isTrailing && iconModel.isClearIcon && enabled) {
                        onClear()
                    }
                    if (enabled) {
                        iconModel.onClick?.invoke()
                    }
                },
                enabled = enabled
            ) {
                Icon(
                    painter = painterResource(id = iconResId),
                    contentDescription = null
                )
            }
        } else {
            Icon(
                painter = painterResource(id = iconResId),
                contentDescription = null
            )
        }
    }
}
