
package com.tuusuario.gameturbo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextClock
import android.widget.TextView
import kotlin.math.cos
import kotlin.math.sin

val HRed = Color.parseColor("#35E8FF")
val HMetal = Color.parseColor("#101426")
val HGray = Color.parseColor("#7656C9")

private val HBlue = Color.parseColor("#35E8FF")
private val HPurple = Color.parseColor("#A66BFF")
private val HWhite = Color.parseColor("#F4F4FF")

private fun mixColor(a: Int, b: Int, ratio: Float): Int {
    val r = ratio.coerceIn(0f, 1f)
    return Color.rgb(
        (Color.red(a) * (1f - r) + Color.red(b) * r).toInt(),
        (Color.green(a) * (1f - r) + Color.green(b) * r).toInt(),
        (Color.blue(a) * (1f - r) + Color.blue(b) * r).toInt()
    )
}

// Panel metálico con volumen, bisel y doble iluminación.
class HudPanel(private val cut: Float) : Drawable() {
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG)
    private val inner = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(c: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bot = b.bottom.toFloat()
        val k = cut.coerceAtLeast(8f)

        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k * 1.5f, t)
        path.lineTo(r, t + k)
        path.lineTo(r, bot - k * 1.5f)
        path.lineTo(r - k, bot)
        path.lineTo(l + k * 1.5f, bot)
        path.lineTo(l, bot - k)
        path.lineTo(l, t + k * 1.5f)
        path.close()

        fill.shader = LinearGradient(
            l, t, r, bot,
            intArrayOf(
                Color.parseColor("#FF35445F"),
                Color.parseColor("#F0162038"),
                Color.parseColor("#FF090E1D")
            ),
            floatArrayOf(0f, 0.48f, 1f),
            Shader.TileMode.CLAMP
        )
        fill.style = Paint.Style.FILL
        c.drawPath(path, fill)

        fill.shader = null
        fill.color = Color.parseColor("#99030712")
        c.save()
        c.translate(0f, 7f)
        c.drawPath(path, fill)
        c.restore()

        glow.color = HBlue
        glow.style = Paint.Style.STROKE
        glow.strokeWidth = 12f
        glow.alpha = 35
        c.drawPath(path, glow)

        edge.color = HBlue
        edge.style = Paint.Style.STROKE
        edge.strokeWidth = 3.5f
        edge.alpha = 255
        c.drawPath(path, edge)

        inner.color = HPurple
        inner.style = Paint.Style.STROKE
        inner.strokeWidth = 2f
        inner.alpha = 210
        c.save()
        c.translate(5f, 5f)
        c.drawPath(path, inner)
        c.restore()

        val highlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.WHITE
            alpha = 75
        }
        c.drawLine(
            l + k + 8f, t + 3f,
            r - k * 1.5f - 8f, t + 3f,
            highlight
        )

        fill.shader = null
    }

    override fun setAlpha(alpha: Int) {
        fill.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        fill.colorFilter = colorFilter
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

// Botones metálicos con bisel superior y profundidad.
class HudTileDrawable(private val s: Float) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(c: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bot = b.bottom.toFloat()
        val k = 12f * s

        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k, t)
        path.lineTo(r, t + k)
        path.lineTo(r, bot - k)
        path.lineTo(r - k, bot)
        path.lineTo(l + k, bot)
        path.lineTo(l, bot - k)
        path.lineTo(l, t + k)
        path.close()

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, bot,
            intArrayOf(
                Color.parseColor("#FF344765"),
                Color.parseColor("#E51A2946"),
                Color.parseColor("#FF0B1224")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 7f * s
        p.color = HBlue
        p.alpha = 35
        c.drawPath(path, p)

        p.strokeWidth = 2f * s
        p.alpha = 255
        p.color = HBlue
        c.drawPath(path, p)

        p.strokeWidth = 1.2f * s
        p.color = HPurple
        p.alpha = 220
        c.drawLine(l + k, t + 5f * s, r - k, t + 5f * s, p)

        p.strokeWidth = 1f * s
        p.color = Color.WHITE
        p.alpha = 75
        c.drawLine(
            l + k + 5f * s, t + 2f * s,
            r - k - 5f * s, t + 2f * s,
            p
        )
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

// Placas hexagonales con efecto de cristal.
class HudHex(private val color: Int) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(c: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bot = b.bottom.toFloat()
        val k = (r - l) * 0.12f

        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k, t)
        path.lineTo(r, t + (bot - t) / 2f)
        path.lineTo(r - k, bot)
        path.lineTo(l + k, bot)
        path.lineTo(l, t + (bot - t) / 2f)
        path.close()

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, bot,
            intArrayOf(
                Color.parseColor("#FF455779"),
                Color.parseColor("#E51C2B4B"),
                Color.parseColor("#FF111A31")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 8f
        p.color = color
        p.alpha = 45
        c.drawPath(path, p)

        p.strokeWidth = 2.5f
        p.alpha = 255
        c.drawPath(path, p)

        p.color = Color.WHITE
        p.alpha = 65
        p.strokeWidth = 1.5f
        c.drawLine(l + k + 5f, t + 2f, r - k - 5f, t + 2f, p)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

// Marco exterior con estructura metálica escalonada.
class HudOuterFrame(context: Context, private val s: Float) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun polygon(c: Canvas, color: Int, width: Float, vararg v: Float) {
        path.reset()
        path.moveTo(v[0], v[1])
        var i = 2
        while (i < v.size) {
            path.lineTo(v[i], v[i + 1])
            i += 2
        }
        path.close()

        p.style = Paint.Style.STROKE
        p.strokeWidth = width
        p.color = color
        c.drawPath(path, p)
    }

    override fun onDraw(canvas: Canvas) {
        val c = canvas
        c.save()
        c.scale(s, s)

        polygon(
            c, HBlue, 16f,
            85f, 100f, 145f, 42f,
            510f, 42f, 580f, 100f,
            690f, 100f, 760f, 30f,
            1120f, 30f, 1190f, 100f,
            1300f, 100f, 1370f, 42f,
            1735f, 42f, 1800f, 100f,
            1845f, 180f, 1845f, 690f,
            1780f, 770f, 120f, 770f,
            45f, 690f, 45f, 180f
        )

        polygon(
            c, HPurple, 7f,
            105f, 112f, 158f, 65f,
            495f, 65f, 565f, 125f,
            700f, 125f, 775f, 55f,
            1105f, 55f, 1180f, 125f,
            1310f, 125f, 1380f, 65f,
            1720f, 65f, 1785f, 120f,
            1820f, 190f, 1820f, 675f,
            1765f, 745f, 135f, 745f,
            70f, 675f, 70f, 190f
        )

        polygon(c, HBlue, 7f,
            48f, 250f, 85f, 210f, 85f, 610f, 48f, 660f)

        polygon(c, HPurple, 7f,
            1835f, 250f, 1798f, 210f,
            1798f, 610f, 1835f, 660f)

        polygon(c, HPurple, 5f,
            550f, 102f, 625f, 45f, 735f, 45f)

        polygon(c, HBlue, 5f,
            1145f, 45f, 1250f, 45f, 1325f, 102f)

        polygon(c, HBlue, 6f,
            110f, 720f, 160f, 775f, 690f, 775f)

        polygon(c, HPurple, 6f,
            1190f, 775f, 1720f, 775f, 1770f, 720f)

        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        p.color = HBlue
        c.drawLine(100f, 185f, 100f, 655f, p)
        c.drawLine(1780f, 185f, 1780f, 655f, p)

        c.restore()
    }
}

// Iconos dibujados.
class HudGlyph(private val kind: Int, private val tint: Int) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(c: Canvas) {
        c.save()
        c.translate(bounds.left.toFloat(), bounds.top.toFloat())
        c.scale(bounds.width() / 24f, bounds.height() / 24f)

        p.color = tint
        p.style = Paint.Style.STROKE
        p.strokeWidth = 1.8f
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND

        when (kind) {
            0 -> {
                c.drawCircle(12f, 12f, 4.5f, p)
                for (i in 0 until 8) {
                    val a = i * 45.0 * Math.PI / 180.0
                    val dx = cos(a).toFloat()
                    val dy = sin(a).toFloat()
                    c.drawLine(
                        12f + 7f * dx, 12f + 7f * dy,
                        12f + 10f * dx, 12f + 10f * dy, p
                    )
                }
            }
            1 -> {
                path.reset()
                path.moveTo(3f, 9f)
                path.lineTo(7f, 9f)
                path.lineTo(12f, 5f)
                path.lineTo(12f, 19f)
                path.lineTo(7f, 15f)
                path.lineTo(3f, 15f)
                path.close()
                c.drawPath(path, p)
                c.drawArc(RectF(10f, 7f, 18f, 17f), -50f, 100f, false, p)
                c.drawArc(RectF(9f, 3f, 23f, 21f), -50f, 100f, false, p)
            }
            2 -> {
                c.drawRoundRect(RectF(2f, 7f, 22f, 18f), 5f, 5f, p)
                c.drawLine(7f, 10f, 7f, 15f, p)
                c.drawLine(4.5f, 12.5f, 9.5f, 12.5f, p)
                p.style = Paint.Style.FILL
                c.drawCircle(15.5f, 12f, 1.3f, p)
                c.drawCircle(18.5f, 14f, 1.3f, p)
            }
            else -> {
                path.reset()
                for (i in 0 until 6) {
                    val a = (i * 60.0 - 90.0) * Math.PI / 180.0
                    val x = 12f + 10f * cos(a).toFloat()
                    val y = 12f + 10f * sin(a).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                c.drawPath(path, p)

                path.reset()
                path.moveTo(13f, 5f)
                path.lineTo(8f, 13f)
                path.lineTo(12f, 13f)
                path.lineTo(11f, 19f)
                path.lineTo(16f, 10f)
                path.lineTo(12f, 10f)
                path.close()
                p.style = Paint.Style.FILL
                c.drawPath(path, p)
            }
        }

        c.restore()
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
}

// Medidores centrales con aros tridimensionales.
class HudGauges(context: Context, private val s: Float) : View(context) {
    var ram = 0
    var fps = "--"
    var cpu = "--"

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()

    override fun onDraw(canvas: Canvas) {
        val c = canvas
        c.save()
        c.scale(s, s)

        val values = floatArrayOf(
            (ram / 100f).coerceIn(0f, 1f),
            ((fps.toIntOrNull() ?: 0) / 120f).coerceIn(0f, 1f),
            ((cpu.toIntOrNull() ?: 0) / 100f).coerceIn(0f, 1f)
        )

        val labels = arrayOf(
            "$ram%",
            fps,
            if (cpu == "--") "--" else "$cpu%"
        )
        val names = arrayOf("RAM", "FPS", "CPU")
        val colors = intArrayOf(HBlue, HPurple, HBlue)

        for (i in 0..2) {
            val cx = 120f + i * 220f
            val cy = 220f
            oval.set(cx - 95f, cy - 95f, cx + 95f, cy + 95f)

            p.style = Paint.Style.STROKE
            p.strokeWidth = 25f
            p.strokeCap = Paint.Cap.ROUND
            p.color = Color.parseColor("#080B16")
            c.drawArc(oval, 135f, 270f, false, p)

            p.strokeWidth = 15f
            p.color = Color.parseColor("#333D5C")
            c.drawArc(oval, 135f, 270f, false, p)

            p.strokeWidth = 18f
            p.color = colors[i]
            c.drawArc(oval, 135f, 270f * values[i], false, p)

            p.strokeWidth = 3f
            p.color = HPurple
            c.drawArc(oval, 135f, 270f, false, p)

            oval.inset(12f, 12f)
            p.strokeWidth = 2f
            p.color = Color.WHITE
            p.alpha = 65
            c.drawArc(oval, 205f, 125f, false, p)
            p.alpha = 255
            oval.inset(-12f, -12f)

            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = 58f
            p.color = colors[i]
            c.drawText(labels[i], cx, cy + 18f, p)

            p.textSize = 27f
            p.color = HWhite
            c.drawText(names[i], cx, cy + 62f, p)

            p.color = colors[i]
            p.style = Paint.Style.STROKE
            p.strokeWidth = 5f

            if (i == 1) {
                c.drawRoundRect(
                    RectF(cx - 22f, 350f, cx + 22f, 380f),
                    5f, 5f, p
                )
                c.drawLine(cx, 380f, cx, 390f, p)
                c.drawLine(cx - 12f, 390f, cx + 12f, 390f, p)
            } else {
                c.drawRoundRect(
                    RectF(cx - 18f, 350f, cx + 18f, 382f),
                    5f, 5f, p
                )
                c.drawRect(cx - 7f, 360f, cx + 7f, 372f, p)
            }
        }

        c.restore()
    }
}

// Banner derecho con acabado holográfico.
class HudBanner(context: Context, private val s: Float) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun onDraw(canvas: Canvas) {
        val c = canvas
        c.save()
        c.scale(s, s)

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            0f, 0f, 0f, 190f,
            intArrayOf(
                Color.parseColor("#FF344667"),
                Color.parseColor("#FF111A32")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawRoundRect(RectF(0f, 0f, 500f, 190f), 16f, 16f, p)
        p.shader = null

        path.reset()
        path.moveTo(0f, 0f)
        path.lineTo(125f, 0f)
        path.lineTo(65f, 120f)
        path.lineTo(0f, 120f)
        path.close()

        p.color = Color.parseColor("#663D4E8D")
        c.drawPath(path, p)

        p.style = Paint.Style.STROKE
        p.strokeWidth = 5f
        p.color = HBlue
        c.drawRoundRect(RectF(0f, 0f, 500f, 190f), 16f, 16f, p)

        p.style = Paint.Style.FILL
        p.textAlign = Paint.Align.LEFT
        p.typeface = Typeface.DEFAULT_BOLD
        p.textSize = 37f
        p.color = HBlue
        c.drawText("GAME PLAY", 35f, 120f, p)

        p.textSize = 29f
        p.color = HWhite
        c.drawText("PLAY", 40f, 155f, p)
        c.drawText("HARDER", 40f, 184f, p)

        c.restore()
    }
}

// Panel completo.
class HudRed(private val ctx: Context, private val s: Float) {
    lateinit var gauges: HudGauges
    lateinit var msg: TextView

    private fun u(v: Float): Int = (v * s).toInt()

    // Los elementos normales se colocan delante de los paneles.
    private fun at(
        root: FrameLayout,
        view: View,
        x: Float,
        y: Float,
        w: Float,
        h: Float
    ) {
        val lp = FrameLayout.LayoutParams(u(w), u(h))
        lp.gravity = Gravity.TOP or Gravity.START
        lp.leftMargin = u(x)
        lp.topMargin = u(y)

        view.elevation = 24f * s
        root.addView(view, lp)
    }

    // Paneles de fondo con elevación baja.
    private fun panel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        cut: Float = 28f
    ) {
        val v = View(ctx)
        v.background = HudPanel(cut * s)
        at(root, v, x, y, w, h)
        v.elevation = 2f * s
    }

    // Placas decorativas detrás de los textos.
    private fun plate(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        color: Int
    ) {
        val v = View(ctx)
        v.background = HudHex(color)
        at(root, v, x, y, w, h)
        v.elevation = 4f * s
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        spacing: Float = 0f,
        center: Boolean = false
    ): TextView {
        return TextView(ctx).apply {
            text = value
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size * s)
            setTextColor(color)
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = spacing
            includeFontPadding = false
            gravity = if (center) Gravity.CENTER
            else Gravity.START or Gravity.CENTER_VERTICAL
            setShadowLayer(3f * s, 0f, 1f * s, HBlue)
        }
    }

    private fun glyph(kind: Int, color: Int): ImageView {
        return ImageView(ctx).apply {
            setImageDrawable(HudGlyph(kind, color))
            elevation = 5f * s
        }
    }

    private fun art(
        resId: Int,
        scaleType: ImageView.ScaleType = ImageView.ScaleType.FIT_CENTER
    ): ImageView {
        return ImageView(ctx).apply {
            setImageResource(resId)
            this.scaleType = scaleType
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            isClickable = false
            isFocusable = false
            elevation = 10f * s
        }
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        onClose: () -> Unit
    ): FrameLayout {
        val root = FrameLayout(ctx)
        root.setBackgroundColor(Color.TRANSPARENT)
        root.clipChildren = false
        root.clipToPadding = false

        // Marco exterior siempre detrás del contenido.
        val outerFrame = HudOuterFrame(ctx, s)
        at(root, outerFrame, 0f, 0f, 1882f, 836f)
        outerFrame.elevation = 0f

        // Fondos principales.
        panel(root, 80f, 190f, 470f, 465f, 35f)
        panel(root, 570f, 190f, 720f, 465f, 42f)
        panel(root, 1310f, 190f, 490f, 465f, 35f)

        // Encabezado izquierdo: reloj.
        plate(root, 120f, 65f, 420f, 105f, HBlue)
        at(root, glyph(0, HBlue), 155f, 85f, 65f, 65f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                42f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            includeFontPadding = false
            gravity = Gravity.CENTER
            setShadowLayer(4f * s, 0f, 1f * s, HBlue)
        }
        at(root, clock, 220f, 78f, 290f, 80f)

        // Título central superior.
        plate(root, 765f, 35f, 365f, 125f, HPurple)
        at(
            root,
            text("GAME PLAY", 42f, HWhite, 0.08f, true),
            800f, 55f, 295f, 80f
        )

        // Encabezado derecho.
        plate(root, 1370f, 65f, 420f, 105f, HBlue)
        at(
            root,
            text("GAME SPACE", 34f, HWhite, 0.06f, true),
            1400f, 82f, 300f, 70f
        )
        at(root, glyph(2, HBlue), 1705f, 87f, 65f, 60f)

        // Títulos de secciones.
        plate(root, 105f, 175f, 330f, 75f, HBlue)
        at(root, glyph(2, HBlue), 135f, 190f, 48f, 48f)
        at(
            root,
            text("CONTROLS", 28f, HBlue, 0.04f),
            195f, 185f, 220f, 55f
        )

        plate(root, 730f, 175f, 410f, 75f, HPurple)
        at(root, glyph(3, HPurple), 770f, 190f, 48f, 48f)
        at(
            root,
            text("PERFORMANCE", 29f, HPurple, 0.03f, true),
            825f, 185f, 270f, 55f
        )

        plate(root, 1360f, 175f, 360f, 75f, HPurple)
        at(root, glyph(3, HBlue), 1395f, 190f, 48f, 48f)
        at(
            root,
            text("QUICK ACTIONS", 26f, HPurple, 0.02f, true),
            1450f, 185f, 240f, 55f
        )

        // Ocho controles con nombre visible.
        val grid = listOf(
            "Edit Keymap",
            "Girar pantalla",
            "Alto rend.",
            "Crosshair Assistant",
            "Bloq. notif.",
            "Limpiador de RAM",
            "Bloq. gestos",
            "Info real"
        )

        val xs = floatArrayOf(105f, 330f)
        val ys = floatArrayOf(260f, 355f, 450f, 545f)

        grid.forEachIndexed { i, name ->
            items[name]?.let { item ->
                item.background = HudTileDrawable(s)
                item.elevation = 9f * s
                at(root, item, xs[i % 2], ys[i / 2], 205f, 85f)
            }
        }

        // Medidores RAM, FPS y CPU.
        val gg = HudGauges(ctx, s)
        gauges = gg
        at(root, gg, 585f, 205f, 690f, 430f)

        // Imagen decorativa central.
        at(
            root,
            art(R.drawable.gameplay_dragon),
            850f, 565f, 155f, 75f
        )

        // Panel derecho.
        at(root, HudBanner(ctx, s), 1335f, 265f, 455f, 190f)

        // Nuevo personaje usando la imagen subida a drawable.
        at(
            root,
            art(
                R.drawable.gameplay_personaje_banner
                ImageView.ScaleType.FIT_CENTER
            ),
            1600f, 265f, 170f, 155f
        )

        // Botón Grabar.
        items["Grabar"]?.let {
            it.background = HudTileDrawable(s)
            it.elevation = 9f * s
            at(root, it, 1340f, 475f, 430f, 80f)
        }

        // Botón Apps flotantes.
        items["Apps flotantes"]?.let {
            it.background = HudTileDrawable(s)
            it.elevation = 9f * s
            at(root, it, 1340f, 565f, 430f, 80f)
        }

        // Barra inferior de brillo.
        panel(root, 120f, 685f, 600f, 105f, 35f)
        at(root, glyph(0, HBlue), 155f, 705f, 65f, 65f)
        at(root, text("Brillo", 30f, HBlue), 245f, 695f, 130f, 40f)
        at(root, bright, 265f, 730f, 420f, 45f)

        // Placa central inferior.
        plate(root, 770f, 670f, 350f, 125f, HPurple)
        at(
            root,
            text("GAME PLAY", 35f, HWhite, 0.05f, true),
            800f, 690f, 290f, 80f
        )

        // Barra inferior de volumen.
        panel(root, 1160f, 685f, 600f, 105f, 35f)
        at(root, glyph(1, HPurple), 1195f, 705f, 70f, 65f)
        at(root, text("Volumen", 30f, HPurple), 1290f, 695f, 160f, 40f)
        at(root, vol, 1310f, 730f, 420f, 45f)

        msg = text("", 22f, HBlue, 0f, true)
        at(root, msg, 500f, 800f, 880f, 30f)

        return root
    }
}
