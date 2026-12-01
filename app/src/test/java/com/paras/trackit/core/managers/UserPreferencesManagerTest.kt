package com.paras.trackit.core.managers

import com.paras.trackit.core.persistence.SharedPref
import com.paras.trackit.core.util.SharedPrefConstants
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class UserPreferencesManagerTest {

    private val sharedPref: SharedPref = mockk(relaxed = true)
    private lateinit var userPreferencesManager: UserPreferencesManager

    @Before
    fun setUp() {
        every { sharedPref.getString(any(), any()) } answers { secondArg() }
        userPreferencesManager = UserPreferencesManager(sharedPref)
    }

    @Test
    fun `initialization loads preferences correctly`() {
        val currentPreferences = userPreferencesManager.userPreferences.value
        assertEquals("INR", currentPreferences.currency)
        assertEquals("UTC", currentPreferences.timezone)
        assertEquals("en", currentPreferences.language)
        assertEquals("dd/MM/yyyy", currentPreferences.dateFormat)
    }

    @Test
    fun `initialization loads saved preferences correctly`() {
        // Given a different set of saved preferences
        every { sharedPref.getString(SharedPrefConstants.KEY_CURRENCY, any()) } returns "INR"
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_TIMEZONE,
                any()
            )
        } returns "Asia/Kolkata"
        every { sharedPref.getString(SharedPrefConstants.KEY_LANGUAGE, any()) } returns "hi"
        every {
            sharedPref.getString(
                SharedPrefConstants.KEY_DATE_FORMAT,
                any()
            )
        } returns "MM/dd/yyyy"

        // When manager is re-initialized
        val managerWithSavedPrefs = UserPreferencesManager(sharedPref)

        // Then the state flow contains the saved values
        val currentPreferences = managerWithSavedPrefs.userPreferences.value
        assertEquals("INR", currentPreferences.currency)
        assertEquals("Asia/Kolkata", currentPreferences.timezone)
        assertEquals("hi", currentPreferences.language)
        assertEquals("MM/dd/yyyy", currentPreferences.dateFormat)
    }

    @Test
    fun `updateCurrency updates shared preferences and state flow`() {
        userPreferencesManager.updateCurrency("EUR")

        verify { sharedPref.putString(SharedPrefConstants.KEY_CURRENCY, "EUR") }
        val currentPreferences = userPreferencesManager.userPreferences.value
        assertEquals("EUR", currentPreferences.currency)
    }

    @Test
    fun `updateTimezone updates shared preferences and state flow`() {
        userPreferencesManager.updateTimezone("EST")

        verify { sharedPref.putString(SharedPrefConstants.KEY_TIMEZONE, "EST") }
        val currentPreferences = userPreferencesManager.userPreferences.value
        assertEquals("EST", currentPreferences.timezone)
    }

    @Test
    fun `updateLanguage updates shared preferences and state flow`() {
        userPreferencesManager.updateLanguage("fr")

        verify { sharedPref.putString(SharedPrefConstants.KEY_LANGUAGE, "fr") }
        val currentPreferences = userPreferencesManager.userPreferences.value
        assertEquals("fr", currentPreferences.language)
    }

    @Test
    fun `updateDateFormat updates shared preferences and state flow`() {
        userPreferencesManager.updateDateFormat("yyyy-MM-dd")

        verify { sharedPref.putString(SharedPrefConstants.KEY_DATE_FORMAT, "yyyy-MM-dd") }
        val currentPreferences = userPreferencesManager.userPreferences.value
        assertEquals("yyyy-MM-dd", currentPreferences.dateFormat)
    }

    @Test
    fun `updateName updates shared preferences and state flow`() {
        userPreferencesManager.updateName("John Doe")
        verify { sharedPref.putString(SharedPrefConstants.KEY_NAME, "John Doe") }
        assertEquals("John Doe", userPreferencesManager.userPreferences.value.name)
    }

    @Test
    fun `updateProfilePic updates shared preferences and state flow`() {
        userPreferencesManager.updateProfilePic("http://pic.jpg")
        verify { sharedPref.putString(SharedPrefConstants.KEY_PROFILE_PIC, "http://pic.jpg") }
        assertEquals("http://pic.jpg", userPreferencesManager.userPreferences.value.profilePic)
    }

    @Test
    fun `updateEmail updates shared preferences and state flow`() {
        userPreferencesManager.updateEmail("john@example.com")
        verify { sharedPref.putString(SharedPrefConstants.KEY_EMAIL, "john@example.com") }
        assertEquals("john@example.com", userPreferencesManager.userPreferences.value.email)
    }

    @Test
    fun `updateEmailVerified updates shared preferences and state flow`() {
        userPreferencesManager.updateEmailVerified(true)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_EMAIL_VERIFIED, true) }
        assertEquals(true, userPreferencesManager.userPreferences.value.emailVerified)
    }

    @Test
    fun `updateTransactionType updates shared preferences and state flow`() {
        userPreferencesManager.updateTransactionType("Income")
        verify { sharedPref.putString(SharedPrefConstants.KEY_TRANSACTION_TYPE, "Income") }
        assertEquals("Income", userPreferencesManager.userPreferences.value.transactionType)
    }

    @Test
    fun `updateCategoryId updates shared preferences and state flow`() {
        userPreferencesManager.updateCategoryId("cat123")
        verify { sharedPref.putString(SharedPrefConstants.KEY_CATEGORY_ID, "cat123") }
        assertEquals("cat123", userPreferencesManager.userPreferences.value.categoryId)
    }

    @Test
    fun `updatePaymentMethodId updates shared preferences and state flow`() {
        userPreferencesManager.updatePaymentMethodId("pm123")
        verify { sharedPref.putString(SharedPrefConstants.KEY_PAYMENT_METHOD_ID, "pm123") }
        assertEquals("pm123", userPreferencesManager.userPreferences.value.paymentMethodId)
    }

    @Test
    fun `updateStartDestination updates shared preferences and state flow`() {
        userPreferencesManager.updateStartDestination("Dashboard")
        verify { sharedPref.putString(SharedPrefConstants.KEY_START_DESTINATION, "Dashboard") }
        assertEquals("Dashboard", userPreferencesManager.userPreferences.value.startDestination)
    }

    @Test
    fun `updateAppLockEnabled updates shared preferences and resets background timestamp when false`() {
        userPreferencesManager.updateAppLockEnabled(false)
        verify { sharedPref.putBoolean(SharedPrefConstants.KEY_IS_APP_LOCK_ENABLED, false) }
        verify { sharedPref.putLong(SharedPrefConstants.KEY_BACKGROUND_TIMESTAMP, 0L) }
        assertEquals(false, userPreferencesManager.userPreferences.value.isAppLockEnabled)
    }

    @Test
    fun `updateAutoLockDuration updates shared preferences and state flow`() {
        userPreferencesManager.updateAutoLockDuration("30s")
        verify { sharedPref.putString(SharedPrefConstants.KEY_AUTO_LOCK_DURATION, "30s") }
        assertEquals("30s", userPreferencesManager.userPreferences.value.autoLockDuration)
    }

    @Test
    fun `clearPreferences removes all saved keys and resets state`() {
        userPreferencesManager.clearPreferences()
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_NAME) }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_EMAIL) }
        verify { sharedPref.removeKey(SharedPrefConstants.KEY_ACCESS_TOKEN) }
        assertEquals(UserPreferences(), userPreferencesManager.userPreferences.value)
    }
}
