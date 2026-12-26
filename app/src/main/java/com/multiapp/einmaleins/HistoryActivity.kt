package com.multiapp.einmaleins

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.typeface

/** „Mein Verlauf“: alle geübten Stufen eines Themas mit den letzten Runden und dem Rekord. */
class HistoryActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val op = intent.op
        val progress = Progress(this)
        val root = column()
        root.addView(header("Mein Verlauf", Ui.color(op)) { finish() }, fullWidth(0))
        root.addView(text("${op.title}: So viele Aufgaben waren beim ersten Versuch richtig. Rechts ist die neueste Runde.", 16f, color = Ui.MUTED, center = false), fullWidth(14))
        val practised = (1..op.units).map { it to progress.history(op, it) }.filter { it.second.rounds.isNotEmpty() }
        for ((level, history) in practised) root.addView(levelCard(op, level, history), fullWidth(16))
        if (practised.isEmpty()) root.addView(text("Hier ist noch nichts. Übe eine Stufe, dann siehst du dein erstes Ergebnis.", 19f, Font.TITLE), fullWidth(40))
        setContentView(screen(root))
    }

    private fun levelCard(op: Op, level: Int, history: History) = card().apply {
        gravity = Gravity.START
        addView(text(op.tableTitle(level), 20f, Font.TITLE, center = false), fullWidth(0))
        val time = history.fastest?.let { " · Bestzeit: ${History.time(it.seconds)}" }.orEmpty()
        addView(text("Rekord: ${history.best!!.text}$time", 16f, Font.BODY_BOLD, Ui.MUTED, center = false), fullWidth(2))
        addView(HistoryView(context, history, Ui.color(op)), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(HistoryView.HEIGHT)).apply { topMargin = dp(10) })
    }
}

/** Ein Balken je Runde mit der Zahl darüber; die neueste Runde ist kräftig, die älteren sind blass. */
@SuppressLint("ViewConstructor") // wird nur im Code erzeugt
class HistoryView(context: Context, history: History, private val color: Int) : View(context) {
    private val shown = history.rounds.takeLast(History.SHOWN)
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = context.typeface(Font.BODY_BOLD)
        textAlign = Paint.Align.CENTER
        color = Ui.INK
        textSize = dpf(14f)
    }

    init {
        contentDescription = history.describe()
    }

    private fun dpf(value: Float) = value * resources.displayMetrics.density

    override fun onDraw(canvas: Canvas) {
        val slot = width / History.SHOWN.toFloat()
        val bar = slot * .62f
        val top = dpf(20f)
        val bottom = height - dpf(2f)
        fill.color = Ui.LINE
        canvas.drawRect(0f, bottom, width.toFloat(), height.toFloat(), fill)
        shown.forEachIndexed { i, round ->
            val x = slot * (i + .5f)
            val y = bottom - maxOf((bottom - top) * round.right / round.total, dpf(3f))
            fill.color = color
            fill.alpha = if (i == shown.lastIndex) 255 else 105
            canvas.drawRoundRect(x - bar / 2, y, x + bar / 2, bottom, dpf(4f), dpf(4f), fill)
            canvas.drawText("${round.right}", x, y - dpf(5f), label)
        }
    }

    companion object {
        const val HEIGHT = 96
    }
}
