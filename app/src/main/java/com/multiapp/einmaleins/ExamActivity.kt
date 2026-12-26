package com.multiapp.einmaleins

import android.app.Activity
import android.app.AlertDialog
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.withOp
import com.multiapp.einmaleins.Ui.wrap

/** Schularbeit-Trainer: Datum und Themen eintragen, dann der Plan für heute und der Stand je Thema. */
class ExamActivity : Activity() {
    private var editing = false
    private var day: Long? = null
    private var chosen = listOf<Op>()
    private var shownSetup: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) return
        editing = savedInstanceState.getBoolean("editing")
        day = savedInstanceState.getLong("day", -1).takeIf { it >= 0 }
        chosen = Exam.parse(savedInstanceState.getString("chosen"))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("editing", editing)
        outState.putLong("day", day ?: -1)
        outState.putString("chosen", Exam.format(chosen))
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val profile = Profiles.current(this) ?: return finish()
        val progress = Progress(this)
        val exam = progress.exam()
        val setup = exam == null || editing
        // Beim Antippen eines Themas bleibt die Stelle gleich; ein anderer Bildschirm beginnt oben.
        val scroll = if (setup == shownSetup) findViewById<ViewGroup>(android.R.id.content).getChildAt(0)?.scrollY ?: 0 else 0
        shownSetup = setup
        val content = screen(if (exam == null || editing) setup(profile, progress, exam) else plan(progress, exam))
        setContentView(content)
        content.post { content.scrollTo(0, scroll) }
    }

    // --- Eintragen ---

    private fun setup(profile: Profile, progress: Progress, exam: Exam?): LinearLayout = column().apply {
        addView(header("Schularbeit", Ui.INK) { if (editing) stopEditing() else finish() }, fullWidth(0))
        addView(text("Wann ist sie?", 21f, Font.TITLE, center = false), fullWidth(24))
        addView(optionRow(R.drawable.ic_calendar, day?.let { Exam.dateText(it) } ?: "Datum wählen", null, Ui.BLUE) { pickDate(progress) }, fullWidth(12))

        addView(text("Was kommt?", 21f, Font.TITLE, center = false), fullWidth(28))
        addView(text("Tippe alle Themen an, die du brauchst.", 16f, color = Ui.MUTED, center = false), fullWidth(4))
        for (topic in Exam.topicsFor(profile.grade)) {
            val on = topic.op in chosen
            addView(optionRow(Ui.symbol(topic.op), topic.op.title, topic.grade.label, Ui.color(topic.op)) {
                chosen = if (on) chosen - topic.op else chosen + topic.op
                render()
            }.apply {
                isSelected = on
                contentDescription = "${topic.op.title}, ${topic.grade.label}, ${if (on) "ausgewählt" else "nicht ausgewählt"}"
                addView(text(if (on) "✓" else "", 26f, Font.TITLE_BOLD, Ui.GREEN), LinearLayout.LayoutParams(dp(32), LinearLayout.LayoutParams.WRAP_CONTENT))
            }, fullWidth(12))
        }

        val missing = when {
            day == null -> "Wähle zuerst das Datum."
            chosen.isEmpty() -> "Wähle mindestens ein Thema."
            else -> null
        }
        if (missing != null) addView(text(missing, 17f, Font.BODY_BOLD, Ui.MUTED), fullWidth(28))
        else addView(bigButton(if (exam == null) "Plan erstellen" else "Speichern", Ui.BLUE, Ui.BLUE_EDGE, heightDp = 72, sizeSp = 23f) {
            progress.saveExam(day!!, chosen)
            stopEditing()
        }, fullWidth(28))
        if (exam != null) addView(bigButton("Schularbeit löschen", Ui.WHITE, Ui.LINE, Ui.INK) { confirmDelete(progress) }, fullWidth(20))
    }

    private fun stopEditing() {
        editing = false
        day = null
        chosen = emptyList()
        render()
    }

    private fun pickDate(progress: Progress) {
        val tomorrow = progress.today() + 1
        val (y, m, d) = Exam.date(maxOf(day ?: (tomorrow + 6), tomorrow))
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            day = maxOf(Exam.epochDay(year, month, dayOfMonth), progress.today() + 1)
            render()
        }, y, m, d).apply { datePicker.minDate = System.currentTimeMillis() + 86_400_000L }.show()
    }

    private fun confirmDelete(progress: Progress) {
        AlertDialog.Builder(this)
            .setTitle("Schularbeit löschen?")
            .setMessage("Der Plan wird gelöscht. Deine Sterne bleiben.")
            .setPositiveButton("Löschen") { _, _ ->
                progress.deleteExam()
                stopEditing()
            }
            .setNegativeButton("Abbrechen", null)
            .show()
    }

    // --- Plan ---

    private fun plan(progress: Progress, exam: Exam): LinearLayout = column().apply {
        val today = progress.today()
        addView(header("Schularbeit", Ui.INK) { finish() }, fullWidth(0))
        addView(card().apply {
            gravity = Gravity.START
            addView(text(exam.whenText(today), 30f, Font.TITLE_BOLD, center = false), fullWidth(0))
            addView(text(Exam.dateText(exam.day), 17f, Font.BODY_BOLD, Ui.MUTED, center = false), fullWidth(2))
            addView(row().apply {
                addView(bar(exam.readiness / 100f, Ui.BLUE), LinearLayout.LayoutParams(0, dp(18), 1f))
                addView(text("${exam.readiness} % bereit".replace(' ', '\u00A0'), 18f, Font.BODY_BOLD), wrap().apply { marginStart = dp(12) })
            }, fullWidth(16))
            addView(text("So gut waren deine besten Runden, im Schnitt über alle Stufen. Alte Sterne zählen ein bisschen mit.", 15f, color = Ui.MUTED, center = false), fullWidth(10))
        }, fullWidth(24))

        if (exam.day > today) todayPart(exam, today) else over(progress, exam.day == today)

        addView(text("Deine Themen", 21f, Font.TITLE, center = false), fullWidth(28))
        for (op in exam.topics) {
            val percent = exam.readiness(op)
            addView(optionRow(Ui.symbol(op), op.title, "$percent\u00A0%", Ui.color(op)) {
                startActivity(Intent(this@ExamActivity, PracticeActivity::class.java).withOp(op))
            }.apply { addView(icon(R.drawable.ic_chevron, 24, Ui.INK)) }, fullWidth(12))
        }
        if (exam.day > today) addView(bigButton("Datum oder Themen ändern", Ui.WHITE, Ui.LINE, Ui.INK) {
            editing = true
            day = exam.day
            chosen = exam.topics
            render()
        }, fullWidth(28))
    }

    private fun LinearLayout.todayPart(exam: Exam, today: Long) {
        val done = exam.doneToday(today)
        val todo = exam.todo(today)
        addView(text("Heute", 21f, Font.TITLE, center = false), fullWidth(28))
        if (exam.tooMuch(today)) {
            addView(text("Alles geht sich bis dahin nicht aus. Darum kommt das Wichtigste zuerst: was du noch am wenigsten kannst.", 16f, color = Ui.MUTED, center = false), fullWidth(4))
        } else if (exam.open.isEmpty()) {
            addView(text("Alle Stufen sitzen. Ab jetzt reicht Wiederholen.", 16f, color = Ui.MUTED, center = false), fullWidth(4))
        }
        for (step in todo) addView(stepRow(exam, step, false), fullWidth(12))
        for (step in done) addView(stepRow(exam, step, true), fullWidth(12))
        if (todo.isEmpty()) addView(text("Für heute bist du fertig.", 18f, Font.TITLE, Ui.GREEN_EDGE), fullWidth(16))
    }

    private fun LinearLayout.over(progress: Progress, isToday: Boolean) {
        addView(text(if (isToday) "Viel Erfolg!" else "Die Schularbeit ist vorbei. Trag die nächste ein, wenn du sie weißt.", 19f, Font.TITLE), fullWidth(24))
        if (!isToday) addView(bigButton("Neue Schularbeit", Ui.BLUE, Ui.BLUE_EDGE) {
            progress.deleteExam()
            stopEditing()
        }, fullWidth(20))
    }

    /** Eine Stufe zum Üben; ein Tipp startet gleich die Runde. */
    private fun stepRow(exam: Exam, step: ExamStep, done: Boolean): LinearLayout {
        val name = step.op.tableTitle(step.level)
        val line = "${step.op.title} · ${exam.value(step)}\u00A0%"
        return optionRow(Ui.symbol(step.op), name, line, Ui.color(step.op)) {
            startActivity(
                Intent(this, QuizActivity::class.java).withOp(step.op)
                    .putExtra(QuizActivity.EXTRA_MODE, QuizActivity.MODE_TABLE)
                    .putExtra(QuizActivity.EXTRA_TABLE, step.level),
            )
        }.apply {
            contentDescription = "$name, $line${if (done) ", heute geübt" else ""}"
            addView(if (done) text("✓", 26f, Font.TITLE_BOLD, Ui.GREEN) else icon(R.drawable.ic_chevron, 24, Ui.INK))
        }
    }

    private fun optionRow(iconRes: Int, title: String, line: String?, tint: Int, onClick: () -> Unit) =
        pressable(Ui.WHITE, Ui.LINE, 20) { onClick() }.apply {
            minimumHeight = dp(72)
            setPadding(dp(16), dp(10), dp(16), dp(16))
            addView(icon(iconRes, 32, tint))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(text(title, 19f, Font.TITLE, center = false))
                if (line != null) addView(text(line, 15f, Font.BODY_BOLD, Ui.MUTED, center = false))
            }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
        }
}
