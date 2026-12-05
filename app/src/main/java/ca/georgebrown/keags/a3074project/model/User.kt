package ca.georgebrown.keags.a3074project.model

data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val profilePicturePath: String? = null,
) {
    val initials: String
        get() = displayName.split(' ')
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifEmpty { username.take(1).uppercase() }
}

private val usernamePattern = Regex("^[A-Za-z0-9._-]{3,30}$")

const val MIN_PASSWORD_LENGTH = 8

fun isValidUsername(input: String): Boolean = usernamePattern.matches(input.trim())

fun isValidPassword(input: String): Boolean = input.length >= MIN_PASSWORD_LENGTH
