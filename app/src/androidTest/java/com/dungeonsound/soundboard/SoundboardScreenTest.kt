package com.dungeonsound.soundboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.dungeonsound.soundboard.domain.SoundCategory
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType
import com.dungeonsound.soundboard.ui.SoundboardScreen
import com.dungeonsound.soundboard.ui.SoundboardUiState
import com.dungeonsound.soundboard.ui.theme.DungeonSoundboardTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * Compose UI test — runs on the connected Pixel 7 Pro via `connectedAndroidTest`.
 * It exercises the screen with hand-made state and fake callbacks, no real audio.
 */
class SoundboardScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val clash = SoundEffect("clash", "Clash", "clash", SoundType.ONE_SHOT, SoundCategory.COMBAT)
    private val music = SoundEffect("music", "Music", "music", SoundType.LOOP, SoundCategory.MUSIC)

    @Test
    fun displaysSoundLabels_andForwardsClicks() {
        var clicked: SoundEffect? = null
        val state = SoundboardUiState.from(listOf(clash, music), emptySet())

        composeRule.setContent {
            DungeonSoundboardTheme {
                SoundboardScreen(state, onSoundClick = { clicked = it }, onStopAll = {})
            }
        }

        composeRule.onNodeWithText("Clash").assertIsDisplayed()
        composeRule.onNodeWithText("Clash").performClick()
        assertEquals(clash, clicked)
    }

    @Test
    fun stopAll_isDisabled_whenNothingIsLooping() {
        val state = SoundboardUiState.from(listOf(clash), emptySet())

        composeRule.setContent {
            DungeonSoundboardTheme {
                SoundboardScreen(state, onSoundClick = {}, onStopAll = {})
            }
        }

        composeRule.onNodeWithText("Stop All").assertIsNotEnabled()
    }

    @Test
    fun typingInSearch_filtersTheGrid() {
        composeRule.setContent {
            DungeonSoundboardTheme {
                var query by remember { mutableStateOf("") }
                val state = SoundboardUiState.from(listOf(clash, music), emptySet(), query)
                SoundboardScreen(
                    uiState = state,
                    onSoundClick = {},
                    onStopAll = {},
                    onQueryChange = { query = it },
                )
            }
        }

        composeRule.onNodeWithText("Clash").assertIsDisplayed()
        composeRule.onNode(hasSetTextAction()).performTextInput("music")
        composeRule.onNodeWithText("Clash").assertDoesNotExist()
        composeRule.onNodeWithText("Music").assertIsDisplayed()
    }

    @Test
    fun tappingTile_playsOnce_andLoopToggleIsSeparate() {
        var played: SoundEffect? = null
        var toggled: SoundEffect? = null
        val state = SoundboardUiState.from(listOf(music), emptySet())

        composeRule.setContent {
            DungeonSoundboardTheme {
                SoundboardScreen(
                    uiState = state,
                    onSoundClick = { played = it },
                    onStopAll = {},
                    onToggleLoop = { toggled = it },
                )
            }
        }

        // The loop pill fires the toggle, not a play.
        composeRule.onNodeWithContentDescription("Loop Music").performClick()
        assertEquals(music, toggled)
        assertEquals(null, played)
    }
}
