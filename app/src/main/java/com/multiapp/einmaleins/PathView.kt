package com.multiapp.einmaleins

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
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
 * Die Welt mit dem Weg aus 10 Feldern, der Truhe, dem Ziel und dem Tier des Kindes.
 * Gerechnet wird in den Maßen der Zeichnung (360 × 120, siehe tools/zeichnungen.py) und dann auf die Breite vergrößert.
 */
@SuppressLint("ViewConstructor") // wird nur im Code gebaut
class PathView(context: Context, world: World, profile: Profile) : FrameLayout(context) {
    private val scenery = picture(world.background)
    private val goal = picture(world.goal)
    private val chestClosed = picture(R.drawable.chest_closed)
    private val chestOpen = picture(R.drawable.chest_open)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        strokeCap = Paint.Cap.ROUND
    }

    /** So viele Felder sind schon abgehakt. */
    private var done = 0
    private var animalX = x(0)
    private var hop = 0f
    private var ground = ground(0)
    private var animator: ValueAnimator? = null

    private val animal = FrameLayout(context).apply {
        background = context.rounded(Ui.WHITE, ANIMAL_DP / 2)
        addView(context.avatar(profile.avatar, ANIMAL_DP - 4, profile.outfit), LayoutParams(dp(ANIMAL_DP - 4), dp(ANIMAL_DP - 4), Gravity.CENTER))
        pivotX = 0f
        pivotY = 0f
    }

    init {
        setBackground(context.rounded(Ui.LINE, 20))
        clipToOutline = true
        setWillNotDraw(false)
        addView(animal, LayoutParams(dp(ANIMAL_DP), dp(ANIMAL_DP)))
        // Vorgelesen wird nur „Feld 4 von 10“, nicht jedes einzelne Bild.
        animal.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
        place(0)
    }

    private fun dp(value: Int): Int = context.dp(value)
    private fun picture(res: Int): Drawable = context.getDrawable(res)!!
    private fun x(field: Int): Float = 24f + 25f * field

    /** Auf dem Truhen-Feld sitzt das Tier oben auf der Truhe, sonst würde es sie verdecken. */
    private fun ground(field: Int): Float = if (field == Adventure.CHEST) 84f else 94f

    /** Stellt das Tier ohne Bewegung auf [field]. */
    fun place(field: Int) {
        animator?.cancel()
        done = field
        animalX = x(field)
        ground = ground(field)
        hop = 0f
        contentDescription = label(field)
        placeAnimal()
        invalidate()
    }

    /** Das Tier hüpft weiter; sind Animationen am Handy ausgeschaltet, steht es sofort dort. */
    fun move(move: Move) {
        place(move.from)
        contentDescription = label(move.to)
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = if (move.jump) 480 else 300
            interpolator = LinearInterpolator()
            addUpdateListener {
                val t = it.animatedValue as Float
                animalX = x(move.from) + (x(move.to) - x(move.from)) * t
                ground = ground(move.from) + (ground(move.to) - ground(move.from)) * t
                hop = (if (move.jump) 26f else 12f) * sin(PI * t).toFloat()
                if (t == 1f) done = move.to
                placeAnimal()
                invalidate()
            }
            start()
        }
    }

    private fun placeAnimal() {
        val unit = width / WIDTH
        animal.scaleX = ANIMAL * unit / dp(ANIMAL_DP)
        animal.scaleY = animal.scaleX
        animal.translationX = (animalX - ANIMAL / 2) * unit
        animal.translationY = (ground - ANIMAL - hop) * unit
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
        canvas.draw(goal, 290f, 34f, 70f, 70f, unit)
        canvas.draw(if (done >= Adventure.CHEST) chestOpen else chestClosed, x(Adventure.CHEST) - 13f, 82f, 26f, 26f, unit)
        canvas.save()
        canvas.scale(unit, unit)
        fillPaint.color = START
        canvas.drawCircle(x(0), PATH_Y, 5f, fillPaint)
        for (field in 1 until Adventure.FIELDS) if (field != Adventure.CHEST) {
            val passed = field <= done
            fillPaint.color = if (passed) Ui.GREEN else Ui.WHITE
            canvas.drawCircle(x(field), PATH_Y, 8f, fillPaint)
            linePaint.color = if (passed) Ui.WHITE else RING
            canvas.drawCircle(x(field), PATH_Y, 8f, linePaint)
            if (passed) {
                canvas.drawLine(x(field) - 3.4f, 100.4f, x(field) - 1f, 103f, linePaint)
                canvas.drawLine(x(field) - 1f, 103f, x(field) + 3.6f, 98f, linePaint)
            }
        }
        canvas.restore()
    }

    private fun Canvas.draw(picture: Drawable, x: Float, y: Float, w: Float, h: Float, unit: Float) {
        picture.setBounds((x * unit).toInt(), (y * unit).toInt(), ((x + w) * unit).toInt(), ((y + h) * unit).toInt())
        picture.draw(this)
    }

    companion object {
        private const val WIDTH = 360f
        private const val HEIGHT = 120f
        private const val PATH_Y = 100f

        /** Durchmesser des Tiers in den Maßen der Zeichnung und die Größe, in der es gebaut wird. */
        private const val ANIMAL = 44f
        private const val ANIMAL_DP = 48
        private const val START = 0xFFDDBF85.toInt()
        private const val RING = 0xFF8A6D3B.toInt()

        fun label(field: Int): String = if (field >= Adventure.FIELDS) "Am Ziel" else "Feld $field von ${Adventure.FIELDS}"
    }
}
