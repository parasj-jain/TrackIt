package com.paras.trackit.core.network.connectivity

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NetworkConnectivityObserverTest {

    private val context: Context = mockk(relaxed = true)
    private val connectivityManager: ConnectivityManager = mockk(relaxed = true)

    private lateinit var observer: NetworkConnectivityObserverImpl

    @Before
    fun setUp() {
        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
        observer = NetworkConnectivityObserverImpl(context)
    }

    @Test
    fun `isConnected returns false when activeNetwork is null`() {
        every { connectivityManager.activeNetwork } returns null
        assertFalse(observer.isConnected)
    }

    @Test
    fun `isConnected returns false when capabilities is null`() {
        val network: Network = mockk()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns null
        assertFalse(observer.isConnected)
    }

    @Test
    fun `isConnected returns true when internet and validated capabilities exist`() {
        val network: Network = mockk()
        val capabilities: NetworkCapabilities = mockk()

        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns capabilities
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns true

        assertTrue(observer.isConnected)
    }

    @Test
    fun `NetworkState sealed class variants test`() {
        val available = NetworkState.Available(isMetered = true)
        assertTrue(available.isMetered)
        assertEquals(NetworkState.Unavailable, NetworkState.Unavailable)
        assertEquals(NetworkState.Losing, NetworkState.Losing)
        assertEquals(NetworkState.Lost, NetworkState.Lost)
    }
}
