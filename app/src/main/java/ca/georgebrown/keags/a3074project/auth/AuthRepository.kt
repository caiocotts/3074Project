package ca.georgebrown.keags.a3074project.auth

import android.net.Uri
import ca.georgebrown.keags.a3074project.model.User
import kotlinx.coroutines.flow.StateFlow

data class Session(
    val user: User,
    val token: String,
    val expiresAt: Long,
)

sealed interface AuthResult {
    data object Success : AuthResult
    data class Error(val message: String) : AuthResult
}

interface AuthRepository {
    val session: StateFlow<Session?>

    suspend fun register(username: String, displayName: String, password: String): AuthResult

    suspend fun login(username: String, password: String): AuthResult

    suspend fun logout()

    fun validateSession()

    suspend fun setProfilePicture(image: Uri): AuthResult

    suspend fun removeProfilePicture()
}
