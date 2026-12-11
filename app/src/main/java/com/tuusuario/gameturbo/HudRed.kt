package com.tuusuario.gameturbo

import android.content.Context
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
private val HPurple = Color.rgb(185, 72, 255)
private val HWhite = Color.WHITE

/* HEXÁGONO SIMÉTRICO (PARA PLACAS GAME PLAY ARRIBA Y ABAJO) */
private fun createHexPath(l: Float, t: Float, r: Float, b: Float, pointW: Float): Path {
    val cy = (t + b) / 2f
    return Path().apply {
        moveTo(l + pointW, t)
        lineTo(r - pointW, t)
        lineTo(r, cy)
        lineTo(r - pointW, b)
        lineTo(l + pointW, b)
        lineTo(l, cy)
        close()
    }
}

/* PLACA DE CABECERA LATERAL (HORA / GAME SPACE) Y PESTAÑAS */
private fun createWingHeaderPath(l: Float, t: Float, r: Float, b: Float, cut: Float, flipX: Boolean = false): Path {
    val cy = (t + b) / 2f
    return if (!flipX) {
        Path().apply {
            moveTo(l + cut, t)
            lineTo(r - cut * 0.7f, t)
            lineTo(r, cy)
            lineTo(r - cut * 0.7f, b)
            lineTo(l + cut * 0.6f, b)
            lineTo(l, b - cut * 0.6f)
            lineTo(l, t + cut)
            close()
        }
    } else {
        Path().apply {
            moveTo(l + cut * 0.7f, t)
            lineTo(r - cut, t)
            lineTo(r, t + cut)
            lineTo(r, b - cut * 0.6f)
            lineTo(r - cut * 0.6f, b)
            lineTo(l + cut * 0.7f, b)
            lineTo(l, cy)
            close()
        }
    }
}

/* CHASIS MODULAR DE 3 ALAS (EXACTO A LA REFERENCIA 47433_2.jpg) */
class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    // Silueta exterior completa con hendiduras entre alas y centro
    private fun makeChasisPath(inset: Float): Path {
        val l = bounds.left + inset
        val t = bounds.top + inset
        val r = bounds.right - inset
        val b = bounds.bottom - inset

        return Path().apply {
            // Arranca arriba-izquierda (ala izquierda)
            moveTo(l + 95f * s, t + 12f * s)
            lineTo(l + 470f * s, t + 12f * s)
            // Baja hacia el puente central izquierdo
            lineTo(l + 545f * s, t + 65f * s)
            lineTo(l + 685f * s, t + 65f * s)
            // Sube ligeramente alrededor del hexágono central superior
            lineTo(l + 735f * s, t + 20f * s)
            lineTo(r - 735f * s, t + 20f * s)
            // Baja hacia el puente central derecho
            lineTo(r - 685f * s, t + 65f * s)
            lineTo(r - 545f * s, t + 65f * s)
            // Sube al ala derecha
            lineTo(r - 470f * s, t + 12f * s)
            lineTo(r - 95f * s, t + 12f * s)
            // Esquina superior derecha y costado derecho
            lineTo(r - 12f * s, t + 95f * s)
            lineTo(r - 12f * s, b - 115f * s)
            // Esquina inferior derecha (ala volumen)
            lineTo(r - 95f * s, b - 25f * s)
            lineTo(r - 610f * s, b - 25f * s)
            // Sube al hueco central inferior
            lineTo(r - 675f * s, b - 75f * s)
            lineTo(l + 675f * s, b - 75f * s)
            // Baja al ala inferior izquierda (brillo)
            lineTo(l + 610f * s, b - 25f * s)
            lineTo(l + 95f * s, b - 25f * s)
            // Esquina inferior izquierda y costado izquierdo
            lineTo(l + 12f * s, b - 115f * s)
            lineTo(l + 12f * s, t + 95f * s)
            close()
        }
    }

    // Sub-marco del ala izquierda
    private fun makeLeftWingPath(): Path {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val b = bounds.bottom.toFloat()
        return Path().apply {
            moveTo(l + 65f * s, t + 145f * s)
            lineTo(l + 495f * s, t + 145f * s)
            lineTo(l + 550f * s, t + 195f * s)
            lineTo(l + 550f * s, b - 195f * s)
            lineTo(l + 495f * s, b - 145f * s)
            lineTo(l + 85f * s, b - 145f * s)
            lineTo(l + 32f * s, b - 195f * s)
            lineTo(l + 32f * s, t + 195f * s)
            close()
        }
    }

    // Sub-marco del ala derecha
    private fun makeRightWingPath(): Path {
        val r = bounds.right.toFloat()
        val t = bounds.top.toFloat()
        val b = bounds.bottom.toFloat()
        return Path().apply {
            moveTo(r - 495f * s, t + 145f * s)
            lineTo(r - 65f * s, t + 145f * s)
            lineTo(r - 32f * s, t + 195f * s)
            lineTo(r - 32f * s, b - 195f * s)
            lineTo(r - 85f * s, b - 145f * s)
            lineTo(r - 495f * s, b - 145f * s)
            lineTo(r - 550f * s, b - 195f * s)
            lineTo(r - 550f * s, t + 195f * s)
            close()
        }
    }

    private fun stroke(canvas: Canvas, path: Path, color: Int, width: Float, alpha: Int = 255) {
        p.style = Paint.Style.STROKE
        p.shader = null
        p.color = color
        p.strokeWidth = width
        p.alpha = alpha
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE
        canvas.drawPath(path, p)
    }

    override fun draw(canvas: Canvas) {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val r = bounds.right.toFloat()
        val b = bounds.bottom.toFloat()

        val outerMain = makeChasisPath(0f)
        val outerInner = makeChasisPath(14f * s)

        // Relleno oscuro translúcido del chasis
        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(
                Color.argb(225, 18, 42, 70),
                Color.argb(235, 10, 24, 46),
                Color.argb(240, 6, 15, 32)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(outerMain, p)
        p.shader = null

        // 1. Halo + Borde exterior Cian
        stroke(canvas, outerMain, HCyan, 18f * s, 40)
        stroke(canvas, outerMain, HCyan, 5.5f * s, 255)

        // 2. Segundo borde paralelo Morado Neón
        stroke(canvas, outerInner, HPurple, 3.5f * s, 245)

        // 3. Sub-marcos de las alas izquierda y derecha (doble línea cian + morado)
        val leftWing = makeLeftWingPath()
        val rightWing = makeRightWingPath()

        stroke(canvas, leftWing, HPurple, 4f * s, 210)
        stroke(canvas, leftWing, HCyan, 2.5f * s, 240)

        stroke(canvas, rightWing, HPurple, 4f * s, 210)
        stroke(canvas, rightWing, HCyan, 2.5f * s, 240)

        // 4. Costillas y líneas diagonales tecnológicas de la referencia
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND

        // Diagonales superiores conectando alas con el puente central
        p.color = HCyan
        p.strokeWidth = 4f * s
        canvas.drawLine(l + 490f * s, t + 45f * s, l + 695f * s, t + 115f * s, p)
        canvas.drawLine(r - 490f * s, t + 45f * s, r - 695f * s, t + 115f * s, p)

        p.color = HPurple
        p.strokeWidth = 3f * s
        canvas.drawLine(l + 520f * s, t + 85f * s, l + 680f * s, t + 135f * s, p)
        canvas.drawLine(r - 520f * s, t + 85f * s, r - 680f * s, t + 135f * s, p)

        // Costillas laterales (3 rayas diagonales en bordes izquierdo y derecho)
        p.color = HPurple
        p.strokeWidth = 3.5f * s
        canvas.drawLine(l + 12f * s, t + 240f * s, l + 32f * s, t + 215f * s, p)
        canvas.drawLine(l + 12f * s, b - 240f * s, l + 32f * s, b - 215f * s, p)
        canvas.drawLine(r - 12f * s, t + 240f * s, r - 32f * s, t + 215f * s, p)
        canvas.drawLine(r - 12f * s, b - 240f * s, r - 32f * s, b - 215f * s, p)

        // Conectores inferiores hacia el hexágono central inferior
        p.color = HCyan
        p.strokeWidth = 3.5f * s
        canvas.drawLine(l + 600f * s, b - 42f * s, l + 720f * s, b - 95f * s, p)
        canvas.drawLine(r - 600f * s, b - 42f * s, r - 720f * s, b - 95f * s, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* DRAWABLE GENÉRICO PARA PLACAS CON DOBLE BORDE CIAN + MORADO */
class HudShapeDrawable(
    private val s: Float,
    private val shapeBuilder: (Float, Float, Float, Float) -> Path,
    private val primaryBorder: Int = HCyan,
    private val secondaryBorder: Int = HPurple,
    private val fillAlpha: Int = 245
) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val r = bounds.right.toFloat()
        val b = bounds.bottom.toFloat()

        val outer = shapeBuilder(l, t, r, b)
        val inner = shapeBuilder(l + 5f * s, t + 5f * s, r - 5f * s, b - 5f * s)

        if (fillAlpha > 0) {
            p.style = Paint.Style.FILL
            p.shader = LinearGradient(
                l, t, l, b,
                intArrayOf(
                    Color.argb(fillAlpha, 26, 52, 82),
                    Color.argb(fillAlpha, 12, 26, 48),
                    Color.argb(fillAlpha, 7, 16, 34)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(outer, p)
            p.shader = null
        }

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL

        // Glow exterior
        p.color = primaryBorder
        p.strokeWidth = 9f * s
        p.alpha = 38
        canvas.drawPath(outer, p)

        // Borde principal
        p.strokeWidth = 3f * s
        p.alpha = 255
        canvas.drawPath(outer, p)

        // Segundo borde interior
        p.color = secondaryBorder
        p.strokeWidth = 2f * s
        p.alpha = 230
        canvas.drawPath(inner, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* BOTONES DE CONTROL */
class HudTileDrawable(private val s: Float) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val r = bounds.right.toFloat()
        val b = bounds.bottom.toFloat()
        val k = 14f * s

        val path = Path().apply {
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

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, b,
            intArrayOf(Color.rgb(32, 58, 90), Color.rgb(16, 32, 56), Color.rgb(9, 19, 38)),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.color = HCyan
        p.strokeWidth = 2.2f * s
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.2f * s
        val inner = Path().apply {
            val m = 4f * s
            moveTo(l + k + m * 0.5f, t + m)
            lineTo(r - k - m * 0.5f, t + m)
            lineTo(r - m, t + k + m * 0.5f)
            lineTo(r - m, b - k - m * 0.5f)
            lineTo(r - k - m * 0.5f, b - m)
            lineTo(l + k + m * 0.5f, b - m)
            lineTo(l + m, b - k - m * 0.5f)
            lineTo(l + m, t + k + m * 0.5f)
            close()
        }
        canvas.drawPath(inner, p)
    }

    override fun setAlpha(alpha: Int) { p.alpha = alpha; invalidateSelf() }
    override fun setColorFilter(colorFilter: ColorFilter?) { p.colorFilter = colorFilter; invalidateSelf() }
    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

/* ICONOS VECTORIALES */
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
            0 -> { // Sol
                canvas.drawCircle(cx, cy, r, p)
                for (i in 0 until 8) {
                    val ang = Math.toRadians(i * 45.0)
                    canvas.drawLine(
                        cx + (r * 1.45f * Math.cos(ang)).toFloat(),
                        cy + (r * 1.45f * Math.sin(ang)).toFloat(),
                        cx + (r * 1.95f * Math.cos(ang)).toFloat(),
                        cy + (r * 1.95f * Math.sin(ang)).toFloat(), p
                    )
                }
            }
            1 -> { // Bocina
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
            2 -> { // Rayo en círculo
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
            3 -> { // Cápsula Control
                val rect = RectF(cx - r * 1.6f, cy - r * 0.95f, cx + r * 1.6f, cy + r * 0.95f)
                canvas.drawRoundRect(rect, r * 0.95f, r * 0.95f, p)
                canvas.drawLine(cx - r * 0.95f, cy, cx - r * 0.45f, cy, p)
                canvas.drawLine(cx - r * 0.7f, cy - r * 0.25f, cx - r * 0.7f, cy + r * 0.25f, p)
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

        val centers = floatArrayOf(125f, 355f, 585f)
        val cy = 205f
        val radius = 92f

        val values = floatArrayOf(
            (ram / 100f).coerceIn(0f, 1f),
            ((fps.toIntOrNull() ?: 0) / 120f).coerceIn(0f, 1f),
            ((cpu.toIntOrNull() ?: 0) / 100f).coerceIn(0f, 1f)
        )

        val labels = arrayOf("$ram%", fps, if (cpu == "--") "--" else "$cpu%")
        val names = arrayOf("RAM", "FPS", "CPU")

        for (i in 0..2) {
            val cx = centers[i]
            oval.set(cx - radius, cy - radius, cx + radius, cy + radius)

            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = 22f
            p.color = Color.argb(175, 18, 28, 48)
            p.clearShadowLayer()
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HPurple
            p.strokeWidth = 3f
            canvas.drawArc(oval, 135f, 270f, false, p)

            val arcColor = if (i == 1) Color.rgb(160, 110, 255) else HCyan
            p.color = arcColor
            p.strokeWidth = 17f
            p.setShadowLayer(16f, 0f, 0f, arcColor)
            canvas.drawArc(oval, 135f, 270f * values[i], false, p)
            p.clearShadowLayer()

            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = 48f
            p.color = if (i == 1) Color.rgb(215, 150, 255) else HCyan
            p.setShadowLayer(10f, 0f, 0f, HPurple)
            canvas.drawText(labels[i], cx, cy + 12f, p)
            p.clearShadowLayer()

            p.textSize = 23f
            p.color = HWhite
            canvas.drawText(names[i], cx, cy + 54f, p)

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

    private fun text(value: String, size: Float, color: Int, center: Boolean = false) =
        TextView(ctx).apply {
            text = value
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, size * s)
            typeface = Typeface.DEFAULT_BOLD
            gravity = if (center) Gravity.CENTER else (Gravity.CENTER_VERTICAL or Gravity.START)
            includeFontPadding = false
            setShadowLayer(5f * s, 0f, 0f, HCyan)
        }

    private fun addItem(root: FrameLayout, item: View?, x: Float, y: Float, w: Float, h: Float) {
        if (item == null) return
        item.background = HudTileDrawable(s)
        item.elevation = 12f * s
        add(root, item, x, y, w, h)
    }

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

        val size = 28f
        val diamond = Path().apply {
            moveTo(size / 2f, 0f)
            lineTo(size, size / 2f)
            lineTo(size / 2f, size)
            lineTo(0f, size / 2f)
            close()
        }
        bar.thumb = ShapeDrawable(PathShape(diamond, size, size)).apply {
            intrinsicWidth = u(26f)
            intrinsicHeight = u(26f)
            paint.color = accentColor
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(8f, 0f, 0f, accentColor)
        }
        bar.splitTrack = false
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {
        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
        }

        // 1. CHASIS MODULAR DE 3 ALAS (Cian + Morado)
        val outer = View(ctx).apply {
            background = HudOuterDrawable(s)
        }
        add(root, outer, 8f, 8f, 1866f, 820f)

        // 2. CABECERA IZQUIERDA (ALA DE HORA)
        val leftHeader = View(ctx).apply {
            background = HudShapeDrawable(s, { l, t, r, b -> createWingHeaderPath(l, t, r, b, 34f * s, false) })
        }
        add(root, leftHeader, 55f, 34f, 445f, 102f)

        val sun = View(ctx).apply { background = HudVectorIcon(0, HCyan) }
        add(root, sun, 90f, 54f, 60f, 60f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 36f * s)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 155f, 48f, 295f, 70f)

        // 3. HEXÁGONO CENTRAL SUPERIOR ("GAME PLAY")
        val topHex = View(ctx).apply {
            background = HudShapeDrawable(
                s,
                { l, t, r, b -> createHexPath(l, t, r, b, 52f * s) },
                primaryBorder = HPurple,
                secondaryBorder = HCyan
            )
        }
        add(root, topHex, 710f, 16f, 460f, 118f)
        add(root, text("GAME PLAY", 37f, HWhite, true), 730f, 30f, 420f, 90f)

        // 4. CABECERA DERECHA (ALA GAME SPACE)
        val rightHeader = View(ctx).apply {
            background = HudShapeDrawable(s, { l, t, r, b -> createWingHeaderPath(l, t, r, b, 34f * s, true) })
        }
        add(root, rightHeader, 1380f, 34f, 445f, 102f)
        add(root, text("GAME SPACE", 31f, HWhite, true), 1395f, 48f, 320f, 70f)
        val spaceIcon = View(ctx).apply { background = HudVectorIcon(3, HCyan) }
        add(root, spaceIcon, 1715f, 58f, 62f, 50f)

        // 5. PESTAÑAS DE ALA ("CONTROLS" y "QUICK ACTIONS")
        addWingTab(root, "CONTROLS", 3, 72f, 156f, 365f, false)
        addWingTab(root, "QUICK ACTIONS", 2, 1365f, 156f, 365f, true)

        // 6. BOTONES DEL ALA IZQUIERDA (8 CONTROLES)
        val names = listOf(
            "Edit Keymap", "Girar pantalla",
            "Alto rend.", "Crosshair Assistant",
            "Bloq. notif.", "Limpiador de RAM",
            "Bloq. gestos", "Info real"
        )
        names.forEachIndexed { i, name ->
            val col = i % 2
            val row = i / 2
            addItem(root, items[name], 78f + col * 228f, 222f + row * 98f, 212f, 84f)
        }

        // 7. PUENTE CENTRAL (IMAGEN PERSONAJE + TÍTULO PERFORMANCE + MEDIDORES)
        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, banner, 585f, 165f, 710f, 465f)

        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#2B061020"))
        }
        add(root, shade, 585f, 165f, 710f, 465f)

        // Título PERFORMANCE directo sobre el banner central (como en 47433_2.jpg)
        val perfIcon = View(ctx).apply { background = HudVectorIcon(2, HCyan) }
        add(root, perfIcon, 795f, 178f, 34f, 34f)
        add(root, text("PERFORMANCE", 23f, HCyan, true), 830f, 175f, 235f, 40f)

        gauges = HudGauges(ctx, s)
        add(root, gauges, 585f, 210f, 710f, 410f)

        // 8. ALA DERECHA (BANNER + GRABAR + APPS FLOTANTES)
        val sideImage = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, sideImage, 1345f, 222f, 445f, 185f)

        val sideBorder = View(ctx).apply {
            background = HudShapeDrawable(
                s,
                { l, t, r, b ->
                    Path().apply {
                        val k = 14f * s
                        moveTo(l + k, t); lineTo(r - k, t); lineTo(r, t + k)
                        lineTo(r, b - k); lineTo(r - k, b); lineTo(l + k, b)
                        lineTo(l, b - k); lineTo(l, t + k); close()
                    }
                },
                primaryBorder = HCyan,
                secondaryBorder = HPurple,
                fillAlpha = 0
            )
        }
        add(root, sideBorder, 1345f, 222f, 445f, 185f)

        add(root, text("GAME PLAY", 30f, HCyan), 1370f, 260f, 360f, 44f)
        add(root, text("PLAY HARDER", 23f, HWhite), 1370f, 308f, 360f, 38f)

        addItem(root, items["Grabar"], 1345f, 422f, 445f, 88f)
        addItem(root, items["Apps flotantes"], 1345f, 524f, 445f, 88f)

        // 9. PLACA INFERIOR IZQUIERDA (BRILLO)
        val brightPlate = View(ctx).apply {
            background = HudShapeDrawable(s, { l, t, r, b -> createHexPath(l, t, r, b, 42f * s) })
        }
        add(root, brightPlate, 75f, 675f, 560f, 125f)
        add(root, text("Brillo", 24f, HCyan, true), 195f, 684f, 120f, 36f)
        add(root, View(ctx).apply { background = HudVectorIcon(0, HCyan) }, 122f, 708f, 58f, 58f)
        styleNeonSeekBar(bright, HCyan)
        add(root, bright, 215f, 725f, 365f, 42f)

        // 10. HEXÁGONO CENTRAL INFERIOR ("GAME PLAY")
        val bottomHex = View(ctx).apply {
            background = HudShapeDrawable(
                s,
                { l, t, r, b -> createHexPath(l, t, r, b, 52f * s) },
                primaryBorder = HPurple,
                secondaryBorder = HCyan
            )
        }
        add(root, bottomHex, 710f, 668f, 460f, 125f)
        add(root, text("GAME PLAY", 34f, HWhite, true), 730f, 686f, 420f, 88f)

        // 11. PLACA INFERIOR DERECHA (VOLUMEN)
        val volPlate = View(ctx).apply {
            background = HudShapeDrawable(s, { l, t, r, b -> createHexPath(l, t, r, b, 42f * s) })
        }
        add(root, volPlate, 1245f, 675f, 560f, 125f)
        add(root, text("Volumen", 24f, HPurple, true), 1375f, 684f, 150f, 36f)
        add(root, View(ctx).apply { background = HudVectorIcon(1, HPurple) }, 1295f, 708f, 62f, 58f)
        styleNeonSeekBar(vol, HCyan)
        add(root, vol, 1385f, 725f, 365f, 42f)

        // MENSAJES DE ESTADO
        msg = text("", 18f, HCyan, true)
        add(root, msg, 700f, 800f, 500f, 25f)

        return root
    }

    private fun addWingTab(
        root: FrameLayout,
        title: String,
        iconType: Int,
        x: Float,
        y: Float,
        w: Float,
        flipX: Boolean
    ) {
        val bg = View(ctx).apply {
            background = HudShapeDrawable(
                s,
                { l, t, r, b -> createWingHeaderPath(l, t, r, b, 20f * s, flipX) },
                primaryBorder = HCyan,
                secondaryBorder = HPurple
            )
        }
        add(root, bg, x, y, w, 46f)

        val icon = View(ctx).apply { background = HudVectorIcon(iconType, HCyan) }
        add(root, icon, x + 22f, y + 6f, 34f, 34f)
        add(root, text(title, 21f, HCyan, true), x + 48f, y, w - 65f, 46f)
    }
}
