package com.paras.trackit.core.ui.components.generic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.trackit.core.models.IconModel

sealed interface ExpenseButtonType {
    object Default : ExpenseButtonType
    object Outlined : ExpenseButtonType
    object Text : ExpenseButtonType
}

@Composable
fun ExpenseButton(
    modifier: Modifier = Modifier,
    buttonText: String,
    buttonType: ExpenseButtonType,
    onClick: () -> Unit,
    buttonIcon: IconModel? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    when (buttonType) {
        is ExpenseButtonType.Default -> DefaultButton(
            modifier = modifier,
            buttonText = buttonText,
            buttonIcon = buttonIcon,
            isLoading = isLoading,
            enabled = enabled,
            onClick = onClick
        )
        is ExpenseButtonType.Outlined -> OutlinedExpenseButton(
            modifier = modifier,
            buttonText = buttonText,
            buttonIcon = buttonIcon,
            isLoading = isLoading,
            enabled = enabled,
            onClick = onClick
        )
        is ExpenseButtonType.Text -> TextButton(
            modifier = modifier,
            buttonText = buttonText,
            buttonIcon = buttonIcon,
            isLoading = isLoading,
            enabled = enabled,
            onClick = onClick
        )
    }
}

@Composable
private fun DefaultButton(
    modifier: Modifier = Modifier,
    buttonText: String,
    buttonIcon: IconModel? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Button(
        modifier = modifier,
        onClick = {
            if (isLoading.not())
                onClick()
        },
        enabled = enabled,
        contentPadding = if (isLoading || buttonIcon != null)
            ButtonDefaults.ButtonWithIconContentPadding else ButtonDefaults.ContentPadding
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            }
            buttonIcon?.iconResId?.let {
                Icon(
                    painter = painterResource(id = it),
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            } ?: buttonIcon?.imageVector?.let {
                Icon(
                    imageVector = it,
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            }
            Text(
                text = buttonText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun OutlinedExpenseButton(
    modifier: Modifier = Modifier,
    buttonText: String,
    buttonIcon: IconModel? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = modifier,
        onClick = {
            if (isLoading.not())
                onClick()
        },
        enabled = enabled,
        contentPadding = if (isLoading || buttonIcon != null)
            ButtonDefaults.ButtonWithIconContentPadding else ButtonDefaults.ContentPadding,
        border = BorderStroke(1.dp, Color(0xFF69AEA9).takeIf { enabled } ?: Color(0xFFB0B0B0))
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            }
            buttonIcon?.iconResId?.let {
                Icon(
                    painter = painterResource(id = it),
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            } ?: buttonIcon?.imageVector?.let {
                Icon(
                    imageVector = it,
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            }
            Text(
                text = buttonText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TextButton(
    modifier: Modifier = Modifier,
    buttonText: String,
    buttonIcon: IconModel? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    TextButton(
        modifier = modifier,
        onClick = {
            if (isLoading.not())
                onClick()
        },
        enabled = enabled,
        contentPadding = if (isLoading || buttonIcon != null)
            ButtonDefaults.TextButtonWithIconContentPadding else ButtonDefaults.TextButtonContentPadding
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(ButtonDefaults.IconSize),
                    strokeWidth = 2.dp,
                    color = LocalContentColor.current
                )
            }
            buttonIcon?.iconResId?.let {
                Icon(
                    painter = painterResource(id = it),
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            } ?: buttonIcon?.imageVector?.let {
                Icon(
                    imageVector = it,
                    contentDescription = buttonIcon.contentDescription,
                    modifier = Modifier.size(ButtonDefaults.IconSize)
                )
            }
            Text(
                text = buttonText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
@Preview
private fun ExpenseDefaultButtonPreview() {
    ExpenseButton(modifier = Modifier, "Get Started", ExpenseButtonType.Default, {})
}

@Composable
@Preview
private fun ExpenseOutlinedButtonPreview() {
    ExpenseButton(modifier = Modifier, "Get Started", ExpenseButtonType.Outlined, {})
}

@Composable
@Preview
private fun ExpenseTextButtonPreview() {
    ExpenseButton(modifier = Modifier, "Get Started", ExpenseButtonType.Text, {})
}