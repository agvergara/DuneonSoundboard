package com.dungeonsound.soundboard.data

import com.dungeonsound.soundboard.domain.SoundEffect

/**
 * Supplies the catalog of sounds shown on the board.
 *
 * Kept as an interface so the source can evolve without touching the UI or player:
 * today it is a hand-written Kotlin list ([DefaultSoundRepository]); tomorrow it could
 * read a JSON manifest from assets, or fetch a remote pack, with no other code changing.
 */
fun interface SoundRepository {
    fun getSounds(): List<SoundEffect>
}
