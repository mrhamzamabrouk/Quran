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
        ui.waitUntil(30000) { ui.onAllNodesWithText("Al-Fatihah").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Surah name or number").performTextInput("١")
        ui.onNodeWithText("Al-Fatihah").performClick()
        ui.onNodeWithText("1:1").assertIsDisplayed()
        ui.onNodeWithText("Text size").performClick()
        ui.onNodeWithText("Large").performClick()
        org.junit.Assert.assertEquals(33, ui.activity.getSharedPreferences("reader", 0).getInt("readingSize", 0))
        ui.onAllNodesWithText("Bookmark")[0].performClick()
        ui.onNodeWithText("‹  All surahs").performClick()
        ui.activityRule.scenario.recreate()
        ui.waitUntil(30000) { ui.onAllNodesWithText("Resume Al-Fatihah · 1").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Resume Al-Fatihah · 1").performClick()
        ui.onNodeWithText("Remove bookmark").performClick()
        ui.onNodeWithText("‹  All surahs").performClick()
        ui.onNodeWithText("Resume Al-Fatihah · 1").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w800dp-h1100dp-night")
    fun lastSurahLoadsInDarkTabletLayout() {
        ui.waitUntil(30000) { ui.onAllNodesWithText("Al-Fatihah").fetchSemanticsNodes().isNotEmpty() }
        ui.onNodeWithText("Surah name or number").performTextInput("١١٤")
        ui.onNodeWithText("An-Nas").performClick()
        ui.onNode(hasScrollAction()).performScrollToIndex(5)
        ui.onNodeWithText("114:6").assertIsDisplayed()
    }
}
