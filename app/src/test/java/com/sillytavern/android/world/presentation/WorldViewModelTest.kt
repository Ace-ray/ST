package com.sillytavern.android.world.presentation

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import com.sillytavern.android.world.domain.usecase.CreateWorldBookUseCase
import com.sillytavern.android.world.domain.usecase.GetWorldBooksUseCase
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorldViewModelTest {
    private lateinit var viewModel: WorldViewModel
    private lateinit var getWorldBooksUseCase: GetWorldBooksUseCase
    private lateinit var createWorldBookUseCase: CreateWorldBookUseCase
    private lateinit var worldBookRepository: WorldBookRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getWorldBooksUseCase = mockk()
        createWorldBookUseCase = mockk()
        worldBookRepository = mockk()
        coEvery { getWorldBooksUseCase() } returns flowOf(emptyList())
        viewModel = WorldViewModel(getWorldBooksUseCase, createWorldBookUseCase, worldBookRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createWorldBook should call use case`() = runTest {
        coEvery { createWorldBookUseCase(any()) } returns 1L

        viewModel.createWorldBook("Test", "Description")

        coVerify { createWorldBookUseCase(match { it.name == "Test" && it.description == "Description" }) }
    }

    @Test
    fun `createWorldBook should set error on failure`() = runTest {
        coEvery { createWorldBookUseCase(any()) } throws RuntimeException("Creation failed")

        viewModel.createWorldBook("Test", "Description")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Creation failed", viewModel.error.value)
    }

    @Test
    fun `deleteWorldBook should call repository`() = runTest {
        coEvery { worldBookRepository.deleteWorldBook(any()) } returns Unit
        val worldBook = WorldBook(id = 1L, name = "Test", description = "Description")

        viewModel.deleteWorldBook(worldBook)

        coVerify { worldBookRepository.deleteWorldBook(worldBook) }
    }

    @Test
    fun `deleteWorldBook should set error on failure`() = runTest {
        coEvery { worldBookRepository.deleteWorldBook(any()) } throws RuntimeException("Delete failed")
        val worldBook = WorldBook(id = 1L, name = "Test", description = "Description")

        viewModel.deleteWorldBook(worldBook)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Delete failed", viewModel.error.value)
    }

    @Test
    fun `clearError should reset error state`() = runTest {
        coEvery { createWorldBookUseCase(any()) } throws RuntimeException("Error")
        viewModel.createWorldBook("Test", "Description")
        testDispatcher.scheduler.advanceUntilIdle()
        assertNotNull(viewModel.error.value)

        viewModel.clearError()

        assertNull(viewModel.error.value)
    }

    @Test
    fun `initial worldBooks state should be empty list`() {
        assertEquals(emptyList<WorldBook>(), viewModel.worldBooks.value)
    }

    @Test
    fun `initial isLoading should be false`() {
        assertEquals(false, viewModel.isLoading.value)
    }

    @Test
    fun `initial error should be null`() {
        assertNull(viewModel.error.value)
    }
}
