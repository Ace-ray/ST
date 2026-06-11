package com.sillytavern.android.chat.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sillytavern.android.chat.presentation.components.ChatInput
import com.sillytavern.android.chat.presentation.components.MessageBubble
import com.sillytavern.android.core.domain.model.MessageEntity
import org.junit.Rule
import org.junit.Test

class ChatScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun chatInput_displaysPlaceholder() {
        composeTestRule.setContent {
            ChatInput(
                text = "",
                onTextChange = {},
                onSendClick = {}
            )
        }

        composeTestRule.onNodeWithText("输入消息...").assertIsDisplayed()
    }

    @Test
    fun messageBubble_displaysUserMessage() {
        composeTestRule.setContent {
            MessageBubble(
                message = MessageEntity(
                    id = 1L,
                    conversationId = 1L,
                    role = "user",
                    content = "Hello"
                )
            )
        }

        composeTestRule.onNodeWithText("Hello").assertIsDisplayed()
    }

    @Test
    fun messageBubble_displaysAssistantMessage() {
        composeTestRule.setContent {
            MessageBubble(
                message = MessageEntity(
                    id = 1L,
                    conversationId = 1L,
                    role = "assistant",
                    content = "Hi there!"
                )
            )
        }

        composeTestRule.onNodeWithText("Hi there!").assertIsDisplayed()
    }
}
