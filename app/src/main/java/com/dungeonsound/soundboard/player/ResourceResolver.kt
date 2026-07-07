package com.dungeonsound.soundboard.player

import android.content.Context

/**
 * Turns a catalog [resourceName] like "sword_clash" into its `R.raw.sword_clash` id.
 * Returns 0 if no such file exists, so callers can skip missing sounds gracefully.
 *
 * This is the one spot that bridges the Android-free domain (which uses names)
 * to the Android resource system (which uses ints).
 */
internal fun resolveRawResId(context: Context, resourceName: String): Int =
    context.resources.getIdentifier(resourceName, "raw", context.packageName)
