package com.sillytavern.android.export.domain.usecase

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.data.ExportRepository
import com.sillytavern.android.export.domain.model.ExportFormat
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

class ExportConversationUseCaseTest {
    private lateinit var exportRepository: ExportRepository
    private lateinit var useCase: ExportConversationUseCase

    @Before
    fun setup() {
        exportRepository = mockk()
        useCase = ExportConversationUseCase(exportRepository)
    }

    @Test
    fun `invoke should return success when export succeeds`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello"),
            MessageEntity(id = 2, conversationId = conversationId, role = "assistant", content = "Hi there")
        )
        val format = ExportFormat.JSON
        val expectedFile = mockk<File>()

        coEvery { exportRepository.exportConversation(conversationId, messages, format) } returns expectedFile

        val result = useCase(conversationId, messages, format)

        assertTrue(result.isSuccess)
        assertEquals(expectedFile, result.getOrNull())
    }

    @Test
    fun `invoke should return failure when export throws exception`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val exception = RuntimeException("Export failed")

        coEvery { exportRepository.exportConversation(conversationId, messages, format) } throws exception

        val result = useCase(conversationId, messages, format)

        assertTrue(result.isFailure)
        assertEquals("Export failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `invoke should pass correct parameters to repository`() = runTest {
        val conversationId = 42L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Test")
        )
        val format = ExportFormat.MARKDOWN
        val expectedFile = mockk<File>()

        coEvery { exportRepository.exportConversation(conversationId, messages, format) } returns expectedFile

        useCase(conversationId, messages, format)

        coVerify(exactly = 1) { exportRepository.exportConversation(conversationId, messages, format) }
    }
}
