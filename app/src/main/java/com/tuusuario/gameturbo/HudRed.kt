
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

private val HCyan = Color.parseColor("#FF35EFFF")
private val HBlue = Color.parseColor("#FF168CFF")
private val HPurple = Color.parseColor("#FFB34CFF")
private val HDark = Color.parseColor("#FF101727")
private val HBlack = Color.parseColor("#FF080F20")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FF65738D")

/* MARCO EXTERIOR ANGULAR */

class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    private fun makePath(
        l: Float,
        t: Float,
        r: Float,
        b: Float,
        cut: Float
    ) {
        path.reset()
        path.moveTo(l + cut, t)
        path.lineTo(r - cut, t)
        path.lineTo(r, t + cut)
        path.lineTo(r, b - cut)
        path.lineTo(r - cut, b)
        path.lineTo(l + cut, b)
        path.lineTo(l, b - cut)
        path.lineTo(l, t + cut)
        path.close()
    }

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()

        makePath(l, t, r, bottom, 65f * s)

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, r, bottom,
            intArrayOf(
                Color.parseColor("#FF172C49"),
                Color.parseColor("#FF101D34"),
                Color.parseColor("#FF071326")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 22f * s
        p.color = HCyan
        p.alpha = 25
        canvas.drawPath(path, p)

        p.strokeWidth = 7f * s
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 220
        canvas.drawPath(path, p)

        makePath(
            l + 12f * s,
            t + 12f * s,
            r - 12f * s,
            bottom - 12f * s,
            57f * s
        )

        p.color = HBlue
        p.strokeWidth = 2f * s
        p.alpha = 180
        canvas.drawPath(path, p)

        // Líneas decorativas de las esquinas superiores
        p.color = HCyan
        p.strokeWidth = 3f * s
        p.alpha = 200

        canvas.drawLine(
            l + 430f * s,
            t + 45f * s,
            l + 555f * s,
            t + 12f * s,
            p
        )

        canvas.drawLine(
            r - 430f * s,
            t + 45f * s,
            r - 555f * s,
            t + 12f * s,
            p
        )

        // Resplandor inferior
        p.color = HPurple
        p.strokeWidth = 3f * s
        p.alpha = 170
        canvas.drawLine(
            l + 100f * s,
            bottom - 18f * s,
            r - 100f * s,
            bottom - 18f * s,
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

/* PANELES ANGULARES */

class HudPanel(private val cut: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(canvas: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bottom = b.bottom.toFloat()
        val k = cut.coerceAtLeast(8f)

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
            l, t, r, bottom,
            intArrayOf(
                Color.parseColor("#FF1A304D"),
                Color.parseColor("#FF101E36"),
                Color.parseColor("#FF091529")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 12f
        p.color = HCyan
        p.alpha = 28
        canvas.drawPath(path, p)

        p.strokeWidth = 4f
        p.alpha = 255
        canvas.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 2f
        p.alpha = 190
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
                Color.parseColor("#FF253B59"),
                Color.parseColor("#FF14233B"),
                Color.parseColor("#FF0B1529")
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
        p.alpha = 180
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
            p.color = HCyan
            canvas.drawText(names[i], cx, cy + 62f, p)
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
        HudPanel(22f * s)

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
        val outer = View(ctx)
        outer.background = HudOuterDrawable(s)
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

        // TITULOS DE SECCION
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

        // IMAGEN CENTRAL
        val banner = ImageView(ctx).apply {
            setImageResource(
                R.drawable.gameplay_personaje_banner
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.96f
        }
        add(root, banner, 585f, 220f, 680f, 375f)

        // OSCURECER LIGERAMENTE LA IMAGEN
        val shade = View(ctx).apply {
            setBackgroundColor(
                Color.parseColor("#33061020")
            )
        }
        add(root, shade, 585f, 220f, 680f, 375f)

        // MEDIDORES
        gauges = HudGauges(ctx, s)
        add(root, gauges, 590f, 215f, 690f, 390f)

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
            HCyan,
            false
        )
        add(root, sideTitle, 1350f, 255f, 360f, 45f)

        val sideSubtitle = text(
            "PLAY HARDER",
            24f,
            HWhite,
            false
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

        // PANEL INFERIOR IZQUIERDO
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

        // PANEL INFERIOR DERECHO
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

        // MENSAJES
        msg = text(
            "",
            18f,
            HCyan,
            true
        )
        add(root, msg, 700f, 800f, 500f, 25f)

        return root
    }
}
