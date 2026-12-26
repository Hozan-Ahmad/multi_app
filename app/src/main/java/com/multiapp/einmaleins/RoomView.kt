package com.multiapp.einmaleins

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Outline
import android.graphics.drawable.Drawable
import android.view.View
import android.view.ViewOutlineProvider
import android.widget.FrameLayout
import com.multiapp.einmaleins.Ui.avatar
import com.multiapp.einmaleins.Ui.dp

/** Das Zimmer mit seinen Möbeln und dem Tier in der Mitte, [widthPx] breit. */
@SuppressLint("ViewConstructor") // wird nur im Code erzeugt
class RoomView(context: Context, profile: Profile, room: Room, private val widthPx: Int) : FrameLayout(context) {
    private val unit = widthPx / Room.WIDTH.toFloat()

    /** Bilder in der Reihenfolge von hinten nach vorne; das Fenster liegt über der Tapete. */
    private val layers: List<Drawable> = buildList {
        add(load(R.drawable.room_base, 0, 0, Room.WIDTH, Room.HEIGHT))
        for (slot in RoomSlot.entries) {
            room.placed.firstOrNull { it.slot == slot }?.let { add(load(drawable(it), slot.x, slot.y, slot.width, slot.height)) }
            if (slot == RoomSlot.WALL) add(load(R.drawable.room_window, 0, 0, Room.WIDTH, Room.HEIGHT))
        }
    }

    init {
        setWillNotDraw(false)
        contentDescription = "${room.describe()}. ${Avatars.describe(profile.avatar, profile.outfit)}"
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_YES
        outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(view: View, outline: Outline) = outline.setRoundRect(0, 0, view.width, view.height, context.dp(24).toFloat())
        }
        clipToOutline = true
        val sizeDp = (ANIMAL * unit / resources.displayMetrics.density).toInt()
        val size = context.dp(sizeDp)
        addView(
            context.avatar(profile.avatar, sizeDp, profile.outfit).apply { importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS },
            LayoutParams(size, size).apply {
                leftMargin = (widthPx - size) / 2
                topMargin = (ANIMAL_Y * unit).toInt()
            },
        )
    }

    private fun load(res: Int, x: Int, y: Int, w: Int, h: Int): Drawable = context.getDrawable(res)!!.mutate().apply {
        setBounds((x * unit).toInt(), (y * unit).toInt(), ((x + w) * unit).toInt(), ((y + h) * unit).toInt())
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        fun exactly(size: Int) = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY)
        super.onMeasure(exactly(widthPx), exactly((Room.HEIGHT * unit).toInt()))
    }

    override fun onDraw(canvas: Canvas) = layers.forEach { it.draw(canvas) }

    companion object {
        private const val ANIMAL = 90
        private const val ANIMAL_Y = 150

        fun drawable(item: Furniture): Int = when (item) {
            Furniture.BASKET -> R.drawable.room_basket
            Furniture.BALL -> R.drawable.room_ball
            Furniture.FLOWER -> R.drawable.room_flower
            Furniture.LAMP -> R.drawable.room_lamp
            Furniture.ROUND_RUG -> R.drawable.room_round_rug
            Furniture.SUN_PICTURE -> R.drawable.room_sun_picture
            Furniture.STRIPES -> R.drawable.room_stripes
            Furniture.CACTUS -> R.drawable.room_cactus
            Furniture.TRAIN -> R.drawable.room_train
            Furniture.MOON_LAMP -> R.drawable.room_moon_lamp
            Furniture.RAINBOW_RUG -> R.drawable.room_rainbow_rug
            Furniture.MAP -> R.drawable.room_map
            Furniture.BED -> R.drawable.room_bed
            Furniture.BOOKSHELF -> R.drawable.room_bookshelf
            Furniture.STARS -> R.drawable.room_stars
            Furniture.AQUARIUM -> R.drawable.room_aquarium
            Furniture.SHIP_BED -> R.drawable.room_ship_bed
        }
    }
}
