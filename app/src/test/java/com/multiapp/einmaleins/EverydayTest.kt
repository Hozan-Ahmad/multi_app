package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Rechnet jede Aufgabe nur aus dem Text noch einmal nach. */
class EverydayTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.EVERYDAY, level, it) }

    /** Alle Zahlen im Text, Geld in Cent: 4,50 → 450 und 3 → 300. */
    private fun numbers(s: String) = Regex("\\d+(,\\d\\d)?").findAll(s).map { hundredths(it.value) }.toList()
    private fun hundredths(s: String) = SchoolTask.number(s)!!.movePointRight(2).intValueExact()

    @Test
    fun namesAndStars() {
        assertEquals("stars_alltag_6", Op.EVERYDAY.starsKey(6))
        assertEquals(listOf("Einkaufen", "Angebote", "Rezepte", "Rabatt", "Handy-Tarife", "Sparen und Wege"), (1..6).map { Op.EVERYDAY.tableTitle(it) })
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
        assertTrue(Op.EVERYDAY.hasComma)
    }

    @Test
    fun everyRoundIsFull() {
        for (level in 1..6) for (s in 0 until 50) assertEquals("Stufe $level", 10, Tasks.round(Op.EVERYDAY, level, Random(s)).size)
    }

    @Test
    fun shopping() {
        for (t in all(1)) {
            val (n, price, wanted) = numbers(t.question)
            assertNotEquals("$t", n, wanted)
            assertEquals("$t", price.toLong() * wanted, hundredths(t.answer).toLong() * n)
        }
    }

    @Test
    fun offers() {
        val seen = mutableSetOf<String>()
        for (t in all(2)) {
            val (nA, a, nB, b) = numbers(t.question)
            val left = a.toLong() * nB
            val right = b.toLong() * nA
            assertNotEquals("$t", left, right)
            assertEquals("$t", if (left < right) "Angebot A" else "Angebot B", t.answer)
            assertEquals("$t: mehr Stück kosten auch mehr", nA > nB, a > b)
            assertTrue("$t", t.answer in t.choices!!)
            seen += t.answer
        }
        assertEquals(2, seen.size)
    }

    @Test
    fun recipes() {
        for (t in all(3)) {
            val (people, amount, wanted) = numbers(t.question)
            assertNotEquals("$t", people, wanted)
            assertEquals("$t", amount.toLong() * wanted, hundredths(t.answer).toLong() * people)
        }
    }

    @Test
    fun discount() {
        for (t in all(4)) {
            val n = numbers(t.question)
            if ("Rabatt. Du" in t.question) {
                val (price, percent, have) = n
                assertEquals("$t", have - (price - price.toLong() * percent / 10_000), hundredths(t.answer).toLong())
                assertTrue("$t", hundredths(t.answer) > 0)
            } else {
                val (before, now) = n
                assertEquals("$t", (before - now) * 100L, before.toLong() * hundredths(t.answer) / 100)
            }
        }
    }

    @Test
    fun phonePlans() {
        val seen = mutableSetOf<String>()
        for (t in all(5)) {
            val n = numbers(t.question).map { it / 100 }
            when {
                t.choices != null -> {
                    val (base, perGb, flat, gb) = n
                    val a = base + perGb * gb
                    assertNotEquals("$t", a, flat)
                    assertEquals("$t", if (a < flat) "Tarif A" else "Tarif B", t.answer)
                    seen += t.answer
                }
                "GB" in t.question -> { assertEquals("$t", n[0] + n[1] * n[2], t.answer.toInt()); seen += "Kosten" }
                else -> { assertEquals("$t", (n[0] - n[1]) * 12, t.answer.toInt()); seen += "Jahr" }
            }
        }
        assertEquals(setOf("Tarif A", "Tarif B", "Kosten", "Jahr"), seen)
    }

    @Test
    fun savingAndTravelling() {
        for (t in all(6)) {
            val n = numbers(t.question).map { it / 100 }
            if ("Woche" in t.question) assertEquals("$t", n[0], n[1] + n[2] * t.answer.toInt())
            else assertEquals("$t", n[2] * 60, n[1] * t.answer.toInt()) // „in 1 Stunde … km“
        }
    }

    @Test
    fun feedback() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.tip.last() in ".!?" && !t.solution.endsWith("."))
            assertTrue("$t", t.answer.length <= 9 && t.question.length <= 125)
            assertTrue("$t: Einheit darf nicht allein stehen", Regex("\\d (€|%|g|ml|km|GB)\\b").find(t.question) == null)
            assertTrue("$t: Lösung passt zur Antwort", t.answer in t.solution)
        }
    }

    @Test
    fun explanation() {
        assertEquals(5, Explanations.EVERYDAY.tryIt.answer)
        assertEquals(Grade.MS2, Topics.byOp(Op.EVERYDAY).grade)
        assertEquals("E-Scooter", Worlds.forOp(Op.EVERYDAY)!!.sticker)
    }
}
