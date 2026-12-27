package com.multiapp.einmaleins

import android.annotation.SuppressLint
import android.content.Context
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.Space
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/**
 * Eine Aufgabe zum Lösen: Frage mit Zeichnung, Tipp und darunter Tastatur oder Antworten zum Antippen.
 * Nach einer Antwort ist die Eingabe gesperrt, bis [show] oder [retry] kommt. [compact] spart Höhe für das Abenteuer.
 * Mit [reader] gibt es einen Lautsprecher; [readAloud] = jede neue Aufgabe wird gleich vorgelesen.
 */
@SuppressLint("ViewConstructor") // wird nur im Code gebaut
class TaskView(
    context: Context,
    private val op: Op,
    private val compact: Boolean = false,
    private val reader: Reader? = null,
    private val readAloud: Boolean = false,
    private val onAnswer: (String) -> Unit,
) : LinearLayout(context) {
    private var task: Task? = null
    private var input = ""
    private var locked = true
    private var message = ""

    /** Mit Komma: 4 Spalten und „Fertig“ breit darunter – so bleibt über der Tastatur Platz für Zeichnungen. */
    private val wideKeypad = op.isSchool || compact

    private val questionView = context.text("", 58f, Font.TITLE_BOLD)
    private val pictureBox = FrameLayout(context)
    /** Brüche stehen übereinander und brauchen mehr Höhe. */
    private val answerView = context.text("", if (op.hasSlash) (if (compact) 28f else 32f) else if (compact) 36f else 44f, Font.TITLE_BOLD)
    private val tipButton: View = context.pressable(Ui.YELLOW, Ui.YELLOW_EDGE, 18) {
        if (!locked) task?.let { showMessage(it.hint(), Ui.HINT_BG, Ui.INK) }
    }.apply {
        setPadding(dp(22), dp(8), dp(22), dp(14))
        addView(context.icon(R.drawable.ic_bulb, 26, Ui.INK))
        addView(context.text("Tipp", 19f, Font.TITLE), context.wrap().apply { marginStart = dp(10) })
    }
    private val messageView = context.text("", 18f, Font.BODY_BOLD).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
    private val keypad: View = buildKeypad()
    private val choiceBox = LinearLayout(context).apply { orientation = VERTICAL }
    private val stepsBox = context.card().apply { visibility = GONE }

    init {
        orientation = VERTICAL
        addView(context.card(30).apply {
            if (compact) setPadding(dp(16), dp(12), dp(16), dp(17)) else setPadding(dp(16), dp(20), dp(16), dp(25))
            addView(questionView, context.fullWidth(0))
            addView(pictureBox, context.fullWidth(0))
            addView(answerView, LayoutParams(dp(if (op.isSchool) 230 else 150), dp(if (compact) 58 else if (op.isSchool) 64 else 76)).apply {
                topMargin = dp(if (compact) 8 else 12)
            })
        }, context.fullWidth(14))
        val tipBox = FrameLayout(context).apply {
            minimumHeight = dp(if (wideKeypad) 70 else 92)
            addView(tipButton, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, dp(58), Gravity.CENTER))
            addView(messageView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        }
        addView(if (reader == null) tipBox else withSpeaker(tipBox), context.fullWidth(if (compact) 8 else 12))
        addView(keypad, context.fullWidth(if (compact) 8 else 12))
        addView(choiceBox, context.fullWidth(if (compact) 8 else 12))
        addView(stepsBox, context.fullWidth(8))
    }

    private fun withSpeaker(tipBox: View) = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        addView(context.pressable(Ui.WHITE, Ui.LINE, 18) { readShown() }.apply {
            setPadding(0, 0, 0, dp(6))
            contentDescription = "Vorlesen"
            addView(context.icon(R.drawable.ic_sound, 30, Ui.BLUE))
        }, LayoutParams(dp(62), dp(58)))
        addView(tipBox, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(10) })
    }

    /** Liest vor, was gerade wichtig ist: die Aufgabe, davor den Tipp, oder nach der Antwort nur die Meldung. */
    private fun readShown() {
        val task = task ?: return
        val message = if (messageView.visibility == View.VISIBLE) Speech.say(message, op) else null
        reader?.read(listOfNotNull(message, if (message == null || !locked) Speech.question(task) else null).joinToString("\n"), asked = true)
    }

    private fun dp(value: Int): Int = context.dp(value)

    private fun buildKeypad(): View {
        val names = if (wideKeypad) listOf("1", "2", "3", "⌫", "4", "5", "6", if (op.hasMinus) "−" else if (op.hasSlash) "/" else ",", "7", "8", "9", "0")
        else listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "✓")
        val keys = names.map { key ->
            when (key) {
                "⌫" -> context.deleteKey { onKey(key) }
                "✓" -> doneButton()
                else -> context.pressable(Ui.WHITE, Ui.LINE, 20) { onKey(key) }.apply {
                    setPadding(0, 0, 0, dp(6))
                    if (key == ",") {
                        contentDescription = "Komma"
                        if (!op.hasComma) visibility = View.INVISIBLE
                    }
                    if (key == "−") contentDescription = "Minus"
                    if (key == "/") contentDescription = "Bruchstrich"
                    addView(context.text(key, 30f, Font.TITLE))
                }
            }
        }
        if (!wideKeypad) return context.grid(3, keys, 12, 12, cellHeightDp = 68)
        return LinearLayout(context).apply {
            orientation = VERTICAL
            addView(context.grid(4, keys, 10, 8, cellHeightDp = if (compact) 56 else 60), context.fullWidth(0))
            addView(if (op.hasWhole) wholeAndDone() else doneButton(), LayoutParams(LayoutParams.MATCH_PARENT, dp(if (compact) 58 else 62)).apply { topMargin = dp(10) })
        }
    }

    /** Unten links die Taste „Ganze“: Danach kommt der Bruch der gemischten Zahl. */
    private fun wholeAndDone() = LinearLayout(context).apply {
        addView(context.pressable(Ui.WHITE, Ui.LINE, 20) { onKey(WHOLE) }.apply {
            setPadding(0, 0, 0, dp(6))
            addView(context.text(WHOLE, 22f, Font.TITLE))
        }, LayoutParams(0, LayoutParams.MATCH_PARENT, 1f).apply { marginEnd = dp(10) })
        addView(doneButton(), LayoutParams(0, LayoutParams.MATCH_PARENT, 1.6f))
    }

    private fun doneButton() = context.doneKey { onKey("✓") }

    /** Zeigt eine neue Aufgabe und gibt die Eingabe frei. */
    fun show(task: Task) {
        this.task = task
        questionView.text = fractions(task.question)
        val size = when {
            op == Op.PLUS_MINUS_1000 -> 48f
            !op.isSchool -> 58f
            op == Op.MIXED_NUMBERS && task.choices == null && task.picture == Picture.None -> if (task.question.startsWith("Als")) 30f else if (task.question.length <= 12) 46f else 38f
            (op == Op.FRACTIONS || op == Op.FRACTION_CALC) && task.question.length <= 17 -> 46f
            op == Op.EQUATIONS && '\n' in task.question -> 36f
            task.question.length <= 9 -> 52f
            task.question.length <= (if (op == Op.ROMAN) 14 else 17) -> 36f // römische Zahlen laufen breiter
            (op == Op.PERCENT || (op == Op.METERS || op == Op.WEIGHTS) && task.choices?.contains("=") != false) && task.question.length <= 24 -> 29f
            else -> 24f
        }
        questionView.textSize = if (compact) minOf(size, 44f) else size
        pictureBox.removeAllViews()
        if (task.picture != Picture.None) {
            pictureBox.addView(PictureView(context, task.picture, Ui.color(op)).apply { setPadding(0, dp(12), 0, 0) })
        }
        val choices = task.choices
        if (choices != null) showChoices(choices)
        answerView.visibility = if (choices != null) View.GONE else View.VISIBLE
        tipButton.visibility = View.VISIBLE
        messageView.visibility = View.GONE
        stepsBox.visibility = View.GONE
        retry()
        if (readAloud) reader?.read(Speech.question(task), asked = false) else reader?.stop()
    }

    /** Dieselbe Aufgabe noch einmal: leeres Feld, die Eingabe ist wieder frei. */
    fun retry(afterMistake: Boolean = false) {
        input = ""
        answerView.text = ""
        answerView.setTextColor(Ui.INK)
        answerView.background = context.outlined(0xFFF6F9FF.toInt(), Ui.DASH, 4, 20)
        val hasChoices = task?.choices != null
        choiceBox.visibility = if (hasChoices) View.VISIBLE else View.GONE
        keypad.visibility = if (hasChoices) View.GONE else View.VISIBLE
        // Kurz warten, sonst zählt ein schnelles Doppeltippen auf dieselbe Antwort als zweiter Fehler.
        if (afterMistake && hasChoices) postDelayed({ locked = false }, DOUBLE_TAP_MS) else locked = false
    }

    /** Färbt das Antwortfeld: grün für richtig, orange für falsch. */
    fun mark(right: Boolean) {
        answerView.background =
            if (right) context.outlined(Ui.GREEN_LIGHT, Ui.GREEN, 4, 20) else context.outlined(Ui.ORANGE_LIGHT, Ui.ORANGE, 4, 20)
    }

    /** Meldung an der Stelle des Tipp-Knopfs. */
    fun showMessage(message: String, bg: Int, fg: Int) {
        tipButton.visibility = View.GONE
        messageView.visibility = View.VISIBLE
        this.message = message
        messageView.text = fractions(message)
        messageView.setTextColor(fg)
        messageView.background = context.rounded(bg, 20)
    }

    /** Der Rechenweg nach einer falschen Antwort, Schritt für Schritt untereinander. */
    fun showSteps(steps: List<String>) {
        stepsBox.removeAllViews()
        stepsBox.visibility = View.VISIBLE
        stepsBox.addView(context.text("So geht es", 18f, Font.TITLE), context.fullWidth(0))
        steps.forEachIndexed { i, step ->
            stepsBox.addView(LinearLayout(context).apply {
                addView(context.text("${i + 1}", 16f, Font.TITLE, Ui.WHITE).apply { background = context.rounded(Ui.color(op), 14) }, LayoutParams(dp(28), dp(28)))
                addView(context.text(fractions(step), 18f, Font.BODY_BOLD).apply { gravity = Gravity.START }, LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
            }, context.fullWidth(8))
        }
    }

    fun hideInput() {
        keypad.visibility = View.GONE
        choiceBox.visibility = View.GONE
    }

    /** Antworten zum Antippen: kurze nebeneinander, lange untereinander. */
    private fun showChoices(choices: List<String>) {
        choiceBox.removeAllViews()
        // Beim Vergleichen stehen „Links“ und „Rechts“ so wie die Punkte im Bild.
        val short = op == Op.COMPARE || choices.all { it.length <= 4 || '/' in it || ':' in it }
        val buttons = choices.map { choice ->
            context.pressable(Ui.WHITE, Ui.LINE, 20) { submit(choice) }.apply {
                contentDescription = when (choice) { "<" -> "kleiner als"; ">" -> "größer als"; "=" -> "gleich"; else -> choice }
                addView(context.text(fractions(choice), if (choices.all { it.length <= 2 || '/' in it }) 36f else if (short && op != Op.COMPARE) 26f else 22f, Font.TITLE))
            }
        }
        choiceBox.addView(context.grid(if (short) choices.size else 1, buttons, 12, 10, cellHeightDp = if (short) 88 else 70), context.fullWidth(0))
    }

    private fun onKey(key: String) {
        if (locked) return
        when (key) {
            "⌫" -> input = input.dropLast(1)
            "✓" -> {
                if (if (op.hasSlash) SchoolTask.fraction(input) != null else input.any { it.isDigit() }) submit(input)
                return
            }
            "−" -> input = SchoolTask.toggleMinus(input)
            "/" -> input = SchoolTask.addSlash(input)
            WHOLE -> input = SchoolTask.addWhole(input)
            "," -> if (',' !in input && input.length < MAX_DECIMAL) input = input.ifEmpty { "0" } + ","
            else -> if (input.length < if (op.isSchool) MAX_DECIMAL else if (op == Op.PLUS_MINUS_1000) 4 else 3) input += key
        }
        answerView.text = fractions(SchoolTask.withGaps(input))
    }

    /** Jede Antwort zählt nur einmal, auch bei doppeltem Tippen. */
    private fun submit(answer: String) {
        if (locked) return
        locked = true
        reader?.stop()
        onAnswer(answer)
    }

    companion object {
        private const val WHOLE = "Ganze"
        private const val DOUBLE_TAP_MS = 500L
        /** Längste Eingabe bei Kommazahlen. */
        private const val MAX_DECIMAL = 8

        private val PRAISE = listOf("Super!", "Richtig!", "Toll gemacht!", "Klasse!", "Genau!", "Prima!")
        private val CALM_PRAISE = listOf("Richtig.", "Stimmt.", "Genau.", "Passt.")

        /** Kurzes Lob; [calm] = sachlich, für die Mittelschule. */
        fun praise(calm: Boolean = false): String = (if (calm) CALM_PRAISE else PRAISE).random()

        /** So lange bleibt „richtig“ stehen; längere Lösungen mit Begründung brauchen mehr Zeit zum Lesen. */
        fun readingTime(task: Task): Long = if (task.solution.length > 30) 2600 else 1100
    }
}

/** Taste „Löschen“ der Zahlentastatur. */
fun Context.deleteKey(onKey: () -> Unit): LinearLayout = pressable(Ui.TRACK, 0xFFA9BCEB.toInt(), 20) { onKey() }.apply {
    contentDescription = "Löschen"
    addView(icon(R.drawable.ic_back, 30, Ui.INK))
}

/** Grüne Taste „Fertig“ der Zahlentastatur. */
fun Context.doneKey(onKey: () -> Unit): LinearLayout = pressable(Ui.GREEN, Ui.GREEN_EDGE, 20) { onKey() }.apply {
    setPadding(0, 0, 0, dp(6))
    addView(text("Fertig", 22f, Font.TITLE, Ui.WHITE))
}

/** Zahlentastatur für ganze Zahlen; [input] ist die Eingabe bis jetzt, „Fertig“ wirkt erst mit einer Zahl. */
fun Context.numberPad(input: () -> String, onInput: (String) -> Unit, onDone: () -> Unit): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    val keys = listOf("1", "2", "3", "⌫", "4", "5", "6", "", "7", "8", "9", "0").map { key ->
        when (key) {
            "⌫" -> deleteKey { onInput(input().dropLast(1)) }
            "" -> Space(context)
            else -> pressable(Ui.WHITE, Ui.LINE, 20) { if (input().length < 4) onInput(input() + key) }.apply {
                setPadding(0, 0, 0, dp(6))
                addView(text(key, 30f, Font.TITLE))
            }
        }
    }
    addView(grid(4, keys, 10, 8, cellHeightDp = 56), fullWidth(0))
    addView(doneKey { if (input().isNotEmpty()) onDone() }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(58)).apply { topMargin = dp(10) })
}
