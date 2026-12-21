package com.multiapp.einmaleins

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.TextPaint
import android.text.style.MetricAffectingSpan
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.bigButton
import com.multiapp.einmaleins.Ui.card
import com.multiapp.einmaleins.Ui.chunky
import com.multiapp.einmaleins.Ui.column
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.fullWidth
import com.multiapp.einmaleins.Ui.icon
import com.multiapp.einmaleins.Ui.iconButton
import com.multiapp.einmaleins.Ui.op
import com.multiapp.einmaleins.Ui.pressable
import com.multiapp.einmaleins.Ui.rounded
import com.multiapp.einmaleins.Ui.row
import com.multiapp.einmaleins.Ui.screen
import com.multiapp.einmaleins.Ui.text
import com.multiapp.einmaleins.Ui.typeface

/**
 * „So geht's“: erklärt ein Thema in Schritten, dann „Merke!“, dann „Probier selbst“.
 * Bringt keine Sterne und zählt nicht zum Tagesziel.
 */
class ExplainActivity : Activity() {
    private lateinit var topic: Topic
    private var page = 0
    private var chosen: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        topic = Topics.byOp(intent.op)
        page = savedInstanceState?.getInt(KEY_PAGE) ?: 0
        chosen = savedInstanceState?.takeIf { it.containsKey(KEY_CHOSEN) }?.getInt(KEY_CHOSEN)
        render()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_PAGE, page)
        chosen?.let { outState.putInt(KEY_CHOSEN, it) }
    }

    private val color get() = Ui.color(topic.op)
    private val edge get() = Ui.edge(topic.op)

    private fun render() {
        val e = topic.explanation
        val last = e.pageCount - 1
        val root = column()

        root.addView(row().apply {
            addView(iconButton(R.drawable.ic_close, "Erklärung schließen") { finish() })
            val bars = row()
            val filled = minOf(page, 3)
            for (k in 0 until 4) bars.addView(View(context).apply { background = rounded(if (k <= filled) color else Ui.TRACK, 5) },
                LinearLayout.LayoutParams(0, dp(10), 1f).apply { if (k > 0) marginStart = dp(6) })
            addView(bars, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) })
            addView(text(if (page < 4) "${page + 1} von 4" else "Probier selbst", 16f, Font.BODY_BOLD),
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12) })
        }, fullWidth(0))

        root.addView(
            when {
                page < e.steps.size -> stepCard(e.steps[page])
                page == e.steps.size -> merkeCard(e.merke)
                else -> tryItCard(e.tryIt)
            },
            fullWidth(22),
        )

        root.addView(View(this), LinearLayout.LayoutParams(0, 0, 1f))
        root.addView(row().apply {
            addView(bigButton("Zurück", Ui.WHITE, Ui.LINE, Ui.INK) { if (page == 0) finish() else go(page - 1) },
                LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            val next = if (page == last) bigButton("Jetzt üben!", Ui.GREEN, Ui.GREEN_EDGE) { finish() }
            else bigButton("Weiter", color, edge) { go(page + 1) }
            addView(next, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(12) })
        }, fullWidth(24))

        setContentView(screen(root))
    }

    private fun go(to: Int) {
        page = to
        render()
    }

    private fun stepCard(step: Step) = card().apply {
        gravity = Gravity.START
        addView(text(step.title, 24f, Font.TITLE, color, center = false), fullWidth(0))
        if (step.picture != Picture.None) addView(PictureView(context, step.picture, color), fullWidth(18))
        if (step.formula.isNotEmpty()) addView(text(formula(step.formula), 30f, Font.TITLE_BOLD), fullWidth(16))
        if (step.text.isNotEmpty()) addView(text(fractions(bold(step.text)), 18f, center = false).apply { setLineSpacing(0f, 1.25f) }, fullWidth(14))
        for (line in step.lines) addView(text(fractions(bold(line.replace(" – ", "\n"))), 18f, center = false).apply {
            setLineSpacing(0f, 1.2f)
            background = rounded(Ui.BG, 16)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }, fullWidth(12))
    }

    private fun merkeCard(rules: List<String>) = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = chunky(Ui.HINT_BG, 0xFFF2D27A.toInt(), 24, 5, pressable = false)
        setPadding(dp(18), dp(16), dp(18), dp(21))
        addView(row().apply {
            addView(icon(R.drawable.hero, 64))
            addView(text("Merke!", 28f, Font.TITLE, center = false), LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12) })
        }, fullWidth(0))
        rules.forEachIndexed { i, r ->
            addView(text("${i + 1}. $r", 19f, Font.BODY_BOLD, center = false).apply { setLineSpacing(0f, 1.2f) }, fullWidth(if (i == 0) 16 else 10))
        }
    }

    private fun tryItCard(t: TryIt) = card().apply {
        addView(text("Probier selbst:", 21f, Font.TITLE), fullWidth(0))
        addView(text(fractions(t.question), if (t.question.length > 15) 26f else 36f, Font.TITLE_BOLD), fullWidth(10))
        addView(row().apply {
            t.choices.forEachIndexed { i, value ->
                val picked = chosen == value
                val right = picked && t.check(value)
                val face = when { !picked -> Ui.WHITE; right -> Ui.GREEN_LIGHT; else -> Ui.ORANGE_LIGHT }
                val border = when { !picked -> Ui.LINE; right -> Ui.GREEN; else -> Ui.ORANGE }
                addView(pressable(face, border, 18) { chosen = value; render() }.apply {
                    minimumHeight = dp(80)
                    contentDescription = "Antwort ${t.label(value)}"
                    addView(text(fractions(t.label(value)), 30f, Font.TITLE_BOLD))
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = dp(10) })
            }
        }, fullWidth(18))
        chosen?.let { c ->
            val ok = t.check(c)
            addView(text(fractions(if (ok) t.right else t.wrong), 17f, Font.BODY_BOLD, if (ok) Ui.GREEN_EDGE else Ui.ORANGE_TEXT).apply {
                background = rounded(if (ok) Ui.GREEN_LIGHT else Ui.ORANGE_LIGHT, 18)
                setPadding(dp(14), dp(12), dp(14), dp(12))
            }, fullWidth(16))
        }
    }

    /** Rechnung: farbige Stücke in der Farbe des Themas, der Rest dunkel. */
    private fun formula(pieces: List<Piece>): CharSequence = SpannableStringBuilder().apply {
        for (p in pieces) {
            val start = length
            val tint = if (p.second) Ui.PINK else color
            append(fractions(p.text, if (p.colored || p.second) tint else null))
            if ((p.colored || p.second) && '/' !in p.text) setSpan(ForegroundColorSpan(tint), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    /** Text mit **fett** markierten Wörtern. */
    private fun bold(s: String): CharSequence = SpannableStringBuilder().apply {
        s.split("**").forEachIndexed { i, part ->
            val start = length
            append(part)
            if (i % 2 == 1) setSpan(FontSpan(typeface(Font.TITLE)), start, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    /** Hebt Wörter mit der Überschriften-Schrift hervor (deutlicher als „fett“ in Nunito). */
    private class FontSpan(private val face: Typeface) : MetricAffectingSpan() {
        override fun updateDrawState(tp: TextPaint) { tp.typeface = face }
        override fun updateMeasureState(tp: TextPaint) { tp.typeface = face }
    }

    companion object {
        private const val KEY_PAGE = "page"
        private const val KEY_CHOSEN = "chosen"
    }
}
