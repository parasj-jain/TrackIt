package com.paras.trackit.core.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import io.mockk.clearMocks
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CrashlyticsTreeTest {

    private val crashlytics: FirebaseCrashlytics = mockk(relaxed = true)
    private lateinit var tree: CrashlyticsTree

    @Before
    fun setUp() {
        clearMocks(crashlytics)
        tree = CrashlyticsTree(crashlytics)
    }

    @Test
    fun `isLoggable returns false for VERBOSE and DEBUG priorities`() {
        assertFalse(tree.isLoggable("Tag", Log.VERBOSE))
        assertFalse(tree.isLoggable("Tag", Log.DEBUG))
    }

    @Test
    fun `isLoggable returns true for INFO, WARN, ERROR, and ASSERT priorities`() {
        assertTrue(tree.isLoggable("Tag", Log.INFO))
        assertTrue(tree.isLoggable("Tag", Log.WARN))
        assertTrue(tree.isLoggable("Tag", Log.ERROR))
        assertTrue(tree.isLoggable("Tag", Log.ASSERT))
    }

    @Test
    fun `log INFO level records log breadcrumb without exception`() {
        tree.log(priority = Log.INFO, tag = "TestTag", message = "Info message", t = null)

        verify(exactly = 1) { crashlytics.log("[TestTag] Info message") }
        verify(exactly = 0) { crashlytics.recordException(any()) }
    }

    @Test
    fun `log WARN level without throwable records log breadcrumb without exception`() {
        tree.log(priority = Log.WARN, tag = "TestTag", message = "Warning message", t = null)

        verify(exactly = 1) { crashlytics.log("[TestTag] Warning message") }
        verify(exactly = 0) { crashlytics.recordException(any()) }
    }

    @Test
    fun `log WARN level with throwable records log breadcrumb and non-fatal exception`() {
        val throwable = RuntimeException("Warn exception")
        tree.log(
            priority = Log.WARN,
            tag = "TestTag",
            message = "Warning with throwable",
            t = throwable
        )

        verify(exactly = 1) { crashlytics.log("[TestTag] Warning with throwable") }
        verify(exactly = 1) { crashlytics.recordException(throwable) }
    }

    @Test
    fun `log ERROR level without throwable records log breadcrumb and non-fatal exception`() {
        val slot = slot<Throwable>()
        tree.log(
            priority = Log.ERROR,
            tag = "TestTag",
            message = "Error message without throwable",
            t = null
        )

        verify(exactly = 1) { crashlytics.log("[TestTag] Error message without throwable") }
        verify(exactly = 1) { crashlytics.recordException(capture(slot)) }
        assertTrue(slot.captured is Exception)
        assertTrue(slot.captured.message?.contains("[TestTag] Error message without throwable") == true)
    }

    @Test
    fun `log ERROR level with throwable records log breadcrumb and non-fatal exception`() {
        val throwable = IllegalStateException("Error throwable")
        tree.log(
            priority = Log.ERROR,
            tag = "TestTag",
            message = "Error message with throwable",
            t = throwable
        )

        verify(exactly = 1) { crashlytics.log("[TestTag] Error message with throwable") }
        verify(exactly = 1) { crashlytics.recordException(throwable) }
    }

    @Test
    fun `log formats message correctly when tag is null`() {
        val tag: String? = null
        val throwable: Throwable? = null
        tree.log(priority = Log.INFO, tag = tag, message = "No tag message", t = throwable)

        verify(exactly = 1) { crashlytics.log("No tag message") }
    }
}
