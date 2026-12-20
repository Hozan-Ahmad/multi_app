package com.multiapp.einmaleins

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.cell
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.label
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row

/** Übungsrunde mit großer Zahlen-Tastatur, Tipps und Sternen am Ende. */
class QuizActivity : Activity() {

    private lateinit var session: QuizSession
    private var played: List<Fact> = emptyList()
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var mode = MODE_TABLE
    private var table = 0
    private var op = Op.MULTIPLY
    private var input = ""
    private var locked = false
    private val handler = Handler(Looper.getMainLooper())

    private lateinit var counterView: TextView
    private lateinit var questionView: TextView
    private lateinit var answerView: TextView
    private lateinit var feedbackView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_TABLE
        table = intent.getIntExtra(EXTRA_TABLE, 1)
        op = intent.op
        startRound()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        sounds.release()
        super.onDestroy()
    }

    private fun accent(): Int = when (mode) {
        MODE_TABLE -> Ui.TABLE_COLORS[table - 1]
        MODE_HARD -> Ui.ORANGE
        else -> Ui.color(op)
    }

    private fun startRound() {
        val facts = when (mode) {
            MODE_TABLE -> Fact.forTable(table, op = op)
            MODE_HARD -> progress.hardFacts(op).shuffled().take(15)
            else -> Fact.mixed(15, op = op)
        }
        if (facts.isEmpty()) {
            finish()
            return
        }
        played = facts
        session = QuizSession(facts)
        buildQuizScreen()
        showQuestion()
    }

    private fun buildQuizScreen() {
        val root = column()
        val title = when (mode) {
            MODE_TABLE -> op.tableTitle(table)
            MODE_HARD -> "Schwierige Aufgaben"
            else -> "Alles gemischt"
        }
        root.addView(label(title, 22f, accent(), bold = true))
        counterView = label("", 18f)
        root.addView(counterView, fullWidth(4))

        questionView = label("", 52f, bold = true)
        root.addView(questionView, fullWidth(24))

        answerView = label("", 46f, bold = true).apply {
            background = rounded(0xFFFFFFFF.toInt(), 20)
            minHeight = dp(84)
            gravity = Gravity.CENTER
        }
        root.addView(answerView, fullWidth(12))

        feedbackView = label("", 20f, bold = true).apply { minLines = 2 }
        root.addView(feedbackView, fullWidth(10))

        root.addView(
            bigButton("💡 Tipp", Ui.ORANGE, 18f) {
                if (!locked) session.current?.let { feedbackView.setTextColor(Ui.TEXT); feedbackView.text = it.hint() }
            },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(4) },
        )

        val keys = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"), listOf("⌫", "0", "✓"))
        for (line in keys) {
            val r = row()
            for (key in line) {
                val color = when (key) {
                    "✓" -> Ui.GREEN
                    "⌫" -> Ui.RED
                    else -> accent()
                }
                r.addView(bigButton(key, color, 30f) { onKey(key) }, cell(heightDp = 68, marginDp = 5))
            }
            root.addView(r, fullWidth(if (line == keys.first()) 14 else 0))
        }
        setContentView(root)
    }

    private fun showQuestion() {
        val fact = session.current ?: return showResult()
        input = ""
        locked = false
        counterView.text = "Geschafft: ${session.solved} von ${session.total}"
        questionView.text = "${fact.question} = ?"
        answerView.text = ""
        answerView.setTextColor(Ui.TEXT)
        feedbackView.text = ""
    }

    private fun onKey(key: String) {
        if (locked) return
        when (key) {
            "⌫" -> input = input.dropLast(1)
            "✓" -> return check()
            else -> if (input.length < 3) input += key
        }
        answerView.text = input
    }

    private fun check() {
        val value = input.toIntOrNull() ?: return
        val fact = session.current ?: return
        locked = true
        val correct = session.answer(value)
        progress.record(fact, correct)
        if (correct) {
            sounds.playCorrect()
            answerView.setTextColor(Ui.GREEN)
            feedbackView.setTextColor(Ui.GREEN)
            feedbackView.text = PRAISE.random()
            questionView.text = "${fact.question} = ${fact.result}"
            handler.postDelayed({ showQuestion() }, 900)
        } else {
            answerView.setTextColor(Ui.RED)
            feedbackView.setTextColor(Ui.RED)
            feedbackView.text = "Fast! Richtig ist ${fact.question} = ${fact.result}.\nDiese Aufgabe kommt gleich nochmal."
            handler.postDelayed({ showQuestion() }, 2600)
        }
    }

    private fun showResult() {
        val stars = session.stars()
        val missed = session.missedFacts
        // Falsch beantwortete Aufgaben merken; in der Fehler-Runde ohne Fehler gelöste wieder entfernen.
        progress.addHard(missed)
        if (mode == MODE_HARD) {
            val missedKeys = missed.map { it.key }.toSet()
            progress.removeHard(played.filter { it.key !in missedKeys })
        }
        if (mode == MODE_TABLE) progress.saveStars(op, table, stars)
        val goalBefore = progress.dailyGoal().goalReached(progress.today())
        val goal = progress.roundFinished()
        val today = progress.today()

        val root = column()
        root.addView(label(if (stars == 3) "🏆" else if (stars == 2) "🎉" else "💪", 80f), fullWidth(30))
        root.addView(label(Ui.starText(stars), 56f, 0xFFFFB300.toInt()), fullWidth(8))
        val message = when (stars) {
            3 -> "Perfekt! Alles beim ersten Mal richtig!"
            2 -> "Sehr gut gemacht!"
            else -> "Gut geübt! Mit jeder Runde wirst du besser."
        }
        root.addView(label(message, 24f, Ui.PURPLE, bold = true), fullWidth(16))
        root.addView(
            label("Beim ersten Versuch richtig: ${session.firstTry} von ${session.total}", 18f),
            fullWidth(12),
        )
        if (missed.isNotEmpty()) {
            val list = missed.joinToString("\n") { "${it.question} = ${it.result}" }
            root.addView(label("Diese Aufgaben üben wir noch:\n$list", 18f, Ui.ORANGE), fullWidth(12))
        }
        val goalText = if (!goalBefore && goal.goalReached(today)) {
            "🎯 Tagesziel geschafft!\n🔥 ${goal.currentStreak(today)} ${days(goal.currentStreak(today))} hintereinander"
        } else if (!goal.goalReached(today)) {
            "🎯 Tagesziel: ${goal.roundsOn(today)} von ${DailyGoal.GOAL} Runden – noch ${DailyGoal.GOAL - goal.roundsOn(today)}!"
        } else {
            "🎯 Tagesziel heute schon geschafft – super fleißig!"
        }
        root.addView(
            label(goalText, 20f, Ui.TEXT, bold = true).apply {
                background = rounded(0xFFFFFFFF.toInt(), 16)
                setPadding(dp(12), dp(12), dp(12), dp(12))
            },
            fullWidth(18),
        )
        root.addView(bigButton("🔄  Nochmal", accent()) { startRound() }, fullWidth(28))
        root.addView(bigButton("🏠  Zur Startseite", Ui.TEXT) { finish() }, fullWidth(12))
        setContentView(android.widget.ScrollView(this).apply { setBackgroundColor(Ui.BG); addView(root) })
    }

    companion object {
        fun days(n: Int): String = if (n == 1) "Tag" else "Tage"

        const val EXTRA_MODE = "mode"
        const val EXTRA_TABLE = "table"
        const val MODE_TABLE = "table"
        const val MODE_MIX = "mix"
        const val MODE_HARD = "hard"

        private val PRAISE = listOf(
            "Super! 🎉", "Richtig! ⭐", "Toll gemacht! 👏", "Klasse! 🌟", "Genau! 💯", "Prima! 🚀",
        )
    }
}
