
package com.tuusuario.gameturbo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.SeekBar
import android.widget.TextClock
import android.widget.TextView

private val HCyan = Color.parseColor("#FF35EFFF")
private val HBlue = Color.parseColor("#FF168CFF")
private val HPurple = Color.parseColor("#FFB34CFF")
private val HDark = Color.parseColor("#FF101727")
private val HBlack = Color.parseColor("#E9081020")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FF65738D")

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
                Color.parseColor("#FF15263D"),
                Color.parseColor("#FF101A30"),
                Color.parseColor("#FF090F20")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 15f
        p.color = HCyan
        p.alpha = 35
        c.drawPath(path, p)

        p.strokeWidth = 4f
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f
        p.alpha = 190
        c.drawLine(l + k, bot - 3f, r - k, bot - 3f, p)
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
                Color.parseColor("#FF24344F"),
                Color.parseColor("#FF111D32"),
                Color.parseColor("#FF0A1224")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 8f * s
        p.color = HCyan
        p.alpha = 35
        c.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.5f * s
        p.alpha = 180
        c.drawLine(l + k, bot - 2f * s, r - k, bot - 2f * s, p)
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
            p.color = Color.parseColor("#FF26344A")
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HCyan
            p.setShadowLayer(18f, 0f, 0f, HCyan)
            canvas.drawArc(oval, 135f, 270f * values[i], false, p)
            p.clearShadowLayer()

            p.strokeWidth = 3f
            p.color = HPurple
            canvas.drawArc(oval, 135f, 270f, false, p)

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

class HudRed(private val ctx: Context, private val s: Float) {

    lateinit var gauges: HudGauges
    lateinit var msg: TextView

    private fun u(v: Float) =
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

    private fun panelBackground() = HudPanel(18f * s)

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

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {
        // El HUD conserva su formato horizontal compacto
        // tanto en pantalla vertical como horizontal.
        return buildCompact(items, bright, vol, onClose)
    }

    private fun buildCompact(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        onClose: () -> Unit
    ): FrameLayout {

        val root = FrameLayout(ctx)
        root.setBackgroundColor(Color.TRANSPARENT)
        root.clipChildren = false
        root.clipToPadding = false

        val frame = View(ctx)
        frame.background = panelBackground()
        add(root, frame, 8f, 8f, 1866f, 820f)

        // Encabezado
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
        add(root, clock, 90f, 25f, 300f, 65f)

        val title = text("GAME PLAY", 38f, HCyan, true)
        add(root, title, 690f, 20f, 500f, 65f)

        val rightTitle = text("GAME SPACE", 30f, HPurple, true)
        add(root, rightTitle, 1450f, 25f, 300f, 60f)

        // Títulos de las tres zonas
        section(root, "CONTROLES", 100f, 100f, 440f)
        section(root, "PERFORMANCE", 590f, 100f, 700f)
        section(root, "QUICK ACTIONS", 1330f, 100f, 450f)

        // Controles de la izquierda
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
            addItem(
                root,
                items[name],
                if (i % 2 == 0) 105f else 330f,
                175f + (i / 2) * 105f,
                205f,
                85f
            )
        }

        // Medidores centrales
        val gg = HudGauges(ctx, s)
        gauges = gg
        add(root, gg, 590f, 115f, 690f, 430f)

        // Acciones rápidas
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

        // Barras inferiores
        section(root, "BRILLO", 120f, 650f, 600f)
        add(root, bright, 145f, 705f, 540f, 45f)

        section(root, "VOLUMEN", 1160f, 650f, 600f)
        add(root, vol, 1185f, 705f, 540f, 45f)

        // Mensajes de estado
        msg = text("", 20f, HCyan, true)
        add(root, msg, 700f, 770f, 500f, 30f)

        return root
    }
}
