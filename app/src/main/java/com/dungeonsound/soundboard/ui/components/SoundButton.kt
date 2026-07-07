package com.dungeonsound.soundboard.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType

/**
 * A single tappable tile.
 *
 * Tapping the tile always plays the sound once. Loopable sounds also show a small
 * "Loop" toggle; while a loop is running the whole tile is highlighted so it's obvious
 * at a glance which loops are active.
 */
@Composable
fun SoundButton(
    sound: SoundEffect,
    isActive: Boolean,
    onClick: () -> Unit,
    onToggleLoop: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isLoop = sound.type == SoundType.LOOP
    val container =
        if (isActive) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant
    val content =
        if (isActive) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        onClick = onClick,
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = if (isActive) 8.dp else 1.dp,
        modifier = modifier
            .aspectRatio(1f)
            .semantics { contentDescription = "${sound.label}, ${sound.category.displayName}. Tap to play." },
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (sound.emoji.isNotEmpty()) {
                Text(text = sound.emoji, fontSize = 30.sp)
            }
            Text(
                text = sound.label,
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.padding(top = 6.dp),
            )
            if (isLoop) {
                LoopToggle(
                    label = sound.label,
                    isActive = isActive,
                    onToggle = onToggleLoop,
                    onPrimary = isActive,
                )
            }
        }
    }
}

/** Small pill that starts/stops looping without triggering the tile's play-once tap. */
@Composable
private fun LoopToggle(
    label: String,
    isActive: Boolean,
    onToggle: () -> Unit,
    onPrimary: Boolean,
) {
    val pillColor =
        if (onPrimary) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.20f)
        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    val pillContent =
        if (onPrimary) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.primary

    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(percent = 50),
        color = pillColor,
        contentColor = pillContent,
        modifier = Modifier
            .padding(top = 6.dp)
            .semantics {
                contentDescription = if (isActive) "Stop looping $label" else "Loop $label"
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Loop,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = if (isActive) "Looping" else "Loop",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 3.dp),
            )
        }
    }
}
