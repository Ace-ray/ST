# 附加功能实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 添加更多功能，包括图像生成、更多TTS引擎、角色管理、对话导出等

**Architecture:** 扩展现有模块，添加新功能

**Tech Stack:** Kotlin, Jetpack Compose, Room, Retrofit, Coroutines

---

## 任务分解

### Task 11.1: 添加图像生成功能

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/image/data/remote/ImageGenerationApi.kt`
- Create: `app/src/main/java/com/sillytavern/android/image/domain/model/GeneratedImage.kt`
- Create: `app/src/main/java/com/sillytavern/android/image/domain/repository/ImageRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/image/domain/usecase/GenerateImageUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/image/presentation/ImageViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/image/presentation/ImageScreen.kt`

- [ ] **Step 1: 创建图像生成API**

```kotlin
// app/src/main/java/com/sillytavern/android/image/data/remote/ImageGenerationApi.kt
package com.sillytavern.android.image.data.remote

import okhttp3.ResponseBody
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ImageGenerationApi {
    @POST("v1/images/generations")
    suspend fun generateImage(
        @Header("Authorization") authorization: String,
        @Body request: ImageGenerationRequest
    ): ImageGenerationResponse
}

data class ImageGenerationRequest(
    val prompt: String,
    val n: Int = 1,
    val size: String = "1024x1024",
    val response_format: String = "url"
)

data class ImageGenerationResponse(
    val created: Long,
    val data: List<ImageData>
)

data class ImageData(
    val url: String?,
    val b64_json: String?
)
```

- [ ] **Step 2: 创建图像模型**

```kotlin
// app/src/main/java/com/sillytavern/android/image/domain/model/GeneratedImage.kt
package com.sillytavern.android.image.domain.model

data class GeneratedImage(
    val id: Long = 0,
    val prompt: String,
    val imageUrl: String,
    val createdAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 3: 创建图像仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/image/domain/repository/ImageRepository.kt
package com.sillytavern.android.image.domain.repository

import com.sillytavern.android.image.domain.model.GeneratedImage
import kotlinx.coroutines.flow.Flow

interface ImageRepository {
    fun getGeneratedImages(): Flow<List<GeneratedImage>>
    suspend fun generateImage(prompt: String): GeneratedImage
    suspend fun deleteImage(image: GeneratedImage)
}
```

- [ ] **Step 4: 创建图像生成用例**

```kotlin
// app/src/main/java/com/sillytavern/android/image/domain/usecase/GenerateImageUseCase.kt
package com.sillytavern.android.image.domain.usecase

import com.sillytavern.android.image.domain.model.GeneratedImage
import com.sillytavern.android.image.domain.repository.ImageRepository

class GenerateImageUseCase(private val imageRepository: ImageRepository) {
    suspend operator fun invoke(prompt: String): Result<GeneratedImage> {
        return try {
            val image = imageRepository.generateImage(prompt)
            Result.success(image)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

- [ ] **Step 5: 创建ImageViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/image/presentation/ImageViewModel.kt
package com.sillytavern.android.image.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.image.domain.model.GeneratedImage
import com.sillytavern.android.image.domain.repository.ImageRepository
import com.sillytavern.android.image.domain.usecase.GenerateImageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ImageViewModel(
    private val generateImageUseCase: GenerateImageUseCase,
    private val imageRepository: ImageRepository
) : ViewModel() {

    private val _images = MutableStateFlow<List<GeneratedImage>>(emptyList())
    val images: StateFlow<List<GeneratedImage>> = _images.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadImages()
    }

    private fun loadImages() {
        viewModelScope.launch {
            imageRepository.getGeneratedImages().collect { imageList ->
                _images.value = imageList
            }
        }
    }

    fun generateImage(prompt: String) {
        viewModelScope.launch {
            _isGenerating.value = true
            _error.value = null

            val result = generateImageUseCase(prompt)
            result.fold(
                onSuccess = { image ->
                    // Image will be added via the Flow
                },
                onFailure = { exception ->
                    _error.value = exception.message
                }
            )

            _isGenerating.value = false
        }
    }

    fun deleteImage(image: GeneratedImage) {
        viewModelScope.launch {
            imageRepository.deleteImage(image)
        }
    }

    fun clearError() {
        _error.value = null
    }
}
```

- [ ] **Step 6: 创建ImageScreen**

```kotlin
// app/src/main/java/com/sillytavern/android/image/presentation/ImageScreen.kt
package com.sillytavern.android.image.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sillytavern.android.image.domain.model.GeneratedImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageScreen(
    viewModel: ImageViewModel,
    modifier: Modifier = Modifier
) {
    val images by viewModel.images.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val error by viewModel.error.collectAsState()
    var prompt by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("图像生成") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.generateImage(prompt) },
                enabled = prompt.isNotBlank() && !isGenerating
            ) {
                Icon(Icons.Default.Add, contentDescription = "生成图像")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                label = { Text("输入提示词") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )

            if (isGenerating) {
                Text(
                    text = "生成中...",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            }

            if (error != null) {
                Text(
                    text = "错误: $error",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(16.dp)
                )
            }

            LazyColumn {
                items(images) { image ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        Column {
                            AsyncImage(
                                model = image.imageUrl,
                                contentDescription = image.prompt,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = image.prompt,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
```

- [ ] **Step 7: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/image/
git commit -m "feat: add image generation feature"
```

---

### Task 11.2: 添加更多TTS引擎

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/tts/data/remote/OnlineTtsApi.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/model/TtsEngine.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/repository/TtsEngineRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/domain/usecase/GetTtsEnginesUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/tts/presentation/components/TtsEngineSelector.kt`

- [ ] **Step 1: 创建在线TTS API**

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

- [ ] **Step 2: 创建TTS引擎模型**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/model/TtsEngine.kt
package com.sillytavern.android.tts.domain.model

data class TtsEngine(
    val id: String,
    val name: String,
    val type: TtsEngineType,
    val isAvailable: Boolean = true
)

enum class TtsEngineType {
    SYSTEM, ONLINE, CUSTOM
}
```

- [ ] **Step 3: 创建TTS引擎仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/repository/TtsEngineRepository.kt
package com.sillytavern.android.tts.domain.repository

import com.sillytavern.android.tts.domain.model.TtsEngine
import kotlinx.coroutines.flow.Flow

interface TtsEngineRepository {
    fun getAvailableEngines(): Flow<List<TtsEngine>>
    suspend fun getEngineById(id: String): TtsEngine?
    suspend fun setSelectedEngine(engineId: String)
    suspend fun getSelectedEngine(): TtsEngine?
}
```

- [ ] **Step 4: 创建获取TTS引擎用例**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/domain/usecase/GetTtsEnginesUseCase.kt
package com.sillytavern.android.tts.domain.usecase

import com.sillytavern.android.tts.domain.model.TtsEngine
import com.sillytavern.android.tts.domain.repository.TtsEngineRepository
import kotlinx.coroutines.flow.Flow

class GetTtsEnginesUseCase(private val ttsEngineRepository: TtsEngineRepository) {
    operator fun invoke(): Flow<List<TtsEngine>> {
        return ttsEngineRepository.getAvailableEngines()
    }
}
```

- [ ] **Step 5: 创建TTS引擎选择器组件**

```kotlin
// app/src/main/java/com/sillytavern/android/tts/presentation/components/TtsEngineSelector.kt
package com.sillytavern.android.tts.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.tts.domain.model.TtsEngine

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TtsEngineSelector(
    engines: List<TtsEngine>,
    selectedEngine: TtsEngine?,
    onEngineSelected: (TtsEngine) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "TTS引擎",
            style = MaterialTheme.typography.titleMedium
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedEngine?.name ?: "选择TTS引擎",
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                engines.forEach { engine ->
                    DropdownMenuItem(
                        text = { Text(engine.name) },
                        onClick = {
                            onEngineSelected(engine)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 6: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/tts/
git commit -m "feat: add multiple TTS engine support"
```

---

### Task 11.3: 添加角色管理功能

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/character/data/local/dao/CharacterDao.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/data/local/entity/CharacterEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/domain/model/Character.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/domain/repository/CharacterRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/domain/usecase/GetCharactersUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/domain/usecase/CreateCharacterUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/presentation/CharacterViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/presentation/CharacterScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/presentation/components/CharacterCard.kt`
- Create: `app/src/main/java/com/sillytavern/android/character/presentation/components/CharacterEditor.kt`

- [ ] **Step 1: 创建Character实体**

```kotlin
// app/src/main/java/com/sillytavern/android/character/data/local/entity/CharacterEntity.kt
package com.sillytavern.android.character.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val personality: String,
    val scenario: String,
    val firstMessage: String,
    val avatarUri: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 2: 创建CharacterDao**

```kotlin
// app/src/main/java/com/sillytavern/android/character/data/local/dao/CharacterDao.kt
package com.sillytavern.android.character.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.character.data.local.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterDao {
    @Query("SELECT * FROM characters ORDER BY updatedAt DESC")
    fun getAllCharacters(): Flow<List<CharacterEntity>>

    @Query("SELECT * FROM characters WHERE id = :id")
    suspend fun getCharacterById(id: Long): CharacterEntity?

    @Query("SELECT * FROM characters WHERE name LIKE '%' || :query || '%'")
    fun searchCharacters(query: String): Flow<List<CharacterEntity>>

    @Insert
    suspend fun insertCharacter(character: CharacterEntity): Long

    @Update
    suspend fun updateCharacter(character: CharacterEntity)

    @Delete
    suspend fun deleteCharacter(character: CharacterEntity)

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun deleteCharacterById(id: Long)
}
```

- [ ] **Step 3: 创建Character模型**

```kotlin
// app/src/main/java/com/sillytavern/android/character/domain/model/Character.kt
package com.sillytavern.android.character.domain.model

data class Character(
    val id: Long = 0,
    val name: String,
    val description: String,
    val personality: String,
    val scenario: String,
    val firstMessage: String,
    val avatarUri: String? = null
)
```

- [ ] **Step 4: 创建CharacterRepository接口**

```kotlin
// app/src/main/java/com/sillytavern/android/character/domain/repository/CharacterRepository.kt
package com.sillytavern.android.character.domain.repository

import com.sillytavern.android.character.domain.model.Character
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<Character>>
    suspend fun getCharacterById(id: Long): Character?
    fun searchCharacters(query: String): Flow<List<Character>>
    suspend fun createCharacter(character: Character): Long
    suspend fun updateCharacter(character: Character)
    suspend fun deleteCharacter(character: Character)
    suspend fun deleteCharacterById(id: Long)
}
```

- [ ] **Step 5: 创建用例**

```kotlin
// app/src/main/java/com/sillytavern/android/character/domain/usecase/GetCharactersUseCase.kt
package com.sillytavern.android.character.domain.usecase

import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow

class GetCharactersUseCase(private val characterRepository: CharacterRepository) {
    operator fun invoke(): Flow<List<Character>> {
        return characterRepository.getAllCharacters()
    }
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/character/domain/usecase/CreateCharacterUseCase.kt
package com.sillytavern.android.character.domain.usecase

import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository

class CreateCharacterUseCase(private val characterRepository: CharacterRepository) {
    suspend operator fun invoke(character: Character): Long {
        return characterRepository.createCharacter(character)
    }
}
```

- [ ] **Step 6: 创建CharacterViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/character/presentation/CharacterViewModel.kt
package com.sillytavern.android.character.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.character.domain.model.Character
import com.sillytavern.android.character.domain.repository.CharacterRepository
import com.sillytavern.android.character.domain.usecase.CreateCharacterUseCase
import com.sillytavern.android.character.domain.usecase.GetCharactersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CharacterViewModel(
    private val getCharactersUseCase: GetCharactersUseCase,
    private val createCharacterUseCase: CreateCharacterUseCase,
    private val characterRepository: CharacterRepository
) : ViewModel() {

    private val _characters = MutableStateFlow<List<Character>>(emptyList())
    val characters: StateFlow<List<Character>> = _characters.asStateFlow()

    private val _selectedCharacter = MutableStateFlow<Character?>(null)
    val selectedCharacter: StateFlow<Character?> = _selectedCharacter.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        loadCharacters()
    }

    private fun loadCharacters() {
        viewModelScope.launch {
            _isLoading.value = true
            getCharactersUseCase().collect { characterList ->
                _characters.value = characterList
                _isLoading.value = false
            }
        }
    }

    fun selectCharacter(character: Character) {
        _selectedCharacter.value = character
    }

    fun createCharacter(name: String, description: String, personality: String, scenario: String, firstMessage: String) {
        viewModelScope.launch {
            val character = Character(
                name = name,
                description = description,
                personality = personality,
                scenario = scenario,
                firstMessage = firstMessage
            )
            createCharacterUseCase(character)
        }
    }

    fun deleteCharacter(character: Character) {
        viewModelScope.launch {
            characterRepository.deleteCharacter(character)
            if (_selectedCharacter.value?.id == character.id) {
                _selectedCharacter.value = null
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}
```

- [ ] **Step 7: 创建CharacterCard组件**

```kotlin
// app/src/main/java/com/sillytavern/android/character/presentation/components/CharacterCard.kt
package com.sillytavern.android.character.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.character.domain.model.Character

@Composable
fun CharacterCard(
    character: Character,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = character.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

- [ ] **Step 8: 创建CharacterEditor组件**

```kotlin
// app/src/main/java/com/sillytavern/android/character/presentation/components/CharacterEditor.kt
package com.sillytavern.android.character.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.character.domain.model.Character

@Composable
fun CharacterEditor(
    character: Character?,
    onCharacterChange: (Character) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "角色编辑器",
            style = MaterialTheme.typography.titleMedium
        )

        if (character != null) {
            OutlinedTextField(
                value = character.name,
                onValueChange = { onCharacterChange(character.copy(name = it)) },
                label = { Text("名称") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.description,
                onValueChange = { onCharacterChange(character.copy(description = it)) },
                label = { Text("描述") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.personality,
                onValueChange = { onCharacterChange(character.copy(personality = it)) },
                label = { Text("性格") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.scenario,
                onValueChange = { onCharacterChange(character.copy(scenario = it)) },
                label = { Text("场景") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            OutlinedTextField(
                value = character.firstMessage,
                onValueChange = { onCharacterChange(character.copy(firstMessage = it)) },
                label = { Text("第一条消息") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                minLines = 3
            )
        } else {
            Text(
                text = "选择一个角色进行编辑",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}
```

- [ ] **Step 9: 创建CharacterScreen**

```kotlin
// app/src/main/java/com/sillytavern/android/character/presentation/CharacterScreen.kt
package com.sillytavern.android.character.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import com.sillytavern.android.character.presentation.components.CharacterCard
import com.sillytavern.android.character.presentation.components.CharacterEditor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterScreen(
    viewModel: CharacterViewModel,
    modifier: Modifier = Modifier
) {
    val characters by viewModel.characters.collectAsState()
    val selectedCharacter by viewModel.selectedCharacter.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("角色管理") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.createCharacter("新角色", "描述", "性格", "场景", "第一条消息") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "创建角色")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading) {
                Text(
                    text = "加载中...",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp)
                )
            } else {
                LazyColumn {
                    items(characters) { character ->
                        CharacterCard(
                            character = character,
                            onClick = { viewModel.selectCharacter(character) }
                        )
                    }
                }
            }

            CharacterEditor(
                character = selectedCharacter,
                onCharacterChange = { /* Handle character changes */ }
            )
        }
    }
}
```

- [ ] **Step 10: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/character/
git commit -m "feat: add character management feature"
```

---

### Task 11.4: 添加对话导出功能

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/export/data/ExportRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/export/domain/model/ExportFormat.kt`
- Create: `app/src/main/java/com/sillytavern/android/export/domain/usecase/ExportConversationUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/export/presentation/ExportViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/export/presentation/ExportScreen.kt`

- [ ] **Step 1: 创建导出格式模型**

```kotlin
// app/src/main/java/com/sillytavern/android/export/domain/model/ExportFormat.kt
package com.sillytavern.android.export.domain.model

enum class ExportFormat {
    JSON, MARKDOWN, TXT, CSV
}
```

- [ ] **Step 2: 创建导出仓库**

```kotlin
// app/src/main/java/com/sillytavern/android/export/data/ExportRepository.kt
package com.sillytavern.android.export.data

import android.content.Context
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

class ExportRepository(private val context: Context) {
    suspend fun exportConversation(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ): File = withContext(Dispatchers.IO) {
        val fileName = "conversation_$conversationId.${format.name.lowercase()}"
        val file = File(context.getExternalFilesDir(null), fileName)

        when (format) {
            ExportFormat.JSON -> exportAsJson(file, messages)
            ExportFormat.MARKDOWN -> exportAsMarkdown(file, messages)
            ExportFormat.TXT -> exportAsTxt(file, messages)
            ExportFormat.CSV -> exportAsCsv(file, messages)
        }

        file
    }

    private fun exportAsJson(file: File, messages: List<MessageEntity>) {
        val json = buildString {
            append("[\n")
            messages.forEachIndexed { index, message ->
                append("  {\n")
                append("    \"role\": \"${message.role}\",\n")
                append("    \"content\": \"${message.content.replace("\"", "\\\"")}\",\n")
                append("    \"timestamp\": ${message.timestamp}\n")
                append("  }")
                if (index < messages.size - 1) append(",")
                append("\n")
            }
            append("]")
        }
        file.writeText(json)
    }

    private fun exportAsMarkdown(file: File, messages: List<MessageEntity>) {
        val markdown = buildString {
            append("# Conversation Export\n\n")
            messages.forEach { message ->
                append("**${message.role}**: ${message.content}\n\n")
            }
        }
        file.writeText(markdown)
    }

    private fun exportAsTxt(file: File, messages: List<MessageEntity>) {
        val txt = buildString {
            messages.forEach { message ->
                append("${message.role}: ${message.content}\n")
            }
        }
        file.writeText(txt)
    }

    private fun exportAsCsv(file: File, messages: List<MessageEntity>) {
        val csv = buildString {
            append("role,content,timestamp\n")
            messages.forEach { message ->
                append("\"${message.role}\",\"${message.content.replace("\"", "\"\"")}\",${message.timestamp}\n")
            }
        }
        file.writeText(csv)
    }
}
```

- [ ] **Step 3: 创建导出用例**

```kotlin
// app/src/main/java/com/sillytavern/android/export/domain/usecase/ExportConversationUseCase.kt
package com.sillytavern.android.export.domain.usecase

import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.data.ExportRepository
import com.sillytavern.android.export.domain.model.ExportFormat
import java.io.File

class ExportConversationUseCase(private val exportRepository: ExportRepository) {
    suspend operator fun invoke(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ): Result<File> {
        return try {
            val file = exportRepository.exportConversation(conversationId, messages, format)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

- [ ] **Step 4: 创建导出ViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/export/presentation/ExportViewModel.kt
package com.sillytavern.android.export.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.core.domain.model.MessageEntity
import com.sillytavern.android.export.domain.model.ExportFormat
import com.sillytavern.android.export.domain.usecase.ExportConversationUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

class ExportViewModel(
    private val exportConversationUseCase: ExportConversationUseCase
) : ViewModel() {

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    private val _exportedFile = MutableStateFlow<File?>(null)
    val exportedFile: StateFlow<File?> = _exportedFile.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun exportConversation(
        conversationId: Long,
        messages: List<MessageEntity>,
        format: ExportFormat
    ) {
        viewModelScope.launch {
            _isExporting.value = true
            _error.value = null

            val result = exportConversationUseCase(conversationId, messages, format)
            result.fold(
                onSuccess = { file ->
                    _exportedFile.value = file
                },
                onFailure = { exception ->
                    _error.value = exception.message
                }
            )

            _isExporting.value = false
        }
    }

    fun clearError() {
        _error.value = null
    }

    fun clearExportedFile() {
        _exportedFile.value = null
    }
}
```

- [ ] **Step 5: 创建导出屏幕**

```kotlin
// app/src/main/java/com/sillytavern/android/export/presentation/ExportScreen.kt
package com.sillytavern.android.export.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.export.domain.model.ExportFormat

@Composable
fun ExportScreen(
    viewModel: ExportViewModel,
    conversationId: Long,
    messages: List<com.sillytavern.android.core.domain.model.MessageEntity>,
    modifier: Modifier = Modifier
) {
    val isExporting by viewModel.isExporting.collectAsState()
    val exportedFile by viewModel.exportedFile.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "导出对话",
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = "选择导出格式：",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        ExportFormat.values().forEach { format ->
            Button(
                onClick = { viewModel.exportConversation(conversationId, messages, format) },
                enabled = !isExporting,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text(text = format.name)
            }
        }

        if (isExporting) {
            Text(
                text = "导出中...",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        if (exportedFile != null) {
            Text(
                text = "导出成功！文件位置：${exportedFile?.absolutePath}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }

        if (error != null) {
            Text(
                text = "导出失败：$error",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }
}
```

- [ ] **Step 6: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/export/
git commit -m "feat: add conversation export feature"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-12-additional-features.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
