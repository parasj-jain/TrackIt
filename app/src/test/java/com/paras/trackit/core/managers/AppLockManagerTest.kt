package com.paras.trackit.core.managers

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppLockManagerTest {

    private val userPreferencesManager: UserPreferencesManager = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private lateinit var appLockManager: AppLockManager
    private val activity: Activity = mockk(relaxed = true)

    @Before
    fun setUp() {
        mockkStatic(SystemClock::class)
        every { SystemClock.elapsedRealtime() } returns 100000L

        every { userPreferencesManager.userPreferences } returns MutableStateFlow(
            UserPreferences(isAppLockEnabled = true, autoLockDuration = "Immediately")
        )
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns true

        appLockManager = AppLockManager(userPreferencesManager, sharedPref)
    }

    @After
    fun tearDown() {
        unmockkStatic(SystemClock::class)
    }

    @Test
    fun `register registers activity lifecycle callbacks`() {
        val application: Application = mockk(relaxed = true)
        appLockManager.register(application)
        verify { application.registerActivityLifecycleCallbacks(appLockManager) }
    }

    @Test
    fun `onActivityStarted locks app when startedCount is 1 and autoLock condition is met`() {
        every { sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) } returns 1000L
        every { SystemClock.elapsedRealtime() } returns 100000L

        appLockManager.onActivityStarted(activity)

        assertTrue(appLockManager.isLocked.value)
    }

    @Test
    fun `onActivityStarted does not lock app when background timestamp is 0`() {
        every { sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) } returns 0L

        appLockManager.onActivityStarted(activity)

        assertFalse(appLockManager.isLocked.value)
    }

    @Test
    fun `onActivityStarted does not lock app when lock duration threshold is not reached`() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(
            UserPreferences(isAppLockEnabled = true, autoLockDuration = "After 15 minutes")
        )
        every {
            sharedPref.getLong(
                SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP,
                0L
            )
        } returns 100000L
        every { SystemClock.elapsedRealtime() } returns 200000L // 100 sec < 15 mins

        appLockManager.onActivityStarted(activity)

        assertFalse(appLockManager.isLocked.value)
    }

    @Test
    fun `onActivityStarted locks app when lock duration Never is false`() {
        every { userPreferencesManager.userPreferences } returns MutableStateFlow(
            UserPreferences(isAppLockEnabled = true, autoLockDuration = "Never")
        )
        every { sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) } returns 1000L

        appLockManager.onActivityStarted(activity)

        assertFalse(appLockManager.isLocked.value)
    }

    @Test
    fun `onActivityStarted tests various autoLockDuration thresholds`() {
        val durations = listOf("0", "1", "5", "15", "30", "5", "1")
        for (duration in durations) {
            every { userPreferencesManager.userPreferences } returns MutableStateFlow(
                UserPreferences(isAppLockEnabled = true, autoLockDuration = duration)
            )
            every {
                sharedPref.getLong(
                    SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP,
                    0L
                )
            } returns 1000L
            every { SystemClock.elapsedRealtime() } returns 100000000L // large time

            val manager = AppLockManager(userPreferencesManager, sharedPref)
            manager.onActivityStarted(activity)
            assertTrue(manager.isLocked.value)
        }
    }

    @Test
    fun `onActivityStarted does not lock if user not logged in or lock disabled`() {
        every {
            sharedPref.getBoolean(
                SharedPrefConstants.KEY_IS_USER_LOGGED_IN,
                false
            )
        } returns false

        appLockManager.onActivityStarted(activity)
        assertFalse(appLockManager.isLocked.value)
    }

    @Test
    fun `onActivityStopped saves timestamp when startedCount becomes 0`() {
        appLockManager.onActivityStarted(activity) // count = 1
        appLockManager.onActivityStopped(activity) // count = 0

        verify { sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 100000L) }
    }

    @Test
    fun `onActivityPaused saves timestamp if background timestamp is 0`() {
        every { sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) } returns 0L

        appLockManager.onActivityPaused(activity)

        verify { sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 100000L) }
    }

    @Test
    fun `onActivityPaused does not overwrite timestamp if background timestamp is non-zero`() {
        every { sharedPref.getLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) } returns 5000L

        appLockManager.onActivityPaused(activity)

        verify(exactly = 0) {
            sharedPref.putLong(
                SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP,
                100000L
            )
        }
    }

    @Test
    fun `onActivityResumed resets background timestamp to 0`() {
        appLockManager.onActivityResumed(activity)

        verify { sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) }
    }

    @Test
    fun `lifecycle no-op methods do not throw`() {
        appLockManager.onActivityCreated(activity, Bundle())
        appLockManager.onActivitySaveInstanceState(activity, Bundle())
        appLockManager.onActivityDestroyed(activity)
    }

    @Test
    fun `unlockApp resets background timestamp and sets isLocked to false`() {
        appLockManager.unlockApp()

        assertEquals(false, appLockManager.isLocked.value)
        verify { sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) }
    }
}
