package com.multiapp.einmaleins

import kotlin.random.Random

/** Eine Aufgabe und ihr Ergebnis: im Memory zwei Karten, die zusammengehören. */
data class MemoryPair(val task: Task) {
    val answer: String get() = when (task) {
        is Fact -> "${task.result}"
        is SchoolTask -> task.answer
        else -> error("Keine Karte für $task")
    }
}

/** Blaue Karte ([isTask]) mit der Aufgabe oder gelbe Karte mit dem Ergebnis. */
class MemoryCard(val pair: MemoryPair, val isTask: Boolean)

/** Was ein Tipp auf eine Karte bewirkt hat. */
enum class Tap { IGNORED, OPENED, SAME_COLOUR, MATCH, MISS }

/** Memory: immer eine blaue und eine gelbe Karte aufdecken, ohne Uhr und ohne Verlieren. */
class Memory(val pairs: List<MemoryPair>, random: Random = Random.Default) {
    val cards: List<MemoryCard> = pairs.flatMap { listOf(MemoryCard(it, true), MemoryCard(it, false)) }.shuffled(random)
    private val open = mutableListOf<Int>()
    private val foundCards = mutableSetOf<Int>()

    /** Wie oft das Kind zwei Karten aufgedeckt hat. */
    var attempts: Int = 0
        private set
    val found: Int get() = foundCards.size / 2
    val isFinished: Boolean get() = found == pairs.size

    /** Zwei Karten, die nicht zusammenpassen, liegen gerade offen. */
    val missOpen: Boolean get() = open.size == 2

    fun isFound(index: Int): Boolean = index in foundCards
    fun isOpen(index: Int): Boolean = index in open || index in foundCards

    /** Die einzelne offene Karte ist eine Aufgabe; null, wenn gerade keine einzelne Karte offen liegt. */
    val waitingIsTask: Boolean? get() = open.singleOrNull()?.let { cards[it].isTask }

    fun tap(index: Int): Tap {
        if (isOpen(index)) return Tap.IGNORED
        closeMiss()
        val first = open.singleOrNull()
        if (first == null) {
            open += index
            return Tap.OPENED
        }
        if (cards[first].isTask == cards[index].isTask) return Tap.SAME_COLOUR
        attempts++
        if (cards[first].pair != cards[index].pair) {
            open += index
            return Tap.MISS
        }
        foundCards += listOf(first, index)
        open.clear()
        return Tap.MATCH
    }

    /** Dreht ein falsches Paar wieder um. */
    fun closeMiss() {
        if (missOpen) open.clear()
    }

    /** Warum die zwei offenen Karten nicht zusammenpassen; verrät die richtige Lösung nicht. */
    fun missText(): String? {
        if (!missOpen) return null
        val (task, result) = open.map { cards[it] }.sortedByDescending { it.isTask }.map { it.pair }
        return if (task.task.picture is Picture.Clock) "Diese Uhr zeigt nicht „${result.answer}“."
        else "${task.task.question} ist nicht ${result.answer}."
    }

    companion object {
        const val PAIRS = 6

        /** Der Satz am Ende; [before] = Rekord vor diesem Spiel, null beim ersten Mal. */
        fun recordText(attempts: Int, before: Int?): String = when {
            before == null -> "Das ist dein erster Rekord!"
            attempts < before -> "Neuer Rekord! Vorher waren es $before Versuche."
            attempts == before -> "Genau wie dein Rekord!"
            else -> "Dein Rekord: $before Versuche"
        }
    }
}

/** Sucht die Paare für ein Memory aus. */
object MemoryTasks {
    /** Themen, bei denen Aufgabe und Ergebnis gut auf eine Karte passen. */
    val OPS = listOf(Op.MULTIPLY, Op.DIVIDE, Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000, Op.CLOCK)

    /** Uhrzeit nur bis Stufe 4: Stufe 5 braucht „Nachmittag“ oder „Abend“ dazu, Stufe 6 hat keine Uhr. */
    fun levelCount(op: Op): Int = if (op == Op.CLOCK) 4 else op.units

    fun levels(op: Op, starsOf: (Int) -> Int): List<Int> =
        AdventureTasks.levels(op) { if (it <= levelCount(op)) starsOf(it) else 0 }

    /** Sechs Paare, bei denen jedes Ergebnis nur einmal vorkommt; reichen die [levels] nicht, helfen die anderen Stufen aus. */
    fun draw(op: Op, levels: List<Int>, random: Random = Random.Default): List<MemoryPair> {
        val pairs = mutableListOf<MemoryPair>()
        fun fill(from: List<Int>) {
            for (task in AdventureTasks.draw(op, from, random)) {
                val pair = MemoryPair(task)
                if (pairs.size < Memory.PAIRS && pairs.none { it.answer == pair.answer || look(it) == look(pair) }) pairs += pair
            }
        }
        repeat(TRIES) { if (pairs.size < Memory.PAIRS) fill(levels) }
        while (pairs.size < Memory.PAIRS) fill((1..levelCount(op)).toList())
        return pairs
    }

    /** Was auf der blauen Karte zu sehen ist; „halb 4“ und „3:30“ haben die gleiche Uhr. */
    private fun look(pair: MemoryPair): Any =
        (pair.task.picture as? Picture.Clock)?.let { it.hour % 12 * 60 + it.minute } ?: pair.task.question

    private const val TRIES = 20
}
