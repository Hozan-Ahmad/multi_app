package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp

/** 10×10-Tafel: Jede Aufgabe ist grün (sitzt), gelb (wackelt), orange (schwierig) oder weiß (noch neu). */
class ProgressActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val op = intent.op
        val progress = Progress(this)
        val hardKeys = progress.hardKeys()
        val root = column()

        root.addView(header("Meine Tafel", Ui.color(op)) { finish() }, fullWidth(0))

        // Beim Geteilt steht links, durch welche Zahl geteilt wird, und oben das Ergebnis.
        fun factAt(r: Int, c: Int) = if (op == Op.DIVIDE) Fact(r * c, r, op) else Fact(r, c)
        // Jede Aufgabe zählt einmal: 55 Malaufgaben (3 × 7 und 7 × 3 sind dieselbe) oder 100 Geteilt-Aufgaben.
        val unique = (1..10).flatMap { r -> (1..10).map { c -> factAt(r, c) } }.distinctBy { it.key }
        val known = unique.count { progress.mastery(it, hardKeys) == Mastery.KNOWN }
        root.addView(card(vertical = false).apply {
            setPadding(dp(16), dp(12), dp(16), dp(17))
            addView(icon(R.drawable.hero, 64))
            addView(
                text("$known von ${unique.size} Aufgaben sitzen schon!", 20f, Font.TITLE, center = false),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) },
            )
        }, fullWidth(20))
        if (op == Op.DIVIDE) root.addView(text("Links steht, durch welche Zahl du teilst.", 16f, color = Ui.MUTED), fullWidth(12))

        val info = text("Tippe auf ein Feld.", 18f, Font.BODY_BOLD).apply { minLines = 2 }

        val board = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (r in 0..10) {
            val line = LinearLayout(this)
            for (c in 0..10) {
                val cell = when {
                    r == 0 && c == 0 -> headerCell(op.symbol)
                    r == 0 -> headerCell("$c")
                    c == 0 -> headerCell("$r")
                    else -> factCell(factAt(r, c), progress.mastery(factAt(r, c), hardKeys), info)
                }
                line.addView(cell, LinearLayout.LayoutParams(if (c == 0) dp(26) else 0, dp(34), if (c == 0) 0f else 1f).apply {
                    setMargins(dp(1), dp(1), dp(1), dp(1))
                })
            }
            board.addView(line)
        }
        root.addView(board, fullWidth(16))
        root.addView(info, fullWidth(12))

        val legend = listOf(
            Mastery.KNOWN to "sitzt (3× richtig)",
            Mastery.LEARNING to "wackelt noch",
            Mastery.HARD to "schwierig",
            Mastery.NEW to "noch neu",
        ).map { (m, label) ->
            row().apply {
                addView(TextView(context).apply { background = cellBackground(m) }, LinearLayout.LayoutParams(dp(26), dp(26)))
                addView(text(label, 16f, center = false), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(10) })
            }
        }
        root.addView(grid(2, legend, 12, 10), fullWidth(8))

        if (progress.hardTasks(op).isNotEmpty()) {
            val calm = Profiles.current(this)?.grade?.isMiddleSchool == true
            root.addView(
                bigButton(if (calm) "Schwierige Aufgaben üben" else "Monster zähmen", Ui.color(op), Ui.edge(op), iconRes = if (calm) R.drawable.ic_again else R.drawable.ic_monster) {
                    startActivity(
                        Intent(this, QuizActivity::class.java)
                            .withOp(op)
                            .putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_HARD),
                    )
                    finish()
                },
                fullWidth(24),
            )
        }
        setContentView(screen(root))
    }

    private fun headerCell(text: String): TextView = text(text, 13f, Font.BODY_BOLD, Ui.BLUE).apply { maxLines = 1 }

    private fun factCell(fact: Fact, mastery: Mastery, info: TextView): TextView =
        text("${if (fact.op == Op.DIVIDE) fact.a else fact.result}", 12f, Font.BODY_BOLD, if (mastery == Mastery.KNOWN) Ui.WHITE else if (mastery == Mastery.NEW) Ui.MUTED else Ui.INK).apply {
            background = cellBackground(mastery)
            gravity = Gravity.CENTER
            maxLines = 1
            includeFontPadding = false
            setOnClickListener {
                val state = when (mastery) {
                    Mastery.KNOWN -> "sitzt!"
                    Mastery.LEARNING -> "wackelt noch – weiter üben"
                    Mastery.HARD -> "ist noch schwierig – üben wir!"
                    Mastery.NEW -> "noch nicht geübt"
                }
                info.text = "${fact.question} = ${fact.result}\n$state"
            }
        }

    private fun cellBackground(m: Mastery) = when (m) {
        Mastery.KNOWN -> rounded(Ui.GREEN, 8)
        Mastery.LEARNING -> rounded(0xFFFFD978.toInt(), 8)
        Mastery.HARD -> rounded(0xFFF79A5E.toInt(), 8)
        Mastery.NEW -> outlined(Ui.WHITE, Ui.LINE, 1, 8)
    }
}
