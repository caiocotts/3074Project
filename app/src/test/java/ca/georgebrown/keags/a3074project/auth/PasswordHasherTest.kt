package ca.georgebrown.keags.a3074project.auth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordHasherTest {
    private val hasher = PasswordHasher(iterations = 1_000)

    @Test
    fun verifiesCorrectPasswordOnly() {
        val hash = hasher.hash("correct horse")
        assertTrue(hasher.verify("correct horse", hash))
        assertFalse(hasher.verify("wrong horse", hash))
    }

    @Test
    fun saltsEveryHash() {
        assertNotEquals(hasher.hash("same"), hasher.hash("same"))
    }

    @Test
    fun rejectsMalformedHash() {
        assertFalse(hasher.verify("x", "not-a-hash"))
    }
}
