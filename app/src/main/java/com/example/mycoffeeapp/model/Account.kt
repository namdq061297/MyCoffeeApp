package com.example.mycoffeeapp.model

import java.security.MessageDigest

// Account chỉ lưu trên máy, mật khẩu chỉ lưu dạng hash. Xem docs/adr/0002-accounts-are-local.md
data class Account(
    val name: String,
    val email: String,
    val salt: String,
    val passwordHash: String,
)

data class RegistrationForm(
    val name: String,
    val email: String,
    val password: String,
    val confirmPassword: String,
)

// null = trường đó hợp lệ
data class RegistrationErrors(
    val name: String? = null,
    val email: String? = null,
    val password: String? = null,
    val confirmPassword: String? = null,
) {
    val isValid: Boolean
        get() = name == null && email == null && password == null && confirmPassword == null
}

private const val MIN_PASSWORD_LENGTH = 6

// Dạng x@y.z, không có khoảng trắng
private val EMAIL_PATTERN = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

fun validateRegistration(form: RegistrationForm, accounts: List<Account>): RegistrationErrors {
    val email = normalizeEmail(form.email)
    return RegistrationErrors(
        name = if (form.name.isBlank()) "Please enter your name" else null,
        email = when {
            !EMAIL_PATTERN.matches(email) -> "Please enter a valid email"
            accounts.any { it.email == email } -> "This email is already registered"
            else -> null
        },
        password = if (form.password.length < MIN_PASSWORD_LENGTH) {
            "Password must be at least $MIN_PASSWORD_LENGTH characters"
        } else null,
        confirmPassword = if (form.confirmPassword != form.password) "Passwords do not match" else null,
    )
}

fun normalizeEmail(email: String): String = email.trim().lowercase()

fun createAccount(form: RegistrationForm, salt: String): Account = Account(
    name = form.name.trim(),
    email = normalizeEmail(form.email),
    salt = salt,
    passwordHash = hashPassword(form.password, salt),
)

// Email không tồn tại và sai mật khẩu đều trả về null, để không lộ email nào đã đăng ký
fun findAccountForLogin(accounts: List<Account>, email: String, password: String): Account? =
    accounts.find { it.email == normalizeEmail(email) }
        ?.takeIf { it.passwordHash == hashPassword(password, it.salt) }

fun hashPassword(password: String, salt: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest((salt + password).toByteArray(Charsets.UTF_8))
        .joinToString("") { "%02x".format(it) }
