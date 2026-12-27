package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RiddleTest {
    private val days = 20_000L until 24_000L
    private fun all() = Grade.entries.flatMap { g -> days.map { g to Riddles.of(it, g) } }
    private fun numbers(s: String) = Regex("""\d+""").findAll(s).map { it.value.toInt() }.toList()

    /** Löst die Aufgabe nur aus dem Text, durch Ausprobieren statt mit der Formel aus der App. */
    private fun solve(r: Riddle): Int? {
        val n = numbers(r.text)
        val shown = r.show.orEmpty().lines().map { numbers(it) }
        return when (r.title) {
            "Wie viele Beine?" -> (1 until n[0]).single { it * 4 + (n[0] - it) * 2 == n[1] }
            "Warteschlange" -> if ("von vorne" in r.text) (1..500).single { size -> size - n[0] + 1 == n[1] } else List(n[0]) { "x" }.plus("Igel").plus(List(n[1]) { "x" }).size
            "Nüsse teilen" -> (0..n[0]).single { it + it - n[1] == n[0] }
            "Was zieht der Fuchs an?" -> n.fold(1) { a, b -> (1..a).sumOf { b } }
            "Bäume am Weg" -> (0..n[0] step n[1]).count().also { assertEquals(0, n[0] % n[1]) }
            "Welche Zahl?" -> (1..500).single { x ->
                when {
                    "weg" in r.text -> x + n[0] - n[1] == n[2]
                    "verdopple" in r.text -> x * 2 + n[0] == n[1]
                    else -> x * n[0] + n[1] == n[2]
                }
            }
            "Obst-Rätsel" -> {
                val apple = (1..100).single { it * Regex("🍎").findAll(r.show!!.lines()[0]).count() == shown[0].last() }
                val pear = (1..100).single { apple + it == shown[1].last() }
                if (shown.size == 2) pear else (1..100).single { (if ("×" in r.show!!) pear * it else pear + it) == shown[2].last() }
            }
            "Symbole" -> (1..200).flatMap { a -> (1..200).map { a to it } }.filter { (a, b) ->
                if (shown.size == 2) a + b == shown[0][0] && a - b == shown[1][0] else a + b == shown[0][0] && b + (shown[2][0] - a) == shown[1][0]
            }.single().first
            "Rückwärts rechnen" -> (1..500).single { x ->
                if ("quadriere" in r.text) x * x + n[0] == n[1] * n[2] else x * n[0] + n[1] == n[2] * n[3]
            }
            "Jeder mit jedem" -> (1..n[0]).sumOf { a -> (1..n[0]).count { b -> if ("Hand" in r.text) a < b else a != b } }
            "Geschickt addieren" -> shown[0].let { (it[0]..it.last() step it[1] - it[0]).sum() }
            "Die letzte Ziffer" -> (1..n[1]).fold(1) { a, _ -> a * n[0] % 10 }
            "Zahlen bilden" -> (100..999).count { x -> "$x".all { it.digitToInt() in n } && ("nur einmal" !in r.text || "$x".toSet().size == 3) }
            "Die Schnecke im Brunnen" -> {
                var high = 0
                var day = 1
                while (high + n[1] < n[0]) { high += n[1] - n[2]; day++ }
                day
            }
            "Der bemalte Würfel" -> {
                val edge = 0 until n[0]
                val faces = Regex("""(\d) rote Seite""").find(r.text)?.groupValues?.get(1)?.toInt() ?: 0
                edge.sumOf { x -> edge.sumOf { y -> edge.count { z -> listOf(x, y, z).sumOf { c -> (if (c == 0) 1 else 0) + if (c == n[0] - 1) 1 else 0 } == faces } } }
            }
            "Immer derselbe Rest" -> (n[0] + 1..5000).first { x -> n.subList(1, 4).all { x % it == n[0] } }
            else -> null // Zahlenreihen haben eigene Prüfungen
        }
    }

    @Test
    fun everyAnswerIsRight() {
        for ((grade, r) in all()) solve(r)?.let { assertEquals("$grade ${r.text} ${r.show}", it, r.answer) }
    }

    @Test
    fun sequencesFollowOneRule() {
        for ((grade, r) in all().filter { it.second.title == "Muster" || it.second.title == "Zahlenfolge" }) {
            val s = numbers(r.show!!) + r.answer
            val d = s.zipWithNext { a, b -> b - a }
            val steady = d.distinct().size == 1
            val growing = d.zipWithNext { a, b -> b - a }.distinct().size == 1
            val alternating = d.size == 5 && d[0] == d[2] && d[2] == d[4] && d[1] == d[3]
            val sums = s.windowed(3).all { it[0] + it[1] == it[2] }
            val times = (2..3).any { m -> s.zipWithNext { a, b -> b - m * a }.distinct().size == 1 }
            assertTrue("$grade ${r.show} ${r.answer}", steady || growing || alternating || sums || times)
            assertTrue(s.all { it > 0 })
        }
    }

    @Test
    fun fitsTheScreenAndTheGrade() {
        for ((grade, r) in all()) {
            val info = "$grade ${r.text} ${r.answer}"
            assertTrue(info, r.answer in 1..9999 && r.tips.size == 2 && r.text.length < 230 && r.why.isNotBlank())
            if (grade == Grade.VS1) assertTrue(info + r.show, (numbers(r.text + r.show.orEmpty()) + r.answer).all { it <= 20 })
            if (grade == Grade.VS2) assertTrue(info + r.show, (numbers(r.text + r.show.orEmpty()) + r.answer).all { it <= 100 })
            assertTrue(info, "${r.answer}" in r.why)
        }
    }

    @Test
    fun changesEveryDayButStaysTheSameOnADay() {
        for (grade in Grade.entries) {
            for (day in days) {
                assertEquals(Riddles.of(day, grade), Riddles.of(day, grade))
                assertNotEquals(Riddles.of(day, grade).title, Riddles.of(day + 1, grade).title)
            }
            val year = (days.first until days.first + 365).map { Riddles.of(it, grade) }
            assertEquals(if (grade.isMiddleSchool) 10 else 8, year.map { it.title }.distinct().size)
            val different = year.map { it.text + it.show }.distinct().size
            assertTrue("$grade: $different", different > 120)
        }
    }

    @Test
    fun tipsComeStepByStepAndSolutionOnlyAfterTrying() {
        val r = Riddle("x", "", null, 7, listOf("eins", "zwei"), "darum")
        val g = RiddleGame(r)
        assertEquals("eins", g.tip())
        g.showSolution()
        assertEquals(RiddleState.OPEN, g.state)
        repeat(3) { assertFalse(g.answer("8")) }
        assertEquals("zwei", g.tip())
        assertEquals("zwei", g.tip())
        assertTrue(g.canShow)
        assertTrue(g.answer("07"))
        g.showSolution()
        assertEquals(RiddleState.SOLVED, g.state)
        assertFalse(g.answer("7"))
        val h = RiddleGame(r).apply { repeat(3) { answer("1") }; showSolution() }
        assertEquals(RiddleState.SHOWN, h.state)
    }

    @Test
    fun spokenWithoutPicturesAndSigns() {
        for ((grade, r) in all().filter { !it.first.isMiddleSchool }) assertFalse("$grade ${r.spoken}", Regex("""[🍎🍐🍌+−×=]""").containsMatchIn(r.spoken))
        val r = Riddle("", "Welche Zahl ist die Birne?", "🍎 + 🍎 = 8\n🍎 + 🍐 = 7", 3, emptyList(), "")
        assertEquals("Welche Zahl ist die Birne? Apfel plus Apfel ist 8. Apfel plus Birne ist 7", r.spoken)
    }
}
