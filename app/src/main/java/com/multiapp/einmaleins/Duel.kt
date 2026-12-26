package com.multiapp.einmaleins

import kotlin.random.Random

/** Zwei Kinder rechnen abwechselnd, jedes seine eigenen Aufgaben. Spieler sind 0 und 1. */
class Duel(val together: Boolean, private val tasks: List<List<Task>>) {
    init {
        require(tasks.size == 2 && tasks[0].size == tasks[1].size && tasks[0].isNotEmpty())
    }

    private val points = IntArray(2)
    private val missed = List(2) { mutableListOf<Task>() }

    /** Wie viele Aufgaben schon beantwortet sind, von beiden zusammen. */
    var turn = 0
        private set

    val perPlayer: Int = tasks[0].size
    val total: Int = 2 * perPlayer
    val isFinished: Boolean get() = turn == total
    val player: Int get() = turn % 2
    val current: Task get() = tasks[player][turn / 2]

    fun points(player: Int): Int = points[player]
    fun missed(player: Int): List<Task> = missed[player]

    /** Es gibt nur einen Versuch; danach ist das andere Kind dran. */
    fun answer(input: String): Boolean {
        val task = current
        val right = task.isRight(input)
        if (right) points[player]++ else missed[player] += task
        turn++
        return right
    }

    /** Wer mehr Punkte hat; null bei Unentschieden. */
    val winner: Int? get() = when {
        points[0] > points[1] -> 0
        points[1] > points[0] -> 1
        else -> null
    }

    /** Überschrift und Zeile am Ende. */
    fun result(names: List<String>): Pair<String, String> {
        val sum = points.sum()
        val won = winner
        return when {
            together && sum >= goal -> "Ziel geschafft!" to "Ihr habt zusammen $sum von $total richtig."
            together -> "Gut gerechnet!" to "Ihr habt zusammen $sum von $total richtig. Euer Ziel: $goal"
            won != null -> "${names[won]} gewinnt!" to "${points[won]} zu ${points[1 - won]}. Gut gespielt, ihr zwei!"
            else -> "Unentschieden!" to "${points[0]} zu ${points[1]}. Ihr seid gleich stark."
        }
    }

    /** Gemeinsames Ziel: vier von fünf Aufgaben. */
    val goal: Int get() = total * 4 / 5

    companion object {
        const val TASKS = 5

        /** Themen, aus denen das Kind wählen kann: zuerst die eigene Klasse, dann die früheren. */
        fun topics(grade: Grade): List<Op> = Topics.forGrade(grade).let { (own, review) -> (own + review).map { it.op } }

        /** „Gemischt“: schon geübte Themen der eigenen Klasse, sonst früherer Klassen, sonst das erste Thema. */
        fun mixedOps(grade: Grade, starsOf: (Op, Int) -> Int): List<Op> {
            fun practised(topics: List<Topic>) = topics.map { it.op }.filter { op -> (1..op.units).any { starsOf(op, it) > 0 } }
            val (own, review) = Topics.forGrade(grade)
            return practised(own).ifEmpty { practised(review) }.ifEmpty { topics(grade).take(1) }
        }

        /** [TASKS] verschiedene Aufgaben für ein Kind; [op] = null heißt „Gemischt“. */
        fun draw(grade: Grade, op: Op?, starsOf: (Op, Int) -> Int, random: Random = Random.Default): List<Task> {
            val ops = if (op != null) listOf(op) else mixedOps(grade, starsOf).shuffled(random).take(TASKS)
            val perOp = ops.map { o -> AdventureTasks.draw(o, AdventureTasks.levels(o) { starsOf(o, it) }, random) }
            return (0 until perOp.maxOf { it.size }).flatMap { i -> perOp.mapNotNull { it.getOrNull(i) } }.take(TASKS)
        }
    }
}
