
package com.tuusuario.gameturbo

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku
import java.io.BufferedReader
import java.io.InputStreamReader

object ShizukuHelper {

    // ---- Datos en vivo para el medidor ----
    @Volatile var fps: String = "--"
    @Volatile var cpu: String = "--"
    @Volatile private var running = false
    @Volatile private var generation = 0
    private var layerName: String? = null
    private var lastFind = 0L
    private var lastTotal = 0L
    private var lastIdle = 0L

    fun isReady(): Boolean {
        return try {
            Shizuku.pingBinder() &&
                Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    fun requestPermission() {
        if (Shizuku.isPreV11()) return
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(1001)
        }
    }

    fun runCommand(command: String): String {
        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )
            method.isAccessible = true

            val process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as Process

            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText()
            process.waitFor()
            output
        } catch (e: Exception) {
            "Error: ${e.message}"
        }
    }

    fun freeRam() {
        runCommand("am kill-all")
    }

    private fun brief(out: String): String =
        out.trim().lines().firstOrNull { it.isNotBlank() }?.take(70) ?: "Listo"

    fun highPerformance(enable: Boolean): String {
        val governor = if (enable) "performance" else "schedutil"
        val a = runCommand("cmd power set-fixed-performance-mode-enabled $enable")

        runCommand("settings put global low_power 0")
        runCommand(
            "for cpu in /sys/devices/system/cpu/cpu*/cpufreq/scaling_governor; " +
                "do echo $governor > \$cpu; done"
        )

        return if (a.isBlank()) {
            if (enable) "modo rendimiento activado" else "modo rendimiento desactivado"
        } else {
            brief(a)
        }
    }

    fun blockCalls(enable: Boolean) {
        runCommand("cmd notification set_dnd ${if (enable) "alarms" else "off"}")
    }

    fun blockNotifications(enable: Boolean): String {
        return brief(
            runCommand("cmd notification set_dnd ${if (enable) "alarms" else "off"}")
        )
    }

    // Cierra apps de terceros menos el juego, teclado, launcher, esta app y Shizuku
    fun cleanRam(): String {
        val keep = mutableSetOf(
            "com.tuusuario.gameturbo",
            "moe.shizuku.privileged.api"
        )

        keep.addAll(knownGames)
        foregroundPackage()?.let { keep.add(it) }

        val ime = runCommand("settings get secure default_input_method")
            .trim()
            .substringBefore("/")

        if (ime.isNotEmpty() && ime != "null") keep.add(ime)

        val home = runCommand(
            "cmd package resolve-activity --brief " +
                "-a android.intent.action.MAIN " +
                "-c android.intent.category.HOME"
        ).trim().lines().lastOrNull()?.trim()?.substringBefore("/") ?: ""

        if (home.isNotEmpty()) keep.add(home)

        val pkgs = runCommand("pm list packages -3")
            .lines()
            .map { it.trim().removePrefix("package:") }
            .filter { it.isNotEmpty() && it !in keep }

        if (pkgs.isNotEmpty()) {
            runCommand(pkgs.joinToString("; ") { "am force-stop $it" })
        }

        runCommand("am kill-all")
        runCommand("pm trim-caches 999G")

        return "${pkgs.size} apps cerradas"
    }

    // Bloquea el gesto de regresar de los bordes
    private var gBlocked = false
    private var prevL = ""
    private var prevR = ""

    private fun restoreKey(key: String, prev: String) {
        if (prev.isEmpty() || prev == "null") {
            runCommand("settings delete secure $key")
        } else {
            runCommand("settings put secure $key $prev")
        }
    }

    fun blockGestures(enable: Boolean): String {
        val kL = "back_gesture_inset_scale_left"
        val kR = "back_gesture_inset_scale_right"

        if (enable) {
            if (!gBlocked) {
                prevL = runCommand("settings get secure $kL").trim()
                prevR = runCommand("settings get secure $kR").trim()
                gBlocked = true
            }

            runCommand("settings put secure $kL 0; settings put secure $kR 0")
            val now = runCommand("settings get secure $kL").trim()

            return "sensibilidad de bordes en $now"
        }

        restoreKey(kL, prevL)
        restoreKey(kR, prevR)
        gBlocked = false

        return "sensibilidad de bordes restaurada"
    }

    // ---- Grabación de pantalla ----

    fun isRecording(): Boolean {
        val out = runCommand("pidof screenrecord 2>/dev/null").trim()
        return Regex("""\b\d+\b""").containsMatchIn(out)
    }

    // Guarda segmentos de hasta 3 minutos en Películas/GameTurbo.
    // Solo inicia cuando recibe enable = true.
    fun recordScreen(enable: Boolean): String {
        val flag = "/data/local/tmp/gt_rec"
        val folder = "/sdcard/Movies/GameTurbo"
        val log = "$folder/record.log"
        val shellDollar = '$'

        if (!isReady()) {
            return "Shizuku no está conectado o autorizado"
        }

        if (enable) {
            if (isRecording()) {
                return "Ya hay una grabación activa"
            }

            val check = runCommand("command -v screenrecord 2>&1").trim()

            if (check.isEmpty() || check.startsWith("Error:")) {
                return "No se encontró screenrecord: $check"
            }

            runCommand(
                "mkdir -p $folder; " +
                    "rm -f $flag; " +
                    "touch $flag; " +
                    "echo '' > $log"
            )

            // El símbolo $ de las variables del shell se inserta
            // mediante shellDollar para evitar errores de Kotlin.
            val script = """
                while [ -f "$flag" ]; do
                    screenrecord --bit-rate 8000000 --time-limit 180 \
                        "$folder/rec_${shellDollar}(date +%Y%m%d_%H%M%S).mp4" \
                        >> "$log" 2>&1
                    result=${shellDollar}?
                    if [ ${shellDollar}result -ne 0 ]; then
                        echo Error:${shellDollar}result >> "$log"
                        break
                    fi
                    sleep 1
                done
            """.trimIndent()

            runCommand(
                "nohup sh -c '$script' " +
                    "</dev/null >/dev/null 2>&1 &"
            )

            Thread.sleep(2500)

            if (isRecording()) {
                return "Grabando correctamente (segmentos de 3 minutos)"
            }

            val error = runCommand("tail -n 8 $log 2>&1").trim()
            runCommand("rm -f $flag")

            return if (error.isNotEmpty()) {
                "Error al grabar: $error"
            } else {
                "No se pudo iniciar. Revisa los permisos de grabación."
            }
        }

        runCommand(
            "rm -f $flag; " +
                "pkill -2 screenrecord 2>/dev/null; " +
                "sleep 2"
        )

        return "Grabación detenida"
    }

    // ---- Toques simulados para Edit Keymap ----
    private val exec = java.util.concurrent.Executors.newSingleThreadExecutor()

    @Volatile private var motionOk = true

    fun touchDown(x: Int, y: Int) {
        exec.execute {
            if (motionOk) {
                val r = runCommand("input motionevent DOWN $x $y")
                if (r.isNotBlank()) motionOk = false
            }
        }
    }

    fun touchUp(x: Int, y: Int) {
        exec.execute {
            if (motionOk) {
                runCommand("input motionevent UP $x $y")
            } else {
                runCommand("input tap $x $y")
            }
        }
    }

    // ---- Toque multitáctil ----
    private var tDev = ""
    private var tMaxX = 0
    private var tMaxY = 0
    private var tSlot = 9
    private var tMajor = false
    private var tPress = false
    private var tReady = false
    private var tTried = false
    private var tid = 2000

    private fun initTouch() {
        if (tTried) return
        tTried = true

        var dev = ""
        var maxX = 0
        var maxY = 0
        var slot = 9
        var major = false
        var press = false
        var direct = false
        var hasX = false

        fun commit() {
            if (hasX && direct && dev.isNotEmpty() && !tReady) {
                tDev = dev
                tMaxX = maxX
                tMaxY = maxY
                tSlot = slot
                tMajor = major
                tPress = press
                tReady = true
            }
        }

        val axis = Regex(
            """^(?:ABS \(0003\):\s*)?([0-9a-fA-F]{4})\s*:\s*value.*?max (\d+)"""
        )

        for (raw in runCommand("getevent -p").lines()) {
            val l = raw.trim()

            if (l.startsWith("add device")) {
                commit()
                dev = l.substringAfter(": ").trim()
                maxX = 0
                maxY = 0
                slot = 9
                major = false
                press = false
                direct = false
                hasX = false
            } else if (l.contains("INPUT_PROP_DIRECT")) {
                direct = true
            } else {
                val m = axis.find(l)

                if (m != null) {
                    val mx = m.groupValues[2].toIntOrNull() ?: 0

                    when (m.groupValues[1].lowercase()) {
                        "0035" -> {
                            hasX = true
                            maxX = mx
                        }
                        "0036" -> maxY = mx
                        "002f" -> slot = mx
                        "0030" -> major = true
                        "003a" -> press = true
                    }
                }
            }
        }

        commit()
    }

    private fun ev(sb: StringBuilder, type: Int, code: Int, value: Int) {
        for (i in 0 until 16) sb.append("\\000")

        sb.append("\\").append(String.format("%03o", type and 0xFF))
        sb.append("\\").append(String.format("%03o", (type shr 8) and 0xFF))
        sb.append("\\").append(String.format("%03o", code and 0xFF))
        sb.append("\\").append(String.format("%03o", (code shr 8) and 0xFF))

        for (i in 0 until 4) {
            sb.append("\\").append(
                String.format("%03o", (value shr (8 * i)) and 0xFF)
            )
        }
    }

    fun rawTap(
        sx: Int,
        sy: Int,
        ms: Int,
        w: Int,
        h: Int,
        rot: Int
    ): Boolean {
        initTouch()
        if (!tReady) return false

        val land = rot == 1 || rot == 3
        val wn = if (land) h else w
        val hn = if (land) w else h

        val nx: Int
        val ny: Int

        when (rot) {
            1 -> {
                nx = wn - 1 - sy
                ny = sx
            }
            2 -> {
                nx = wn - 1 - sx
                ny = hn - 1 - sy
            }
            3 -> {
                nx = sy
                ny = hn - 1 - sx
            }
            else -> {
                nx = sx
                ny = sy
            }
        }

        val rx = (nx.toLong() * (tMaxX + 1) / wn)
            .toInt().coerceIn(0, tMaxX)

        val ry = (ny.toLong() * (tMaxY + 1) / hn)
            .toInt().coerceIn(0, tMaxY)

        val slot = minOf(tSlot, 9)
        tid = if (tid > 60000) 2000 else tid + 1

        val down = StringBuilder()
        ev(down, 3, 47, slot)
        ev(down, 3, 57, tid)
        ev(down, 3, 53, rx)
        ev(down, 3, 54, ry)
        if (tMajor) ev(down, 3, 48, 6)
        if (tPress) ev(down, 3, 58, 60)
        ev(down, 0, 0, 0)

        val up = StringBuilder()
        ev(up, 3, 47, slot)
        ev(up, 3, 57, -1)
        ev(up, 0, 0, 0)

        val sec = String.format(java.util.Locale.US, "%.3f", ms / 1000.0)

        val out = runCommand(
            "( printf '$down' > $tDev; sleep $sec; printf '$up' > $tDev ) 2>&1"
        )

        if (out.isNotBlank()) {
            tReady = false
            return false
        }

        return true
    }

    fun rawRelease() {
        if (!tReady) return

        val up = StringBuilder()
        ev(up, 3, 47, minOf(tSlot, 9))
        ev(up, 3, 57, -1)
        ev(up, 0, 0, 0)

        runCommand("( printf '$up' > $tDev ) 2>&1")
    }

    private val lock = Any()
    private var pendingBright = -1
    private var brightBusy = false

    fun setBrightness(v: Int) {
        synchronized(lock) {
            pendingBright = v
            if (brightBusy) return
            brightBusy = true
        }

        Thread {
            while (true) {
                val b = synchronized(lock) {
                    val x = pendingBright
                    if (x < 0) brightBusy = false else pendingBright = -1
                    x
                }

                if (b < 0) return@Thread

                runCommand(
                    "settings put system screen_brightness_mode 0; " +
                        "settings put system screen_brightness $b"
                )
            }
        }.start()
    }

    fun rotateScreen(enable: Boolean, rotation: Int) {
        if (enable) {
            runCommand(
                "cmd window user-rotation lock $rotation || " +
                    "wm set-user-rotation lock $rotation"
            )
        } else {
            runCommand(
                "cmd window user-rotation free || " +
                    "wm set-user-rotation free"
            )
        }
    }

    fun toggleVibration(enable: Boolean) {
        val mode = if (enable) 0 else 2

        runCommand("settings put system vibrate_when_ringing $mode")
        runCommand("settings put system haptic_feedback_enabled ${if (enable) 0 else 1}")
    }

    // ---- Medición de CPU y FPS ----
    private val knownGames = listOf(
        "com.dts.freefiremax",
        "com.dts.freefireth"
    )

    private var users = 0

    fun startStats() {
        users++
        if (running) return

        running = true
        val gen = ++generation

        lastTotal = 0L
        lastIdle = 0L
        layerName = null
        lastFind = 0L
        cpu = "--"
        fps = "--"

        Thread {
            while (running && gen == generation) {
                if (isReady()) {
                    try {
                        cpu = readCpu()
                    } catch (e: Exception) {
                        cpu = "--"
                    }

                    try {
                        maybeFindLayer()
                    } catch (e: Exception) {
                    }

                    try {
                        fps = readFps()
                    } catch (e: Exception) {
                        fps = "--"
                    }
                } else {
                    cpu = "--"
                    fps = "--"
                }

                Thread.sleep(1000)
            }
        }.start()
    }

    fun stopStats() {
        if (users > 0) users--
        if (users == 0) running = false
    }

    private fun readCpu(): String {
        val line = runCommand("head -n1 /proc/stat").trim()
        val p = line.split(Regex("\\s+"))

        if (p.size < 8 || p[0] != "cpu") return "--"

        val v = p.drop(1).mapNotNull { it.toLongOrNull() }
        if (v.size < 7) return "--"

        val idle = v[3] + v[4]
        val total = v.take(8).sum()
        val dTotal = total - lastTotal
        val dIdle = idle - lastIdle

        val result = if (lastTotal > 0L && dTotal > 0L && dIdle >= 0L) {
            (
                100.0 * (dTotal - dIdle).coerceAtLeast(0L).toDouble() /
                    dTotal.toDouble()
                ).toInt().coerceIn(0, 100).toString()
        } else {
            "--"
        }

        lastTotal = total
        lastIdle = idle

        return result
    }

    private fun parseTimes(lines: List<String>): List<Long> {
        return lines.mapNotNull { line ->
            val c = line.trim().split(Regex("\\s+"))
            if (c.size >= 3) c[1].toLongOrNull() else null
        }.filter { it > 0L && it < Long.MAX_VALUE }
    }

    private fun latencyTimes(layer: String): List<Long> {
        val out = runCommand("dumpsys SurfaceFlinger --latency '$layer'")
        return parseTimes(out.trim().split("\n").drop(1))
    }

    private fun foregroundPackage(): String? {
        val out = runCommand(
            "dumpsys activity activities | " +
                "grep -E 'mResumedActivity|topResumedActivity' | head -n 3"
        )

        return Regex("""u\d+ ([A-Za-z0-9_.]+)/""")
            .find(out)?.groupValues?.get(1)
    }

    private fun fpsOf(times: List<Long>): Int? {
        val ordered = times.asSequence()
            .filter { it > 0L }
            .distinct()
            .sorted()
            .toList()

        if (ordered.size < 2) return null

        val newest = ordered.last()
        val window = ordered.filter { it > newest - 1_000_000_000L }

        if (window.size < 2) return null

        val span = window.last() - window.first()
        if (span <= 0L) return null

        return (
            ((window.size - 1) * 1_000_000_000.0) / span
            ).toInt().coerceIn(1, 240)
    }

    private fun findBestLayer(): String? {
        val all = runCommand("dumpsys SurfaceFlinger --list")
            .split("\n")
            .map { it.trim() }
            .filter {
                it.isNotEmpty() &&
                    !it.contains("'") &&
                    !it.startsWith("Background for") &&
                    !it.startsWith("Bounds for")
            }

        var cands = all.filter { layer ->
            knownGames.any { layer.contains(it) }
        }

        if (cands.isEmpty()) {
            val pkg = foregroundPackage() ?: return null
            cands = all.filter { it.contains(pkg) }
        }

        if (cands.isEmpty()) return null

        val cmd = cands.joinToString("; ") {
            "echo '@@" + it + "'; dumpsys SurfaceFlinger --latency '" + it + "'"
        }

        val data = runCommand(cmd)
            .split("@@")
            .drop(1)
            .mapNotNull { block ->
                val lines = block.split("\n")
                val times = parseTimes(lines.drop(2))

                if (times.size >= 5) {
                    lines[0].trim() to times
                } else {
                    null
                }
            }

        if (data.isEmpty()) return null

        val newestAll = data.maxOf { it.second.maxOrNull() ?: 0L }
        var best: String? = null
        var bestFps = -1

        for ((name, times) in data) {
            val newest = times.maxOrNull() ?: continue
            if (newest < newestAll - 2_000_000_000L) continue

            val f = fpsOf(times) ?: continue

            if (f > bestFps) {
                bestFps = f
                best = name
            }
        }

        return best
    }

    private fun maybeFindLayer() {
        val now = System.currentTimeMillis()

        val due = if (layerName == null) {
            now - lastFind > 2000L
        } else {
            now - lastFind > 15000L
        }

        if (due) {
            lastFind = now
            findBestLayer()?.let { layerName = it }
        }
    }

    private fun readFps(): String {
        val name = layerName ?: return "--"
        val f = fpsOf(latencyTimes(name))

        if (f == null) {
            layerName = null
            lastFind = 0L
            return "--"
        }

        return f.toString()
    }
}
