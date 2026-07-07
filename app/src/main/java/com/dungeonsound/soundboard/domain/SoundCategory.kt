package com.dungeonsound.soundboard.domain

/**
 * A visual grouping of sounds on the board.
 *
 * Categories are ordered as declared here; that same order is used for the
 * on-screen sections. Adding a new section is as simple as adding an entry.
 */
enum class SoundCategory(val displayName: String, val emoji: String) {
    COMBAT("Combat", "\u2694\uFE0F"),        // ⚔️
    MONSTERS("Monsters", "\uD83D\uDC09"),      // 🐉
    AMBIENCE("Ambience", "\uD83C\uDF32"),      // 🌲
    MUSIC("Music", "\uD83C\uDFB5"),            // 🎵
}
