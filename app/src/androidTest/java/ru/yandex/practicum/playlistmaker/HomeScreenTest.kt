package ru.yandex.practicum.playlistmaker
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.espresso.Espresso.pressBack
import org.junit.Rule
import org.junit.Test
class HomeScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun navigationAndClearQuery() {
        compose.onNodeWithText("Поиск").performClick()
        compose.onNode(hasSetTextAction()).performTextInput("Beatles")
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNode(hasSetTextAction()).assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
        compose.onNodeWithContentDescription("Назад").performClick()
        compose.onNodeWithText("Настройки").performClick()
        compose.onNodeWithText("Поделиться приложением").assertIsDisplayed()
        compose.onNodeWithText("Написать разработчикам").assertIsDisplayed()
        compose.onNodeWithText("Пользовательское соглашение").assertIsDisplayed()
    }
}
