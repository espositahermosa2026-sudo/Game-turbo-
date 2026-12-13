package com.tuusuario.gameturbo

import android.content.Context
import android.graphics.*
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.ShapeDrawable
import android.graphics.drawable.shapes.PathShape
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextClock
import android.widget.TextView

private val HCyan = Color.rgb(53, 239, 255)
private val HCyanBright = Color.rgb(165, 252, 255)
private val HBlue = Color.rgb(22, 140, 255)
private val HPurple = Color.rgb(185, 72, 255)
private val HPurpleDark = Color.rgb(82, 24, 136)
private val HWhite = Color.WHITE

/* GEOMETRÍAS */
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

private fun createWingHeaderPath(
    l: Float, t: Float, r: Float, b: Float,
    cut: Float, flipX: Boolean = false
): Path {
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

private fun createCenter3DFramePath(
    l: Float, t: Float, r: Float, b: Float, s: Float
): Path {
    val stepX = 24f * s
    val stepY = 18f * s
    return Path().apply {
        moveTo(l, t + stepY * 2f)
        lineTo(l + stepX, t + stepY)
        lineTo(l + stepX * 2f, t)
        lineTo(r - stepX * 2f, t)
        lineTo(r - stepX, t + stepY)
        lineTo(r, t + stepY * 2f)
        lineTo(r, b - stepY * 2f)
        lineTo(r - stepX, b - stepY)
        lineTo(r - stepX * 2f, b)
        lineTo(l + stepX * 2f, b)
        lineTo(l + stepX, b - stepY)
        lineTo(l, b - stepY * 2f)
        close()
    }
}

private fun createChamferRectPath(
    l: Float, t: Float, r: Float, b: Float, k: Float
): Path {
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

/* PLACA 3D REUTILIZABLE */
class Hud3DPlateDrawable(
    private val s: Float,
    private val shapeBuilder: (l: Float, t: Float, r: Float, b: Float) -> Path,
    private val primaryBorder: Int = HCyan,
    private val secondaryBorder: Int = HPurple,
    private val fillAlpha: Int = 185,
    private val depthPx: Float = 5f
) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val pad = (depthPx + 4f) * s
        val l = bounds.left.toFloat() + pad * 0.5f
        val t = bounds.top.toFloat() + pad * 0.5f
        val r = bounds.right.toFloat() - pad
        val b = bounds.bottom.toFloat() - pad

        val d = depthPx * s
        val mainPath = shapeBuilder(l, t, r, b)
        val depthPath = shapeBuilder(l + d * 0.55f, t + d, r + d * 0.55f, b + d)
        val bevelPath = shapeBuilder(l + 4f * s, t + 4f * s, r - 4f * s, b - 4f * s)

        if (fillAlpha > 0) {
            p.style = Paint.Style.FILL
            p.color = Color.argb((fillAlpha * 0.7f).toInt().coerceIn(0, 255), 5, 11, 26)
            canvas.drawPath(depthPath, p)

            p.shader = LinearGradient(
                l, t, r, b,
                intArrayOf(
                    Color.argb(fillAlpha, 28, 56, 88),
                    Color.argb(fillAlpha, 12, 26, 48),
                    Color.argb(fillAlpha, 6, 14, 30)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(mainPath, p)
            p.shader = null
        }

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE

        p.color = primaryBorder
        p.strokeWidth = 10f * s
        p.alpha = 36
        canvas.drawPath(mainPath, p)

        p.color = HPurpleDark
        p.strokeWidth = 3.2f * s
        p.alpha = 235
        canvas.drawPath(depthPath, p)

        p.color = primaryBorder
        p.strokeWidth = 2.8f * s
        p.alpha = 255
        canvas.drawPath(mainPath, p)

        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(
                Color.argb(245, 165, 252, 255),
                Color.argb(
                    215,
                    Color.red(secondaryBorder),
                    Color.green(secondaryBorder),
                    Color.blue(secondaryBorder)
                ),
                Color.argb(100, 12, 34, 66)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        p.strokeWidth = 2f * s
        canvas.drawPath(bevelPath, p)
        p.shader = null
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

/* CHASIS MODULAR 3D HORIZONTAL */
class HudOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun makeChasisPath(
        insetX: Float, insetY: Float,
        shiftX: Float = 0f, shiftY: Float = 0f
    ): Path {
        val l = bounds.left + insetX + shiftX
        val t = bounds.top + insetY + shiftY
        val r = bounds.right - insetX + shiftX
        val b = bounds.bottom - insetY + shiftY

        return Path().apply {
            moveTo(l + 95f * s, t + 12f * s)
            lineTo(l + 470f * s, t + 12f * s)
            lineTo(l + 545f * s, t + 65f * s)
            lineTo(l + 685f * s, t + 65f * s)
            lineTo(l + 735f * s, t + 20f * s)
            lineTo(r - 735f * s, t + 20f * s)
            lineTo(r - 685f * s, t + 65f * s)
            lineTo(r - 545f * s, t + 65f * s)
            lineTo(r - 470f * s, t + 12f * s)
            lineTo(r - 95f * s, t + 12f * s)
            lineTo(r - 12f * s, t + 95f * s)
            lineTo(r - 12f * s, b - 115f * s)
            lineTo(r - 95f * s, b - 25f * s)
            lineTo(r - 610f * s, b - 25f * s)
            lineTo(r - 675f * s, b - 75f * s)
            lineTo(l + 675f * s, b - 75f * s)
            lineTo(l + 610f * s, b - 25f * s)
            lineTo(l + 95f * s, b - 25f * s)
            lineTo(l + 12f * s, b - 115f * s)
            lineTo(l + 12f * s, t + 95f * s)
            close()
        }
    }

    private fun makeLeftWingPath(dx: Float = 0f, dy: Float = 0f): Path {
        val l = bounds.left + dx
        val t = bounds.top + dy
        val b = bounds.bottom + dy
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

    private fun makeRightWingPath(dx: Float = 0f, dy: Float = 0f): Path {
        val r = bounds.right + dx
        val t = bounds.top + dy
        val b = bounds.bottom + dy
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

    private fun stroke(
        canvas: Canvas, path: Path, color: Int,
        width: Float, alpha: Int = 255
    ) {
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

        val d = 6f * s
        val outerDepth = makeChasisPath(0f, 0f, d * 0.5f, d)
        val outerMain = makeChasisPath(0f, 0f)
        val outerBevel = makeChasisPath(12f * s, 12f * s)

        p.style = Paint.Style.FILL
        p.color = Color.argb(135, 4, 9, 20)
        canvas.drawPath(outerDepth, p)

        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(
                Color.argb(175, 22, 48, 78),
                Color.argb(185, 11, 26, 48),
                Color.argb(195, 6, 15, 32)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(outerMain, p)
        p.shader = null

        stroke(canvas, outerMain, HCyan, 20f * s, 40)
        stroke(canvas, outerDepth, HPurpleDark, 4f * s, 230)
        stroke(canvas, outerMain, HCyan, 5.5f * s, 255)

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(HCyanBright, HPurple, Color.argb(110, 22, 140, 255)),
            null,
            Shader.TileMode.CLAMP
        )
        p.strokeWidth = 3.5f * s
        p.alpha = 245
        canvas.drawPath(outerBevel, p)
        p.shader = null

        val leftShadow = makeLeftWingPath(d * 0.4f, d * 0.8f)
        val leftMain = makeLeftWingPath()
        val rightShadow = makeRightWingPath(d * 0.4f, d * 0.8f)
        val rightMain = makeRightWingPath()

        stroke(canvas, leftShadow, HPurpleDark, 3.2f * s, 210)
        stroke(canvas, leftMain, HPurple, 3.8f * s, 220)
        stroke(canvas, leftMain, HCyan, 2.2f * s, 240)

        stroke(canvas, rightShadow, HPurpleDark, 3.2f * s, 210)
        stroke(canvas, rightMain, HPurple, 3.8f * s, 220)
        stroke(canvas, rightMain, HCyan, 2.2f * s, 240)

        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND

        p.color = HCyan
        p.strokeWidth = 4f * s
        canvas.drawLine(l + 490f * s, t + 45f * s, l + 695f * s, t + 115f * s, p)
        canvas.drawLine(r - 490f * s, t + 45f * s, r - 695f * s, t + 115f * s, p)

        p.color = HPurple
        p.strokeWidth = 3f * s
        canvas.drawLine(l + 520f * s, t + 85f * s, l + 680f * s, t + 135f * s, p)
        canvas.drawLine(r - 520f * s, t + 85f * s, r - 680f * s, t + 135f * s, p)

        p.color = HPurple
        p.strokeWidth = 3.5f * s
        canvas.drawLine(l + 12f * s, t + 240f * s, l + 32f * s, t + 215f * s, p)
        canvas.drawLine(l + 12f * s, b - 240f * s, l + 32f * s, b - 215f * s, p)
        canvas.drawLine(r - 12f * s, t + 240f * s, r - 32f * s, t + 215f * s, p)
        canvas.drawLine(r - 12f * s, b - 240f * s, r - 32f * s, b - 215f * s, p)

        p.color = HCyan
        p.strokeWidth = 3.5f * s
        canvas.drawLine(l + 600f * s, b - 42f * s, l + 720f * s, b - 95f * s, p)
        canvas.drawLine(r - 600f * s, b - 42f * s, r - 720f * s, b - 95f * s, p)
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

/* CHASIS VERTICAL 3D */
class HudPortraitOuterDrawable(private val s: Float) : Drawable() {

    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    private fun makePortraitPath(
        inset: Float, dx: Float = 0f, dy: Float = 0f
    ): Path {
        val l = bounds.left + inset + dx
        val t = bounds.top + inset + dy
        val r = bounds.right - inset + dx
        val b = bounds.bottom - inset + dy
        val cut = 46f * s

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

    override fun draw(canvas: Canvas) {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val r = bounds.right.toFloat()
        val b = bounds.bottom.toFloat()

        val d = 6f * s
        val depthPath = makePortraitPath(0f, d * 0.5f, d)
        val mainPath = makePortraitPath(0f)
        val bevelPath = makePortraitPath(11f * s)

        p.style = Paint.Style.FILL
        p.color = Color.argb(145, 4, 9, 20)
        canvas.drawPath(depthPath, p)

        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(
                Color.argb(185, 22, 48, 78),
                Color.argb(195, 11, 26, 48),
                Color.argb(205, 6, 15, 32)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(mainPath, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL
        p.strokeCap = Paint.Cap.SQUARE

        p.color = HCyan
        p.strokeWidth = 18f * s
        p.alpha = 36
        canvas.drawPath(mainPath, p)

        p.color = HPurpleDark
        p.strokeWidth = 3.5f * s
        p.alpha = 235
        canvas.drawPath(depthPath, p)

        p.color = HCyan
        p.strokeWidth = 5f * s
        p.alpha = 255
        canvas.drawPath(mainPath, p)

        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(HCyanBright, HPurple, Color.argb(120, 22, 140, 255)),
            null,
            Shader.TileMode.CLAMP
        )
        p.strokeWidth = 3f * s
        p.alpha = 245
        canvas.drawPath(bevelPath, p)
        p.shader = null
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

/* BOTONES 3D DE CONTROL */
class HudTileDrawable(private val s: Float) : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val d = 3.5f * s
        val l = bounds.left.toFloat() + 2f * s
        val t = bounds.top.toFloat() + 2f * s
        val r = bounds.right.toFloat() - 5f * s
        val b = bounds.bottom.toFloat() - 5f * s
        val k = 14f * s

        val path = createChamferRectPath(l, t, r, b, k)
        val depthPath = createChamferRectPath(l + d * 0.5f, t + d, r + d * 0.5f, b + d, k)
        val inner = createChamferRectPath(
            l + 4f * s, t + 4f * s, r - 4f * s, b - 4f * s,
            (k - 3f * s).coerceAtLeast(4f * s)
        )

        p.style = Paint.Style.FILL
        p.color = Color.argb(170, 4, 9, 20)
        canvas.drawPath(depthPath, p)

        p.shader = LinearGradient(
            l, t, l, b,
            intArrayOf(
                Color.argb(215, 38, 66, 102),
                Color.argb(220, 16, 32, 56),
                Color.argb(225, 8, 18, 36)
            ),
            null, Shader.TileMode.CLAMP
        )
        canvas.drawPath(path, p)
        p.shader = null

        p.style = Paint.Style.STROKE
        p.strokeJoin = Paint.Join.BEVEL

        p.color = HPurpleDark
        p.strokeWidth = 2.2f * s
        canvas.drawPath(depthPath, p)

        p.color = HCyan
        p.strokeWidth = 2.2f * s
        canvas.drawPath(path, p)

        p.shader = LinearGradient(
            l, t, r, b,
            intArrayOf(HCyanBright, HPurple, Color.argb(120, 22, 140, 255)),
            null, Shader.TileMode.CLAMP
        )
        p.strokeWidth = 1.4f * s
        canvas.drawPath(inner, p)
        p.shader = null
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

/* REFLEJO DE CRISTAL 3D SOBRE EL BANNER CENTRAL */
class HudCenter3DGlassOverlay : Drawable() {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun draw(canvas: Canvas) {
        val l = bounds.left.toFloat()
        val t = bounds.top.toFloat()
        val r = bounds.right.toFloat()
        val b = bounds.bottom.toFloat()

        val sheenPath = Path().apply {
            moveTo(l, t)
            lineTo(l + (r - l) * 0.58f, t)
            lineTo(l + (r - l) * 0.24f, b)
            lineTo(l, b)
            close()
        }

        p.style = Paint.Style.FILL
        p.shader = LinearGradient(
            l, t, l + (r - l) * 0.5f, b * 0.7f,
            intArrayOf(
                Color.argb(34, 140, 245, 255),
                Color.argb(12, 179, 76, 255),
                Color.argb(0, 0, 0, 0)
            ),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(sheenPath, p)
        p.shader = null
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
            0 -> {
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
            1 -> {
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
                canvas.drawArc(
                    RectF(cx + r * 0.3f, cy - r * 0.7f, cx + r * 1.1f, cy + r * 0.7f),
                    -50f, 100f, false, p
                )
                canvas.drawArc(
                    RectF(cx + r * 0.4f, cy - r * 1.2f, cx + r * 1.6f, cy + r * 1.2f),
                    -55f, 110f, false, p
                )
            }
            2 -> {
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
            3 -> {
                val rect = RectF(
                    cx - r * 1.6f, cy - r * 0.95f,
                    cx + r * 1.6f, cy + r * 0.95f
                )
                canvas.drawRoundRect(rect, r * 0.95f, r * 0.95f, p)
                canvas.drawLine(cx - r * 0.95f, cy, cx - r * 0.45f, cy, p)
                canvas.drawLine(
                    cx - r * 0.7f, cy - r * 0.25f,
                    cx - r * 0.7f, cy + r * 0.25f, p
                )
                p.style = Paint.Style.FILL
                canvas.drawCircle(cx + r * 0.65f, cy - r * 0.22f, r * 0.16f, p)
                canvas.drawCircle(cx + r * 0.95f, cy + r * 0.18f, r * 0.16f, p)
            }
        }
    }

    override fun setAlpha(alpha: Int) {
        p.alpha = alpha
    }

    override fun setColorFilter(colorFilter: ColorFilter?) {
        p.colorFilter = colorFilter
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
            p.color = Color.argb(165, 18, 28, 48)
            p.clearShadowLayer()
            canvas.drawArc(oval, 135f, 270f, false, p)

            p.color = HPurple
            p.strokeWidth = 3.2f
            canvas.drawArc(oval, 135f, 270f, false, p)

            val arcColor = if (i == 1) Color.rgb(175, 120, 255) else HCyan
            p.color = arcColor
            p.strokeWidth = 18f
            p.setShadowLayer(16f, 0f, 0f, arcColor)
            canvas.drawArc(oval, 135f, 270f * values[i], false, p)
            p.clearShadowLayer()

            p.style = Paint.Style.FILL
            p.textAlign = Paint.Align.CENTER
            p.typeface = Typeface.DEFAULT_BOLD
            p.textSize = 48f
            p.color = if (i == 1) Color.rgb(220, 165, 255) else HWhite
            p.setShadowLayer(12f, 0f, 0f, if (i == 1) HPurple else HCyan)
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
    private val s: Float,
    private val compactX: Float = 0.86f,
    private val compactY: Float = 0.88f,
    private val offsetY: Float = -28f
) {

    lateinit var gauges: HudGauges
    lateinit var msg: TextView

    private fun u(v: Float): Int = (v * s).toInt().coerceAtLeast(1)

    /* CONEXIÓN MEJORADA DE BRILLO Y VOLUMEN */
    private fun connectSliders(bright: SeekBar, vol: SeekBar) {

        // BRILLO
        bright.max = 255

        val currentBrightness = try {
            Settings.System.getInt(
                ctx.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            ).coerceIn(0, 255)
        } catch (_: Exception) {
            128
        }

        bright.progress = currentBrightness

        bright.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        try {
                            ShizukuHelper.setBrightness(progress)
                        } catch (_: Exception) {
                            if (::msg.isInitialized) {
                                msg.text = "No se pudo cambiar el brillo"
                            }
                        }
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) {}

                override fun onStopTrackingTouch(seekBar: SeekBar) {}
            }
        )

        // VOLUMEN
        val audio = ctx.getSystemService(
            Context.AUDIO_SERVICE
        ) as AudioManager

        vol.max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        vol.progress = audio.getStreamVolume(AudioManager.STREAM_MUSIC)

        vol.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {

                override fun onProgressChanged(
                    seekBar: SeekBar,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) {
                        try {
                            audio.setStreamVolume(
                                AudioManager.STREAM_MUSIC,
                                progress,
                                0
                            )
                        } catch (_: Exception) {
                            if (::msg.isInitialized) {
                                msg.text = "No se pudo cambiar el volumen"
                            }
                        }
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar) {}

                override fun onStopTrackingTouch(seekBar: SeekBar) {}
            }
        )
    }

    private fun add(
        root: FrameLayout,
        view: View,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        zElev: Float = 0f
    ) {
        if (zElev > 0f) {
            view.elevation = zElev * s
        }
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
        setShadowLayer(6f * s, 0f, 0f, Color.BLACK)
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
        add(root, item, x, y, w, h, zElev = 14f)
        item.bringToFront()
    }

    /* SLIDER NEÓN */
    private fun styleNeonSeekBar(
        bar: SeekBar,
        accentColor: Int,
        scaleFactor: Float = s,
        viewHeightPx: Int = (36f * scaleFactor).toInt()
    ) {
        val trackH = (6f * scaleFactor).toInt().coerceAtLeast(4)
        val radius = trackH / 2f

        val bg = GradientDrawable().apply {
            setColor(Color.argb(215, 25, 42, 68))
            cornerRadius = radius.toFloat()
            setSize(-1, trackH)
        }

        val prog = GradientDrawable(
            GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(HBlue, accentColor)
        ).apply {
            cornerRadius = radius.toFloat()
            setSize(-1, trackH)
        }

        val clip = ClipDrawable(prog, Gravity.START, ClipDrawable.HORIZONTAL)

        bar.progressDrawable = LayerDrawable(arrayOf(bg, clip)).apply {
            setId(0, android.R.id.background)
            setId(1, android.R.id.progress)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                setLayerGravity(0, Gravity.CENTER_VERTICAL)
                setLayerHeight(0, trackH)
                setLayerGravity(1, Gravity.CENTER_VERTICAL)
                setLayerHeight(1, trackH)
            }
        }

        bar.minimumHeight = viewHeightPx
        bar.maxHeight = viewHeightPx

        val size = 22f
        val diamond = Path().apply {
            moveTo(size / 2f, 0f)
            lineTo(size, size / 2f)
            lineTo(size / 2f, size)
            lineTo(0f, size / 2f)
            close()
        }

        val thumbSize = (20f * scaleFactor).toInt().coerceAtLeast(16)

        bar.thumb = ShapeDrawable(PathShape(diamond, size, size)).apply {
            intrinsicWidth = thumbSize
            intrinsicHeight = thumbSize
            setBounds(0, 0, thumbSize, thumbSize)
            paint.color = accentColor
            paint.style = Paint.Style.FILL
            paint.setShadowLayer(6f, 0f, 0f, accentColor)
        }

        bar.splitTrack = false
        bar.setPadding(0, 0, 0, 0)
        bar.isEnabled = true
        bar.isClickable = true
        bar.isFocusable = true
    }

    fun build(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar,
        portrait: Boolean = false,
        onClose: () -> Unit
    ): FrameLayout {

        connectSliders(bright, vol)

        return if (portrait) {
            buildPortrait(items, bright, vol)
        } else {
            buildLandscape(items, bright, vol)
        }
    }

    /* MODO VERTICAL */
    private fun buildPortrait(
        items: Map<String, View>,
        bright: SeekBar,
        vol: SeekBar
    ): FrameLayout {

        val metrics = ctx.resources.displayMetrics
        val screenW = metrics.widthPixels.toFloat()

        val ps = ((screenW * 0.90f) / 860f).coerceAtLeast(0.45f)
        fun pu(v: Float): Int = (v * ps).toInt().coerceAtLeast(1)

        val root = FrameLayout(ctx).apply {
            setBackgroundColor(Color.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        }

        val wTotal = 860f
        val hTotal = 1360f

        fun pAdd(
            view: View,
            x: Float,
            y: Float,
            w: Float,
            h: Float,
            zElev: Float = 0f
        ) {
            if (zElev > 0f) view.elevation = zElev * ps

            val lp = FrameLayout.LayoutParams(pu(w), pu(h)).apply {
                gravity = Gravity.TOP or Gravity.START
                leftMargin = pu(x)
                topMargin = pu(y)
            }
            root.addView(view, lp)
        }

        fun pText(
            value: String,
            size: Float,
            color: Int,
            center: Boolean = false
        ) = TextView(ctx).apply {
            text = value
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, size * ps)
            typeface = Typeface.DEFAULT_BOLD
            gravity = if (center) Gravity.CENTER else (Gravity.CENTER_VERTICAL or Gravity.START)
            includeFontPadding = false
            setShadowLayer(6f * ps, 0f, 0f, Color.BLACK)
        }

        val outer = View(ctx).apply {
            background = HudPortraitOuterDrawable(ps)
        }
        pAdd(outer, 10f, 10f, wTotal, hTotal, zElev = 2f)

        val header = View(ctx).apply {
            background = Hud3DPlateDrawable(
                ps,
                { l, t, r, b ->
                    createWingHeaderPath(l, t, r, b, 34f * ps, false)
                },
                fillAlpha = 190,
                depthPx = 5f
            )
        }
        pAdd(header, 52f, 46f, wTotal - 84f, 114f, zElev = 6f)

        pAdd(
            View(ctx).apply { background = HudVectorIcon(0, HCyan) },
            88f, 68f, 68f, 68f, zElev = 10f
        )

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 42f * ps)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setShadowLayer(6f * ps, 0f, 0f, Color.BLACK)
        }
        pAdd(clock, 180f, 62f, 520f, 82f, zElev = 10f)

        val tabBg = View(ctx).apply {
            background = Hud3DPlateDrawable(
                ps,
                { l, t, r, b ->
                    createWingHeaderPath(l, t, r, b, 20f * ps, false)
                },
                primaryBorder = HCyan,
                secondaryBorder = HPurple,
                fillAlpha = 195,
                depthPx = 4f
            )
        }
        pAdd(tabBg, 62f, 182f, wTotal - 104f, 52f, zElev = 7f)

        pAdd(
            View(ctx).apply { background = HudVectorIcon(3, HCyan) },
            84f, 190f, 36f, 36f, zElev = 11f
        )

        pAdd(
            pText("CONTROLS", 23f, HCyan, true),
            115f, 182f, wTotal - 150f, 52f, zElev = 11f
        )

        val names = listOf(
            "Edit Keymap", "Girar pantalla",
            "Alto rend.", "Crosshair Assistant",
            "Bloq. notif.", "Limpiador de RAM",
            "Bloq. gestos", "Info real"
        )

        val btnW = 352f
        val btnH = 116f
        val gapX = 24f
        val gapY = 20f
        val startX = 68f
        val startY = 252f

        names.forEachIndexed { i, name ->
            val item = items[name] ?: return@forEachIndexed
            val col = i % 2
            val row = i / 2

            item.background = HudTileDrawable(ps)

            pAdd(
                item,
                startX + col * (btnW + gapX),
                startY + row * (btnH + gapY),
                btnW,
                btnH,
                zElev = 14f
            )
            item.bringToFront()
        }

        val brightY = startY + 4 * (btnH + gapY) + 18f

        val brightPlate = View(ctx).apply {
            background = Hud3DPlateDrawable(
                ps,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 38f * ps)
                },
                fillAlpha = 190,
                depthPx = 4f
            )
        }

        pAdd(brightPlate, 58f, brightY, wTotal - 96f, 104f, zElev = 6f)
        pAdd(pText("Brillo", 23f, HCyan, false), 220f, brightY + 8f, 160f, 32f, zElev = 10f)

        pAdd(
            View(ctx).apply { background = HudVectorIcon(0, HCyan) },
            108f, brightY + 28f, 52f, 52f, zElev = 10f
        )

        styleNeonSeekBar(bright, HCyan, ps, pu(36f))
        pAdd(bright, 215f, brightY + 40f, 510f, 36f, zElev = 16f)
        bright.bringToFront()

        /* PLACA DE VOLUMEN VERTICAL */
        val volY = brightY + 116f

        val volPlate = View(ctx).apply {
            background = Hud3DPlateDrawable(
                ps,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 38f * ps)
                },
                primaryBorder = HPurple,
                secondaryBorder = HCyan,
                fillAlpha = 190,
                depthPx = 4f
            )
        }

        pAdd(volPlate, 58f, volY, wTotal - 96f, 104f, zElev = 6f)
        pAdd(pText("Volumen", 23f, HPurple, false), 220f, volY + 8f, 160f, 32f, zElev = 10f)

        pAdd(
            View(ctx).apply { background = HudVectorIcon(1, HPurple) },
            108f, volY + 28f, 52f, 52f, zElev = 10f
        )

        styleNeonSeekBar(vol, HCyan, ps, pu(36f))
        pAdd(vol, 215f, volY + 40f, 510f, 36f, zElev = 16f)
        vol.bringToFront()

        msg = pText("", 20f, HCyan, true)
        pAdd(msg, 180f, volY + 112f, 500f, 32f, zElev = 14f)

        return root
    }

    /* MODO HORIZONTAL */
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

        val outer = View(ctx).apply {
            background = HudOuterDrawable(s)
        }
        add(root, outer, 8f, 8f, 1866f, 820f, zElev = 2f)

        val leftHeader = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createWingHeaderPath(l, t, r, b, 34f * s, false)
                },
                fillAlpha = 185,
                depthPx = 5f
            )
        }
        add(root, leftHeader, 55f, 34f, 445f, 102f, zElev = 6f)

        add(
            root,
            View(ctx).apply { background = HudVectorIcon(0, HCyan) },
            90f, 54f, 60f, 60f, zElev = 10f
        )

        val clock = TextClock(ctx).apply {
            format12Hour = "hh:mm a"
            format24Hour = "HH:mm"
            setTextColor(HWhite)
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 36f * s)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setShadowLayer(6f * s, 0f, 0f, Color.BLACK)
        }
        add(root, clock, 155f, 48f, 295f, 70f, zElev = 10f)

        val topHex = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 52f * s)
                },
                primaryBorder = HPurple,
                secondaryBorder = HCyan,
                fillAlpha = 195,
                depthPx = 6f
            )
        }
        add(root, topHex, 710f, 16f, 460f, 118f, zElev = 8f)
        add(root, text("GAME PLAY", 37f, HWhite, true), 730f, 30f, 420f, 90f, zElev = 12f)

        val rightHeader = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createWingHeaderPath(l, t, r, b, 34f * s, true)
                },
                fillAlpha = 185,
                depthPx = 5f
            )
        }
        add(root, rightHeader, 1380f, 34f, 445f, 102f, zElev = 6f)
        add(root, text("GAME SPACE", 31f, HWhite, true), 1395f, 48f, 320f, 70f, zElev = 10f)

        add(
            root,
            View(ctx).apply { background = HudVectorIcon(3, HCyan) },
            1715f, 58f, 62f, 50f, zElev = 10f
        )

        addWingTab(root, "CONTROLS", 3, 72f, 156f, 365f, false)
        addWingTab(root, "QUICK ACTIONS", 2, 1365f, 156f, 365f, true)

        val names = listOf(
            "Edit Keymap", "Girar pantalla",
            "Alto rend.", "Crosshair Assistant",
            "Bloq. notif.", "Limpiador de RAM",
            "Bloq. gestos", "Info real"
        )

        names.forEachIndexed { i, name ->
            val col = i % 2
            val row = i / 2
            addItem(
                root,
                items[name],
                78f + col * 228f,
                222f + row * 98f,
                212f,
                84f
            )
        }

        val banner = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.95f
        }
        add(root, banner, 585f, 165f, 710f, 465f, zElev = 4f)

        add(
            root,
            View(ctx).apply {
                setBackgroundColor(Color.parseColor("#22061020"))
            },
            585f, 165f, 710f, 465f, zElev = 5f
        )

        add(
            root,
            View(ctx).apply {
                background = HudCenter3DGlassOverlay()
            },
            585f, 165f, 710f, 465f, zElev = 6f
        )

        val centerFrame3D = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createCenter3DFramePath(l, t, r, b, s)
                },
                primaryBorder = HCyan,
                secondaryBorder = HPurple,
                fillAlpha = 0,
                depthPx = 6f
            )
        }
        add(root, centerFrame3D, 578f, 158f, 724f, 479f, zElev = 8f)

        add(
            root,
            View(ctx).apply { background = HudVectorIcon(2, HCyan) },
            795f, 178f, 34f, 34f, zElev = 12f
        )

        add(root, text("PERFORMANCE", 23f, HCyan, true), 830f, 175f, 235f, 40f, zElev = 12f)

        gauges = HudGauges(ctx, s)
        add(root, gauges, 585f, 210f, 710f, 410f, zElev = 11f)

        val sideImage = ImageView(ctx).apply {
            setImageResource(R.drawable.gameplay_personaje_banner)
            scaleType = ImageView.ScaleType.CENTER_CROP
            alpha = 0.95f
        }
        add(root, sideImage, 1345f, 222f, 445f, 185f, zElev = 5f)

        add(
            root,
            View(ctx).apply {
                setBackgroundColor(Color.parseColor("#44061020"))
            },
            1345f, 222f, 445f, 185f, zElev = 6f
        )

        val sideBorder3D = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createChamferRectPath(l, t, r, b, 14f * s)
                },
                primaryBorder = HCyan,
                secondaryBorder = HPurple,
                fillAlpha = 0,
                depthPx = 4.5f
            )
        }
        add(root, sideBorder3D, 1343f, 220f, 449f, 189f, zElev = 8f)

        add(root, text("GAME PLAY", 30f, HCyan), 1370f, 260f, 360f, 44f, zElev = 12f)
        add(root, text("PLAY HARDER", 23f, HWhite), 1370f, 308f, 360f, 38f, zElev = 12f)

        addItem(root, items["Grabar"], 1345f, 422f, 445f, 88f)
        addItem(root, items["Apps flotantes"], 1345f, 524f, 445f, 88f)

        /* BRILLO */
        val brightPlate3D = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 36f * s)
                },
                fillAlpha = 185,
                depthPx = 4f
            )
        }
        add(root, brightPlate3D, 75f, 688f, 560f, 94f, zElev = 6f)
        add(root, text("Brillo", 22f, HCyan, true), 205f, 694f, 110f, 26f, zElev = 10f)

        add(
            root,
            View(ctx).apply { background = HudVectorIcon(0, HCyan) },
            122f, 709f, 52f, 52f, zElev = 10f
        )

        styleNeonSeekBar(bright, HCyan, s, u(36f))
        add(root, bright, 215f, 718f, 365f, 36f, zElev = 16f)
        bright.bringToFront()

        /* GAME PLAY CENTRAL */
        val bottomHex3D = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 52f * s)
                },
                primaryBorder = HPurple,
                secondaryBorder = HCyan,
                fillAlpha = 195,
                depthPx = 6f
            )
        }
        add(root, bottomHex3D, 710f, 668f, 460f, 125f, zElev = 8f)
        add(root, text("GAME PLAY", 34f, HWhite, true), 730f, 686f, 420f, 88f, zElev = 12f)

        /* VOLUMEN */
        val volPlate3D = View(ctx).apply {
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createHexPath(l, t, r, b, 36f * s)
                },
                fillAlpha = 185,
                depthPx = 4f
            )
        }
        add(root, volPlate3D, 1245f, 688f, 560f, 94f, zElev = 6f)
        add(root, text("Volumen", 22f, HPurple, true), 1385f, 694f, 135f, 26f, zElev = 10f)

        add(
            root,
            View(ctx).apply { background = HudVectorIcon(1, HPurple) },
            1295f, 709f, 56f, 52f, zElev = 10f
        )

        styleNeonSeekBar(vol, HCyan, s, u(36f))
        add(root, vol, 1385f, 718f, 365f, 36f, zElev = 16f)
        vol.bringToFront()

        msg = text("", 18f, HCyan, true)
        add(root, msg, 700f, 800f, 500f, 25f, zElev = 14f)

        root.post {
            root.pivotX = root.width / 2f
            root.pivotY = root.height / 2f
            root.scaleX = compactX
            root.scaleY = compactY
            root.translationY = offsetY * s
        }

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
            background = Hud3DPlateDrawable(
                s,
                { l, t, r, b ->
                    createWingHeaderPath(l, t, r, b, 20f * s, flipX)
                },
                primaryBorder = HCyan,
                secondaryBorder = HPurple,
                fillAlpha = 195,
                depthPx = 4f
            )
        }
        add(root, bg, x, y, w, 46f, zElev = 7f)

        add(
            root,
            View(ctx).apply {
                background = HudVectorIcon(iconType, HCyan)
            },
            x + 22f, y + 6f, 34f, 34f, zElev = 11f
        )

        add(
            root,
            text(title, 21f, HCyan, true),
            x + 48f, y, w - 65f, 46f, zElev = 11f
        )
    }
}