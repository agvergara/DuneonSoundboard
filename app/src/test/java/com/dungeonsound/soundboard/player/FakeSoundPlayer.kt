package com.dungeonsound.soundboard.player

import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Hand-written test double (a "fake") standing in for a real audio player.
 * Records every interaction so tests can assert exactly what the ViewModel asked for.
 * Preferred over a mocking library here: it reads clearly and adds no dependency.
 */
class FakeSoundPlayer : SoundPlayer {
    val playedIds = mutableListOf<String>()
    val startedLoopIds = mutableListOf<String>()
    val stoppedLoopIds = mutableListOf<String>()
    var stopAllCount = 0
        private set
    var released = false
        private set

    override fun playOnce(sound: SoundEffect) { playedIds += sound.id }
    override fun startLoop(sound: SoundEffect) { startedLoopIds += sound.id }
    override fun stopLoop(sound: SoundEffect) { stoppedLoopIds += sound.id }
    override fun stopAll() { stopAllCount++ }
    override fun release() { released = true }
}
