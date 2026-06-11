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
    object Tts : Screen("tts")
}
