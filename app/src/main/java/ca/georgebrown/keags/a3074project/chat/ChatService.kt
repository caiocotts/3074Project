package ca.georgebrown.keags.a3074project.chat

interface ChatService {
    suspend fun sendMessage(message: String): String
}

class MockChatService : ChatService {
    override suspend fun sendMessage(message: String): String =
        "You've reached the token limit for this conversation. Please try again later."
}
