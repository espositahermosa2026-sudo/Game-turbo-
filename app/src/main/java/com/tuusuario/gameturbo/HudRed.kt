
package com.tuusuario.gameturbo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextClock
import android.widget.TextView

private val HCyan = Color.parseColor("#FF35EFFF")
private val HBlue = Color.parseColor("#FF168CFF")
private val HPurple = Color.parseColor("#FFB34CFF")
private val HDark = Color.parseColor("#FF101727")
private val HBlack = Color.parseColor("#FF080F20")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FF9BAAC4")

class HudPanel(private val cut: Float) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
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
            l, t, r, bot,
            intArrayOf(
                Color.parseColor("#FF172943"),
                Color.parseColor("#FF101B32"),
                HBlack
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 20f
        p.color = HCyan
        p.alpha = 25
        c.drawPath(path, p)

        p.strokeWidth = 5f
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f
        p.alpha = 210
        c.drawPath(path, p)

        p.color = HWhite
        p.strokeWidth = 1f
        p.alpha = 70
        c.drawLine(l + k, t + 4f, r - k, t + 4f, p)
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
                Color.parseColor("#FF253B59"),
                Color.parseColor("#FF14233B"),
                Color.parseColor("#FF0B1529")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 9f * s
        p.color = HCyan
        p.alpha = 30
        c.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.5f * s
        p.alpha = 180
        c.drawPath(path, p)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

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
            p.strokeWidth = 3f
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
            p.color = HCyan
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
        setShadowLayer(5f * s, 0f, 0f, HCyan)
    }

    private fun panelBackground() =
        HudPanel(20f * s)

    private fun section(
        root: FrameLayout,
        title: String,
        x: Float,
        y: Float,
        w: Float
    ) {
        val v = text(title, 23f, HCyan, true)
        v.background = panelBackground()
        add(root, v, x, y, w, 48f)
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

        item.background = HudTileDrawable(s)
        item.elevation = 12f * s
        add(root, item, x, y, w, h)
    }

    private fun decorativeLine(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        color: Int,
        alphaValue: Int = 220
    ) {
        val line = View(ctx).apply {
            setBackgroundColor(color)
            alpha = alphaValue / 255f
        }
        add(root, line, x, y, w, h)
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {
        return buildCompact(items, bright, vol)
    }

    private fun buildCompact(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar
    ): FrameLayout {

        val root = FrameLayout(ctx)
        root.setBackgroundColor(Color.TRANSPARENT)
        root.clipChildren = false
        root.clipToPadding = false

        // Marco exterior
        val outer = View(ctx).apply {
            background = HudPanel(38f * s)
            elevation = 18f * s
        }
        add(root, outer, 8f, 8f, 1866f, 820f)

        // Marco interior
        val inner = View(ctx).apply {
            background = HudPanel(30f * s)
        }
        add(root, inner, 18f, 18f, 1846f, 800f)

        // Bordes decorativos superiores e inferiores
        decorativeLine(root, 100f, 22f, 420f, 3f, HCyan)
        decorativeLine(root, 1360f, 22f, 390f, 3f, HPurple)
        decorativeLine(root, 100f, 810f, 500f, 2f, HPurple)
        decorativeLine(root, 1250f, 810f, 500f, 2f, HCyan)

        // Esquinas decorativas
        decorativeLine(root, 28f, 65f, 4f, 120f, HCyan)
        decorativeLine(root, 1850f, 65f, 4f, 120f, HPurple)
        decorativeLine(root, 28f, 650f, 4f, 120f, HPurple)
        decorativeLine(root, 1850f, 650f, 4f, 120f, HCyan)

        // Encabezado: reloj
        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                42f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 90f, 30f, 300f, 65f)

        // Título central
        val title = text("GAME PLAY", 38f, HCyan, true)
        add(root, title, 690f, 20f, 500f, 65f)

        // Encabezado derecho
        val gameSpace = text("GAME SPACE", 30f, HPurple, true)
        add(root, gameSpace, 1450f, 25f, 300f, 60f)

        decorativeLine(root, 700f, 90f, 480f, 2f, HCyan)
        decorativeLine(root, 1450f, 90f, 300f, 2f, HPurple)

        // Títulos de las tres zonas
        section(root, "CONTROLES", 100f, 100f, 440f)
        section(root, "PERFORMANCE", 590f, 100f, 700f)
        section(root, "QUICK ACTIONS", 1330f, 100f, 450f)

        // PANEL IZQUIERDO
        val controlsFrame = View(ctx).apply {
            background = HudPanel(30f * s)
            elevation = 12f * s
        }
        add(root, controlsFrame, 90f, 155f, 460f, 390f)

        decorativeLine(root, 125f, 160f, 390f, 3f, HCyan)
        decorativeLine(root, 125f, 530f, 390f, 2f, HPurple)
        decorativeLine(root, 100f, 185f, 5f, 325f, HCyan)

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

            val x = if (col == 0) 115f else 330f
            val y = 175f + row * 88f

            addItem(
                root,
                items[name],
                x,
                y,
                200f,
                76f
            )
        }

        // PANEL CENTRAL
        val centerFrame = View(ctx).apply {
            background = HudPanel(30f * s)
            elevation = 10f * s
        }
        add(root, centerFrame, 580f, 155f, 720f, 390f)

        // Imagen del personaje
        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.92f
        }
        add(root, banner, 600f, 175f, 680f, 350f)

        // Sombra para los medidores
        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#66061020"))
        }
        add(root, shade, 600f, 175f, 680f, 350f)

        // Medidores encima de la imagen
        val gg = HudGauges(ctx, s)
        gauges = gg
        add(root, gg, 590f, 115f, 690f, 430f)

        // PANEL DERECHO
        val actionsFrame = View(ctx).apply {
            background = HudPanel(30f * s)
            elevation = 10f * s
        }
        add(root, actionsFrame, 1320f, 155f, 460f, 390f)

        decorativeLine(root, 1350f, 160f, 400f, 3f, HPurple)
        decorativeLine(root, 1350f, 530f, 400f, 2f, HCyan)

        addItem(
            root,
            items["Grabar"],
            1340f,
            205f,
            430f,
            90f
        )

        addItem(
            root,
            items["Apps flotantes"],
            1340f,
            335f,
            430f,
            90f
        )

        // PANEL INFERIOR: BRILLO
        section(root, "BRILLO", 120f, 650f, 600f)

        val brightFrame = View(ctx).apply {
            background = HudPanel(18f * s)
        }
        add(root, brightFrame, 120f, 700f, 600f, 65f)
        add(root, bright, 145f, 710f, 540f, 45f)

        // PANEL INFERIOR: VOLUMEN
        section(root, "VOLUMEN", 1160f, 650f, 600f)

        val volFrame = View(ctx).apply {
            background = HudPanel(18f * s)
        }
        add(root, volFrame, 1160f, 700f, 600f, 65f)
        add(root, vol, 1185f, 710f, 540f, 45f)

        // Mensaje de estado
        msg = text("", 20f, HCyan, true)
        add(root, msg, 700f, 770f, 500f, 30f)

        // Indicadores decorativos inferiores
        decorativeLine(root, 740f, 815f, 120f, 3f, HCyan)
        decorativeLine(root, 900f, 815f, 120f, 3f, HPurple)

        return root
    }
}
