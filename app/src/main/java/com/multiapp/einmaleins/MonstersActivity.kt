package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Wilde Monster nach Themen (Antippen startet eine Runde) und darunter die Sammlung der zahmen. */
class MonstersActivity : Activity() {

    override fun onResume() {
        super.onResume()
        val profile = Profiles.current(this) ?: return finish()
        val progress = Progress(this)
        val root = column()
        root.addView(header("Meine Monster", Ui.INK) { finish() }, fullWidth(0))

        val wild = progress.wildMonsters(profile.grade)
        root.addView(
            text(
                if (wild.isEmpty()) "Gerade sind alle Monster zahm. Neue kommen, wenn eine Aufgabe noch schwierig ist."
                else "In jeder schwierigen Aufgabe steckt ein Monster. Löse sie, dann schenkt es dir ein Herz. Mit ${Monsters.HEARTS} Herzen ist es zahm!",
                17f,
            ),
            fullWidth(14),
        )
        for ((op, tasks) in wild) root.addView(wildCard(op, tasks), fullWidth(16))

        val tame = Monster.entries.count { progress.tamed(it) > 0 }
        root.addView(text("Zahme Monster: $tame von ${Monster.entries.size}", 21f, Font.TITLE, center = false), fullWidth(26))
        val height = (100 + 56 * resources.configuration.fontScale.coerceAtLeast(1f)).toInt() // wächst mit der eingestellten Schriftgröße
        root.addView(grid(3, Monster.entries.map { tile(it, progress.tamed(it)) }, 10, 12, cellHeightDp = height), fullWidth(14))
        setContentView(screen(root))
    }

    private fun wildCard(op: Op, tasks: List<Task>) = pressable(Ui.WHITE, Ui.LINE, 24) {
        startActivity(Intent(this, QuizActivity::class.java).withOp(op).putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_HARD))
    }.apply {
        setPadding(dp(16), dp(12), dp(16), dp(18))
        contentDescription = "${op.title}, ${Monsters.wildText(tasks.size)}. Runde starten"
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text(op.title, 20f, Font.TITLE, Ui.color(op), center = false))
            addView(text(Monsters.wildText(tasks.size), 16f, Font.BODY_BOLD, center = false))
            addView(row().apply { tasks.take(5).forEach { addView(icon(Monsters.of(it.key).wild, 44), LinearLayout.LayoutParams(dp(44), dp(44)).apply { marginEnd = dp(4) }) } }, wrap(6))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
    }

    private fun tile(monster: Monster, count: Int) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = android.view.Gravity.CENTER
        background = Ui.run { rounded(Ui.WHITE, 20) }
        val status = if (count > 0) "$count-mal" else "noch wild"
        contentDescription = "${monster.label}, " + if (count > 0) "$count-mal gezähmt" else "noch nicht gezähmt"
        addView(icon(if (count > 0) monster.tame else monster.wild, 76).apply { if (count == 0) alpha = 0.3f })
        addView(text(monster.label, 16f, Font.TITLE, if (count > 0) Ui.INK else Ui.MUTED), wrap(4))
        addView(text(status, 13f, Font.BODY_BOLD, if (count > 0) Ui.GREEN_EDGE else Ui.MUTED), wrap())
    }
}
