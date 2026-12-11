import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView

class HudRed(
    private val ctx: Context,
    private val s: Float
) {
    private val cyan = Color.rgb(45, 225, 255)
    private val purple = Color.rgb(190, 105, 255)
    private val white = Color.WHITE
    private val dark = Color.rgb(7, 15, 31)

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit = {}
    ): FrameLayout {
        // Este diseño corresponde a la disposición horizontal.
        return buildLandscape(items, bright, vol, onClose)
    }

    private fun buildLandscape(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        onClose: () -> Unit
    ): FrameLayout {
        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
        }

        // Marco exterior
        add(
            root,
            View(ctx).apply { background = outerBackground() },
            8f, 8f, 1866f, 820f
        )

        // Cabecera izquierda
        addPanel(root, 65f, 28f, 440f, 115f, 42f)
        add(root, text("☼", 48f, cyan, true), 100f, 48f, 65f, 65f)

        val clock = android.widget.TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(white)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, 38f * s)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        add(root, clock, 165f, 45f, 300f, 70f)

        // Cabecera central
        addPanel(root, 690f, 18f, 500f, 130f, 55f)
        add(root, text("GAME PLAY", 39f, white, true), 700f, 35f, 480f, 90f)

        // Cabecera derecha
        addPanel(root, 1370f, 28f, 440f, 115f, 42f)
        add(root, text("GAME SPACE  ⊕", 32f, white, true), 1390f, 45f, 400f, 70f)

        val close = text("×", 42f, cyan, true).apply {
            isClickable = true
            setOnClickListener { onClose() }
        }
        add(root, close, 1740f, 25f, 60f, 60f)

        // Pestañas
        section(root, "⌘  CONTROLS", 90f, 155f, 360f)
        section(root, "◉  PERFORMANCE", 590f, 155f, 700f)
        section(root, "✧  QUICK ACTIONS", 1370f, 155f, 360f)

        // Panel izquierdo: controles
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

        // Panel central
        addPanel(root, 565f, 205f, 720f, 405f, 32f)

        // Usa el drawable gameplay_personaje_banner si está en res/drawable.
        // Si no existe, se muestra un fondo degradado en su lugar.
        val bannerBackground = View(ctx).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.rgb(14, 44, 75),
                    Color.rgb(20, 15, 49),
                    Color.rgb(5, 12, 27)
                )
            ).apply {
                cornerRadius = 20f * s
            }
        }
        add(root, bannerBackground, 585f, 220f, 680f, 375f)

        val imageId = ctx.resources.getIdentifier(
            "gameplay_personaje_banner",
            "drawable",
            ctx.packageName
        )

        if (imageId != 0) {
            val banner = ImageView(ctx).apply {
                setImageResource(imageId)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }
            add(root, banner, 585f, 220f, 680f, 375f)
        } else {
            add(
                root,
                text("GAMEPLAY", 42f, cyan, true),
                650f, 285f, 550f, 80f
            )
        }

        add(
            root,
            View(ctx).apply {
                setBackgroundColor(Color.argb(70, 6, 16, 32))
            },
            585f, 220f, 680f, 375f
        )

        add(root, HudGauges(ctx, s, cyan, purple, white), 585f, 220f, 680f, 375f)

        // Panel derecho: acciones rápidas
        addPanel(root, 1305f, 205f, 475f, 405f, 30f)

        val sideImage = ImageView(ctx).apply {
            if (imageId != 0) setImageResource(imageId)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.rgb(14, 26, 48))
        }
        add(root, sideImage, 1325f, 220f, 435f, 175f)

        add(
            root,
            View(ctx).apply {
                setBackgroundColor(Color.argb(100, 6, 16, 32))
            },
            1325f, 220f, 435f, 175f
        )

        add(root, text("GAME PLAY", 31f, cyan, true), 1350f, 255f, 360f, 45f)
        add(root, text("PLAY HARDER", 24f, white), 1350f, 305f, 360f, 40f)

        addItem(root, items["Grabar"], 1325f, 410f, 435f, 85f)
        addItem(root, items["Apps flotantes"], 1325f, 510f, 435f, 85f)

        // Placa inferior izquierda: brillo
        addPanel(root, 90f, 655f, 560f, 135f, 45f)
        add(root, text("Brillo", 25f, cyan, true), 170f, 665f, 120f, 38f)
        add(root, text("☼", 45f, cyan, true), 115f, 700f, 65f, 65f)
        add(root, bright, 230f, 710f, 360f, 45f)

        // Placa inferior derecha: volumen
        addPanel(root, 1230f, 655f, 560f, 135f, 45f)
        add(root, text("Volumen", 25f, purple, true), 1450f, 665f, 150f, 38f)
        add(root, text("◖))", 40f, purple, true), 1270f, 700f, 90f, 65f)
        add(root, vol, 1390f, 710f, 340f, 45f)

        // Placa central inferior
        addPanel(root, 710f, 650f, 460f, 145f, 55f)
        add(root, text("GAME PLAY", 34f, white, true), 735f, 675f, 410f, 85f)

        // Mensaje de estado
        val status = text("SISTEMA LISTO", 18f, cyan, true)
        add(root, status, 700f, 800f, 500f, 25f)

        return root
    }

    private fun section(
        root: FrameLayout,
        title: String,
        x: Float,
        y: Float,
        w: Float
    ) {
        val view = text(title, 23f, cyan, true).apply {
            background = panelBackground(22f)
        }
        add(root, view, x, y, w, 48f)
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

        item.background = tileBackground()
        item.elevation = 12f * s

        if (item is TextView) {
            item.setTextColor(white)
            item.gravity = Gravity.CENTER
            item.textSize = 14f
            item.isAllCaps = false
        }

        add(root, item, x, y, w, h)
    }

    private fun addPanel(
        root: FrameLayout,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        radius: Float
    ) {
        val panel = View(ctx).apply {
            background = panelBackground(radius)
            elevation = 4f * s
        }
        add(root, panel, x, y, w, h)
    }

    private fun add(
        root: FrameLayout,
        view: View,
        x: Float,
        y: Float,
        w: Float,
        h: Float
    ) {
        val params = FrameLayout.LayoutParams(
            (w * s).toInt().coerceAtLeast(1),
            (h * s).toInt().coerceAtLeast(1)
        ).apply {
            leftMargin = (x * s).toInt()
            topMargin = (y * s).toInt()
        }
        root.addView(view, params)
    }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView {
        return TextView(ctx).apply {
            text = value
            setTextColor(color)
            setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size * s)
            gravity = Gravity.CENTER
            includeFontPadding = false
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setShadowLayer(8f * s, 0f, 0f, color)
        }
    }

    private fun panelBackground(radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius * s
            setColor(Color.argb(225, 9, 21, 42))
            setStroke((2f * s).toInt().coerceAtLeast(1), Color.argb(190, 45, 225, 255))
        }
    }

    private fun tileBackground(): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 18f * s
            setColor(Color.argb(235, 14, 31, 55))
            setStroke((2f * s).toInt().coerceAtLeast(1), Color.argb(220, 45, 225, 255))
        }
    }

    private fun outerBackground(): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 48f * s
            setColor(Color.argb(210, 4, 10, 24))
            setStroke((4f * s).toInt().coerceAtLeast(1), cyan)
        }
    }
}

private class HudGauges(
    context: Context,
    private val scale: Float,
    private val cyan: Int,
    private val purple: Int,
    private val white: Int
) : View(context) {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val values = listOf(
            Triple("FPS", "60", 0.82f),
            Triple("CPU", "42%", 0.42f),
            Triple("GPU", "68%", 0.68f)
        )

        val barWidth = width * 0.72f
        val startX = width * 0.14f
        val startY = height * 0.70f
        val rowGap = 34f * scale

        values.forEachIndexed { index, entry ->
            val y = startY + index * rowGap
            val color = if (index == 1) purple else cyan

            paint.color = white
            paint.textSize = 16f * scale
            paint.typeface = Typeface.DEFAULT_BOLD
            canvas.drawText("${entry.first}  ${entry.second}", startX, y, paint)

            val barY = y + 8f * scale
            paint.color = Color.argb(150, 255, 255, 255)
            canvas.drawRoundRect(
                startX + 120f * scale,
                barY,
                startX + 120f * scale + barWidth * 0.55f,
                barY + 8f * scale,
                5f * scale,
                5f * scale,
                paint
            )

            paint.color = color
            canvas.drawRoundRect(
                startX + 120f * scale,
                barY,
                startX + 120f * scale + barWidth * 0.55f * entry.third,
                barY + 8f * scale,
                5f * scale,
                5f * scale,
                paint
            )
        }
    }
}