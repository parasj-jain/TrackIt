package com.paras.trackit.core.persistence

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SharedPrefImplTest {

    private lateinit var sharedPref: SharedPref

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        sharedPref = SharedPrefImpl.getInstance(context, "test_expenses")
    }

    @Test
    fun testStringStorage() {
        sharedPref.putString("key_string", "test_value")
        assertEquals("test_value", sharedPref.getString("key_string"))

        sharedPref.removeKey("key_string")
        assertNull(sharedPref.getString("key_string"))
    }

    @Test
    fun testBooleanStorage() {
        sharedPref.putBoolean("key_bool", true)
        assertTrue(sharedPref.getBoolean("key_bool"))

        sharedPref.putBoolean("key_bool", false)
        assertFalse(sharedPref.getBoolean("key_bool"))
    }

    @Test
    fun testIntAndLongStorage() {
        sharedPref.putInt("key_int", 42)
        assertEquals(42, sharedPref.getInt("key_int"))

        sharedPref.putLong("key_long", 123456789L)
        assertEquals(123456789L, sharedPref.getLong("key_long"))
    }
}
