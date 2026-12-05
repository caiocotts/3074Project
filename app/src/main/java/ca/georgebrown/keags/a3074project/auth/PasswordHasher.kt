package ca.georgebrown.keags.a3074project.auth

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

class PasswordHasher(private val iterations: Int = 120_000) {

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val hash = derive(password, salt, iterations)
        return listOf(PREFIX, iterations, b64.encodeToString(salt), b64.encodeToString(hash))
            .joinToString("$")
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split('$')
        if (parts.size != 4 || parts[0] != PREFIX) return false
        val rounds = parts[1].toIntOrNull() ?: return false
        val salt = b64d.decode(parts[2])
        val expected = b64d.decode(parts[3])
        return MessageDigest.isEqual(expected, derive(password, salt, rounds))
    }

    private fun derive(password: String, salt: ByteArray, rounds: Int): ByteArray {
        val spec = PBEKeySpec(password.toCharArray(), salt, rounds, KEY_BITS)
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private companion object {
        const val PREFIX = "pbkdf2"
        const val SALT_BYTES = 16
        const val KEY_BITS = 256
        val random = SecureRandom()
        val b64: Base64.Encoder = Base64.getEncoder()
        val b64d: Base64.Decoder = Base64.getDecoder()
    }
}
