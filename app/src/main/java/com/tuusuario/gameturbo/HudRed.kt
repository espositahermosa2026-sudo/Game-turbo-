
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

private val HCyan = Color.parseColor("#FF42E9FF")
private val HBlue = Color.parseColor("#FF318BFF")
private val HPurple = Color.parseColor("#FFB34CFF")
private val HDark = Color.parseColor("#FF10213B")
private val HBlack = Color.parseColor("#FF071225")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FF9CB4D2")

// Paneles con esquinas cortadas y doble borde luminoso
class HudPanel(
    private val cut: Float,
    private val glow: Int = HCyan
) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun makePath(
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        k: Float
    ) {
        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k, t)
        path.lineTo(r, t + k)
        path.lineTo(r, b - k)
        path.lineTo(r - k, b)
        path.lineTo(l + k, b)
        path.lineTo(l, b - k)
        path.lineTo(l, t + k)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()
        val k = cut.coerceAtMost((r - l) / 4f)

        makePath(l, t, r, bottom, k)

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.parseColor("#FF1A3453"),
                Color.parseColor("#FF10213A"),
                Color.parseColor("#FF09152A")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.MITER

        p.color = glow
        p.strokeWidth = 15f
        p.alpha = 24
        canvas.drawPath(path, p)

        p.strokeWidth = 5f
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f
        p.alpha = 210
        canvas.drawPath(path, p)

        p.color = HWhite
        p.strokeWidth = 1f
        p.alpha = 65
        canvas.drawLine(l + k, t + 4f, r - k, t + 4f, p)
    }

    override fun setAlpha(alpha: Int) {
        p.alpha = alpha
        invalidateSelf()
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        p.colorFilter = colorFilter
        invalidateSelf()
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

// Paneles hexagonales para encabezados y zona inferior
class HudHexDrawable(
    private val s: Float,
    private val glow: Int = HCyan
) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()
        val cut = (38f * s).coerceAtMost((r - l) / 3f)

        path.reset()
        path.moveTo(l + cut, t)
        path.lineTo(r - cut, t)
        path.lineTo(r, t + (bottom - t) / 2f)
        path.lineTo(r - cut, bottom)
        path.lineTo(l + cut, bottom)
        path.lineTo(l, t + (bottom - t) / 2f)
        path.close()

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.parseColor("#FF1A3454"),
                Color.parseColor("#FF0B172D")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.color = glow
        p.strokeWidth = 13f * s
        p.alpha = 30
        canvas.drawPath(path, p)

        p.strokeWidth = 4f * s
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f * s
        p.alpha = 220
        canvas.drawPath(path, p)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

// Marco exterior completo
class HudOuterDrawable(
    private val s: Float
) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun polygon(
        canvas: Canvas,
        points: FloatArray,
        color: Int,
        width: Float,
        alpha: Int
    ) {
        path.reset()
        path.moveTo(points[0] * s, points[1] * s)

        var i = 2
        while (i < points.size) {
            path.lineTo(points[i] * s, points[i + 1] * s)
            i += 2
        }
        path.close()

        p.style = Paint.Style.STROKE
        p.color = color
        p.strokeWidth = width * s
        p.alpha = alpha
        p.strokeJoin = Paint.Join.MITER
        canvas.drawPath(path, p)
    }

    override fun draw(canvas: Canvas) {
        val w = bounds.width() / s
        val h = bounds.height() / s

        canvas.save()
        canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())

        // Silueta principal con esquinas diagonales
        val outer = floatArrayOf(
            48f, 8f,
            w - 48f, 8f,
            w - 8f, 48f,
            w - 8f, h - 48f,
            w - 48f, h - 8f,
            48f, h - 8f,
            8f, h - 48f,
            8f, 48f
        )

        polygon(canvas, outer, HCyan, 7f, 255)
        polygon(canvas, outer, HPurple, 2f, 210)

        val inner = floatArrayOf(
            58f, 18f,
            w - 58f, 18f,
            w - 18f, 58f,
            w - 18f, h - 58f,
            w - 58f, h - 18f,
            58f, h - 18f,
            18f, h - 58f,
            18f, 58f
        )

        polygon(canvas, inner, HBlue, 3f, 255)

        // Conexiones superiores hacia el encabezado central
        polygon(
            canvas,
            floatArrayOf(
                460f, 48f, 620f, 48f,
                680f, 18f, 600f, 82f,
                520f, 82f
            ),
            HCyan, 3f, 220
        )

        polygon(
            canvas,
            floatArrayOf(
                w - 460f, 48f, w - 620f, 48f,
                w - 680f, 18f, w - 600f, 82f,
                w - 520f, 82f
            ),
            HCyan, 3f, 220
        )

        // Líneas decorativas inferiores
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f * s
        p.color = HCyan
        p.alpha = 230

        canvas.drawLine(
            90f * s, (h - 34f) * s,
            (w / 2f - 210f) * s, (h - 34f) * s, p
        )

        canvas.drawLine(
            (w / 2f + 210f) * s, (h - 34f) * s,
            (w - 90f) * s, (h - 34f) * s, p
        )

        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

// Medidores RAM, FPS y CPU
class HudGauges(
    context: Context,
    private val s: Float,
    private val portrait: Boolean = false
) : View(context) {

    var ram = 0
    var fps = "--"
    var cpu = "--"

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.save()
        canvas.scale(s, s)

        val centers = floatArrayOf(120f, 340f, 560f)
        val cy = 220f
        val radius = 95f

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

        for (i in 0..2) {
            val cx = centers[i]

            oval.set(
                cx - radius,
                cy - radius,
                cx + radius,
                cy + radius
            )

            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = 25f
            p.color = Color.parseColor("#FF29334B")
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HPurple
            p.strokeWidth = 4f
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HCyan
            p.strokeWidth = 18f
            p.setShadowLayer(18f, 0f, 0f, HCyan)
            canvas.drawArc(
                oval,
                135f,
                270f * values[i],
                false,
                p
            )
            p.clearShadowLayer()

            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = 58f
            p.color = HWhite
            p.setShadowLayer(12f, 0f, 0f, HPurple)
            canvas.drawText(labels[i], cx, cy + 8f, p)
            p.clearShadowLayer()

            p.textSize = 27f
            p.color = HWhite
            canvas.drawText(names[i], cx, cy + 62f, p)
        }

        canvas.restore()
    }
}

class HudRed(
    private val ctx: Context,
    private val s: Float
) {

    lateinit var gauges: HudGauges
    lateinit var msg: TextView

    private fun u(v: Float): Int =
        (v * s).toInt().coerceAtLeast(1)

    private fun add(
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
        root.addView(view, lp)
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        center: Boolean = false
    ) = TextView(ctx).apply {
        text = value
        setTextColor(color)
        setTextSize(
            android.util.TypedValue.COMPLEX_UNIT_PX,
            size * s
        )
        typeface = Typeface.DEFAULT_BOLD
        gravity = if (center) Gravity.CENTER
        else Gravity.CENTER_VERTICAL or Gravity.START
        includeFontPadding = false
        setShadowLayer(5f * s, 0f, 0f, color)
    }

    private fun addPanel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        cut: Float = 25f,
        color: Int = HCyan
    ) {
        val v = View(ctx)
        v.background = HudPanel(cut * s, color)
        add(root, v, x, y, w, h)
    }

    private fun addHex(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        color: Int = HCyan
    ) {
        val v = View(ctx)
        v.background = HudHexDrawable(s, color)
        add(root, v, x, y, w, h)
    }

    private fun addItem(
        root: FrameLayout,
        item: View?,
        x: Float,
        y: Float,
        w: Float,
        h: Float
    ) {
        if (item == null) return

        item.background = HudPanel(15f * s, HBlue)
        item.elevation = 10f * s
        add(root, item, x, y, w, h)
    }

    private fun makeClock(): TextClock {
        return TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                37f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setShadowLayer(6f * s, 0f, 0f, HCyan)
        }
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {
        return buildComplete(items, bright, vol)
    }

    private fun buildComplete(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar
    ): FrameLayout {

        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
        }

        // Fondo general
        val background = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#E8071429"))
        }
        add(root, background, 0f, 0f, 1882f, 836f)

        // Marco exterior con sus líneas y conexiones
        val outer = View(ctx).apply {
            background = HudOuterDrawable(s)
        }
        add(root, outer, 0f, 0f, 1882f, 836f)

        // Líneas interiores del marco
        addPanel(root, 38f, 24f, 1806f, 788f, 42f, HBlue)

        // ───── ENCABEZADOS SUPERIORES ─────

        addHex(root, 65f, 38f, 475f, 125f, HCyan)
        addHex(root, 680f, 24f, 520f, 145f, HPurple)
        addHex(root, 1340f, 38f, 475f, 125f, HCyan)

        // Reloj y símbolo
        val sun = text("☼", 48f, HCyan, true)
        add(root, sun, 92f, 65f, 65f, 70f)

        add(root, makeClock(), 175f, 57f, 315f, 80f)

        // Título central
        val title = text("GAME PLAY", 38f, HWhite, true)
        title.setShadowLayer(9f * s, 0f, 0f, HCyan)
        add(root, title, 735f, 48f, 410f, 90f)

        // Encabezado derecho
        val gameSpace = text("GAME SPACE  ⊕", 32f, HWhite, true)
        add(root, gameSpace, 1390f, 55f, 390f, 85f)

        // ───── PANELES PRINCIPALES ─────

        addPanel(root, 62f, 180f, 500f, 475f, 36f)
        addPanel(root, 570f, 180f, 780f, 475f, 36f)
        addPanel(root, 1358f, 180f, 465f, 475f, 36f)

        // Encabezados de las tres zonas
        addHex(root, 82f, 175f, 385f, 65f, HCyan)
        addHex(root, 755f, 165f, 420f, 58f, HPurple)
        addHex(root, 1390f, 175f, 385f, 65f, HPurple)

        val controlsTitle = text("⌘ CONTROLS", 23f, HCyan, true)
        add(root, controlsTitle, 105f, 181f, 340f, 52f)

        val performanceTitle = text("◉ PERFORMANCE", 23f, HPurple, true)
        add(root, performanceTitle, 790f, 170f, 350f, 48f)

        val actionsTitle = text("✧ QUICK ACTIONS", 23f, HPurple, true)
        add(root, actionsTitle, 1415f, 181f, 340f, 52f)

        // ───── BOTONES IZQUIERDOS ─────

        val names = listOf(
            "Edit Keymap",
            "Girar pantalla",
            "Alto rend.",
            "Crosshair Assistant",
            "Bloq. notif.",
            "Limpiador de RAM",
            "Bloq. gestos",
            "Info real"
        )

        names.forEachIndexed { i, name ->
            val col = i % 2
            val row = i / 2

            val x = if (col == 0) 100f else 325f
            val y = 255f + row * 95f

            addItem(
                root,
                items[name],
                x,
                y,
                210f,
                82f
            )
        }

        // ───── IMAGEN CENTRAL ─────

        addPanel(root, 585f, 205f, 750f, 430f, 30f, HBlue)

        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.96f
        }
        add(root, banner, 605f, 220f, 710f, 400f)

        // Sombra para que los medidores resalten
        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#33030B20"))
        }
        add(root, shade, 605f, 220f, 710f, 400f)

        // Medidores sobre la imagen
        gauges = HudGauges(ctx, s)
        add(root, gauges, 615f, 225f, 690f, 410f)

        // ───── PANEL DERECHO ─────

        addPanel(root, 1375f, 255f, 430f, 380f, 25f, HPurple)

        val promoImage = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.95f
        }
        add(root, promoImage, 1390f, 265f, 400f, 195f)

        val promoShade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#55030A20"))
        }
        add(root, promoShade, 1390f, 265f, 400f, 195f)

        val promoTitle = text("GAME PLAY", 30f, HCyan)
        add(root, promoTitle, 1420f, 310f, 330f, 48f)

        val promoSubtitle = text("PLAY HARDER", 24f, HWhite)
        add(root, promoSubtitle, 1420f, 355f, 330f, 42f)

        addItem(
            root,
            items["Grabar"],
            1390f,
            475f,
            400f,
            75f
        )

        addItem(
            root,
            items["Apps flotantes"],
            1390f,
            560f,
            400f,
            75f
        )

        // ───── ZONA INFERIOR ─────

        addHex(root, 85f, 675f, 630f, 125f, HCyan)
        addHex(root, 765f, 665f, 350f, 145f, HPurple)
        addHex(root, 1165f, 675f, 630f, 125f, HCyan)

        // Brillo
        val brightnessIcon = text("☼", 48f, HCyan, true)
        add(root, brightnessIcon, 115f, 700f, 75f, 70f)

        val brightnessLabel = text("Brillo", 24f, HCyan)
        add(root, brightnessLabel, 220f, 685f, 220f, 40f)

        add(
            root,
            bright,
            245f,
            735f,
            400f,
            42f
        )

        // Volumen
        val volumeIcon = text("◖))", 38f, HPurple, true)
        add(root, volumeIcon, 1190f, 700f, 90f, 70f)

        val volumeLabel = text("Volumen", 24f, HPurple)
        add(root, volumeLabel, 1320f, 685f, 230f, 40f)

        add(
            root,
            vol,
            1320f,
            735f,
            400f,
            42f
        )

        // Título inferior central
        val bottomTitle = text("GAME PLAY", 34f, HWhite, true)
        bottomTitle.setShadowLayer(8f * s, 0f, 0f, HCyan)
        add(root, bottomTitle, 800f, 690f, 280f, 90f)

        // Mensajes de estado
        msg = text("", 19f, HCyan, true)
        add(root, msg, 710f, 805f, 460f, 25f)

        return root
    }
}
