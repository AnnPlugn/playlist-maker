package ru.yandex.practicum.playlistmaker

import android.app.Activity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun searchOpensSearchActivityAndSystemBackReturnsHome() {
        compose.onNodeWithText("Поиск").performClick()
        waitForScreen(SearchActivity::class.java, "Поиск")
        compose.onNodeWithContentDescription("Назад").assertIsDisplayed()
        compose.onNodeWithText("Поиск").assertIsDisplayed()
        assertResumedActivity(SearchActivity::class.java)
        pressBack()
        waitForScreen(MainActivity::class.java, "Плейлисты")
        compose.onNodeWithText("Плейлисты").assertIsDisplayed()
        assertResumedActivity(MainActivity::class.java)
    }

    @Test
    fun settingsOpensSettingsActivityAndToolbarBackReturnsHome() {
        compose.onNodeWithText("Настройки").performClick()
        waitForScreen(SettingsActivity::class.java, "Настройки")
        compose.onNodeWithText("Настройки").assertIsDisplayed()
        assertResumedActivity(SettingsActivity::class.java)
        compose.onNodeWithContentDescription("Назад").performClick()
        waitForScreen(MainActivity::class.java, "Плейлисты")
        compose.onNodeWithText("Плейлисты").assertIsDisplayed()
        assertResumedActivity(MainActivity::class.java)
    }

    @Test
    fun menuSurvivesActivityRecreation() {
        compose.activityRule.scenario.recreate()
        for (title in listOf("Поиск", "Плейлисты", "Избранное", "Настройки")) {
            compose.onNodeWithText(title).assertIsDisplayed()
        }
        compose.onNodeWithText("Поиск").performClick()
        waitForScreen(SearchActivity::class.java, "Поиск")
        compose.onNodeWithContentDescription("Назад").assertIsDisplayed()
        assertResumedActivity(SearchActivity::class.java)
        pressBack()
        waitForScreen(MainActivity::class.java, "Плейлисты")
    }

    @Test
    fun unfinishedSectionsKeepToastFeedback() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        for (title in listOf("Плейлисты", "Избранное")) {
            val message = "Нажата кнопка \"$title\""
            val event = automation.executeAndWaitForEvent(
                { compose.onNodeWithText(title).performClick() },
                { event -> event.text.any { it.toString() == message } },
                5000
            )
            assertTrue(event.text.any { it.toString() == message })
            assertResumedActivity(MainActivity::class.java)
        }
    }

    private fun waitForScreen(expected: Class<out Activity>, text: String) {
        compose.waitUntil(timeoutMillis = 5000) {
            var resumed = false
            InstrumentationRegistry.getInstrumentation().runOnMainSync {
                resumed = ActivityLifecycleMonitorRegistry.getInstance()
                    .getActivitiesInStage(Stage.RESUMED).any { expected.isInstance(it) }
            }
            resumed && runCatching {
                compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
            }.getOrDefault(false)
        }
    }

    private fun assertResumedActivity(expected: Class<out Activity>) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val resumed = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
            assertTrue("Expected resumed activity: ${expected.simpleName}", resumed.any { expected.isInstance(it) })
        }
    }
}
