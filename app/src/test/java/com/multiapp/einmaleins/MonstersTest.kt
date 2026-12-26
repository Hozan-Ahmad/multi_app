package com.multiapp.einmaleins

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MonstersTest {
    private val wild = listOf("7x8", "6x9", "4x7").map { Tasks.fromKey(it)!! }
    private val fillers = Tasks.mixed(Op.MULTIPLY, 40)

    private fun round(wild: List<Task>, hearts: Map<String, Int> = emptyMap(), seed: Int = 1) =
        Monsters.round(wild, { hearts[it.key] ?: 0 }, fillers, wild.map { it.key }.toSet(), Random(seed))

    @Test
    fun sameTaskIsAlwaysTheSameMonster() {
        assertEquals(Monster.entries.size, Monster.entries.map { it.id }.toSet().size)
        assertEquals(Monsters.of("7x8"), Monsters.of("7x8"))
        // Alle Arten kommen vor, auch wenn der Zahlenwert einer Aufgabe negativ ist.
        val seen = Op.entries.flatMap { op -> List(200) { Tasks.mixed(op, 5, Random(it)) }.flatten() }.map { Monsters.of(it.key) }.toSet()
        assertEquals(Monster.entries.toSet(), seen)
    }

    @Test
    fun roundIsFullWithoutDoublesAndAllMonstersAreIn() {
        for (seed in 0 until 200) {
            val r = round(wild, seed = seed)
            assertEquals(Monsters.ROUND, r.size)
            assertEquals(r.size, r.map { it.key }.toSet().size)
            assertTrue(r.containsAll(wild))
        }
    }

    @Test
    fun fillersAreNeverMonsters() {
        val keys = fillers.take(30).map { it.key }.toSet()
        val r = Monsters.round(wild, { 0 }, fillers, keys + wild.map { it.key }, Random(3))
        assertTrue(r.filter { it !in wild }.none { it.key in keys })
    }

    @Test
    fun noMonsterNoRound() = assertTrue(round(emptyList()).isEmpty())

    @Test
    fun mostHeartsComeFirst() {
        val many = Tasks.mixed(Op.MULTIPLY, 30, Random(5))
        val close = many.takeLast(4).map { it.key }
        for (seed in 0 until 50) {
            val r = round(many, close.associateWith { 2 }, seed)
            assertEquals(Monsters.ROUND, r.size)
            assertTrue(r.map { it.key }.containsAll(close))
        }
    }

    @Test
    fun everyTopicOfPrimarySchoolFillsARound() {
        for (topic in Topics.ALL.filter { !it.grade.isMiddleSchool }) {
            val task = Tasks.round(topic.op, 1).first()
            assertEquals(task.key, Tasks.fromKey(task.key)?.key) // 2×1 und 1×2 sind dieselbe Aufgabe
            val r = Monsters.round(listOf(task), { 0 }, Tasks.mixed(topic.op, 2 * Monsters.ROUND), setOf(task.key))
            assertEquals("${topic.op}", Monsters.ROUND, r.size)
        }
    }

    @Test
    fun texts() {
        assertEquals("Zottel mag dich! Noch 2 Herzen.", Monsters.heartText(Monster.ZOTTEL, 1))
        assertEquals("Zottel mag dich! Noch 1 Herz.", Monsters.heartText(Monster.ZOTTEL, 2))
        assertEquals("Zottel ist jetzt zahm!", Monsters.heartText(Monster.ZOTTEL, 3))
        assertNull(Monsters.roundText(emptyList(), 0))
        assertEquals("1 Herz gesammelt. Mit 3 Herzen wird ein Monster zahm.", Monsters.roundText(emptyList(), 1))
        assertEquals("Blubb und Zacki sind jetzt zahm!", Monsters.roundText(listOf(Monster.BLUBB, Monster.ZACKI), 4))
        assertEquals("Blubb ist jetzt zahm!", Monsters.roundText(listOf(Monster.BLUBB, Monster.BLUBB), 4))
        assertEquals("1 wildes Monster", Monsters.wildText(1))
    }
}
