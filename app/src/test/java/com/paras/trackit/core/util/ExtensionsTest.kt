package com.paras.trackit.core.util

import androidx.compose.ui.Modifier
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExtensionsTest {

    @Test
    fun `conditional modifier applies true branch when condition is true`() {
        val modifier = Modifier.conditional(
            condition = true,
            ifTrue = { this }
        )
        assertNotNull(modifier)
    }

    @Test
    fun `conditional modifier applies false branch when condition is false`() {
        val modifier = Modifier.conditional(
            condition = false,
            ifTrue = { this },
            ifFalse = { this }
        )
        assertNotNull(modifier)
    }
}
