package com.multiapp.einmaleins

import kotlin.random.Random

/** Ein Stein: Reihe 0 ist ganz unten, [at] zählt von links. */
data class Stone(val row: Int, val at: Int)

/** Eine fertig gerechnete Zahlenmauer; [given] sind die Steine, die schon da stehen. */
class Wall(bottom: List<Int>, val given: Set<Stone>) {
    /** Die Zahlen Reihe für Reihe, unten beginnt es. */
    val rows: List<List<Int>> = generateSequence(bottom) { row -> row.zipWithNext { a, b -> a + b }.takeIf { it.isNotEmpty() } }.toList()
    val stones: List<Stone> = rows.flatMapIndexed { r, row -> row.indices.map { Stone(r, it) } }
    val top: Int get() = rows.last().single()

    fun value(s: Stone): Int = rows[s.row][s.at]

    /** Die Rechnung zu [s], wenn dafür schon genug in [known] steht: unten zwei Steine oder oben und daneben einer. */
    fun fact(s: Stone, known: Set<Stone>, op: Op): Fact? {
        val left = Stone(s.row - 1, s.at)
        val right = Stone(s.row - 1, s.at + 1)
        if (left in known && right in known) return Fact(value(left), value(right), op)
        for ((above, beside) in listOf(Stone(s.row + 1, s.at) to Stone(s.row, s.at + 1), Stone(s.row + 1, s.at - 1) to Stone(s.row, s.at - 1)))
            if (above in known && beside in known) return Fact(value(above), value(beside), op, minus = true)
        return null
    }

    /** Lässt sich jeder leere Stein der Reihe nach ausrechnen, ohne zu raten? */
    fun isSolvable(): Boolean {
        val known = given.toMutableSet()
        while (true) known += stones.filter { it !in known && fact(it, known, Op.PLUS_MINUS) != null }.ifEmpty { return known.size == stones.size }
    }
}

/** RIGHT = Stein passt, WRONG = verrechnet, EARLY = dafür fehlt noch ein Stein. */
enum class WallAnswer { RIGHT, WRONG, EARLY }

/** Zahlenmauern: Das Kind füllt mehrere Mauern Stein für Stein. Falsche Zahlen kann man immer verbessern. */
class WallGame(val op: Op, val walls: List<Wall>) {
    var index = 0
        private set
    private val filled = mutableSetOf<Stone>()
    private val missed = mutableSetOf<Pair<Int, Stone>>()

    val current: Wall get() = walls[index]
    val known: Set<Stone> get() = current.given + filled
    val wallDone: Boolean get() = known.size == current.stones.size
    val isFinished: Boolean get() = index == walls.lastIndex && wallDone

    /** Alle Steine, die das Kind ausfüllt, und wie viele davon gleich richtig waren. */
    val total: Int get() = walls.sumOf { it.stones.size - it.given.size }
    val firstTry: Int get() = total - missed.size

    /** Der leere Stein, für den gerade die Zahl eingetippt wird. */
    var selected: Stone? = next()
        private set

    private fun next(): Stone? = current.stones.firstOrNull { it !in known && current.fact(it, known, op) != null }

    fun select(s: Stone) {
        if (s in current.stones && s !in known) selected = s
    }

    fun answer(input: String): WallAnswer {
        val s = selected ?: return WallAnswer.EARLY
        if (input.toIntOrNull() == current.value(s)) {
            filled += s
            selected = next()
            return WallAnswer.RIGHT
        }
        if (current.fact(s, known, op) == null) return WallAnswer.EARLY
        missed += index to s
        return WallAnswer.WRONG
    }

    /** Hilfe zum gewählten Stein, ohne die Zahl zu verraten. */
    fun hint(): String {
        val s = selected ?: return RULE
        val f = current.fact(s, known, op) ?: return "Hier fehlt noch ein Stein. Such dir zuerst einen anderen aus."
        return if (f.minus) "Oben steht ${f.a}, daneben ${f.b}. Rechne ${f.a}\u00A0−\u00A0${f.b}." else "Darunter stehen ${f.a} und ${f.b}. Rechne ${f.a}\u00A0+\u00A0${f.b}."
    }

    /** Weiter zur nächsten Mauer, wenn diese fertig ist. */
    fun nextWall() {
        if (!wallDone || isFinished) return
        index++
        filled.clear()
        selected = next()
    }

    companion object {
        const val RULE = "Zwei Steine nebeneinander ergeben zusammen den Stein darüber."
    }
}

/** Baut die Mauern für eine Runde. */
object WallTasks {
    val OPS = listOf(Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000)
    const val WALLS = 4

    /** Größter oberster Stein der Mauer Nummer [i]; [levels] sind die Stufen, die das Kind schon kann. */
    fun limit(op: Op, levels: List<Int>, i: Int): Int = when (op) {
        Op.PLUS_MINUS -> if (i >= 2 && levels.any { it >= 3 }) 20 else 10
        Op.PLUS_MINUS_100 -> listOf(20, if (step(op, levels, i) == 10) 100 else 50, 100, 100)[i]
        else -> listOf(100, 500, 1000, 1000)[i]
    }

    /** 10 = nur ganze Zehner, solange das Kind mit Einern (bis 100) oder mit Übertrag (bis 1000) noch keinen Stern hat. */
    fun step(op: Op, levels: List<Int>, i: Int): Int = when {
        op == Op.PLUS_MINUS || i == 0 -> 1
        op == Op.PLUS_MINUS_100 -> if (levels.any { it >= 3 }) 1 else 10
        else -> if (i == WALLS - 1 && levels.any { it >= 7 }) 1 else 10
    }

    fun draw(op: Op, levels: List<Int>, random: Random = Random.Default): List<Wall> {
        val walls = mutableListOf<Wall>()
        while (walls.size < WALLS) {
            val i = walls.size
            val limit = limit(op, levels, i)
            val step = step(op, levels, i)
            // Vier Reihen nur, wenn es genug verschiedene Zahlen gibt; sonst wäre es fast immer dieselbe Mauer.
            val width = if (i == WALLS - 1 && limit / step >= 100) 4 else 3
            val wall = wall(limit, width, step, onlyPlus = i == 0, random)
            if (walls.none { it.rows == wall.rows }) walls += wall
        }
        return walls
    }

    /** Der oberste Stein liegt in der oberen Hälfte bis [limit], damit die Mauern wirklich schwerer werden. */
    private fun wall(limit: Int, width: Int, step: Int, onlyPlus: Boolean, random: Random): Wall {
        val largest = limit / step / (1 shl (width - 2))
        while (true) {
            val bottom = List(width) { random.nextInt(1, largest + 1) * step }
            val full = Wall(bottom, emptySet())
            if (full.top !in limit / 2..limit) continue
            val base = full.stones.filter { it.row == 0 }
            if (onlyPlus) return Wall(bottom, base.toSet())
            // Eine breite Mauer hat 10 Steine; einer mehr ist vorgegeben, sonst dauert sie zu lange.
            val given = full.stones.shuffled(random).take(if (width == 4) 5 else width).toSet()
            val wall = Wall(bottom, given)
            if (!given.containsAll(base) && wall.isSolvable()) return wall
        }
    }
}
