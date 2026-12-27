package com.multiapp.einmaleins

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View
import com.multiapp.einmaleins.Ui.Font
import com.multiapp.einmaleins.Ui.typeface

/** Zeichnet das Bild eines Erklär-Schritts: Punkte, getauschte Punkte, Äpfel auf Tellern, ein Zwanzigerfeld, Zehner und Einer (auch mit Hundertern), Brüche, zwei Punktgruppen, Hunderterfeld, Uhr, Geld, Rechtecke, Lineal, Thermometer, rechtwinkliges Dreieck, Zahlenstrahl oder Geraden. */
class PictureView(context: Context, private val picture: Picture, private val color: Int, scale: Float = 1f) : View(context) {
    private val density = resources.displayMetrics.density * scale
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
        is Picture.HundredsTensOnes -> 68f
        is Picture.FractionShape -> if (picture.round) 150f else 64f
        is Picture.TwoBars -> 92f
        is Picture.MixedCircles -> 62f
        is Picture.MapRoute -> 132f
        is Picture.Cylinder -> 98f
        is Picture.CylinderNet -> 122f
        is Picture.CircleShape -> if (picture.part == 1) 94f else 92f
        is Picture.Shared -> 82f
        is Picture.PlaceTable -> 86f
        is Picture.WrittenTimes -> 112f
        is Picture.WrittenDivide -> 126f
        is Picture.Scale -> 118f
        Picture.Week -> 56f
        is Picture.Cuboid -> if (picture.cubes) 112f else 126f
        is Picture.Bars -> 124f
        is Picture.Balls -> (picture.colored + picture.pale + 7) / 8 * 34f + 2f
        is Picture.Angles -> if (picture.items.size == 1) 124f else 104f
        is Picture.SideAngles -> 112f
        is Picture.AngleTriangle -> 124f
        is Picture.Cards -> 92f
        Picture.Months -> 112f
        is Picture.Shapes -> shapeRows(picture).size * (if (picture.items.size == 1) 104f else 58f) + if (picture.numbered) 26f else 0f
        is Picture.TwoGroups -> maxOf((maxOf(picture.left, picture.right) + 4) / 5 * 26f, 56f) + 4f
        is Picture.HundredGrid -> 158f
        is Picture.Clock -> 172f
        is Picture.AreaGrid -> picture.rows * 18f + 8f
        is Picture.Rectangle -> 96f
        is Picture.Ruler -> 84f
        is Picture.Thermometer -> 126f
        is Picture.RightTriangle -> 116f
        is Picture.Money -> moneyRows(picture).size * 54f + 2f
        is Picture.NumberLine -> 92f
        is Picture.TwoLines -> 160f
        is Picture.ThreeDistances -> 170f
        is Picture.DistanceGrid -> GRID_ROWS * GRID_DP + 4f
        Picture.None -> 0f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), px(heightDp()).toInt() + paddingTop)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.translate(0f, paddingTop.toFloat())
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
            is Picture.HundredsTensOnes -> hundredsTensOnes(canvas, picture)
            is Picture.FractionShape -> if (picture.round) pie(canvas, width / 2f, px(75f), px(70f), picture) else {
                bar(canvas, px(6f), px(52f), picture.parts, picture.first, color, picture.second)
            }
            is Picture.MapRoute -> mapRoute(canvas, picture)
            is Picture.Cylinder -> cylinder(canvas, picture)
            is Picture.CylinderNet -> cylinderNet(canvas)
            is Picture.CircleShape -> circleShape(canvas, picture)
            is Picture.MixedCircles -> {
                val count = picture.whole + 1
                val step = px(MIXED_DP + 11f)
                val first = width / 2f - step * (count - 1) / 2f
                for (i in 0 until count) {
                    pie(canvas, first + i * step, px(31f), px(MIXED_DP / 2f), Picture.FractionShape(picture.d, if (i < picture.whole) picture.d else picture.n))
                }
            }
            is Picture.TwoBars -> {
                bar(canvas, px(4f), px(36f), picture.d1, picture.n1, color)
                bar(canvas, px(52f), px(36f), picture.d2, picture.n2, Ui.PINK)
            }
            is Picture.TwoGroups -> twoGroups(canvas, picture)
            is Picture.Shared -> shared(canvas, picture)
            is Picture.PlaceTable -> placeTable(canvas, picture)
            is Picture.WrittenTimes -> writtenTimes(canvas, picture)
            is Picture.WrittenDivide -> writtenDivide(canvas, picture)
            is Picture.Scale -> scale(canvas, picture)
            is Picture.Shapes -> shapes(canvas, picture)
            Picture.Week -> week(canvas)
            is Picture.Cuboid -> cuboid(canvas, picture)
            is Picture.Bars -> bars(canvas, picture)
            is Picture.Balls -> balls(canvas, picture)
            is Picture.Angles -> angles(canvas, picture)
            is Picture.SideAngles -> sideAngles(canvas, picture)
            is Picture.AngleTriangle -> angleTriangle(canvas, picture)
            is Picture.Cards -> cards(canvas, picture)
            Picture.Months -> months(canvas)
            is Picture.HundredGrid -> {
                val cell = px(15f); val size = px(13.5f); val left = (width - 10 * cell) / 2f
                for (i in 0 until 100) {
                    fill.color = if (i < picture.filled) color else Ui.TRACK
                    val x = left + i % 10 * cell; val y = px(4f) + i / 10 * cell
                    canvas.drawRect(x, y, x + size, y + size, fill)
                }
            }
            is Picture.Clock -> clock(canvas, picture)
            is Picture.AreaGrid -> areaGrid(canvas, picture)
            is Picture.Rectangle -> rectangle(canvas, picture)
            is Picture.Ruler -> ruler(canvas, picture)
            is Picture.Thermometer -> thermometer(canvas, picture)
            is Picture.RightTriangle -> rightTriangle(canvas, picture)
            is Picture.Money -> money(canvas, picture)
            is Picture.NumberLine -> numberLine(canvas, picture)
            is Picture.TwoLines -> twoLines(canvas, picture)
            is Picture.ThreeDistances -> threeDistances(canvas, picture)
            is Picture.DistanceGrid -> distanceGrid(canvas, picture)
            Picture.None -> Unit
        }
    }

    private fun line(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, c: Int, widthDp: Float) {
        stroke.color = c; stroke.strokeWidth = px(widthDp)
        canvas.drawLine(x1, y1, x2, y2, stroke)
    }

    private fun name(canvas: Canvas, s: String, x: Float, y: Float, c: Int = Ui.INK, sizeDp: Float = 22f) {
        label.color = c; label.textSize = px(sizeDp)
        canvas.drawText(s, x, y - (label.ascent() + label.descent()) / 2f, label)
    }

    /** Die Beschriftung steht rechts neben dem Kreis, auf der Höhe der eingezeichneten Strecke. */
    private fun circleShape(canvas: Canvas, c: Picture.CircleShape) {
        val r = px(if (c.part == 1) 42f else 76f)
        label.textSize = px(20f)
        val text = label.measureText(c.label) + px(18f)
        val wide = if (c.part == 4) r else 2 * r
        val left = maxOf(px(3f), (width - wide - text) / 2f)
        val cx = if (c.part == 4) left else left + r
        val cy = if (c.part == 1) px(47f) else px(84f)
        val box = RectF(cx - r, cy - r, cx + r, cy + r)
        val sweep = 360f / c.part
        fill.color = if (c.area) Ui.YELLOW else Ui.TRACK
        canvas.drawArc(box, -sweep.coerceAtMost(180f), sweep, true, fill)
        stroke.color = if (c.area) Ui.INK else color; stroke.strokeWidth = px(if (c.area) 3f else 6f)
        canvas.drawArc(box, -sweep.coerceAtMost(180f), sweep, c.part > 1, stroke)
        line(canvas, if (c.radius) cx else cx - r, cy, cx + r, cy, Ui.PINK, 4f)
        fill.color = Ui.INK
        canvas.drawCircle(cx, cy, px(4.5f), fill)
        name(canvas, c.label, cx + r + text / 2f, cy, Ui.PINK, 20f)
    }

    /** Die Texte stehen rechts: oben das Maß vom Kreis, darunter an einer Linie die Höhe. */
    private fun cylinder(canvas: Canvas, c: Picture.Cylinder) {
        val tall = c.tall.coerceIn(.35f, 1.6f)
        val w = px(minOf(112f, 92f / (tall + ROUND)))
        val rx = w / 2f; val ry = w * ROUND / 2f; val h = w * tall
        label.textSize = px(20f)
        val text = maxOf(label.measureText(c.label), label.measureText(c.height))
        val left = maxOf(px(3f), (width - w - px(24f) - text) / 2f)
        val cx = left + rx; val top = px(49f) - h / 2f; val bottom = top + h
        val body = Path().apply {
            moveTo(left, top); lineTo(left, bottom)
            arcTo(RectF(left, bottom - ry, left + w, bottom + ry), 180f, -180f)
            lineTo(left + w, top); close()
        }
        val lid = RectF(left, top - ry, left + w, top + ry)
        val paint = c.paint
        stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
        fill.color = if (paint == Picture.Cylinder.Paint.SIDE || paint == Picture.Cylinder.Paint.ALL) Ui.YELLOW else mix(color, Ui.WHITE, .55f)
        canvas.drawPath(body, fill); canvas.drawPath(body, stroke)
        fill.color = when (paint) { Picture.Cylinder.Paint.BASE, Picture.Cylinder.Paint.ALL -> mix(Ui.YELLOW, Ui.WHITE, .35f); else -> mix(color, Ui.WHITE, .8f) }
        canvas.drawOval(lid, fill); canvas.drawOval(lid, stroke)
        c.radius?.let { half ->
            line(canvas, if (half) cx else left, top, left + w, top, Ui.PINK, 4f)
            fill.color = Ui.INK
            canvas.drawCircle(cx, top, px(3.5f), fill)
        }
        val ruler = left + w + px(10f)
        line(canvas, ruler, top + px(12f), ruler, bottom, Ui.BLUE, 3f)
        line(canvas, ruler - px(4f), bottom, ruler + px(4f), bottom, Ui.BLUE, 3f)
        val x = left + w + px(20f)
        name(canvas, c.label, x + label.measureText(c.label) / 2f, top - px(1f), Ui.PINK, 20f)
        name(canvas, c.height, x + label.measureText(c.height) / 2f, maxOf((top + bottom) / 2f + px(8f), top + px(23f)), Ui.BLUE, 20f)
    }

    private fun cylinderNet(canvas: Canvas) {
        val cx = width / 2f; val r = px(17f); val half = px(17f * Math.PI.toFloat())
        val top = px(38f); val bottom = px(84f)
        stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
        fill.color = mix(Ui.YELLOW, Ui.WHITE, .35f)
        for (y in listOf(top - r, bottom + r)) { canvas.drawCircle(cx + px(32f), y, r, fill); canvas.drawCircle(cx + px(32f), y, r, stroke) }
        fill.color = Ui.YELLOW
        canvas.drawRect(cx - half, top, cx + half, bottom, fill); canvas.drawRect(cx - half, top, cx + half, bottom, stroke)
        name(canvas, "Mantel", cx, (top + bottom) / 2f, sizeDp = 18f)
        name(canvas, "Höhe", cx + half + px(28f), (top + bottom) / 2f, Ui.BLUE, 17f)
        name(canvas, "Umfang", cx - px(20f), top - px(11f), Ui.PINK, 17f)
    }

    /** Karte mit Fluss, Wald und Weg; das Lineal beginnt genau unter A. */
    private fun mapRoute(canvas: Canvas, m: Picture.MapRoute) {
        val cm = minOf(px(30f), width / 11f)
        val left = width / 2f - cm * 5f; val right = left + cm * 10f; val top = px(2f); val bottom = px(82f)
        fill.color = 0xFFE3F1D3.toInt()
        canvas.drawRoundRect(left, top, right, bottom, px(12f), px(12f), fill)
        fill.color = 0xFFB5D99C.toInt()
        canvas.drawCircle(left + cm * 1.4f, top + px(17f), px(12f), fill)
        canvas.drawCircle(left + cm * 2f, top + px(14f), px(10f), fill)
        canvas.drawCircle(left + cm * 7.4f, bottom - px(14f), px(11f), fill)
        canvas.drawCircle(left + cm * 8f, bottom - px(12f), px(9f), fill)
        line(canvas, left + cm * 4.2f, top, left + cm * 5.6f, bottom, 0xFF9CD0EC.toInt(), 7f)
        val a = left + cm * .5f; val b = a + m.cm * cm; val y = px(48f)
        line(canvas, a, y, b, y, color, 4f)
        for ((x, letter) in listOf(a to "A", b to "B")) {
            fill.color = color
            canvas.drawCircle(x, y, px(6f), fill)
            name(canvas, letter, x, y - px(20f), sizeDp = 19f)
        }
        val ruler = px(90f)
        fill.color = Ui.YELLOW
        canvas.drawRoundRect(left, ruler, right, px(130f), px(6f), px(6f), fill)
        for (i in 0..9) {
            val x = a + i * cm
            line(canvas, x, ruler, x, ruler + px(12f), Ui.INK, 2f)
            if (i < 9) line(canvas, x + cm / 2f, ruler, x + cm / 2f, ruler + px(7f), Ui.INK, 1.5f)
            name(canvas, "$i", x, ruler + px(26f), sizeDp = 16f)
        }
    }

    private fun numberLine(canvas: Canvas, n: Picture.NumberLine) {
        val left = px(24f); val step = (width - 2 * left) / 10f; val y = px(52f)
        line(canvas, left - px(10f), y, width - left + px(10f), y, Ui.INK, 3f)
        for (i in 0..10) {
            val half = px(if (i % 10 == 0) 13f else if (i == 5) 10f else 7f)
            line(canvas, left + i * step, y - half, left + i * step, y + half, Ui.INK, if (i % 10 == 0) 3f else 2f)
        }
        name(canvas, n.from, left, y + px(28f), sizeDp = 20f)
        name(canvas, n.to, width - left, y + px(28f), sizeDp = 20f)
        val x = left + n.mark * step; val tip = y - px(14f)
        line(canvas, x, px(4f), x, tip, color, 4f)
        line(canvas, x - px(8f), tip - px(9f), x, tip, color, 4f)
        line(canvas, x + px(8f), tip - px(9f), x, tip, color, 4f)
    }

    /** Gerade durch ([cx], [cy]) in Richtung [deg], mit Namen am Ende. */
    private fun straight(canvas: Canvas, cx: Float, cy: Float, deg: Int, half: Float, s: String, c: Int) {
        val a = Math.toRadians(deg.toDouble())
        val dx = Math.cos(a).toFloat(); val dy = -Math.sin(a).toFloat()
        line(canvas, cx - dx * half, cy - dy * half, cx + dx * half, cy + dy * half, c, 3.5f)
        name(canvas, s, cx + dx * (half + px(12f)), cy + dy * (half + px(12f)), c)
    }

    private fun twoLines(canvas: Canvas, t: Picture.TwoLines) {
        val cx = width / 2f; val cy = px(80f); val half = px(56f)
        if (t.g == t.h) {
            val a = Math.toRadians(t.g.toDouble()); val off = px(22f)
            val nx = Math.sin(a).toFloat() * off; val ny = Math.cos(a).toFloat() * off
            straight(canvas, cx - nx, cy - ny, t.g, half, "g", Ui.INK)
            straight(canvas, cx + nx, cy + ny, t.h, half, "h", color)
            return
        }
        straight(canvas, cx, cy, t.g, half, "g", Ui.INK)
        straight(canvas, cx, cy, t.h, half, "h", color)
        if (t.square) {
            line(canvas, cx + px(16f), cy, cx + px(16f), cy - px(16f), color, 2.5f)
            line(canvas, cx, cy - px(16f), cx + px(16f), cy - px(16f), color, 2.5f)
        }
    }

    private fun threeDistances(canvas: Canvas, t: Picture.ThreeDistances) {
        val gap = px(48f); val foot = px(126f); val top = px(34f)
        val middle = width / 2f
        val p = middle + (t.right - 1) * gap // P liegt genau über dem Fußpunkt der richtigen Strecke
        canvas.save()
        canvas.rotate(t.tilt.toFloat(), middle, px(85f))
        line(canvas, middle - px(90f), foot, middle + px(90f), foot, Ui.INK, 3.5f)
        name(canvas, "g", middle + px(102f), foot)
        listOf("a", "b", "c").forEachIndexed { i, s ->
            val x = middle + (i - 1) * gap
            line(canvas, p, top, x, foot, color, 3f)
            name(canvas, s, x, foot + px(17f), color)
        }
        fill.color = Ui.INK
        canvas.drawCircle(p, top, px(5f), fill)
        name(canvas, "P", p, top - px(17f))
        canvas.restore()
    }

    private fun distanceGrid(canvas: Canvas, d: Picture.DistanceGrid) {
        val cell = minOf(px(GRID_DP), width / 11f); val cols = 10
        val left = (width - cols * cell) / 2f; val top = px(2f)
        val right = left + cols * cell; val bottom = top + GRID_ROWS * cell
        for (c in 0..cols) line(canvas, left + c * cell, top, left + c * cell, bottom, Ui.LINE, 1.5f)
        for (r in 0..GRID_ROWS) line(canvas, left, top + r * cell, right, top + r * cell, Ui.LINE, 1.5f)
        fun mark(s: String, x: Float, y: Float, c: Int = Ui.INK) = name(canvas, s, x, y, c, 18f)
        if (d.upright) {
            val x = left + cell; val x2 = x + d.distance * cell
            line(canvas, x, top, x, bottom, Ui.INK, 3.5f)
            mark("g", x - cell / 2f, top + cell / 2f)
            if (d.parallel) {
                line(canvas, x2, top, x2, bottom, color, 3.5f)
                mark("h", x2 + cell / 2f, top + cell / 2f, color)
            } else point(canvas, x2, top + 3 * cell, cell)
        } else {
            val y = bottom - cell; val y2 = y - d.distance * cell
            line(canvas, left, y, right, y, Ui.INK, 3.5f)
            mark("g", right - cell / 2f, y + cell / 2f)
            if (d.parallel) {
                line(canvas, left, y2, right, y2, color, 3.5f)
                mark("h", right - cell / 2f, y2 - cell / 2f, color)
            } else point(canvas, left + 4 * cell, y2, cell)
        }
    }

    private fun point(canvas: Canvas, x: Float, y: Float, cell: Float) {
        fill.color = color
        canvas.drawCircle(x, y, px(5.5f), fill)
        name(canvas, "P", x + cell * 0.55f, y - cell * 0.5f, color, 18f)
    }

    /** Links Stäbe aus 10 Würfeln, rechts die Einer in Spalten zu 5. */
    /** Bis 4 Formen in einer Reihe, sonst in zwei; das Fragezeichen (null) zählt als Platz. */
    private fun shapeRows(s: Picture.Shapes): List<List<Mark?>> {
        val all = if (s.next) s.items + null else s.items
        return if (all.size <= 4) listOf(all) else if (s.next) all.chunked(4) else all.chunked((all.size + 1) / 2)
    }

    private fun shapes(canvas: Canvas, s: Picture.Shapes) {
        val rows = shapeRows(s); val single = s.items.size == 1
        val height = px(if (single) 104f else 58f)
        val cell = if (single) height else minOf(px(70f), width / rows.maxOf { it.size }.toFloat())
        rows.forEachIndexed { row, marks ->
            // Beim Muster beginnt jede Reihe links, sonst steht sie in der Mitte.
            val left = (width - (if (s.next) rows[0].size else marks.size) * cell) / 2f
            marks.forEachIndexed { i, mark ->
                val x = left + (i + .5f) * cell; val y = (row + .5f) * height
                if (mark == null) name(canvas, "?", x, y, sizeDp = 40f) else shape(canvas, mark, x, y, minOf(cell, height) * .46f)
                if (s.numbered) name(canvas, "${i + 1}", x, height + px(13f), sizeDp = 20f)
            }
        }
    }

    /** [r] ist der Abstand von der Mitte bis zur Ecke. */
    private fun shape(canvas: Canvas, mark: Mark, x: Float, y: Float, r: Float) {
        fill.color = SHAPE_COLORS[mark.color]
        if (mark.shape == Shape.CIRCLE) { canvas.drawCircle(x, y, r * .86f, fill); return }
        val angles = if (mark.shape == Shape.RECTANGLE) listOf(-30.0, 30.0, 150.0, 210.0)
        else List(mark.shape.corners) { -90.0 + (if (mark.shape == Shape.SQUARE) 45.0 else 0.0) + it * 360.0 / mark.shape.corners }
        val path = Path()
        angles.forEachIndexed { i, a ->
            val rad = Math.toRadians(a + mark.turn)
            val cx = x + r * Math.cos(rad).toFloat(); val cy = y + r * Math.sin(rad).toFloat()
            if (i == 0) path.moveTo(cx, cy) else path.lineTo(cx, cy)
        }
        path.close()
        canvas.drawPath(path, fill)
    }

    private fun cards(canvas: Canvas, c: Picture.Cards) {
        val cell = minOf(px(64f), width / c.cards.size.toFloat()); val left = (width - c.cards.size * cell) / 2f
        c.cards.forEachIndexed { i, (sign, value) ->
            val x = left + (i + .5f) * cell; val half = cell * .43f
            fill.color = color
            canvas.drawRoundRect(x - half, px(6f), x + half, px(56f), px(10f), px(10f), fill)
            name(canvas, sign, x, px(31f), Ui.WHITE, 28f)
            name(canvas, value, x, px(74f), sizeDp = 20f)
        }
    }

    /** Bogen (hell gefüllt) im Winkel, gegen den Uhrzeigersinn ab [from] Grad; dazu die Beschriftung. */
    private fun arc(canvas: Canvas, x: Float, y: Float, from: Float, degrees: Float, r: Float, text: String = "", c: Int = color, sizeDp: Float = 17f) {
        val box = RectF(x - r, y - r, x + r, y + r)
        fill.color = Ui.TRACK
        canvas.drawArc(box, -(from + degrees), degrees, true, fill)
        stroke.color = c; stroke.strokeWidth = px(3f)
        canvas.drawArc(box, -(from + degrees), degrees, false, stroke)
        if (text.isEmpty()) return
        val mid = Math.toRadians(from + degrees / 2.0)
        // Neben dem Bogen und so weit draußen, dass die Zahl zwischen die Schenkel passt.
        val away = maxOf(r + px(24f), px(17.5f) / Math.sin(Math.toRadians(degrees / 2.0)).toFloat())
        name(canvas, text, x + away * Math.cos(mid).toFloat(), y - away * Math.sin(mid).toFloat(), c, sizeDp)
    }

    private fun angles(canvas: Canvas, p: Picture.Angles) {
        val one = p.items.size == 1
        val cell = width / p.items.size.toFloat(); val high = px(if (one) 112f else 74f)
        p.items.forEachIndexed { i, a ->
            val ends = listOf(a.turn, a.turn + a.degrees).map { Math.toRadians(it.toDouble()) }
            val xs = ends.map { Math.cos(it).toFloat() } + 0f; val ys = ends.map { -Math.sin(it).toFloat() } + 0f
            // So lang, dass der ganze Winkel ins Feld passt, und dann in die Mitte gerückt.
            val r = minOf(px(if (one) 100f else 58f), high / maxOf(ys.max() - ys.min(), .01f), (cell - px(18f)) / maxOf(xs.max() - xs.min(), .01f))
            val x = (i + .5f) * cell - r * (xs.max() + xs.min()) / 2f; val y = px(6f) + high / 2f - r * (ys.max() + ys.min()) / 2f
            arc(canvas, x, y, a.turn.toFloat(), a.degrees.toFloat(), r * .42f)
            stroke.strokeCap = Paint.Cap.ROUND
            for (k in 0..1) line(canvas, x, y, x + r * xs[k], y + r * ys[k], Ui.INK, 4f)
            stroke.strokeCap = Paint.Cap.BUTT
            if (a.label.isNotEmpty()) name(canvas, a.label, (i + .5f) * cell, px(93f), sizeDp = 17f)
        }
    }

    private fun sideAngles(canvas: Canvas, p: Picture.SideAngles) {
        val x = width / 2f; val y = px(100f); val far = px(125f); val r = px(92f)
        arc(canvas, x, y, 0f, p.degrees.toFloat(), px(22f), p.first, Ui.INK, 19f)
        arc(canvas, x, y, p.degrees.toFloat(), 180f - p.degrees, px(22f), p.second, color, 21f)
        val t = Math.toRadians(p.degrees.toDouble())
        stroke.strokeCap = Paint.Cap.ROUND
        line(canvas, x - far, y, x + far, y, Ui.INK, 4f)
        line(canvas, x, y, x + r * Math.cos(t).toFloat(), y - r * Math.sin(t).toFloat(), Ui.INK, 4f)
        stroke.strokeCap = Paint.Cap.BUTT
    }

    private fun angleTriangle(canvas: Canvas, t: Picture.AngleTriangle) {
        fun sin(d: Int) = Math.sin(Math.toRadians(d.toDouble())).toFloat()
        val gamma = 180 - t.alpha - t.beta
        // Alles für die Grundseite 1: Höhe und Lage der Spitze.
        val high = sin(t.alpha) * sin(t.beta) / sin(gamma); val top = sin(t.beta) * sin(90 - t.alpha) / sin(gamma)
        val base = minOf(px(200f), px(112f) / high)
        val ax = (width - base) / 2f; val y = px(118f); val bx = ax + base; val cx = ax + base * top; val cy = y - base * high
        for ((text, x, spot) in listOf(Triple(t.a, ax to y, 0 to t.alpha), Triple(t.b, bx to y, 180 - t.beta to t.beta), Triple(t.c, cx to cy, 180 + t.alpha to gamma))) {
            val searched = text.isNotEmpty() && !text.endsWith("°")
            arc(canvas, x.first, x.second, spot.first.toFloat(), spot.second.toFloat(), px(if (spot.second == 90) 18f else 13f), "", if (searched) color else Ui.INK)
        }
        fun label(text: String, x: Float, y: Float, from: Int, degrees: Int) {
            if (text.isEmpty() && degrees != 90) return
            val mid = Math.toRadians(from + degrees / 2.0)
            if (text.isEmpty()) {
                fill.color = Ui.INK
                canvas.drawCircle(x + px(11f) * Math.cos(mid).toFloat(), y - px(11f) * Math.sin(mid).toFloat(), px(2.6f), fill)
                return
            }
            val away = (px(16f) / Math.sin(Math.toRadians(degrees / 2.0)).toFloat()).coerceIn(px(30f), px(64f))
            name(canvas, text, x + away * Math.cos(mid).toFloat(), y - away * Math.sin(mid).toFloat(), if (text.endsWith("°")) Ui.INK else color, if (text.endsWith("°")) 16f else 20f)
        }
        label(t.a, ax, y, 0, t.alpha); label(t.b, bx, y, 180 - t.beta, t.beta); label(t.c, cx, cy, 180 + t.alpha, gamma)
        stroke.strokeCap = Paint.Cap.ROUND
        line(canvas, ax, y, bx, y, Ui.INK, 4f); line(canvas, ax, y, cx, cy, Ui.INK, 4f); line(canvas, bx, y, cx, cy, Ui.INK, 4f)
        // Kleine Striche quer über gleich langen Seiten.
        fun tick(x1: Float, y1: Float, x2: Float, y2: Float) {
            val length = Math.hypot((x2 - x1).toDouble(), (y2 - y1).toDouble()).toFloat()
            val nx = -(y2 - y1) / length * px(7f); val ny = (x2 - x1) / length * px(7f); val mx = (x1 + x2) / 2f; val my = (y1 + y2) / 2f
            line(canvas, mx - nx, my - ny, mx + nx, my + ny, color, 3.5f)
        }
        if (t.equal >= 2) { tick(ax, y, cx, cy); tick(bx, y, cx, cy) }
        if (t.equal == 3) tick(ax, y, bx, y)
        stroke.strokeCap = Paint.Cap.BUTT
    }

    private fun bars(canvas: Canvas, b: Picture.Bars) {
        val cell = px(58f); val left = (width - cell * b.values.size) / 2f; val bottom = px(98f); val unit = px(88f) / b.values.max()
        b.values.forEachIndexed { i, v ->
            val x = left + (i + .5f) * cell
            fill.color = color
            canvas.drawRoundRect(x - px(18f), bottom - v * unit, x + px(18f), bottom, px(5f), px(5f), fill)
            name(canvas, "$v", x, px(112f), sizeDp = 19f)
        }
        val y = bottom - b.mean * unit; val right = left + cell * b.values.size
        var x = left - px(6f)
        while (x < right + px(6f)) { line(canvas, x, y, minOf(x + px(9f), right + px(6f)), y, Ui.INK, 3f); x += px(15f) }
        name(canvas, "${b.mean}", right + px(22f), y, sizeDp = 19f)
    }

    private fun balls(canvas: Canvas, b: Picture.Balls) {
        val all = b.colored + b.pale; val cell = px(34f)
        for (i in 0 until all) {
            val row = i / 8; val inRow = minOf(8, all - row * 8)
            val x = width / 2f + (i % 8 - (inRow - 1) / 2f) * cell; val y = px(18f) + row * cell
            fill.color = if (i < b.colored) color else Ui.TRACK
            canvas.drawCircle(x, y, px(13f), fill)
            stroke.color = if (i < b.colored) color else Ui.DASH; stroke.strokeWidth = px(2f)
            canvas.drawCircle(x, y, px(13f), stroke)
        }
    }

    private fun cuboid(canvas: Canvas, q: Picture.Cuboid) {
        val room = if (q.cubes) 108f else 98f // für die Maße bleibt unten Platz
        val unit = px(minOf(room / (q.height + q.depth * SLANT), 190f / (q.width + q.depth * SLANT), if (q.width == 1) 64f else 28f))
        val w = q.width * unit; val h = q.height * unit; val s = q.depth * SLANT * unit
        val left = (width - w - s) / 2f; val bottom = px(2f + room / 2) + (s + h) / 2; val top = bottom - h; val right = left + w
        val path = Path()
        fun face(c: Int, vararg p: Float) {
            path.rewind(); path.moveTo(p[0], p[1])
            for (i in 2 until p.size step 2) path.lineTo(p[i], p[i + 1])
            path.close(); fill.color = c; canvas.drawPath(path, fill)
            stroke.color = Ui.INK; stroke.strokeWidth = px(2f); canvas.drawPath(path, stroke)
        }
        face(mix(color, Ui.WHITE, .55f), left, top, left + s, top - s, right + s, top - s, right, top)
        face(mix(color, Ui.INK, .3f), right, top, right + s, top - s, right + s, bottom - s, right, bottom)
        face(mix(color, Ui.WHITE, .25f), left, top, right, top, right, bottom, left, bottom)
        if (q.cubes) {
            val step = SLANT * unit
            for (i in 1 until q.width) { line(canvas, left + i * unit, top, left + i * unit, bottom, Ui.INK, 1.5f); line(canvas, left + i * unit, top, left + i * unit + s, top - s, Ui.INK, 1.5f) }
            for (i in 1 until q.height) { line(canvas, left, top + i * unit, right, top + i * unit, Ui.INK, 1.5f); line(canvas, right, top + i * unit, right + s, top + i * unit - s, Ui.INK, 1.5f) }
            for (i in 1 until q.depth) { line(canvas, left + i * step, top - i * step, right + i * step, top - i * step, Ui.INK, 1.5f); line(canvas, right + i * step, top - i * step, right + i * step, bottom - i * step, Ui.INK, 1.5f) }
        } else {
            name(canvas, "${q.width} cm", left + w / 2, bottom + px(14f), sizeDp = 17f)
            name(canvas, "${q.height} cm", left - px(28f), (top + bottom) / 2, sizeDp = 17f)
            name(canvas, "${q.depth} cm", right + s / 2 + px(30f), bottom - s / 2 + px(8f), sizeDp = 17f)
        }
    }

    /** Mischt [part] von [b] in die Farbe [a]. */
    private fun mix(a: Int, b: Int, part: Float): Int {
        fun channel(shift: Int) = ((a shr shift and 255) * (1 - part) + (b shr shift and 255) * part).toInt() shl shift
        return (255 shl 24) or channel(16) or channel(8) or channel(0)
    }

    private fun week(canvas: Canvas) {
        val cell = minOf(px(46f), width / 7f); val left = (width - 7 * cell) / 2f
        for ((i, day) in listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So").withIndex()) {
            val x = left + (i + .5f) * cell; val weekend = i >= 5; val half = cell * .44f
            fill.color = if (weekend) color else Ui.TRACK
            canvas.drawRoundRect(x - half, px(8f), x + half, px(50f), px(9f), px(9f), fill)
            name(canvas, day, x, px(29f), if (weekend) Ui.WHITE else Ui.INK, 18f)
        }
    }

    private fun months(canvas: Canvas) {
        val cell = width / 12f; val bottom = px(82f)
        for ((i, days) in listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31).withIndex()) {
            val x = (i + .5f) * cell; val long = days == 31
            fill.color = if (long) color else Ui.DASH
            canvas.drawRoundRect(x - cell * .42f, px(if (long) 6f else if (days == 30) 28f else 46f), x + cell * .42f, bottom, px(5f), px(5f), fill)
            name(canvas, "$days", x, px(70f), if (long) Ui.WHITE else Ui.INK, 14f)
            name(canvas, "${i + 1}", x, px(97f), sizeDp = 15f)
        }
    }

    private fun scale(canvas: Canvas, s: Picture.Scale) {
        val cx = width / 2f; val arm = minOf(px(82f), width * .3f); val tilt = px(12f) * s.heavier
        val beam = px(56f)
        line(canvas, cx, beam, cx, px(108f), Ui.INK, 4f)
        line(canvas, cx - px(26f), px(110f), cx + px(26f), px(110f), Ui.INK, 5f)
        line(canvas, cx - arm, beam - tilt, cx + arm, beam + tilt, Ui.INK, 4f)
        for ((side, text) in listOf(-1 to s.left, 1 to s.right)) {
            val x = cx + side * arm; val y = beam + side * tilt
            val half = px(38f)
            fill.color = color // das Gewicht steht auf der Schale
            canvas.drawRoundRect(x - half, y - px(38f), x + half, y - px(8f), px(8f), px(8f), fill)
            line(canvas, x - half - px(4f), y - px(5f), x + half + px(4f), y - px(5f), Ui.INK, 4f)
            name(canvas, text, x, y - px(23f), Ui.WHITE, 18f)
        }
        fill.color = Ui.INK
        canvas.drawCircle(cx, beam, px(5f), fill)
    }

    private fun writtenDivide(canvas: Canvas, t: Picture.WrittenDivide) {
        val n = "${t.n}"; val quotient = "${t.n / t.d}"; val columns = n.length + 3 + quotient.length
        val step = minOf(px(28f), width / (columns + .5f)); val left = (width - columns * step) / 2f
        fun put(s: String, column: Int, row: Int, c: Int) = name(canvas, s, left + (column + .5f) * step, px(20f + row * 29f), c, if (row == 0) 28f else 24f)
        "$n:${t.d}=$quotient".forEachIndexed { i, s -> put("$s", i, 0, if (i >= n.length + 3) color else Ui.INK) }
        val partials = t.partials()
        partials.forEachIndexed { row, (column, value) ->
            val s = "$value"; val last = row == partials.lastIndex
            // Farbig ist der Rest, dunkel die heruntergeholte Ziffer.
            s.forEachIndexed { i, digit -> put("$digit", column - s.length + 1 + i, row + 1, if (last || i < s.length - 1) color else Ui.INK) }
        }
    }

    private fun writtenTimes(canvas: Canvas, t: Picture.WrittenTimes) {
        val step = px(30f); val a = "${t.a}"; val result = "${t.a * t.b}"
        val left = (width - (a.length + 2) * step) / 2f
        fun x(i: Int) = left + (i + .5f) * step // Mitte der Spalte; Einer stehen unter Einern
        t.carries().forEachIndexed { i, c -> if (c > 0) name(canvas, "$c", x(i), px(13f), color, 17f) }
        a.forEachIndexed { i, d -> name(canvas, "$d", x(i), px(40f), sizeDp = 30f) }
        name(canvas, "×", x(a.length), px(40f), sizeDp = 26f)
        name(canvas, "${t.b}", x(a.length + 1), px(40f), sizeDp = 30f)
        line(canvas, left - px(4f), px(62f), left + (a.length + 2) * step + px(4f), px(62f), Ui.INK, 3f)
        result.forEachIndexed { i, d -> name(canvas, "$d", x(i + a.length - result.length), px(86f), color, 30f) }
    }

    private fun placeTable(canvas: Canvas, t: Picture.PlaceTable) {
        val w = minOf(px(46f), (width - px(8f)) / 6f); val left = (width - 6 * w) / 2f
        val top = px(4f); val head = px(28f); val bottom = px(80f)
        val digits = "${t.number}".padStart(6)
        val units = listOf("HT", "ZT", "T", "H", "Z", "E")
        for (i in units.indices.sortedBy { it == t.marked }) { // die farbige Spalte zuletzt, damit ihr Rand ganz bleibt
            val x = left + i * w; val on = i == t.marked
            fill.color = if (on) color else Ui.TRACK
            canvas.drawRect(x, top, x + w, top + head, fill)
            stroke.color = if (on) color else Ui.DASH; stroke.strokeWidth = px(if (on) 3.5f else 2f)
            canvas.drawRect(x, top, x + w, bottom, stroke)
            name(canvas, units[i], x + w / 2f, top + head / 2f, if (on) Ui.WHITE else Ui.INK, 16f)
            name(canvas, "${digits[i]}", x + w / 2f, (top + head + bottom) / 2f, if (on) color else Ui.INK, 28f)
        }
    }

    private fun shared(canvas: Canvas, s: Picture.Shared) {
        val d = px(16f); val step = px(21f); val pad = px(9f); val gap = px(8f)
        val box = step + d + 2 * pad; val high = px(76f)
        val restGap = if (s.rest > 0) px(18f) + d else 0f
        val left = (width - s.groups * box - (s.groups - 1) * gap - restGap) / 2f
        val cy = (height - paddingTop) / 2f
        fun column(count: Int, cols: Int, x: Float, c: Int) {
            val rows = (count + cols - 1) / cols
            val top = cy - ((rows - 1) * step) / 2f
            fill.color = c
            for (i in 0 until count) canvas.drawCircle(x + i % cols * step, top + i / cols * step, d / 2f, fill)
        }
        stroke.color = Ui.DASH; stroke.strokeWidth = px(2.5f)
        for (g in 0 until s.groups) {
            val x = left + g * (box + gap)
            canvas.drawRoundRect(x, cy - high / 2f, x + box, cy + high / 2f, px(12f), px(12f), stroke)
            column(s.perGroup, 2, x + pad + d / 2f, color)
        }
        column(s.rest, 1, left + s.groups * (box + gap) + px(10f) + d / 2f, Ui.PINK)
    }

    private fun twoGroups(canvas: Canvas, g: Picture.TwoGroups) {
        val d = px(20f); val step = px(26f); val gap = px(if (g.mouth) 58f else 36f)
        fun wide(count: Int) = minOf(count, 5) * step - px(6f)
        val cy = (height - paddingTop) / 2f
        val left = (width - wide(g.left) - gap - wide(g.right)) / 2f
        val middle = left + wide(g.left) + gap / 2f
        fun group(x: Float, count: Int, c: Int) {
            val rows = (count + 4) / 5
            val top = cy - (rows * step - px(6f)) / 2f
            fill.color = c
            for (i in 0 until count) canvas.drawCircle(x + i % 5 * step + d / 2f, top + i / 5 * step + d / 2f, d / 2f, fill)
        }
        group(left, g.left, color)
        group(middle + gap / 2f, g.right, Ui.PINK)
        if (g.mouth && g.left != g.right) mouth(canvas, middle, cy, if (g.left < g.right) 1f else -1f)
        if (!g.mouth) line(canvas, middle, cy - px(26f), middle, cy + px(26f), Ui.DASH, 3f)
    }

    /** Das Zeichen < (oder > bei [dir] = −1) als grünes Krokodilmaul mit Zähnen und Auge. */
    private fun mouth(canvas: Canvas, cx: Float, cy: Float, dir: Float) {
        val back = cx - dir * px(15f); val front = cx + dir * px(17f); val open = px(19f)
        fill.color = Ui.WHITE
        stroke.color = Ui.INK; stroke.strokeWidth = px(1.2f)
        for (side in listOf(-1f, 1f)) for (t in listOf(0.5f, 0.72f, 0.94f)) {
            val x = back + (front - back) * t; val y = cy + side * open * t
            val tooth = Path().apply {
                moveTo(x - px(3.5f), y); lineTo(x + px(3.5f), y); lineTo(x, y - side * px(9f)); close()
            }
            canvas.drawPath(tooth, fill)
            canvas.drawPath(tooth, stroke)
        }
        stroke.strokeCap = Paint.Cap.ROUND
        line(canvas, back, cy, front, cy - open, Ui.GREEN, 8f)
        line(canvas, back, cy, front, cy + open, Ui.GREEN, 8f)
        stroke.strokeCap = Paint.Cap.BUTT
        val ex = back + dir * px(8f); val ey = cy - px(12f)
        fill.color = Ui.GREEN
        canvas.drawCircle(ex, ey, px(6.5f), fill)
        fill.color = Ui.WHITE
        canvas.drawCircle(ex, ey, px(4f), fill)
        fill.color = Ui.INK
        canvas.drawCircle(ex + dir * px(1f), ey, px(2f), fill)
    }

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

    private fun areaGrid(canvas: Canvas, g: Picture.AreaGrid) {
        val cell = px(18f); val left = (width - g.cols * cell) / 2f; val top = px(4f)
        val right = left + g.cols * cell; val bottom = top + g.rows * cell
        fill.color = if (g.area) color else Ui.WHITE
        canvas.drawRect(left, top, right, bottom, fill)
        val inner = if (g.area) Ui.WHITE else Ui.DASH
        for (i in 1 until g.cols) line(canvas, left + i * cell, top, left + i * cell, bottom, inner, 2f)
        for (i in 1 until g.rows) line(canvas, left, top + i * cell, right, top + i * cell, inner, 2f)
        stroke.color = if (g.area) Ui.INK else color; stroke.strokeWidth = px(if (g.area) 2.5f else 5f)
        canvas.drawRect(left, top, right, bottom, stroke)
    }

    private fun rectangle(canvas: Canvas, r: Picture.Rectangle) {
        // Im richtigen Verhältnis, aber sehr schmale Rechtecke bleiben hoch genug für die Beschriftung.
        val unit = minOf(px(170f) / r.wide, px(64f) / r.high)
        val w = r.wide * unit; val h = maxOf(r.high * unit, px(26f))
        val left = (width - w) / 2f; val top = px(4f) + (px(64f) - h) / 2f
        fill.color = if (r.area) color else Ui.WHITE
        canvas.drawRect(left, top, left + w, top + h, fill)
        stroke.color = if (r.area) Ui.INK else color; stroke.strokeWidth = px(if (r.area) 2.5f else 5f)
        canvas.drawRect(left, top, left + w, top + h, stroke)
        name(canvas, r.a, width / 2f, top + h + px(15f), sizeDp = 18f)
        if (r.b.isNotEmpty()) {
            label.textSize = px(18f)
            name(canvas, r.b, left + w + px(9f) + label.measureText(r.b) / 2f, top + h / 2f, sizeDp = 18f)
        }
    }

    private fun ruler(canvas: Canvas, r: Picture.Ruler) {
        val edge = px(12f); val cm = minOf(px(25f), (width - px(6f) - 2 * edge) / 12f)
        val zero = (width - 12 * cm) / 2f; val top = px(30f)
        // Das Lineal steht links und rechts über, damit man sieht: Es zählt ab der 0, nicht ab dem Rand.
        fill.color = 0xFFFFE9A8.toInt()
        val body = RectF(zero - edge, top, zero + 12 * cm + edge, top + px(50f))
        canvas.drawRoundRect(body, px(5f), px(5f), fill)
        stroke.color = Ui.INK; stroke.strokeWidth = px(2f)
        canvas.drawRoundRect(body, px(5f), px(5f), stroke)
        for (i in 0..24) {
            val x = zero + i * cm / 2f
            line(canvas, x, top, x, top + px(if (i % 2 == 0) 17f else 9f), Ui.INK, if (i % 2 == 0) 2f else 1.5f)
            if (i % 2 == 0) name(canvas, "${i / 2}", x, top + px(32f), sizeDp = 15f)
        }
        fill.color = color
        canvas.drawRect(zero + r.from * cm, px(8f), zero + r.to * cm, top - px(2f), fill)
    }

    private fun rightTriangle(canvas: Canvas, t: Picture.RightTriangle) {
        val scale = minOf(px(150f) / t.wide, px(80f) / t.high)
        val w = t.wide * scale; val h = t.high * scale
        val left = (width - w) / 2f; val bottom = px(86f); val top = bottom - h
        val corner = px(11f)
        line(canvas, left, bottom - corner, left + corner, bottom - corner, Ui.MUTED, 2f)
        line(canvas, left + corner, bottom - corner, left + corner, bottom, Ui.MUTED, 2f)
        fun c(side: Int) = if (side == t.marked) color else Ui.INK
        fun wide(side: Int) = if (side == t.marked) 5f else 3f
        stroke.strokeCap = Paint.Cap.ROUND
        line(canvas, left, top, left, bottom, c(0), wide(0))
        line(canvas, left, bottom, left + w, bottom, c(1), wide(1))
        line(canvas, left, top, left + w, bottom, c(2), wide(2))
        stroke.strokeCap = Paint.Cap.BUTT
        label.textSize = px(19f)
        name(canvas, t.a, left - px(10f) - label.measureText(t.a) / 2f, bottom - h / 2f, c(0), 19f)
        name(canvas, t.b, left + w / 2f, bottom + px(17f), c(1), 19f)
        // Rechts neben der Mitte der Schräge, auf der Höhe etwas darüber.
        name(canvas, t.c, left + w / 2f + px(17f) + label.measureText(t.c) / 2f, bottom - h / 2f - px(8f), c(2), 19f)
    }

    private fun thermometer(canvas: Canvas, t: Picture.Thermometer) {
        val cx = width / 2f; val half = px(7f); val zero = px(56f); val degree = px(4.8f)
        val bulb = zero + 12.2f * degree; val bulbR = px(10.5f)
        fun y(d: Int) = zero - d * degree
        fill.color = Ui.WHITE
        val tube = RectF(cx - half, px(1.5f), cx + half, bulb)
        canvas.drawRoundRect(tube, half, half, fill)
        stroke.color = Ui.INK; stroke.strokeWidth = px(2f)
        canvas.drawRoundRect(tube, half, half, stroke)
        fill.color = color
        canvas.drawRect(cx - px(4f), y(t.degrees), cx + px(4f), bulb, fill)
        canvas.drawCircle(cx, bulb, bulbR, fill)
        canvas.drawCircle(cx, bulb, bulbR, stroke)
        for (d in -10..10) {
            val long = d % 5 == 0
            val from = cx + half + px(3f)
            line(canvas, from, y(d), from + px(if (long) 18f else 9f), y(d), Ui.INK, if (long) 2.5f else 1.5f)
            if (long) name(canvas, if (d < 0) "−${-d}" else "$d", from + px(36f), y(d), sizeDp = 17f)
        }
    }

    private fun clock(canvas: Canvas, c: Picture.Clock) {
        val cx = width / 2f; val cy = px(86f); val r = px(82f)
        fill.color = Ui.WHITE
        canvas.drawCircle(cx, cy, r, fill)
        stroke.color = Ui.INK; stroke.strokeWidth = px(4f)
        canvas.drawCircle(cx, cy, r, stroke)
        fun hand(minutes: Float, from: Float, to: Float, c: Int, w: Float) {
            val a = Math.toRadians(minutes * 6.0)
            val dx = Math.sin(a).toFloat(); val dy = -Math.cos(a).toFloat()
            line(canvas, cx + dx * px(from), cy + dy * px(from), cx + dx * px(to), cy + dy * px(to), c, w)
        }
        for (i in 0 until 60) hand(i.toFloat(), if (i % 5 == 0) 73f else 76f, 79f, Ui.INK, if (i % 5 == 0) 2.5f else 1f)
        for (n in 1..12) {
            val a = Math.toRadians(n * 30.0)
            name(canvas, "$n", cx + px(62f) * Math.sin(a).toFloat(), cy - px(62f) * Math.cos(a).toFloat(), sizeDp = 17f)
        }
        stroke.strokeCap = Paint.Cap.ROUND
        hand((c.hour % 12 + c.minute / 60f) * 5, 0f, 32f, color, 7f)
        hand(c.minute.toFloat(), 0f, 50f, Ui.INK, 4f)
        stroke.strokeCap = Paint.Cap.BUTT
        fill.color = Ui.INK
        canvas.drawCircle(cx, cy, px(5f), fill)
    }

    /** Bis zu 4 Stück in einer Reihe, sonst zwei etwa gleich lange Reihen. */
    private fun moneyRows(m: Picture.Money) = if (m.cents.size <= 4) listOf(m.cents) else m.cents.chunked((m.cents.size + 1) / 2)

    private fun money(canvas: Canvas, m: Picture.Money) {
        val gap = px(8f)
        fun size(v: Int) = px(if (v >= 500) 70f else 48f)
        moneyRows(m).forEachIndexed { row, values ->
            var x = (width - values.sumOf { size(it).toDouble() }.toFloat() - gap * (values.size - 1)) / 2f
            val cy = px(row * 54f + 28f)
            for (v in values) {
                val w = size(v); val cx = x + w / 2f
                fill.color = when (v) {
                    1, 2, 5 -> 0xFFE3A27A.toInt() // Kupfer
                    10, 20, 50 -> 0xFFF2CF63.toInt() // Gold
                    100, 200 -> 0xFFD5DAE3.toInt() // Silber, dazu ein goldener Teil
                    500 -> 0xFFC9CFC6.toInt()
                    1000 -> 0xFFF2B3A6.toInt()
                    2000 -> 0xFFA9C8F0.toInt()
                    else -> 0xFFF5C58A.toInt()
                }
                stroke.color = Ui.INK; stroke.strokeWidth = px(2f)
                if (v >= 500) {
                    val box = RectF(x, cy - px(20f), x + w, cy + px(20f))
                    canvas.drawRoundRect(box, px(5f), px(5f), fill)
                    canvas.drawRoundRect(box, px(5f), px(5f), stroke)
                } else {
                    val gold = 0xFFF2CF63.toInt(); val silver = fill.color
                    if (v == 100) fill.color = gold
                    canvas.drawCircle(cx, cy, w / 2f - px(1f), fill)
                    canvas.drawCircle(cx, cy, w / 2f - px(1f), stroke)
                    if (v >= 100) {
                        fill.color = if (v == 100) silver else gold
                        canvas.drawCircle(cx, cy, w / 2f - px(6f), fill)
                    }
                }
                name(canvas, if (v >= 100) "${v / 100} €" else "$v c", cx, cy, sizeDp = if (v >= 500) 19f else 15f)
                x += w + gap
            }
        }
    }

    private fun pie(canvas: Canvas, cx: Float, cy: Float, r: Float, f: Picture.FractionShape) {
        val box = RectF(cx - r, cy - r, cx + r, cy + r)
        val angle = 360f / f.parts
        for (i in 0 until f.parts) {
            fill.color = if (i < f.first) color else if (i < f.first + f.second) Ui.PINK else Ui.TRACK
            canvas.drawArc(box, -90f + i * angle, angle, true, fill)
        }
        for (i in 0 until f.parts) {
            val a = Math.toRadians(-90.0 + i * angle)
            line(canvas, cx, cy, cx + r * Math.cos(a).toFloat(), cy + r * Math.sin(a).toFloat(), Ui.WHITE, 3f)
        }
        stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
        canvas.drawCircle(cx, cy, r, stroke)
    }

    /** Balken aus [parts] Stücken: [first] in [c], danach [second] in Pink. */
    private fun bar(canvas: Canvas, top: Float, height: Float, parts: Int, first: Int, c: Int, second: Int = 0) {
        val w = minOf(width - px(8f), px(280f)); val left = (width - w) / 2f; val piece = w / parts
        for (i in 0 until parts) {
            fill.color = if (i < first) c else if (i < first + second) Ui.PINK else Ui.TRACK
            canvas.drawRect(left + i * piece, top, left + (i + 1) * piece, top + height, fill)
        }
        for (i in 1 until parts) line(canvas, left + i * piece, top, left + i * piece, top + height, Ui.WHITE, 3f)
        stroke.color = Ui.INK; stroke.strokeWidth = px(2.5f)
        canvas.drawRect(left, top, left + w, top + height, stroke)
    }

    /** Platten, Stäbe und Würfel aus gleich großen Kästchen; auf schmalen Handys wird das Bild kleiner. */
    private fun hundredsTensOnes(canvas: Canvas, t: Picture.HundredsTensOnes) {
        val cube = px(6f); val gap = px(14f); val top = px(4f); val space = px(4f)
        fun shown(size: Int) = t.a / size % 10 + if (t.minus) 0 else t.b / size % 10
        fun marked(i: Int, size: Int) = i >= if (t.minus) shown(size) - t.b / size % 10 else t.a / size % 10
        val plate = 10 * cube + space; val rod = cube + space
        val total = shown(100) * plate + gap + shown(10) * rod + gap + (shown(1) + 4) / 5 * rod
        val scale = minOf(1f, width / total)
        canvas.scale(scale, scale, width / 2f, 0f)
        fun block(x: Float, y: Float, columns: Int, rows: Int, isMarked: Boolean) {
            fill.color = if (isMarked) color else Ui.DASH
            canvas.drawRect(x, y, x + columns * cube, y + rows * cube, fill)
            for (i in 1 until columns) line(canvas, x + i * cube, y, x + i * cube, y + rows * cube, Ui.WHITE, 0.8f)
            for (i in 1 until rows) line(canvas, x, y + i * cube, x + columns * cube, y + i * cube, Ui.WHITE, 0.8f)
            if (t.minus && isMarked) line(canvas, x - px(2f), y + rows * cube + px(2f), x + columns * cube + px(2f), y - px(2f), Ui.INK, 2.5f)
        }
        var x = (width - total) / 2f
        for (i in 0 until shown(100)) { block(x, top, 10, 10, marked(i, 100)); x += plate }
        x += gap
        for (i in 0 until shown(10)) { block(x, top, 1, 10, marked(i, 10)); x += rod }
        x += gap
        for (i in 0 until shown(1)) block(x + i / 5 * rod, top + i % 5 * 2 * cube, 1, 1, marked(i, 1))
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
        private val SHAPE_COLORS = intArrayOf(0xFF2C6FD1.toInt(), 0xFFD6336C.toInt(), 0xFFE07B00.toInt(), 0xFF2B8A3E.toInt())
        const val FRAME_GAP_DP = 8f
        /** Höhe der Kreise beim Zylinder im Verhältnis zur Breite, weil man schräg darauf schaut. */
        private const val ROUND = .26f
        /** Durchmesser der Kreise bei gemischten Zahlen; vier passen nebeneinander. */
        const val MIXED_DP = 56f
        const val GRID_DP = 23f
        const val GRID_ROWS = 7
        /** Tiefe im Schrägbild: so viel kürzer als in echt. */
        const val SLANT = .45f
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
