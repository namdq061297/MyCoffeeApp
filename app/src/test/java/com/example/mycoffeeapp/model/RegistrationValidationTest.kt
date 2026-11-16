package com.example.mycoffeeapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistrationValidationTest {

    private val validForm = RegistrationForm(
        name = "An",
        email = "an@example.com",
        password = "secret1",
        confirmPassword = "secret1",
    )

    @Test
    fun `a valid form has no errors`() {
        val errors = validateRegistration(validForm, accounts = emptyList())

        assertEquals(RegistrationErrors(), errors)
        assertTrue(errors.isValid)
    }

    @Test
    fun `a blank name is rejected`() {
        val errors = validateRegistration(validForm.copy(name = "   "), accounts = emptyList())

        assertEquals(RegistrationErrors(name = "Please enter your name"), errors)
        assertFalse(errors.isValid)
    }

    @Test
    fun `emails not shaped like x@y_z are rejected`() {
        listOf("", "an", "an@", "@example.com", "an@example", "an @example.com").forEach { email ->
            assertEquals(
                "email '$email'",
                RegistrationErrors(email = "Please enter a valid email"),
                validateRegistration(validForm.copy(email = email), accounts = emptyList()),
            )
        }
    }

    @Test
    fun `an email already registered is rejected, ignoring case and spaces`() {
        val existing = createAccount(validForm, salt = "salt")

        assertEquals(
            RegistrationErrors(email = "This email is already registered"),
            validateRegistration(validForm.copy(email = " AN@Example.com "), accounts = listOf(existing)),
        )
    }

    @Test
    fun `a password shorter than 6 characters is rejected, 6 is accepted`() {
        assertEquals(
            RegistrationErrors(password = "Password must be at least 6 characters"),
            validateRegistration(validForm.copy(password = "12345", confirmPassword = "12345"), accounts = emptyList()),
        )
        assertTrue(
            validateRegistration(validForm.copy(password = "123456", confirmPassword = "123456"), accounts = emptyList())
                .isValid,
        )
    }

    @Test
    fun `a confirm password that does not match is rejected`() {
        assertEquals(
            RegistrationErrors(confirmPassword = "Passwords do not match"),
            validateRegistration(validForm.copy(confirmPassword = "secret2"), accounts = emptyList()),
        )
    }
}
