package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.view.Gravity
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.stars
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Menü einer Rechenart (Multiplizieren oder Dividieren): Reihe auswählen, gemischt üben, Fehler wiederholen, Fortschritts-Tafel. */
class PracticeActivity : Activity() {

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val op = intent.op
        val progress = Progress(this)
        val total = progress.totalStars(op)
        val root = column()

        root.addView(header(op.title, Ui.color(op)) { finish() }, fullWidth(0))
        root.addView(explainCard(op), fullWidth(20))
        root.addView(row().apply {
            addView(bar(total / 30f, Ui.YELLOW_EDGE), LinearLayout.LayoutParams(0, dp(18), 1f))
            addView(icon(R.drawable.star_on, 22).apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(12) })
            addView(text("$total von 30", 17f, Font.BODY_BOLD), wrap().apply { marginStart = dp(6) })
        }, fullWidth(22))
        root.addView(
            text(if (op == Op.DIVIDE) "Durch welche Zahl möchtest du teilen?" else "Welche Reihe möchtest du üben?", 21f, Font.TITLE, center = false),
            fullWidth(22),
        )

        val tiles = (1..10).map { n ->
            val stars = progress.stars(op, n)
            val full = stars == 3
            pressable(if (full) Ui.YELLOW else Ui.WHITE, if (full) Ui.YELLOW_EDGE else Ui.LINE, 18) { openTable(op, n) }.apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(6), 0, dp(12))
                contentDescription = "${op.tableTitle(n)}, $stars von 3 Sternen"
                addView(text(if (op == Op.DIVIDE) ": $n" else "$n", if (op == Op.DIVIDE && n == 10) 23f else 27f, Font.TITLE_BOLD))
                addView(if (full) text("3 Sterne", 13f, Font.BODY_BOLD) else stars(stars, 16, 0), wrap(6))
            }
        }
        root.addView(grid(5, tiles, 8, 16, cellHeightDp = 92), fullWidth(18))

        root.addView(
            bigButton("Alles gemischt", Ui.color(op), Ui.edge(op), iconRes = R.drawable.ic_mix, heightDp = 72, sizeSp = 23f) {
                startQuiz(op, QuizActivity.MODE_MIX, 0)
            },
            fullWidth(28),
        )
        val hard = progress.hardFacts(op).size
        if (hard > 0) {
            root.addView(
                bigButton("Schwierige Aufgaben ($hard)", Ui.WHITE, Ui.LINE, Ui.INK, R.drawable.ic_again) {
                    startQuiz(op, QuizActivity.MODE_HARD, 0)
                },
                fullWidth(20),
            )
        }
        root.addView(
            bigButton("Meine Fortschritts-Tafel", Ui.WHITE, Ui.LINE, Ui.INK, R.drawable.ic_grid) {
                startActivity(Intent(this, ProgressActivity::class.java).withOp(op))
            },
            fullWidth(20),
        )

        setContentView(screen(root))
    }

    /** Gelbe Karte „So geht's“: öffnet die Erklärung des Themas. */
    private fun explainCard(op: Op) = pressable(Ui.YELLOW, Ui.YELLOW_EDGE, 26) {
        startActivity(Intent(this, ExplainActivity::class.java).withOp(op))
    }.apply {
        setPadding(dp(18), dp(14), dp(18), dp(20))
        contentDescription = "So geht's: Erklärung in 4 kurzen Schritten"
        addView(LinearLayout(context).apply {
            gravity = Gravity.CENTER
            background = rounded(Ui.WHITE, 20)
            addView(icon(R.drawable.ic_bulb, 40, Ui.YELLOW_EDGE))
        }, LinearLayout.LayoutParams(dp(64), dp(64)))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("So geht's", 23f, Font.TITLE, center = false))
            addView(text("Erklärung in 4 kurzen Schritten", 16f, center = false), wrap(2))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(16) })
        addView(icon(R.drawable.ic_chevron, 26, Ui.INK))
    }

    private fun openTable(op: Op, n: Int) {
        startActivity(Intent(this, TableActivity::class.java).withOp(op).putExtra(TableActivity.EXTRA_TABLE, n))
    }

    private fun startQuiz(op: Op, mode: String, table: Int) {
        startActivity(
            Intent(this, QuizActivity::class.java)
                .withOp(op)
                .putExtra(QuizActivity.EXTRA_MODE, mode)
                .putExtra(QuizActivity.EXTRA_TABLE, table),
        )
    }
}
