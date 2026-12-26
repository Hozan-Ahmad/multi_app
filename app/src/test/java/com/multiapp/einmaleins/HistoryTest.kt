package com.multiapp.einmaleins

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HistoryTest {
    private fun h(vararg right: Int) = History(right.mapIndexed { i, r -> RoundResult(100L + i, r, 10) })
    private fun now(right: Int, seconds: Int = 0) = RoundResult(200, right, 10, seconds)

    @Test
    fun comparesOnlyWithEarlierRounds() {
        assertEquals("Dein erstes Ergebnis hier. Ab jetzt siehst du, wie du besser wirst.", h().compare(now(6)))
        assertEquals("Neuer Rekord! Bisher waren es 7 von 10.", h(4, 7, 5).compare(now(9)))
        assertEquals("So gut wie dein Rekord: 9 von 10.", h(9, 4).compare(now(9)))
        assertEquals("Alles richtig, wie bei deinem Rekord.", h(10, 4).compare(now(10)))
        assertEquals("Dein Rekord: 9 von 10. Letztes Mal: 6 von 10.", h(9, 6).compare(now(7)))
        assertEquals("Dein Rekord: 9 von 10.", h(3, 9).compare(now(7)))
    }

    @Test
    fun differentLengthsAreComparedInPercent() {
        val before = History(listOf(RoundResult(1, 8, 10)))
        assertEquals("Neuer Rekord! Bisher waren es 8 von 10.", before.compare(RoundResult(2, 13, 15)))
        assertEquals("Dein Rekord: 8 von 10.", before.compare(RoundResult(2, 11, 15)))
    }

    @Test
    fun savesAndReads() {
        val history = History(listOf(RoundResult(20_813, 6, 10), RoundResult(20_820, 9, 10, 83)))
        assertEquals("20813:6:10:0;20820:9:10:83", history.format())
        assertEquals(history, History.parse(history.format()))
        assertEquals(History(), History.parse(null))
        assertEquals(History(), History.parse(""))
        assertEquals("Kaputtes wird übergangen", h(), History.parse("x:1:2:3;5:4;7:3:0:0;8:11:10:0"))
    }

    @Test
    fun keepsTheLastTwentyButNeverForgetsTheRecord() {
        var history = h(10)
        repeat(30) { history = history.add(now(it % 5)) }
        assertEquals(History.KEEP, history.rounds.size)
        assertEquals(100, history.best!!.percent)
        assertEquals("die letzte bleibt die letzte", 29 % 5, history.rounds.last().right)
        history = history.add(now(10))
        assertEquals(History.KEEP, history.rounds.size)
    }

    @Test
    fun fastestTimeIsKeptToo() {
        var history = History().add(now(9, 40))
        repeat(30) { history = history.add(now(10, 90)) }
        assertEquals(40, history.fastest!!.seconds)
        assertEquals(History.KEEP, history.rounds.size)
    }

    @Test
    fun onlyCarefulRoundsCountForTime() {
        val history = History(listOf(now(5, 20), now(9, 70), now(10, 0), now(10, 65)))
        assertEquals(65, history.fastest!!.seconds)
        assertNull(h(10, 10).fastest)
        assertEquals("Zeit: 1:00. Neue Bestzeit!", history.compareTime(now(9, 60)))
        assertEquals("Zeit: 1:20. Deine Bestzeit: 1:05.", history.compareTime(now(9, 80)))
        assertEquals("Zeit: 0:30. Für die Bestzeit müssen 9 von 10 richtig sein.", history.compareTime(now(8, 30)))
        assertEquals("Zeit: 1:05. Das ist deine erste Bestzeit.", h(9).compareTime(now(9, 65)))
        assertNull("Uhr ist aus", history.compareTime(now(10)))
    }

    @Test
    fun timeRule() {
        assertEquals("0:05", History.time(5))
        assertEquals("12:00", History.time(720))
        assertTrue(RoundResult(1, 9, 10).careful)
        assertEquals(9, RoundResult(1, 0, 10).neededForTime)
        assertEquals(14, RoundResult(1, 0, 15).neededForTime)
        for (total in 1..20) for (right in 0..total) {
            val r = RoundResult(1, right, total)
            assertEquals("$right von $total", right >= r.neededForTime, r.careful)
        }
    }

    @Test
    fun spokenChart() {
        assertEquals("Letzte Runden: 4 von 10, 7 von 10", h(4, 7).describe())
    }
}
