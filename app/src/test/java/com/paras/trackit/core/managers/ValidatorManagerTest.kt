package com.paras.trackit.core.managers

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ValidatorManagerTest {

    private lateinit var validatorManager: ValidatorManager

    @Before
    fun setUp() {
        validatorManager = ValidatorManager()
    }

    @Test
    fun `shouldNotBlank returns true for non-blank text`() {
        assertTrue(validatorManager.shouldNotBlank("Hello"))
        assertTrue(validatorManager.shouldNotBlank("a"))
        assertTrue(validatorManager.shouldNotBlank("123"))
    }

    @Test
    fun `shouldNotBlank returns false for blank or empty text`() {
        assertFalse(validatorManager.shouldNotBlank(""))
        assertFalse(validatorManager.shouldNotBlank("   "))
        assertFalse(validatorManager.shouldNotBlank("\t"))
        assertFalse(validatorManager.shouldNotBlank("\n"))
    }

    @Test
    fun `isValid4Digit returns true for exactly 4 digits`() {
        assertTrue(validatorManager.isValid4Digit("1234"))
        assertTrue(validatorManager.isValid4Digit("0000"))
        assertTrue(validatorManager.isValid4Digit("9876"))
    }

    @Test
    fun `isValid4Digit returns false for invalid 4 digit inputs`() {
        assertFalse(validatorManager.isValid4Digit("123")) // Too short
        assertFalse(validatorManager.isValid4Digit("12345")) // Too long
        assertFalse(validatorManager.isValid4Digit("123a")) // Contains letter
        assertFalse(validatorManager.isValid4Digit(" 234")) // Contains space
        assertFalse(validatorManager.isValid4Digit("")) // Empty
    }

    @Test
    fun `isValid6Digit returns true for exactly 6 digits`() {
        assertTrue(validatorManager.isValid6Digit("123456"))
        assertTrue(validatorManager.isValid6Digit("000000"))
        assertTrue(validatorManager.isValid6Digit("987654"))
    }

    @Test
    fun `isValid6Digit returns false for invalid 6 digit inputs`() {
        assertFalse(validatorManager.isValid6Digit("12345")) // Too short
        assertFalse(validatorManager.isValid6Digit("1234567")) // Too long
        assertFalse(validatorManager.isValid6Digit("12345a")) // Contains letter
        assertFalse(validatorManager.isValid6Digit(" 23456")) // Contains space
        assertFalse(validatorManager.isValid6Digit("")) // Empty
    }
}
