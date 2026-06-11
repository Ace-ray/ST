# 视觉小说模式实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现视觉小说模式，支持立绘显示、背景图片、对话框样式和BGM/音效

**Architecture:** 使用Jetpack Compose构建视觉小说UI，支持角色立绘、背景和对话框

**Tech Stack:** Kotlin, Jetpack Compose, Coil for image loading, ExoPlayer for audio

---

## 文件结构

```
app/src/main/java/com/sillytavern/android/vn/
├── data/
│   └── local/
│       └── VnSettings.kt
├── domain/
│   ├── model/
│   │   ├── CharacterSprite.kt
│   │   ├── Background.kt
│   │   └── Dialogue.kt
│   └── repository/
│       └── VnRepository.kt
└── presentation/
    ├── VnScreen.kt
    ├── VnViewModel.kt
    └── components/
        ├── CharacterSpriteView.kt
        ├── BackgroundView.kt
        ├── DialogueBox.kt
        └── BgmControls.kt
```

---

## 任务分解

### Task 8.1: 视觉小说数据层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/vn/data/local/VnSettings.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/domain/model/CharacterSprite.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/domain/model/Background.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/domain/model/Dialogue.kt`

- [ ] **Step 1: 创建VN设置**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/data/local/VnSettings.kt
package com.sillytavern.android.vn.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.vnDataStore: DataStore<Preferences> by preferencesDataStore(name = "vn_settings")

class VnSettings(private val context: Context) {
    companion object {
        private val DIALOGUE_BOX_OPACITY = floatPreferencesKey("dialogue_box_opacity")
        private val DIALOGUE_BOX_POSITION = stringPreferencesKey("dialogue_box_position")
        private val BGM_VOLUME = floatPreferencesKey("bgm_volume")
        private val SFX_VOLUME = floatPreferencesKey("sfx_volume")
    }

    val dialogueBoxOpacity: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[DIALOGUE_BOX_OPACITY] ?: 0.8f
    }

    val dialogueBoxPosition: Flow<String> = context.vnDataStore.data.map { preferences ->
        preferences[DIALOGUE_BOX_POSITION] ?: "bottom"
    }

    val bgmVolume: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[BGM_VOLUME] ?: 0.7f
    }

    val sfxVolume: Flow<Float> = context.vnDataStore.data.map { preferences ->
        preferences[SFX_VOLUME] ?: 1.0f
    }

    suspend fun setDialogueBoxOpacity(opacity: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[DIALOGUE_BOX_OPACITY] = opacity.coerceIn(0f, 1f)
        }
    }

    suspend fun setDialogueBoxPosition(position: String) {
        context.vnDataStore.edit { preferences ->
            preferences[DIALOGUE_BOX_POSITION] = position
        }
    }

    suspend fun setBgmVolume(volume: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[BGM_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }

    suspend fun setSfxVolume(volume: Float) {
        context.vnDataStore.edit { preferences ->
            preferences[SFX_VOLUME] = volume.coerceIn(0f, 1f)
        }
    }
}
```

- [ ] **Step 2: 创建角色立绘模型**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/domain/model/CharacterSprite.kt
package com.sillytavern.android.vn.domain.model

data class CharacterSprite(
    val id: Long = 0,
    val characterId: Long,
    val name: String,
    val imageUrl: String,
    val expression: String = "default",
    val position: SpritePosition = SpritePosition.CENTER
)

enum class SpritePosition {
    LEFT, CENTER, RIGHT
}
```

- [ ] **Step 3: 创建背景模型**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/domain/model/Background.kt
package com.sillytavern.android.vn.domain.model

data class Background(
    val id: Long = 0,
    val name: String,
    val imageUrl: String,
    val transition: BackgroundTransition = BackgroundTransition.FADE
)

enum class BackgroundTransition {
    FADE, CUT, SLIDE_LEFT, SLIDE_RIGHT
}
```

- [ ] **Step 4: 创建对话模型**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/domain/model/Dialogue.kt
package com.sillytavern.android.vn.domain.model

data class Dialogue(
    val id: Long = 0,
    val characterName: String,
    val text: String,
    val voiceUrl: String? = null,
    val sprites: List<CharacterSprite> = emptyList(),
    val background: Background? = null,
    val bgmUrl: String? = null,
    val sfxUrls: List<String> = emptyList()
)
```

- [ ] **Step 5: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/vn/data/ app/src/main/java/com/sillytavern/android/vn/domain/model/
git commit -m "feat: add visual novel data layer with settings and models"
```

---

### Task 8.2: 视觉小说展示层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/VnScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/VnViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/components/CharacterSpriteView.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/components/BackgroundView.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/components/DialogueBox.kt`
- Create: `app/src/main/java/com/sillytavern/android/vn/presentation/components/BgmControls.kt`

- [ ] **Step 1: 创建VN ViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/VnViewModel.kt
package com.sillytavern.android.vn.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.vn.domain.model.Background
import com.sillytavern.android.vn.domain.model.CharacterSprite
import com.sillytavern.android.vn.domain.model.Dialogue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class VnViewModel : ViewModel() {

    private val _currentDialogue = MutableStateFlow<Dialogue?>(null)
    val currentDialogue: StateFlow<Dialogue?> = _currentDialogue.asStateFlow()

    private val _sprites = MutableStateFlow<List<CharacterSprite>>(emptyList())
    val sprites: StateFlow<List<CharacterSprite>> = _sprites.asStateFlow()

    private val _background = MutableStateFlow<Background?>(null)
    val background: StateFlow<Background?> = _background.asStateFlow()

    private val _isBgmPlaying = MutableStateFlow(false)
    val isBgmPlaying: StateFlow<Boolean> = _isBgmPlaying.asStateFlow()

    private val _dialogueIndex = MutableStateFlow(0)
    val dialogueIndex: StateFlow<Int> = _dialogueIndex.asStateFlow()

    private val dialogues = mutableListOf<Dialogue>()

    fun loadDialogues(newDialogues: List<Dialogue>) {
        dialogues.clear()
        dialogues.addAll(newDialogues)
        _dialogueIndex.value = 0
        if (dialogues.isNotEmpty()) {
            showDialogue(0)
        }
    }

    fun nextDialogue() {
        val nextIndex = _dialogueIndex.value + 1
        if (nextIndex < dialogues.size) {
            showDialogue(nextIndex)
        }
    }

    fun previousDialogue() {
        val prevIndex = _dialogueIndex.value - 1
        if (prevIndex >= 0) {
            showDialogue(prevIndex)
        }
    }

    private fun showDialogue(index: _dialogueIndex.value) {
        _dialogueIndex.value = index
        val dialogue = dialogues[index]
        _currentDialogue.value = dialogue
        _sprites.value = dialogue.sprites
        dialogue.background?.let { _background.value = it }
    }

    fun toggleBgm() {
        _isBgmPlaying.value = !_isBgmPlaying.value
    }
}
```

- [ ] **Step 2: 创建角色立绘视图**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/components/CharacterSpriteView.kt
package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sillytavern.android.vn.domain.model.CharacterSprite
import com.sillytavern.android.vn.domain.model.SpritePosition

@Composable
fun CharacterSpriteView(
    sprite: CharacterSprite,
    modifier: Modifier = Modifier
) {
    val alignment = when (sprite.position) {
        SpritePosition.LEFT -> Alignment.BottomStart
        SpritePosition.CENTER -> Alignment.BottomCenter
        SpritePosition.RIGHT -> Alignment.BottomEnd
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = alignment
    ) {
        AsyncImage(
            model = sprite.imageUrl,
            contentDescription = sprite.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.7f)
        )
    }
}
```

- [ ] **Step 3: 创建背景视图**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/components/BackgroundView.kt
package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.sillytavern.android.vn.domain.model.Background

@Composable
fun BackgroundView(
    background: Background,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = background.imageUrl,
        contentDescription = background.name,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize()
    )
}
```

- [ ] **Step 4: 创建对话框**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/components/DialogueBox.kt
package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sillytavern.android.vn.domain.model.Dialogue

@Composable
fun DialogueBox(
    dialogue: Dialogue,
    opacity: Float = 0.8f,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(opacity)
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            Text(
                text = dialogue.characterName,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = dialogue.text,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}
```

- [ ] **Step 5: 创建BGM控制组件**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/components/BgmControls.kt
package com.sillytavern.android.vn.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BgmControls(
    isPlaying: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.MusicNote else Icons.Default.MusicOff,
                contentDescription = if (isPlaying) "暂停BGM" else "播放BGM"
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isPlaying) "BGM播放中" else "BGM已暂停",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
```

- [ ] **Step 6: 创建VN屏幕**

```kotlin
// app/src/main/java/com/sillytavern/android/vn/presentation/VnScreen.kt
package com.sillytavern.android.vn.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.vn.presentation.components.BackgroundView
import com.sillytavern.android.vn.presentation.components.BgmControls
import com.sillytavern.android.vn.presentation.components.CharacterSpriteView
import com.sillytavern.android.vn.presentation.components.DialogueBox

@Composable
fun VnScreen(
    viewModel: VnViewModel,
    modifier: Modifier = Modifier
) {
    val currentDialogue by viewModel.currentDialogue.collectAsState()
    val sprites by viewModel.sprites.collectAsState()
    val background by viewModel.background.collectAsState()
    val isBgmPlaying by viewModel.isBgmPlaying.collectAsState()

    Box(modifier = modifier.fillMaxSize()) {
        // Background
        background?.let { bg ->
            BackgroundView(background = bg)
        }

        // Character sprites
        sprites.forEach { sprite ->
            CharacterSpriteView(sprite = sprite)
        }

        // Dialogue box
        currentDialogue?.let { dialogue ->
            DialogueBox(
                dialogue = dialogue,
                onClick = { viewModel.nextDialogue() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }

        // BGM controls
        BgmControls(
            isPlaying = isBgmPlaying,
            onToggle = { viewModel.toggleBgm() },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}
```

- [ ] **Step 7: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/vn/presentation/
git commit -m "feat: add visual novel presentation layer with ViewModel and UI"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-visual-novel-mode-implementation.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
