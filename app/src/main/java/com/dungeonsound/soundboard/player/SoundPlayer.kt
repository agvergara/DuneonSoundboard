package com.dungeonsound.soundboard.player

import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Plays sounds. Intentionally a "dumb executor": it holds no opinion about which
 * loops are active — the [com.dungeonsound.soundboard.ui.SoundboardViewModel] owns
 * that state. Keeping this an interface lets the ViewModel be tested against a fake,
 * with zero Android audio dependencies.
 */
interface SoundPlayer {
    /** Play [sound] a single time. Works for any sound; multiple presses may overlap. */
    fun playOnce(sound: SoundEffect)

    /** Begin looping [sound]. No-op if it is already looping. */
    fun startLoop(sound: SoundEffect)

    /** Stop looping [sound]. No-op if it is not looping. */
    fun stopLoop(sound: SoundEffect)

    /** Stop every currently playing sound (loops and one-shot playbacks alike). */
    fun stopAll()

    /** Free all native resources. Call when the screen/app is done. */
    fun release()
}
