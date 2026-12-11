
package com.tuusuario.gameturbo

import android.app.ActivityManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color as AColor
import android.graphics.PixelFormat
import android.graphics.drawable.ClipDrawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.DisplayMetrics
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var bubbleView: View? = null
    private var panelView: View? = null
    private var panelVisible = false
    private var mira: MiraManager? = null
    private var rotView: View? = null
    private var info: InfoManager? = null
    private var km: KmManager? = null
    private var apps: AppsManager? = null
    private var backView: View? = null
    private var msgView: TextView? = null

    // PALETA ROJA
    private val tealInt = AColor.parseColor("#FFFF3030")
    private val purpleInt = AColor.parseColor("#FF8B1010")
    private val grayText = AColor.WHITE

    private val BUBBLE_SIZE_DP = 56
    private val TOUCH_WIDTH_DP = 56
    private val TOUCH_HEIGHT_DP = 78
    private val LINE_WIDTH_DP = 4
    private val EDGE_DISTANCE_DP = 38

    private val toggleLabels = setOf(
        "Alto rend.",
        "Girar pantalla",
        "Crosshair Assistant",
        "Bloq. notif.",
        "Bloq. gestos",
        "Info real",
        "Grabar",
        "Edit Keymap"
    )

    private val toggleStates = mutableMapOf<String, Boolean>()
    private val handler = Handler(Looper.getMainLooper())
    private var statsView: HudGauges? = null

    private val statsRunnable = object : Runnable {
        override fun run() {
            refreshStats()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int = START_STICKY

    override fun onCreate() {
        super.onCreate()

        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        mira = MiraManager(this, windowManager)
        info = InfoManager(this, windowManager)
        km = KmManager(this, windowManager)
        apps = AppsManager(this, windowManager)

        showBubble()

        Thread {
            ShizukuHelper.runCommand(
                "cmd appops set $packageName RUN_IN_BACKGROUND allow; " +
                    "cmd appops set $packageName RUN_ANY_IN_BACKGROUND allow; " +
                    "cmd deviceidle whitelist +$packageName; " +
                    "am set-standby-bucket $packageName active"
            )
        }.start()
    }

    private fun dp(v: Int): Int =
        (v * resources.displayMetrics.density).toInt()

    private fun cmToPx(cm: Float): Int {
        val density = resources.displayMetrics.density
        return (cm * (160f / 2.54f) * density).toInt()
    }

    @Suppress("DEPRECATION")
    private fun screenSize(): Pair<Int, Int> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val bounds = windowManager.currentWindowMetrics.bounds
            Pair(bounds.width(), bounds.height())
        } else {
            val dm = DisplayMetrics()
            windowManager.defaultDisplay.getRealMetrics(dm)
            Pair(dm.widthPixels, dm.heightPixels)
        }
    }

    private fun getRamUsagePercent(): Int {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memoryInfo)

        val used = memoryInfo.totalMem - memoryInfo.availMem

        return (
            (used.toFloat() / memoryInfo.totalMem.toFloat()) * 100
        ).toInt()
    }

    private fun refreshStats() {
        statsView?.let {
            it.ram = getRamUsagePercent()
            it.fps = ShizukuHelper.fps
            it.cpu = ShizukuHelper.cpu
            it.invalidate()
        }
    }

    private fun showBubble() {
        val touchWidth = dp(TOUCH_WIDTH_DP)
        val touchHeight = dp(TOUCH_HEIGHT_DP)
        val bubbleSize = dp(BUBBLE_SIZE_DP)
        val lineWidth = dp(LINE_WIDTH_DP)
        val edgeDistance = dp(EDGE_DISTANCE_DP)

        val container = FrameLayout(this).apply {
            setBackgroundColor(AColor.TRANSPARENT)
            clipChildren = false
            clipToPadding = false
        }

        val circle = FrameLayout(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    AColor.parseColor("#FF501010"),
                    AColor.parseColor("#FF1B0808"),
                    AColor.parseColor("#FF080808")
                )
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(2), tealInt)
            }
            elevation = dp(12).toFloat()
        }

        val logo = TextView(this).apply {
            text = "G"
            gravity = Gravity.CENTER
            setTextColor(AColor.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            typeface = android.graphics.Typeface.create(
                "sans-serif-black",
                android.graphics.Typeface.BOLD
            )
            setShadowLayer(dp(7).toFloat(), 0f, 0f, tealInt)
        }

        val accent = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(3).toFloat()
                setColor(tealInt)
            }
        }

        circle.addView(
            logo,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        circle.addView(
            accent,
            FrameLayout.LayoutParams(
                dp(22),
                dp(3),
                Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            ).apply {
                bottomMargin = dp(8)
            }
        )

        val line = View(this).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    AColor.WHITE,
                    tealInt,
                    purpleInt
                )
            ).apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = lineWidth / 2f
            }
            elevation = dp(10).toFloat()
            visibility = View.GONE
        }

        container.addView(
            circle,
            FrameLayout.LayoutParams(
                bubbleSize,
                bubbleSize,
                Gravity.CENTER
            )
        )

        container.addView(
            line,
            FrameLayout.LayoutParams(
                lineWidth,
                touchHeight,
                Gravity.LEFT or Gravity.CENTER_VERTICAL
            )
        )

        val params = WindowManager.LayoutParams(
            touchWidth,
            touchHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.LEFT
            x = 0
            y = dp(180)

            if (Build.VERSION.SDK_INT >= 28) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        fun showCircle() {
            circle.visibility = View.VISIBLE
            line.visibility = View.GONE
        }

        fun showLine(side: Int) {
            circle.visibility = View.GONE
            line.visibility = View.VISIBLE

            val lineParams = line.layoutParams as FrameLayout.LayoutParams
            lineParams.width = lineWidth
            lineParams.height = touchHeight
            lineParams.gravity = if (side < 0) {
                Gravity.LEFT or Gravity.CENTER_VERTICAL
            } else {
                Gravity.RIGHT or Gravity.CENTER_VERTICAL
            }
            lineParams.leftMargin = 0
            lineParams.rightMargin = 0
            line.layoutParams = lineParams
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - touchX
                    val dy = event.rawY - touchY

                    if (
                        kotlin.math.abs(dx) > dp(5) ||
                        kotlin.math.abs(dy) > dp(5)
                    ) {
                        moved = true
                    }

                    if (moved) {
                        val (screenW, screenH) = screenSize()

                        val proposedX = (initialX + dx.toInt())
                            .coerceIn(
                                0,
                                (screenW - touchWidth).coerceAtLeast(0)
                            )

                        params.y = (initialY + dy.toInt())
                            .coerceIn(
                                0,
                                (screenH - touchHeight).coerceAtLeast(0)
                            )

                        val leftDistance = proposedX
                        val rightDistance = screenW - (proposedX + touchWidth)

                        when {
                            leftDistance <= edgeDistance -> {
                                params.x = 0
                                showLine(-1)
                            }

                            rightDistance <= edgeDistance -> {
                                params.x =
                                    (screenW - touchWidth).coerceAtLeast(0)
                                showLine(1)
                            }

                            else -> {
                                params.x = proposedX
                                showCircle()
                            }
                        }

                        try {
                            windowManager.updateViewLayout(container, params)
                        } catch (_: Exception) {
                        }
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        togglePanel()
                    } else {
                        val (screenW, _) = screenSize()
                        val leftDistance = params.x
                        val rightDistance =
                            screenW - (params.x + touchWidth)

                        when {
                            leftDistance <= edgeDistance -> {
                                params.x = 0
                                showLine(-1)
                            }

                            rightDistance <= edgeDistance -> {
                                params.x =
                                    (screenW - touchWidth).coerceAtLeast(0)
                                showLine(1)
                            }

                            else -> showCircle()
                        }

                        try {
                            windowManager.updateViewLayout(container, params)
                        } catch (_: Exception) {
                        }
                    }
                    true
                }

                MotionEvent.ACTION_CANCEL -> true
                else -> false
            }
        }

        bubbleView = container
        windowManager.addView(container, params)
    }

    private fun togglePanel() {
        if (panelVisible) {
            handler.removeCallbacks(statsRunnable)
            ShizukuHelper.stopStats()

            msgView = null
            statsView = null

            panelView?.let {
                try {
                    windowManager.removeView(it)
                } catch (_: Exception) {
                }
            }

            panelView = null
            panelVisible = false
        } else {
            showPanel()
            panelVisible = true
            ShizukuHelper.startStats()
            handler.post(statsRunnable)
        }
    }

    private fun runFunction(
        label: String,
        done: () -> Unit = {}
    ) {
        if (label == "Grabar") {
            val newState = !(toggleStates[label] ?: false)

            msgView?.text = if (newState) {
                "Iniciando grabación..."
            } else {
                "Deteniendo grabación..."
            }

            Thread {
                val msg = ShizukuHelper.recordScreen(newState)
                val active = ShizukuHelper.isRecording()

                handler.post {
                    toggleStates["Grabar"] = active
                    msgView?.text = "Grabar: $msg"
                    done()
                }
            }.start()

            return
        }

        val newState = !(toggleStates[label] ?: false)
        toggleStates[label] = newState

        if (label == "Crosshair Assistant") {
            mira?.setVisible(newState)
            return
        }

        if (label == "Apps flotantes") {
            if (panelVisible) togglePanel()
            apps?.show()
            return
        }

        if (label == "Edit Keymap") {
            km?.setVisible(newState)
            msgView?.text = if (newState) {
                "Edit Keymap activo (mantén presionado para editar)"
            } else {
                "Edit Keymap apagado"
            }
            return
        }

        if (label == "Info real") {
            info?.setVisible(newState)
            return
        }

        if (label == "Bloq. gestos") {
            setBackBlock(newState)

            msgView?.text = if (newState) {
                "Bloq. gestos: gesto de regresar bloqueado"
            } else {
                "Bloq. gestos: desactivado"
            }

            if (newState) Thread {
                ShizukuHelper.blockGestures(false)
            }.start()

            return
        }

        if (label == "Girar pantalla") {
            setRotation(newState)
            return
        }

        msgView?.text = "$label..."

        Thread {
            val msg: String? = when (label) {
                "Limpiador de RAM" -> ShizukuHelper.cleanRam()
                "Alto rend." -> ShizukuHelper.highPerformance(newState)
                "Bloq. notif." -> ShizukuHelper.blockNotifications(newState)
                else -> null
            }

            if (msg != null) handler.post {
                msgView?.text = "$label: $msg"
                done()
            }
        }.start()
    }

    private fun setBackBlock(on: Boolean) {
        if (on && backView == null) {
            val view = BackBlock(this)

            val params = WindowManager.LayoutParams(
                1,
                1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )

            params.gravity = Gravity.TOP or Gravity.START
            backView = view
            windowManager.addView(view, params)

        } else if (!on) {
            backView?.let {
                windowManager.removeView(it)
            }
            backView = null
        }
    }

    private fun setRotation(on: Boolean) {
        if (on && rotView == null) {
            val view = View(this)

            val params = WindowManager.LayoutParams(
                1,
                1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            )

            params.gravity = Gravity.TOP or Gravity.START

            params.screenOrientation =
                if (curRotation() == 1) {
                    ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                }

            rotView = view
            windowManager.addView(view, params)

        } else if (!on) {
            rotView?.let {
                windowManager.removeView(it)
            }
            rotView = null
        }
    }

    @Suppress("DEPRECATION")
    private fun curRotation(): Int =
        windowManager.defaultDisplay.rotation

    private fun circleBg(
        active: Boolean,
        s: Float
    ): GradientDrawable =
        GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            if (active) {
                intArrayOf(
                    AColor.WHITE,
                    AColor.parseColor("#FFFF3030"),
                    AColor.parseColor("#FF9B1010")
                )
            } else {
                intArrayOf(
                    AColor.parseColor("#FF351010"),
                    AColor.parseColor("#FF1B0A0A"),
                    AColor.parseColor("#FF090909")
                )
            }
        ).apply {
            shape = GradientDrawable.OVAL
            setStroke(
                (3f * s).toInt().coerceAtLeast(1),
                if (active) AColor.WHITE else tealInt
            )
        }

    private fun buildItem(
        iconRes: Int,
        label: String,
        s: Float
    ): View {
        val canToggle = label in toggleLabels
        val startActive = canToggle && (toggleStates[label] == true)

        val circleSize = (38f * s).toInt().coerceAtLeast(1)
        val iconSize = (23f * s).toInt().coerceAtLeast(1)

        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, (3f * s).toInt(), 0, 0)

            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    AColor.parseColor("#FF351010"),
                    AColor.parseColor("#FF1C0A0A"),
                    AColor.parseColor("#FF080808")
                )
            ).apply {
                setStroke(
                    (2f * s).toInt().coerceAtLeast(1),
                    purpleInt
                )
                cornerRadius = 14f * s
            }

            elevation = 9f * s
            clipToPadding = false
            clipChildren = false
        }

        val circle = LinearLayout(this).apply {
            gravity = Gravity.CENTER
            background = circleBg(startActive, s)
            elevation = 5f * s
        }

        val icon = ImageView(this).apply {
            if (iconRes == -5) {
                setImageDrawable(WinIcon())
            } else if (iconRes < 0) {
                setImageDrawable(GtIcon(-iconRes))
            } else {
                setImageResource(iconRes)
            }

            setColorFilter(
                if (startActive) AColor.WHITE else tealInt
            )
        }

        circle.addView(
            icon,
            LinearLayout.LayoutParams(iconSize, iconSize)
        )

        val text = TextView(this).apply {
            this.text = label
            setTextSize(TypedValue.COMPLEX_UNIT_PX, 19f * s)
            setTextColor(grayText)
            gravity = Gravity.CENTER
            maxLines = 2
            includeFontPadding = false
            setLineSpacing(0f, 0.9f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setShadowLayer(2f * s, 0f, 1f * s, tealInt)
        }

        item.addView(
            circle,
            LinearLayout.LayoutParams(circleSize, circleSize)
        )

        item.addView(
            text,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = (2f * s).toInt()
            }
        )

        item.setOnClickListener {
            item.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(80)
                .withEndAction {
                    item.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(100)
                        .start()
                }
                .start()

            runFunction(label) {
                if (label == "Grabar") {
                    val active = toggleStates["Grabar"] == true
                    circle.background = circleBg(active, s)
                    icon.setColorFilter(
                        if (active) AColor.WHITE else tealInt
                    )
                }

                if (label == "Limpiador de RAM") {
                    handler.postDelayed({
                        circle.background = circleBg(false, s)
                        icon.setColorFilter(tealInt)
                    }, 1500)
                }
            }

            if (canToggle && label != "Grabar") {
                val active = toggleStates[label] == true
                circle.background = circleBg(active, s)
                icon.setColorFilter(
                    if (active) AColor.WHITE else tealInt
                )
            } else if (label == "Limpiador de RAM") {
                circle.background = circleBg(true, s)
                icon.setColorFilter(AColor.WHITE)
            }

            if (label.endsWith("RAM")) {
                handler.postDelayed({
                    refreshStats()
                }, 1500)
            }
        }

        if (
            label == "Crosshair Assistant" ||
            label == "Edit Keymap"
        ) {
            item.setOnLongClickListener {
                toggleStates[label] = true
                circle.background = circleBg(true, s)
                icon.setColorFilter(AColor.WHITE)

                if (panelVisible) togglePanel()

                if (label == "Edit Keymap") {
                    km?.showEditor()
                } else {
                    mira?.showMenu()
                }

                true
            }
        }

        return item
    }

    private fun redSeek(
        maxV: Int,
        start: Int,
        s: Float,
        onChange: (Int) -> Unit
    ): SeekBar {
        val seekBar = SeekBar(this)
        seekBar.max = maxV
        seekBar.progress = start

        val thickness = (8f * s).toInt().coerceAtLeast(2)
        val thumbSize = (30f * s).toInt()
        val inset = ((thumbSize - thickness) / 2).coerceAtLeast(0)

        val background = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                AColor.parseColor("#FF555555"),
                AColor.parseColor("#FF202020")
            )
        ).apply {
            cornerRadius = thickness / 2f
        }

        val foreground = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                AColor.WHITE,
                tealInt,
                AColor.parseColor("#FF9B1010")
            )
        ).apply {
            cornerRadius = thickness / 2f
        }

        seekBar.progressDrawable = LayerDrawable(
            arrayOf(
                background,
                ClipDrawable(
                    foreground,
                    Gravity.START,
                    ClipDrawable.HORIZONTAL
                )
            )
        ).apply {
            setId(0, android.R.id.background)
            setId(1, android.R.id.progress)
            setLayerInset(0, 0, inset, 0, inset)
            setLayerInset(1, 0, inset, 0, inset)
        }

        seekBar.thumb = GtDiamond(thumbSize, tealInt)

        seekBar.setOnSeekBarChangeListener(
            object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(
                    bar: SeekBar?,
                    progress: Int,
                    fromUser: Boolean
                ) {
                    if (fromUser) onChange(progress)
                }

                override fun onStartTrackingTouch(bar: SeekBar?) {}
                override fun onStopTrackingTouch(bar: SeekBar?) {}
            }
        )

        return seekBar
    }

    private fun showPanel() {
        val (screenW, screenH) = screenSize()

        // Detectar orientación automáticamente.
        val portrait = screenH > screenW

        // Escala independiente para vertical y horizontal.
        val s = if (portrait) {
            minOf(
                screenW / 430f,
                screenH / 900f
            ) * 0.96f
        } else {
            minOf(
                screenW / 1882f,
                screenH / 836f
            ) * 0.96f
        }

        val panelWidth = if (portrait) {
            (430f * s).toInt()
        } else {
            (1882f * s).toInt()
        }

        val panelHeight = if (portrait) {
            (900f * s).toInt()
        } else {
            (836f * s).toInt()
        }

        val defs = listOf(
            -4 to "Edit Keymap",
            -3 to "Girar pantalla",
            R.drawable.ic_cpu to "Alto rend.",
            -1 to "Crosshair Assistant",
            R.drawable.ic_bell_off to "Bloq. notif.",
            -2 to "Limpiador de RAM",
            R.drawable.ic_gesture_off to "Bloq. gestos",
            R.drawable.ic_chart to "Info real",
            R.drawable.ic_record to "Grabar",
            -5 to "Apps flotantes"
        )

        val items = HashMap<String, View>()

        for ((icon, name) in defs) {
            items[name] = buildItem(icon, name, s)
        }

        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val maxVol = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val curVol = audio.getStreamVolume(AudioManager.STREAM_MUSIC)

        val curBright = try {
            Settings.System.getInt(
                contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                128
            )
        } catch (_: Exception) {
            128
        }

        val bright = redSeek(255, curBright, s) { value ->
            ShizukuHelper.setBrightness(value)
        }

        val vol = redSeek(maxVol, curVol, s) { value ->
            try {
                audio.setStreamVolume(
                    AudioManager.STREAM_MUSIC,
                    value,
                    0
                )
            } catch (_: Exception) {
            }
        }

        val hud = HudRed(this, s)

        // Enviar la orientación al HUD.
        val root = hud.build(
            items,
            bright,
            vol,
            portrait
        ) {
            togglePanel()
        }

        statsView = hud.gauges
        msgView = hud.msg

        val params = WindowManager.LayoutParams(
            panelWidth,
            panelHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )

        params.gravity = Gravity.CENTER

        if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        panelView = root
        windowManager.addView(root, params)
    }

    override fun onDestroy() {
        super.onDestroy()

        handler.removeCallbacks(statsRunnable)
        ShizukuHelper.stopStats()

        mira?.destroy()
        info?.destroy()
        km?.destroy()
        apps?.destroy()

        setBackBlock(false)

        rotView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        bubbleView?.let {
            try {
                windowManager.removeView(it)
            } catch (_: Exception) {
            }
        }

        if (panelVisible) {
            panelView?.let {
                try {
                    windowManager.removeView(it)
                } catch (_: Exception) {
                }
            }
        }
    }
}

class BackBlock(context: Context) : View(context) {
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        return if (event.keyCode == KeyEvent.KEYCODE_BACK) {
            true
        } else {
            super.dispatchKeyEvent(event)
        }
    }
}
