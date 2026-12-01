package ca.georgebrown.keags.a3074project.chat

import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.georgebrown.keags.a3074project.screens.ChatScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ChatScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun sendsEachNonBlankMessageAndDisplaysReplies() {
        val sent = mutableListOf<String>()
        val service = object : ChatService {
            override suspend fun sendMessage(message: String): String {
                sent.add(message)
                return "You've reached the token limit for this conversation. Please try again later."
            }
        }
        composeRule.setContent { ChatScreen(service = service, onBack = {}) }

        composeRule.onNodeWithText("Send").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("   ")
        composeRule.onNodeWithText("Send").assertIsNotEnabled()
        composeRule.onNode(hasSetTextAction()).performTextInput("Hello")
        composeRule.onNodeWithText("Send").performClick()
        composeRule.onNodeWithText("Hello").assertExists()
        composeRule.onNodeWithText(
            "You've reached the token limit for this conversation. Please try again later."
        ).assertExists()

        composeRule.onNode(hasSetTextAction()).performTextInput("Another message")
        composeRule.onNodeWithText("Send").performClick()
        composeRule.onNodeWithText("Another message").assertExists()
        composeRule.runOnIdle {
            assertEquals(listOf("Hello", "Another message"), sent)
        }
    }

    @Test
    fun serviceFailuresAreVisible() {
        val service = object : ChatService {
            override suspend fun sendMessage(message: String): String {
                throw IllegalStateException("Service unavailable")
            }
        }
        composeRule.setContent { ChatScreen(service = service, onBack = {}) }

        composeRule.onNode(hasSetTextAction()).performTextInput("Hello")
        composeRule.onNodeWithText("Send").performClick()
        composeRule.onNodeWithText("Unable to get a response. Please try again.").assertExists()
    }
}
