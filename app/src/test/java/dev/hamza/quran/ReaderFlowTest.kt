package dev.hamza.quran

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h852dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ReaderFlowTest {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()

    @Test fun searchOpenBookmarkAndResumeAfterRecreation() {
        ui.waitUntil(30000) { ui.onAllNodesWithText("Surah index").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Search surahs").performClick()
        ui.onNodeWithText("Surah name or number").performTextInput("١")
        ui.onNodeWithText("Al-Fatihah").performClick()
        ui.onNodeWithText("1:1").assertIsDisplayed()
        ui.onNodeWithText("Text size").performClick()
        ui.onNodeWithText("Large").performClick()
        org.junit.Assert.assertEquals(33, ui.activity.getSharedPreferences("reader", 0).getInt("readingSize", 0))
        ui.onAllNodesWithContentDescription("Bookmark")[0].performClick()
        ui.onNodeWithContentDescription("All surahs").performClick()
        ui.onNodeWithContentDescription("Close search").performClick()
        ui.activityRule.scenario.recreate()
        ui.waitUntil(30000) { ui.onAllNodesWithText("Resume verse 1  →").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Resume verse 1  →").performClick()
        ui.onNodeWithContentDescription("Remove bookmark").performClick()
        ui.onNodeWithContentDescription("All surahs").performClick()
        ui.onNodeWithText("Resume verse 1  →").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w800dp-h1100dp-night")
    fun lastSurahLoadsInDarkTabletLayout() {
        ui.waitUntil(30000) { ui.onAllNodesWithText("Surah index").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithContentDescription("Search surahs").performClick()
        ui.onNodeWithText("Surah name or number").performTextInput("١١٤")
        ui.onNodeWithText("An-Nas").performClick()
        ui.onNode(hasScrollAction()).performScrollToIndex(6)
        ui.onNodeWithText("114:6").assertIsDisplayed()
    }

    @Test fun quickLinkOpensAyatulKursi() {
        ui.waitUntil(30000) { ui.onAllNodesWithText("Ayatul Kursi").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Ayatul Kursi").performClick()
        ui.onNodeWithText("2:255").assertIsDisplayed()
    }
}
