package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PictureLayoutTest {
    @Test
    fun platesKeepFullSizeWhenThereIsRoom() {
        assertEquals(44f, PictureLayout.plateRadius(width = 314f, plates = 3, maxRadius = 44f, gap = 16f), 0.01f)
    }

    @Test
    fun platesShrinkToFitNarrowPhones() {
        for (width in listOf(284f, 244f)) { // Innenbreite der Karte bei 360dp und 320dp breiten Handys
            val r = PictureLayout.plateRadius(width, plates = 3, maxRadius = 44f, gap = 16f)
            assertTrue("3 Teller passen in $width", 3 * 2 * r + 2 * 16f <= width + 0.01f)
        }
    }
}
