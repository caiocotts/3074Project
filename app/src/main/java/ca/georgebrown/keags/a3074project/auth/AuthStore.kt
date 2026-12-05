package ca.georgebrown.keags.a3074project.auth

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest

/** Stores accounts and the logged-in username in SharedPreferences. */
class AuthStore(context: Context) {
    private val users = context.getSharedPreferences("users", Context.MODE_PRIVATE)
    private val session = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow(session.getString(KEY_USER, null))
    val currentUser: StateFlow<String?> = _currentUser.asStateFlow()

    /** Returns an error message, or null on success. */
    fun register(username: String, password: String): String? {
        val name = username.trim()
        if (name.isEmpty() || password.isEmpty()) return "Enter a username and password"
        if (users.contains(name)) return "Username already taken"
        users.edit { putString(name, hash(password)) }
        setUser(name)
        return null
    }

    /** Returns an error message, or null on success. */
    fun login(username: String, password: String): String? {
        val name = username.trim()
        if (users.getString(name, null) != hash(password)) return "Wrong username or password"
        setUser(name)
        return null
    }

    fun logout() = setUser(null)

    private fun setUser(name: String?) {
        session.edit { putString(KEY_USER, name) }
        _currentUser.value = name
    }

    private fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val KEY_USER = "user"
    }
}
