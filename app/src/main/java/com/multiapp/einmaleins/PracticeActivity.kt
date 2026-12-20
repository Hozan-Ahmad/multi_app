package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.ScrollView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.cell
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.withOp

/** Menü einer Rechenart (Multiplizieren oder Dividieren): Reihe auswählen, gemischt üben, Fehler wiederholen, Fortschritts-Tafel. */
class PracticeActivity : Activity() {

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val op = intent.op
        val progress = Progress(this)
        val root = column()

        root.addView(label("${op.icon} ${op.title}", 32f, Ui.color(op), bold = true))
        root.addView(label("⭐ ${progress.totalStars(op)} von 30 Sternen", 20f), fullWidth(4))
        root.addView(label(if (op == Op.DIVIDE) "Durch welche Zahl möchtest du teilen?" else "Welche Reihe möchtest du üben?", 18f), fullWidth(20))

        for (r in 0 until 5) {
            val line = row()
            for (c in 0 until 2) {
                val n = r * 2 + c + 1
                val name = if (op == Op.DIVIDE) ": $n" else op.tableTitle(n)
                val text = "$name\n${Ui.starText(progress.stars(op, n))}"
                line.addView(bigButton(text, Ui.TABLE_COLORS[n - 1], 20f) { openTable(n) }, cell())
            }
            root.addView(line, fullWidth(0))
        }

        root.addView(
            bigButton("🎲  Alles gemischt", Ui.color(op)) { startQuiz(QuizActivity.MODE_MIX, 0) },
            fullWidth(18),
        )

        root.addView(
            bigButton("📊  Meine Fortschritts-Tafel", Ui.GREEN) {
                startActivity(Intent(this, ProgressActivity::class.java).withOp(op))
            },
            fullWidth(12),
        )

        val hard = progress.hardFacts(op).size
        if (hard > 0) {
            root.addView(
                bigButton("🔁  Schwierige Aufgaben üben ($hard)", Ui.ORANGE) {
                    startQuiz(QuizActivity.MODE_HARD, 0)
                },
                fullWidth(12),
            )
        }

        root.addView(bigButton("⬅️  Zurück zum Menü", Ui.TEXT, 18f) { finish() }, fullWidth(24))

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    private fun openTable(n: Int) {
        startActivity(Intent(this, TableActivity::class.java).withOp(intent.op).putExtra(TableActivity.EXTRA_TABLE, n))
    }

    private fun startQuiz(mode: String, table: Int) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .withOp(intent.op)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
                .putExtra(QuizActivity.EXTRA_TABLE, table),
        )
    }
}
