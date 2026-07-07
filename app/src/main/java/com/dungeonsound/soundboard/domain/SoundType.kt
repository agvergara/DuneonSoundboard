package com.dungeonsound.soundboard.domain

/**
 * How a sound behaves when its button is pressed.
 *
 * [ONE_SHOT] plays once and stops on its own (a sword clash, a roar).
 * [LOOP] keeps playing until it is toggled off (tavern music, rain).
 *
 * This distinction is the single fact the UI and player need in order to
 * decide between "fire and forget" and "toggle on/off" behaviour.
 */
enum class SoundType {
    ONE_SHOT,
    LOOP,
}
