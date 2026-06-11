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
