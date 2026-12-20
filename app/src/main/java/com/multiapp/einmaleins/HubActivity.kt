package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.withOp

/** Hauptmenü eines Kindes: Übungsart wählen. Neue Übungen kommen hier dazu. */
class HubActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        render(profile)
    }

    private fun render(profile: Profile) {
        val progress = Progress(this)
        val root = column()

        root.addView(label(profile.avatar, 64f))
        root.addView(label("Hallo ${profile.name}!", 30f, Ui.PURPLE, bold = true), fullWidth(0))
        root.addView(goalCard(progress), fullWidth(16))
        root.addView(label("Was möchtest du üben?", 20f), fullWidth(20))

        for (op in Op.entries) {
            root.addView(
                bigButton("${op.icon}  ${op.title}\n⭐ ${progress.totalStars(op)} von 30", Ui.color(op), 24f) {
                    startActivity(Intent(this, PracticeActivity::class.java).withOp(op))
                },
                fullWidth(12),
            )
        }
        root.addView(comingSoon("➕  Weitere Übungen"), fullWidth(12))

        root.addView(
            bigButton(if (progress.soundOn) "🔊  Ton ist an" else "🔇  Ton ist aus", Ui.TEXT, 18f) {
                progress.soundOn = !progress.soundOn
                render(profile)
            },
            fullWidth(28),
        )
        root.addView(bigButton("👥  Kind wechseln", Ui.TEXT, 18f) { finish() }, fullWidth(12))

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    /** Graue Kachel für Übungen, die bald kommen. */
    private fun comingSoon(title: String) =
        bigButton("$title\nkommt bald", 0xFFBDBDBD.toInt(), 22f) {
            Toast.makeText(this, "Diese Übung kommt bald! 🚧", Toast.LENGTH_SHORT).show()
        }

    /** Zeigt das Tagesziel (2 Runden) und die Serie an Tagen hintereinander. */
    private fun goalCard(progress: Progress): TextView {
        val goal = progress.dailyGoal()
        val today = progress.today()
        val rounds = goal.roundsOn(today)
        val streak = goal.currentStreak(today)
        val goalLine = if (goal.goalReached(today)) {
            "🎯 Tagesziel geschafft! ✅"
        } else {
            "🎯 Tagesziel: $rounds von ${DailyGoal.GOAL} Runden " + "●".repeat(rounds) + "○".repeat(DailyGoal.GOAL - rounds)
        }
        val streakLine = when {
            streak > 0 -> "🔥 $streak ${QuizActivity.days(streak)} hintereinander"
            else -> "Schaffe dein Ziel heute und starte eine Serie! 🔥"
        }
        return label("$goalLine\n$streakLine", 18f, Ui.TEXT, bold = true).apply {
            background = rounded(0xFFFFFFFF.toInt(), 16)
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
    }

}
