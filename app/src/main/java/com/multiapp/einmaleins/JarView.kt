package com.multiapp.einmaleins

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

/** Das Familien-Glas mit seinen bunten Murmeln. */
@SuppressLint("ViewConstructor") // wird nur im Code erzeugt
class JarView(context: Context, private val family: Family) : View(context) {
    private val jar = context.getDrawable(R.drawable.jar)!!
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val radiusAndPlaces = Family.places(family.size)

    init {
        contentDescription = "Glas mit ${family.countText}"
    }

    override fun onDraw(canvas: Canvas) {
        val unit = minOf(width / JAR_WIDTH, height / JAR_HEIGHT)
        canvas.translate((width - JAR_WIDTH * unit) / 2, (height - JAR_HEIGHT * unit) / 2)
        canvas.scale(unit, unit)
        val (radius, places) = radiusAndPlaces
        places.take(family.shown).forEachIndexed { i, (x, y) ->
            // Bunt gemischt, damit keine Farbe zu einem Kind gehört.
            paint.color = COLORS[(i * 5 + i / 7) % COLORS.size]
            canvas.drawCircle(INNER_LEFT + x, INNER_TOP + y, radius * .94f, paint)
            paint.color = 0x99FFFFFF.toInt()
            canvas.drawCircle(INNER_LEFT + x - radius * .32f, INNER_TOP + y - radius * .34f, radius * .24f, paint)
        }
        jar.setBounds(0, 0, JAR_WIDTH.toInt(), JAR_HEIGHT.toInt())
        jar.draw(canvas)
    }

    private companion object {
        const val JAR_WIDTH = 200f
        const val JAR_HEIGHT = 220f
        const val INNER_LEFT = 26f
        const val INNER_TOP = 56f
        val COLORS = intArrayOf(
            0xFF2C6FD1.toInt(), 0xFFE0455A.toInt(), 0xFFF2B632.toInt(), 0xFF2FA08F.toInt(), 0xFF8A63D2.toInt(), 0xFFF28C28.toInt(), 0xFF4FB477.toInt(), 0xFFF06A9B.toInt(),
        )
    }
}
