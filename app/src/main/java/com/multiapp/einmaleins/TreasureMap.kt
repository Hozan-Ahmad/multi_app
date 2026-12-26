package com.multiapp.einmaleins

/** Die Schatzkarte der Woche: Jeder Tag mit einer fertigen Runde ist ein Feld, egal welcher Tag es ist. */
class TreasureMap(log: WeekLog, private val today: Long) {
    private val monday = WeekLog.monday(today)
    private val roundsToday = log.days[today]?.rounds ?: 0
    private val dayCount = (monday..monday + 6).count { (log.days[it]?.rounds ?: 0) > 0 }

    /** Auf diesem Feld steht das Tier; 0 = noch am Strand. */
    val step: Int = minOf(dayCount, STEPS)

    /** Welche Insel diese Woche dran ist. */
    val island: Island = Island.entries[Math.floorMod((monday + 3) / 7, Island.entries.size.toLong()).toInt()]

    /** Hat genau die letzte Runde das Tier weitergebracht? Nur die erste Runde am Tag zählt. */
    val justMoved: Boolean = roundsToday == 1 && dayCount <= STEPS

    /** Münzen, die mit dem letzten Schritt gefunden wurden. */
    val found: Int = if (justMoved) reward(step) else 0

    private val daysLeft = monday + 6 - today + if (roundsToday == 0) 1 else 0

    fun line(): String {
        val toChest = STEPS - step
        val toSmall = SMALL - step
        return when {
            toChest == 0 -> "Schatz gefunden!"
            toChest <= daysLeft -> "Noch ${days(toChest)} bis zum Schatz"
            toSmall in 1..daysLeft -> "Noch ${days(toSmall)} bis zum kleinen Fund"
            else -> "Am Montag kommt eine neue Karte"
        }
    }

    /** Überschrift nach einer Runde. */
    fun movedText(): String = when (step) {
        STEPS -> "Schatz gefunden: +$found Münzen"
        SMALL -> "Kleiner Fund: +$found Münzen"
        else -> "Ein Feld weiter auf der Schatzkarte"
    }

    /** Text zum Vorlesen. */
    fun describe(): String = when (step) {
        0 -> "${island.label}. Dein Tier wartet am Strand"
        STEPS -> "${island.label}. Dein Tier ist beim Schatz, die Truhe ist offen"
        else -> "${island.label}. Dein Tier ist auf Feld $step von $STEPS"
    }

    companion object {
        const val STEPS = 5
        const val SMALL = 3

        fun reward(step: Int): Int = when (step) {
            SMALL -> 10
            STEPS -> 25
            else -> 0
        }

        private fun days(count: Int) = if (count == 1) "1 Tag" else "$count Tage"
    }
}

enum class Island(val label: String) { PALM("Palmeninsel"), VOLCANO("Vulkaninsel"), SNOW("Schneeinsel") }
