package com.dungeonsound.soundboard.player

import android.content.Context
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType

/**
 * The production [SoundPlayer]. It composes the specialised players and routes each
 * command to the right one:
 *
 *  - one-shots and **gapless loops** go to [SoundPoolPlayer] (in-memory, seamless);
 *  - tapping a loopable tile to play it *once* goes to [MediaPlayerOneShot], which can
 *    stream a track of any length.
 *
 * The ViewModel only ever sees the [SoundPlayer] interface, so this wiring can change
 * freely without touching UI logic or tests.
 */
class CompositeSoundPlayer(
    context: Context,
    sounds: List<SoundEffect>,
) : SoundPlayer {

    // Preload everything so both instant one-shots and loops are ready on first tap.
    private val soundPool = SoundPoolPlayer(context).apply { preload(sounds) }
    private val oneShotStreamer = MediaPlayerOneShot(context)

    override fun playOnce(sound: SoundEffect) = when (sound.type) {
        SoundType.ONE_SHOT -> soundPool.playOneShot(sound)
        SoundType.LOOP -> oneShotStreamer.playOnce(sound)
    }

    override fun startLoop(sound: SoundEffect) = soundPool.startLoop(sound)
    override fun stopLoop(sound: SoundEffect) = soundPool.stopLoop(sound)

    override fun stopAll() {
        soundPool.stopAllLoops()
        oneShotStreamer.stopAll()
    }

    override fun release() {
        soundPool.release()
        oneShotStreamer.release()
    }
}
