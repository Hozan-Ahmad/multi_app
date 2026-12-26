package com.multiapp.einmaleins

import java.util.Calendar
import java.util.TimeZone

/** Eine Stufe eines Themas, die für die Schularbeit geübt wird. */
data class ExamStep(val op: Op, val level: Int)

/** Stand einer Stufe: bestes Ergebnis in Prozent und letzter Übungstag seit dem Anlegen der Schularbeit, dazu alte Sterne. */
data class LevelState(val best: Int? = null, val last: Long? = null, val stars: Int = 0) {
    /** Wie gut die Stufe sitzt (0 bis 100). Alte Sterne sind nur ein kleiner Vorsprung, denn sie können lange her sein. */
    val value: Int get() = maxOf(best ?: 0, STAR_VALUE[stars.coerceIn(0, 3)])

    private companion object {
        val STAR_VALUE = listOf(0, 15, 30, 50)
    }
}

/**
 * Die nächste Schularbeit am Tag [day] („Epoch-Tag“ wie beim Tagesziel) mit ihren Themen.
 * Der Plan wird nie gespeichert, sondern immer aus dem Stand berechnet; so verteilen sich verpasste Tage von selbst.
 */
class Exam(val day: Long, val topics: List<Op>, state: (ExamStep) -> LevelState) {
    private val states: Map<ExamStep, LevelState> =
        topics.flatMap { op -> (1..op.units).map { ExamStep(op, it) } }.associateWith(state)

    fun value(step: ExamStep): Int = states.getValue(step).value

    /** Durchschnitt über alle Stufen in Prozent. */
    val readiness: Int get() = average(states.keys)
    fun readiness(op: Op): Int = average(states.keys.filter { it.op == op })

    /** Stufen, die noch nicht sicher sitzen; die schwächsten zuerst, bei Gleichstand die leichteren. */
    val open: List<ExamStep>
        get() = states.keys.filter { value(it) < STRONG }.sortedWith(compareBy({ value(it) }, { it.level }))

    fun doneToday(today: Long): List<ExamStep> = states.keys.filter { states.getValue(it).last == today }

    /** Was heute noch zu üben ist. */
    fun todo(today: Long): List<ExamStep> {
        val days = day - today
        if (days <= 0) return emptyList()
        val done = doneToday(today)
        val rest = open - done.toSet()
        // Heute Geübtes zählt mit, sonst würde nach jeder Runde eine neue Stufe nachrücken.
        val perDay = minOf((rest.size + done.size + days - 1) / days, MAX_PER_DAY.toLong()).toInt()
        if (open.isEmpty() && done.isEmpty()) return listOfNotNull(states.keys.minByOrNull { states.getValue(it).last ?: 0 })
        return rest.take((perDay - done.size).coerceAtLeast(0))
    }

    /** Es sind mehr Stufen offen, als sich bis zur Schularbeit ausgehen. */
    fun tooMuch(today: Long): Boolean = day > today && (open.toSet() + doneToday(today)).size > MAX_PER_DAY * (day - today)

    fun whenText(today: Long): String = when (val days = day - today) {
        0L -> "Heute"
        1L -> "Morgen"
        else -> if (days < 0) "Vorbei" else "Noch $days Tage"
    }

    private fun average(steps: Collection<ExamStep>): Int = if (steps.isEmpty()) 0 else steps.sumOf { value(it) } / steps.size

    companion object {
        /** Ab so viel Prozent sitzt eine Stufe. */
        const val STRONG = 80
        const val MAX_PER_DAY = 4
        private const val DAY_MS = 86_400_000L
        private val WEEKDAYS = listOf("Sonntag", "Montag", "Dienstag", "Mittwoch", "Donnerstag", "Freitag", "Samstag")
        private val MONTHS = listOf("Jänner", "Februar", "März", "April", "Mai", "Juni", "Juli", "August", "September", "Oktober", "November", "Dezember")

        fun percent(right: Int, total: Int): Int = if (total == 0) 0 else right * 100 / total

        fun format(topics: List<Op>): String = topics.joinToString(",") { it.name }
        fun parse(text: String?): List<Op> = text.orEmpty().split(",").mapNotNull { name -> Op.entries.firstOrNull { it.name == name } }

        /** Themen zur Auswahl: die eigene Klasse zuerst, dann die früheren Klassen der Mittelschule. */
        fun topicsFor(grade: Grade): List<Topic> {
            if (!grade.isMiddleSchool) return emptyList()
            val (own, review) = Topics.forGrade(grade)
            return own + review.filter { it.grade.isMiddleSchool }.sortedByDescending { it.grade }
        }

        /** Kalendertag als fortlaufende Nummer; [month] zählt ab 0 wie im Kalender von Android. */
        fun epochDay(year: Int, month: Int, dayOfMonth: Int): Long =
            utc().apply { set(year, month, dayOfMonth) }.timeInMillis / DAY_MS

        fun date(day: Long): Triple<Int, Int, Int> = calendar(day).run {
            Triple(get(Calendar.YEAR), get(Calendar.MONTH), get(Calendar.DAY_OF_MONTH))
        }

        fun dateText(day: Long): String = calendar(day).run {
            "${WEEKDAYS[get(Calendar.DAY_OF_WEEK) - 1]}, ${get(Calendar.DAY_OF_MONTH)}. ${MONTHS[get(Calendar.MONTH)]}"
        }

        private fun utc() = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { clear() }
        private fun calendar(day: Long) = utc().apply { timeInMillis = day * DAY_MS }
    }
}
