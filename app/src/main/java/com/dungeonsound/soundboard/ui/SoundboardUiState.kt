package com.dungeonsound.soundboard.ui

import com.dungeonsound.soundboard.domain.SoundCategory
import com.dungeonsound.soundboard.domain.SoundEffect

/** One on-screen section: a category header plus the buttons under it. */
data class SoundSection(
    val category: SoundCategory,
    val sounds: List<SoundEffect>,
)

/**
 * Everything the screen needs to render, as one immutable snapshot.
 *
 * @param sections   Sounds grouped by category, in category declaration order.
 * @param loopingIds Ids of sounds currently looping (used to highlight their buttons).
 * @param query      The current search text (echoed back so the field stays in sync).
 */
data class SoundboardUiState(
    val sections: List<SoundSection>,
    val loopingIds: Set<String>,
    val query: String = "",
) {
    val isAnyLooping: Boolean get() = loopingIds.isNotEmpty()

    /** True when a search is active but nothing matched — lets the UI show an empty state. */
    val hasNoResults: Boolean get() = query.isNotBlank() && sections.isEmpty()

    companion object {
        /**
         * Build the grouped, filtered snapshot the screen renders. Pure & testable:
         * sounds are filtered by [query] (matched against label and category name,
         * case-insensitively), then grouped into ordered, non-empty sections.
         */
        fun from(
            sounds: List<SoundEffect>,
            loopingIds: Set<String>,
            query: String = "",
        ): SoundboardUiState {
            val needle = query.trim().lowercase()
            val matched = if (needle.isEmpty()) {
                sounds
            } else {
                sounds.filter { sound ->
                    sound.label.lowercase().contains(needle) ||
                        sound.category.displayName.lowercase().contains(needle)
                }
            }
            val sections = SoundCategory.entries
                .map { category -> SoundSection(category, matched.filter { it.category == category }) }
                .filter { it.sounds.isNotEmpty() }
            return SoundboardUiState(sections = sections, loopingIds = loopingIds, query = query)
        }
    }
}
