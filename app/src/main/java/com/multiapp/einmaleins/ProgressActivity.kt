package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row

/** 10×10-Tafel: Jede Aufgabe ist grün (sitzt), gelb (wackelt), rot (schwierig) oder grau (noch nicht geübt). */
class ProgressActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val op = intent.op
        val progress = Progress(this)
        val hardKeys = progress.hardKeys()
        val root = column().apply { setPadding(dp(8), dp(24), dp(8), dp(24)) }

        root.addView(label("${op.icon} Meine Fortschritts-Tafel", 26f, Ui.color(op), bold = true))

        // Beim Geteilt steht links, durch welche Zahl geteilt wird, und oben das Ergebnis.
        fun factAt(r: Int, c: Int) = if (op == Op.DIVIDE) Fact(r * c, r, op) else Fact(r, c)
        // Jede Aufgabe zählt einmal: 55 Malaufgaben (3 × 7 und 7 × 3 sind dieselbe) oder 100 Geteilt-Aufgaben.
        val unique = (1..10).flatMap { r -> (1..10).map { c -> factAt(r, c) } }.distinctBy { it.key }
        val known = unique.count { progress.mastery(it, hardKeys) == Mastery.KNOWN }
        root.addView(label("✅ $known von ${unique.size} Aufgaben sitzen schon!", 18f), fullWidth(6))

        val info = label(if (op == Op.DIVIDE) "Links steht, durch welche Zahl du teilst.\nTippe auf ein Feld." else "Tippe auf ein Feld.", 18f, bold = true).apply { minLines = 2 }

        for (r in 0..10) {
            val line = row()
            for (c in 0..10) {
                val cell = when {
                    r == 0 && c == 0 -> header(op.symbol)
                    r == 0 -> header("$c")
                    c == 0 -> header("$r")
                    else -> factCell(factAt(r, c), progress.mastery(factAt(r, c), hardKeys), info)
                }
                line.addView(cell, LinearLayout.LayoutParams(0, dp(34), 1f).apply { setMargins(dp(1), dp(1), dp(1), dp(1)) })
            }
            root.addView(line, fullWidth(0))
        }

        root.addView(info, fullWidth(12))

        val legend = listOf(
            Mastery.KNOWN to "sitzt (3× richtig)",
            Mastery.LEARNING to "wackelt noch",
            Mastery.HARD to "schwierig",
            Mastery.NEW to "noch nicht geübt",
        )
        for ((m, text) in legend) {
            val line = row().apply { gravity = android.view.Gravity.START or android.view.Gravity.CENTER_VERTICAL }
            line.addView(TextView(this).apply { background = rounded(color(m), 6) }, LinearLayout.LayoutParams(dp(24), dp(24)))
            line.addView(label("  $text", 16f))
            root.addView(line, fullWidth(6))
        }

        root.addView(bigButton("🏠  Zurück", Ui.TEXT) { finish() }, fullWidth(20))
        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    private fun header(text: String): TextView = label(text, 13f, Ui.PURPLE, bold = true)

    private fun factCell(fact: Fact, mastery: Mastery, info: TextView): TextView =
        label("${if (fact.op == Op.DIVIDE) fact.a else fact.result}", 12f, Ui.TEXT).apply {
            background = rounded(color(mastery), 6)
            setOnClickListener {
                val state = when (mastery) {
                    Mastery.KNOWN -> "sitzt! ✅"
                    Mastery.LEARNING -> "wackelt noch – weiter üben 💪"
                    Mastery.HARD -> "ist noch schwierig – üben wir! 🔁"
                    Mastery.NEW -> "noch nicht geübt"
                }
                info.text = "${fact.question} = ${fact.result}\n$state"
            }
        }

    private fun color(m: Mastery): Int = when (m) {
        Mastery.KNOWN -> 0xFFA5D6A7.toInt()
        Mastery.LEARNING -> 0xFFFFE082.toInt()
        Mastery.HARD -> 0xFFEF9A9A.toInt()
        Mastery.NEW -> 0xFFE0E0E0.toInt()
    }
}
