package com.paras.trackit.core.managers

import android.os.Handler
import android.os.Looper
import com.paras.trackit.core.ui.components.ToastDuration
import com.paras.trackit.core.ui.components.ToastType
import com.paras.trackit.core.util.FormattedField
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ToastManagerTest {

    @Before
    fun setUp() {
        mockkStatic(Looper::class)
        val mockLooper = mockk<Looper>()
        every { Looper.getMainLooper() } returns mockLooper
        every { Looper.myLooper() } returns mockLooper

        mockkConstructor(Handler::class)
        every { anyConstructed<Handler>().post(any()) } answers {
            firstArg<Runnable>().run()
            true
        }

        // Ensure starting with clean state
        ToastManager.dismiss()
    }

    @After
    fun tearDown() {
        unmockkAll()
    }

    @Test
    fun `showToast updates state when message is not empty`() {
        val message = FormattedField<Int?>("Test Message", null)
        ToastManager.showToast(message, ToastType.Error, ToastDuration.LongDuration)

        val state = ToastManager.toastState
        assertEquals("Test Message", state.message?.formattedValue)
        assertEquals(ToastType.Error, state.type)
        assertEquals(ToastDuration.LongDuration, state.duration)
        assertTrue(state.isVisible)
    }

    @Test
    fun `showToast does not update state when message is empty and value is null`() {
        val message = FormattedField<Int?>("", null)
        ToastManager.showToast(message, ToastType.Error, ToastDuration.LongDuration)

        val state = ToastManager.toastState
        assertFalse(state.isVisible)
    }

    @Test
    fun `showToast updates state when value is not null even if formattedValue is empty`() {
        val message = FormattedField<Int?>("", 123)
        ToastManager.showToast(message, ToastType.Warning, ToastDuration.Short)

        val state = ToastManager.toastState
        assertEquals("", state.message?.formattedValue)
        assertEquals(123, state.message?.value)
        assertEquals(ToastType.Warning, state.type)
        assertEquals(ToastDuration.Short, state.duration)
        assertTrue(state.isVisible)
    }

    @Test
    fun `show delegates to showToast`() {
        val message = FormattedField<Int?>("Test Show", null)
        ToastManager.show(message, ToastType.Success, ToastDuration.Short)

        val state = ToastManager.toastState
        assertEquals("Test Show", state.message?.formattedValue)
        assertEquals(ToastType.Success, state.type)
        assertEquals(ToastDuration.Short, state.duration)
        assertTrue(state.isVisible)
    }

    @Test
    fun `dismiss sets isVisible to false`() {
        val message = FormattedField<Int?>("To be dismissed", null)
        ToastManager.showToast(message)
        assertTrue(ToastManager.toastState.isVisible)

        ToastManager.dismiss()
        assertFalse(ToastManager.toastState.isVisible)
    }

    @Test
    fun `handler posts when not on main thread`() {
        every { Looper.myLooper() } returns null

        val message = FormattedField<Int?>("Background Toast", null)
        ToastManager.showToast(message)

        assertTrue(ToastManager.toastState.isVisible)
        assertEquals("Background Toast", ToastManager.toastState.message?.formattedValue)
    }
}
