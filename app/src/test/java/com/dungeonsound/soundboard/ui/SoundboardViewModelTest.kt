package com.dungeonsound.soundboard.ui

import com.dungeonsound.soundboard.data.SoundRepository
import com.dungeonsound.soundboard.domain.SoundCategory
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType
import com.dungeonsound.soundboard.player.FakeSoundPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SoundboardViewModelTest {

    // A small, deterministic catalog so tests don't depend on the real content.
    private val clash = SoundEffect("clash", "Clash", "clash", SoundType.ONE_SHOT, SoundCategory.COMBAT)
    private val roar = SoundEffect("roar", "Roar", "roar", SoundType.ONE_SHOT, SoundCategory.MONSTERS)
    private val music = SoundEffect("music", "Music", "music", SoundType.LOOP, SoundCategory.MUSIC)
    private val rain = SoundEffect("rain", "Rain", "rain", SoundType.LOOP, SoundCategory.AMBIENCE)

    private val fakeRepo = SoundRepository { listOf(clash, roar, music, rain) }
    private lateinit var player: FakeSoundPlayer
    private lateinit var viewModel: SoundboardViewModel

    @Before
    fun setUp() {
        player = FakeSoundPlayer()
        viewModel = SoundboardViewModel(fakeRepo, player)
    }

    // ---- Tap = play once (for every sound type) ----

    @Test
    fun `tapping a one-shot plays it once and does not change loop state`() {
        viewModel.onSoundClicked(clash)

        assertEquals(listOf("clash"), player.playedIds)
        assertTrue(viewModel.uiState.value.loopingIds.isEmpty())
    }

    @Test
    fun `tapping a loopable sound plays it once without starting a loop`() {
        viewModel.onSoundClicked(music)

        assertEquals(listOf("music"), player.playedIds)
        assertTrue(player.startedLoopIds.isEmpty())
        assertFalse(viewModel.uiState.value.isAnyLooping)
    }

    // ---- The loop toggle ----

    @Test
    fun `toggling a loop starts it and marks it looping`() {
        viewModel.onToggleLoop(music)

        assertEquals(listOf("music"), player.startedLoopIds)
        assertEquals(setOf("music"), viewModel.uiState.value.loopingIds)
        assertTrue(viewModel.uiState.value.isAnyLooping)
    }

    @Test
    fun `toggling the same loop twice stops it`() {
        viewModel.onToggleLoop(music) // on
        viewModel.onToggleLoop(music) // off

        assertEquals(listOf("music"), player.startedLoopIds)
        assertEquals(listOf("music"), player.stoppedLoopIds)
        assertFalse(viewModel.uiState.value.isAnyLooping)
    }

    @Test
    fun `multiple loops can be active at once`() {
        viewModel.onToggleLoop(music)
        viewModel.onToggleLoop(rain)

        assertEquals(setOf("music", "rain"), viewModel.uiState.value.loopingIds)
    }

    @Test
    fun `stop all stops the player and clears loop state`() {
        viewModel.onToggleLoop(music)
        viewModel.onToggleLoop(rain)

        viewModel.onStopAllClicked()

        assertEquals(1, player.stopAllCount)
        assertTrue(viewModel.uiState.value.loopingIds.isEmpty())
    }

    // ---- Grouping ----

    @Test
    fun `initial state groups sounds into ordered sections`() {
        val sections = viewModel.uiState.value.sections
        // Combat, Monsters, Ambience, Music — declaration order, empties dropped.
        assertEquals(
            listOf(
                SoundCategory.COMBAT,
                SoundCategory.MONSTERS,
                SoundCategory.AMBIENCE,
                SoundCategory.MUSIC,
            ),
            sections.map { it.category },
        )
        assertTrue(sections.all { it.sounds.isNotEmpty() })
    }

    // ---- Search / filtering ----

    private fun visibleSounds() =
        viewModel.uiState.value.sections.flatMap { it.sounds }

    @Test
    fun `search filters to sounds whose label matches`() {
        viewModel.onQueryChanged("clash")

        assertEquals(listOf(clash), visibleSounds())
        assertEquals("clash", viewModel.uiState.value.query)
    }

    @Test
    fun `search also matches on category name`() {
        viewModel.onQueryChanged("monster") // matches the Monsters category, not any label

        assertEquals(listOf(roar), visibleSounds())
    }

    @Test
    fun `search is case-insensitive`() {
        viewModel.onQueryChanged("RAIN")

        assertEquals(listOf(rain), visibleSounds())
    }

    @Test
    fun `clearing the search restores every sound`() {
        viewModel.onQueryChanged("clash")
        viewModel.onQueryChanged("")

        assertEquals(4, visibleSounds().size)
        assertFalse(viewModel.uiState.value.hasNoResults)
    }

    @Test
    fun `a search with no matches reports no results`() {
        viewModel.onQueryChanged("dragon-that-does-not-exist")

        assertTrue(visibleSounds().isEmpty())
        assertTrue(viewModel.uiState.value.hasNoResults)
    }

    @Test
    fun `filtering never stops an active loop`() {
        viewModel.onToggleLoop(music)      // start the music loop
        viewModel.onQueryChanged("clash")  // filter it out of view

        assertTrue(viewModel.uiState.value.isAnyLooping)
        assertEquals(setOf("music"), viewModel.uiState.value.loopingIds)
        assertTrue(player.stoppedLoopIds.isEmpty())
    }
}
