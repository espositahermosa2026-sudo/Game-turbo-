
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
    val k = cut.coerceAtMost((r - l) / 2f)
        .coerceAtMost((b - t) / 2f)

    return Path().apply {
        moveTo(l + k, t)
        lineTo(r - k, t)
        lineTo(r, t + k)
        lineTo(r, b - k)
        lineTo(r - k, b)
        lineTo(l + k, b)
        lineTo(l, b - k)
        lineTo(l, t + k)
        close()
    }
}

/* MARCO EXTERIOR FUTURISTA */

class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun makeOuter(
        l: Float,
        t: Float,
        r: Float,
        b: Float
    ): Path {
        val a = 42f * s
        val c = 85f * s
        val d = 125f * s
        val top = 35f * s
        val bottom = 38f * s

        return Path().apply {
            moveTo(l + a, t + top)
            lineTo(l + c, t + top)
            lineTo(l + d, t)
            lineTo(l + 570f * s, t)
            lineTo(l + 625f * s, t + 24f * s)
            lineTo(r - 625f * s, t + 24f * s)
            lineTo(r - 570f * s, t)
            lineTo(r - d, t)
            lineTo(r - c, t + top)
            lineTo(r - a, t + top)
            lineTo(r, t + 82f * s)
            lineTo(r, b - 105f * s)
            lineTo(r - 38f * s, b - 105f * s)
            lineTo(r - 82f * s, b - 65f * s)
            lineTo(r - 330f * s, b - 65f * s)
            lineTo(r - 370f * s, b - bottom)
            lineTo(r - 650f * s, b - bottom)
            lineTo(r - 700f * s, b)
            lineTo(l + 700f * s, b)
            lineTo(l + 650f * s, b - bottom)
            lineTo(l + 370f * s, b - bottom)
            lineTo(l + 330f * s, b - 65f * s)
            lineTo(l + 82f * s, b - 65f * s)
            lineTo(l + 38f * s, b - 105f * s)
            lineTo(l, b - 105f * s)
            lineTo(l, t + 82f * s)
            close()
        }
    }

    private fun drawStroke(
        canvas: Canvas,
        shape: Path,
        color: Int,
        width: Float,
        alpha: Int
    ) {
        p.style = Paint.Style.STROKE
        p.shader = null
        p.color = color
        p.strokeWidth = width
        p.alpha = alpha
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE
        canvas.drawPath(shape, p)
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat() + 12f * s
        val t = b.top.toFloat() + 12f * s
        val r = b.right.toFloat() - 12f * s
        val bottom = b.bottom.toFloat() - 12f * s

        val outer = makeOuter(l, t, r, bottom)

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.rgb(22, 48, 77),
                Color.rgb(12, 29, 52),
                Color.rgb(5, 13, 29)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(outer, p)
        p.shader = null

        // Halo exterior
        drawStroke(canvas, outer, HCyan, 20f * s, 35)

        // Marco principal
        drawStroke(canvas, outer, HCyan, 5f * s, 255)

        // Segundo marco desplazado
        val inner = makeOuter(
            l + 12f * s,
            t + 12f * s,
            r - 12f * s,
            bottom - 12f * s
        )
        drawStroke(canvas, inner, HPurple, 2.5f * s, 220)

        // Línea azul interior
        val innerBlue = makeOuter(
            l + 22f * s,
            t + 22f * s,
            r - 22f * s,
            bottom - 22f * s
        )
        drawStroke(canvas, innerBlue, HBlue, 1.8f * s, 190)

        p.style = Paint.Style.STROKE
        p.shader = null
        p.strokeCap = Paint.Cap.SQUARE
        p.strokeJoin = Paint.Join.BEVEL

        // Detalles de la parte superior
        p.color = HCyan
        p.strokeWidth = 4f * s
        p.alpha = 240

        canvas.drawLine(
            l + 455f * s, t + 42f * s,
            l + 535f * s, t + 5f * s, p
        )
        canvas.drawLine(
            l + 535f * s, t + 5f * s,
            l + 660f * s, t + 5f * s, p
        )
        canvas.drawLine(
            r - 455f * s, t + 42f * s,
            r - 535f * s, t + 5f * s, p
        )
        canvas.drawLine(
            r - 535f * s, t + 5f * s,
            r - 660f * s, t + 5f * s, p
        )

        // Líneas moradas de cabecera
        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 230

        canvas.drawLine(
            l + 90f * s, t + 100f * s,
            l + 175f * s, t + 35f * s, p
        )
        canvas.drawLine(
            r - 90f * s, t + 100f * s,
            r - 175f * s, t + 35f * s, p
        )

        // Detalles laterales
        p.color = HBlue
        p.strokeWidth = 4f * s
        p.alpha = 220

        canvas.drawLine(
            l + 3f * s, t + 170f * s,
            l + 30f * s, t + 145f * s, p
        )
        canvas.drawLine(
            l + 3f * s, bottom - 170f * s,
            l + 30f * s, bottom - 145f * s, p
        )
        canvas.drawLine(
            r - 3f * s, t + 170f * s,
            r - 30f * s, t + 145f * s, p
        )
        canvas.drawLine(
            r - 3f * s, bottom - 170f * s,
            r - 30f * s, bottom - 145f * s, p
        )

        // Detalles inferiores
        p.color = HCyan
        p.strokeWidth = 4f * s
        p.alpha = 230

        canvas.drawLine(
            l + 550f * s, bottom - 42f * s,
            l + 680f * s, bottom - 42f * s, p
        )
        canvas.drawLine(
            r - 550f * s, bottom - 42f * s,
            r - 680f * s, bottom - 42f * s, p
        )

        p.color = HPurple
        p.strokeWidth = 2.5f * s
        canvas.drawLine(
            l + 180f * s, bottom - 22f * s,
            r - 180f * s, bottom - 22f * s, p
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

/* PLACAS CON ESQUINAS ESCALONADAS */

class HudPanel(private val cut: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun panelShape(
        l: Float,
        t: Float,
        r: Float,
        b: Float
    ): Path {
        val k = cut.coerceAtLeast(8f)
        val side = (k * 0.48f).coerceAtLeast(5f)

        return Path().apply {
            moveTo(l + k, t)
            lineTo(r - k * 1.35f, t)
            lineTo(r - side, t + side)
            lineTo(r, t + k)
            lineTo(r, b - k * 0.8f)
            lineTo(r - k * 0.8f, b)
            lineTo(l + k * 1.2f, b)
            lineTo(l, b - k)
            lineTo(l, t + k * 1.4f)
            lineTo(l + side, t + side)
            close()
        }
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()

        path.set(panelShape(l, t, r, bottom))

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.rgb(27, 53, 82),
                Color.rgb(15, 32, 56),
                Color.rgb(6, 16, 34)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE

        p.color = HCyan
        p.strokeWidth = 11f
        p.alpha = 28
        canvas.drawPath(path, p)

        p.strokeWidth = 3f
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.5f
        p.alpha = 210
        canvas.drawPath(path, p)

        // Línea decorativa superior
        p.color = HBlue
        p.strokeWidth = 2f
        p.alpha = 220
        canvas.drawLine(
            l + cut,
            t + 7f,
            r - cut * 1.5f,
            t + 7f,
            p
        )

        // Remate inferior
        p.color = HPurple
        p.strokeWidth = 3f
        canvas.drawLine(
            l + 22f,
            bottom - 5f,
            l + cut * 1.6f,
            bottom - 5f,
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

        val k = 16f * s
        val notch = 7f * s

        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k * 1.5f, t)
        path.lineTo(r - notch, t + notch)
        path.lineTo(r, t + k)
        path.lineTo(r, bottom - k)
        path.lineTo(r - k, bottom)
        path.lineTo(l + k * 1.5f, bottom)
        path.lineTo(l, bottom - k)
        path.lineTo(l, t + k)
        path.close()

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, bottom,
            intArrayOf(
                Color.rgb(39, 66, 98),
                Color.rgb(20, 38, 64),
                Color.rgb(8, 18, 37)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE

        p.strokeWidth = 8f * s
        p.color = HCyan
        p.alpha = 30
        canvas.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.2f * s
        p.alpha = 200
        canvas.drawPath(path, p)

        // Línea superior luminosa
        p.color = HBlue
        p.strokeWidth = 2f * s
        p.alpha = 220
        canvas.drawLine(
            l + 22f * s,
            t + 5f * s,
            r - 32f * s,
            t + 5f * s,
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

        // PLACA CENTRAL INFERIOR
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
