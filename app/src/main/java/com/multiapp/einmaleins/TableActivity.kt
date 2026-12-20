package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/**
 * Zeigt eine Reihe zum Lernen. Die Ergebnisse können versteckt werden;
 * dann tippt man auf eine Zeile, um das Ergebnis aufzudecken.
 */
class TableActivity : Activity() {

    private var table = 1
    private var op = Op.MULTIPLY
    private var hidden = false
    private val revealed = mutableSetOf<Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        table = intent.getIntExtra(EXTRA_TABLE, 1)
        op = intent.op
        render()
    }

    private fun render() {
        val color = Ui.color(op)
        val root = column()
        root.addView(header(if (op == Op.DIVIDE) op.tableTitle(table) else "Die ${op.tableTitle(table)}", color) { finish() }, fullWidth(0))

        root.addView(card(vertical = false).apply {
            setPadding(dp(16), dp(12), dp(16), dp(17))
            addView(icon(R.drawable.ic_bulb, 30, Ui.YELLOW_EDGE))
            addView(
                text(if (op == Op.DIVIDE) divideTrick(table) else trick(table), 17f, center = false),
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) },
            )
        }, fullWidth(20))

        // Zwei Spalten: links 1 bis 5, rechts 6 bis 10.
        val columns = LinearLayout(this)
        for (col in 0..1) {
            val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            for (i in col * 5 + 1..col * 5 + 5) {
                val fact = if (op == Op.DIVIDE) Fact(i * table, table, op) else Fact(i, table)
                val show = !hidden || i in revealed
                list.addView(card(20, vertical = false).apply {
                    gravity = android.view.Gravity.CENTER
                    setPadding(dp(6), 0, dp(6), dp(5))
                    addView(text("${fact.question} =", 22f, Font.TITLE))
                    addView(text(if (show) "${fact.result}" else "?", 22f, Font.TITLE, color), wrap().apply { marginStart = dp(8) })
                    if (hidden && !show) {
                        isClickable = true
                        contentDescription = "${fact.question}, Ergebnis aufdecken"
                        setOnClickListener { revealed += i; render() }
                    }
                }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(70)).apply { if (i > col * 5 + 1) topMargin = dp(14) })
            }
            columns.addView(list, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { if (col > 0) marginStart = dp(12) })
        }
        root.addView(columns, fullWidth(20))

        root.addView(
            bigButton(if (hidden) "Ergebnisse zeigen" else "Ergebnisse verstecken", Ui.WHITE, Ui.LINE, Ui.INK, R.drawable.ic_eye, 60, 19f) {
                hidden = !hidden
                revealed.clear()
                render()
            },
            fullWidth(24),
        )
        root.addView(
            bigButton("Jetzt üben!", color, Ui.edge(op), heightDp = 72, sizeSp = 24f) {
                startActivity(
                    Intent(this, QuizActivity::class.java)
                        .withOp(op)
                        .putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_TABLE)
                        .putExtra(QuizActivity.EXTRA_TABLE, table),
                )
            },
            fullWidth(20),
        )
        val scroll = screen(root)
        setContentView(scroll)
    }

    private fun divideTrick(n: Int): String = when (n) {
        1 -> "Tipp: Geteilt durch 1 ändert die Zahl nicht."
        2 -> "Tipp: Geteilt durch 2 heißt halbieren."
        4 -> "Tipp: Geteilt durch 4 heißt zweimal halbieren."
        5 -> "Tipp: Geteilt durch 10 rechnen und dann verdoppeln."
        8 -> "Tipp: Geteilt durch 8 heißt dreimal halbieren."
        10 -> "Tipp: Geteilt durch 10 – einfach eine 0 weglassen!"
        else -> "Tipp: Denk an die ${n}er-Reihe: $n × ? ergibt die große Zahl."
    }

    private fun trick(n: Int): String = when (n) {
        1 -> "Tipp: Mal 1 ändert die Zahl nicht."
        2 -> "Tipp: Mal 2 heißt verdoppeln."
        3 -> "Tipp: Zähle in 3er-Schritten: 3, 6, 9, 12 …"
        4 -> "Tipp: Mal 4 heißt zweimal verdoppeln."
        5 -> "Tipp: Mal 5 ist die Hälfte von mal 10."
        6 -> "Tipp: 6 × ist 5 × und noch einmal dazu."
        7 -> "Tipp: 7 × ist 5 × plus 2 ×."
        8 -> "Tipp: Mal 8 heißt dreimal verdoppeln."
        9 -> "Tipp: 9 × ist 10 × minus einmal."
        else -> "Tipp: Mal 10 – einfach eine 0 anhängen!"
    }

    companion object {
        const val EXTRA_TABLE = "table"
    }
}
