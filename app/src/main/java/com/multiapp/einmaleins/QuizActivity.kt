package com.multiapp.einmaleins

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.bar
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.goalCard
import com.multiapp.einmaleins.Ui.grid
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.itemPicture
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.stars
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.wrap

/** Übungsrunde mit großer Zahlen-Tastatur, Tipps und Sternen am Ende. */
class QuizActivity : Activity() {

    /** Die laufende Runde mit dem Stand davor; jede Antwort wird sofort gespeichert, darum muss er vorher gemerkt werden. */
    private class Round(val played: List<Task>, val masteryBefore: Map<Fact, Mastery>, val starsBefore: Int, val totalBefore: Int) {
        val session = QuizSession(played)

        /** War das Tagesziel schon vor dieser Runde geschafft? null, solange die Runde noch nicht gezählt ist. */
        var goalBefore: Boolean? = null
    }

    private var round: Round? = null
    private lateinit var session: QuizSession
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var mode = MODE_TABLE
    private var table = 0
    private var op = Op.MULTIPLY
    private var input = ""
    private var locked = false
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var barFill: View
    private lateinit var barRest: View
    private lateinit var counterView: TextView
    private lateinit var questionView: TextView
    private lateinit var pictureBox: FrameLayout
    private lateinit var answerView: TextView
    private lateinit var tipButton: View
    private lateinit var messageView: TextView
    private lateinit var keypad: View
    private lateinit var choiceBox: LinearLayout
    private lateinit var nextButton: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_TABLE
        table = intent.getIntExtra(EXTRA_TABLE, 1)
        op = intent.op
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        val running = lastNonConfigurationInstance as? Round
        if (running != null) show(running) else startRound()
    }

    /** Stellt sich das Handy um (z. B. auf dunkles Design), baut Android den Bildschirm neu auf; die Runde läuft dann weiter. */
    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any? = round

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        super.onDestroy()
    }

    private fun accent(): Int = Ui.color(op)
    private fun accentEdge(): Int = Ui.edge(op)

    private fun startRound() {
        handler.removeCallbacksAndMessages(null)
        val facts = when (mode) {
            MODE_TABLE -> Tasks.round(op, table)
            MODE_HARD -> progress.hardTasks(op).shuffled().take(15)
            else -> Tasks.mixed(op, 15)
        }
        if (facts.isEmpty()) {
            finish()
            return
        }
        show(Round(facts, masteryNow(facts), if (mode == MODE_TABLE) progress.stars(op, table) else 0, progress.totalStars()))
    }

    private fun show(r: Round) {
        round = r
        session = r.session
        buildQuizScreen()
        showQuestion()
    }

    private fun masteryNow(played: List<Task>): Map<Fact, Mastery> {
        val hard = progress.hardKeys()
        return played.filterIsInstance<Fact>().associateWith { progress.mastery(it, hard) }
    }

    private fun buildQuizScreen() {
        val root = column()
        root.setPadding(dp(20), dp(24), dp(20), dp(24))

        barFill = View(this).apply { background = rounded(Ui.GREEN, 9) }
        barRest = View(this)
        counterView = text("", 17f, Font.BODY_BOLD)
        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Runde beenden") { finish() })
            addView(LinearLayout(context).apply {
                background = rounded(Ui.TRACK, 9)
                addView(barFill, LinearLayout.LayoutParams(0, dp(18), 0f))
                addView(barRest, LinearLayout.LayoutParams(0, dp(18), 1f))
            }, LinearLayout.LayoutParams(0, dp(18), 1f).apply { marginStart = dp(14); marginEnd = dp(12) })
            addView(counterView)
        }, fullWidth(0))

        val title = when (mode) {
            MODE_TABLE -> op.tableTitle(table)
            MODE_HARD -> "Schwierige Aufgaben"
            else -> "Alles gemischt"
        }
        root.addView(text(title, 22f, Font.TITLE, accent()), fullWidth(14))

        questionView = text("", 58f, Font.TITLE_BOLD)
        answerView = text("", 44f, Font.TITLE_BOLD)
        root.addView(card(30).apply {
            setPadding(dp(16), dp(20), dp(16), dp(25))
            addView(questionView, fullWidth(0))
            pictureBox = FrameLayout(context)
            addView(pictureBox, fullWidth(0))
            addView(answerView, LinearLayout.LayoutParams(dp(if (op.isSchool) 230 else 150), dp(if (op.isSchool) 64 else 76)).apply { topMargin = dp(12) })
        }, fullWidth(14))

        tipButton = pressable(Ui.YELLOW, Ui.YELLOW_EDGE, 18) {
            if (!locked) session.current?.let { showMessage(it.hint(), Ui.HINT_BG, Ui.INK) }
        }.apply {
            setPadding(dp(22), dp(8), dp(22), dp(14))
            addView(icon(R.drawable.ic_bulb, 26, Ui.INK))
            addView(text("Tipp", 19f, Font.TITLE), wrap().apply { marginStart = dp(10) })
        }
        messageView = text("", 18f, Font.BODY_BOLD).apply { setPadding(dp(16), dp(14), dp(16), dp(14)) }
        root.addView(FrameLayout(this).apply {
            minimumHeight = dp(if (op.isSchool) 70 else 92)
            addView(tipButton, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, dp(58), Gravity.CENTER))
            addView(messageView, FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        }, fullWidth(12))

        // Mit Komma: 4 Spalten und „Fertig“ breit darunter – so bleibt über der Tastatur Platz für Zeichnungen.
        val names = if (op.isSchool) listOf("1", "2", "3", "⌫", "4", "5", "6", if (op.hasMinus) "−" else ",", "7", "8", "9", "0")
        else listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "⌫", "0", "✓")
        val keys = names.map { key ->
            when (key) {
                "⌫" -> pressable(Ui.TRACK, 0xFFA9BCEB.toInt(), 20) { onKey(key) }.apply {
                    contentDescription = "Löschen"
                    addView(icon(R.drawable.ic_back, 30, Ui.INK))
                }
                "✓" -> doneButton()
                else -> pressable(Ui.WHITE, Ui.LINE, 20) { onKey(key) }.apply {
                    setPadding(0, 0, 0, dp(6))
                    if (key == ",") {
                        contentDescription = "Komma"
                        if (!op.hasComma) visibility = View.INVISIBLE
                    }
                    if (key == "−") contentDescription = "Minus"
                    addView(text(key, 30f, Font.TITLE))
                }
            }
        }
        keypad = if (op.isSchool) LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(grid(4, keys, 10, 8, cellHeightDp = 60), fullWidth(0))
            addView(doneButton(), LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)).apply { topMargin = dp(10) })
        } else grid(3, keys, 12, 12, cellHeightDp = 68)
        root.addView(keypad, fullWidth(12))
        choiceBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(choiceBox, fullWidth(12))

        nextButton = bigButton("Weiter", accent(), accentEdge(), heightDp = 72, sizeSp = 24f) { showQuestion() }
        root.addView(nextButton, fullWidth(12))

        setContentView(screen(root))
    }

    private fun doneButton() = pressable(Ui.GREEN, Ui.GREEN_EDGE, 20) { onKey("✓") }.apply {
        setPadding(0, 0, 0, dp(6))
        addView(text("Fertig", 22f, Font.TITLE, Ui.WHITE))
    }

    /** Antworten zum Antippen: kurze nebeneinander, lange untereinander. */
    private fun showChoices(choices: List<String>) {
        choiceBox.removeAllViews()
        val short = choices.all { it.length <= 4 || '/' in it || ':' in it }
        val buttons = choices.map { choice ->
            pressable(Ui.WHITE, Ui.LINE, 20) { if (!locked) check(choice) }.apply {
                contentDescription = when (choice) { "<" -> "kleiner als"; ">" -> "größer als"; "=" -> "gleich"; else -> choice }
                addView(text(fractions(choice), if (choices.all { it.length <= 2 || '/' in it }) 36f else if (short) 26f else 22f, Font.TITLE))
            }
        }
        choiceBox.addView(grid(if (short) choices.size else 1, buttons, 12, 10, cellHeightDp = if (short) 88 else 70), fullWidth(0))
    }

    private fun showMessage(message: String, bg: Int, fg: Int) {
        tipButton.visibility = View.GONE
        messageView.visibility = View.VISIBLE
        messageView.text = fractions(message)
        messageView.setTextColor(fg)
        messageView.background = rounded(bg, 20)
    }

    private fun setAnswerBox(border: Int, fill: Int) {
        answerView.background = outlined(fill, border, 4, 20)
    }

    private fun showQuestion() {
        val task = session.current ?: return showResult()
        input = ""
        locked = false
        counterView.text = "${session.solved} von ${session.total}"
        val f = session.solved.toFloat() / session.total
        (barFill.layoutParams as LinearLayout.LayoutParams).weight = f
        (barRest.layoutParams as LinearLayout.LayoutParams).weight = 1f - f
        barFill.requestLayout()
        questionView.text = fractions(task.question)
        questionView.textSize = when {
            op == Op.PLUS_MINUS_1000 -> 48f
            !op.isSchool -> 58f
            op == Op.FRACTIONS && task.question.length <= 17 -> 46f
            task.question.length <= 9 -> 52f
            task.question.length <= 17 -> 36f
            (op == Op.PERCENT || op == Op.METERS && task.choices?.contains("=") != false) && task.question.length <= 24 -> 29f
            else -> 24f
        }
        pictureBox.removeAllViews()
        if (task.picture != Picture.None) {
            pictureBox.addView(PictureView(this, task.picture, accent()).apply { setPadding(0, dp(12), 0, 0) })
        }
        val choices = task.choices
        choiceBox.visibility = if (choices != null) View.VISIBLE else View.GONE
        if (choices != null) showChoices(choices)
        answerView.visibility = if (choices != null) View.GONE else View.VISIBLE
        answerView.text = ""
        answerView.setTextColor(Ui.INK)
        setAnswerBox(Ui.DASH, 0xFFF6F9FF.toInt())
        tipButton.visibility = View.VISIBLE
        messageView.visibility = View.GONE
        keypad.visibility = if (choices != null) View.GONE else View.VISIBLE
        nextButton.visibility = View.GONE
    }

    private fun onKey(key: String) {
        if (locked) return
        when (key) {
            "⌫" -> input = input.dropLast(1)
            "✓" -> {
                if (input.any { it.isDigit() }) check(input)
                return
            }
            "−" -> input = SchoolTask.toggleMinus(input)
            "," -> if (',' !in input && input.length < MAX_DECIMAL) input = input.ifEmpty { "0" } + ","
            else -> if (input.length < if (op.isSchool) MAX_DECIMAL else if (op == Op.PLUS_MINUS_1000) 4 else 3) input += key
        }
        answerView.text = input
    }

    private fun check(answer: String) {
        val task = session.current ?: return
        locked = true
        val correct = session.answer(answer)
        if (task is Fact) progress.record(task, correct)
        if (correct) {
            sounds.playCorrect()
            setAnswerBox(Ui.GREEN, Ui.GREEN_LIGHT)
            showMessage("${PRAISE.random()} ${task.solution}", Ui.GREEN_LIGHT, Ui.GREEN_EDGE)
            // Längere Lösungen mit Begründung brauchen mehr Zeit zum Lesen.
            handler.postDelayed({ showQuestion() }, if (task.solution.length > 30) 2600 else 1100)
        } else {
            setAnswerBox(Ui.ORANGE, Ui.ORANGE_LIGHT)
            showMessage("Fast! Richtig ist ${task.solution}.\nDiese Aufgabe kommt gleich nochmal.", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
            keypad.visibility = View.GONE
            choiceBox.visibility = View.GONE
            nextButton.visibility = View.VISIBLE
        }
    }

    private fun showResult() {
        val round = round ?: return
        val played = round.played
        val stars = session.stars()
        val missed = session.missedFacts
        // Falsch beantwortete Aufgaben merken; in der Fehler-Runde ohne Fehler gelöste wieder entfernen.
        progress.addHard(missed)
        if (mode == MODE_HARD) {
            val missedKeys = missed.map { it.key }.toSet()
            progress.removeHard(played.filter { it.key !in missedKeys })
        }
        if (mode == MODE_TABLE) progress.saveStars(op, table, stars)
        // Jede Runde zählt nur einmal fürs Tagesziel, auch wenn dieser Bildschirm neu aufgebaut wird.
        val goalBefore = round.goalBefore ?: progress.dailyGoal().goalReached(progress.today()).also {
            round.goalBefore = it
            progress.roundFinished()
        }
        val goal = progress.dailyGoal()
        val today = progress.today()

        val root = column()
        root.addView(icon(R.drawable.hero, 176), Ui.run { wrap(8) })
        root.addView(stars(stars, 64, 8), fullWidth(14))
        val (title, line) = when (stars) {
            3 -> "Perfekt!" to "Alles beim ersten Mal richtig!"
            2 -> "Sehr gut!" to "Fast alles beim ersten Mal richtig."
            else -> "Gut geübt!" to "Mit jeder Runde wirst du besser."
        }
        root.addView(text(title, 40f, Font.TITLE_BOLD, accent()), fullWidth(14))
        root.addView(text("$line\nBeim ersten Versuch richtig: ${session.firstTry} von ${session.total}", 18f), fullWidth(8))

        val gain = RoundGain.text(
            known = RoundGain.newlyKnown(round.masteryBefore, masteryNow(played)).map { it.question.replace(' ', '\u00A0') }, // „7 × 8“ nie umbrechen
            hardSolved = if (mode == MODE_HARD) played.size - missed.size else 0,
            oldStars = round.starsBefore,
            newStars = if (mode == MODE_TABLE) stars else 0,
            recovered = missed.size,
        )
        if (gain != null) {
            root.addView(card().apply {
                addView(text("Das hast du geschafft", 17f, Font.BODY_BOLD))
                addView(text(gain, 19f, Font.TITLE, Ui.GREEN_EDGE), fullWidth(6))
            }, fullWidth(18))
        }

        if (missed.isNotEmpty()) {
            root.addView(card().apply {
                addView(text("Diese Aufgaben üben wir noch:", 17f, Font.BODY_BOLD))
                addView(text(fractions(missed.map { it.review }.distinct().joinToString("\n")), 19f, Font.TITLE, Ui.ORANGE_TEXT).apply {
                    if (op == Op.FRACTIONS || op == Op.PERCENT) setLineSpacing(dp(8).toFloat(), 1f)
                }, fullWidth(6))
            }, fullWidth(18))
        }

        Profiles.current(this)?.let { root.addView(wardrobeCard(it.grade, round.totalBefore), fullWidth(18)) }

        val streak = goal.currentStreak(today)
        val goalLine = when {
            !goalBefore && goal.goalReached(today) -> "Tagesziel geschafft! $streak ${Ui.days(streak)} hintereinander"
            !goal.goalReached(today) -> "Noch ${DailyGoal.GOAL - goal.roundsOn(today)} Runde bis zum Tagesziel!"
            else -> "Tagesziel heute schon geschafft – super fleißig!"
        }
        root.addView(goalCard(goal.roundsOn(today), goalLine), fullWidth(20))

        root.addView(
            bigButton("Nochmal", accent(), accentEdge(), iconRes = R.drawable.ic_again, heightDp = 72, sizeSp = 24f) { startRound() },
            fullWidth(28),
        )
        root.addView(bigButton("Zum Menü", Ui.WHITE, Ui.LINE, Ui.INK) { finish() }, fullWidth(20))
        setContentView(screen(root))
    }

    /** Neue Kleidung aus dieser Runde oder wie weit es noch bis zum nächsten Teil ist. */
    private fun wardrobeCard(grade: Grade, totalBefore: Int): LinearLayout = card().apply {
        val total = progress.totalStars()
        val gained = total - totalBefore
        if (gained > 0) addView(text("+$gained ${if (gained == 1) "neuer Stern" else "neue Sterne"}", 17f, Font.BODY_BOLD), fullWidth(0))
        val new = Outfits.newItems(totalBefore, total)
        if (new.isNotEmpty()) {
            addView(row().apply {
                gravity = Gravity.CENTER
                new.forEach { addView(itemPicture(it, 64)) }
            }, fullWidth(8))
            addView(text("Neu: ${Avatars.join(new.map { it.label })}!", 22f, Font.TITLE), fullWidth(8))
            addView(bigButton("Anziehen", Ui.GREEN, Ui.GREEN_EDGE) {
                startActivity(Intent(this@QuizActivity, WardrobeActivity::class.java))
            }, fullWidth(12))
            return@apply
        }
        val reachable = Outfits.reachable(grade) { progress.totalStars(it) }
        addView(text(Outfits.goalText(total, reachable), 17f, Font.BODY_BOLD), fullWidth(if (gained > 0) 6 else 0))
        val next = Outfits.next(total)
        if (next != null && next.stars <= reachable) addView(bar(total.toFloat() / next.stars, Ui.YELLOW), fullWidth(10))
    }

    companion object {
        const val EXTRA_MODE = "mode"
        const val EXTRA_TABLE = "table"
        const val MODE_TABLE = "table"
        const val MODE_MIX = "mix"
        const val MODE_HARD = "hard"

        /** Längste Eingabe bei Kommazahlen. */
        private const val MAX_DECIMAL = 8

        private val PRAISE = listOf("Super!", "Richtig!", "Toll gemacht!", "Klasse!", "Genau!", "Prima!")
    }
}
