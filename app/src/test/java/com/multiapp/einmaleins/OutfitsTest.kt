package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OutfitsTest {
    @Test
    fun thresholds() {
        assertEquals(listOf(2, 5, 8, 10, 25, 45, 70, 100), Item.entries.map { it.stars })
        assertEquals(emptyList<Item>(), Outfits.unlocked(1))
        assertEquals(listOf(Item.GLASSES), Outfits.unlocked(2))
        assertEquals(Item.PARTY_HAT, Outfits.next(2))
        assertNull(Outfits.next(100))
    }

    @Test
    fun severalAtOnceAndNoneWithoutGain() {
        assertEquals(listOf(Item.PARTY_HAT, Item.MEADOW), Outfits.newItems(4, 8))
        assertEquals(emptyList<Item>(), Outfits.newItems(8, 8))
    }

    @Test
    fun firstGradeEndsAtFortyEight() {
        assertEquals(48, Outfits.reachable(Grade.VS1) { 0 })
        assertTrue(Outfits.next(48)!!.stars > Outfits.reachable(Grade.VS1) { if (it == Op.PLUS_MINUS) 12 else 0 })
    }

    @Test
    fun everyItemIsReachableFromSecondGrade() =
        assertTrue(Outfits.reachable(Grade.VS2) { 0 } >= Item.entries.maxOf { it.stars })

    @Test
    fun starsFromOtherGradesCount() =
        assertEquals(78, Outfits.reachable(Grade.VS1) { if (it == Op.MULTIPLY) 30 else 0 })

    @Test
    fun oneItemPerSlot() {
        assertEquals(setOf(Item.CROWN), Outfits.toggle(setOf(Item.PARTY_HAT), Item.CROWN))
        assertEquals(emptySet<Item>(), Outfits.toggle(setOf(Item.CROWN), Item.CROWN))
        assertEquals(setOf(Item.CROWN, Item.SPACE), Outfits.toggle(setOf(Item.CROWN), Item.SPACE))
    }

    @Test
    fun savedValueSurvivesAndDamagedValueIsIgnored() {
        val worn = setOf(Item.CROWN, Item.RED_CAPE)
        assertEquals(worn, Outfits.parse(Outfits.format(worn)))
        assertEquals(setOf(Item.CROWN), Outfits.parse("xy,krone,,"))
        assertEquals(emptySet<Item>(), Outfits.parse(null))
    }

    /** Diese Namen stehen auf den Handys der Kinder und dürfen sich nie ändern. */
    @Test
    fun savedNamesStayTheSame() = assertEquals(
        listOf("brille", "partyhut", "wiese", "umhang", "sonnenbrille", "krone", "weltraum", "sternenumhang"),
        Item.entries.map { it.id },
    )

    @Test
    fun goalText() {
        assertEquals("Noch 1 Stern bis zur Brille", Outfits.goalText(1, 126))
        assertEquals("Noch 3 Sterne bis zur Krone", Outfits.goalText(42, 126))
        assertEquals("Du hast alles geholt, was es gerade gibt!", Outfits.goalText(12, 12))
        assertEquals("Dein Kleiderschrank ist voll!", Outfits.goalText(100, 126))
    }
}
