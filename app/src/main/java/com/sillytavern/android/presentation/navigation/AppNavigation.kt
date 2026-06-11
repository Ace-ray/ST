package com.sillytavern.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    startDestination: String = Screen.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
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

        composable(Screen.Tts.route) {
            // TODO: 通过依赖注入获取ViewModel
            // TtsScreen(viewModel = viewModel)
        }
    }
}
