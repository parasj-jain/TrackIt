package com.paras.trackit.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.paras.trackit.R
import com.paras.trackit.core.ui.components.generic.ExpenseBottomSheet
import com.paras.trackit.core.ui.components.generic.ExpenseButton
import com.paras.trackit.core.ui.components.generic.ExpenseButtonType
import com.paras.trackit.core.ui.components.generic.ExpenseTextField
import com.paras.trackit.presentation.budget.create.InputFieldState

@Composable
fun CreateOrUpdateTagBottomSheet(
    isEdit: Boolean = false,
    showBottomSheet: Boolean,
    tag: InputFieldState<String>,
    onTagChange: (String) -> Unit,
    onCreateTag: () -> Unit,
    onDismiss: () -> Unit
) {
    ExpenseBottomSheet(
        showBottomSheet = showBottomSheet,
        onDismiss = onDismiss
    ) {
        CreateOrUpdateTagBottomSheetContent(
            isEdit,
            tag = tag,
            onTagChange = onTagChange,
            onCreateTag = onCreateTag,
            onCancel = onDismiss
        )
    }
}

@Composable
fun CreateOrUpdateTagBottomSheetContent(
    isEdit: Boolean,
    tag: InputFieldState<String>,
    onTagChange: (String) -> Unit,
    onCreateTag: () -> Unit,
    onCancel: () -> Unit
) {
    var tagText by remember { mutableStateOf(tag.text) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.ime.union(WindowInsets.navigationBars))
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_tag),
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = stringResource(R.string.create_new_tag.takeIf { isEdit.not() }
                    ?: R.string.edit_tag),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        ExpenseTextField(
            modifier = Modifier.fillMaxWidth(),
            value = tagText,
            onValueChange = {
                tagText = it
                onTagChange(it)
            },
            placeholder = stringResource(R.string.enter_tag_name_placeholder),
            isError = tag.errorMessage != null,
            error = tag.errorMessage?.formattedValue?.takeIf { it.isNotEmpty() }
                ?: tag.errorMessage?.value?.takeIf { it > 0 }?.let { stringResource(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
        ) {
            ExpenseButton(
                buttonText = stringResource(R.string.cancel),
                buttonType = ExpenseButtonType.Text,
                onClick = onCancel
            )
            ExpenseButton(
                buttonText = stringResource(R.string.create.takeIf { isEdit.not() }
                    ?: R.string.edit),
                buttonType = ExpenseButtonType.Default,
                onClick = onCreateTag
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
private fun CreateOrUpdateTagBottomSheetContentPreview() {
    CreateOrUpdateTagBottomSheetContent(
        isEdit = false,
        tag = InputFieldState(),
        onTagChange = {},
        onCreateTag = {},
        onCancel = {}
    )
}
