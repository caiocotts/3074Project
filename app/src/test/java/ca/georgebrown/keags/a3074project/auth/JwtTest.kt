package ca.georgebrown.keags.a3074project.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

class JwtTest {
    private fun hmac(secret: String) = TokenSigner { data ->
        Mac.getInstance("HmacSHA256").run {
            init(SecretKeySpec(secret.toByteArray(), "HmacSHA256"))
            doFinal(data)
        }
    }

    private var now = 1_000L
    private val jwt = Jwt(hmac("secret"), nowSeconds = { now })
    private val claims = JwtClaims(subject = "user-1", id = "jti-1", issuedAt = 1_000, expiresAt = 2_000)

    @Test
    fun roundTrips() {
        assertEquals(claims, jwt.verify(jwt.issue(claims)))
    }

    @Test
    fun matchesStandardHs256Encoding() {
        val token = jwt.issue(claims)
        val (header, _, signature) = token.split('.')
        assertEquals("eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9", header) // {"alg":"HS256","typ":"JWT"}
        assertEquals(43, signature.length) // 32 bytes, base64url without padding.
    }

    @Test
    fun rejectsExpiredToken() {
        val token = jwt.issue(claims)
        now = 2_000
        assertNull(jwt.verify(token))
    }

    @Test
    fun rejectsTamperedPayload() {
        val (header, _, signature) = jwt.issue(claims).split('.')
        val forged = Jwt(hmac("other")).issue(claims.copy(subject = "admin")).split('.')[1]
        assertNull(jwt.verify("$header.$forged.$signature"))
    }

    @Test
    fun rejectsTokenFromAnotherKey() {
        assertNull(jwt.verify(Jwt(hmac("other"), nowSeconds = { now }).issue(claims)))
    }

    @Test
    fun rejectsNoneAlgorithmAndGarbage() {
        val payload = jwt.issue(claims).split('.')[1]
        assertNull(jwt.verify("eyJhbGciOiJub25lIn0.$payload."))
        assertNull(jwt.verify("not a token"))
        assertNull(jwt.verify("a.b.c"))
    }
}
