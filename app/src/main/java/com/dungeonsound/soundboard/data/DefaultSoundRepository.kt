package com.dungeonsound.soundboard.data

import com.dungeonsound.soundboard.domain.SoundCategory
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType

/**
 * The built-in sound catalog.
 *
 * ┌─────────────────────────────────────────────────────────────────────┐
 * │  TO ADD A NEW SOUND (the whole job — two steps):                      │
 * │   1. Drop the audio file into  app/src/main/res/raw/  e.g. horn.wav   │
 * │      (lowercase name, no spaces; .wav / .ogg / .mp3 all work).        │
 * │   2. Add one line to the list below referencing that file by name.    │
 * │  The button appears automatically, grouped under its category.        │
 * └─────────────────────────────────────────────────────────────────────┘
 *
 * `id` and `resourceName` are the same here for simplicity, but they don't have to be.
 */
class DefaultSoundRepository : SoundRepository {

    override fun getSounds(): List<SoundEffect> = SOUNDS

    private companion object {
        val SOUNDS: List<SoundEffect> = listOf(
            // ---------------- COMBAT (one-shot) ----------------
            SoundEffect("sword_clash", "Sword Clash", "sword_clash", SoundType.ONE_SHOT, SoundCategory.COMBAT, "\u2694\uFE0F"),
            SoundEffect("arrow_shot", "Arrow Shot", "arrow_shot", SoundType.ONE_SHOT, SoundCategory.COMBAT, "\uD83C\uDFF9"),
            SoundEffect("shield_block", "Shield Block", "shield_block", SoundType.ONE_SHOT, SoundCategory.COMBAT, "\uD83D\uDEE1\uFE0F"),
            SoundEffect("spell_cast", "Spell Cast", "spell_cast", SoundType.ONE_SHOT, SoundCategory.COMBAT, "\u2728"),
            SoundEffect("critical_hit", "Critical Hit", "critical_hit", SoundType.ONE_SHOT, SoundCategory.COMBAT, "\uD83D\uDCA5"),

            // ---------------- MONSTERS (one-shot) ----------------
            SoundEffect("dragon_roar", "Dragon Roar", "dragon_roar", SoundType.ONE_SHOT, SoundCategory.MONSTERS, "\uD83D\uDC09"),
            SoundEffect("goblin_snarl", "Goblin Snarl", "goblin_snarl", SoundType.ONE_SHOT, SoundCategory.MONSTERS, "\uD83D\uDC7A"),
            SoundEffect("zombie_groan", "Zombie Groan", "zombie_groan", SoundType.ONE_SHOT, SoundCategory.MONSTERS, "\uD83E\uDDDF"),
            SoundEffect("wolf_howl", "Wolf Howl", "wolf_howl", SoundType.ONE_SHOT, SoundCategory.MONSTERS, "\uD83D\uDC3A"),

            // ---------------- AMBIENCE (looping) ----------------
            SoundEffect("tavern_chatter", "Tavern Chatter", "tavern_chatter", SoundType.LOOP, SoundCategory.AMBIENCE, "\uD83C\uDF7B"),
            SoundEffect("campfire", "Campfire", "campfire", SoundType.LOOP, SoundCategory.AMBIENCE, "\uD83D\uDD25"),
            SoundEffect("rain", "Rain", "rain", SoundType.LOOP, SoundCategory.AMBIENCE, "\uD83C\uDF27\uFE0F"),
            SoundEffect("cave_drips", "Cave Drips", "cave_drips", SoundType.LOOP, SoundCategory.AMBIENCE, "\uD83D\uDCA7"),

            // ---------------- MUSIC (looping) ----------------
            SoundEffect("tavern_music", "Tavern Music", "tavern_music", SoundType.LOOP, SoundCategory.MUSIC, "\uD83C\uDFBB"),
            SoundEffect("battle_music", "Battle Music", "battle_music", SoundType.LOOP, SoundCategory.MUSIC, "\uD83E\uDD41"),
        )
    }
}
