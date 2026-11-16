package com.example.mycoffeeapp.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AccountTest {

    @Test
    fun `hashPassword is SHA-256 of salt followed by password, as lowercase hex`() {
        // NIST test vector: SHA-256("abc")
        assertEquals(
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            hashPassword(password = "bc", salt = "a"),
        )
    }

    @Test
    fun `different salts give different hashes for the same password`() {
        assertNotEquals(
            hashPassword(password = "secret1", salt = "salt-a"),
            hashPassword(password = "secret1", salt = "salt-b"),
        )
    }

    @Test
    fun `createAccount normalizes the email and stores only the password hash`() {
        val form = RegistrationForm(
            name = "  An Nguyen ",
            email = "  An@Example.COM ",
            password = "bc",
            confirmPassword = "bc",
        )

        val account = createAccount(form, salt = "a")

        assertEquals(
            Account(
                name = "An Nguyen",
                email = "an@example.com",
                salt = "a",
                passwordHash = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
            ),
            account,
        )
    }

    private val an = createAccount(
        RegistrationForm(name = "An", email = "an@example.com", password = "secret1", confirmPassword = "secret1"),
        salt = "salt-an",
    )
    private val binh = createAccount(
        RegistrationForm(name = "Binh", email = "binh@example.com", password = "secret2", confirmPassword = "secret2"),
        salt = "salt-binh",
    )

    @Test
    fun `login finds the account for the right email and password, ignoring email case and spaces`() {
        assertEquals(an, findAccountForLogin(listOf(an, binh), email = " AN@example.com ", password = "secret1"))
    }

    @Test
    fun `login fails the same way for a wrong password and an unknown email`() {
        assertNull(findAccountForLogin(listOf(an, binh), email = "an@example.com", password = "secret2"))
        assertNull(findAccountForLogin(listOf(an, binh), email = "chi@example.com", password = "secret1"))
    }
}
