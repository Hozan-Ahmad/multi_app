package com.multiapp.einmaleins

import android.content.Context
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.text

/**
 * Auswahl der Klasse: „Volksschule 1–4“ und „Mittelschule 1–4“.
 * Die gewählte Klasse ist gelb hinterlegt, wie bei der Tier-Auswahl.
 */
fun Context.gradePicker(initial: Grade, onPick: (Grade) -> Unit): LinearLayout {
    var selected = initial
    val buttons = mutableMapOf<Grade, TextView>()
    fun refresh() = buttons.forEach { (g, v) ->
        v.background = if (g == selected) rounded(Ui.YELLOW, 16) else outlined(Ui.WHITE, Ui.LINE, 2, 16)
        v.isSelected = g == selected
    }
    fun cell(g: Grade) = text(g.code.last().toString(), 22f, Font.TITLE).apply {
        contentDescription = g.label
        isClickable = true
        setOnClickListener { selected = g; refresh(); onPick(g) }
        buttons[g] = this
    }
    return LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        addView(text("Volksschule", 16f, Font.BODY_BOLD, Ui.MUTED, center = false), fullWidth(0))
        addView(grid(4, Grade.entries.take(4).map(::cell), 8, 0, cellHeightDp = 52), fullWidth(6))
        addView(text("Mittelschule", 16f, Font.BODY_BOLD, Ui.MUTED, center = false), fullWidth(12))
        addView(grid(4, Grade.entries.drop(4).map(::cell), 8, 0, cellHeightDp = 52), fullWidth(6))
        refresh()
    }
}
