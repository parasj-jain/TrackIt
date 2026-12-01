package com.paras.trackit.domain.core

import com.paras.trackit.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class ValidatorUseCaseTest {

    private lateinit var validatorUseCase: ValidatorUseCase

    @Before
    fun setUp() {
        validatorUseCase = ValidatorUseCase()
    }

    @Test
    fun `validateName returns error when empty or blank`() {
        val result = validatorUseCase.validateName("")
        assertEquals(R.string.error_name_cannot_empty, result?.value)
    }

    @Test
    fun `validateName returns error when name is too short`() {
        val result = validatorUseCase.validateName("a")
        assertEquals(R.string.error_name_short, result?.value)
    }

    @Test
    fun `validateName returns error when name is too long`() {
        val longName = "a".repeat(101)
        val result = validatorUseCase.validateName(longName)
        assertEquals(R.string.error_name_long, result?.value)
    }

    @Test
    fun `validateName returns null for valid name`() {
        val result = validatorUseCase.validateName("Paras Jain")
        assertNull(result)
    }

    @Test
    fun `validateEmail returns error when empty or blank`() {
        val result = validatorUseCase.validateEmail("")
        assertEquals(R.string.error_email_cannot_empty, result?.value)
    }

    @Test
    fun `validateEmail returns error for invalid email string`() {
        val result = validatorUseCase.validateEmail("invalid-email")
        assertEquals(R.string.error_email_invalid, result?.value)
    }

    @Test
    fun `validateEmail returns null for valid email`() {
        val result = validatorUseCase.validateEmail("paras@example.com")
        assertNull(result)
    }

    @Test
    fun `validatePassword returns error when empty or blank`() {
        val result = validatorUseCase.validatePassword("")
        assertEquals(R.string.error_password_cannot_empty, result?.value)
    }

    @Test
    fun `validatePassword returns error when password is too short`() {
        val result = validatorUseCase.validatePassword("12345")
        assertEquals(R.string.error_password_short, result?.value)
    }

    @Test
    fun `validatePassword returns error when password is too long`() {
        val longPass = "p".repeat(129)
        val result = validatorUseCase.validatePassword(longPass)
        assertEquals(R.string.error_password_long, result?.value)
    }

    @Test
    fun `validatePassword returns null for valid password`() {
        val result = validatorUseCase.validatePassword("password123")
        assertNull(result)
    }

    @Test
    fun `validateConfirmPassword returns error when empty`() {
        val result = validatorUseCase.validateConfirmPassword("password123", "")
        assertEquals(R.string.error_confirm_password_cannot_empty, result?.value)
    }

    @Test
    fun `validateConfirmPassword returns error when password does not match`() {
        val result = validatorUseCase.validateConfirmPassword("password123", "password456")
        assertEquals(R.string.error_confirm_password_cannot_match, result?.value)
    }

    @Test
    fun `validateConfirmPassword returns null when passwords match`() {
        val result = validatorUseCase.validateConfirmPassword("password123", "password123")
        assertNull(result)
    }
}
