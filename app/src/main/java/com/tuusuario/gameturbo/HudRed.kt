
package com.tuusuario.gameturbo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.Drawable
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextClock
import android.widget.TextView

private val HRed = Color.parseColor("#FFFF3045")
private val HDarkRed = Color.parseColor("#FF8D1024")
private val HMetal = Color.parseColor("#FF101014")
private val HBlack = Color.parseColor("#FF050507")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FFBFC0C5")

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
            intArrayOf(HMetal, Color.parseColor("#FF19191E"), HBlack),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 12f
        p.color = HRed
        p.alpha = 35
        c.drawPath(path, p)

        p.strokeWidth = 3f
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HWhite
        p.strokeWidth = 1.5f
        p.alpha = 65
        c.drawLine(l + k, t + 3f, r - k, t + 3f, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) {
        p.colorFilter = colorFilter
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
        val k = 10f * s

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
                Color.parseColor("#FF29292F"),
                Color.parseColor("#FF151519"),
                HBlack
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeWidth = 7f * s
        p.color = HRed
        p.alpha = 35
        c.drawPath(path, p)

        p.strokeWidth = 2f * s
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HWhite
        p.alpha = 70
        p.strokeWidth = 1f * s
        c.drawLine(l + k, t + 3f * s, r - k, t + 3f * s, p)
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
        val c = canvas
        c.save()
        c.scale(s, s)

        val centers = if (portrait) {
            floatArrayOf(75f, 215f, 355f)
        } else {
            floatArrayOf(120f, 340f, 560f)
        }

        val cy = if (portrait) 85f else 220f
        val radius = if (portrait) 48f else 95f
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
            p.strokeWidth = if (portrait) 9f else 25f
            p.strokeCap = Paint.Cap.ROUND
            p.color = Color.parseColor("#FF29292F")
            c.drawArc(oval, 135f, 270f, false, p)

            p.strokeWidth = if (portrait) 7f else 18f
            p.color = HRed
            c.drawArc(oval, 135f, 270f * values[i], false, p)

            p.strokeWidth = 2f
            p.color = HWhite
            p.alpha = 90
            c.drawArc(oval, 205f, 125f, false, p)
            p.alpha = 255

            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = if (portrait) 24f else 58f
            p.color = HRed
            c.drawText(labels[i], cx, cy + 8f, p)

            p.textSize = if (portrait) 15f else 27f
            p.color = HWhite
            c.drawText(names[i], cx, cy + if (portrait) 29f else 62f, p)
        }

        c.restore()
    }
}

class HudRed(private val ctx: Context, private val s: Float) {
    lateinit var gauges: HudGauges
    lateinit var msg: TextView

    private fun u(v: Float) = (v * s).toInt().coerceAtLeast(1)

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
        setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size * s)
        typeface = Typeface.DEFAULT_BOLD
        gravity = if (center) Gravity.CENTER
        else Gravity.CENTER_VERTICAL or Gravity.START
        includeFontPadding = false
        setShadowLayer(2f * s, 0f, 1f * s, HRed)
    }

    private fun background() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(HMetal, Color.parseColor("#FF17171C"), HBlack)
    ).apply {
        cornerRadius = 18f * s
        setStroke(u(2f), HRed)
    }

    private fun section(
        root: FrameLayout,
        title: String,
        x: Float,
        y: Float,
        w: Float
    ) {
        val v = text(title, 23f, HRed, true)
        v.background = background()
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
        item.elevation = 8f * s
        add(root, item, x, y, w, h)
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {
        return if (portrait) {
            buildPortrait(items, bright, vol, onClose)
        } else {
            buildLandscape(items, bright, vol, onClose)
        }
    }

    private fun buildPortrait(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        onClose: () -> Unit
    ): FrameLayout {
        val root = FrameLayout(ctx)
        root.setBackgroundColor(HBlack)
        root.clipChildren = false
        root.clipToPadding = false

        val frame = View(ctx).apply {
            background = background()
        }
        add(root, frame, 8f, 8f, 414f, 884f)

        val title = text("GAME TURBO", 30f, HRed, true)
        add(root, title, 20f, 15f, 390f, 45f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                19f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 20f, 58f, 390f, 32f)

        section(root, "RENDIMIENTO EN TIEMPO REAL", 15f, 96f, 400f)

        val gg = HudGauges(ctx, s, true)
        gauges = gg
        add(root, gg, 15f, 145f, 400f, 115f)

        section(root, "CONTROLES", 15f, 267f, 400f)

        val names = listOf(
            "Edit Keymap",
            "Girar pantalla",
            "Alto rend.",
            "Crosshair Assistant",
            "Bloq. notif.",
            "Limpiador de RAM",
            "Bloq. gestos",
            "Info real",
            "Grabar",
            "Apps flotantes"
        )

        val xs = floatArrayOf(18f, 222f)
        val startY = 325f
        val rowH = 76f

        names.forEachIndexed { i, name ->
            addItem(
                root,
                items[name],
                xs[i % 2],
                startY + (i / 2) * rowH,
                190f,
                68f
            )
        }

        section(root, "AJUSTES", 15f, 715f, 400f)

        val brightTitle = text("BRILLO", 16f, HWhite)
        add(root, brightTitle, 20f, 765f, 90f, 30f)
        add(root, bright, 110f, 760f, 290f, 42f)

        val volTitle = text("VOLUMEN", 16f, HWhite)
        add(root, volTitle, 20f, 820f, 90f, 30f)
        add(root, vol, 110f, 815f, 290f, 42f)

        msg = text("", 13f, HRed, true)
        add(root, msg, 15f, 860f, 400f, 25f)

        return root
    }

    private fun buildLandscape(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        onClose: () -> Unit
    ): FrameLayout {
        val root = FrameLayout(ctx)
        root.setBackgroundColor(HBlack)
        root.clipChildren = false
        root.clipToPadding = false

        val frame = View(ctx).apply {
            background = background()
        }
        add(root, frame, 8f, 8f, 1866f, 820f)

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
        add(root, clock, 120f, 65f, 420f, 95f)

        val title = text("GAME TURBO", 45f, HRed, true)
        add(root, title, 690f, 55f, 500f, 100f)

        section(root, "CONTROLES", 100f, 175f, 440f)
        section(root, "RENDIMIENTO", 590f, 175f, 700f)
        section(root, "ACCIONES RÁPIDAS", 1330f, 175f, 450f)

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
                250f + (i / 2) * 100f,
                205f,
                85f
            )
        }

        val gg = HudGauges(ctx, s)
        gauges = gg
        add(root, gg, 590f, 205f, 690f, 430f)

        addItem(root, items["Grabar"], 1340f, 300f, 430f, 90f)
        addItem(root, items["Apps flotantes"], 1340f, 420f, 430f, 90f)

        section(root, "BRILLO", 120f, 685f, 600f)
        add(root, bright, 145f, 735f, 540f, 45f)

        section(root, "VOLUMEN", 1160f, 685f, 600f)
        add(root, vol, 1185f, 735f, 540f, 45f)

        msg = text("", 20f, HRed, true)
        add(root, msg, 500f, 790f, 880f, 30f)

        return root
    }
}
