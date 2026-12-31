package com.example.app

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.core.designsystem.GoblinsBrainTheme
import com.example.data.local.db.AppDatabase
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xhdpi")
class NavigationSmokeTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var testDb: AppDatabase
    private lateinit var container: AppContainer

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        testDb = AppDatabase.buildInMemory(context)
        container = AppContainer(appContext = context, databaseOverride = testDb)
    }

    @After
    fun tearDown() {
        testDb.close()
    }

    @Test
    fun compactNavigationReachesAllNineToolsAndSettings() {
        composeRule.setContent {
            GoblinsBrainTheme(dynamicColor = false) {
                GoblinsBrainApp(container = container)
            }
        }
        composeRule.waitForIdle()

        // Default start destination: Magic ToDo
        composeRule.onNodeWithTag("screen_magic_todo").assertIsDisplayed()

        // Primary compact bar destinations
        composeRule.onNodeWithTag("nav_taskmaster").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_taskmaster").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_compiler").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("screen_compiler").assertIsDisplayed()

        // Secondary tools via bottom sheet
        val sheetTools = listOf(
            "formalizer",
            "judge",
            "professor",
            "consultant",
            "estimator",
            "chef",
            "settings"
        )
        sheetTools.forEach { tag ->
            composeRule.onNodeWithTag("nav_tools_menu").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("sheet_$tag").performClick()
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("screen_$tag").assertIsDisplayed()
        }
    }
}
