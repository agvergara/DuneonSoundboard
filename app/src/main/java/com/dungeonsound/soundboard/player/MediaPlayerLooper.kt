package com.dungeonsound.soundboard.player

import android.content.Context
import android.media.MediaPlayer
import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Plays looping ambience/music using one [MediaPlayer] per active loop. MediaPlayer
 * streams from the resource rather than loading it fully into memory, which suits the
 * longer files that back tavern music, rain, and so on. Several loops can run at once.
 */
class MediaPlayerLooper(private val context: Context) {

    private val players = mutableMapOf<String, MediaPlayer>()   // sound id -> its looping player
    private val oneShots = mutableListOf<MediaPlayer>()         // transient play-once players

    fun startLoop(sound: SoundEffect) {
        if (players.containsKey(sound.id)) return   // already looping
        val resId = resolveRawResId(context, sound.resourceName)
        if (resId == 0) return
        val player = MediaPlayer.create(context, resId) ?: return
        player.isLooping = true
        player.setOnErrorListener { _, _, _ -> true }
        player.start()
        players[sound.id] = player
    }

    /** Play a (typically longer) sound a single time, cleaning itself up when finished. */
    fun playOnce(sound: SoundEffect) {
        val resId = resolveRawResId(context, sound.resourceName)
        if (resId == 0) return
        val player = MediaPlayer.create(context, resId) ?: return
        player.setOnErrorListener { _, _, _ -> true }
        player.setOnCompletionListener {
            oneShots.remove(it)
            it.release()
        }
        oneShots += player
        player.start()
    }

    fun stopLoop(sound: SoundEffect) {
        players.remove(sound.id)?.let(::releasePlayer)
    }

    fun stopAll() {
        players.values.forEach(::releasePlayer)
        players.clear()
        oneShots.forEach(::releasePlayer)
        oneShots.clear()
    }

    fun release() = stopAll()

    private fun releasePlayer(player: MediaPlayer) {
        runCatching { if (player.isPlaying) player.stop() }
        player.release()
    }
}
