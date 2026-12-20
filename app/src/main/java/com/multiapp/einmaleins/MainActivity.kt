package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.ScrollView
import android.widget.TextView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.cell
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row

/** Startseite: Reihe auswählen, gemischt üben oder Fehler wiederholen. */
class MainActivity : Activity() {

    override fun onResume() {
        super.onResume()
        render()
        Updater.checkOnce(this)
    }

    private fun render() {
        val progress = Progress(this)
        val root = column()

        root.addView(label("Einmaleins-Held", 34f, Ui.PURPLE, bold = true))
        root.addView(label("⭐ ${progress.totalStars()} von 30 Sternen", 20f), fullWidth(4))
        root.addView(goalCard(progress), fullWidth(14))
        root.addView(label("Welche Reihe möchtest du üben?", 18f), fullWidth(20))

        for (r in 0 until 5) {
            val line = row()
            for (c in 0 until 2) {
                val n = r * 2 + c + 1
                val text = "${n}er-Reihe\n${Ui.starText(progress.stars(n))}"
                line.addView(bigButton(text, Ui.TABLE_COLORS[n - 1], 20f) { openTable(n) }, cell())
            }
            root.addView(line, fullWidth(0))
        }

        root.addView(
            bigButton("🎲  Alles gemischt", Ui.PURPLE) { startQuiz(QuizActivity.MODE_MIX, 0) },
            fullWidth(18),
        )

        root.addView(
            bigButton("📊  Meine Fortschritts-Tafel", Ui.GREEN) {
                startActivity(Intent(this, ProgressActivity::class.java))
            },
            fullWidth(12),
        )

        val hard = progress.hardFacts().size
        if (hard > 0) {
            root.addView(
                bigButton("🔁  Schwierige Aufgaben üben ($hard)", Ui.ORANGE) {
                    startQuiz(QuizActivity.MODE_HARD, 0)
                },
                fullWidth(12),
            )
        }

        root.addView(
            bigButton(if (progress.soundOn) "🔊  Ton ist an" else "🔇  Ton ist aus", Ui.TEXT, 18f) {
                progress.soundOn = !progress.soundOn
                render()
            },
            fullWidth(24),
        )

        root.addView(label("Version ${BuildConfig.VERSION_NAME}", 13f, 0xFF9E9E9E.toInt()), fullWidth(16))

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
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

    private fun openTable(n: Int) {
        startActivity(Intent(this, TableActivity::class.java).putExtra(TableActivity.EXTRA_TABLE, n))
    }

    private fun startQuiz(mode: String, table: Int) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
                .putExtra(QuizActivity.EXTRA_TABLE, table),
        )
    }
}
