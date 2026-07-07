package com.dungeonsound.soundboard.domain

/**
 * One playable button on the board.
 *
 * Note that this class deliberately holds a [resourceName] STRING (e.g. "sword_clash")
 * rather than an Android `R.raw.*` integer id. That keeps the whole domain layer free
 * of Android dependencies, so it can be unit-tested on a plain JVM in milliseconds.
 * The player layer resolves the name to a real resource id at play time.
 *
 * @param id          Stable unique key (used by the UI and player to track state).
 * @param label       Human-facing button text ("Sword Clash").
 * @param resourceName File name in `res/raw` WITHOUT extension ("sword_clash").
 *                     Must be a valid Android resource name: lowercase letters,
 *                     digits and underscores, starting with a letter.
 * @param type        One-shot or looping. See [SoundType].
 * @param category    Which on-screen section it belongs to.
 * @param emoji       Optional glyph shown on the button. Empty string means none.
 */
data class SoundEffect(
    val id: String,
    val label: String,
    val resourceName: String,
    val type: SoundType,
    val category: SoundCategory,
    val emoji: String = "",
) {
    init {
        require(id.isNotBlank()) { "SoundEffect id must not be blank" }
        require(label.isNotBlank()) { "SoundEffect label must not be blank" }
        require(RESOURCE_NAME_REGEX.matches(resourceName)) {
            "resourceName '$resourceName' is not a valid res/raw name " +
                "(use lowercase letters, digits and underscores, starting with a letter)"
        }
    }

    companion object {
        /** Android resource-name rules for files under res/raw. */
        val RESOURCE_NAME_REGEX = Regex("^[a-z][a-z0-9_]*$")
    }
}
