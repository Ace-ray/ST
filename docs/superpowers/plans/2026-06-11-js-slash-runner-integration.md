# JS-Slash-Runner集成实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现JS-Slash-Runner（酒馆助手）集成，支持在Android应用中执行自定义JavaScript代码

**Architecture:** 使用WebView作为JavaScript执行环境，提供安全的API沙箱

**Tech Stack:** Kotlin, WebView, JavaScript, Coroutines

---

## 文件结构

```
app/src/main/java/com/sillytavern/android/runner/
├── data/
│   ├── local/
│   │   └── ScriptStorage.kt
│   └── remote/
│       └── ScriptApi.kt
├── domain/
│   ├── model/
│   │   └── Script.kt
│   ├── repository/
│   │   └── ScriptRepository.kt
│   └── usecase/
│       ├── ExecuteScriptUseCase.kt
│       └── ManageScriptsUseCase.kt
└── presentation/
    ├── RunnerScreen.kt
    ├── RunnerViewModel.kt
    └── components/
        ├── ScriptEditor.kt
        ├── ScriptConsole.kt
        └── WebViewContainer.kt
```

---

## 任务分解

### Task 9.1: JS-Slash-Runner数据层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/runner/data/local/ScriptStorage.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/data/remote/ScriptApi.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/domain/model/Script.kt`

- [ ] **Step 1: 创建脚本存储**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/data/local/ScriptStorage.kt
package com.sillytavern.android.runner.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ScriptStorage(private val context: Context) {
    private val scriptsDir: File
        get() = File(context.filesDir, "scripts").also { it.mkdirs() }

    suspend fun saveScript(name: String, content: String) = withContext(Dispatchers.IO) {
        File(scriptsDir, name).writeText(content)
    }

    suspend fun loadScript(name: String): String? = withContext(Dispatchers.IO) {
        val file = File(scriptsDir, name)
        if (file.exists()) file.readText() else null
    }

    suspend fun deleteScript(name: String) = withContext(Dispatchers.IO) {
        File(scriptsDir, name).delete()
    }

    suspend fun listScripts(): List<String> = withContext(Dispatchers.IO) {
        scriptsDir.listFiles()?.map { it.name } ?: emptyList()
    }
}
```

- [ ] **Step 2: 创建脚本API**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/data/remote/ScriptApi.kt
package com.sillytavern.android.runner.data.remote

import okhttp3.ResponseBody
import retrofit2.http.GET
import retrofit2.http.Url

interface ScriptApi {
    @GET
    suspend fun downloadScript(@Url url: String): ResponseBody
}
```

- [ ] **Step 3: 创建脚本模型**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/domain/model/Script.kt
package com.sillytavern.android.runner.domain.model

data class Script(
    val name: String,
    val content: String,
    val isEnabled: Boolean = true,
    val category: ScriptCategory = ScriptCategory.GLOBAL
)

enum class ScriptCategory {
    GLOBAL, CHARACTER, CONVERSATION
}
```

- [ ] **Step 4: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/runner/data/ app/src/main/java/com/sillytavern/android/runner/domain/model/
git commit -m "feat: add JS-Slash-Runner data layer with storage and models"
```

---

### Task 9.2: JS-Slash-Runner领域层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/runner/domain/repository/ScriptRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/domain/usecase/ExecuteScriptUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/domain/usecase/ManageScriptsUseCase.kt`

- [ ] **Step 1: 创建脚本仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/domain/repository/ScriptRepository.kt
package com.sillytavern.android.runner.domain.repository

import com.sillytavern.android.runner.domain.model.Script
import kotlinx.coroutines.flow.Flow

interface ScriptRepository {
    fun getAllScripts(): Flow<List<Script>>
    suspend fun getScript(name: String): Script?
    suspend fun saveScript(script: Script)
    suspend fun deleteScript(name: String)
    suspend fun executeScript(name: String, context: Map<String, Any>): String
}
```

- [ ] **Step 2: 创建执行脚本用例**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/domain/usecase/ExecuteScriptUseCase.kt
package com.sillytavern.android.runner.domain.usecase

import com.sillytavern.android.runner.domain.repository.ScriptRepository

class ExecuteScriptUseCase(private val scriptRepository: ScriptRepository) {
    suspend operator fun invoke(
        scriptName: String,
        context: Map<String, Any> = emptyMap()
    ): Result<String> {
        return try {
            val result = scriptRepository.executeScript(scriptName, context)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

- [ ] **Step 3: 创建管理脚本用例**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/domain/usecase/ManageScriptsUseCase.kt
package com.sillytavern.android.runner.domain.usecase

import com.sillytavern.android.runner.domain.model.Script
import com.sillytavern.android.runner.domain.repository.ScriptRepository
import kotlinx.coroutines.flow.Flow

class ManageScriptsUseCase(private val scriptRepository: ScriptRepository) {
    fun getAllScripts(): Flow<List<Script>> {
        return scriptRepository.getAllScripts()
    }

    suspend fun saveScript(script: Script) {
        scriptRepository.saveScript(script)
    }

    suspend fun deleteScript(name: String) {
        scriptRepository.deleteScript(name)
    }
}
```

- [ ] **Step 4: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/runner/domain/repository/ app/src/main/java/com/sillytavern/android/runner/domain/usecase/
git commit -m "feat: add JS-Slash-Runner domain layer with repository and use cases"
```

---

### Task 9.3: JS-Slash-Runner展示层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/runner/presentation/RunnerScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/presentation/RunnerViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/presentation/components/ScriptEditor.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/presentation/components/ScriptConsole.kt`
- Create: `app/src/main/java/com/sillytavern/android/runner/presentation/components/WebViewContainer.kt`

- [ ] **Step 1: 创建Runner ViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/presentation/RunnerViewModel.kt
package com.sillytavern.android.runner.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.runner.domain.model.Script
import com.sillytavern.android.runner.domain.usecase.ExecuteScriptUseCase
import com.sillytavern.android.runner.domain.usecase.ManageScriptsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RunnerViewModel(
    private val executeScriptUseCase: ExecuteScriptUseCase,
    private val manageScriptsUseCase: ManageScriptsUseCase
) : ViewModel() {

    private val _scripts = MutableStateFlow<List<Script>>(emptyList())
    val scripts: StateFlow<List<Script>> = _scripts.asStateFlow()

    private val _selectedScript = MutableStateFlow<Script?>(null)
    val selectedScript: StateFlow<Script?> = _selectedScript.asStateFlow()

    private val _consoleOutput = MutableStateFlow<String>("")
    val consoleOutput: StateFlow<String> = _consoleOutput.asStateFlow()

    private val _isExecuting = MutableStateFlow(false)
    val isExecuting: StateFlow<Boolean> = _isExecuting.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadScripts()
    }

    private fun loadScripts() {
        viewModelScope.launch {
            manageScriptsUseCase.getAllScripts().collect { scriptList ->
                _scripts.value = scriptList
            }
        }
    }

    fun selectScript(script: Script) {
        _selectedScript.value = script
    }

    fun executeScript(scriptName: String) {
        viewModelScope.launch {
            _isExecuting.value = true
            _error.value = null
            _consoleOutput.value = ""

            val result = executeScriptUseCase(scriptName)
            result.fold(
                onSuccess = { output ->
                    _consoleOutput.value = output
                },
                onFailure = { exception ->
                    _error.value = exception.message
                }
            )

            _isExecuting.value = false
        }
    }

    fun saveScript(script: Script) {
        viewModelScope.launch {
            manageScriptsUseCase.saveScript(script)
        }
    }

    fun deleteScript(name: String) {
        viewModelScope.launch {
            manageScriptsUseCase.deleteScript(name)
            if (_selectedScript.value?.name == name) {
                _selectedScript.value = null
            }
        }
    }

    fun clearConsole() {
        _consoleOutput.value = ""
        _error.value = null
    }
}
```

- [ ] **Step 2: 创建脚本编辑器组件**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/presentation/components/ScriptEditor.kt
package com.sillytavern.android.runner.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.sillytavern.android.runner.domain.model.Script

@Composable
fun ScriptEditor(
    script: Script?,
    onScriptChange: (Script) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "脚本编辑器",
            style = MaterialTheme.typography.titleMedium
        )

        if (script != null) {
            OutlinedTextField(
                value = script.content,
                onValueChange = { onScriptChange(script.copy(content = it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(vertical = 8.dp),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Monospace
                )
            )
        } else {
            Text(
                text = "选择一个脚本进行编辑",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}
```

- [ ] **Step 3: 创建脚本控制台组件**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/presentation/components/ScriptConsole.kt
package com.sillytavern.android.runner.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp

@Composable
fun ScriptConsole(
    output: String,
    error: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "控制台",
            style = MaterialTheme.typography.titleMedium
        )

        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color.Black.copy(alpha = 0.1f))
                .verticalScroll(scrollState)
                .padding(8.dp)
        ) {
            if (output.isNotEmpty()) {
                Text(
                    text = output,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (error != null) {
                Text(
                    text = "错误: $error",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = FontFamily.Monospace
                    ),
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (output.isEmpty() && error == null) {
                Text(
                    text = "等待执行...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

- [ ] **Step 4: 创建WebView容器组件**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/presentation/components/WebViewContainer.kt
package com.sillytavern.android.runner.presentation.components

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun WebViewContainer(
    url: String,
    modifier: androidx.compose.ui.Modifier = androidx.compose.ui.Modifier
) {
    AndroidView(
        factory = { context ->
            WebView(context).apply {
                webViewClient = WebViewClient()
                settings.javaScriptEnabled = true
                loadUrl(url)
            }
        },
        modifier = modifier
    )
}
```

- [ ] **Step 5: 创建Runner屏幕**

```kotlin
// app/src/main/java/com/sillytavern/android/runner/presentation/RunnerScreen.kt
package com.sillytavern.android.runner.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.sillytavern.android.runner.presentation.components.ScriptConsole
import com.sillytavern.android.runner.presentation.components.ScriptEditor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RunnerScreen(
    viewModel: RunnerViewModel,
    modifier: Modifier = Modifier
) {
    val selectedScript by viewModel.selectedScript.collectAsState()
    val consoleOutput by viewModel.consoleOutput.collectAsState()
    val error by viewModel.error.collectAsState()
    val isExecuting by viewModel.isExecuting.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("脚本运行器") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedScript?.let { viewModel.executeScript(it.name) }
                },
                enabled = selectedScript != null && !isExecuting
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "执行脚本")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ScriptEditor(
                script = selectedScript,
                onScriptChange = { viewModel.saveScript(it) }
            )

            ScriptConsole(
                output = consoleOutput,
                error = error
            )
        }
    }
}
```

- [ ] **Step 6: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/runner/presentation/
git commit -m "feat: add JS-Slash-Runner presentation layer with ViewModel and UI"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-js-slash-runner-integration.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
