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
