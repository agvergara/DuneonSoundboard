package com.dungeonsound.soundboard.player

import android.content.Context
import android.media.MediaPlayer
import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Plays a sound a single time via [MediaPlayer]. Used for tapping a loopable tile
 * (ambience/music) to fire it once: MediaPlayer streams from the resource rather than
 * loading it into memory, so it copes with tracks of any length. Looping is handled
 * elsewhere by [SoundPoolPlayer], which loops gaplessly.
 */
class MediaPlayerOneShot(private val context: Context) {

    private val active = mutableListOf<MediaPlayer>()

    fun playOnce(sound: SoundEffect) {
        val resId = resolveRawResId(context, sound.resourceName)
        if (resId == 0) return
        val player = MediaPlayer.create(context, resId) ?: return
        player.setOnErrorListener { _, _, _ -> true }
        player.setOnCompletionListener {
            active.remove(it)
            it.release()
        }
        active += player
        player.start()
    }

    fun stopAll() {
        active.forEach(::releasePlayer)
        active.clear()
    }

    fun release() = stopAll()

    private fun releasePlayer(player: MediaPlayer) {
        runCatching { if (player.isPlaying) player.stop() }
        player.release()
    }
}
