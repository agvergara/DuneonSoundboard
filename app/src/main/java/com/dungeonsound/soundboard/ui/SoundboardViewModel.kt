package com.dungeonsound.soundboard.ui

import androidx.lifecycle.ViewModel
import com.dungeonsound.soundboard.data.SoundRepository
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.player.SoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Owns the board's state and translates button presses into player commands.
 *
 * It is the single source of truth for which loops are on. The player just obeys.
 * No coroutines or Android framework calls happen here, so it runs in plain JVM tests.
 */
class SoundboardViewModel(
    repository: SoundRepository,
    private val player: SoundPlayer,
) : ViewModel() {

    private val allSounds: List<SoundEffect> = repository.getSounds()
    private var query: String = ""

    private val _uiState = MutableStateFlow(SoundboardUiState.from(allSounds, emptySet()))
    val uiState: StateFlow<SoundboardUiState> = _uiState.asStateFlow()

    /** Called when a sound tile is tapped: always plays the sound once. */
    fun onSoundClicked(sound: SoundEffect) {
        player.playOnce(sound)
    }

    /** Called by the loop control on a loopable tile: starts or stops its loop. */
    fun onToggleLoop(sound: SoundEffect) {
        val current = _uiState.value.loopingIds
        if (sound.id in current) {
            player.stopLoop(sound)
            publish(current - sound.id)
        } else {
            player.startLoop(sound)
            publish(current + sound.id)
        }
    }

    /** Called as the user types in the search field. Filtering never affects playback. */
    fun onQueryChanged(newQuery: String) {
        query = newQuery
        publish(_uiState.value.loopingIds)
    }

    /** Called by the "Stop All" control. */
    fun onStopAllClicked() {
        player.stopAll()
        publish(emptySet())
    }

    private fun publish(loopingIds: Set<String>) {
        _uiState.value = SoundboardUiState.from(allSounds, loopingIds, query)
    }

    override fun onCleared() {
        player.release()
    }
}
