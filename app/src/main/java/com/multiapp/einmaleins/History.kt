package com.multiapp.einmaleins

/** Ergebnis einer Runde am Tag [day]: beim ersten Versuch richtig; [seconds] = 0, wenn die Uhr aus war. */
data class RoundResult(val day: Long, val right: Int, val total: Int, val seconds: Int = 0) {
    val percent: Int get() = Exam.percent(right, total)
    val text: String get() = "$right von $total"

    /** So viele müssen für eine Bestzeit richtig sein (90 %, aufgerundet). */
    val neededForTime: Int get() = (total * 9 + 9) / 10
    val careful: Boolean get() = right >= neededForTime
}

/** Die letzten Runden einer Stufe, die älteste zuerst. Verglichen wird nur mit sich selbst. */
data class History(val rounds: List<RoundResult> = emptyList()) {
    val best: RoundResult? get() = rounds.maxByOrNull { it.right.toDouble() / it.total }
    val fastest: RoundResult? get() = rounds.filter { it.seconds > 0 && it.careful }.minByOrNull { it.seconds }

    /** Hängt eine Runde an; zu viele alte fallen weg, aber nie der Rekord, die Bestzeit oder die neue Runde. */
    fun add(round: RoundResult): History {
        val all = rounds + round
        if (all.size <= KEEP) return History(all)
        val new = History(all)
        val drop = all.indexOfFirst { it !== new.best && it !== new.fastest && it !== round }
        return History(all.filterIndexed { i, _ -> i != drop })
    }

    /** Ein Satz zum Ergebnis [now]; dieser Verlauf enthält nur die Runden davor. */
    fun compare(now: RoundResult): String {
        val best = best ?: return "Dein erstes Ergebnis hier. Ab jetzt siehst du, wie du besser wirst."
        // Über Kreuz multipliziert, damit nichts gerundet wird.
        val difference = now.right * best.total - best.right * now.total
        val last = rounds.last()
        return when {
            difference > 0 -> "Neuer Rekord! Bisher waren es ${best.text}."
            difference == 0 && now.right == now.total -> "Alles richtig, wie bei deinem Rekord."
            difference == 0 -> "So gut wie dein Rekord: ${best.text}."
            else -> "Dein Rekord: ${best.text}." + if (last.percent < best.percent) " Letztes Mal: ${last.text}." else ""
        }
    }

    /** Ein Satz zur Zeit; null, wenn die Uhr aus war. */
    fun compareTime(now: RoundResult): String? {
        if (now.seconds <= 0) return null
        val fastest = fastest
        return "Zeit: ${time(now.seconds)}. " + when {
            !now.careful -> "Für die Bestzeit müssen ${now.neededForTime} von ${now.total} richtig sein."
            fastest == null -> "Das ist deine erste Bestzeit."
            now.seconds < fastest.seconds -> "Neue Bestzeit!"
            else -> "Deine Bestzeit: ${time(fastest.seconds)}."
        }
    }

    /** Text zum Vorlesen der Balken. */
    fun describe(): String = "Letzte Runden: " + rounds.takeLast(SHOWN).joinToString(", ") { it.text }

    fun format(): String = rounds.joinToString(";") { "${it.day}:${it.right}:${it.total}:${it.seconds}" }

    companion object {
        const val KEEP = 20
        const val SHOWN = 10

        fun parse(saved: String?): History = History(
            saved.orEmpty().split(";").mapNotNull { entry ->
                val n = entry.split(":").map { it.toLongOrNull() ?: return@mapNotNull null }
                if (n.size != 4 || n[2] <= 0 || n[1] !in 0..n[2]) null else RoundResult(n[0], n[1].toInt(), n[2].toInt(), n[3].toInt())
            },
        )

        fun time(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
    }
}
