package com.sillytavern.android.export.presentation

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import com.sillytavern.android.export.domain.usecase.ExportConversationUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.io.File

@OptIn(ExperimentalCoroutinesApi::class)
class ExportViewModelTest {
    private lateinit var viewModel: ExportViewModel
    private lateinit var exportConversationUseCase: ExportConversationUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        exportConversationUseCase = mockk()
        viewModel = ExportViewModel(exportConversationUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should have isExporting false`() {
        assertEquals(false, viewModel.isExporting.value)
    }

    @Test
    fun `initial state should have exportedFile null`() {
        assertNull(viewModel.exportedFile.value)
    }

    @Test
    fun `initial state should have error null`() {
        assertNull(viewModel.error.value)
    }

    @Test
    fun `exportConversation should set isExporting to true during execution`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val file = mockk<File>()
        val deferred = CompletableDeferred<Result<File>>()

        coEvery { exportConversationUseCase(conversationId, messages, format) } coAnswers { deferred.await() }

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        assertEquals(true, viewModel.isExporting.value)

        deferred.complete(Result.success(file))
        advanceUntilIdle()

        assertEquals(false, viewModel.isExporting.value)
    }

    @Test
    fun `exportConversation should set isExporting to false after success`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val file = mockk<File>()

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.success(file)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        assertEquals(false, viewModel.isExporting.value)
    }

    @Test
    fun `exportConversation should set exportedFile on success`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val file = mockk<File>()

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.success(file)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        assertEquals(file, viewModel.exportedFile.value)
    }

    @Test
    fun `exportConversation should set error on failure`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val exception = RuntimeException("Export failed")

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.failure(exception)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        assertEquals("Export failed", viewModel.error.value)
    }

    @Test
    fun `clearError should set error to null`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val exception = RuntimeException("Export failed")

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.failure(exception)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        viewModel.clearError()

        assertNull(viewModel.error.value)
    }

    @Test
    fun `clearExportedFile should set exportedFile to null`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val file = mockk<File>()

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.success(file)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        viewModel.clearExportedFile()

        assertNull(viewModel.exportedFile.value)
    }

    @Test
    fun `exportConversation should clear previous error on new export`() = runTest {
        val conversationId = 1L
        val messages = listOf(
            MessageEntity(id = 1, conversationId = conversationId, role = "user", content = "Hello")
        )
        val format = ExportFormat.JSON
        val exception = RuntimeException("Export failed")
        val file = mockk<File>()

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.failure(exception)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        coEvery { exportConversationUseCase(conversationId, messages, format) } returns Result.success(file)

        viewModel.exportConversation(conversationId, messages, format)
        advanceUntilIdle()

        assertNull(viewModel.error.value)
    }
}
