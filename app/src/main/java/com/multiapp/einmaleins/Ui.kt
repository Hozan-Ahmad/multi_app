package com.multiapp.einmaleins

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.StateListDrawable
import android.text.Layout
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import kotlin.math.roundToInt

/** Farben, Schriften und Bausteine der Oberfläche (Entwurf „Mathe-Held“ aus Claude Design). */
object Ui {
    const val BG = 0xFFEEF4FF.toInt()
    const val INK = 0xFF1B2559.toInt()
    const val MUTED = 0xFF4C5785.toInt()
    const val LINE = 0xFFCBD8F5.toInt()
    const val DASH = 0xFF8DA2DB.toInt()
    const val TRACK = 0xFFD3DFF8.toInt()
    const val WHITE = Color.WHITE
    const val BLUE = 0xFF2C55E0.toInt()
    const val BLUE_EDGE = 0xFF1C3AA6.toInt()
    const val PINK = 0xFFC2257A.toInt()
    const val PINK_EDGE = 0xFF8C1656.toInt()
    const val YELLOW = 0xFFFFC53D.toInt()
    const val YELLOW_EDGE = 0xFFD9980A.toInt()
    const val PURPLE = 0xFF6C3FD1.toInt()
    const val PURPLE_EDGE = 0xFF4A2898.toInt()
    const val TEAL = 0xFF0B7285.toInt()
    const val TEAL_EDGE = 0xFF084F5C.toInt()
    const val SLATE = 0xFF46566E.toInt()
    const val SLATE_EDGE = 0xFF2E3A4C.toInt()
    const val OCHRE = 0xFF8A5A00.toInt()
    const val OCHRE_EDGE = 0xFF5E3D00.toInt()
    const val INDIGO = 0xFF4338A8.toInt()
    const val INDIGO_EDGE = 0xFF2C2476.toInt()
    const val VIOLET = 0xFF9B2C9B.toInt()
    const val VIOLET_EDGE = 0xFF6B1B6B.toInt()
    const val RUST = 0xFFA33B20.toInt()
    const val RUST_EDGE = 0xFF702512.toInt()
    const val SKY = 0xFF0369A1.toInt()
    const val SKY_EDGE = 0xFF034A72.toInt()
    const val OLIVE = 0xFF5B6B0F.toInt()
    const val OLIVE_EDGE = 0xFF3D4809.toInt()
    const val AMBER = 0xFFB04A00.toInt()
    const val AMBER_EDGE = 0xFF7A3300.toInt()
    const val GRASS = 0xFF3B6E22.toInt()
    const val GRASS_EDGE = 0xFF274B16.toInt()
    const val BERRY = 0xFF9F1239.toInt()
    const val BERRY_EDGE = 0xFF6B0C26.toInt()
    const val COCOA = 0xFF6F4E37.toInt()
    const val COCOA_EDGE = 0xFF4A3324.toInt()
    const val NAVY = 0xFF24457A.toInt()
    const val NAVY_EDGE = 0xFF162C50.toInt()
    const val PLUM = 0xFF6B2D5C.toInt()
    const val PLUM_EDGE = 0xFF451A3B.toInt()
    const val JUNGLE = 0xFF00755E.toInt()
    const val JUNGLE_EDGE = 0xFF004D3E.toInt()
    const val POPPY = 0xFFC4321A.toInt()
    const val POPPY_EDGE = 0xFF8A1F0E.toInt()
    const val MUSTARD = 0xFF756000.toInt()
    const val MUSTARD_EDGE = 0xFF4E4000.toInt()
    const val ORCHID = 0xFF8E2A9E.toInt()
    const val ORCHID_EDGE = 0xFF5F1A6B.toInt()
    const val BRICK = 0xFF9A4A1C.toInt()
    const val BRICK_EDGE = 0xFF673010.toInt()
    const val PETROL = 0xFF0F5E66.toInt()
    const val PETROL_EDGE = 0xFF083E44.toInt()
    const val LAKE = 0xFF2F5D8C.toInt()
    const val LAKE_EDGE = 0xFF1C3D61.toInt()
    const val TIDE = 0xFF00688B.toInt()
    const val TIDE_EDGE = 0xFF00435A.toInt()
    const val MAUVE = 0xFF93386B.toInt()
    const val MAUVE_EDGE = 0xFF632347.toInt()
    const val WINE = 0xFF7B2D3B.toInt()
    const val WINE_EDGE = 0xFF511B25.toInt()
    const val IRIS = 0xFF5B5FA8.toInt()
    const val IRIS_EDGE = 0xFF3C3F78.toInt()
    const val LILAC = 0xFF7A4B9A.toInt()
    const val LILAC_EDGE = 0xFF52306A.toInt()
    const val CLAY = 0xFF8F4A3C.toInt()
    const val CLAY_EDGE = 0xFF603025.toInt()
    const val MOSS = 0xFF4A6B4E.toInt()
    const val MOSS_EDGE = 0xFF304834.toInt()
    const val DENIM = 0xFF3D5A99.toInt()
    const val DENIM_EDGE = 0xFF293D69.toInt()
    const val POOL = 0xFF1F6F8B.toInt()
    const val POOL_EDGE = 0xFF134A5E.toInt()
    const val GRAPE = 0xFF5E4B8B.toInt()
    const val GRAPE_EDGE = 0xFF3F315F.toInt()
    const val CORAL = 0xFFB23A48.toInt()
    const val CORAL_EDGE = 0xFF7C2431.toInt()
    const val RASPBERRY = 0xFFA81E6C.toInt()
    const val RASPBERRY_EDGE = 0xFF6F1047.toInt()
    const val PINE = 0xFF2F6B45.toInt()
    const val PINE_EDGE = 0xFF1C4529.toInt()
    const val AUBERGINE = 0xFF5A2A7A.toInt()
    const val AUBERGINE_EDGE = 0xFF3A1850.toInt()
    const val SEA = 0xFF136F63.toInt()
    const val SEA_EDGE = 0xFF0A4740.toInt()
    const val GREEN = 0xFF1E7F4B.toInt()
    const val GREEN_EDGE = 0xFF125733.toInt()
    const val GREEN_LIGHT = 0xFFD6F5E3.toInt()
    const val ORANGE = 0xFFE8590C.toInt()
    const val ORANGE_LIGHT = 0xFFFFE8D9.toInt()
    const val ORANGE_TEXT = 0xFF7A2E00.toInt()
    const val HINT_BG = 0xFFFFF0C7.toInt()

    /** Erkennungsfarbe der Rechenart und ihre dunklere Kante. */
    fun color(op: Op): Int = when (op) { Op.DIVIDE -> PINK; Op.PLUS_MINUS -> PURPLE; Op.PLUS_MINUS_100 -> TEAL; Op.PLUS_MINUS_1000 -> RUST
        Op.GEOMETRY -> SLATE; Op.LENGTHS -> OCHRE; Op.DECIMALS -> INDIGO; Op.DECIMAL_CALC -> VIOLET; Op.FRACTIONS -> SKY; Op.FRACTION_CALC -> CORAL; Op.MIXED_NUMBERS -> RASPBERRY; Op.RATIO -> PINE; Op.CIRCLE -> AUBERGINE; Op.CYLINDER -> SEA; Op.PERCENT -> OLIVE; Op.CLOCK -> AMBER; Op.MONEY -> GRASS; Op.AREA -> BERRY; Op.METERS -> COCOA; Op.NEGATIVES -> NAVY; Op.PYTHAGORAS -> PLUM; Op.COMPARE -> JUNGLE; Op.DOUBLES -> POPPY; Op.REMAINDER -> MUSTARD; Op.LARGE_NUMBERS -> ORCHID; Op.WRITTEN_TIMES -> BRICK; Op.WRITTEN_DIVIDE -> PETROL; Op.WEIGHTS -> LAKE; Op.SHAPES -> TIDE; Op.CALENDAR -> MAUVE; Op.ROMAN -> WINE; Op.ANGLES -> IRIS; Op.EQUATIONS -> LILAC; Op.DATA -> CLAY; Op.DIVISIBILITY -> MOSS; Op.POWERS -> DENIM; Op.VOLUME -> POOL; Op.EVERYDAY -> GRAPE; Op.MULTIPLY -> BLUE }
    fun edge(op: Op): Int = when (op) { Op.DIVIDE -> PINK_EDGE; Op.PLUS_MINUS -> PURPLE_EDGE; Op.PLUS_MINUS_100 -> TEAL_EDGE; Op.PLUS_MINUS_1000 -> RUST_EDGE
        Op.GEOMETRY -> SLATE_EDGE; Op.LENGTHS -> OCHRE_EDGE; Op.DECIMALS -> INDIGO_EDGE; Op.DECIMAL_CALC -> VIOLET_EDGE; Op.FRACTIONS -> SKY_EDGE; Op.FRACTION_CALC -> CORAL_EDGE; Op.MIXED_NUMBERS -> RASPBERRY_EDGE; Op.RATIO -> PINE_EDGE; Op.CIRCLE -> AUBERGINE_EDGE; Op.CYLINDER -> SEA_EDGE; Op.PERCENT -> OLIVE_EDGE; Op.CLOCK -> AMBER_EDGE; Op.MONEY -> GRASS_EDGE; Op.AREA -> BERRY_EDGE; Op.METERS -> COCOA_EDGE; Op.NEGATIVES -> NAVY_EDGE; Op.PYTHAGORAS -> PLUM_EDGE; Op.COMPARE -> JUNGLE_EDGE; Op.DOUBLES -> POPPY_EDGE; Op.REMAINDER -> MUSTARD_EDGE; Op.LARGE_NUMBERS -> ORCHID_EDGE; Op.WRITTEN_TIMES -> BRICK_EDGE; Op.WRITTEN_DIVIDE -> PETROL_EDGE; Op.WEIGHTS -> LAKE_EDGE; Op.SHAPES -> TIDE_EDGE; Op.CALENDAR -> MAUVE_EDGE; Op.ROMAN -> WINE_EDGE; Op.ANGLES -> IRIS_EDGE; Op.EQUATIONS -> LILAC_EDGE; Op.DATA -> CLAY_EDGE; Op.DIVISIBILITY -> MOSS_EDGE; Op.POWERS -> DENIM_EDGE; Op.VOLUME -> POOL_EDGE; Op.EVERYDAY -> GRAPE_EDGE; Op.MULTIPLY -> BLUE_EDGE }
    fun symbol(op: Op): Int = when (op) { Op.DIVIDE -> R.drawable.ic_divide; Op.PLUS_MINUS, Op.PLUS_MINUS_100, Op.PLUS_MINUS_1000 -> R.drawable.ic_plus
        Op.GEOMETRY -> R.drawable.ic_normal; Op.LENGTHS -> R.drawable.ic_ruler; Op.DECIMALS -> R.drawable.ic_numberline; Op.DECIMAL_CALC -> R.drawable.ic_calc; Op.FRACTIONS -> R.drawable.ic_fraction; Op.FRACTION_CALC -> R.drawable.ic_fraction_calc; Op.MIXED_NUMBERS -> R.drawable.ic_mixed; Op.RATIO -> R.drawable.ic_map; Op.CIRCLE -> R.drawable.ic_circle; Op.CYLINDER -> R.drawable.ic_cylinder; Op.PERCENT -> R.drawable.ic_percent; Op.CLOCK -> R.drawable.ic_clock; Op.MONEY -> R.drawable.ic_euro; Op.AREA -> R.drawable.ic_area; Op.METERS -> R.drawable.ic_meter; Op.NEGATIVES -> R.drawable.ic_thermo; Op.PYTHAGORAS -> R.drawable.ic_triangle; Op.COMPARE -> R.drawable.ic_compare; Op.DOUBLES -> R.drawable.ic_double; Op.REMAINDER -> R.drawable.ic_remainder; Op.LARGE_NUMBERS -> R.drawable.ic_big; Op.WRITTEN_TIMES -> R.drawable.ic_written; Op.WRITTEN_DIVIDE -> R.drawable.ic_long_divide; Op.WEIGHTS -> R.drawable.ic_weight; Op.SHAPES -> R.drawable.ic_shapes; Op.CALENDAR -> R.drawable.ic_calendar; Op.ROMAN -> R.drawable.ic_roman; Op.ANGLES -> R.drawable.ic_angle; Op.EQUATIONS -> R.drawable.ic_equation; Op.DATA -> R.drawable.ic_data; Op.DIVISIBILITY -> R.drawable.ic_divisor; Op.POWERS -> R.drawable.ic_power; Op.VOLUME -> R.drawable.ic_cuboid; Op.EVERYDAY -> R.drawable.ic_cart; Op.MULTIPLY -> R.drawable.ic_times }

    /** Gibt die Rechenart an den nächsten Bildschirm weiter. */
    fun Intent.withOp(op: Op): Intent = putExtra(EXTRA_OP, op.name)
    val Intent.op: Op get() = Op.entries.firstOrNull { it.name == getStringExtra(EXTRA_OP) } ?: Op.MULTIPLY
    private const val EXTRA_OP = "op"

    // --- Schriften (liegen in assets/fonts, damit sie auch auf Android 7 laufen) ---

    enum class Font(val file: String) {
        TITLE("fredoka_semibold"), TITLE_BOLD("fredoka_bold"), BODY("nunito_bold"), BODY_BOLD("nunito_extrabold")
    }

    private val fonts = HashMap<Font, Typeface>()

    fun Context.typeface(f: Font): Typeface = fonts.getOrPut(f) {
        runCatching { Typeface.createFromAsset(applicationContext.assets, "fonts/${f.file}.ttf") }
            .getOrDefault(Typeface.DEFAULT_BOLD)
    }

    // --- Maße und Flächen ---

    fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    fun Context.rounded(color: Int, radiusDp: Int = 20): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radiusDp).toFloat()
        }

    fun Context.outlined(fill: Int, stroke: Int, strokeDp: Int, radiusDp: Int): GradientDrawable =
        rounded(fill, radiusDp).apply { setStroke(dp(strokeDp), stroke) }

    fun Context.dashed(radiusDp: Int = 24): GradientDrawable =
        rounded(Color.TRANSPARENT, radiusDp).apply { setStroke(dp(3), DASH, dp(9).toFloat(), dp(6).toFloat()) }

    /** Fläche mit dunklerer Kante unten – sieht aus wie ein Baustein; gedrückt rutscht sie nach unten. */
    fun Context.chunky(face: Int, edge: Int, radiusDp: Int = 22, depthDp: Int = 6, pressable: Boolean = true): Drawable {
        val depth = dp(depthDp)
        fun layer(pressed: Boolean) = LayerDrawable(arrayOf(rounded(edge, radiusDp), rounded(face, radiusDp))).apply {
            if (pressed) setLayerInset(1, 0, depth * 2 / 3, 0, depth / 3) else setLayerInset(1, 0, 0, 0, depth)
        }
        if (!pressable) return layer(false)
        return StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), layer(true))
            addState(intArrayOf(), layer(false))
        }
    }

    // --- Bausteine ---

    fun Context.column(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(dp(20), dp(28), dp(20), dp(32))
    }

    fun Context.row(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }

    /** Ganzer Bildschirm: scrollt, falls das Handy kleiner ist. */
    fun Context.screen(content: View): ScrollView = ScrollView(this).apply {
        setBackgroundColor(BG)
        isFillViewport = true
        addView(content)
    }

    fun Context.text(
        value: CharSequence,
        sizeSp: Float,
        face: Font = Font.BODY,
        color: Int = INK,
        center: Boolean = true,
    ): TextView = TextView(this).apply {
        text = value
        textSize = sizeSp
        typeface = typeface(face)
        setTextColor(color)
        gravity = if (center) Gravity.CENTER else Gravity.START or Gravity.CENTER_VERTICAL
    }

    /** Bild in fester Größe; einfarbige Symbole werden mit [tint] eingefärbt. */
    fun Context.icon(res: Int, sizeDp: Int, tint: Int? = null): ImageView = ImageView(this).apply {
        setImageResource(res)
        scaleType = ImageView.ScaleType.FIT_CENTER
        if (tint != null) imageTintList = ColorStateList.valueOf(tint)
        importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

    /** Drückbare Fläche, in die man Bild und Text legt. */
    fun Context.pressable(face: Int, edge: Int, radiusDp: Int = 22, onClick: (View) -> Unit): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            background = chunky(face, edge, radiusDp)
            isClickable = true
            isFocusable = true
            setPadding(dp(16), dp(10), dp(16), dp(16))
            setOnClickListener(onClick)
        }

    fun Context.bigButton(
        title: String,
        face: Int,
        edge: Int,
        fg: Int = WHITE,
        iconRes: Int? = null,
        heightDp: Int = 64,
        sizeSp: Float = 21f,
        onClick: (View) -> Unit,
    ): LinearLayout = pressable(face, edge, 22, onClick).apply {
        minimumHeight = dp(heightDp + 6)
        if (iconRes != null) addView(icon(iconRes, 26, fg).apply {
            (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(12)
        })
        addView(text(title, sizeSp, Font.TITLE, fg))
    }

    /** Kleiner weißer Knopf nur mit Bild (Zurück, Einstellungen, Schließen). */
    fun Context.iconButton(res: Int, description: String, onClick: (View) -> Unit): LinearLayout =
        pressable(WHITE, LINE, 16, onClick).apply {
            setPadding(0, 0, 0, dp(6))
            contentDescription = description
            addView(icon(res, 26, INK))
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(54))
        }

    /** Kopfzeile mit Zurück-Knopf und Titel. */
    fun Context.header(title: String, color: Int, onBack: () -> Unit): LinearLayout = row().apply {
        addView(iconButton(R.drawable.ic_back, "Zurück") { onBack() })
        addView(
            // Trennstellen (\u00AD) in langen Titeln gelten nur mit eingeschalteter Silbentrennung.
            text(title, 28f, Font.TITLE, color, center = false).apply { hyphenationFrequency = Layout.HYPHENATION_FREQUENCY_NORMAL },
            LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(14) },
        )
    }

    /** Weiße Karte mit heller Kante. */
    fun Context.card(radiusDp: Int = 24, vertical: Boolean = true): LinearLayout = LinearLayout(this).apply {
        orientation = if (vertical) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
        gravity = if (vertical) Gravity.CENTER_HORIZONTAL else Gravity.CENTER_VERTICAL
        background = chunky(WHITE, LINE, radiusDp, 5, pressable = false)
        setPadding(dp(18), dp(16), dp(18), dp(21))
    }

    fun Context.stars(count: Int, sizeDp: Int, gapDp: Int = 2): LinearLayout = row().apply {
        gravity = Gravity.CENTER
        contentDescription = "$count von 3 Sternen"
        for (i in 0 until 3) addView(icon(if (i < count) R.drawable.star_on else R.drawable.star_off, sizeDp).apply {
            if (i > 0) (layoutParams as LinearLayout.LayoutParams).marginStart = dp(gapDp)
        })
    }

    /** Fortschrittsbalken; [fraction] zwischen 0 und 1. */
    fun Context.bar(fraction: Float, fill: Int): LinearLayout = LinearLayout(this).apply {
        background = rounded(TRACK, 9)
        val f = fraction.coerceIn(0f, 1f)
        addView(View(context).apply { background = rounded(fill, 9) }, LinearLayout.LayoutParams(0, dp(18), f))
        addView(View(context), LinearLayout.LayoutParams(0, dp(18), 1f - f))
    }

    /** Das Tier eines Kindes, angezogen und so groß, wie es schon gewachsen ist. */
    fun Context.avatar(profile: Profile, sizeDp: Int): FrameLayout = avatar(profile.avatar, sizeDp, profile.outfit, profile.growth)

    /** Tierbild in einem farbigen Kreis, mit [outfit]: Zuhause und Umhang hinter dem Tier, Brille und Hut davor. */
    fun Context.avatar(avatar: String, sizeDp: Int, outfit: Set<Item> = emptySet(), growth: Growth = Growth.BIG): FrameLayout {
        val look = Avatars.look(avatar)
        fun worn(slot: Slot) = outfit.firstOrNull { it.slot == slot }
        return FrameLayout(this).apply {
            contentDescription = Avatars.describe(avatar, outfit)
            addView(circle(sizeDp, look.background, listOfNotNull(worn(Slot.HOME), worn(Slot.CAPE))))
            val animal = (dp(sizeDp) * growth.size).roundToInt()
            addView(icon(look.drawable, 0), FrameLayout.LayoutParams(animal, animal, Gravity.CENTER))
            worn(Slot.EYES)?.let { addWear(it, look.eyes, 32f, sizeDp, growth.size) }
            worn(Slot.HEAD)?.let { addWear(it, look.head, 60f, sizeDp, growth.size) }
            val front = when (growth) {
                Growth.BABY -> R.drawable.growth_baby
                Growth.STRONG -> R.drawable.growth_strong
                Growth.HERO -> R.drawable.growth_hero
                Growth.CHILD, Growth.BIG -> null
            }
            if (front != null) addView(icon(front, sizeDp), FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp)))
            layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
        }
    }

    /** Farbiger Kreis, in den Bilder in voller Größe rund hineingeschnitten werden. */
    private fun Context.circle(sizeDp: Int, color: Int, items: List<Item>): FrameLayout = FrameLayout(this).apply {
        background = rounded(color, (sizeDp + 1) / 2)
        clipToOutline = true
        for (item in items) addView(icon(Avatars.drawable(item), sizeDp), FrameLayout.LayoutParams(dp(sizeDp), dp(sizeDp)))
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

    /** Setzt Brille oder Hut so, dass der Punkt (32, [pivotY]) des Bildes auf [anchor] liegt. */
    private fun FrameLayout.addWear(item: Item, anchor: Avatars.Anchor, pivotY: Float, sizeDp: Int, share: Float) {
        val unit = context.dp(sizeDp) * share / 64 // ein Punkt des Tierbilds in Pixeln
        val edge = context.dp(sizeDp) * (1 - share) / 2
        val side = 64 * unit * anchor.scale
        addView(context.icon(Avatars.drawable(item), 0).apply {
            pivotX = side / 2
            this.pivotY = side * pivotY / 64
            rotation = anchor.degrees
        }, FrameLayout.LayoutParams(side.roundToInt(), side.roundToInt(), Gravity.TOP or Gravity.LEFT).apply {
            leftMargin = (edge + anchor.x * unit - side / 2).roundToInt()
            topMargin = (edge + anchor.y * unit - side * pivotY / 64).roundToInt()
        })
    }

    /** Ein einzelnes Teil als Bild, z. B. im Kleiderschrank. */
    fun Context.itemPicture(item: Item, sizeDp: Int): View =
        if (item.slot == Slot.HOME || item.slot == Slot.CAPE) circle(sizeDp, BG, listOf(item))
        else icon(Avatars.drawable(item), sizeDp).apply {
            // Brille und Hut füllen ihr Bild nicht aus (Hüte sitzen unten): vergrößern und in die Mitte rücken.
            scaleX = 1.45f
            scaleY = 1.45f
            if (item.slot == Slot.HEAD) translationY = -dp(sizeDp) * 1.45f * 13 / 64
        }

    /** Sticker eines Abenteuers: das Ziel der Welt in einem Kreis; blass, solange er nicht gesammelt ist. */
    fun Context.sticker(world: World, sizeDp: Int, collected: Boolean = true): View = FrameLayout(this).apply {
        background = outlined(0xFFFFF0C7.toInt(), WHITE, 3, (sizeDp + 1) / 2)
        addView(icon(world.goal, 0), FrameLayout.LayoutParams(dp(sizeDp * 5 / 8), dp(sizeDp * 5 / 8), Gravity.CENTER))
        if (!collected) alpha = 0.4f
        layoutParams = LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp))
    }

    /** Ordnet [cells] in Zeilen mit [columns] gleich breiten Spalten an. */
    fun Context.grid(columns: Int, cells: List<View>, gapDp: Int, rowGapDp: Int, cellHeightDp: Int? = null): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            cells.chunked(columns).forEachIndexed { r, group ->
                val line = LinearLayout(context)
                for (c in 0 until columns) {
                    val cell = group.getOrNull(c) ?: View(context)
                    line.addView(cell, LinearLayout.LayoutParams(0, cellHeightDp?.let { dp(it) } ?: LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                        if (c > 0) marginStart = dp(gapDp)
                    })
                }
                addView(line, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    if (r > 0) topMargin = dp(rowGapDp)
                })
            }
        }

    /** Tagesziel-Karte: zwei Balken für die Runden und die Serie mit Flamme. */
    fun Context.goalCard(rounds: Int, streakLine: String): LinearLayout = card().apply {
        gravity = Gravity.START
        addView(row().apply {
            addView(text("Tagesziel", 17f, Font.BODY_BOLD, center = false), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            addView(text("${rounds.coerceAtMost(DailyGoal.GOAL)} von ${DailyGoal.GOAL} Runden", 17f, Font.BODY_BOLD))
        }, fullWidth(0))
        addView(row().apply {
            for (i in 0 until DailyGoal.GOAL) {
                addView(View(context).apply { background = rounded(if (i < rounds) GREEN else TRACK, 7) },
                    LinearLayout.LayoutParams(0, dp(14), 1f).apply { if (i > 0) marginStart = dp(8) })
            }
        }, fullWidth(12))
        addView(row().apply {
            addView(icon(R.drawable.flame, 26))
            addView(text(streakLine, 16f, center = false), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(8) })
        }, fullWidth(12))
    }

    /** LayoutParams: volle Breite mit Abstand nach oben. */
    fun Context.fullWidth(topDp: Int = 12): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(topDp) }

    /** LayoutParams: eigene Größe mit Abstand nach oben. */
    fun Context.wrap(topDp: Int = 0): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            .apply { topMargin = dp(topDp) }
}
