package ca.georgebrown.keags.a3074project.auth

import android.content.Context
import android.net.Uri
import androidx.core.content.edit
import ca.georgebrown.keags.a3074project.model.MIN_PASSWORD_LENGTH
import ca.georgebrown.keags.a3074project.model.User
import ca.georgebrown.keags.a3074project.model.isValidPassword
import ca.georgebrown.keags.a3074project.model.isValidUsername
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.UUID

class LocalAuthRepository(
    context: Context,
    private val jwt: Jwt = Jwt(KeystoreTokenSigner()),
    private val hasher: PasswordHasher = PasswordHasher(),
    private val pictures: ProfilePictureStore = ProfilePictureStore(context),
    private val sessionLengthSeconds: Long = 7 * 24 * 60 * 60,
) : AuthRepository {

    private val userPrefs = context.applicationContext
        .getSharedPreferences(USERS_PREFS, Context.MODE_PRIVATE)
    private val sessionPrefs = context.applicationContext
        .getSharedPreferences(SESSION_PREFS, Context.MODE_PRIVATE)
    private val mutex = Mutex()

    private var accounts: List<Account> = loadAccounts()
    private val state = MutableStateFlow(restoreSession())

    override val session: StateFlow<Session?> = state.asStateFlow()

    override suspend fun register(
        username: String,
        displayName: String,
        password: String,
    ): AuthResult = mutex.withLock {
        val name = username.trim()
        when {
            !isValidUsername(name) ->
                return error("Usernames are 3–30 letters, numbers, dots, dashes or underscores.")
            displayName.isBlank() -> return error("Enter your name.")
            !isValidPassword(password) ->
                return error("Passwords need at least $MIN_PASSWORD_LENGTH characters.")
            findAccount(name) != null -> return error("That username is taken.")
        }

        val account = Account(
            user = User(
                id = UUID.randomUUID().toString(),
                username = name,
                displayName = displayName.trim(),
            ),
            passwordHash = withContext(Dispatchers.Default) { hasher.hash(password) },
        )
        saveAccounts(accounts + account)
        startSession(account.user)
        AuthResult.Success
    }

    override suspend fun login(username: String, password: String): AuthResult = mutex.withLock {
        val account = findAccount(username.trim())
        val matches = withContext(Dispatchers.Default) {
            // Hash even for unknown usernames so timing doesn't reveal which ones exist.
            hasher.verify(password, account?.passwordHash ?: DUMMY_HASH)
        }
        if (account == null || !matches) return error("Incorrect username or password.")
        startSession(account.user)
        AuthResult.Success
    }

    override suspend fun logout() = mutex.withLock { endSession() }

    override fun validateSession() {
        val current = state.value ?: return
        if (jwt.verify(current.token) == null) endSession()
    }

    override suspend fun setProfilePicture(image: Uri): AuthResult = mutex.withLock {
        val user = state.value?.user ?: return error("You're signed out.")
        val file = try {
            pictures.save(user.id, image)
        } catch (_: IOException) {
            return error("Couldn't load that image.")
        } catch (_: SecurityException) {
            return error("Couldn't load that image.")
        }
        pictures.delete(user.profilePicturePath)
        updateUser(user.copy(profilePicturePath = file.absolutePath))
        AuthResult.Success
    }

    override suspend fun removeProfilePicture() = mutex.withLock {
        val user = state.value?.user ?: return@withLock
        pictures.delete(user.profilePicturePath)
        updateUser(user.copy(profilePicturePath = null))
    }

    private fun findAccount(username: String) =
        accounts.find { it.user.username.equals(username, ignoreCase = true) }

    private fun startSession(user: User) {
        val now = System.currentTimeMillis() / 1000
        val claims = JwtClaims(
            subject = user.id,
            id = UUID.randomUUID().toString(),
            issuedAt = now,
            expiresAt = now + sessionLengthSeconds,
        )
        val token = jwt.issue(claims)
        sessionPrefs.edit(commit = true) { putString(KEY_TOKEN, token) }
        state.value = Session(user, token, claims.expiresAt)
    }

    private fun endSession() {
        sessionPrefs.edit(commit = true) { remove(KEY_TOKEN) }
        state.value = null
    }

    private fun restoreSession(): Session? {
        val token = sessionPrefs.getString(KEY_TOKEN, null) ?: return null
        val claims = jwt.verify(token)
        val user = claims?.let { c -> accounts.find { it.user.id == c.subject }?.user }
        if (claims == null || user == null) {
            sessionPrefs.edit { remove(KEY_TOKEN) }
            return null
        }
        return Session(user, token, claims.expiresAt)
    }

    private suspend fun updateUser(user: User) {
        saveAccounts(accounts.map { if (it.user.id == user.id) it.copy(user = user) else it })
        state.value = state.value?.takeIf { it.user.id == user.id }?.copy(user = user)
    }

    private suspend fun saveAccounts(list: List<Account>) {
        val array = JSONArray().apply { list.forEach { put(it.toJson()) } }
        withContext(Dispatchers.IO) {
            userPrefs.edit(commit = true) { putString(KEY_USERS, array.toString()) }
        }
        accounts = list
    }

    private fun loadAccounts(): List<Account> {
        val array = JSONArray(userPrefs.getString(KEY_USERS, null) ?: return emptyList())
        return List(array.length()) { i -> array.getJSONObject(i).toAccount() }
    }

    private fun error(message: String) = AuthResult.Error(message)

    private data class Account(val user: User, val passwordHash: String)

    private fun Account.toJson() = JSONObject()
        .put("id", user.id)
        .put("username", user.username)
        .put("displayName", user.displayName)
        .put("profilePicturePath", user.profilePicturePath ?: JSONObject.NULL)
        .put("passwordHash", passwordHash)

    private fun JSONObject.toAccount() = Account(
        user = User(
            id = getString("id"),
            username = getString("username"),
            displayName = getString("displayName"),
            profilePicturePath = if (isNull("profilePicturePath")) null
            else getString("profilePicturePath"),
        ),
        passwordHash = getString("passwordHash"),
    )

    private companion object {
        const val USERS_PREFS = "users"
        const val SESSION_PREFS = "session"
        const val KEY_USERS = "users_json"
        const val KEY_TOKEN = "jwt"

        /** A valid hash of a random password, used when the username doesn't exist. */
        val DUMMY_HASH: String by lazy { PasswordHasher().hash(UUID.randomUUID().toString()) }
    }
}
