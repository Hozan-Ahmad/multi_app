package com.multiapp.einmaleins

import kotlin.random.Random

/** Was nach einer Antwort im Abenteuer passiert; das Tier läuft von Feld [from] nach [to]. */
data class Move(
    val right: Boolean,
    val from: Int,
    val to: Int,
    val firstTry: Boolean,
    /** Super-Sprung: die dritte richtige Antwort hintereinander bringt zwei Felder. */
    val jump: Boolean = false,
    /** Auf diesem Weg geht die Truhe auf. */
    val chest: Boolean = false,
    /** Zum zweiten Mal falsch: Lösung zeigen, die Aufgabe kommt später wieder. */
    val showSolution: Boolean = false,
)

/**
 * Ein Abenteuer: 10 Felder bis zum Ziel, ohne Uhr und ohne Verlieren. Das Tier geht nie zurück.
 * [more] liefert neue Aufgaben, sobald keine mehr da sind (mindestens zwei verschiedene).
 */
class Adventure(private val more: () -> List<Task>) {
    private val queue = ArrayDeque(more())
    private val missedTasks = linkedSetOf<Task>()
    private val played = mutableSetOf<String>()
    private var inARow = 0

    var field: Int = 0
        private set
    val current: Task get() = queue.first()
    val isFinished: Boolean get() = this.field >= FIELDS
    val missed: Set<Task> get() = missedTasks

    /** Verschiedene Aufgaben in diesem Spiel und wie viele davon nie falsch waren. */
    val total: Int get() = played.size
    val firstTry: Int get() = total - missedTasks.map { it.key }.toSet().size

    /** Die aktuelle Aufgabe war schon einmal falsch und ist noch einmal dran. */
    var secondTry: Boolean = false
        private set

    fun answer(input: String): Move {
        val task = current
        played += task.key
        val firstTry = !secondTry
        if (!task.isRight(input)) {
            inARow = 0
            missedTasks += task
            secondTry = firstTry
            if (!firstTry) {
                queue.removeFirst()
                refill(REPEAT_AFTER, task)
                queue.add(REPEAT_AFTER, task)
            }
            return Move(false, field, field, firstTry, showSolution = !firstTry)
        }
        secondTry = false
        inARow = if (firstTry) inARow + 1 else 0
        val jump = inARow == JUMP_EVERY
        if (jump) inARow = 0
        val from = field
        field = minOf(FIELDS, from + if (jump) 2 else 1)
        queue.removeFirst()
        refill(1, task)
        return Move(true, from, field, firstTry, jump, chest = CHEST in from + 1..field)
    }

    /** Füllt auf [count] Aufgaben auf und sorgt dafür, dass [last] nicht gleich noch einmal kommt. */
    private fun refill(count: Int, last: Task) {
        while (queue.size < count || queue.all { it.key == last.key }) {
            val fresh = more().filter { it.key != last.key }
            val waiting = queue.map { it.key }.toSet()
            queue += fresh.filter { it.key !in waiting }.ifEmpty { fresh }
        }
        val next = queue.indexOfFirst { it.key != last.key }
        if (next > 0) queue.addFirst(queue.removeAt(next))
    }

    companion object {
        const val FIELDS = 10
        const val CHEST = 5
        const val JUMP_EVERY = 3
        const val REPEAT_AFTER = 3
    }
}

/** Was im Abenteuer nach einer richtigen Antwort dasteht; calm = sachlich, für die Mittelschule. */
object AdventureTexts {
    fun right(praise: String, solution: String, move: Move, calm: Boolean): String {
        val left = Adventure.FIELDS - move.to
        if (!calm) return "${if (move.jump) "Super-Sprung!" else praise} $solution" + if (move.chest) "\nHalbzeit! Noch $left Felder." else ""
        val notes = listOfNotNull(
            if (move.jump) "${Adventure.JUMP_EVERY} in Folge" + (if (move.to - move.from == 2) ": 2 Felder weiter." else ".") else null,
            if (move.chest) "Noch $left Felder bis zum Ziel." else null,
        )
        return "$praise $solution" + if (notes.isEmpty()) "" else "\n" + notes.joinToString("\n")
    }
}

/** Sucht die Aufgaben für ein Abenteuer aus. */
object AdventureTasks {
    /** Reihen oder Stufen, in denen das Kind schon einen Stern hat; sonst nur die leichteste. */
    fun levels(op: Op, starsOf: (Int) -> Int): List<Int> =
        (1..op.units).filter { starsOf(it) > 0 }.ifEmpty { listOf(if (op.hasLevels) 1 else 2) }

    /** Verschiedene Aufgaben, reihum aus jeder der [levels], damit keine zu kurz kommt. */
    fun draw(op: Op, levels: List<Int>, random: Random = Random.Default): List<Task> {
        val perLevel = levels.shuffled(random).map { Tasks.round(op, it, random) }
        return (0 until perLevel.maxOf { it.size }).flatMap { i -> perLevel.mapNotNull { it.getOrNull(i) } }.distinctBy { it.key }
    }
}
