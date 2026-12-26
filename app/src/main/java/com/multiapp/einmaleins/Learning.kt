package com.multiapp.einmaleins

/** Wie gut eine Aufgabe schon sitzt – bestimmt die Farbe auf der Fortschritts-Tafel. */
enum class Mastery { NEW, HARD, LEARNING, KNOWN }

object MasteryRules {
    /** So oft hintereinander richtig, dann gilt eine Aufgabe als „sitzt“. */
    const val KNOWN_AFTER = 3
    private const val CAP = 5

    /** Neue Serie richtiger Antworten nach einer Antwort (falsch setzt auf 0 zurück). */
    fun nextStreak(old: Int, correct: Boolean): Int = if (correct) minOf(old + 1, CAP) else 0

    /** streak == null heißt: noch nie geübt. */
    fun mastery(streak: Int?, isHard: Boolean): Mastery = when {
        isHard -> Mastery.HARD
        streak == null -> Mastery.NEW
        streak >= KNOWN_AFTER -> Mastery.KNOWN
        else -> Mastery.LEARNING
    }
}

/**
 * Tagesziel und Serie: Wer an einem Tag [GOAL] Runden schafft, erreicht das Tagesziel.
 * Die Serie zählt die Tage, an denen das Ziel erreicht wurde. Ein einzelner verpasster Tag ist ein Pausentag und
 * unterbricht sie nicht; der nächste Pausentag ist erst [PAUSE_EVERY] Tage später möglich.
 * Tage werden als fortlaufende Nummer („Epoch-Tag“) gespeichert.
 */
data class DailyGoal(
    val day: Long = -1,
    val roundsToday: Int = 0,
    val lastGoalDay: Long = -10,
    val streak: Int = 0,
    /** Der letzte verpasste Tag, der als Pausentag galt. */
    val lastPauseDay: Long = NO_PAUSE,
) {
    fun onRoundFinished(today: Long): DailyGoal {
        val rounds = if (day == today) roundsToday + 1 else 1
        if (rounds != GOAL) return copy(day = today, roundsToday = rounds)
        val pausing = isPausing(today)
        val newStreak = if (lastGoalDay == today - 1 || pausing) streak + 1 else 1
        return DailyGoal(today, rounds, today, newStreak, if (pausing) today - 1 else lastPauseDay)
    }

    fun roundsOn(today: Long): Int = if (day == today) roundsToday else 0
    fun goalReached(today: Long): Boolean = lastGoalDay == today

    /** Gestern wurde verpasst, gilt aber als Pausentag: Mit dem Ziel von heute geht die Serie weiter. */
    fun isPausing(today: Long): Boolean = lastGoalDay == today - 2 && today - 1 - lastPauseDay >= PAUSE_EVERY

    /** Die Serie gilt noch, solange gestern oder heute das Ziel erreicht wurde oder gestern Pausentag war. */
    fun currentStreak(today: Long): Int = if (lastGoalDay >= today - 1 || isPausing(today)) streak else 0

    /** Der Satz neben der Flamme. */
    fun line(today: Long): String {
        val days = currentStreak(today)
        val series = "Serie: $days ${if (days == 1) "Tag" else "Tage"}"
        return when {
            goalReached(today) -> "Tagesziel geschafft! $series"
            isPausing(today) -> "Gestern war dein Pausentag. Schaffe heute dein Ziel, dann geht deine Serie weiter!"
            days > 0 -> series
            else -> "Schaffe dein Ziel heute und starte eine Serie!"
        }
    }

    /** Der Satz am Ende einer Runde; [reachedBefore] = das Tagesziel war schon vor dieser Runde geschafft, [calm] = sachlich, für die Mittelschule. */
    fun lineAfterRound(today: Long, reachedBefore: Boolean, calm: Boolean = false): String = when {
        !reachedBefore && goalReached(today) -> line(today)
        !goalReached(today) -> "Noch ${GOAL - roundsOn(today)} Runde bis zum Tagesziel!"
        calm -> line(today)
        else -> "Tagesziel heute schon geschafft – super fleißig!"
    }

    companion object {
        const val GOAL = 2
        const val PAUSE_EVERY = 7

        /** Noch nie pausiert; weit genug zurück, dass ein Pausentag sofort möglich ist. */
        const val NO_PAUSE = -100L
    }
}
