package com.multiapp.einmaleins

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.header
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.outlined
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text

/** Die Knobelaufgabe des Tages: überlegen statt schnell rechnen, ohne Uhr und mit so vielen Versuchen, wie man will. */
class RiddleActivity : Activity() {

    /** Bleibt erhalten, wenn Android den Bildschirm neu aufbaut; [day] bleibt auch nach Mitternacht gleich. */
    private class Running(val day: Long, val game: RiddleGame)

    private lateinit var running: Running
    private var input = ""
    private var calm = false
    private lateinit var progress: Progress
    private lateinit var sounds: Sounds
    private var reader: Reader? = null
    private lateinit var answerView: TextView
    private lateinit var messageView: TextView
    private lateinit var showButton: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        progress = Progress(this)
        sounds = Sounds(progress)
        val grade = Profiles.current(this)?.grade ?: return finish()
        calm = grade.isMiddleSchool
        reader = Reader.of(this, grade)
        @Suppress("DEPRECATION") // der einfachste Weg ohne zusätzliche Bibliothek
        running = lastNonConfigurationInstance as? Running
            ?: progress.today().let { Running(it, RiddleGame(Riddles.of(it, grade), progress.riddleState(it))) }
        show()
        if (savedInstanceState == null && running.game.state == RiddleState.OPEN && progress.readAloud && progress.soundOn) {
            reader?.read(running.game.riddle.spoken, asked = false)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onRetainNonConfigurationInstance(): Any? = if (::running.isInitialized) running else null

    override fun onPause() {
        reader?.stop()
        super.onPause()
    }

    override fun onDestroy() {
        reader?.close()
        sounds.release()
        super.onDestroy()
    }

    private fun show() {
        val g = running.game
        val r = g.riddle
        val root = column()
        root.addView(header("Knobelaufgabe", Ui.PLUM) { finish() }, fullWidth(0))
        root.addView(card(26).apply {
            addView(text(r.title, 23f, Font.TITLE, Ui.PLUM), fullWidth(0))
            addView(text(r.text, 19f, Font.BODY_BOLD, center = false).apply { setLineSpacing(0f, 1.1f) }, fullWidth(8))
            if (r.show != null) addView(text(r.show, if (r.show.lines().maxOf { it.length } > 20) 23f else 28f, Font.TITLE), fullWidth(12))
        }, fullWidth(16))
        if (g.state == RiddleState.OPEN) open(root, g) else done(root, g)
        setContentView(screen(root))
    }

    private fun open(root: LinearLayout, g: RiddleGame) {
        answerView = text(input, 34f, Font.TITLE_BOLD).apply {
            gravity = Gravity.CENTER
            background = outlined(0xFFF6F9FF.toInt(), Ui.DASH, 4, 20)
        }
        root.addView(row().apply {
            if (reader != null) addView(sideButton(R.drawable.ic_sound, "Vorlesen", Ui.WHITE, Ui.LINE, Ui.BLUE) {
                val message = if (messageView.visibility == View.VISIBLE) Speech.say("${messageView.text}", Op.PLUS_MINUS) else null
                reader?.read(listOfNotNull(message, g.riddle.spoken).joinToString("\n"), asked = true)
            })
            addView(answerView, LinearLayout.LayoutParams(0, dp(58), 1f).apply { marginStart = dp(if (reader != null) 12 else 0); marginEnd = dp(12) })
            addView(sideButton(R.drawable.ic_bulb, "Tipp", Ui.YELLOW, Ui.YELLOW_EDGE, Ui.INK) { say(g.tip(), Ui.HINT_BG, Ui.INK) })
        }, fullWidth(14))
        messageView = text("", 17f, Font.BODY_BOLD).apply {
            setPadding(dp(14), dp(10), dp(14), dp(10))
            visibility = View.GONE
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
        }
        root.addView(messageView, fullWidth(12))
        root.addView(numberPad({ input }, { type(it) }) { check(g) }, fullWidth(14))
        showButton = bigButton("Lösung ansehen", Ui.WHITE, Ui.LINE, Ui.INK) {
            g.showSolution()
            finishDay(g)
        }.apply { visibility = if (g.canShow) View.VISIBLE else View.GONE }
        root.addView(showButton, fullWidth(16))
    }

    private fun sideButton(iconRes: Int, title: String, face: Int, edge: Int, tint: Int, onClick: () -> Unit) = pressable(face, edge, 18) { onClick() }.apply {
        setPadding(0, 0, 0, dp(6))
        contentDescription = title
        addView(icon(iconRes, 28, tint))
        layoutParams = LinearLayout.LayoutParams(dp(62), dp(58))
    }

    private fun type(text: String) {
        input = text
        answerView.text = text
    }

    private fun say(message: String, bg: Int, fg: Int) {
        reader?.stop()
        messageView.visibility = View.VISIBLE
        messageView.text = message
        messageView.setTextColor(fg)
        messageView.background = rounded(bg, 20)
    }

    private fun check(g: RiddleGame) {
        if (g.answer(input)) {
            sounds.play(Sound.done(calm))
            return finishDay(g)
        }
        sounds.wrong(window.decorView)
        say("$input ist es noch nicht. ${g.tip()}", Ui.ORANGE_LIGHT, Ui.ORANGE_TEXT)
        type("")
        if (g.canShow) showButton.visibility = View.VISIBLE
    }

    private fun finishDay(g: RiddleGame) {
        if (g.state == RiddleState.OPEN) return
        reader?.stop()
        progress.finishRiddle(running.day, g.state == RiddleState.SOLVED, if (calm) 0 else Riddles.COINS)
        show()
    }

    /** Gelöst oder angesehen: die Lösung mit Erklärung; so sieht die Aufgabe auch später am Tag aus. */
    private fun done(root: LinearLayout, g: RiddleGame) {
        val solved = g.state == RiddleState.SOLVED
        root.addView(card(26).apply {
            background = rounded(if (solved) Ui.GREEN_LIGHT else Ui.HINT_BG, 26)
            val color = if (solved) Ui.GREEN_EDGE else Ui.INK
            addView(text(if (!solved) "Die Lösung" else if (calm) "Gelöst" else "Super geknobelt!", 22f, Font.TITLE, color), fullWidth(0))
            addView(text("${g.riddle.answer}", 46f, Font.TITLE_BOLD, color), fullWidth(4))
            addView(text(g.riddle.why, 18f, Font.BODY_BOLD, center = false).apply { setLineSpacing(0f, 1.1f) }, fullWidth(8))
            if (reader != null) addView(sideButton(R.drawable.ic_sound, "Erklärung vorlesen", Ui.WHITE, Ui.LINE, Ui.BLUE) {
                reader?.read(Speech.say("${g.riddle.answer}. ${g.riddle.why}", Op.PLUS_MINUS), asked = true)
            }.apply { (layoutParams as LinearLayout.LayoutParams).topMargin = dp(12) })
        }, fullWidth(16))
        val lines = mutableListOf<String>()
        if (solved && !calm) lines += "+${Riddles.COINS} Münzen für dein Zimmer"
        if (solved) lines += "Gelöste Knobelaufgaben: ${progress.riddlesSolved()}"
        lines += "Morgen kommt eine neue."
        root.addView(text(lines.joinToString("\n"), 18f, Font.BODY_BOLD), fullWidth(18))
        root.addView(bigButton("Fertig", Ui.PLUM, Ui.PLUM_EDGE, heightDp = 72, sizeSp = 24f) { finish() }, fullWidth(22))
    }
}

/** Die Karte im Hauptmenü. */
fun Context.riddleCard(progress: Progress): LinearLayout {
    val line = Riddles.line(progress.riddleState(progress.today()), progress.riddlesSolved())
    return pressable(Ui.WHITE, Ui.LINE, 24) { startActivity(Intent(this, RiddleActivity::class.java)) }.apply {
        setPadding(dp(16), dp(10), dp(16), dp(16))
        minimumHeight = dp(84)
        contentDescription = "Knobelaufgabe des Tages. $line. Öffnen"
        addView(icon(R.drawable.ic_riddle, 44, Ui.PLUM))
        addView(LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(text("Knobelaufgabe des Tages", 20f, Font.TITLE, center = false))
            addView(text(line, 16f, Font.BODY_BOLD, center = false))
        }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
        addView(icon(R.drawable.ic_chevron, 24, Ui.INK))
    }
}
