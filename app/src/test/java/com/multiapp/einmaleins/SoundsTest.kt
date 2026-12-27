package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.sqrt

class SoundsTest {
    private fun loudness(s: Sound) = Chime.samples(s).let { x -> sqrt(x.sumOf { it.toDouble() * it } / x.size) }

    @Test
    fun soundsStartAndEndSoftlyAndNeverClip() {
        for (s in Sound.entries) {
            val x = Chime.samples(s)
            val peak = x.maxOf { abs(it.toInt()) }
            assertTrue("$s $peak", peak in 3000..22000)
            assertTrue("$s Anfang", abs(x.first().toInt()) < 50)
            assertTrue("$s Ende ${x.last()}", abs(x.last().toInt()) < 50)
            assertTrue("$s Länge", x.size < 1.5 * Chime.SAMPLE_RATE)
        }
    }

    @Test
    fun wrongIsQuieterLowerAndShort() {
        assertTrue(loudness(Sound.WRONG) < loudness(Sound.RIGHT))
        assertTrue(Sound.WRONG.notes.maxOf { it.first } < Sound.RIGHT.notes.minOf { it.first })
        assertTrue(Chime.samples(Sound.WRONG).size < 0.6 * Chime.SAMPLE_RATE)
    }

    @Test
    fun middleSchoolGetsTheCalmOne() {
        assertEquals(Sound.DONE, Sound.done(calm = false))
        assertEquals(Sound.DONE_CALM, Sound.done(calm = true))
        assertTrue(Sound.DONE_CALM.notes.size < Sound.DONE.notes.size)
    }
}
