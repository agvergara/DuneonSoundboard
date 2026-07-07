package com.dungeonsound.soundboard.player

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Plays sounds through [SoundPool]. Samples are decoded into memory up front, which
 * gives two things a soundboard needs:
 *
 *  - **Instant, overlapping one-shots** (two sword clashes at once, etc.).
 *  - **Gapless loops.** SoundPool repeats the in-memory PCM buffer with no gap at the
 *    loop point — unlike [android.media.MediaPlayer], whose `isLooping` restarts the
 *    track and leaves an audible cut.
 *
 * SoundPool keeps samples in memory, so it suits short clips and loopable textures.
 * Long single-play tracks are handled separately by [MediaPlayerOneShot].
 */
class SoundPoolPlayer(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    private val sampleIds = mutableMapOf<String, Int>()          // resourceName -> sample id
    private val loaded = mutableSetOf<Int>()                     // sample ids finished loading
    private val pendingOneShots = mutableSetOf<Int>()            // sample ids to play once on load
    private val pendingLoops = mutableMapOf<Int, MutableSet<String>>() // sample id -> sound ids to loop on load
    private val loopStreams = mutableMapOf<String, Int>()        // sound id -> active loop stream id

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loaded += sampleId
                if (pendingOneShots.remove(sampleId)) playSample(sampleId, loop = 0)
                pendingLoops.remove(sampleId)?.forEach { soundId -> startLoopStream(soundId, sampleId) }
            }
        }
    }

    /** Decode the given sounds into memory ahead of first use. */
    fun preload(sounds: List<SoundEffect>) = sounds.forEach { load(it) }

    /** Play [sound] a single time. */
    fun playOneShot(sound: SoundEffect) {
        val sampleId = sampleIds[sound.resourceName] ?: load(sound) ?: return
        if (sampleId in loaded) playSample(sampleId, loop = 0) else pendingOneShots += sampleId
    }

    /** Start [sound] looping seamlessly. No-op if it is already looping. */
    fun startLoop(sound: SoundEffect) {
        if (loopStreams.containsKey(sound.id)) return
        val sampleId = sampleIds[sound.resourceName] ?: load(sound) ?: return
        if (sampleId in loaded) {
            startLoopStream(sound.id, sampleId)
        } else {
            pendingLoops.getOrPut(sampleId) { mutableSetOf() } += sound.id
        }
    }

    /** Stop [sound]'s loop (and cancel it if it was still waiting to start). */
    fun stopLoop(sound: SoundEffect) {
        loopStreams.remove(sound.id)?.let { soundPool.stop(it) }
        pendingLoops.values.forEach { it.remove(sound.id) }
    }

    /** Stop every loop. Transient one-shots are short and left to finish naturally. */
    fun stopAllLoops() {
        loopStreams.values.forEach { soundPool.stop(it) }
        loopStreams.clear()
        pendingLoops.clear()
    }

    fun release() {
        soundPool.release()
        sampleIds.clear()
        loaded.clear()
        pendingOneShots.clear()
        pendingLoops.clear()
        loopStreams.clear()
    }

    private fun startLoopStream(soundId: String, sampleId: Int) {
        val stream = soundPool.play(sampleId, 1f, 1f, /* priority = */ 1, /* loop = */ -1, /* rate = */ 1f)
        if (stream != 0) loopStreams[soundId] = stream   // -1 loop = repeat forever, gaplessly
    }

    /** Loads a sound if needed; returns its sample id, or null if the file is missing. */
    private fun load(sound: SoundEffect): Int? {
        sampleIds[sound.resourceName]?.let { return it }
        val resId = resolveRawResId(context, sound.resourceName)
        if (resId == 0) return null
        val sampleId = soundPool.load(context, resId, /* priority = */ 1)
        sampleIds[sound.resourceName] = sampleId
        return sampleId
    }

    private fun playSample(sampleId: Int, loop: Int) {
        soundPool.play(sampleId, /* left */ 1f, /* right */ 1f, /* priority */ 1, loop, /* rate */ 1f)
    }

    private companion object {
        // Enough headroom for several concurrent loops plus overlapping one-shots.
        const val MAX_STREAMS = 24
    }
}
