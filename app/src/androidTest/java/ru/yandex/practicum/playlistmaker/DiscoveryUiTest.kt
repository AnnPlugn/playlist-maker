package ru.yandex.practicum.playlistmaker
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.*
import java.io.FileInputStream
class DiscoveryUiTest {
    @get:Rule val compose=createAndroidComposeRule<MainActivity>()
    @Before fun waitForLibrary() {
        compose.waitUntil(10000) { compose.onAllNodesWithTag("discovery_home").fetchSemanticsNodes().isNotEmpty() }
    }
    private fun scope(name: String) {
        compose.onNodeWithTag("discovery_scopes").performScrollToNode(hasTestTag("scope_$name"))
        compose.onNodeWithTag("scope_$name").performClick()
    }
    private fun capture(name: String) {
        compose.waitForIdle()
        val fd=InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("screencap -p /sdcard/Download/playlist-discovery-$name.png")
        FileInputStream(fd.fileDescriptor).use {it.readBytes()};fd.close()
    }
    @Test fun artistCarouselSupportsMouseButtonsAndTouchSwipes() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasTestTag("artists_carousel"))
        compose.onNodeWithTag("artists_carousel_previous").assertIsNotEnabled()
        compose.onNodeWithTag("artists_carousel_next").performClick()
        compose.onNodeWithTag("artists_carousel_previous").assertIsEnabled().performClick()
        compose.onNodeWithText("The Beatles").assertIsDisplayed()
        compose.onNodeWithTag("artists_carousel_list").performTouchInput {swipeLeft()}
        compose.onNodeWithTag("artists_carousel_previous").assertIsEnabled()
        repeat(21) {
            if(compose.onAllNodes(hasTestTag("artists_carousel_next") and isEnabled()).fetchSemanticsNodes().isNotEmpty()) {
                compose.onNodeWithTag("artists_carousel_next").performClick()
            }
        }
        compose.onNodeWithTag("artists_carousel_next").assertIsNotEnabled()
        compose.onNodeWithText("Nirvana").assertIsDisplayed().performClick()
        compose.onNodeWithText("Подборка приложения · исполнитель").assertIsDisplayed()
    }
    @Test fun artistFanPlaylistAndSavedCopyAreSearchable() {
        compose.onNodeWithContentDescription("Настройки").performClick()
        if(compose.onAllNodes(isOff()).fetchSemanticsNodes().isNotEmpty()) compose.onNode(isToggleable()).performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        capture("home")
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Подборки и фильтры"))
        compose.onNodeWithText("Подборки и фильтры").performClick()
        compose.onNodeWithTag("discovery_query").performTextInput("Daft Punk")
        scope("ARTISTS")
        compose.onNode(hasText("Daft Punk") and !hasSetTextAction()).performClick()
        compose.onNodeWithText("Подборка приложения · исполнитель").assertExists()
        capture("artist")
        compose.onNodeWithContentDescription("Назад").performClick()
        scope("FANS")
        compose.onNodeWithText("After Hours").performClick()
        compose.onNodeWithText("Сохранить плейлист").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Добавлено в медиатеку").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Назад").performClick()
        scope("MINE")
        compose.onNodeWithTag("discovery_results").performScrollToNode(hasText("After Hours"))
        compose.onNodeWithText("After Hours").performClick()
        compose.onNodeWithContentDescription("Ещё").performClick()
        compose.onNodeWithText("Удалить").performClick()
        compose.onNodeWithText("Удалить").performClick()
    }
    @Test fun queryScopeAndLikesSurviveRecreation() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Подборки и фильтры"))
        compose.onNodeWithText("Подборки и фильтры").performClick()
        compose.onNodeWithTag("discovery_query").performTextInput("Yesterday")
        scope("TRACKS")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithTag("discovery_query").assertTextContains("Yesterday")
        compose.onNodeWithTag("scope_TRACKS").assertIsSelected()
        capture("search")
        compose.onNode(hasText("Yesterday") and !hasSetTextAction()).performClick()
        val wasLiked=compose.onAllNodesWithContentDescription("Убрать из избранного").fetchSemanticsNodes().isNotEmpty()
        if(!wasLiked) compose.onNodeWithContentDescription("В избранное").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        scope("LIKED")
        compose.onNode(hasText("Yesterday") and !hasSetTextAction()).assertExists().performClick()
        if(!wasLiked) compose.onNodeWithContentDescription("Убрать из избранного").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Назад").performClick()
        if(!wasLiked) compose.onNodeWithText("Ничего не найдено").assertExists()
    }
    @Test fun realPreviewLoadsPlaysAndPauses() {
        compose.onNodeWithTag("discovery_home").performScrollToNode(hasText("Подборки и фильтры"))
        compose.onNodeWithText("Подборки и фильтры").performClick()
        scope("TRACKS")
        compose.onNodeWithTag("discovery_query").performTextInput("Yesterday")
        compose.onNode(hasText("Yesterday") and !hasSetTextAction()).performClick()
        compose.onNodeWithContentDescription("Воспроизвести").performScrollTo()
        compose.waitUntil(30000) {compose.onAllNodes(hasContentDescription("Воспроизвести") and isEnabled()).fetchSemanticsNodes().isNotEmpty()}
        compose.onNodeWithContentDescription("Воспроизвести").performClick()
        compose.onNodeWithContentDescription("Пауза").assertExists()
        capture("player")
        compose.onNodeWithContentDescription("Пауза").performClick()
        compose.onNodeWithContentDescription("Воспроизвести").assertExists()
    }
}
