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
 * Die Serie zählt, an wie vielen Tagen hintereinander das Ziel erreicht wurde.
 * Tage werden als fortlaufende Nummer („Epoch-Tag“) gespeichert.
 */
data class DailyGoal(
    val day: Long = -1,
    val roundsToday: Int = 0,
    val lastGoalDay: Long = -10,
    val streak: Int = 0,
) {
    fun onRoundFinished(today: Long): DailyGoal {
        val rounds = if (day == today) roundsToday + 1 else 1
        if (rounds != GOAL) return copy(day = today, roundsToday = rounds)
        val newStreak = if (lastGoalDay == today - 1) streak + 1 else 1
        return DailyGoal(today, rounds, today, newStreak)
    }

    fun roundsOn(today: Long): Int = if (day == today) roundsToday else 0
    fun goalReached(today: Long): Boolean = lastGoalDay == today
    /** Die Serie gilt noch, solange gestern oder heute das Ziel erreicht wurde. */
    fun currentStreak(today: Long): Int = if (lastGoalDay >= today - 1) streak else 0

    companion object {
        const val GOAL = 2
    }
}
