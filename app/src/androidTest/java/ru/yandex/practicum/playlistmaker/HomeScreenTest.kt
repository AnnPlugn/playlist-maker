package ru.yandex.practicum.playlistmaker

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {
    @get:Rule
    val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun menuButtonsShowToasts() {
        val automation = InstrumentationRegistry.getInstrumentation().uiAutomation
        for (title in listOf("Поиск", "Плейлисты", "Избранное", "Настройки")) {
            val message = "Нажата кнопка \"$title\""
            val event = automation.executeAndWaitForEvent(
                { compose.onNodeWithText(title).performClick() },
                { event -> event.text.any { it.toString() == message } },
                5000
            )
            assertTrue(event.text.any { it.toString() == message })
        }
    }
}
