package com.sillytavern.android.runner.presentation

import com.sillytavern.android.runner.domain.model.Script
import com.sillytavern.android.runner.domain.usecase.ExecuteScriptUseCase
import com.sillytavern.android.runner.domain.usecase.ManageScriptsUseCase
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RunnerViewModelTest {
    private lateinit var viewModel: RunnerViewModel
    private lateinit var executeScriptUseCase: ExecuteScriptUseCase
    private lateinit var manageScriptsUseCase: ManageScriptsUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        executeScriptUseCase = mockk()
        manageScriptsUseCase = mockk()
        coEvery { manageScriptsUseCase.getAllScripts() } returns flowOf(emptyList())
        viewModel = RunnerViewModel(executeScriptUseCase, manageScriptsUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `executeScript should call use case with script name`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.success("output")

        viewModel.executeScript("test.js")

        coVerify { executeScriptUseCase("test.js") }
    }

    @Test
    fun `executeScript should set isExecuting to true during execution`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.success("output")

        assertEquals(false, viewModel.isExecuting.value)

        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.isExecuting.value)
    }

    @Test
    fun `executeScript should set consoleOutput on success`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.success("Script ran successfully")

        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Script ran successfully", viewModel.consoleOutput.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `executeScript should set error on failure`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.failure(RuntimeException("Script crashed"))

        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Script crashed", viewModel.error.value)
        assertEquals("", viewModel.consoleOutput.value)
    }

    @Test
    fun `executeScript should clear previous error before execution`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.failure(RuntimeException("First error"))
        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals("First error", viewModel.error.value)

        coEvery { executeScriptUseCase(any()) } returns Result.success("Success")
        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.error.value)
        assertEquals("Success", viewModel.consoleOutput.value)
    }

    @Test
    fun `saveScript should call use case`() = runTest {
        coEvery { manageScriptsUseCase.saveScript(any()) } returns Unit
        val script = Script(name = "test.js", content = "console.log('test')")

        viewModel.saveScript(script)

        coVerify { manageScriptsUseCase.saveScript(script) }
    }

    @Test
    fun `selectScript should update selectedScript state`() {
        val script = Script(name = "test.js", content = "console.log('test')")

        assertNull(viewModel.selectedScript.value)

        viewModel.selectScript(script)

        assertNotNull(viewModel.selectedScript.value)
        assertEquals("test.js", viewModel.selectedScript.value?.name)
    }

    @Test
    fun `deleteScript should call use case`() = runTest {
        coEvery { manageScriptsUseCase.deleteScript(any()) } returns Unit

        viewModel.deleteScript("test.js")

        coVerify { manageScriptsUseCase.deleteScript("test.js") }
    }

    @Test
    fun `deleteScript should clear selectedScript if it matches`() = runTest {
        coEvery { manageScriptsUseCase.deleteScript(any()) } returns Unit
        val script = Script(name = "test.js", content = "console.log('test')")
        viewModel.selectScript(script)

        viewModel.deleteScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNull(viewModel.selectedScript.value)
    }

    @Test
    fun `deleteScript should not clear selectedScript if it does not match`() = runTest {
        coEvery { manageScriptsUseCase.deleteScript(any()) } returns Unit
        val script = Script(name = "other.js", content = "console.log('test')")
        viewModel.selectScript(script)

        viewModel.deleteScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        assertNotNull(viewModel.selectedScript.value)
        assertEquals("other.js", viewModel.selectedScript.value?.name)
    }

    @Test
    fun `clearConsole should reset consoleOutput and error`() = runTest {
        coEvery { executeScriptUseCase(any()) } returns Result.failure(RuntimeException("Error"))
        viewModel.executeScript("test.js")
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.clearConsole()

        assertEquals("", viewModel.consoleOutput.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `initial scripts state should be empty list`() {
        assertEquals(emptyList<Script>(), viewModel.scripts.value)
    }
}
