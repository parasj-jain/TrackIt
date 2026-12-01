package com.paras.trackit.core.managers

import android.content.Context
import androidx.biometric.BiometricManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BiometricPromptManagerTest {

    private val context: Context = mockk(relaxed = true)
    private val biometricManager: BiometricManager = mockk(relaxed = true)
    private lateinit var manager: BiometricPromptManager

    @Before
    fun setUp() {
        mockkStatic(BiometricManager::class)
        every { BiometricManager.from(context) } returns biometricManager
        manager = BiometricPromptManager(context)
    }

    @After
    fun tearDown() {
        unmockkStatic(BiometricManager::class)
    }

    @Test
    fun `isDeviceLockAvailable returns true when canAuthenticate succeeds`() {
        every { biometricManager.canAuthenticate(any()) } returns BiometricManager.BIOMETRIC_SUCCESS
        assertTrue(manager.isDeviceLockAvailable())
    }

    @Test
    fun `isDeviceLockAvailable returns false when canAuthenticate fails`() {
        every { biometricManager.canAuthenticate(any()) } returns BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE
        assertFalse(manager.isDeviceLockAvailable())
    }
}
