package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class AvatarsTest {
    @Test
    fun everyAnimalHasItsOwnDrawing() {
        val looks = ProfileRules.AVATARS.map { Avatars.look(it) }
        looks.forEach { assertNotSame("Tier ohne Bild", Avatars.unknown, it) }
        assertEquals(ProfileRules.AVATARS.size, looks.map { it.drawable }.toSet().size)
        assertEquals(ProfileRules.AVATARS.size, looks.map { it.name }.toSet().size)
    }

    @Test
    fun unknownAvatarStillShowsAPicture() {
        assertSame(Avatars.unknown, Avatars.look("🙂"))
    }

    @Test
    fun everyItemHasItsOwnDrawing() =
        assertEquals(Item.entries.size, Item.entries.map { Avatars.drawable(it) }.toSet().size)

    @Test
    fun clothesSitOnTheAnimal() {
        (ProfileRules.AVATARS.map { Avatars.look(it) } + Avatars.unknown).forEach { look ->
            listOf(look.eyes, look.head).forEach { a ->
                assertTrue(look.name, a.x in 0f..64f && a.y in 0f..64f && a.scale in 0.4f..1.5f)
            }
        }
    }

    @Test
    fun spokenDescriptionNamesTheClothes() {
        assertEquals("Fuchs", Avatars.describe("🦊", emptySet()))
        assertEquals("Fuchs. Angezogen: Brille", Avatars.describe("🦊", setOf(Item.GLASSES)))
        assertEquals("Fuchs. Angezogen: Brille, Roter Umhang und Krone", Avatars.describe("🦊", setOf(Item.CROWN, Item.RED_CAPE, Item.GLASSES)))
    }
}
