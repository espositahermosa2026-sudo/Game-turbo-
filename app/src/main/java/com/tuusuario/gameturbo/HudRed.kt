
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

private val HCyan = Color.parseColor("#FF35EFFF")
private val HBlue = Color.parseColor("#FF168CFF")
private val HPurple = Color.parseColor("#FFB34CFF")
private val HDark = Color.parseColor("#FF101727")
private val HBlack = Color.parseColor("#FF080F20")
private val HWhite = Color.WHITE
private val HGray = Color.parseColor("#FF9BAAC4")

// MARCO ANGULAR CON DOBLE BORDE NEON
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
                Color.parseColor("#FF172C49"),
                Color.parseColor("#FF101D34"),
                Color.parseColor("#FF080F20")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 22f
        p.color = HCyan
        p.alpha = 22
        c.drawPath(path, p)

        p.strokeWidth = 5f
        p.color = HCyan
        p.alpha = 255
        c.drawPath(path, p)

        p.strokeWidth = 2.5f
        p.color = HPurple
        p.alpha = 230
        c.drawPath(path, p)

        p.strokeWidth = 1f
        p.color = HWhite
        p.alpha = 65
        c.drawPath(path, p)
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

// BOTONES ANGULARES
class HudTileDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun draw(c: Canvas) {
        val b = bounds
        val l = b.left.toFloat()
        val t = b.top.toFloat()
        val r = b.right.toFloat()
        val bot = b.bottom.toFloat()
        val k = 13f * s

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
                Color.parseColor("#FF293F5E"),
                Color.parseColor("#FF172A45"),
                Color.parseColor("#FF0B1529")
            ),
            null,
            Shader.TileMode.CLAMP
        )
        c.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.ROUND
        p.strokeWidth = 9f * s
        p.color = HCyan
        p.alpha = 25
        c.drawPath(path, p)

        p.strokeWidth = 2.5f * s
        p.alpha = 255
        c.drawPath(path, p)

        p.color = HPurple
        p.strokeWidth = 1.2f * s
        p.alpha = 190
        c.drawPath(path, p)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}

    @Suppress("OVERRIDE_DEPRECATION")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}

// MEDIDORES RAM / FPS / CPU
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
        setShadowLayer(5f * s, 0f, 0f, HCyan)
    }

    private fun panel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        cut: Float = 30f
    ) {
        val v = View(ctx).apply {
            background = HudPanel(cut * s)
            elevation = 5f * s
        }
        add(root, v, x, y, w, h)
    }

    private fun line(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        color: Int
    ) {
        val v = View(ctx).apply {
            setBackgroundColor(color)
            alpha = 0.85f
        }
        add(root, v, x, y, w, h)
    }

    private fun section(
        root: FrameLayout,
        title: String,
        x: Float,
        y: Float,
        w: Float
    ) {
        val v = text(title, 23f, HCyan, true)
        v.background = HudPanel(24f * s)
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
        item.elevation = 10f * s
        add(root, item, x, y, w, h)
    }

    private fun styleSeekBar(seek: SeekBar) {
        seek.progressTintList = ColorStateList.valueOf(HCyan)
        seek.thumbTintList = ColorStateList.valueOf(HCyan)
        seek.progressBackgroundTintList =
            ColorStateList.valueOf(Color.parseColor("#FF34445D"))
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

        val root = FrameLayout(ctx)
        root.setBackgroundColor(Color.TRANSPARENT)
        root.clipChildren = false
        root.clipToPadding = false

        // MARCO EXTERIOR DOBLE
        panel(root, 8f, 8f, 1866f, 820f, 48f)
        panel(root, 20f, 20f, 1842f, 796f, 42f)

        // LINEAS DECORATIVAS DEL MARCO
        line(root, 100f, 26f, 410f, 3f, HCyan)
        line(root, 1370f, 26f, 410f, 3f, HPurple)
        line(root, 90f, 805f, 500f, 3f, HPurple)
        line(root, 1300f, 805f, 480f, 3f, HCyan)

        // CABECERA IZQUIERDA
        panel(root, 65f, 35f, 475f, 115f, 40f)

        val sun = text("☼", 54f, HCyan, true)
        add(root, sun, 95f, 48f, 75f, 85f)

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

        // CABECERA CENTRAL
        panel(root, 720f, 20f, 440f, 135f, 55f)

        val title = text("GAME PLAY", 38f, HWhite, true)
        add(root, title, 750f, 35f, 380f, 95f)

        // CABECERA DERECHA
        panel(root, 1340f, 35f, 475f, 115f, 40f)

        val gameSpace = text("GAME SPACE   ⊕", 32f, HWhite, true)
        add(root, gameSpace, 1370f, 48f, 415f, 85f)

        // TITULOS DE LAS TRES ZONAS
        section(root, "⌘  CONTROLS", 80f, 160f, 455f)
        section(root, "◉  PERFORMANCE", 585f, 160f, 715f)
        section(root, "✧  QUICK ACTIONS", 1340f, 160f, 455f)

        // PANEL IZQUIERDO
        panel(root, 65f, 215f, 480f, 425f, 38f)

        line(root, 95f, 220f, 415f, 3f, HCyan)
        line(root, 95f, 630f, 415f, 3f, HPurple)

        val controlNames = listOf(
            "Edit Keymap",
            "Girar pantalla",
            "Alto rend.",
            "Crosshair Assistant",
            "Bloq. notif.",
            "Limpiador de RAM",
            "Bloq. gestos",
            "Info real"
        )

        controlNames.forEachIndexed { i, name ->
            val col = i % 2
            val row = i / 2

            val x = if (col == 0) 85f else 310f
            val y = 245f + row * 96f

            addItem(
                root,
                items[name],
                x,
                y,
                215f,
                82f
            )
        }

        // PANEL CENTRAL
        panel(root, 570f, 215f, 745f, 425f, 38f)

        // IMAGEN CENTRAL DEL PERSONAJE
        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.98f
        }
        add(root, banner, 590f, 230f, 705f, 390f)

        // SOMBRA PARA LOS MEDIDORES
        val shade = View(ctx).apply {
            setBackgroundColor(Color.parseColor("#33061020"))
        }
        add(root, shade, 590f, 230f, 705f, 390f)

        // MEDIDORES SOBRE LA IMAGEN
        val gg = HudGauges(ctx, s)
        gauges = gg
        add(root, gg, 590f, 205f, 690f, 430f)

        // ICONOS INFERIORES DEL CENTRO
        add(root, text("▣", 38f, HCyan, true), 650f, 555f, 70f, 65f)
        add(root, text("✦", 42f, HPurple, true), 915f, 555f, 70f, 65f)
        add(root, text("▣", 38f, HCyan, true), 1170f, 555f, 70f, 65f)

        // PANEL DERECHO
        panel(root, 1325f, 215f, 480f, 425f, 38f)

        // TARJETA GAME PLAY DERECHA
        val rightBanner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        add(root, rightBanner, 1350f, 245f, 430f, 175f)

        val rightShade = View(ctx).apply {
            background = HudPanel(16f * s)
        }
        add(root, rightShade, 1350f, 245f, 430f, 175f)

        add(
            root,
            text("GAME PLAY", 32f, HCyan),
            1380f, 285f, 360f, 45f
        )

        add(
            root,
            text("PLAY HARDER", 24f, HWhite),
            1380f, 335f, 360f, 40f
        )

        // ACCIONES RAPIDAS
        addItem(
            root,
            items["Grabar"],
            1350f,
            440f,
            430f,
            85f
        )

        addItem(
            root,
            items["Apps flotantes"],
            1350f,
            535f,
            430f,
            85f
        )

        // PANEL INFERIOR IZQUIERDO: BRILLO
        panel(root, 85f, 680f, 600f, 120f, 42f)

        add(
            root,
            text("☼", 55f, HCyan, true),
            105f, 690f, 90f, 90f
        )

        add(
            root,
            text("Brillo", 24f, HCyan),
            205f, 685f, 120f, 35f
        )

        styleSeekBar(bright)
        add(root, bright, 245f, 735f, 390f, 45f)

        // PANEL INFERIOR CENTRAL
        panel(root, 755f, 675f, 370f, 135f, 55f)

        add(
            root,
            text("GAME PLAY", 34f, HWhite, true),
            785f, 690f, 310f, 100f
        )

        // PANEL INFERIOR DERECHO: VOLUMEN
        panel(root, 1195f, 680f, 600f, 120f, 42f)

        add(
            root,
            text("◖))", 43f, HPurple, true),
            1215f, 690f, 100f, 90f
        )

        add(
            root,
            text("Volumen", 24f, HPurple),
            1330f, 685f, 150f, 35f
        )

        styleSeekBar(vol)
        add(root, vol, 1390f, 735f, 365f, 45f)

        // MENSAJE DE ESTADO
        msg = text("", 18f, HCyan, true)
        add(root, msg, 700f, 815f, 500f, 20f)

        return root
    }
}
