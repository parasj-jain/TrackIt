package com.paras.trackit.core.analytics

import android.content.Context
import android.net.ConnectivityManager
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

class FirebaseAnalyticsTrackerTest {

    private val context: Context = mockk(relaxed = true)
    private val firebaseAnalytics: FirebaseAnalytics = mockk(relaxed = true)
    private val sharedPref: SharedPref = mockk(relaxed = true)
    private val connectivityManager: ConnectivityManager = mockk(relaxed = true)
    private val mockBundle: Bundle = mockk(relaxed = true)

    private lateinit var tracker: FirebaseAnalyticsTracker
    private val bundleMap = mutableMapOf<String, Any?>()

    @Before
    fun setUp() {
        bundleMap.clear()

        every { mockBundle.putString(any(), any()) } answers {
            bundleMap[firstArg<String>()] = secondArg<String?>()
        }
        every { mockBundle.putBoolean(any(), any()) } answers {
            bundleMap[firstArg<String>()] = secondArg<Boolean>()
        }

        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
        tracker = FirebaseAnalyticsTracker(
            context = context,
            firebaseAnalytics = firebaseAnalytics,
            sharedPref = sharedPref
        ).apply {
            bundleProvider = { mockBundle }
        }
    }

    @Test
    fun `logScreenView logs event with correct parameters and common metadata when authenticated`() {
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                any()
            )
        } returns "valid_token"

        val eventSlot = slot<String>()
        val bundleSlot = slot<Bundle>()
        every { firebaseAnalytics.logEvent(capture(eventSlot), capture(bundleSlot)) } returns Unit

        tracker.logScreenView(screenName = "dashboard_screen", screenClass = "DashboardScreen")

        verify { firebaseAnalytics.logEvent(any(), any()) }
        assertEquals(FirebaseAnalytics.Event.SCREEN_VIEW, eventSlot.captured)

        assertNotNull(bundleSlot.captured)
        assertEquals("dashboard_screen", bundleMap[FirebaseAnalytics.Param.SCREEN_NAME])
        assertEquals("DashboardScreen", bundleMap[FirebaseAnalytics.Param.SCREEN_CLASS])
        assertEquals("dashboard_screen", bundleMap[AnalyticsParams.SCREEN_NAME])
        assertEquals("DashboardScreen", bundleMap[AnalyticsParams.SCREEN_CLASS])
        assertEquals("authenticated", bundleMap[AnalyticsParams.USER_STATUS])
        assertEquals("mobile", bundleMap[AnalyticsParams.DEVICE_TYPE])
    }

    @Test
    fun `logScreenView logs unauthenticated status when access token is empty`() {
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                any()
            )
        } returns ""

        val bundleSlot = slot<Bundle>()
        every { firebaseAnalytics.logEvent(any(), capture(bundleSlot)) } returns Unit

        tracker.logScreenView(screenName = "login_screen", screenClass = "LoginScreen")

        assertEquals("unauthenticated", bundleMap[AnalyticsParams.USER_STATUS])
    }

    @Test
    fun `logScreenClicked logs custom event with action and component metadata`() {
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_ACCESS_TOKEN,
                any()
            )
        } returns "valid_token"

        val eventSlot = slot<String>()
        val bundleSlot = slot<Bundle>()
        every { firebaseAnalytics.logEvent(capture(eventSlot), capture(bundleSlot)) } returns Unit

        tracker.logScreenClicked(
            screenName = "home_screen",
            action = "add_expense_clicked",
            componentType = AnalyticsComponentType.BUTTON,
            componentName = "add_expense_button"
        )

        verify { firebaseAnalytics.logEvent(any(), any()) }
        assertEquals(AnalyticsEvents.SCREEN_CLICKED, eventSlot.captured)

        assertEquals("home_screen", bundleMap[AnalyticsParams.SCREEN_NAME])
        assertEquals("add_expense_clicked", bundleMap[AnalyticsParams.ACTION])
        assertEquals("button", bundleMap[AnalyticsParams.COMPONENT_TYPE])
        assertEquals("add_expense_button", bundleMap[AnalyticsParams.COMPONENT_NAME])
    }

    @Test
    fun `logScreenView does not crash when FirebaseAnalytics throws an exception`() {
        every { firebaseAnalytics.logEvent(any(), any()) } throws RuntimeException("Firebase error")

        // Should be caught silently inside logScreenView without throwing
        tracker.logScreenView(screenName = "test_screen", screenClass = "TestScreen")
    }

    @Test
    fun `logScreenClicked does not crash when FirebaseAnalytics throws an exception`() {
        every { firebaseAnalytics.logEvent(any(), any()) } throws RuntimeException("Firebase error")

        // Should be caught silently inside logScreenClicked without throwing
        tracker.logScreenClicked(
            screenName = "test_screen",
            action = "test_action"
        )
    }
}
