package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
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
}
