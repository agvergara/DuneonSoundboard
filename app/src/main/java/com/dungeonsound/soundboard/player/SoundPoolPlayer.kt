package com.dungeonsound.soundboard.player

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Plays short one-shot effects using [SoundPool] — the right tool for low-latency,
 * possibly-overlapping SFX (two sword clashes at once, etc.). Samples are decoded into
 * memory up front so taps fire instantly.
 *
 * Not for long audio: looping ambience/music is handled by [MediaPlayerLooper].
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

    private val sampleIds = mutableMapOf<String, Int>()   // resourceName -> SoundPool sample id
    private val loaded = mutableSetOf<Int>()
    private val pendingPlays = mutableSetOf<Int>()

    init {
        soundPool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) {
                loaded += sampleId
                if (pendingPlays.remove(sampleId)) play(sampleId)
            }
        }
    }

    /** Decode the given one-shot sounds into memory ahead of first use. */
    fun preload(sounds: List<SoundEffect>) {
        sounds.forEach { load(it) }
    }

    fun playOneShot(sound: SoundEffect) {
        val sampleId = sampleIds[sound.resourceName] ?: load(sound) ?: return
        if (sampleId in loaded) play(sampleId) else pendingPlays += sampleId
    }

    fun release() {
        soundPool.release()
        sampleIds.clear()
        loaded.clear()
        pendingPlays.clear()
    }

    /** Loads a sound if not already loaded; returns its sample id, or null if the file is missing. */
    private fun load(sound: SoundEffect): Int? {
        sampleIds[sound.resourceName]?.let { return it }
        val resId = resolveRawResId(context, sound.resourceName)
        if (resId == 0) return null
        val sampleId = soundPool.load(context, resId, /* priority = */ 1)
        sampleIds[sound.resourceName] = sampleId
        return sampleId
    }

    private fun play(sampleId: Int) {
        soundPool.play(sampleId, /* left */ 1f, /* right */ 1f, /* priority */ 1, /* loop */ 0, /* rate */ 1f)
    }

    private companion object {
        const val MAX_STREAMS = 8
    }
}
