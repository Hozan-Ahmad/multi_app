package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.random.Random

class SchoolTasksTest {
    private val ops = Op.entries.filter { it.isSchool }
    private fun all(op: Op, level: Int) = (0 until 1500).map { SchoolTasks.create(op, level, it) }
    private fun n(s: String) = BigDecimal(s.replace(',', '.'))

    @Test
    fun everyTaskIsSolvableAndCanBeRestored() {
        for (op in ops) for (level in 1..op.units) for (t in all(op, level)) {
            assertTrue("$t", t.isRight(t.answer))
            assertEquals(t, Tasks.fromKey(t.key))
            assertTrue("$t", t.hint().isNotBlank() && t.solution.isNotBlank())
            val c = t.choices
            if (c == null) {
                assertTrue("$t", t.answer.length <= 8 && Regex(if (op.hasSlash) "(\\d+$WHOLE_GAP(?=.*/))?\\d+(/\\d+)?" else "\\d+(,\\d+)?").matches(if (op.hasMinus) t.answer.removePrefix("−") else t.answer))
            } else {
                assertEquals("$t", c.size, c.toSet().size)
                assertEquals("$t", 1, c.count { t.isRight(it) })
            }
        }
    }

    @Test
    fun roundsHaveDifferentTasks() {
        for (op in ops) {
            for (level in 1..op.units) {
                val round = Tasks.round(op, level, Random(level))
                assertEquals(10, round.size)
                assertEquals(10, round.map { Triple(it.question, it.solution, it.picture) }.toSet().size)
            }
            val mixed = Tasks.mixed(op, 15, Random(5)).map { it as SchoolTask }
            assertEquals(15, mixed.size)
            assertEquals((1..op.units).toSet(), mixed.map { it.level }.toSet())
        }
    }

    @Test
    fun calculationsAreCorrect() {
        for (level in 1..5) for (t in all(Op.DECIMAL_CALC, level)) {
            val (a, sign, b) = t.question.split(" ")
            val expected = when (sign) { "+" -> n(a) + n(b); "−" -> n(a) - n(b); else -> n(a) * n(b) }
            assertEquals(t.question, 0, expected.compareTo(n(t.answer)))
            assertTrue(t.question, expected.signum() > 0)
        }
    }

    @Test
    fun comparingOrderingAndRoundingAreCorrect() {
        val signs = mutableSetOf<String>()
        for (t in all(Op.DECIMALS, 3)) {
            val (a, b) = t.question.split("  ?  ")
            val c = n(a).compareTo(n(b))
            assertEquals(t.question, if (c < 0) "<" else if (c > 0) ">" else "=", t.answer)
            signs += t.answer
        }
        assertEquals(setOf("<", "=", ">"), signs)
        for (t in all(Op.DECIMALS, 4)) {
            val up = "kleinste" in t.question
            val list = t.answer.split(if (up) " < " else " > ").map { n(it) }
            assertEquals(if (up) list.sorted() else list.sortedDescending(), list)
        }
        for (t in all(Op.DECIMALS, 5)) {
            val (number, place) = Regex("Runde (.+) auf (.+)\\.").find(t.question)!!.destructured
            val scale = listOf("Einer", "Zehntel", "Hundertstel").indexOf(place)
            assertEquals(t.question, 0, n(number).setScale(scale, RoundingMode.HALF_UP).compareTo(n(t.answer)))
            assertTrue(t.question, n(number).scale() > scale)
        }
    }

    @Test
    fun numberLineAnswersMatchThePicture() {
        for (t in all(Op.DECIMALS, 2)) {
            val p = t.picture as Picture.NumberLine
            val step = (n(p.to) - n(p.from)).divide(BigDecimal.TEN)
            assertEquals(0, (n(p.from) + step * BigDecimal(p.mark)).compareTo(n(t.answer)))
        }
    }

    @Test
    fun lengthsAreCorrect() {
        val mm = mapOf("mm" to 1, "cm" to 10, "dm" to 100, "m" to 1000, "km" to 1_000_000)
        for (level in 1..4) for (t in all(Op.LENGTHS, level)) {
            val (left, right) = t.question.split(" = ? ")
            val sum = left.split(" ").chunked(2).fold(BigDecimal.ZERO) { s, (v, u) -> s + n(v) * BigDecimal(mm.getValue(u)) }
            assertEquals(t.question, 0, sum.compareTo(n(t.answer) * BigDecimal(mm.getValue(right))))
        }
    }

    @Test
    fun geometryAnswersMatchThePicture() {
        for (t in all(Op.GEOMETRY, 1)) {
            val p = t.picture as Picture.TwoLines
            assertEquals(when (p.h - p.g) { 0 -> "parallel"; 90 -> "normal"; else -> "weder noch" }, t.answer)
        }
        for (t in all(Op.GEOMETRY, 2)) when (val p = t.picture) {
            is Picture.ThreeDistances -> assertEquals(listOf("a", "b", "c")[p.right], t.answer)
            is Picture.DistanceGrid -> assertEquals("${p.distance} cm", t.answer)
            else -> throw AssertionError("$t")
        }
    }

    @Test
    fun reviewListIsUnderstandableWithoutTheTask() {
        assertEquals("3 × 7 = 21", (Fact(3, 7) as Task).review)
        assertEquals("Zahlenstrahl: Aufgaben mit Zeichnung", SchoolTasks.create(Op.DECIMALS, 2, 1).review)
        for (t in all(Op.GEOMETRY, 3)) assertEquals("${t.question} → ${t.answer}", t.review)
        for (t in all(Op.LENGTHS, 1)) assertEquals(t.question.replace("?", t.answer), t.review)
    }

    @Test
    fun decimalInputIsComparedByValue() {
        val t = SchoolTask(Op.DECIMAL_CALC, 1, 0, "1 + 2,5", "3,5", "", "")
        assertTrue(t.isRight("3,50"))
        assertFalse(t.isRight("35"))
        assertFalse(t.isRight(""))
        assertFalse(t.isRight(","))
        val whole = t.copy(answer = "5,0")
        assertTrue(whole.isRight("5") && whole.isRight("5,") && whole.isRight("5,0"))
    }

    @Test
    fun brokenKeysAreIgnoredAndOldOnesStillWork() {
        for (k in listOf("t|", "t|LENGTHS|9|1", "t|LENGTHS|1|-4", "t|MULTIPLY|1|1", "t|LENGTHS|1", "t|WEG|1|1")) assertNull(k, Tasks.fromKey(k))
        assertEquals(Fact(3, 7), Tasks.fromKey("3x7"))
        assertEquals(Fact(28, 4, Op.DIVIDE), Tasks.fromKey("28:4"))
    }
}
