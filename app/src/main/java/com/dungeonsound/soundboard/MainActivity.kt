package com.dungeonsound.soundboard

import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dungeonsound.soundboard.data.DefaultSoundRepository
import com.dungeonsound.soundboard.player.CompositeSoundPlayer
import com.dungeonsound.soundboard.ui.SoundboardScreen
import com.dungeonsound.soundboard.ui.SoundboardViewModel
import com.dungeonsound.soundboard.ui.theme.DungeonSoundboardTheme

/**
 * The single Activity and composition root. It builds the object graph by hand
 * (no DI framework needed at this size) and hosts the Compose UI.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Hardware volume buttons should control media volume while the app is open.
        volumeControlStream = AudioManager.STREAM_MUSIC

        // The factory's create() runs only when the ViewModel is first created, not on
        // every configuration change, so the audio player is built exactly once and is
        // released via ViewModel.onCleared() when the Activity is truly finishing.
        val appContext = applicationContext
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val repository = DefaultSoundRepository()
                val player = CompositeSoundPlayer(appContext, repository.getSounds())
                return SoundboardViewModel(repository, player) as T
            }
        }

        setContent {
            DungeonSoundboardTheme {
                val viewModel: SoundboardViewModel = viewModel(factory = factory)
                val uiState by viewModel.uiState.collectAsState()
                SoundboardScreen(
                    uiState = uiState,
                    onSoundClick = viewModel::onSoundClicked,
                    onStopAll = viewModel::onStopAllClicked,
                    onQueryChange = viewModel::onQueryChanged,
                    onToggleLoop = viewModel::onToggleLoop,
                )
            }
        }
    }
}
