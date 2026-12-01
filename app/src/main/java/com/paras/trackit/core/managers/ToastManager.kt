package com.paras.trackit.core.managers

import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.paras.trackit.core.ui.components.ToastCompose
import com.paras.trackit.core.ui.components.ToastDuration
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField

data class ToastState(
    val message: FormattedField<Int?>? = null,
    val type: ToastType = ToastType.Success,
    val duration: ToastDuration = ToastDuration.Short,
    val isVisible: Boolean = false
)

object ToastManager {
    var toastState by mutableStateOf(ToastState())
        private set

    private val mainHandler = Handler(Looper.getMainLooper())

    fun showToast(
        message: FormattedField<Int?>,
        type: ToastType = ToastType.Success,
        duration: ToastDuration = ToastDuration.Short
    ) {
        if (message.formattedValue.isNotEmpty() || message.value != null) {
            val runnable = Runnable {
                toastState = ToastState(
                    message = message,
                    type = type,
                    duration = duration,
                    isVisible = true
                )
            }
            if (Looper.myLooper() == Looper.getMainLooper()) {
                runnable.run()
            } else {
                mainHandler.post(runnable)
            }
        }
    }

    fun show(
        message: FormattedField<Int?>,
        type: ToastType = ToastType.Success,
        duration: ToastDuration = ToastDuration.Short
    ) {
        showToast(message, type, duration)
    }

    fun dismiss() {
        val runnable = Runnable {
            toastState = toastState.copy(isVisible = false)
        }
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run()
        } else {
            mainHandler.post(runnable)
        }
    }
}

@Composable
fun ToastHost(
    modifier: Modifier = Modifier
) {
    val state = ToastManager.toastState
    if (state.isVisible
        && (state.message?.formattedValue?.isNotEmpty() == true
                || state.message?.value != null)
    ) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(16.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            ToastCompose(
                message = state.message,
                duration = state.duration,
                type = state.type,
                onDismiss = { ToastManager.dismiss() }
            )
        }
    }
}
