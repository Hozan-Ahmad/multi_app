package com.multiapp.einmaleins

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.typeface

/** Zeichnet das Bild eines Erklär-Schritts: Punkte, getauschte Punkte oder Äpfel auf Tellern. */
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
            Picture.None -> Unit
        }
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
