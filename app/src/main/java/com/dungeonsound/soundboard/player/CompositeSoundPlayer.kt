package com.dungeonsound.soundboard.player

import android.content.Context
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType

/**
 * The production [SoundPlayer]. It composes the two specialised players and routes
 * each command to the right one: one-shots to [SoundPoolPlayer], loops to
 * [MediaPlayerLooper]. The ViewModel only ever sees the [SoundPlayer] interface,
 * so this wiring can change freely without touching UI logic.
 */
class CompositeSoundPlayer(
    context: Context,
    sounds: List<SoundEffect>,
) : SoundPlayer {

    private val oneShotPlayer = SoundPoolPlayer(context).apply {
        preload(sounds.filter { it.type == SoundType.ONE_SHOT })
    }
    private val loopPlayer = MediaPlayerLooper(context)

    override fun playOnce(sound: SoundEffect) = when (sound.type) {
        SoundType.ONE_SHOT -> oneShotPlayer.playOneShot(sound)
        SoundType.LOOP -> loopPlayer.playOnce(sound)
    }

    override fun startLoop(sound: SoundEffect) = loopPlayer.startLoop(sound)
    override fun stopLoop(sound: SoundEffect) = loopPlayer.stopLoop(sound)
    override fun stopAll() = loopPlayer.stopAll()

    override fun release() {
        oneShotPlayer.release()
        loopPlayer.release()
    }
}
