package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ScrollView
import android.widget.TextView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.rounded

/**
 * Zeigt eine Reihe zum Lernen. Die Ergebnisse können versteckt werden;
 * dann tippt man auf eine Zeile, um das Ergebnis aufzudecken.
 */
class TableActivity : Activity() {

    private var table = 1
    private var hidden = false
    private val resultViews = mutableListOf<TextView>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        table = intent.getIntExtra(EXTRA_TABLE, 1)
        val color = Ui.TABLE_COLORS[table - 1]
        val root = column()

        root.addView(label("Die ${table}er-Reihe", 32f, color, bold = true))
        root.addView(label(trick(table), 17f), fullWidth(8))

        for (i in 1..10) {
            val line = label("", 26f, bold = true).apply {
                background = rounded(0xFFFFFFFF.toInt(), 16)
                setPadding(dp(8), dp(10), dp(8), dp(10))
                setOnClickListener { text = rowText(i, show = true) }
            }
            resultViews += line
            root.addView(line, fullWidth(8))
        }
        updateRows()

        root.addView(
            bigButton("🙈  Ergebnisse verstecken", Ui.TEXT, 18f) { btn ->
                hidden = !hidden
                (btn as TextView).text = if (hidden) "👀  Ergebnisse zeigen" else "🙈  Ergebnisse verstecken"
                updateRows()
            },
            fullWidth(18),
        )
        root.addView(
            bigButton("✏️  Jetzt üben!", color, 24f) {
                startActivity(
                    Intent(this, QuizActivity::class.java)
                        .putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_TABLE)
                        .putExtra(QuizActivity.EXTRA_TABLE, table),
                )
            },
            fullWidth(12),
        )

        setContentView(ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    private fun updateRows() {
        resultViews.forEachIndexed { idx, view -> view.text = rowText(idx + 1, show = !hidden) }
    }

    private fun rowText(i: Int, show: Boolean): String =
        "$i × $table = " + if (show) "${i * table}" else "?"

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
