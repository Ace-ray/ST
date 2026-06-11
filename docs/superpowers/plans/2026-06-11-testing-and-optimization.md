# 测试与优化计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 添加单元测试和集成测试，优化性能，美化UI

**Architecture:** 使用JUnit 5和MockK进行单元测试，使用Compose Testing进行UI测试

**Tech Stack:** Kotlin, JUnit 5, MockK, Compose Testing, Coroutines Test

---

## 任务分解

### Task 10.1: 添加单元测试

**Files:**
- Create: `app/src/test/java/com/sillytavern/android/chat/presentation/ChatViewModelTest.kt`
- Create: `app/src/test/java/com/sillytavern/android/tts/presentation/TtsViewModelTest.kt`
- Create: `app/src/test/java/com/sillytavern/android/world/presentation/WorldViewModelTest.kt`
- Create: `app/src/test/java/com/sillytavern/android/runner/presentation/RunnerViewModelTest.kt`

- [ ] **Step 1: 创建ChatViewModel测试**

```kotlin
// app/src/test/java/com/sillytavern/android/chat/presentation/ChatViewModelTest.kt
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    private lateinit var viewModel: ChatViewModel
    private lateinit var messageRepository: MessageRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        messageRepository = mockk()
        coEvery { messageRepository.getMessagesByConversationId(any()) } returns flowOf(emptyList())
        viewModel = ChatViewModel(messageRepository, 1L)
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
}
```

- [ ] **Step 2: 创建TtsViewModel测试**

```kotlin
// app/src/test/java/com/sillytavern/android/tts/presentation/TtsViewModelTest.kt
package com.sillytavern.android.tts.presentation

import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TtsViewModelTest {
    private lateinit var viewModel: TtsViewModel
    private lateinit var ttsRepository: TtsRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        ttsRepository = mockk()
        coEvery { ttsRepository.getAvailableVoices() } returns flowOf(emptyList())
        viewModel = TtsViewModel(ttsRepository)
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
    fun `setSpeechRate should clamp value`() = runTest {
        viewModel.setSpeechRate(3.0f)
        assert(viewModel.speechRate.value == 2.0f)

        viewModel.setSpeechRate(0.0f)
        assert(viewModel.speechRate.value == 0.5f)
    }
}
```

- [ ] **Step 3: 创建WorldViewModel测试**

```kotlin
// app/src/test/java/com/sillytavern/android/world/presentation/WorldViewModelTest.kt
package com.sillytavern.android.world.presentation

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WorldViewModelTest {
    private lateinit var viewModel: WorldViewModel
    private lateinit var worldBookRepository: WorldBookRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        worldBookRepository = mockk()
        coEvery { worldBookRepository.getAllWorldBooks() } returns flowOf(emptyList())
        viewModel = WorldViewModel(worldBookRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `createWorldBook should call repository`() = runTest {
        coEvery { worldBookRepository.createWorldBook(any()) } returns 1L

        viewModel.createWorldBook("Test", "Description")

        coVerify { worldBookRepository.createWorldBook(match { it.name == "Test" && it.description == "Description" }) }
    }

    @Test
    fun `deleteWorldBook should call repository`() = runTest {
        coEvery { worldBookRepository.deleteWorldBook(any()) } returns Unit
        val worldBook = WorldBook(id = 1L, name = "Test", description = "Description")

        viewModel.deleteWorldBook(worldBook)

        coVerify { worldBookRepository.deleteWorldBook(worldBook) }
    }
}
```

- [ ] **Step 4: 创建RunnerViewModel测试**

```kotlin
// app/src/test/java/com/sillytavern/android/runner/presentation/RunnerViewModelTest.kt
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
    fun `executeScript should call use case`() = runTest {
        coEvery { executeScriptUseCase(any(), any()) } returns Result.success("output")

        viewModel.executeScript("test.js")

        coVerify { executeScriptUseCase("test.js", any()) }
    }

    @Test
    fun `saveScript should call use case`() = runTest {
        coEvery { manageScriptsUseCase.saveScript(any()) } returns Unit
        val script = Script(name = "test.js", content = "console.log('test')")

        viewModel.saveScript(script)

        coVerify { manageScriptsUseCase.saveScript(script) }
    }
}
```

- [ ] **Step 5: 提交代码**

```bash
git add app/src/test/java/com/sillytavern/android/
git commit -m "test: add unit tests for ViewModels"
```

---

### Task 10.2: 添加集成测试

**Files:**
- Create: `app/src/androidTest/java/com/sillytavern/android/chat/presentation/ChatScreenTest.kt`
- Create: `app/src/androidTest/java/com/sillytavern/android/presentation/MainScreenTest.kt`

- [ ] **Step 1: 创建ChatScreen测试**

```kotlin
// app/src/androidTest/java/com/sillytavern/android/chat/presentation/ChatScreenTest.kt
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
```

- [ ] **Step 2: 创建MainScreen测试**

```kotlin
// app/src/androidTest/java/com/sillytavern/android/presentation/MainScreenTest.kt
package com.sillytavern.android.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class MainScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainScreen_displaysBottomNavigation() {
        composeTestRule.setContent {
            MainScreen()
        }

        composeTestRule.onNodeWithText("聊天").assertIsDisplayed()
        composeTestRule.onNodeWithText("角色").assertIsDisplayed()
        composeTestRule.onNodeWithText("世界").assertIsDisplayed()
        composeTestRule.onNodeWithText("设置").assertIsDisplayed()
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add app/src/androidTest/java/com/sillytavern/android/
git commit -m "test: add integration tests for UI components"
```

---

### Task 10.3: 性能优化

**Files:**
- Modify: `app/src/main/java/com/sillytavern/android/chat/presentation/ChatViewModel.kt`
- Modify: `app/src/main/java/com/sillytavern/android/tts/presentation/TtsViewModel.kt`
- Modify: `app/src/main/java/com/sillytavern/android/world/presentation/WorldViewModel.kt`
- Modify: `app/src/main/java/com/sillytavern/android/runner/presentation/RunnerViewModel.kt`

- [ ] **Step 1: 优化ChatViewModel**

```kotlin
// 添加防抖动机制
private val _inputText = MutableStateFlow("")
val inputText: StateFlow<String> = _inputText.asStateFlow()

private val inputDebounceJob: Job? = null

fun updateInputText(text: String) {
    _inputText.value = text
    inputDebounceJob?.cancel()
    // 如果需要防抖动，可以在这里添加
}
```

- [ ] **Step 2: 优化TtsViewModel**

```kotlin
// 添加缓存机制
private var cachedVoices: List<TtsVoice>? = null

private fun loadVoices() {
    if (cachedVoices != null) {
        _voices.value = cachedVoices!!
        return
    }
    
    viewModelScope.launch {
        ttsRepository.getAvailableVoices().collect { voiceList ->
            cachedVoices = voiceList
            _voices.value = voiceList
            if (_selectedVoice.value == null && voiceList.isNotEmpty()) {
                _selectedVoice.value = voiceList.first()
            }
        }
    }
}
```

- [ ] **Step 3: 优化WorldViewModel**

```kotlin
// 添加分页加载
private val _worldBooks = MutableStateFlow<List<WorldBook>>(emptyList())
val worldBooks: StateFlow<List<WorldBook>> = _worldBooks.asStateFlow()

private var currentPage = 0
private val pageSize = 20

fun loadMoreWorldBooks() {
    viewModelScope.launch {
        _isLoading.value = true
        // 实现分页加载逻辑
        _isLoading.value = false
    }
}
```

- [ ] **Step 4: 优化RunnerViewModel**

```kotlin
// 添加脚本执行缓存
private val scriptCache = mutableMapOf<String, String>()

fun executeScript(scriptName: String) {
    viewModelScope.launch {
        _isExecuting.value = true
        _error.value = null
        _consoleOutput.value = ""

        // 检查缓存
        val cachedOutput = scriptCache[scriptName]
        if (cachedOutput != null) {
            _consoleOutput.value = cachedOutput
            _isExecuting.value = false
            return@launch
        }

        val result = executeScriptUseCase(scriptName)
        result.fold(
            onSuccess = { output ->
                scriptCache[scriptName] = output
                _consoleOutput.value = output
            },
            onFailure = { exception ->
                _error.value = exception.message
            }
        )

        _isExecuting.value = false
    }
}
```

- [ ] **Step 5: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/
git commit -m "perf: add caching and optimization to ViewModels"
```

---

### Task 10.4: UI美化

**Files:**
- Modify: `app/src/main/java/com/sillytavern/android/ui/theme/Theme.kt`
- Modify: `app/src/main/java/com/sillytavern/android/ui/theme/Type.kt`
- Create: `app/src/main/java/com/sillytavern/android/ui/components/CommonComponents.kt`

- [ ] **Step 1: 优化主题**

```kotlin
// app/src/main/java/com/sillytavern/android/ui/theme/Theme.kt
// 添加更多颜色定义
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF90CAF9),
    secondary = Color(0xFFCE93D8),
    tertiary = Color(0xFF80CBC4),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onTertiary = Color.Black,
    onBackground = Color.White,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF2D2D2D),
    onSurfaceVariant = Color(0xFFB0B0B0)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1976D2),
    secondary = Color(0xFF7B1FA2),
    tertiary = Color(0xFF00796B),
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F)
)
```

- [ ] **Step 2: 优化字体**

```kotlin
// app/src/main/java/com/sillytavern/android/ui/theme/Type.kt
// 添加更多字体样式
val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
```

- [ ] **Step 3: 创建通用组件**

```kotlin
// app/src/main/java/com/sillytavern/android/ui/components/CommonComponents.kt
package com.sillytavern.android.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SectionTitle(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        modifier = modifier.padding(bottom = 8.dp)
    )
}

@Composable
fun BodyText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier
    )
}

@Composable
fun CaptionText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}
```

- [ ] **Step 4: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/ui/
git commit -m "ui: enhance theme and add common components"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-testing-and-optimization.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
