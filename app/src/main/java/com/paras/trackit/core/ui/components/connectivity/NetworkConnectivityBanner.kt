package com.paras.trackit.core.ui.components.connectivity

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.paras.trackit.R
import com.paras.trackit.core.network.connectivity.NetworkState
import com.paras.trackit.core.ui.theme.success
import kotlinx.coroutines.delay
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun NetworkConnectivityBanner(
    networkState: NetworkState,
    modifier: Modifier = Modifier
) {
    var wasOffline by remember { mutableStateOf(false) }
    var showRestoredBanner by remember { mutableStateOf(false) }

    LaunchedEffect(networkState) {
        when (networkState) {
            is NetworkState.Lost, is NetworkState.Unavailable, is NetworkState.Losing -> {
                wasOffline = true
                showRestoredBanner = false
            }

            is NetworkState.Available -> {
                if (wasOffline) {
                    showRestoredBanner = true
                    delay(3000.toDuration(DurationUnit.MILLISECONDS))
                    showRestoredBanner = false
                    wasOffline = false
                }
            }
        }
    }

    val isOffline = (networkState is NetworkState.Lost ||
            networkState is NetworkState.Unavailable ||
            networkState is NetworkState.Losing)

    val isVisible = isOffline || showRestoredBanner

    AnimatedVisibility(
        visible = isVisible,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        val (bgColor, contentColor, iconRes, messageRes) = if (isOffline) {
            val isLosing = networkState is NetworkState.Losing
            val color = if (isLosing) Color(0xFFFF9800) else MaterialTheme.colorScheme.error
            val textRes =
                if (isLosing) R.string.net_connection_unstable else R.string.net_no_internet
            Quadruple(
                color,
                MaterialTheme.colorScheme.onError,
                R.drawable.ic_error,
                textRes
            )
        } else {
            Quadruple(
                MaterialTheme.colorScheme.success,
                MaterialTheme.colorScheme.onPrimary,
                R.drawable.ic_sync,
                R.string.net_back_online
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgColor)
                .padding(vertical = 8.dp, horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stringResource(messageRes),
                color = contentColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)
