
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

private val HCyan = Color.rgb(53, 239, 255)
private val HBlue = Color.rgb(22, 140, 255)
private val HPurple = Color.rgb(179, 76, 255)
private val HDark = Color.rgb(16, 27, 45)
private val HBlack = Color.rgb(5, 12, 27)
private val HWhite = Color.WHITE

private fun hudPath(
    l: Float,
    t: Float,
    r: Float,
    b: Float,
    cut: Float
): Path {
    return Path().apply {
        moveTo(l + cut, t)
        lineTo(r - cut, t)
        lineTo(r, t + cut)
        lineTo(r, b - cut)
        lineTo(r - cut, b)
        lineTo(l + cut, b)
        lineTo(l, b - cut)
        lineTo(l, t + cut)
        close()
    }
}

/* MARCO EXTERIOR COMPLETO */

class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun outline(
        canvas: Canvas,
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        cut: Float,
        color: Int,
        width: Float,
        alpha: Int
    ) {
        path.set(hudPath(l, t, r, b, cut))
        p.style = Paint.Style.STROKE
        p.shader = null
        p.strokeJoin = Paint.Join.ROUND
        p.strokeCap = Paint.Cap.ROUND
        p.color = color
        p.strokeWidth = width
        p.alpha = alpha
        canvas.drawPath(path, p)
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()

        val inset = 12f * s

        path.set(
            hudPath(
                l + inset,
                t + inset,
                r - inset,
                bottom - inset,
                68f * s
            )
        )

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.rgb(21, 43, 69),
                Color.rgb(12, 27, 48),
                Color.rgb(5, 14, 30)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(path, p)
        p.shader = null

        // Resplandor exterior
        outline(
            canvas, l + 10f * s, t + 10f * s,
            r - 10f * s, bottom - 10f * s,
            68f * s, HCyan, 22f * s, 28
        )

        // Contorno principal cian
        outline(
            canvas, l + 10f * s, t + 10f * s,
            r - 10f * s, bottom - 10f * s,
            68f * s, HCyan, 6f * s, 255
        )

        // Contorno morado exterior
        outline(
            canvas, l + 19f * s, t + 19f * s,
            r - 19f * s, bottom - 19f * s,
            62f * s, HPurple, 2.5f * s, 210
        )

        // Contorno azul interior
        outline(
            canvas, l + 27f * s, t + 27f * s,
            r - 27f * s, bottom - 27f * s,
            55f * s, HBlue, 2f * s, 190
        )

        p.style = Paint.Style.STROKE
        p.shader = null
        p.strokeCap = Paint.Cap.ROUND
        p.strokeJoin = Paint.Join.ROUND

        // Conexiones angulares de la cabecera izquierda
        p.color = HCyan
        p.strokeWidth = 4f * s
        p.alpha = 230

        val topY = t + 30f * s
        val leftX = l + 460f * s
        val centerX = l + 690f * s

        canvas.drawLine(
            leftX, topY + 35f * s,
            leftX + 120f * s, topY,
            p
        )
        canvas.drawLine(
            leftX + 120f * s, topY,
            centerX - 95f * s, topY,
            p
        )

        // Conexiones angulares de la cabecera derecha
        val rightX = r - 460f * s
        canvas.drawLine(
            rightX, topY + 35f * s,
            rightX - 120f * s, topY,
            p
        )
        canvas.drawLine(
            rightX - 120f * s, topY,
            centerX + 95f * s, topY,
            p
        )

        // Líneas moradas superiores
        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 210

        canvas.drawLine(
            l + 440f * s, t + 82f * s,
            l + 560f * s, t + 30f * s,
            p
        )
        canvas.drawLine(
            r - 440f * s, t + 82f * s,
            r - 560f * s, t + 30f * s,
            p
        )

        // Uniones inferiores de las placas
        p.color = HCyan
        p.strokeWidth = 5f * s
        p.alpha = 220

        val bottomY = bottom - 80f * s
        canvas.drawLine(
            l + 580f * s, bottomY,
            l + 700f * s, bottomY,
            p
        )
        canvas.drawLine(
            r - 580f * s, bottomY,
            r - 700f * s, bottomY,
            p
        )

        // Líneas moradas inferiores
        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 230

        canvas.drawLine(
            l + 110f * s, bottom - 24f * s,
            r - 110f * s, bottom - 24f * s,
            p
        )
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

/* PLACAS ANGULARES */

class HudPanel(private val cut: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()

        path.set(
            hudPath(
                l, t, r, bottom,
                cut.coerceAtLeast(8f)
            )
        )

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.rgb(27, 49, 76),
                Color.rgb(15, 31, 54),
                Color.rgb(7, 17, 34)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 13f
        p.color = HCyan
        p.alpha = 25
        canvas.drawPath(path, p)

        p.strokeWidth = 4f
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f
        p.alpha = 200
        canvas.drawPath(path, p)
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

/* BOTONES */

class HudTileDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()
        val k = 13f * s

        path.set(hudPath(l, t, r, bottom, k))

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, bottom,
            intArrayOf(
                Color.rgb(37, 59, 88),
                Color.rgb(20, 35, 59),
                Color.rgb(8, 19, 38)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 8f * s
        p.color = HCyan
        p.alpha = 30
        canvas.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.5f * s
        p.alpha = 190
        canvas.drawPath(path, p)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* MEDIDORES RAM FPS CPU */

class HudGauges(
    context: Context,
    private val s: Float,
    private val portrait: Boolean = false
) : View(context) {

    var ram = 0
        set(value) {
            field = value
            invalidate()
        }

    var fps = "--"
        set(value) {
            field = value
            invalidate()
        }

    var cpu = "--"
        set(value) {
            field = value
            invalidate()
        }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Las medidas se escalan aquí una sola vez.
        canvas.save()
        canvas.scale(s, s)

        val centers = floatArrayOf(120f, 340f, 560f)
        val cy = 190f
        val radius = 88f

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
            p.strokeWidth = 22f
            p.color = Color.rgb(35, 48, 70)
            p.clearShadowLayer()
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HPurple
            p.strokeWidth = 3f
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HCyan
            p.strokeWidth = 17f
            p.setShadowLayer(16f, 0f, 0f, HCyan)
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
            p.textSize = 48f
            p.color = HWhite
            p.setShadowLayer(10f, 0f, 0f, HPurple)
            canvas.drawText(labels[i], cx, cy + 8f, p)
            p.clearShadowLayer()

            p.textSize = 25f
            p.color = HWhite
            canvas.drawText(names[i], cx, cy + 55f, p)
        }

        canvas.restore()
    }
}

/* HUD COMPLETO */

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
        val lp = FrameLayout.LayoutParams(
            u(w),
            u(h)
        )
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
        gravity = if (center) {
            Gravity.CENTER
        } else {
            Gravity.CENTER_VERTICAL or Gravity.START
        }
        includeFontPadding = false
        setShadowLayer(5f * s, 0f, 0f, HCyan)
    }

    private fun addPanel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        cut: Float = 25f
    ) {
        val panel = View(ctx).apply {
            background = HudPanel(cut * s)
        }
        add(root, panel, x, y, w, h)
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
        return buildLandscape(items, bright, vol)
    }

    private fun buildLandscape(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar
    ): FrameLayout {

        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
        }

        // MARCO EXTERIOR
        val outer = View(ctx).apply {
            background = HudOuterDrawable(s)
        }
        add(root, outer, 8f, 8f, 1866f, 820f)

        // CABECERA IZQUIERDA
        addPanel(root, 65f, 28f, 440f, 115f, 42f)

        val sun = text("☼", 48f, HCyan, true)
        add(root, sun, 100f, 48f, 65f, 65f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                38f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 165f, 45f, 300f, 70f)

        // CABECERA CENTRAL
        addPanel(root, 690f, 18f, 500f, 130f, 55f)

        val title = text(
            "GAME PLAY",
            39f,
            HWhite,
            true
        )
        add(root, title, 700f, 35f, 480f, 90f)

        // CABECERA DERECHA
        addPanel(root, 1370f, 28f, 440f, 115f, 42f)

        val gameSpace = text(
            "GAME SPACE  ⊕",
            32f,
            HWhite,
            true
        )
        add(root, gameSpace, 1390f, 45f, 400f, 70f)

        // PESTAÑAS SUPERIORES
        section(root, "⌘  CONTROLS", 90f, 155f, 360f)
        section(root, "◉  PERFORMANCE", 590f, 155f, 700f)
        section(root, "✧  QUICK ACTIONS", 1370f, 155f, 360f)

        // PANEL IZQUIERDO
        addPanel(root, 75f, 205f, 470f, 405f, 30f)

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

            addItem(
                root,
                items[name],
                95f + col * 225f,
                225f + row * 95f,
                205f,
                80f
            )
        }

        // PANEL CENTRAL
        addPanel(root, 565f, 205f, 720f, 405f, 32f)

        // IMAGEN CENTRAL DEL PERSONAJE
        val banner = ImageView(ctx).apply {
            setImageResource(
                R.drawable.gameplay_personaje_banner
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.96f
        }
        add(root, banner, 585f, 220f, 680f, 375f)

        val shade = View(ctx).apply {
            setBackgroundColor(
                Color.parseColor("#33061020")
            )
        }
        add(root, shade, 585f, 220f, 680f, 375f)

        // MEDIDORES CENTRALES
        gauges = HudGauges(ctx, s)
        add(root, gauges, 585f, 220f, 680f, 375f)

        // PANEL DERECHO
        addPanel(root, 1305f, 205f, 475f, 405f, 30f)

        // IMAGEN LATERAL
        val sideImage = ImageView(ctx).apply {
            setImageResource(
                R.drawable.gameplay_personaje_banner
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, sideImage, 1325f, 220f, 435f, 175f)

        val sideShade = View(ctx).apply {
            setBackgroundColor(
                Color.parseColor("#66061020")
            )
        }
        add(root, sideShade, 1325f, 220f, 435f, 175f)

        val sideTitle = text(
            "GAME PLAY",
            31f,
            HCyan
        )
        add(root, sideTitle, 1350f, 255f, 360f, 45f)

        val sideSubtitle = text(
            "PLAY HARDER",
            24f,
            HWhite
        )
        add(root, sideSubtitle, 1350f, 305f, 360f, 40f)

        // ACCIONES DERECHAS
        addItem(
            root,
            items["Grabar"],
            1325f,
            410f,
            435f,
            85f
        )

        addItem(
            root,
            items["Apps flotantes"],
            1325f,
            510f,
            435f,
            85f
        )

        // PLACA INFERIOR IZQUIERDA
        addPanel(root, 90f, 655f, 560f, 135f, 45f)

        val brightTitle = text(
            "Brillo",
            25f,
            HCyan,
            true
        )
        add(root, brightTitle, 170f, 665f, 120f, 38f)

        val brightIcon = text(
            "☼",
            45f,
            HCyan,
            true
        )
        add(root, brightIcon, 115f, 700f, 65f, 65f)

        add(root, bright, 230f, 710f, 360f, 45f)

        // PLACA INFERIOR DERECHA
        addPanel(root, 1230f, 655f, 560f, 135f, 45f)

        val volTitle = text(
            "Volumen",
            25f,
            HPurple,
            true
        )
        add(root, volTitle, 1450f, 665f, 150f, 38f)

        val volIcon = text(
            "◖))",
            40f,
            HPurple,
            true
        )
        add(root, volIcon, 1270f, 700f, 90f, 65f)

        add(root, vol, 1390f, 710f, 340f, 45f)

        // PLACA HEXAGONAL CENTRAL INFERIOR
        addPanel(root, 710f, 650f, 460f, 145f, 55f)

        val bottomTitle = text(
            "GAME PLAY",
            34f,
            HWhite,
            true
        )
        add(root, bottomTitle, 735f, 675f, 410f, 85f)

        // MENSAJES DE ESTADO
        msg = text(
            "",
            18f,
            HCyan,
            true
        )
        add(root, msg, 700f, 800f, 500f, 25f)

        return root
    }

    private fun section(
        root: FrameLayout,
        title: String,
        x: Float,
        y: Float,
        w: Float
    ) {
        val v = text(title, 23f, HCyan, true)
        v.background = HudPanel(22f * s)
        add(root, v, x, y, w, 48f)
    }
}
