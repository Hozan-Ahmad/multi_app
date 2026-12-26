package com.multiapp.einmaleins

/** Aufgaben eines Themas: wie viele, und wie viele davon gleich beim ersten Versuch richtig. */
data class Tally(val total: Int = 0, val right: Int = 0) {
    operator fun plus(other: Tally) = Tally(total + other.total, right + other.right)
    val percent: Int get() = Exam.percent(right, total)
}

data class DayLog(val rounds: Int = 0, val topics: Map<Op, Tally> = emptyMap()) {
    val tasks: Int get() = topics.values.sumOf { it.total }
}

/** Was ein Kind an welchem Tag geübt hat, für den Wochenbericht. [since] = erster aufgeschriebener Tag. */
data class WeekLog(val since: Long? = null, val days: Map<Long, DayLog> = emptyMap()) {

    fun answer(today: Long, op: Op, right: Boolean): WeekLog = change(today) {
        it.copy(topics = it.topics + (op to (it.topics[op] ?: Tally()) + Tally(1, if (right) 1 else 0)))
    }

    fun round(today: Long): WeekLog = change(today) { it.copy(rounds = it.rounds + 1) }

    /** Ändert den heutigen Tag; alles vor der letzten Woche fällt weg. */
    private fun change(today: Long, edit: (DayLog) -> DayLog) = WeekLog(
        since ?: today,
        days.filterKeys { it >= monday(today) - 7 } + (today to edit(days[today] ?: DayLog())),
    )

    fun format(): String = (listOf("${since ?: ""}") + days.toSortedMap().map { (day, log) ->
        "$day|${log.rounds}|" + log.topics.entries.joinToString(",") { (op, t) -> "${op.name}:${t.total}:${t.right}" }
    }).joinToString(";")

    companion object {
        /** Der Montag der Woche, in der [day] liegt; Tag 0 (1.1.1970) war ein Donnerstag. */
        fun monday(day: Long): Long = day - Math.floorMod(day + 3, 7L)

        /** Unlesbare Teile werden übersprungen. */
        fun parse(saved: String?): WeekLog {
            val parts = saved.orEmpty().split(";")
            val days = parts.drop(1).mapNotNull { entry ->
                val (day, rounds, topics) = entry.split("|").takeIf { it.size == 3 } ?: return@mapNotNull null
                (day.toLongOrNull() ?: return@mapNotNull null) to DayLog(rounds.toIntOrNull() ?: 0, topics.split(",").mapNotNull { topic(it) }.toMap())
            }
            return WeekLog(parts[0].toLongOrNull(), days.toMap())
        }

        private fun topic(saved: String): Pair<Op, Tally>? {
            val p = saved.split(":").takeIf { it.size == 3 } ?: return null
            val op = Op.entries.firstOrNull { it.name == p[0] } ?: return null
            val total = p[1].toIntOrNull() ?: return null
            val right = p[2].toIntOrNull() ?: return null
            return if (total > 0 && right in 0..total) op to Tally(total, right) else null
        }
    }
}

enum class TopicState(val title: String) { GOOD("Klappt gut"), HELP("Braucht noch Hilfe"), PRACTISING("Wird gerade geübt") }

/** Der Bericht über die Woche ab [monday]. */
class WeekReport(private val log: WeekLog, val monday: Long, private val today: Long) {
    val days: List<DayLog> = (0..6).map { log.days[monday + it] ?: DayLog() }
    val practised: List<Boolean> = days.map { it.rounds > 0 || it.tasks > 0 }
    val dayCount: Int = practised.count { it }
    val rounds: Int = days.sumOf { it.rounds }

    /** Alle Themen der Woche, das am meisten geübte zuerst. */
    val topics: List<Pair<Op, Tally>> = days.flatMap { it.topics.entries }.groupBy({ it.key }, { it.value })
        .map { (op, tallies) -> op to tallies.reduce(Tally::plus) }.sortedByDescending { it.second.total }
    val all: Tally = topics.fold(Tally()) { sum, t -> sum + t.second }

    /** Hat die App in dieser Woche überhaupt schon mitgezählt? */
    val isRecorded: Boolean = log.since != null && log.since <= monday + 6

    /** Der erste gezählte Tag, wenn er mitten in dieser Woche liegt. */
    val startedOn: Long? = log.since?.takeIf { it in monday + 1..monday + 6 }

    /** Liegt der Tag vor dem Zählbeginn oder in der Zukunft, sagt ein leerer Kreis nichts über das Kind. */
    fun isCounted(index: Int): Boolean = monday + index in (log.since ?: Long.MAX_VALUE)..today

    fun topics(state: TopicState): List<Pair<Op, Tally>> = topics.filter { state(it.second) == state }

    fun headline(name: String): String = when (dayCount) {
        0 -> "$name hat ${if (isCurrent) "diese Woche noch" else "in dieser Woche"} nicht geübt."
        1 -> "$name hat an einem Tag geübt."
        7 -> "$name hat jeden Tag geübt."
        else -> "$name hat an $dayCount Tagen geübt."
    }

    private val isCurrent = monday == WeekLog.monday(today)

    fun tip(name: String): String {
        val help = topics(TopicState.HELP).minByOrNull { it.second.percent }
        val good = topics(TopicState.GOOD).firstOrNull()
        return when {
            dayCount == 0 -> "Fangt klein an: Eine Runde reicht für den Anfang. Am leichtesten geht es immer zur gleichen Zeit, zum Beispiel nach dem Essen."
            help != null -> "Schaut euch „${help.first.title}“ zusammen an. Oben im Thema steht „So geht's“. Lass dir danach eine Aufgabe laut vorrechnen."
            dayCount <= 2 && startedOn == null && (!isCurrent || today - monday >= 4) -> "Lieber kurz und öfter: Eine Runde an mehreren Tagen hilft mehr als viele Runden an einem Tag."
            good != null -> "Sag $name, was dir auffällt, zum Beispiel: „Bei ${good.first.title} hast du ${good.second.right} von ${good.second.total} gleich richtig gehabt.“"
            else -> "Frag $name, welche Aufgabe heute leicht war und welche schwer. So merkst du schnell, wo es hakt."
        }
    }

    companion object {
        const val MIN_TASKS = 8
        const val GOOD_FROM = 85
        const val HELP_BELOW = 65
        val WEEKDAYS = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So")

        /** Bei wenigen Aufgaben gibt es noch kein Urteil. Über Kreuz multipliziert, damit nichts gerundet wird. */
        fun state(t: Tally): TopicState = when {
            t.total < MIN_TASKS -> TopicState.PRACTISING
            t.right * 100 >= GOOD_FROM * t.total -> TopicState.GOOD
            t.right * 100 < HELP_BELOW * t.total -> TopicState.HELP
            else -> TopicState.PRACTISING
        }

        /** „21. bis 27. Dezember“ oder „28. Dezember bis 3. Jänner“. */
        fun range(monday: Long): String {
            val (from, to) = listOf(monday, monday + 6).map { Exam.dateText(it).substringAfter(", ") }
            return if (from.substringAfter(". ") == to.substringAfter(". ")) "${from.substringBefore(" ")} bis $to" else "$from bis $to"
        }
    }
}
