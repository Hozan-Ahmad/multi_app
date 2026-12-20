package com.multiapp.einmaleins

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Kleine Helfer, um die Oberfläche im Code aufzubauen. */
object Ui {
    const val BG = 0xFFFFF8E7.toInt()
    const val PURPLE = 0xFF7E57C2.toInt()
    const val TEXT = 0xFF3A2E5A.toInt()
    const val GREEN = 0xFF43A047.toInt()
    const val RED = 0xFFE53935.toInt()
    const val ORANGE = 0xFFFB8C00.toInt()

    private const val TEAL = 0xFF00897B.toInt()

    /** Erkennungsfarbe der Rechenart. */
    fun color(op: Op): Int = if (op == Op.DIVIDE) TEAL else PURPLE

    /** Gibt die Rechenart an den nächsten Bildschirm weiter. */
    fun Intent.withOp(op: Op): Intent = putExtra(EXTRA_OP, op.name)
    val Intent.op: Op get() = Op.entries.firstOrNull { it.name == getStringExtra(EXTRA_OP) } ?: Op.MULTIPLY
    private const val EXTRA_OP = "op"

    /** Fröhliche Farben für die Reihen 1 bis 10. */
    val TABLE_COLORS = intArrayOf(
        0xFF90A4AE.toInt(), 0xFFEF5350.toInt(), 0xFFFFA726.toInt(), 0xFFFFCA28.toInt(),
        0xFF66BB6A.toInt(), 0xFF26A69A.toInt(), 0xFF29B6F6.toInt(), 0xFF5C6BC0.toInt(),
        0xFFAB47BC.toInt(), 0xFFEC407A.toInt(),
    )

    fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    fun Context.rounded(color: Int, radiusDp: Int = 20): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    fun Context.column(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setBackgroundColor(BG)
        setPadding(dp(20), dp(24), dp(20), dp(24))
    }

    fun Context.row(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }

    fun Context.label(text: String, sizeSp: Float = 20f, color: Int = TEXT, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text
            textSize = sizeSp
            setTextColor(color)
            gravity = Gravity.CENTER
            if (bold) typeface = Typeface.DEFAULT_BOLD
        }

    fun Context.bigButton(text: String, color: Int, sizeSp: Float = 22f, onClick: (View) -> Unit): Button =
        Button(this).apply {
            this.text = text
            isAllCaps = false
            textSize = sizeSp
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(color)
            stateListAnimator = null
            setPadding(dp(12), dp(14), dp(12), dp(14))
            setOnClickListener(onClick)
        }

    /** LayoutParams: volle Breite mit Abstand nach oben. */
    fun Context.fullWidth(topDp: Int = 12): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(topDp) }

    /** LayoutParams: gleich breite Zellen in einer Zeile. */
    fun Context.cell(heightDp: Int? = null, marginDp: Int = 6): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(0, heightDp?.let { dp(it) } ?: LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            .apply { setMargins(dp(marginDp), dp(marginDp), dp(marginDp), dp(marginDp)) }

    fun starText(stars: Int): String = "★".repeat(stars) + "☆".repeat(3 - stars)
}
