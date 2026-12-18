package ru.yandex.practicum.playlistmaker
import android.app.Activity
import android.app.Instrumentation.ActivityResult
import android.content.Intent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.test.platform.app.InstrumentationRegistry
import java.io.FileInputStream
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.intent.Intents.intending
import androidx.test.espresso.intent.matcher.IntentMatchers.anyIntent
import org.junit.*
import org.junit.Assert.*
class HomeScreenTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @Before fun waitForLibrary() {
        compose.waitUntil(10000) { compose.onAllNodesWithTag("discovery_home").fetchSemanticsNodes().isNotEmpty() }
    }
    private fun waitFor(text: String) {compose.waitUntil(8000) {compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()}}
    private fun back() {compose.onNodeWithContentDescription("Назад").performClick()}
    @Test fun searchLoadingResultsTrackAndClear() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Учебный поиск"))
        compose.onNodeWithText("Учебный поиск").performClick()
        compose.onNodeWithTag("search_input").performTextInput("yEsTeRdAy")
        compose.onNodeWithContentDescription("Найти треки").performClick()
        compose.onNodeWithTag("search_loading").assertExists()
        waitFor("Yesterday")
        compose.onNodeWithText("Yesterday").performClick()
        compose.onNodeWithText("The Beatles").assertIsDisplayed()
        capture("player")
        compose.onNodeWithText("Слушать в Apple Music ↗").performScrollTo().assertExists()
        compose.onNodeWithContentDescription("Добавить в плейлист").performScrollTo().performClick()
        compose.onNodeWithText("The Beatles · Essentials").performClick()
        waitFor("Трек уже есть в этом плейлисте")
        back()
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithTag("search_input").assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText,AnnotatedString("")))
        compose.onNodeWithText("Введите строку для поиска").assertIsDisplayed()
    }
    @Test fun emptySearchAndClearDuringLoading() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Учебный поиск"))
        compose.onNodeWithText("Учебный поиск").performClick()
        compose.onNodeWithTag("search_input").performTextInput("zz-no-such-song")
        compose.onNodeWithContentDescription("Найти треки").performClick()
        waitFor("Ничего не найдено")
        compose.onNodeWithTag("search_input").performTextReplacement("Beatles")
        compose.onNodeWithContentDescription("Найти треки").performClick()
        compose.onNodeWithContentDescription("Очистить поиск").performClick()
        compose.onNodeWithTag("search_loading").assertDoesNotExist()
        compose.onNodeWithText("Введите строку для поиска").assertIsDisplayed()
    }
    @Test fun createRenameDeletePlaylistAndDemoContents() {
        compose.onNodeWithText("Плейлисты").performClick()
        capture("playlists")
        compose.onNodeWithText("The Beatles · Essentials").performClick()
        compose.onNodeWithText("Yesterday").performScrollTo().assertIsDisplayed()
        back()
        compose.onNodeWithContentDescription("Новый плейлист").performClick()
        compose.onNode(hasSetTextAction() and hasText("Название")).performTextInput("UI test playlist")
        compose.onNode(hasSetTextAction() and hasText("Описание")).performTextInput("Temporary test")
        compose.onNodeWithText("Сохранить").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("playlist_grid").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithTag("playlist_grid").performScrollToNode(hasText("UI test playlist"))
        compose.onNodeWithText("UI test playlist").performClick()
        compose.onNodeWithContentDescription("Ещё").performClick()
        compose.onNodeWithText("Редактировать").performClick()
        compose.onNode(hasSetTextAction() and hasText("Название")).performTextReplacement("Renamed test playlist")
        compose.onNodeWithText("Сохранить").performScrollTo().performClick()
        waitFor("Renamed test playlist")
        compose.onNodeWithText("Renamed test playlist").assertIsDisplayed()
        compose.onNodeWithContentDescription("Ещё").performClick()
        compose.onNodeWithText("Удалить").performClick()
        compose.onNodeWithText("Удалить").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("playlist_grid").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Renamed test playlist").assertDoesNotExist()
    }
    @Test fun longPressPlaylistCancelsOrDeletesAndPersists() {
        val name = "Long press test ${System.nanoTime()}"
        compose.onNodeWithText("Плейлисты").performClick()
        compose.onNodeWithContentDescription("Новый плейлист").performClick()
        compose.onNode(hasSetTextAction() and hasText("Название")).performTextInput(name)
        compose.onNodeWithText("Сохранить").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("playlist_grid").fetchSemanticsNodes().isNotEmpty() }
        val grid = compose.onNodeWithTag("playlist_grid")
        grid.performScrollToNode(hasText(name))
        val card = compose.onNode(hasText(name) and hasClickAction())
        card.performTouchInput { longClick() }
        compose.onNodeWithText("Удалить плейлист?").assertIsDisplayed()
        compose.onNodeWithText("Отмена").performClick()
        card.assertIsDisplayed()
        card.performClick()
        compose.onNodeWithContentDescription("Ещё").assertIsDisplayed()
        back()
        grid.performScrollToNode(hasText(name))
        card.performTouchInput { longClick() }
        compose.onNodeWithText("Удалить").performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isEmpty() }
        compose.activityRule.scenario.recreate()
        compose.waitUntil(10000) { compose.onAllNodesWithTag("playlist_grid").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(name).assertDoesNotExist()
        grid.performScrollToNode(hasText("The Beatles · Essentials"))
        compose.onNodeWithText("The Beatles · Essentials").assertIsDisplayed()
    }
    @Test fun settingsBuildCorrectExternalIntents() {
        Intents.init()
        try {
            intending(anyIntent()).respondWith(ActivityResult(Activity.RESULT_OK,null))
            compose.onNodeWithContentDescription("Настройки").performClick()
            compose.onNodeWithText("Поделиться приложением").performClick()
            val share=Intents.getIntents().last()
            assertEquals(Intent.ACTION_CHOOSER,share.action)
            @Suppress("DEPRECATION") val payload=share.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)!!
            assertEquals(Intent.ACTION_SEND,payload.action);assertEquals("text/plain",payload.type)
            assertTrue(payload.getStringExtra(Intent.EXTRA_TEXT)!!.contains("Playlist Maker"))
            compose.onNodeWithText("Написать разработчикам").performClick()
            val mail=Intents.getIntents().last()
            assertEquals(Intent.ACTION_SENDTO,mail.action);assertEquals("mailto",mail.data!!.scheme)
            assertArrayEquals(arrayOf("a.plygun2000@yandex.ru"),mail.getStringArrayExtra(Intent.EXTRA_EMAIL))
            assertEquals("Сообщение разработчикам и разработчицам приложения Playlist Maker",mail.getStringExtra(Intent.EXTRA_SUBJECT))
            compose.onNodeWithText("Пользовательское соглашение").performClick()
            assertEquals("https://yandex.ru/legal/practicum_offer/",Intents.getIntents().last().dataString)
        } finally {Intents.release()}
    }
    @Test fun queryAndNavigationSurviveActivityRecreation() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Учебный поиск"))
        compose.onNodeWithText("Учебный поиск").performClick()
        compose.onNodeWithTag("search_input").performTextInput("Beatles")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("search_input").assertTextContains("Beatles")
        compose.onNodeWithContentDescription("Найти треки").performClick()
        waitFor("Yesterday")
        capture("search")
    }
    @Test fun themeAndFavoritesRemainAfterRecreation() {
        compose.onNodeWithContentDescription("Настройки").performClick()
        val before=compose.onNode(isToggleable()).fetchSemanticsNode().config[SemanticsProperties.ToggleableState]
        compose.onNode(isToggleable()).performClick()
        compose.activityRule.scenario.recreate()
        assertNotEquals(before,compose.onNode(isToggleable()).fetchSemanticsNode().config[SemanticsProperties.ToggleableState])
        compose.onNode(isToggleable()).performClick()
        back()
        compose.onNodeWithText("Избранное").performClick()
        compose.onNodeWithText("Here Comes the Sun").performClick()
        compose.onNodeWithContentDescription("Убрать из избранного").performScrollTo().performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithContentDescription("В избранное").performScrollTo().assertExists().performClick()
    }
    private fun capture(name: String) {
        compose.waitForIdle()
        val descriptor=InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /sdcard/Download/playlist-demo-$name.png")
        FileInputStream(descriptor.fileDescriptor).use { it.readBytes() }
        descriptor.close()
    }
}
