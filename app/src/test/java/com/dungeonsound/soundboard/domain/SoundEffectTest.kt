package com.dungeonsound.soundboard.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class SoundEffectTest {

    private fun valid() = SoundEffect(
        id = "sword_clash",
        label = "Sword Clash",
        resourceName = "sword_clash",
        type = SoundType.ONE_SHOT,
        category = SoundCategory.COMBAT,
    )

    @Test
    fun `emoji defaults to empty string`() {
        assertEquals("", valid().emoji)
    }

    @Test
    fun `accepts a valid lowercase underscore resource name`() {
        // Should not throw.
        val effect = valid().copy(resourceName = "goblin_snarl_2")
        assertEquals("goblin_snarl_2", effect.resourceName)
    }

    @Test
    fun `rejects resource name with uppercase letters`() {
        assertThrows(IllegalArgumentException::class.java) {
            valid().copy(resourceName = "SwordClash")
        }
    }

    @Test
    fun `rejects resource name with spaces or dashes`() {
        assertThrows(IllegalArgumentException::class.java) {
            valid().copy(resourceName = "sword clash")
        }
        assertThrows(IllegalArgumentException::class.java) {
            valid().copy(resourceName = "sword-clash")
        }
    }

    @Test
    fun `rejects resource name starting with a digit`() {
        assertThrows(IllegalArgumentException::class.java) {
            valid().copy(resourceName = "2swords")
        }
    }

    @Test
    fun `rejects blank id and blank label`() {
        assertThrows(IllegalArgumentException::class.java) { valid().copy(id = "  ") }
        assertThrows(IllegalArgumentException::class.java) { valid().copy(label = "") }
    }

    @Test
    fun `equality is by value`() {
        assertTrue(valid() == valid())
    }
}
