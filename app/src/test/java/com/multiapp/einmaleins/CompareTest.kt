package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CompareTest {
    private fun all(level: Int) = (0 until 1500).map { SchoolTasks.create(Op.COMPARE, level, it) }
    private fun numbers(s: String) = Regex("\\d+").findAll(s).map { it.value.toInt() }.toList()
    private fun sign(a: Int, b: Int) = if (a < b) "<" else if (a > b) ">" else "="

    private fun value(side: String): Int = numbers(side).let { n ->
        when { '+' in side -> n[0] + n[1]; '−' in side -> n[0] - n[1]; else -> n.single() }
    }

    @Test
    fun namesAndStars() {
        assertEquals("stars_comp_6", Op.COMPARE.starsKey(6))
        assertEquals(6, Op.COMPARE.units)
        assertEquals("Wo sind mehr?", Op.COMPARE.tableTitle(1))
        assertEquals("Erst rechnen", Op.COMPARE.tableTitle(6))
        assertEquals(Op.entries.size, Op.entries.map { it.starsKey(1) }.toSet().size)
    }

    @Test
    fun groupsMatchTheAnswer() {
        for (t in all(1)) {
            val g = t.picture as Picture.TwoGroups
            assertTrue("$t", g.left in 1..10 && g.right in 1..10 && !g.mouth)
            assertEquals("$t", when (sign(g.left, g.right)) { "<" -> "Rechts"; ">" -> "Links"; else -> "Gleich viele" }, t.answer)
            assertEquals(listOf("Links", "Gleich viele", "Rechts"), t.choices)
        }
    }

    @Test
    fun signsAreCorrect() {
        for (level in listOf(2, 3, 6)) {
            val seen = mutableListOf<String>()
            for (t in all(level)) {
                val (a, b) = t.question.split("  ?  ").map { value(it) }
                assertEquals("$t", sign(a, b), t.answer)
                assertEquals(listOf("<", "=", ">"), t.choices)
                assertTrue("$t", when (level) { 2 -> maxOf(a, b) <= 10; 3 -> maxOf(a, b) in 11..20; else -> maxOf(a, b) <= 12 && minOf(a, b) >= 0 })
                seen += t.answer
            }
            for (s in listOf("<", "=", ">")) assertTrue("Stufe $level $s", seen.count { it == s } in 150..750)
        }
    }

    @Test
    fun smallestAndLargest() {
        val kinds = mutableSetOf<Boolean>()
        for (t in all(4)) {
            val n = t.choices!!.map { it.toInt() }
            assertTrue("$t", n.distinct().size == 3 && n.all { it in 0..20 })
            val largest = "größten" in t.question
            assertEquals("$t", if (largest) n.max() else n.min(), t.answer.toInt())
            kinds += largest
        }
        assertEquals(2, kinds.size)
    }

    @Test
    fun neighbours() {
        val kinds = mutableSetOf<String>()
        for (t in all(5)) {
            val n = numbers(t.question)
            val kind = listOf("zwischen", "gleich vor", "gleich nach").single { it in t.question }
            assertEquals("$t", when (kind) { "gleich vor" -> n[0] - 1; else -> n[0] + 1 }, t.answer.toInt())
            if (kind == "zwischen") assertEquals(n[0] + 2, n[1])
            assertTrue("$t", t.answer.toInt() in 0..20 && n.all { it in 0..20 } && t.choices == null)
            kinds += kind
        }
        assertEquals(3, kinds.size)
    }

    /** Beim ersten Fehler kommt der Tipp, danach heißt es „Richtig ist …“. */
    @Test
    fun feedbackReadsWell() {
        for (level in 1..6) for (t in all(level)) {
            assertTrue("$t", t.solution.isNotEmpty() && !t.solution.endsWith("."))
            assertTrue("$t", t.tip.last() in ".!?")
        }
        val t = all(2).first { it.question == "4  ?  7" }
        assertEquals("Zähl weiter: 4, 5, 6, 7. Die 7 kommt später, also ist sie größer.", t.tip)
        assertEquals("4 < 7", t.solution)
    }

    /** In der Liste am Ende steht die Lösung, denn sie ist auch ohne die Punkte zu verstehen. */
    @Test
    fun reviewNamesTheSolution() {
        for (level in 1..6) for (t in all(level)) assertEquals(t.solution, t.review)
    }

    @Test
    fun explanation() {
        val e = Explanations.COMPARE
        assertEquals(Picture.TwoGroups(4, 7, mouth = true), e.steps[1].picture)
        assertEquals(">", e.tryIt.label(e.tryIt.answer))
        assertEquals(Grade.VS1, Topics.byOp(Op.COMPARE).grade)
    }
}
