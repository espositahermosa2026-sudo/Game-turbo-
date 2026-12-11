
package com.tuusuario.gameturbo

import android.content.Context
import android.content.res.ColorStateList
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
private val HWhite = Color.WHITE
private val HBlack = Color.rgb(5, 12, 27)

private fun neonPath(
    canvas: Canvas,
    points: FloatArray,
    fill: Boolean = false
) {
    val path = Path()
    path.moveTo(points[0], points[1])
    var i = 2
    while (i < points.size) {
        path.lineTo(points[i], points[i + 1])
        i += 2
    }
    path.close()

    val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    if (fill) {
        paint.style = Paint.Style.FILL
        paint.shader = LinearGradient(
            0f, 0f, 0f, 836f,
            intArrayOf(
                Color.rgb(23, 48, 77),
                Color.rgb(12, 27, 49),
                Color.rgb(5, 13, 29)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, paint)
        paint.shader = null
    }

    paint.style = Paint.Style.STROKE
    paint.strokeJoin = Paint.Join.ROUND
    paint.strokeCap = Paint.Cap.ROUND

    paint.color = HCyan
    paint.strokeWidth = 17f
    paint.alpha = 24
    canvas.drawPath(path, paint)

    paint.strokeWidth = 5f
    paint.alpha = 255
    canvas.drawPath(path, paint)

    paint.color = HPurple
    paint.strokeWidth = 2f
    paint.alpha = 230
    canvas.drawPath(path, paint)

    paint.color = HWhite
    paint.strokeWidth = 1f
    paint.alpha = 65
    canvas.drawPath(path, paint)
}

class HudFrameDrawable : Drawable() {

    override fun draw(canvas: Canvas) {
        val b = bounds
        if (b.width() <= 0 || b.height() <= 0) return

        canvas.save()
        canvas.translate(b.left.toFloat(), b.top.toFloat())
        canvas.scale(b.width() / 1882f, b.height() / 836f)

        // FONDO GENERAL
        val bg = Paint(Paint.ANTI_ALIAS_FLAG)
        bg.shader = LinearGradient(
            0f, 0f, 1882f, 836f,
            intArrayOf(
                Color.rgb(15, 32, 55),
                Color.rgb(7, 17, 34),
                Color.rgb(4, 11, 25)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, 1882f, 836f, bg)
        bg.shader = null

        // MARCO EXTERIOR
        neonPath(canvas, floatArrayOf(
            105f, 25f, 1775f, 25f,
            1850f, 90f, 1850f, 735f,
            1775f, 805f, 105f, 805f,
            30f, 735f, 30f, 90f
        ), true)

        // SEGUNDO BORDE EXTERIOR
        neonPath(canvas, floatArrayOf(
            110f, 36f, 1770f, 36f,
            1838f, 96f, 1838f, 730f,
            1770f, 794f, 110f, 794f,
            42f, 730f, 42f, 96f
        ))

        // CABECERA IZQUIERDA
        neonPath(canvas, floatArrayOf(
            110f, 43f, 475f, 43f,
            535f, 95f, 475f, 148f,
            110f, 148f, 62f, 95f
        ), true)

        // CABECERA CENTRAL
        neonPath(canvas, floatArrayOf(
            720f, 22f, 1160f, 22f,
            1215f, 92f, 1160f, 160f,
            720f, 160f, 665f, 92f
        ), true)

        // CONEXIONES SUPERIORES
        neonPath(canvas, floatArrayOf(
            475f, 80f, 585f, 80f,
            645f, 35f, 720f, 35f
        ))
        neonPath(canvas, floatArrayOf(
            1160f, 35f, 1235f, 35f,
            1300f, 80f, 1405f, 80f
        ))

        // CABECERA DERECHA
        neonPath(canvas, floatArrayOf(
            1405f, 43f, 1770f, 43f,
            1820f, 95f, 1770f, 148f,
            1405f, 148f, 1345f, 95f
        ), true)

        // CONTROLES IZQUIERDOS
        neonPath(canvas, floatArrayOf(
            105f, 185f, 480f, 185f,
            535f, 235f, 535f, 585f,
            480f, 645f, 105f, 645f,
            48f, 585f, 48f, 235f
        ), true)

        // CENTRO
        neonPath(canvas, floatArrayOf(
            585f, 185f, 1295f, 185f,
            1335f, 235f, 1335f, 585f,
            1295f, 645f, 585f, 645f,
            545f, 585f, 545f, 235f
        ), true)

        // DERECHA
        neonPath(canvas, floatArrayOf(
            1390f, 185f, 1795f, 185f,
            1840f, 235f, 1840f, 585f,
            1795f, 645f, 1390f, 645f,
            1345f, 585f, 1345f, 235f
        ), true)

        // TITULOS ANGULARES
        neonPath(canvas, floatArrayOf(
            105f, 160f, 385f, 160f,
            425f, 190f, 385f, 220f,
            105f, 220f, 65f, 190f
        ), true)

        neonPath(canvas, floatArrayOf(
            650f, 160f, 1230f, 160f,
            1270f, 190f, 1230f, 220f,
            650f, 220f, 610f, 190f
        ), true)

        neonPath(canvas, floatArrayOf(
            1430f, 160f, 1740f, 160f,
            1780f, 190f, 1740f, 220f,
            1430f, 220f, 1390f, 190f
        ), true)

        // PIEZA INFERIOR IZQUIERDA
        neonPath(canvas, floatArrayOf(
            125f, 675f, 640f, 675f,
            700f, 735f, 640f, 790f,
            125f, 790f, 75f, 735f
        ), true)

        // PIEZA INFERIOR CENTRAL
        neonPath(canvas, floatArrayOf(
            785f, 670f, 1095f, 670f,
            1150f, 735f, 1095f, 810f,
            785f, 810f, 730f, 735f
        ), true)

        // PIEZA INFERIOR DERECHA
        neonPath(canvas, floatArrayOf(
            1240f, 675f, 1755f, 675f,
            1810f, 735f, 1755f, 790f,
            1240f, 790f, 1185f, 735f
        ), true)

        // CONEXIONES INFERIORES
        neonPath(canvas, floatArrayOf(640f, 735f, 730f, 735f))
        neonPath(canvas, floatArrayOf(1150f, 735f, 1240f, 735f))

        canvas.restore()
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

class HudTileDrawable(private val s: Float) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()
        val k = 14f * s

        path.reset()
        path.moveTo(l + k, t)
        path.lineTo(r - k, t)
        path.lineTo(r, t + k)
        path.lineTo(r, bottom - k)
        path.lineTo(r - k, bottom)
        path.lineTo(l + k, bottom)
        path.lineTo(l, bottom - k)
        path.lineTo(l, t + k)
        path.close()

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l, bottom,
            intArrayOf(
                Color.rgb(37, 60, 88),
                Color.rgb(20, 39, 65),
                Color.rgb(8, 19, 37)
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
        p.alpha = 35
        canvas.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.2f * s
        p.alpha = 220
        canvas.drawPath(path, p)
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
                cx - radius, cy - radius,
                cx + radius, cy + radius
            )

            p.style = Paint.Style.STROKE
            p.strokeCap = Paint.Cap.ROUND
            p.strokeWidth = 25f
            p.color = Color.rgb(35, 48, 72)
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HPurple
            p.strokeWidth = 3f
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HCyan
            p.strokeWidth = 18f
            p.setShadowLayer(18f, 0f, 0f, HCyan)
            canvas.drawArc(oval, 135f, 270f * values[i], false, p)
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

    private fun label(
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
        gravity = if (center) Gravity.CENTER else Gravity.CENTER_VERTICAL
        includeFontPadding = false
        setShadowLayer(5f * s, 0f, 0f, color)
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
        item.elevation = 10f * s
        add(root, item, x, y, w, h)
    }

    private fun styleBar(bar: SeekBar) {
        bar.progressTintList = ColorStateList.valueOf(HCyan)
        bar.thumbTintList = ColorStateList.valueOf(HCyan)
        bar.progressBackgroundTintList =
            ColorStateList.valueOf(Color.rgb(43, 57, 79))
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {

        val root = FrameLayout(ctx)
        root.background = HudFrameDrawable()
        root.clipChildren = false
        root.clipToPadding = false

        // RELOJ Y SOL
        add(root, label("☼", 54f, HCyan, true),
            90f, 48f, 75f, 85f)

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(
                android.util.TypedValue.COMPLEX_UNIT_PX,
                40f * s
            )
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 175f, 48f, 330f, 85f)

        // TITULOS SUPERIORES
        add(root, label("GAME PLAY", 38f, HWhite, true),
            720f, 28f, 440f, 120f)

        add(root, label("GAME SPACE   ⊕", 31f, HWhite, true),
            1370f, 48f, 415f, 85f)

        // ENCABEZADOS
        add(root, label("⌘  CONTROLS", 23f, HCyan, true),
            80f, 160f, 455f, 58f)

        add(root, label("◉  PERFORMANCE", 23f, HCyan, true),
            585f, 160f, 715f, 58f)

        add(root, label("✧  QUICK ACTIONS", 23f, HPurple, true),
            1340f, 160f, 455f, 58f)

        // BOTONES IZQUIERDOS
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
                if (col == 0) 85f else 310f,
                245f + row * 96f,
                215f,
                82f
            )
        }

        // IMAGEN CENTRAL
        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, banner, 590f, 230f, 705f, 390f)

        // OSCURECIDO SUAVE SOBRE LA IMAGEN
        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#33061020"))
        }
        add(root, shade, 590f, 230f, 705f, 390f)

        // MEDIDORES CENTRALES
        gauges = HudGauges(ctx, s)
        add(root, gauges, 590f, 205f, 690f, 430f)

        // DECORACION INFERIOR CENTRAL
        add(root, label("▣", 38f, HCyan, true),
            650f, 555f, 70f, 65f)
        add(root, label("✦", 42f, HPurple, true),
            915f, 555f, 70f, 65f)
        add(root, label("▣", 38f, HCyan, true),
            1170f, 555f, 70f, 65f)

        // TARJETA DERECHA
        val rightBanner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, rightBanner, 1350f, 245f, 430f, 175f)

        val rightShade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#55061020"))
        }
        add(root, rightShade, 1350f, 245f, 430f, 175f)

        add(root, label("GAME PLAY", 32f, HCyan),
            1380f, 285f, 360f, 45f)

        add(root, label("PLAY HARDER", 24f, HWhite),
            1380f, 335f, 360f, 40f)

        // ACCIONES DERECHAS
        addItem(root, items["Grabar"],
            1350f, 440f, 430f, 85f)

        addItem(root, items["Apps flotantes"],
            1350f, 535f, 430f, 85f)

        // BRILLO INFERIOR
        add(root, label("☼", 55f, HCyan, true),
            105f, 690f, 90f, 90f)

        add(root, label("Brillo", 24f, HCyan),
            205f, 685f, 120f, 35f)

        styleBar(bright)
        add(root, bright, 245f, 735f, 390f, 45f)

        // TITULO INFERIOR CENTRAL
        add(root, label("GAME PLAY", 34f, HWhite, true),
            755f, 680f, 370f, 120f)

        // VOLUMEN INFERIOR
        add(root, label("◖))", 43f, HPurple, true),
            1215f, 690f, 100f, 90f)

        add(root, label("Volumen", 24f, HPurple),
            1330f, 685f, 150f, 35f)

        styleBar(vol)
        add(root, vol, 1390f, 735f, 365f, 45f)

        // MENSAJE
        msg = label("", 18f, HCyan, true)
        add(root, msg, 700f, 815f, 500f, 20f)

        return root
    }
}
