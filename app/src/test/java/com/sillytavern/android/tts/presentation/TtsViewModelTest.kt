package com.sillytavern.android.tts.presentation

import com.sillytavern.android.tts.domain.model.TtsEngine
import com.sillytavern.android.tts.domain.model.TtsEngineType
import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsEngineRepository
import com.sillytavern.android.tts.domain.repository.TtsRepository
import com.sillytavern.android.tts.domain.usecase.GetTtsEnginesUseCase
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
class TtsViewModelTest {
    private lateinit var viewModel: TtsViewModel
    private lateinit var ttsRepository: TtsRepository
    private lateinit var ttsEngineRepository: TtsEngineRepository
    private lateinit var getTtsEnginesUseCase: GetTtsEnginesUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        ttsRepository = mockk()
        ttsEngineRepository = mockk()
        getTtsEnginesUseCase = GetTtsEnginesUseCase(ttsEngineRepository)
        coEvery { ttsRepository.getAvailableVoices() } returns flowOf(emptyList())
        coEvery { ttsEngineRepository.getAvailableEngines() } returns flowOf(emptyList())
        coEvery { ttsEngineRepository.getSelectedEngine() } returns null
        viewModel = TtsViewModel(ttsRepository, ttsEngineRepository, getTtsEnginesUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `speak should call repository`() = runTest {
        coEvery { ttsRepository.speak(any(), any(), any(), any()) } returns Unit

        viewModel.speak("Hello")

        coVerify { ttsRepository.speak("Hello", any(), any(), any()) }
    }

    @Test
    fun `speak should set isSpeaking to false after completion`() = runTest {
        coEvery { ttsRepository.speak(any(), any(), any(), any()) } returns Unit

        viewModel.speak("Hello")
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.isSpeaking.value)
    }

    @Test
    fun `speak should use current speech rate and pitch`() = runTest {
        coEvery { ttsRepository.speak(any(), any(), any(), any()) } returns Unit
        viewModel.setSpeechRate(1.5f)
        viewModel.setPitch(0.8f)

        viewModel.speak("Hello")
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { ttsRepository.speak("Hello", any(), 1.5f, 0.8f) }
    }

    @Test
    fun `setSpeechRate should clamp value within range`() = runTest {
        viewModel.setSpeechRate(3.0f)
        assertEquals(2.0f, viewModel.speechRate.value)

        viewModel.setSpeechRate(0.0f)
        assertEquals(0.5f, viewModel.speechRate.value)

        viewModel.setSpeechRate(1.5f)
        assertEquals(1.5f, viewModel.speechRate.value)
    }

    @Test
    fun `setPitch should clamp value within range`() = runTest {
        viewModel.setPitch(3.0f)
        assertEquals(2.0f, viewModel.pitch.value)

        viewModel.setPitch(0.0f)
        assertEquals(0.5f, viewModel.pitch.value)

        viewModel.setPitch(1.2f)
        assertEquals(1.2f, viewModel.pitch.value)
    }

    @Test
    fun `selectVoice should update selectedVoice state`() {
        val voice = TtsVoice(id = "en-US", name = "English", language = "en-US")

        assertNull(viewModel.selectedVoice.value)

        viewModel.selectVoice(voice)

        assertNotNull(viewModel.selectedVoice.value)
        assertEquals("en-US", viewModel.selectedVoice.value?.id)
    }

    @Test
    fun `stop should call repository stop`() = runTest {
        coEvery { ttsRepository.stop() } returns Unit

        viewModel.stop()

        coVerify { ttsRepository.stop() }
    }

    @Test
    fun `stop should set isSpeaking to false`() = runTest {
        coEvery { ttsRepository.stop() } returns Unit

        viewModel.stop()
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(false, viewModel.isSpeaking.value)
    }

    @Test
    fun `initial voices state should be empty list`() {
        assertEquals(emptyList<TtsVoice>(), viewModel.voices.value)
    }

    @Test
    fun `initial speechRate should be 1`() {
        assertEquals(1.0f, viewModel.speechRate.value)
    }

    @Test
    fun `initial pitch should be 1`() {
        assertEquals(1.0f, viewModel.pitch.value)
    }

    @Test
    fun `initial isSpeaking should be false`() {
        assertEquals(false, viewModel.isSpeaking.value)
    }

    @Test
    fun `selectEngine should update selectedEngine and save to repository`() = runTest {
        val engine = TtsEngine(id = "system", name = "系统TTS", type = TtsEngineType.SYSTEM)
        coEvery { ttsEngineRepository.setSelectedEngine("system") } returns Unit

        viewModel.selectEngine(engine)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(engine, viewModel.selectedEngine.value)
        coVerify { ttsEngineRepository.setSelectedEngine("system") }
    }
}
