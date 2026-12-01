package com.paras.trackit.core.network.connectivity

sealed class NetworkState {
    data class Available(val isMetered: Boolean = false) : NetworkState()
    object Unavailable : NetworkState()
    object Losing : NetworkState()
    object Lost : NetworkState()
}
