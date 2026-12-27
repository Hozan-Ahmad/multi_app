package com.multiapp.einmaleins

import android.graphics.Canvas
import android.graphics.Paint
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.style.MetricAffectingSpan
import android.text.style.ReplacementSpan
import kotlin.math.roundToInt

private val FRACTION = Regex("(\\d+|\\?)/(\\d+|\\?)")

/** Steht zwischen den Ganzen und dem Bruch: „2 1/2“. Ein schmales Leerzeichen, an dem die Zeile nie umbricht. */
const val WHOLE_GAP = '\u202F'

/** Römische Zahlen ab zwei Zeichen, z. B. „XIV“. */
internal val ROMAN_NUMBER = Regex("\\b[IVXLC]{2,}\\b")

/**
 * Zeigt jedes „3/8“ im Text als richtigen Bruch mit Bruchstrich; auf Wunsch mit farbigem Zähler.
 * Römische Zahlen bekommen Abstand zwischen den Zeichen, sonst sieht „IV“ in Fredoka wie ein „N“ aus.
 */
fun fractions(text: CharSequence, numerator: Int? = null): CharSequence {
    val found = FRACTION.findAll(text).toList()
    val romans = ROMAN_NUMBER.findAll(text).toList()
    if (found.isEmpty() && romans.isEmpty()) return text
    return SpannableStringBuilder(text).apply {
        for (m in found) {
            val (n, d) = m.destructured
            setSpan(FractionSpan(n, d, numerator), m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        for (m in romans) setSpan(SpacedSpan(), m.range.first, m.range.last + 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
    }
}

private class SpacedSpan : MetricAffectingSpan() {
    override fun updateDrawState(tp: TextPaint) { tp.letterSpacing = 0.14f }
    override fun updateMeasureState(tp: TextPaint) { tp.letterSpacing = 0.14f }
}

/** Zeichnet Zähler, Bruchstrich und Nenner übereinander. Vorlesen und Kopieren sehen weiter „3/8“. */
private class FractionSpan(private val n: String, private val d: String, private val numerator: Int?) : ReplacementSpan() {
    private fun small(paint: Paint) = Paint(paint).apply { textSize = paint.textSize * SCALE; textAlign = Paint.Align.CENTER }
    private fun barWidth(paint: Paint) = small(paint).let { maxOf(it.measureText(n), it.measureText(d)) } + paint.textSize * 0.16f

    override fun getSize(paint: Paint, text: CharSequence, start: Int, end: Int, fm: Paint.FontMetricsInt?): Int {
        if (fm != null) {
            val size = paint.textSize
            fm.ascent = minOf(paint.fontMetricsInt.ascent, (-1.08f * size).roundToInt())
            fm.descent = maxOf(paint.fontMetricsInt.descent, (0.5f * size).roundToInt())
            fm.top = fm.ascent
            fm.bottom = fm.descent
        }
        return (barWidth(paint) + paint.textSize * 0.1f).roundToInt()
    }

    override fun draw(canvas: Canvas, text: CharSequence, start: Int, end: Int, x: Float, top: Int, y: Int, bottom: Int, paint: Paint) {
        val size = paint.textSize
        val p = small(paint)
        val width = barWidth(paint)
        val middle = x + size * 0.05f + width / 2f
        val line = y - size * 0.32f
        val digit = p.textSize * 0.7f // Höhe einer Ziffer
        val space = size * 0.13f
        canvas.drawText(d, middle, line + space + digit, p)
        p.strokeWidth = size * 0.07f
        p.strokeCap = Paint.Cap.ROUND
        canvas.drawLine(middle - width / 2f, line, middle + width / 2f, line, p)
        numerator?.let { p.color = it }
        canvas.drawText(n, middle, line - space, p)
    }

    private companion object {
        const val SCALE = 0.78f
    }
}
