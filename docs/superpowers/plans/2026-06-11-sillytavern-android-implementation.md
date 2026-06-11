# SillyTavern Android App 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 创建一个类似SillyTavern的Android应用，支持角色聊天、TTS语音、WorldInfo、视觉小说模式和JS-Slash-Runner功能

**Architecture:** 采用模块化架构 + Clean Architecture原则，分为core、chat、tts、world、vn五个模块，使用Jetpack Compose构建iOS风格UI

**Tech Stack:** Kotlin, Jetpack Compose, Room, Retrofit, OpenAI兼容API, WebView

---

## 文件结构

```
app/
├── src/main/java/com/sillytavern/android/
│   ├── core/                          # 核心模块
│   │   ├── data/                      # 数据层
│   │   │   ├── local/                 # 本地数据库
│   │   │   │   ├── AppDatabase.kt
│   │   │   │   ├── dao/               # 数据访问对象
│   │   │   │   └── entity/            # 数据实体
│   │   │   └── remote/                # 远程API
│   │   │       ├── api/               # API接口
│   │   │       └── dto/               # 数据传输对象
│   │   ├── domain/                    # 领域层
│   │   │   ├── model/                 # 领域模型
│   │   │   ├── repository/            # 仓库接口
│   │   │   └── usecase/               # 用例
│   │   └── presentation/              # 展示层
│   │       ├── components/            # 通用UI组件
│   │       └── theme/                 # 主题
│   ├── chat/                          # 聊天模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   ├── tts/                           # TTS模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   ├── world/                         # 世界观模块
│   │   ├── data/
│   │   ├── domain/
│   │   └── presentation/
│   └── vn/                            # 视觉小说模块
│       ├── data/
│       ├── domain/
│       └── presentation/
├── src/main/res/                      # 资源文件
│   ├── values/                        # 值资源
│   ├── drawable/                      # 图片资源
│   └── layout/                        # 布局资源（备用）
└── build.gradle.kts                   # 构建配置
```

---

## 任务分解

### Task 1: 项目初始化与基础架构搭建

**Files:**
- Create: `build.gradle.kts`
- Create: `settings.gradle.kts`
- Create: `app/src/main/java/com/sillytavern/android/SillyTavernApp.kt`
- Create: `app/src/main/java/com/sillytavern/android/MainActivity.kt`

- [ ] **Step 1: 创建项目构建配置**

```kotlin
// build.gradle.kts
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.sillytavern.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sillytavern.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    // Core
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")

    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.8.5")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Network
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")
    testImplementation("io.mockk:mockk:1.13.13")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.12.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

- [ ] **Step 2: 创建Application类**

```kotlin
// app/src/main/java/com/sillytavern/android/SillyTavernApp.kt
package com.sillytavern.android

import android.app.Application

class SillyTavernApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // 初始化将在后续任务中添加
    }
}
```

- [ ] **Step 3: 创建MainActivity**

```kotlin
// app/src/main/java/com/sillytavern/android/MainActivity.kt
package com.sillytavern.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sillytavern.android.ui.theme.SillyTavernTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SillyTavernTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 主界面将在后续任务中添加
                }
            }
        }
    }
}
```

- [ ] **Step 4: 更新AndroidManifest.xml**

```xml
<!-- app/src/main/AndroidManifest.xml -->
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:tools="http://schemas.android.com/tools">

    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.RECORD_AUDIO" />

    <application
        android:name=".SillyTavernApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.SillyTavern"
        tools:targetApi="35">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.SillyTavern">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

- [ ] **Step 5: 创建基础主题**

```kotlin
// app/src/main/java/com/sillytavern/android/ui/theme/Theme.kt
package com.sillytavern.android.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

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
)

@Composable
fun SillyTavernTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
```

- [ ] **Step 6: 创建字体排版**

```kotlin
// app/src/main/java/com/sillytavern/android/ui/theme/Type.kt
package com.sillytavern.android.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp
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

- [ ] **Step 7: 创建字符串资源**

```xml
<!-- app/src/main/res/values/strings.xml -->
<resources>
    <string name="app_name">SillyTavern</string>
    <string name="tab_chat">聊天</string>
    <string name="tab_characters">角色</string>
    <string name="tab_world">世界</string>
    <string name="tab_settings">设置</string>
    <string name="new_chat">新建对话</string>
    <string name="new_character">新建角色</string>
    <string name="search_hint">搜索...</string>
    <string name="settings_title">设置</string>
    <string name="api_settings">API设置</string>
    <string name="tts_settings">语音设置</string>
    <string name="theme_settings">主题设置</string>
    <string name="data_management">数据管理</string>
</resources>
```

- [ ] **Step 8: 提交代码**

```bash
git add build.gradle.kts settings.gradle.kts app/src/main/java/com/sillytavern/android/SillyTavernApp.kt app/src/main/java/com/sillytavern/android/MainActivity.kt app/src/main/AndroidManifest.xml app/src/main/java/com/sillytavern/android/ui/theme/ app/src/main/res/values/strings.xml
git commit -m "feat: initialize project with basic architecture and theme"
```

---

### Task 2: 核心模块 - 数据库与实体定义

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/AppDatabase.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/entity/CharacterEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/entity/ConversationEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/entity/MessageEntity.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/dao/CharacterDao.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/dao/ConversationDao.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/local/dao/MessageDao.kt`

- [ ] **Step 1: 创建角色实体**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/entity/CharacterEntity.kt
package com.sillytavern.android.core.data.local.entity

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

- [ ] **Step 2: 创建对话实体**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/entity/ConversationEntity.kt
package com.sillytavern.android.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "conversations",
    foreignKeys = [
        ForeignKey(
            entity = CharacterEntity::class,
            parentColumns = ["id"],
            childColumns = ["characterId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("characterId")]
)
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val characterId: Long,
    val title: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
```

- [ ] **Step 3: 创建消息实体**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/entity/MessageEntity.kt
package com.sillytavern.android.core.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "messages",
    foreignKeys = [
        ForeignKey(
            entity = ConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("conversationId")]
)
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conversationId: Long,
    val role: String, // "user", "assistant", "system"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
```

- [ ] **Step 4: 创建角色DAO**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/dao/CharacterDao.kt
package com.sillytavern.android.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.core.data.local.entity.CharacterEntity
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

- [ ] **Step 5: 创建对话DAO**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/dao/ConversationDao.kt
package com.sillytavern.android.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.core.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations WHERE characterId = :characterId ORDER BY updatedAt DESC")
    fun getConversationsByCharacterId(characterId: Long): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :id")
    suspend fun getConversationById(id: Long): ConversationEntity?

    @Query("SELECT * FROM conversations ORDER BY updatedAt DESC")
    fun getAllConversations(): Flow<List<ConversationEntity>>

    @Insert
    suspend fun insertConversation(conversation: ConversationEntity): Long

    @Update
    suspend fun updateConversation(conversation: ConversationEntity)

    @Delete
    suspend fun deleteConversation(conversation: ConversationEntity)

    @Query("DELETE FROM conversations WHERE id = :id")
    suspend fun deleteConversationById(id: Long)
}
```

- [ ] **Step 6: 创建消息DAO**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/dao/MessageDao.kt
package com.sillytavern.android.core.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sillytavern.android.core.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessageById(id: Long): MessageEntity?

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    @Insert
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Update
    suspend fun updateMessage(message: MessageEntity)

    @Delete
    suspend fun deleteMessage(message: MessageEntity)

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesByConversationId(conversationId: Long)
}
```

- [ ] **Step 7: 创建AppDatabase**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/local/AppDatabase.kt
package com.sillytavern.android.core.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.data.local.dao.ConversationDao
import com.sillytavern.android.core.data.local.dao.MessageDao
import com.sillytavern.android.core.data.local.entity.CharacterEntity
import com.sillytavern.android.core.data.local.entity.ConversationEntity
import com.sillytavern.android.core.data.local.entity.MessageEntity

@Database(
    entities = [
        CharacterEntity::class,
        ConversationEntity::class,
        MessageEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
    abstract fun conversationDao(): ConversationDao
    abstract fun messageDao(): MessageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sillytavern_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

- [ ] **Step 8: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/core/data/local/
git commit -m "feat: add database entities and DAOs for characters, conversations, and messages"
```

---

### Task 3: 核心模块 - API客户端与仓库

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/core/data/remote/api/OpenAIApi.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/remote/dto/ChatCompletionRequest.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/remote/dto/ChatCompletionResponse.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/remote/RetrofitClient.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/repository/CharacterRepositoryImpl.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/repository/ConversationRepositoryImpl.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/data/repository/MessageRepositoryImpl.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/domain/repository/CharacterRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/domain/repository/ConversationRepository.kt`
- Create: `app/src/main/java/com/sillytavern/android/core/domain/repository/MessageRepository.kt`

- [ ] **Step 1: 创建OpenAI API接口**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/remote/api/OpenAIApi.kt
package com.sillytavern.android.core.data.remote.api

import com.sillytavern.android.core.data.remote.dto.ChatCompletionRequest
import com.sillytavern.android.core.data.remote.dto.ChatCompletionResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface OpenAIApi {
    @POST("v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest
    ): ChatCompletionResponse
}
```

- [ ] **Step 2: 创建请求DTO**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/remote/dto/ChatCompletionRequest.kt
package com.sillytavern.android.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<Message>,
    val temperature: Double? = null,
    @SerialName("max_tokens")
    val maxTokens: Int? = null,
    val stream: Boolean? = null
) {
    @Serializable
    data class Message(
        val role: String,
        val content: String
    )
}
```

- [ ] **Step 3: 创建响应DTO**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/remote/dto/ChatCompletionResponse.kt
package com.sillytavern.android.core.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionResponse(
    val id: String,
    val `object`: String,
    val created: Long,
    val model: String,
    val choices: List<Choice>,
    val usage: Usage
) {
    @Serializable
    data class Choice(
        val index: Int,
        val message: Message,
        @SerialName("finish_reason")
        val finishReason: String
    )

    @Serializable
    data class Message(
        val role: String,
        val content: String
    )

    @Serializable
    data class Usage(
        @SerialName("prompt_tokens")
        val promptTokens: Int,
        @SerialName("completion_tokens")
        val completionTokens: Int,
        @SerialName("total_tokens")
        val totalTokens: Int
    )
}
```

- [ ] **Step 4: 创建Retrofit客户端**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/remote/RetrofitClient.kt
package com.sillytavern.android.core.data.remote

import com.sillytavern.android.core.data.remote.api.OpenAIApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val DEFAULT_BASE_URL = "https://api.openai.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private var retrofit: Retrofit? = null
    private var currentBaseUrl: String = DEFAULT_BASE_URL

    fun getOpenAIApi(baseUrl: String = DEFAULT_BASE_URL): OpenAIApi {
        if (baseUrl != currentBaseUrl || retrofit == null) {
            currentBaseUrl = baseUrl
            retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
        }
        return retrofit!!.create(OpenAIApi::class.java)
    }
}
```

- [ ] **Step 5: 创建仓库接口**

```kotlin
// app/src/main/java/com/sillytavern/android/core/domain/repository/CharacterRepository.kt
package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.CharacterEntity
import kotlinx.coroutines.flow.Flow

interface CharacterRepository {
    fun getAllCharacters(): Flow<List<CharacterEntity>>
    suspend fun getCharacterById(id: Long): CharacterEntity?
    fun searchCharacters(query: String): Flow<List<CharacterEntity>>
    suspend fun insertCharacter(character: CharacterEntity): Long
    suspend fun updateCharacter(character: CharacterEntity)
    suspend fun deleteCharacter(character: CharacterEntity)
    suspend fun deleteCharacterById(id: Long)
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/core/domain/repository/ConversationRepository.kt
package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.ConversationEntity
import kotlinx.coroutines.flow.Flow

interface ConversationRepository {
    fun getConversationsByCharacterId(characterId: Long): Flow<List<ConversationEntity>>
    suspend fun getConversationById(id: Long): ConversationEntity?
    fun getAllConversations(): Flow<List<ConversationEntity>>
    suspend fun insertConversation(conversation: ConversationEntity): Long
    suspend fun updateConversation(conversation: ConversationEntity)
    suspend fun deleteConversation(conversation: ConversationEntity)
    suspend fun deleteConversationById(id: Long)
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/core/domain/repository/MessageRepository.kt
package com.sillytavern.android.core.domain.repository

import com.sillytavern.android.core.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

interface MessageRepository {
    fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>>
    suspend fun getMessageById(id: Long): MessageEntity?
    suspend fun insertMessage(message: MessageEntity): Long
    suspend fun insertMessages(messages: List<MessageEntity>)
    suspend fun updateMessage(message: MessageEntity)
    suspend fun deleteMessage(message: MessageEntity)
    suspend fun deleteMessagesByConversationId(conversationId: Long)
}
```

- [ ] **Step 6: 创建仓库实现**

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/repository/CharacterRepositoryImpl.kt
package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.CharacterDao
import com.sillytavern.android.core.data.local.entity.CharacterEntity
import com.sillytavern.android.core.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow

class CharacterRepositoryImpl(
    private val characterDao: CharacterDao
) : CharacterRepository {
    override fun getAllCharacters(): Flow<List<CharacterEntity>> = characterDao.getAllCharacters()

    override suspend fun getCharacterById(id: Long): CharacterEntity? = characterDao.getCharacterById(id)

    override fun searchCharacters(query: String): Flow<List<CharacterEntity>> = characterDao.searchCharacters(query)

    override suspend fun insertCharacter(character: CharacterEntity): Long = characterDao.insertCharacter(character)

    override suspend fun updateCharacter(character: CharacterEntity) = characterDao.updateCharacter(character)

    override suspend fun deleteCharacter(character: CharacterEntity) = characterDao.deleteCharacter(character)

    override suspend fun deleteCharacterById(id: Long) = characterDao.deleteCharacterById(id)
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/repository/ConversationRepositoryImpl.kt
package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.ConversationDao
import com.sillytavern.android.core.data.local.entity.ConversationEntity
import com.sillytavern.android.core.domain.repository.ConversationRepository
import kotlinx.coroutines.flow.Flow

class ConversationRepositoryImpl(
    private val conversationDao: ConversationDao
) : ConversationRepository {
    override fun getConversationsByCharacterId(characterId: Long): Flow<List<ConversationEntity>> = 
        conversationDao.getConversationsByCharacterId(characterId)

    override suspend fun getConversationById(id: Long): ConversationEntity? = 
        conversationDao.getConversationById(id)

    override fun getAllConversations(): Flow<List<ConversationEntity>> = 
        conversationDao.getAllConversations()

    override suspend fun insertConversation(conversation: ConversationEntity): Long = 
        conversationDao.insertConversation(conversation)

    override suspend fun updateConversation(conversation: ConversationEntity) = 
        conversationDao.updateConversation(conversation)

    override suspend fun deleteConversation(conversation: ConversationEntity) = 
        conversationDao.deleteConversation(conversation)

    override suspend fun deleteConversationById(id: Long) = 
        conversationDao.deleteConversationById(id)
}
```

```kotlin
// app/src/main/java/com/sillytavern/android/core/data/repository/MessageRepositoryImpl.kt
package com.sillytavern.android.core.data.repository

import com.sillytavern.android.core.data.local.dao.MessageDao
import com.sillytavern.android.core.data.local.entity.MessageEntity
import com.sillytavern.android.core.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow

class MessageRepositoryImpl(
    private val messageDao: MessageDao
) : MessageRepository {
    override fun getMessagesByConversationId(conversationId: Long): Flow<List<MessageEntity>> = 
        messageDao.getMessagesByConversationId(conversationId)

    override suspend fun getMessageById(id: Long): MessageEntity? = 
        messageDao.getMessageById(id)

    override suspend fun insertMessage(message: MessageEntity): Long = 
        messageDao.insertMessage(message)

    override suspend fun insertMessages(messages: List<MessageEntity>) = 
        messageDao.insertMessages(messages)

    override suspend fun updateMessage(message: MessageEntity) = 
        messageDao.updateMessage(message)

    override suspend fun deleteMessage(message: MessageEntity) = 
        messageDao.deleteMessage(message)

    override suspend fun deleteMessagesByConversationId(conversationId: Long) = 
        messageDao.deleteMessagesByConversationId(conversationId)
}
```

- [ ] **Step 7: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/core/data/remote/ app/src/main/java/com/sillytavern/android/core/data/repository/ app/src/main/java/com/sillytavern/android/core/domain/repository/
git commit -m "feat: add API client and repository implementations"
```

---

### Task 4: 聊天模块 - 基础UI与ViewModel

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/chat/presentation/ChatScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/chat/presentation/ChatViewModel.kt`
- Create: `app/src/main/java/com/sillytavern/android/chat/presentation/components/MessageBubble.kt`
- Create: `app/src/main/java/com/sillytavern/android/chat/presentation/components/ChatInput.kt`

- [ ] **Step 1: 创建ChatViewModel**

```kotlin
// app/src/main/java/com/sillytavern/android/chat/presentation/ChatViewModel.kt
package com.sillytavern.android.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sillytavern.android.core.data.local.entity.MessageEntity
import com.sillytavern.android.core.domain.repository.MessageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val messageRepository: MessageRepository,
    private val conversationId: Long
) : ViewModel() {

    private val _messages = MutableStateFlow<List<MessageEntity>>(emptyList())
    val messages: StateFlow<List<MessageEntity>> = _messages.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadMessages()
    }

    private fun loadMessages() {
        viewModelScope.launch {
            messageRepository.getMessagesByConversationId(conversationId).collect { messageList ->
                _messages.value = messageList
            }
        }
    }

    fun updateInputText(text: String) {
        _inputText.value = text
    }

    fun sendMessage() {
        val text = _inputText.value.trim()
        if (text.isEmpty()) return

        viewModelScope.launch {
            val userMessage = MessageEntity(
                conversationId = conversationId,
                role = "user",
                content = text
            )
            messageRepository.insertMessage(userMessage)
            _inputText.value = ""

            // TODO: 调用API获取回复
            _isLoading.value = true
            // 模拟AI回复
            val aiMessage = MessageEntity(
                conversationId = conversationId,
                role = "assistant",
                content = "这是AI的回复"
            )
            messageRepository.insertMessage(aiMessage)
            _isLoading.value = false
        }
    }
}
```

- [ ] **Step 2: 创建消息气泡组件**

```kotlin
// app/src/main/java/com/sillytavern/android/chat/presentation/components/MessageBubble.kt
package com.sillytavern.android.chat.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sillytavern.android.core.data.local.entity.MessageEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(
    message: MessageEntity,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    val bubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val shape = if (isUser) {
        RoundedCornerShape(16.dp, 16.dp, 4.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 4.dp)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Box(
            modifier = Modifier
                .clip(shape)
                .background(bubbleColor)
                .padding(12.dp)
        ) {
            Text(
                text = message.content,
                color = textColor,
                style = MaterialTheme.typography.bodyLarge
            )
        }
        Text(
            text = formatTimestamp(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}
```

- [ ] **Step 3: 创建聊天输入组件**

```kotlin
// app/src/main/java/com/sillytavern/android/chat/presentation/components/ChatInput.kt
package com.sillytavern.android.chat.presentation.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ChatInput(
    text: String,
    onTextChange: (String) -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("输入消息...") },
            shape = RoundedCornerShape(24.dp),
            singleLine = false,
            maxLines = 4
        )
        Spacer(modifier = Modifier.width(8.dp))
        IconButton(
            onClick = onSendClick,
            enabled = text.isNotBlank(),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Send,
                contentDescription = "发送"
            )
        }
    }
}
```

- [ ] **Step 4: 创建聊天界面**

```kotlin
// app/src/main/java/com/sillytavern/android/chat/presentation/ChatScreen.kt
package com.sillytavern.android.chat.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sillytavern.android.chat.presentation.components.ChatInput
import com.sillytavern.android.chat.presentation.components.MessageBubble

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel,
    characterName: String,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.messages.collectAsState()
    val inputText by viewModel.inputText.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(characterName) }
            )
        },
        bottomBar = {
            ChatInput(
                text = inputText,
                onTextChange = viewModel::updateInputText,
                onSendClick = viewModel::sendMessage
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                state = listState
            ) {
                items(messages) { message ->
                    MessageBubble(
                        message = message,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
```

- [ ] **Step 5: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/chat/
git commit -m "feat: add chat module with basic UI and ViewModel"
```

---

### Task 5: 主界面与导航

**Files:**
- Create: `app/src/main/java/com/sillytavern/android/presentation/MainScreen.kt`
- Create: `app/src/main/java/com/sillytavern/android/presentation/navigation/AppNavigation.kt`
- Create: `app/src/main/java/com/sillytavern/android/presentation/navigation/Screen.kt`

- [ ] **Step 1: 创建导航路由**

```kotlin
// app/src/main/java/com/sillytavern/android/presentation/navigation/Screen.kt
package com.sillytavern.android.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Chat : Screen("chat/{conversationId}/{characterName}") {
        fun createRoute(conversationId: Long, characterName: String) = 
            "chat/$conversationId/$characterName"
    }
    object Characters : Screen("characters")
    object CharacterDetail : Screen("character/{characterId}") {
        fun createRoute(characterId: Long) = "character/$characterId"
    }
    object World : Screen("world")
    object Settings : Screen("settings")
}
```

- [ ] **Step 2: 创建导航图**

```kotlin
// app/src/main/java/com/sillytavern/android/presentation/navigation/AppNavigation.kt
package com.sillytavern.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.sillytavern.android.chat.presentation.ChatScreen
import com.sillytavern.android.chat.presentation.ChatViewModel

@Composable
fun AppNavigation(
    navController: NavHostController,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Home.route) {
            // 主界面将在后续任务中实现
        }

        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("conversationId") { type = NavType.LongType },
                navArgument("characterName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val conversationId = backStackEntry.arguments?.getLong("conversationId") ?: 0L
            val characterName = backStackEntry.arguments?.getString("characterName") ?: ""
            
            // TODO: 通过依赖注入获取ViewModel
            // ChatScreen(viewModel = viewModel, characterName = characterName)
        }

        composable(Screen.Characters.route) {
            // 角色列表界面将在后续任务中实现
        }

        composable(
            route = Screen.CharacterDetail.route,
            arguments = listOf(
                navArgument("characterId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getLong("characterId") ?: 0L
            // 角色详情界面将在后续任务中实现
        }

        composable(Screen.World.route) {
            // 世界观界面将在后续任务中实现
        }

        composable(Screen.Settings.route) {
            // 设置界面将在后续任务中实现
        }
    }
}
```

- [ ] **Step 3: 创建主界面**

```kotlin
// app/src/main/java/com/sillytavern/android/presentation/MainScreen.kt
package com.sillytavern.android.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.World
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sillytavern.android.presentation.navigation.AppNavigation
import com.sillytavern.android.presentation.navigation.Screen

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    val bottomNavItems = listOf(
        BottomNavItem(Screen.Home, Icons.Default.Chat, "聊天"),
        BottomNavItem(Screen.Characters, Icons.Default.Person, "角色"),
        BottomNavItem(Screen.World, Icons.Default.World, "世界"),
        BottomNavItem(Screen.Settings, Icons.Default.Settings, "设置")
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true,
                        onClick = {
                            navController.navigate(item.screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
```

- [ ] **Step 4: 更新MainActivity使用主界面**

```kotlin
// app/src/main/java/com/sillytavern/android/MainActivity.kt
package com.sillytavern.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sillytavern.android.presentation.MainScreen
import com.sillytavern.android.ui.theme.SillyTavernTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SillyTavernTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}
```

- [ ] **Step 5: 提交代码**

```bash
git add app/src/main/java/com/sillytavern/android/presentation/ app/src/main/java/com/sillytavern/android/MainActivity.kt
git commit -m "feat: add main screen with bottom navigation"
```

---

## 执行选项

**Plan complete and saved to `docs/superpowers/plans/2026-06-11-sillytavern-android-implementation.md`. Two execution options:**

**1. Subagent-Driven (recommended)** - 我为每个任务分发一个新的子代理，任务间进行审查，快速迭代

**2. Inline Execution** - 在当前会话中使用executing-plans执行任务，批量执行并设置检查点

**您选择哪种方式？**
