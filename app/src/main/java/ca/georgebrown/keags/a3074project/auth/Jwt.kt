package ca.georgebrown.keags.a3074project.auth

import org.json.JSONException
import org.json.JSONObject
import java.security.MessageDigest
import java.util.Base64

fun interface TokenSigner {
    fun sign(data: ByteArray): ByteArray
}

data class JwtClaims(
    val subject: String,
    val id: String,
    val issuedAt: Long,
    val expiresAt: Long,
)

class Jwt(
    private val signer: TokenSigner,
    private val nowSeconds: () -> Long = { System.currentTimeMillis() / 1000 },
) {
    fun issue(claims: JwtClaims): String {
        val header = encode("""{"alg":"$ALG","typ":"JWT"}""")
        val payload = encode(
            JSONObject()
                .put("sub", claims.subject)
                .put("jti", claims.id)
                .put("iat", claims.issuedAt)
                .put("exp", claims.expiresAt)
                .toString()
        )
        val signingInput = "$header.$payload"
        return "$signingInput.${encode(signer.sign(signingInput.toByteArray()))}"
    }

    fun verify(token: String): JwtClaims? {
        val parts = token.split('.')
        if (parts.size != 3) return null
        val (header, payload, signature) = parts

        return try {
            if (JSONObject(decodeString(header)).optString("alg") != ALG) return null
            val expected = signer.sign("$header.$payload".toByteArray())
            if (!MessageDigest.isEqual(expected, decoder.decode(signature))) return null

            val json = JSONObject(decodeString(payload))
            val claims = JwtClaims(
                subject = json.getString("sub"),
                id = json.getString("jti"),
                issuedAt = json.getLong("iat"),
                expiresAt = json.getLong("exp"),
            )
            claims.takeIf { nowSeconds() < it.expiresAt }
        } catch (_: IllegalArgumentException) {
            null // Bad base64.
        } catch (_: JSONException) {
            null
        }
    }

    private fun encode(text: String) = encode(text.toByteArray())
    private fun encode(bytes: ByteArray): String = encoder.encodeToString(bytes)
    private fun decodeString(part: String) = String(decoder.decode(part))

    private companion object {
        const val ALG = "HS256"
        val encoder: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
        val decoder: Base64.Decoder = Base64.getUrlDecoder()
    }
}
