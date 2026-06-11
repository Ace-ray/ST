# WorldInfo模块实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现WorldInfo（传说书）模块，支持世界书管理、角色关系图谱和剧情管理

**Architecture:** 使用Room数据库存储世界书数据，Jetpack Compose构建UI

**Tech Stack:** Kotlin, Jetpack Compose, Room, Coroutines

---

## 文件结构

```
app/src/main/java/com/sillytavern/android/world/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   │   ├── WorldBookDao.kt
│   │   │   ├── WorldEntryDao.kt
│   │   │   └── CharacterRelationDao.kt
│   │   └── entity/
│   │       ├── WorldBookEntity.kt
│   │       ├── WorldEntryEntity.kt
│   │       └── CharacterRelationEntity.kt
│   └── repository/
│       ├── WorldBookRepositoryImpl.kt
│       └── CharacterRelationRepositoryImpl.kt
├── domain/
│   ├── model/
│   │   ├── WorldBook.kt
│   │   ├── WorldEntry.kt
│   │   └── CharacterRelation.kt
│   ├── repository/
│   │   ├── WorldBookRepository.kt
│   │   └── CharacterRelationRepository.kt
│   └── usecase/
│       ├── GetWorldBooksUseCase.kt
│       ├── CreateWorldBookUseCase.kt
│       └── GetCharacterRelationsUseCase.kt
└── presentation/
    ├── WorldScreen.kt
    ├── WorldViewModel.kt
    └── components/
        ├── WorldBookList.kt
        ├── WorldEntryEditor.kt
        └── RelationGraph.kt
```

---

## 任务分解

### Task 7.1: WorldInfo数据层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/entity/WorldBookEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/entity/WorldEntryEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/entity/CharacterRelationEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/dao/WorldBookDao.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/dao/WorldEntryDao.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/data/local/dao/CharacterRelationDao.kt`

- [ ] **Step 1: 创建WorldBook实体**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/entity/WorldBookEntity.kt
package com.sillytavern.android.world.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "world_books")
data class WorldBookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 2: 创建WorldEntry实体**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/entity/WorldEntryEntity.kt
package com.sillytavern.android.world.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "world_entries",
    foreignKeys = [
        ForeignKey(
            entity = WorldBookEntity::class,
            parentColumns = ["id"],
            childColumns = ["worldBookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("worldBookId")]
)
data class WorldEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val worldBookId: Long,
    val key: String,
    val content: String,
    val comment: String = "",
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 3: 创建CharacterRelation实体**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/entity/CharacterRelationEntity.kt
package com.sillytavern.android.world.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "character_relations")
data class CharacterRelationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val character1Id: Long,
    val character2Id: Long,
    val relationType: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 4: 创建WorldBookDao**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/dao/WorldBookDao.kt
package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.WorldBookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldBookDao {
    @Query("SELECT * FROM world_books ORDER BY updatedAt DESC")
    fun getAllWorldBooks(): Flow<List<WorldBookEntity>>

    @Query("SELECT * FROM world_books WHERE id = :id")
    suspend fun getWorldBookById(id: Long): WorldBookEntity?

    @Insert
    suspend fun insertWorldBook(worldBook: WorldBookEntity): Long

    @Update
    suspend fun updateWorldBook(worldBook: WorldBookEntity)

    @Delete
    suspend fun deleteWorldBook(worldBook: WorldBookEntity)
}
```

- [ ] **Step 5: 创建WorldEntryDao**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/dao/WorldEntryDao.kt
package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.WorldEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WorldEntryDao {
    @Query("SELECT * FROM world_entries WHERE worldBookId = :worldBookId ORDER BY key ASC")
    fun getEntriesByWorldBookId(worldBookId: Long): Flow<List<WorldEntryEntity>>

    @Query("SELECT * FROM world_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): WorldEntryEntity?

    @Insert
    suspend fun insertEntry(entry: WorldEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: WorldEntryEntity)

    @Delete
    suspend fun deleteEntry(entry: WorldEntryEntity)
}
```

- [ ] **Step 6: 创建CharacterRelationDao**

```kotlin
// app/src/main/java/com/sillytavern/android/world/data/local/dao/CharacterRelationDao.kt
package com.sillytavern.android.world.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.world.data.local.entity.CharacterRelationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CharacterRelationDao {
    @Query("SELECT * FROM character_relations WHERE character1Id = :characterId OR character2Id = :characterId")
    fun getRelationsByCharacterId(characterId: Long): Flow<List<CharacterRelationEntity>>

    @Query("SELECT * FROM character_relations WHERE id = :id")
    suspend fun getRelationById(id: Long): CharacterRelationEntity?

    @Insert
    suspend fun insertRelation(relation: CharacterRelationEntity): Long

    @Update
    suspend fun updateRelation(relation: CharacterRelationEntity)

    @Delete
    suspend fun deleteRelation(relation: CharacterRelationEntity)
}
```

- [ ] **Step 7: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/world/data/
git commit -m "feat: add WorldInfo data layer with entities and DAOs"
```

---

### Task 7.2: WorldInfo领域层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/world/domain/model/WorldBook.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/model/WorldEntry.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/model/CharacterRelation.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/repository/WorldBookRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/repository/CharacterRelationRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/usecase/GetWorldBooksUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/usecase/CreateWorldBookUseCase.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/domain/usecase/GetCharacterRelationsUseCase.kt`

- [ ] **Step 1: 创建领域模型**

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/model/WorldBook.kt
package com.sillytavern.android.world.domain.model

data class WorldBook(
    val id: Long = 0,
    val name: String,
    val description: String,
    val entries: List<WorldEntry> = emptyList()
)
```

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/model/WorldEntry.kt
package com.sillytavern.android.world.domain.model

data class WorldEntry(
    val id: Long = 0,
    val key: String,
    val content: String,
    val comment: String = "",
    val enabled: Boolean = true
)
```

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/model/CharacterRelation.kt
package com.sillytavern.android.world.domain.model

data class CharacterRelation(
    val id: Long = 0,
    val character1Id: Long,
    val character2Id: Long,
    val relationType: String,
    val description: String = ""
)
```

- [ ] **Step 2: 创建仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/repository/WorldBookRepository.kt
package com.sillytavern.android.world.domain.repository

import com.sillytavern.android.world.domain.model.WorldBook
import kotlinx.coroutines.flow.Flow

interface WorldBookRepository {
    fun getAllWorldBooks(): Flow<List<WorldBook>>
    suspend fun getWorldBookById(id: Long): WorldBook?
    suspend fun createWorldBook(worldBook: WorldBook): Long
    suspend fun updateWorldBook(worldBook: WorldBook)
    suspend fun deleteWorldBook(worldBook: WorldBook)
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/repository/CharacterRelationRepository.kt
package com.sillytavern.android.world.domain.repository

import com.sillytavern.android.world.domain.model.CharacterRelation
import kotlinx.coroutines.flow.Flow

interface CharacterRelationRepository {
    fun getRelationsByCharacterId(characterId: Long): Flow<List<CharacterRelation>>
    suspend fun createRelation(relation: CharacterRelation): Long
    suspend fun updateRelation(relation: CharacterRelation)
    suspend fun deleteRelation(relation: CharacterRelation)
}
```

- [ ] **Step 3: 创建用例**

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/usecase/GetWorldBooksUseCase.kt
package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import kotlinx.coroutines.flow.Flow

class GetWorldBooksUseCase(private val worldBookRepository: WorldBookRepository) {
    operator fun invoke(): Flow<List<WorldBook>> {
        return worldBookRepository.getAllWorldBooks()
    }
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/usecase/CreateWorldBookUseCase.kt
package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository

class CreateWorldBookUseCase(private val worldBookRepository: WorldBookRepository) {
    suspend operator fun invoke(worldBook: WorldBook): Long {
        return worldBookRepository.createWorldBook(worldBook)
    }
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/world/domain/usecase/GetCharacterRelationsUseCase.kt
package com.sillytavern.android.world.domain.usecase

import com.sillytavern.android.world.domain.model.CharacterRelation
import com.sillytavern.android.world.domain.repository.CharacterRelationRepository
import kotlinx.coroutines.flow.Flow

class GetCharacterRelationsUseCase(private val characterRelationRepository: CharacterRelationRepository) {
    operator fun invoke(characterId: Long): Flow<List<CharacterRelation>> {
        return characterRelationRepository.getRelationsByCharacterId(characterId)
    }
}
```

- [ ] **Step 4: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/world/domain/
git commit -m "feat: add WorldInfo domain layer with models and use cases"
```

---

### Task 7.3: WorldInfo展示层实现

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/world/presentation/WorldScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/presentation/WorldViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/presentation/components/WorldBookList.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/presentation/components/WorldEntryEditor.kt`
- Create: `app/src/main/java/com/sillytavern/android/world/presentation/components/RelationGraph.kt`

- [ ] **Step 1: 创建WorldViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/world/presentation/WorldViewModel.kt
package com.sillytavern.android.world.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.world.domain.model.WorldBook
import com.sillytavern.android.world.domain.repository.WorldBookRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WorldViewModel(
    private val worldBookRepository: WorldBookRepository
) : ViewModel() {

    private val _worldBooks = MutableStateFlow<List<WorldBook>>(emptyList())
    val worldBooks: StateFlow<List<WorldBook>> = _worldBooks.asStateFlow()

    private val _selectedWorldBook = MutableStateFlow<WorldBook?>(null)
    val selectedWorldBook: StateFlow<WorldBook?> = _selectedWorldBook.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadWorldBooks()
    }

    private fun loadWorldBooks() {
        viewModelScope.launch {
            _isLoading.value = true
            worldBookRepository.getAllWorldBooks().collect { books ->
                _worldBooks.value = books
                _isLoading.value = false
            }
        }
    }

    fun selectWorldBook(worldBook: WorldBook) {
        _selectedWorldBook.value = worldBook
    }

    fun createWorldBook(name: String, description: String) {
        viewModelScope.launch {
            val worldBook = WorldBook(name = name, description = description)
            worldBookRepository.createWorldBook(worldBook)
        }
    }

    fun deleteWorldBook(worldBook: WorldBook) {
        viewModelScope.launch {
            worldBookRepository.deleteWorldBook(worldBook)
            if (_selectedWorldBook.value?.id == worldBook.id) {
                _selectedWorldBook.value = null
            }
        }
    }
}
```

- [ ] **Step 2: 创建WorldBookList组件**

```kotlin
// app/src/main/java/com/sillytavern/android/world/presentation/components/WorldBookList.kt
package com.sillytavern.android.world.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.world.domain.model.WorldBook

@Composable
fun WorldBookList(
    worldBooks: List<WorldBook>,
    onWorldBookClick: (WorldBook) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(worldBooks) { worldBook ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable { onWorldBookClick(worldBook) }
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = worldBook.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = worldBook.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
```

- [ ] **Step 3: 创建WorldEntryEditor组件**

```kotlin
// app/src/main/java/com/sillytavern/android/world/presentation/components/WorldEntryEditor.kt
package com.sillytavern.android.world.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.world.domain.model.WorldEntry

@Composable
fun WorldEntryEditor(
    entry: WorldEntry,
    onEntryChange: (WorldEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(
            text = "编辑条目",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = entry.key,
            onValueChange = { onEntryChange(entry.copy(key = it)) },
            label = { Text("关键词") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        OutlinedTextField(
            value = entry.content,
            onValueChange = { onEntryChange(entry.copy(content = it)) },
            label = { Text("内容") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            minLines = 3
        )

        OutlinedTextField(
            value = entry.comment,
            onValueChange = { onEntryChange(entry.copy(comment = it)) },
            label = { Text("备注") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}
```

- [ ] **Step 4: 创建RelationGraph组件**

```kotlin
// app/src/main/java/com/sillytavern/android/world/presentation/components/RelationGraph.kt
package com.sillytavern.android.world.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.sillytavern.android.world.domain.model.CharacterRelation

@Composable
fun RelationGraph(
    relations: List<CharacterRelation>,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (relations.isEmpty()) {
            Text(
                text = "暂无角色关系",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            Text(
                text = "关系图谱（${relations.size}条关系）",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
```

- [ ] **Step 5: 创建WorldScreen**

```kotlin
// app/src/main/java/com/sillytavern/android/world/presentation/WorldScreen.kt
package com.sillytavern.android.world.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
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
import com.sillytavern.android.world.presentation.components.WorldBookList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldScreen(
    viewModel: WorldViewModel,
    modifier: Modifier = Modifier
) {
    val worldBooks by viewModel.worldBooks.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("世界书") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.createWorldBook("新世界书", "描述") }
            ) {
                Icon(Icons.Default.Add, contentDescription = "创建世界书")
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
                WorldBookList(
                    worldBooks = worldBooks,
                    onWorldBookClick = { viewModel.selectWorldBook(it) }
                )
            }
        }
    }
}
```

- [ ] **Step 6: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/world/presentation/
git commit -m "feat: add WorldInfo presentation layer with ViewModel and UI"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-worldinfo-module-implementation.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中执行任务，批量执行并设置检查点

**您选择哪种方式？**
