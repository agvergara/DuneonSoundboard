package com.dungeonsound.soundboard.data

import com.dungeonsound.soundboard.domain.SoundEffect
import com.dungeonsound.soundboard.domain.SoundType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DefaultSoundRepositoryTest {

    private lateinit var repository: SoundRepository

    @Before
    fun setUp() {
        repository = DefaultSoundRepository()
    }

    @Test
    fun `catalog is not empty`() {
        assertFalse(repository.getSounds().isEmpty())
    }

    @Test
    fun `every sound id is unique`() {
        val ids = repository.getSounds().map { it.id }
        assertEquals("Duplicate sound ids found", ids.size, ids.toSet().size)
    }

    @Test
    fun `every resource name is unique`() {
        val names = repository.getSounds().map { it.resourceName }
        assertEquals("Duplicate resource names found", names.size, names.toSet().size)
    }

    @Test
    fun `every resource name is a valid res raw identifier`() {
        repository.getSounds().forEach { sound ->
            assertTrue(
                "Invalid resourceName: ${sound.resourceName}",
                SoundEffect.RESOURCE_NAME_REGEX.matches(sound.resourceName),
            )
        }
    }

    @Test
    fun `catalog contains both one-shot and looping sounds`() {
        val types = repository.getSounds().map { it.type }.toSet()
        assertTrue("Expected at least one ONE_SHOT", SoundType.ONE_SHOT in types)
        assertTrue("Expected at least one LOOP", SoundType.LOOP in types)
    }

    @Test
    fun `no sound has a blank label`() {
        assertTrue(repository.getSounds().none { it.label.isBlank() })
    }
}
