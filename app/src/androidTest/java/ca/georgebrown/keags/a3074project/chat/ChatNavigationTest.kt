package ca.georgebrown.keags.a3074project.chat

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.georgebrown.keags.a3074project.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ChatNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun leavingAndReopeningChatClearsTheConversation() {
        if (composeRule.onAllNodesWithText("Register").fetchSemanticsNodes().isNotEmpty()) {
            composeRule.onNodeWithText("Username").performTextInput("chat-test-${UUID.randomUUID()}")
            composeRule.onNodeWithText("Password").performTextInput("chat-test")
            composeRule.onNodeWithText("Register").performClick()
        }
        composeRule.onNodeWithText("Chat").performClick()
        composeRule.onNode(hasSetTextAction()).performTextInput("Hello")
        composeRule.onNodeWithText("Send").performClick()
        composeRule.onNodeWithText("Hello").assertExists()
        composeRule.onNodeWithText(
            "You've reached the token limit for this conversation. Please try again later."
        ).assertExists()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Chat").performClick()
        composeRule.onNodeWithText("Start a conversation").assertExists()
        composeRule.onNodeWithText("Hello").assertDoesNotExist()
    }
}
