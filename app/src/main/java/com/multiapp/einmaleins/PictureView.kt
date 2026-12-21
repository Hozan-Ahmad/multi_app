package com.multiapp.einmaleins

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.typeface

/** Zeichnet das Bild eines Erklär-Schritts: Punkte, getauschte Punkte, Äpfel auf Tellern, ein Zwanzigerfeld oder Zehner und Einer. */
class PictureView(context: Context, private val picture: Picture, private val color: Int) : View(context) {
    private val density = resources.displayMetrics.density
    private fun px(dp: Float) = dp * density
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val label = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = context.typeface(Font.TITLE_BOLD)
        textAlign = Paint.Align.CENTER
        textSize = px(30f)
        this.color = Ui.INK
    }

    init {
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    private fun heightDp(): Float = when (picture) {
        is Picture.Dots -> picture.rows * 38f
        is Picture.DotsSwap -> maxOf(picture.a, picture.b) * 27f
        is Picture.Plates -> 104f
        is Picture.Frame20 -> 2 * cellDp() + 12f
        is Picture.TensOnes -> 104f
        Picture.None -> 0f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), px(heightDp()).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        when (picture) {
            is Picture.Dots -> dots(canvas, width / 2f, 0f, picture.rows, picture.perRow, 28f, 10f)
            is Picture.DotsSwap -> {
                val d = 20f; val g = 7f
                val w1 = px(picture.b * (d + g)); val w2 = px(picture.a * (d + g)); val mid = px(48f)
                val left = (width - (w1 + mid + w2)) / 2f
                dots(canvas, left + w1 / 2f, 0f, picture.a, picture.b, d, g)
                canvas.drawText("=", left + w1 + mid / 2f, height / 2f + px(10f), label)
                dots(canvas, left + w1 + mid + w2 / 2f, 0f, picture.b, picture.a, d, g)
            }
            is Picture.Plates -> plates(canvas, picture)
            is Picture.Frame20 -> frame20(canvas, picture)
            is Picture.TensOnes -> tensOnes(canvas, picture)
            Picture.None -> Unit
        }
    }

    /** Links Stäbe aus 10 Würfeln, rechts die Einer in Spalten zu 5. */
    private fun tensOnes(canvas: Canvas, t: Picture.TensOnes) {
        val cube = px(10f); val step = px(17f); val one = px(16f); val oneStep = px(20f); val gap = px(20f); val top = px(2f)
        val shownTens = t.a / 10 + if (t.minus) 0 else t.b / 10
        val shownOnes = t.a % 10 + if (t.minus) 0 else t.b % 10
        val tensWidth = shownTens * step
        val left = (width - (tensWidth + gap + (shownOnes + 4) / 5 * oneStep)) / 2f
        fun box(x: Float, y: Float, size: Float, marked: Boolean) {
            fill.color = if (marked) color else Ui.DASH
            canvas.drawRect(x, y, x + size, y + size, fill)
            stroke.color = Ui.WHITE; stroke.strokeWidth = px(1.5f)
            canvas.drawRect(x, y, x + size, y + size, stroke)
        }
        fun cross(x: Float, y: Float, w: Float, h: Float) {
            stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
            canvas.drawLine(x, y + h, x + w, y, stroke)
        }
        for (i in 0 until shownTens) {
            val marked = i >= if (t.minus) shownTens - t.b / 10 else t.a / 10
            val x = left + i * step
            for (k in 0 until 10) box(x, top + k * cube, cube, marked)
            if (t.minus && marked) cross(x - px(2f), top, cube + px(4f), 10 * cube)
        }
        for (i in 0 until shownOnes) {
            val marked = i >= if (t.minus) shownOnes - t.b % 10 else t.a % 10
            val x = left + tensWidth + gap + i / 5 * oneStep
            val y = top + i % 5 * oneStep
            box(x, y, one, marked)
            if (t.minus && marked) cross(x, y, one, one)
        }
    }

    /** Kästchengröße des Zwanzigerfelds: höchstens 30dp, auf schmalen Handys kleiner. */
    private fun cellDp(): Float {
        val w = (if (width > 0) width else resources.displayMetrics.widthPixels - px(76f).toInt()) / density
        return minOf(30f, (w - FRAME_GAP_DP) / 10f)
    }

    private fun frame20(canvas: Canvas, f: Picture.Frame20) {
        val cell = px(cellDp()); val pad = cell * 0.12f; val gap = px(FRAME_GAP_DP)
        val left = (width - (10 * cell + gap)) / 2f
        for (i in 0 until 20) {
            val r = i / 10; val c = i % 10
            val x = left + c * cell + (if (c >= 5) gap else 0f)
            val y = px(6f) + r * cell
            val n = i + 1
            val inA = n <= f.a
            val marked = if (f.minus) inA && n > f.a - f.b else n > f.a && n <= f.a + f.b
            fill.color = Ui.WHITE
            canvas.drawRect(x, y, x + cell, y + cell, fill)
            stroke.color = Ui.LINE; stroke.strokeWidth = px(1.5f)
            canvas.drawRect(x, y, x + cell, y + cell, stroke)
            if (inA || marked) {
                fill.color = if (marked) color else Ui.DASH
                canvas.drawCircle(x + cell / 2f, y + cell / 2f, cell / 2f - pad, fill)
            }
            if (f.minus && marked) {
                stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
                canvas.drawLine(x + pad, y + cell - pad, x + cell - pad, y + pad, stroke)
            }
        }
    }

    private companion object {
        const val FRAME_GAP_DP = 8f
    }

    /** Punkte-Block, waagrecht um [cx] zentriert. */
    private fun dots(canvas: Canvas, cx: Float, top: Float, rows: Int, perRow: Int, dDp: Float, gapDp: Float) {
        val d = px(dDp); val step = px(dDp + gapDp)
        val left = cx - (perRow * step - px(gapDp)) / 2f
        fill.color = color
        for (r in 0 until rows) for (c in 0 until perRow) {
            canvas.drawCircle(left + c * step + d / 2f, top + r * step + d / 2f + px(gapDp) / 2f, d / 2f, fill)
        }
    }

    private fun plates(canvas: Canvas, p: Picture.Plates) {
        val gap = px(16f)
        val r = PictureLayout.plateRadius(width.toFloat(), p.plates, px(44f), gap)
        val k = r / px(44f) // Äpfel schrumpfen mit den Tellern
        val total = p.plates * 2 * r + (p.plates - 1) * gap
        val cy = px(52f)
        for (i in 0 until p.plates) {
            val cx = (width - total) / 2f + r + i * (2 * r + gap)
            fill.color = 0xFFF6F9FF.toInt()
            canvas.drawCircle(cx, cy, r, fill)
            stroke.color = if (i == p.highlight) color else Ui.LINE
            stroke.strokeWidth = px(if (i == p.highlight) 4f else 2.5f)
            canvas.drawCircle(cx, cy, r - stroke.strokeWidth / 2f, stroke)
            val cols = 2; val ar = px(11f) * k; val s = px(27f) * k
            for (k in 0 until p.perPlate) {
                val ax = cx + (k % cols - (cols - 1) / 2f) * s
                val ay = cy + (k / cols - ((p.perPlate - 1) / cols) / 2f) * s
                fill.color = color
                canvas.drawCircle(ax, ay, ar, fill)
                fill.color = Ui.GREEN
                canvas.drawCircle(ax + ar * 0.5f, ay - ar * 1.05f, ar * 0.35f, fill)
            }
        }
    }
}
