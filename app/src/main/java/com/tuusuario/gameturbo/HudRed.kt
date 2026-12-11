package com.tuusuario.gameturbo

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.PathShape
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewOutlineProvider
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

/* FORMA POLIGONAL COMPARTIDA PARA PANELES Y RECORTE DE IMÁGENES */
private fun createPanelPath(l: Float, t: Float, r: Float, b: Float, cut: Float): Path {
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

/* MARCO EXTERIOR FUTURISTA */
class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun makeOuter(l: Float, t: Float, r: Float, b: Float): Path {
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

    private fun drawStroke(canvas: Canvas, shape: Path, color: Int, width: Float, alpha: Int) {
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
                Color.argb(235, 22, 48, 77),
                Color.argb(242, 12, 29, 52),
                Color.argb(248, 5, 13, 29)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.alpha = 255
        canvas.drawPath(outer, p)
        p.shader = null

        // Halo exterior
        drawStroke(canvas, outer, HCyan, 22f * s, 40)

        // Marco principal
        drawStroke(canvas, outer, HCyan, 5.5f * s, 255)

        // Segundo marco desplazado
        val inner = makeOuter(l + 12f * s, t + 12f * s, r - 12f * s, bottom - 12f * s)
        drawStroke(canvas, inner, HPurple, 2.8f * s, 230)

        // Línea azul interior
        val innerBlue = makeOuter(l + 22f * s, t + 22f * s, r - 22f * s, bottom - 22f * s)
        drawStroke(canvas, innerBlue, HBlue, 1.8f * s, 195)

        p.style = Paint.Style.STROKE
        p.shader = null
        p.strokeCap = Paint.Cap.SQUARE
        p.strokeJoin = Paint.Join.BEVEL

        // Detalles superiores
        p.color = HCyan
        p.strokeWidth = 4f * s
        p.alpha = 240
        canvas.drawLine(l + 455f * s, t + 42f * s, l + 535f * s, t + 5f * s, p)
        canvas.drawLine(l + 535f * s, t + 5f * s, l + 660f * s, t + 5f * s, p)
        canvas.drawLine(r - 455f * s, t + 42f * s, r - 535f * s, t + 5f * s, p)
        canvas.drawLine(r - 535f * s, t + 5f * s, r - 660f * s, t + 5f * s, p)

        // Líneas moradas de cabecera
        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 230
        canvas.drawLine(l + 90f * s, t + 100f * s, l + 175f * s, t + 35f * s, p)
        canvas.drawLine(r - 90f * s, t + 100f * s, r - 175f * s, t + 35f * s, p)

        // Detalles laterales
        p.color = HBlue
        p.strokeWidth = 4f * s
        p.alpha = 220
        canvas.drawLine(l + 3f * s, t + 170f * s, l + 30f * s, t + 145f * s, p)
        canvas.drawLine(l + 3f * s, bottom - 170f * s, l + 30f * s, bottom - 145f * s, p)
        canvas.drawLine(r - 3f * s, t + 170f * s, r - 30f * s, t + 145f * s, p)
        canvas.drawLine(r - 3f * s, bottom - 170f * s, r - 30f * s, bottom - 145f * s, p)

        // Detalles inferiores
        p.color = HCyan
        p.strokeWidth = 4f * s
        p.alpha = 230
        canvas.drawLine(l + 550f * s, bottom - 42f * s, l + 680f * s, bottom - 42f * s, p)
        canvas.drawLine(r - 550f * s, bottom - 42f * s, r - 680f * s, bottom - 42f * s, p)

        p.color = HPurple
        p.strokeWidth = 2.5f * s
        canvas.drawLine(l + 180f * s, bottom - 22f * s, r - 180f * s, bottom - 22f * s, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* PLACAS CON ESQUINAS ESCALONADAS */
class HudPanel(private val cut: Float, private val drawFill: Boolean = true) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()

        path.set(createPanelPath(l, t, r, bottom, cut))

        if (drawFill) {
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
        }

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE

        p.color = HCyan
        p.strokeWidth = 11f
        p.alpha = 32
        canvas.drawPath(path, p)

        p.strokeWidth = 3f
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.6f
        p.alpha = 215
        canvas.drawPath(path, p)

        // Línea decorativa superior
        p.color = HBlue
        p.strokeWidth = 2f
        p.alpha = 220
        canvas.drawLine(l + cut, t + 7f, r - cut * 1.5f, t + 7f, p)

        // Remate inferior
        p.color = HPurple
        p.strokeWidth = 3f
        canvas.drawLine(l + 22f, bottom - 5f, l + cut * 1.6f, bottom - 5f, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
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
        p.alpha = 32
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
        canvas.drawLine(l + 22f * s, t + 5f * s, r - 32f * s, t + 5f * s, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* ICONOS VECTORIALES NITIDOS (SOL, BOCINA, GAMEPAD, RAYO) */
class HudVectorIcon(private val type: Int, private val color: Int) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = this@HudVectorIcon.color
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    override fun draw(canvas: Canvas) {
        val w = bounds.width().toFloat()
        val h = bounds.height().toFloat()
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.22f

        p.style = Paint.Style.STROKE
        p.strokeWidth = minOf(w, h) * 0.065f

        when (type) {
            0 -> { // Sol (Brillo / Hora)
                canvas.drawCircle(cx, cy, r, p)
                for (i in 0 until 8) {
                    val ang = Math.toRadians(i * 45.0)
                    val x1 = cx + (r * 1.45f * Math.cos(ang)).toFloat()
                    val y1 = cy + (r * 1.45f * Math.sin(ang)).toFloat()
                    val x2 = cx + (r * 1.95f * Math.cos(ang)).toFloat()
                    val y2 = cy + (r * 1.95f * Math.sin(ang)).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, p)
                }
            }
            1 -> { // Bocina (Volumen)
                val path = Path().apply {
                    moveTo(cx - r * 1.2f, cy - r * 0.5f)
                    lineTo(cx - r * 0.5f, cy - r * 0.5f)
                    lineTo(cx + r * 0.3f, cy - r * 1.2f)
                    lineTo(cx + r * 0.3f, cy + r * 1.2f)
                    lineTo(cx - r * 0.5f, cy + r * 0.5f)
                    lineTo(cx - r * 1.2f, cy + r * 0.5f)
                    close()
                }
                canvas.drawPath(path, p)
                canvas.drawArc(RectF(cx + r * 0.3f, cy - r * 0.7f, cx + r * 1.1f, cy + r * 0.7f), -50f, 100f, false, p)
                canvas.drawArc(RectF(cx + r * 0.4f, cy - r * 1.2f, cx + r * 1.6f, cy + r * 1.2f), -55f, 110f, false, p)
            }
            2 -> { // Rayo en círculo (Performance / Quick Actions)
                canvas.drawCircle(cx, cy, r * 1.65f, p)
                p.style = Paint.Style.FILL
                val bolt = Path().apply {
                    moveTo(cx + r * 0.15f, cy - r * 0.9f)
                    lineTo(cx - r * 0.55f, cy + r * 0.1f)
                    lineTo(cx - r * 0.05f, cy + r * 0.1f)
                    lineTo(cx - r * 0.25f, cy + r * 0.9f)
                    lineTo(cx + r * 0.55f, cy - r * 0.1f)
                    lineTo(cx + r * 0.05f, cy - r * 0.1f)
                    close()
                }
                canvas.drawPath(bolt, p)
            }
            3 -> { // Cápsula Control / Game Space
                val rect = RectF(cx - r * 1.6f, cy - r * 0.95f, cx + r * 1.6f, cy + r * 0.95f)
                canvas.drawRoundRect(rect, r * 0.95f, r * 0.95f, p)
                // Cruceta
                canvas.drawLine(cx - r * 0.95f, cy, cx - r * 0.45f, cy, p)
                canvas.drawLine(cx - r * 0.7f, cy - r * 0.25f, cx - r * 0.7f, cy + r * 0.25f, p)
                // Botones
                p.style = Paint.Style.FILL
                canvas.drawCircle(cx + r * 0.65f, cy - r * 0.22f, r * 0.16f, p)
                canvas.drawCircle(cx + r * 0.95f, cy + r * 0.18f, r * 0.16f, p)
            }
        }
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter }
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
        set(value) { field = value; invalidate() }

    var fps = "--"
        set(value) { field = value; invalidate() }

    var cpu = "--"
        set(value) { field = value; invalidate() }

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val oval = RectF()
    private val badgeRect = RectF()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        canvas.save()
        canvas.scale(s, s)

        val centers = floatArrayOf(120f, 340f, 560f)
        val cy = 175f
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

            oval.set(cx - radius, cy - radius, cx + radius, cy + radius)

            // Fondo del arco
            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = 22f
            p.color = Color.argb(170, 22, 34, 54)
            p.clearShadowLayer()
            canvas.drawArc(oval, 135f, 270f, false, p)

            // Borde sutil morado
            p.color = HPurple
            p.strokeWidth = 3f
            canvas.drawArc(oval, 135f, 270f, false, p)

            // Progreso cian brillante (FPS en tono morado/cian como en referencia)
            val arcColor = if (i == 1) Color.rgb(150, 110, 255) else HCyan
            p.color = arcColor
            p.strokeWidth = 17f
            p.setShadowLayer(16f, 0f, 0f, arcColor)
            canvas.drawArc(oval, 135f, 270f * values[i], false, p)
            p.clearShadowLayer()

            // Valor numérico
            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = 48f
            p.color = if (i == 1) Color.rgb(210, 150, 255) else HCyan
            p.setShadowLayer(10f, 0f, 0f, HPurple)
            canvas.drawText(labels[i], cx, cy + 10f, p)
            p.clearShadowLayer()

            // Etiqueta RAM / FPS / CPU
            p.textSize = 23f
            p.color = HWhite
            canvas.drawText(names[i], cx, cy + 52f, p)

            // Pequeño icono inferior debajo de cada indicador
            val by = cy + 125f
            badgeRect.set(cx - 16f, by - 16f, cx + 16f, by + 16f)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = if (i == 1) HPurple else HCyan
            canvas.drawRoundRect(badgeRect, 6f, 6f, p)
            if (i != 1) {
                badgeRect.set(cx - 7f, by - 7f, cx + 7f, by + 7f)
                canvas.drawRect(badgeRect, p)
            }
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

    private fun u(v: Float): Int = (v * s).toInt().coerceAtLeast(1)

    private fun add(root: FrameLayout, view: View, x: Float, y: Float, w: Float, h: Float) {
        val lp = FrameLayout.LayoutParams(u(w), u(h)).apply {
            gravity = Gravity.TOP or Gravity.START
            leftMargin = u(x)
            topMargin = u(y)
        }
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
        setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s)
        typeface = Typeface.DEFAULT_BOLD
        gravity = if (center) Gravity.CENTER else (Gravity.CENTER_VERTICAL or Gravity.START)
        includeFontPadding = false
        setShadowLayer(5f * s, 0f, 0f, HCyan)
    }

    private fun addPanel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        cut: Float = 25f,
        drawFill: Boolean = true
    ) {
        val panel = View(ctx).apply {
            background = HudPanel(cut * s, drawFill)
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

    /* RECORTE POLIGONAL PARA QUE LA IMAGEN NO SE SALGA DE LAS ESQUINAS DEL PANEL */
    private fun clipToPanelShape(view: View, cut: Float) {
        view.outlineProvider = object : ViewOutlineProvider() {
            override fun getOutline(v: View, outline: Outline) {
                val path = createPanelPath(0f, 0f, v.width.toFloat(), v.height.toFloat(), cut * s)
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    outline.setPath(path)
                } else {
                    @Suppress("DEPRECATION")
                    outline.setConvexPath(path)
                }
            }
        }
        view.clipToOutline = true
    }

    /* ESTILO NEON CON ROMBO PARA BRILLO Y VOLUMEN */
    private fun styleNeonSeekBar(bar: SeekBar, accentColor: Int) {
        val bg = GradientDrawable().apply {
            setColor(Color.rgb(25, 42, 68))
            cornerRadius = 4f * s
        }
        val prog = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(HBlue, accentColor)
        ).apply {
            cornerRadius = 4f * s
        }
        val clip = ClipDrawable(prog, Gravity.START, ClipDrawable.HORIZONTAL)
        bar.progressDrawable = LayerDrawable(arrayOf(bg, clip)).apply {
            setId(0, android.R.id.background)
            setId(1, android.R.id.progress)
        }

        // Thumb en forma de rombo
        val size = 28f
        val diamond = Path().apply {
            moveTo(size / 2f, 0f)
            lineTo(size, size / 2f)
            lineTo(size / 2f, size)
            lineTo(0f, size / 2f)
            close()
        }
        val thumbDrawable = ShapeDrawable(PathShape(diamond, size, size)).apply {
            intrinsicWidth = u(26f)
            intrinsicHeight = u(26f)
            paint.color = accentColor
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(8f, 0f, 0f, accentColor)
        }
        bar.thumb = thumbDrawable
        bar.splitTrack = false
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

        // CABECERA IZQUIERDA (HORA)
        addPanel(root, 65f, 28f, 440f, 115f, 42f)

        val sun = View(ctx).apply {
            background = HudVectorIcon(0, HCyan)
        }
        add(root, sun, 100f, 52f, 62f, 62f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 38f * s)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 165f, 45f, 300f, 70f)

        // CABECERA CENTRAL (GAME PLAY)
        addPanel(root, 690f, 18f, 500f, 130f, 55f)
        add(root, text("GAME PLAY", 39f, HWhite, true), 700f, 35f, 480f, 90f)

        // CABECERA DERECHA (GAME SPACE)
        addPanel(root, 1370f, 28f, 440f, 115f, 42f)
        add(root, text("GAME SPACE", 32f, HWhite, true), 1380f, 45f, 330f, 70f)
        val spaceIcon = View(ctx).apply {
            background = HudVectorIcon(3, HCyan)
        }
        add(root, spaceIcon, 1705f, 54f, 65f, 52f)

        // PESTAÑAS SUPERIORES CON ICONOS VECTORIALES
        section(root, "CONTROLS", 3, 90f, 155f, 360f)
        section(root, "PERFORMANCE", 2, 590f, 155f, 700f)
        section(root, "QUICK ACTIONS", 2, 1370f, 155f, 360f)

        // PANEL IZQUIERDO (CONTROLES)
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

        // PANEL CENTRAL (PERSONAJE + MEDIDORES)
        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.96f
        }
        clipToPanelShape(banner, 32f)
        add(root, banner, 565f, 205f, 720f, 405f)

        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#33061020"))
        }
        clipToPanelShape(shade, 32f)
        add(root, shade, 565f, 205f, 720f, 405f)

        // Borde neón encima de la imagen recortada
        addPanel(root, 565f, 205f, 720f, 405f, 32f, drawFill = false)

        // Medidores centrales
        gauges = HudGauges(ctx, s)
        add(root, gauges, 585f, 220f, 680f, 375f)

        // PANEL DERECHO (QUICK ACTIONS)
        addPanel(root, 1305f, 205f, 475f, 405f, 30f)

        val sideImage = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        clipToPanelShape(sideImage, 16f)
        add(root, sideImage, 1325f, 220f, 435f, 175f)

        val sideShade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#55061020"))
        }
        clipToPanelShape(sideShade, 16f)
        add(root, sideShade, 1325f, 220f, 435f, 175f)

        // Marco fino sobre la miniatura derecha
        addPanel(root, 1325f, 220f, 435f, 175f, 16f, drawFill = false)

        add(root, text("GAME PLAY", 31f, HCyan), 1350f, 255f, 360f, 45f)
        add(root, text("PLAY HARDER", 24f, HWhite), 1350f, 305f, 360f, 40f)

        addItem(root, items["Grabar"], 1325f, 410f, 435f, 85f)
        addItem(root, items["Apps flotantes"], 1325f, 510f, 435f, 85f)

        // PLACA INFERIOR IZQUIERDA (BRILLO)
        addPanel(root, 90f, 655f, 560f, 135f, 45f)
        add(root, text("Brillo", 25f, HCyan, true), 170f, 665f, 120f, 38f)

        val brightIcon = View(ctx).apply {
            background = HudVectorIcon(0, HCyan)
        }
        add(root, brightIcon, 118f, 700f, 60f, 60f)

        styleNeonSeekBar(bright, HCyan)
        add(root, bright, 230f, 710f, 360f, 45f)

        // PLACA INFERIOR DERECHA (VOLUMEN)
        addPanel(root, 1230f, 655f, 560f, 135f, 45f)
        add(root, text("Volumen", 25f, HPurple, true), 1450f, 665f, 150f, 38f)

        val volIcon = View(ctx).apply {
            background = HudVectorIcon(1, HPurple)
        }
        add(root, volIcon, 1275f, 700f, 64f, 60f)

        styleNeonSeekBar(vol, HCyan)
        add(root, vol, 1390f, 710f, 340f, 45f)

        // PLACA CENTRAL INFERIOR
        addPanel(root, 710f, 650f, 460f, 145f, 55f)
        add(root, text("GAME PLAY", 34f, HWhite, true), 735f, 675f, 410f, 85f)

        // MENSAJES DE ESTADO
        msg = text("", 18f, HCyan, true)
        add(root, msg, 700f, 800f, 500f, 25f)

        return root
    }

    private fun section(
        root: FrameLayout,
        title: String,
        iconType: Int,
        x: Float,
        y: Float,
        w: Float
    ) {
        val bg = View(ctx).apply {
            background = HudPanel(22f * s)
        }
        add(root, bg, x, y, w, 48f)

        val icon = View(ctx).apply {
            background = HudVectorIcon(iconType, HCyan)
        }
        add(root, icon, x + 24f, y + 6f, 36f, 36f)

        val v = text(title, 22f, HCyan, true)
        add(root, v, x + 45f, y, w - 60f, 48f)
    }
}
