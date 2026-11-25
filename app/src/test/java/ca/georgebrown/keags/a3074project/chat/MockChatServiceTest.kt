package ca.georgebrown.keags.a3074project.chat

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class MockChatServiceTest {
    @Test
    fun respondsWithTokenLimitMessageForEachMessage() = runBlocking {
        val service: ChatService = MockChatService()
        val expected = "You've reached the token limit for this conversation. Please try again later."

        assertEquals(expected, service.sendMessage("Hello"))
        assertEquals(expected, service.sendMessage("Recommend a restaurant"))
    }
}
