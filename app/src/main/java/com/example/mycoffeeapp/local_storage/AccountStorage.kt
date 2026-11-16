package com.example.mycoffeeapp.local_storage

import com.example.mycoffeeapp.data.local.LocalStorageService
import com.example.mycoffeeapp.model.Account
import com.example.mycoffeeapp.model.RegistrationErrors
import com.example.mycoffeeapp.model.RegistrationForm
import com.example.mycoffeeapp.model.createAccount
import com.example.mycoffeeapp.model.findAccountForLogin
import com.example.mycoffeeapp.model.validateRegistration
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.security.SecureRandom

private const val ACCOUNTS_KEY = "accounts"
private const val SESSION_EMAIL_KEY = "session_email"

// account = null nghĩa là chưa đăng nhập
data class Session(val account: Account?)

// Lưu Account trên máy và email đang đăng nhập. Xem docs/adr/0002-accounts-are-local.md
class AccountStorage(
    private val localStorage: LocalStorageService,
) {
    private val gson = Gson()
    private val accountsType = object : TypeToken<List<Account>>() {}.type
    private val random = SecureRandom()

    private val accounts: Flow<List<Account>> = localStorage.getString(ACCOUNTS_KEY).map(::parse)

    val session: Flow<Session> =
        combine(accounts, localStorage.getString(SESSION_EMAIL_KEY)) { accounts, email ->
            Session(account = accounts.find { it.email == email })
        }

    // Hợp lệ thì lưu Account và đăng nhập luôn; trả về lỗi để hiện dưới từng ô
    suspend fun register(form: RegistrationForm): RegistrationErrors {
        var errors = RegistrationErrors()
        var created: Account? = null
        localStorage.updateString(ACCOUNTS_KEY) { json ->
            val current = parse(json)
            errors = validateRegistration(form, current)
            if (errors.isValid) {
                val account = createAccount(form, salt = newSalt())
                created = account
                gson.toJson(current + account)
            } else {
                gson.toJson(current)
            }
        }
        created?.let { localStorage.saveString(SESSION_EMAIL_KEY, it.email) }
        return errors
    }

    // true nếu đăng nhập thành công
    suspend fun login(email: String, password: String): Boolean {
        val account = findAccountForLogin(accounts.first(), email, password) ?: return false
        localStorage.saveString(SESSION_EMAIL_KEY, account.email)
        return true
    }

    suspend fun logout() = localStorage.remove(SESSION_EMAIL_KEY)

    private fun newSalt(): String =
        ByteArray(16).also(random::nextBytes).joinToString("") { "%02x".format(it) }

    // Gson bỏ qua kiểm tra non-null của Kotlin: bỏ các Account bị thiếu field thay vì để crash
    @Suppress("SENSELESS_COMPARISON")
    private fun parse(json: String?): List<Account> {
        val list: List<Account>? = try {
            json?.let { gson.fromJson(it, accountsType) }
        } catch (e: JsonSyntaxException) {
            null
        }
        return list.orEmpty().filter {
            it != null && it.name != null && it.email != null && it.salt != null && it.passwordHash != null
        }
    }
}
