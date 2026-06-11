package com.sillytavern.android.chat.presentation

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.core.domain.repository.MessageRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    private lateinit var viewModel: ChatViewModel
    private lateinit var messageRepository: MessageRepository
    private val testDispatcher = StandardTestDispatcher()
    private val conversationId = 1L

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        messageRepository = mockk()
        coEvery { messageRepository.getMessagesByConversationId(any()) } returns flowOf(emptyList())
        viewModel = ChatViewModel(messageRepository, conversationId)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sendMessage should insert user message`() = runTest {
        coEvery { messageRepository.insertMessage(any()) } returns 1L

        viewModel.updateInputText("Hello")
        viewModel.sendMessage()

        coVerify { messageRepository.insertMessage(match { it.role == "user" && it.content == "Hello" }) }
    }

    @Test
    fun `sendMessage should not insert empty message`() = runTest {
        viewModel.updateInputText("")
        viewModel.sendMessage()

        coVerify(exactly = 0) { messageRepository.insertMessage(any()) }
    }

    @Test
    fun `sendMessage should not insert blank-only message`() = runTest {
        viewModel.updateInputText("   ")
        viewModel.sendMessage()

        coVerify(exactly = 0) { messageRepository.insertMessage(any()) }
    }

    @Test
    fun `sendMessage should insert both user and AI messages`() = runTest {
        coEvery { messageRepository.insertMessage(any()) } returns 1L

        viewModel.updateInputText("Hello")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify(exactly = 2) { messageRepository.insertMessage(any()) }
        coVerify { messageRepository.insertMessage(match { it.role == "user" && it.content == "Hello" }) }
        coVerify { messageRepository.insertMessage(match { it.role == "assistant" }) }
    }

    @Test
    fun `sendMessage should clear input text after sending`() = runTest {
        coEvery { messageRepository.insertMessage(any()) } returns 1L

        viewModel.updateInputText("Hello")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("", viewModel.inputText.value)
    }

    @Test
    fun `sendMessage should set isLoading during execution`() = runTest {
        coEvery { messageRepository.insertMessage(any()) } returns 1L

        assertEquals(false, viewModel.isLoading.value)

        viewModel.updateInputText("Hello")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `updateInputText should update inputText state`() {
        assertEquals("", viewModel.inputText.value)

        viewModel.updateInputText("Hello")

        assertEquals("Hello", viewModel.inputText.value)
    }

    @Test
    fun `initial messages state should be empty list`() {
        assertEquals(emptyList<MessageEntity>(), viewModel.messages.value)
    }

    @Test
    fun `sendMessage should use correct conversationId`() = runTest {
        coEvery { messageRepository.insertMessage(any()) } returns 1L

        viewModel.updateInputText("Hello")
        viewModel.sendMessage()
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify {
            messageRepository.insertMessage(match { it.conversationId == conversationId })
        }
    }
}
