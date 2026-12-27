package com.multiapp.einmaleins

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.Drawable
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.dp
import com.multiapp.einmaleins.Ui.rounded
import kotlin.math.PI
import kotlin.math.sin

/**
 * Die Insel mit dem Weg zum Schatz und dem Tier des Kindes.
 * Gerechnet wird in den Maßen der Zeichnung (360 × 220, siehe MAP_STATIONS in tools/zeichnungen.py).
 */
@SuppressLint("ViewConstructor") // wird nur im Code gebaut
class TreasureView(context: Context, private val map: TreasureMap, profile: Profile) : FrameLayout(context) {
    private val scenery = picture(
        when (map.island) {
            Island.PALM -> R.drawable.map_palm
            Island.VOLCANO -> R.drawable.map_volcano
            Island.SNOW -> R.drawable.map_snow
        },
    )
    private val chestClosed = picture(R.drawable.chest_closed)
    private val chestOpen = picture(R.drawable.chest_open)
    private val coin = picture(R.drawable.coin)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
    }
    private val dashes = DashPathEffect(floatArrayOf(7f, 6f), 0f)
    private val paths = BENDS.mapIndexed { i, (bx, by) ->
        Path().apply {
            moveTo(STATIONS[i].first, STATIONS[i].second)
            quadTo(bx, by, STATIONS[i + 1].first, STATIONS[i + 1].second)
        }
    }

    /** Wo das Tier gerade ist: 2,5 heißt mitten auf dem Weg von Feld 2 zu Feld 3. */
    private var position = map.step.toFloat()
    private var animator: ValueAnimator? = null

    private val animal = FrameLayout(context).apply {
        background = context.rounded(Ui.WHITE, ANIMAL_DP / 2)
        addView(context.avatar(profile, ANIMAL_DP - 4), LayoutParams(dp(ANIMAL_DP - 4), dp(ANIMAL_DP - 4), Gravity.CENTER))
        pivotX = 0f
        pivotY = 0f
    }

    init {
        setBackground(context.rounded(Ui.LINE, 24))
        clipToOutline = true
        setWillNotDraw(false)
        addView(animal, LayoutParams(dp(ANIMAL_DP), dp(ANIMAL_DP)))
        // Vorgelesen wird nur, wo das Tier steht, nicht jedes einzelne Bild.
        animal.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        contentDescription = map.describe()
    }

    private fun dp(value: Int): Int = context.dp(value)
    private fun picture(res: Int): Drawable = context.getDrawable(res)!!

    /** Zeigt den letzten Schritt; sind Animationen am Handy ausgeschaltet, steht das Tier sofort dort. */
    fun playLastStep(onArrived: () -> Unit) {
        if (map.step == 0) return
        position = map.step - 1f
        var arrived = false
        animator = ValueAnimator.ofFloat(map.step - 1f, map.step.toFloat()).apply {
            startDelay = 500
            duration = 1400
            interpolator = LinearInterpolator()
            addUpdateListener {
                position = it.animatedValue as Float
                placeAnimal()
                invalidate()
                if (it.animatedFraction >= 1f && !arrived) {
                    arrived = true
                    onArrived()
                }
            }
            start()
        }
    }

    private fun placeAnimal() {
        val unit = width / WIDTH
        val from = position.toInt().coerceAtMost(TreasureMap.STEPS - 1)
        val t = position - from
        fun along(a: Float, bend: Float, b: Float) = (1 - t) * (1 - t) * a + 2 * (1 - t) * t * bend + t * t * b
        val x = along(STATIONS[from].first, BENDS[from].first, STATIONS[from + 1].first)
        // Beim Schatz sitzt das Tier links neben der Truhe, sonst würde es sie verdecken.
        val aside = if (from == TreasureMap.STEPS - 1) t * CHEST_ASIDE else 0f
        val y = along(STATIONS[from].second, BENDS[from].second, STATIONS[from + 1].second)
        val hop = 9f * sin(PI * ((t * HOPS) % 1f)).toFloat()
        animal.scaleX = ANIMAL * unit / dp(ANIMAL_DP)
        animal.scaleY = animal.scaleX
        animal.translationX = (x - aside - ANIMAL / 2) * unit
        animal.translationY = (y - ANIMAL - 2f - hop) * unit
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val height = (MeasureSpec.getSize(widthMeasureSpec) * HEIGHT / WIDTH).toInt()
        super.onMeasure(widthMeasureSpec, MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY))
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        placeAnimal()
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        val unit = width / WIDTH
        canvas.draw(scenery, 0f, 0f, WIDTH, HEIGHT, unit)
        canvas.save()
        canvas.scale(unit, unit)
        linePaint.strokeWidth = 3.5f
        linePaint.pathEffect = dashes
        paths.forEachIndexed { i, path ->
            linePaint.color = if (position >= i + 1) RED else BROWN
            canvas.drawPath(path, linePaint)
        }
        linePaint.strokeWidth = 2f
        linePaint.pathEffect = null
        for (field in 1 until TreasureMap.STEPS) {
            val (x, y) = STATIONS[field]
            val passed = position >= field
            if (field == TreasureMap.SMALL && !passed) continue
            fillPaint.color = if (passed) Ui.GREEN else Ui.WHITE
            canvas.drawCircle(x, y, 9f, fillPaint)
            linePaint.color = if (passed) Ui.WHITE else BROWN
            canvas.drawCircle(x, y, 9f, linePaint)
            if (passed) {
                canvas.drawLine(x - 3.8f, y + 0.4f, x - 1.1f, y + 3.3f, linePaint)
                canvas.drawLine(x - 1.1f, y + 3.3f, x + 4f, y - 2.4f, linePaint)
            }
        }
        canvas.restore()
        val (smallX, smallY) = STATIONS[TreasureMap.SMALL]
        if (position < TreasureMap.SMALL) canvas.draw(coin, smallX - 12f, smallY - 12f, 24f, 24f, unit)
        val (chestX, chestY) = STATIONS[TreasureMap.STEPS]
        canvas.draw(if (position >= TreasureMap.STEPS) chestOpen else chestClosed, chestX - 26f, chestY - 36f, 52f, 52f, unit)
    }

    private fun Canvas.draw(picture: Drawable, x: Float, y: Float, w: Float, h: Float, unit: Float) {
        picture.setBounds((x * unit).toInt(), (y * unit).toInt(), ((x + w) * unit).toInt(), ((y + h) * unit).toInt())
        picture.draw(this)
    }

    private companion object {
        const val WIDTH = 360f
        const val HEIGHT = 220f

        /** Strand, Felder 1 bis 4 und die Truhe; dazwischen die Bögen des Wegs. */
        val STATIONS = listOf(42f to 186f, 112f to 176f, 182f to 190f, 246f to 158f, 190f to 112f, 288f to 84f)
        val BENDS = listOf(78f to 164f, 148f to 196f, 226f to 188f, 222f to 124f, 232f to 76f)

        /** Durchmesser des Tiers in den Maßen der Zeichnung und die Größe, in der es gebaut wird. */
        const val ANIMAL = 46f
        const val ANIMAL_DP = 60
        const val HOPS = 3
        const val CHEST_ASIDE = 46f
        const val BROWN = 0xFF8A6D3B.toInt()
        const val RED = 0xFFD92D3A.toInt()
    }
}
