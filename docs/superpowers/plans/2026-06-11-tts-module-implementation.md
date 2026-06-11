# TTS模块实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现TTS语音合成模块，支持系统TTS和在线TTS API

**Architecture:** 使用Android系统TTS引擎作为基础，可选集成在线TTS API

**Tech Stack:** Android TextToSpeech API, Kotlin Coroutines, Jetpack Compose

---

## 文件结构

```
app/src/main/java/com/sillytavern/android/tts/
├── data/
│   ├── local/
│   │   └── TtsSettings.kt
│   └── remote/
│       └── OnlineTtsApi.kt
├── domain/
│   ├── model/
│   │   └── TtsVoice.kt
│   ├── repository/
│   │   └── TtsRepository.kt
│   └── usecase/
│       └── SpeakTextUseCase.kt
└── presentation/
    ├── TtsViewModel.kt
    └── components/
        └── TtsControls.kt
```

---

## 任务分解

### Task 6.1: TTS数据层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/tts/data/local/TtsSettings.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/data/remote/OnlineTtsApi.kt`

- [ ] **Step 1: 创建TTS设置**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/data/local/TtsSettings.kt
package com.sillytavern.android.tts.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.ttsDataStore: DataStore<Preferences> by preferencesDataStore(name = "tts_settings")

class TtsSettings(private val context: Context) {
    companion object {
        private val VOICE_ID = stringPreferencesKey("voice_id")
        private val SPEECH_RATE = floatPreferencesKey("speech_rate")
        private val PITCH = floatPreferencesKey("pitch")
    }

    val voiceId: Flow<String?> = context.ttsDataStore.data.map { preferences ->
        preferences[VOICE_ID]
    }

    val speechRate: Flow<Float> = context.ttsDataStore.data.map { preferences ->
        preferences[SPEECH_RATE] ?: 1.0f
    }

    val pitch: Flow<Float> = context.ttsDataStore.data.map { preferences ->
        preferences[PITCH] ?: 1.0f
    }

    suspend fun setVoiceId(voiceId: String) {
        context.ttsDataStore.edit { preferences ->
            preferences[VOICE_ID] = voiceId
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.ttsDataStore.edit { preferences ->
            preferences[SPEECH_RATE] = rate
        }
    }

    suspend fun setPitch(pitch: Float) {
        context.ttsDataStore.edit { preferences ->
            preferences[PITCH] = pitch
        }
    }
}
```

- [ ] **Step 2: 创建在线TTS API接口**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/data/remote/OnlineTtsApi.kt
package com.sillytavern.android.tts.data.remote

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OnlineTtsApi {
    @POST("v1/audio/speech")
    suspend fun createSpeech(
        @Header("Authorization") authorization: String,
        @Body request: TtsRequest
    ): ResponseBody
}

data class TtsRequest(
    val model: String,
    val input: String,
    val voice: String,
    val response_format: String = "mp3",
    val speed: Float = 1.0f
)
```

- [ ] **Step 3: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/tts/data/
git commit -m "feat: add TTS data layer with settings and API"
```

---

### Task 6.2: TTS领域层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/model/TtsVoice.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/repository/TtsRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/usecase/SpeakTextUseCase.kt`

- [ ] **Step 1: 创建TTS语音模型**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/model/TtsVoice.kt
package com.sillytavern.android.tts.domain.model

data class TtsVoice(
    val id: String,
    val name: String,
    val language: String,
    val isOnline: Boolean = false
)
```

- [ ] **Step 2: 创建TTS仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/repository/TtsRepository.kt
package com.sillytavern.android.tts.domain.repository

import com.sillytavern.android.tts.domain.model.TtsVoice
import kotlinx.coroutines.flow.Flow

interface TtsRepository {
    fun getAvailableVoices(): Flow<List<TtsVoice>>
    suspend fun speak(text: String, voiceId: String?, rate: Float, pitch: Float)
    suspend fun stop()
    suspend fun isSpeaking(): Boolean
}
```

- [ ] **Step 3: 创建朗读用例**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/usecase/SpeakTextUseCase.kt
package com.sillytavern.android.tts.domain.usecase

import com.sillytavern.android.tts.domain.repository.TtsRepository

class SpeakTextUseCase(private val ttsRepository: TtsRepository) {
    suspend operator fun invoke(
        text: String,
        voiceId: String? = null,
        rate: Float = 1.0f,
        pitch: Float = 1.0f
    ) {
        ttsRepository.speak(text, voiceId, rate, pitch)
    }
}
```

- [ ] **Step 4: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/tts/domain/
git commit -m "feat: add TTS domain layer with models and use cases"
```

---

### Task 6.3: TTS展示层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/tts/presentation/TtsViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/presentation/components/TtsControls.kt`

- [ ] **Step 1: 创建TTS ViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/presentation/TtsViewModel.kt
package com.sillytavern.android.tts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.tts.domain.model.TtsVoice
import com.sillytavern.android.tts.domain.repository.TtsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TtsViewModel(
    private val ttsRepository: TtsRepository
) : ViewModel() {

    private val _voices = MutableStateFlow<List<TtsVoice>>(emptyList())
    val voices: StateFlow<List<TtsVoice>> = _voices.asStateFlow()

    private val _selectedVoice = MutableStateFlow<TtsVoice?>(null)
    val selectedVoice: StateFlow<TtsVoice?> = _selectedVoice.asStateFlow()

    private val _speechRate = MutableStateFlow(1.0f)
    val speechRate: StateFlow<Float> = _speechRate.asStateFlow()

    private val _pitch = MutableStateFlow(1.0f)
    val pitch: StateFlow<Float> = _pitch.asStateFlow()

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    init {
        loadVoices()
    }

    private fun loadVoices() {
        viewModelScope.launch {
            ttsRepository.getAvailableVoices().collect { voiceList ->
                _voices.value = voiceList
                if (_selectedVoice.value == null && voiceList.isNotEmpty()) {
                    _selectedVoice.value = voiceList.first()
                }
            }
        }
    }

    fun selectVoice(voice: TtsVoice) {
        _selectedVoice.value = voice
    }

    fun setSpeechRate(rate: Float) {
        _speechRate.value = rate.coerceIn(0.5f, 2.0f)
    }

    fun setPitch(pitch: Float) {
        _pitch.value = pitch.coerceIn(0.5f, 2.0f)
    }

    fun speak(text: String) {
        viewModelScope.launch {
            _isSpeaking.value = true
            ttsRepository.speak(
                text = text,
                voiceId = _selectedVoice.value?.id,
                rate = _speechRate.value,
                pitch = _pitch.value
            )
            _isSpeaking.value = false
        }
    }

    fun stop() {
        viewModelScope.launch {
            ttsRepository.stop()
            _isSpeaking.value = false
        }
    }
}
```

- [ ] **Step 2: 创建TTS控制组件**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/presentation/components/TtsControls.kt
package com.sillytavern.android.tts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TtsControls(
    speechRate: Float,
    pitch: Float,
    isSpeaking: Boolean,
    onSpeechRateChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onSpeakClick: () -> Unit,
    onStopClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "语音设置",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("语速: ${"%.1f".format(speechRate)}")
        Slider(
            value = speechRate,
            onValueChange = onSpeechRateChange,
            valueRange = 0.5f..2.0f,
            steps = 15
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("音调: ${"%.1f".format(pitch)}")
        Slider(
            value = pitch,
            onValueChange = onPitchChange,
            valueRange = 0.5f..2.0f,
            steps = 15
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = if (isSpeaking) onStopClick else onSpeakClick
            ) {
                Icon(
                    imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                    contentDescription = if (isSpeaking) "停止" else "朗读"
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isSpeaking) "正在朗读..." else "点击朗读",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
```

- [ ] **Step 3: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/tts/presentation/
git commit -m "feat: add TTS presentation layer with ViewModel and controls"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-tts-module-implementation.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
