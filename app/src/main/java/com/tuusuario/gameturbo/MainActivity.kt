
package com.tuusuario.gameturbo

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Red = Color(0xFFFF1834)
private val RedBright = Color(0xFFFF4055)
private val Bg = Color(0xFF050507)
private val Panel = Color(0xFF101015)
private val Panel2 = Color(0xFF191920)
private val Edge = Color(0xFF49121C)
private val White = Color(0xFFF5F5F7)
private val Muted = Color(0xFF9B9BA6)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE

        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Red,
                    background = Bg,
                    surface = Panel
                )
            ) {
                MainScreen()
            }
        }

        ShizukuHelper.requestPermission()
    }
}

fun openOverlaySettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}")
    )
    context.startActivity(intent)
}

fun startGame(context: Context, pkg: String) {
    if (!Settings.canDrawOverlays(context)) {
        openOverlaySettings(context)
        return
    }

    try {
        context.startService(Intent(context, OverlayService::class.java))
    } catch (_: Exception) {
    }

    context.packageManager.getLaunchIntentForPackage(pkg)?.let { launch ->
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
    }
}

fun stopGameplay(context: Context) {
    context.stopService(Intent(context, OverlayService::class.java))
}

fun batteryPercent(context: Context): Int {
    val intent = context.registerReceiver(
        null,
        IntentFilter(Intent.ACTION_BATTERY_CHANGED)
    )

    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) ?: 0
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100

    return if (scale > 0) level * 100 / scale else 0
}

fun nowText(): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
}

@Composable
private fun NeonPanel(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier
            .shadow(
                if (selected) 12.dp else 5.dp,
                RoundedCornerShape(17.dp),
                ambientColor = Red.copy(alpha = 0.18f),
                spotColor = Red.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(17.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF1B151A),
                        Panel,
                        Bg
                    )
                )
            )
            .border(
                if (selected) 1.8.dp else 1.dp,
                if (selected) RedBright else Edge,
                RoundedCornerShape(17.dp)
            ),
        content = content
    )
}

@Composable
private fun NeonButton(
    text: String,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (active) {
                    Brush.horizontalGradient(
                        listOf(Color(0xFFB50020), Red)
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(Panel2, Bg)
                    )
                }
            )
            .border(
                1.dp,
                if (active) RedBright else Edge,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            color = White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun GameCard(
    game: GameApp,
    selected: Boolean,
    favorite: Boolean,
    onSelect: () -> Unit,
    onFavorite: () -> Unit,
    onStart: () -> Unit
) {
    val bitmap = remember(game.packageName) {
        game.icon.toBitmap(128, 128).asImageBitmap()
    }

    NeonPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable { onSelect() },
        selected = selected
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(9.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    bitmap,
                    contentDescription = game.name,
                    modifier = Modifier
                        .size(65.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(
                            1.dp,
                            Color(0xFF63303A),
                            RoundedCornerShape(12.dp)
                        )
                )

                Spacer(Modifier.weight(1f))

                Text(
                    if (favorite) "♥" else "♡",
                    color = if (favorite) RedBright else Muted,
                    fontSize = 25.sp,
                    modifier = Modifier
                        .clickable { onFavorite() }
                        .padding(5.dp)
                )
            }

            Spacer(Modifier.height(8.dp))

            Text(
                game.name,
                color = White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            NeonButton(
                text = "▶  INICIAR",
                modifier = Modifier.fillMaxWidth(),
                active = true,
                onClick = onStart
            )
        }
    }
}

@Composable
private fun NavItem(
    icon: String,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (active) Color(0xFF42101A) else Color.Transparent
            )
            .border(
                1.dp,
                if (active) Red else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            icon,
            color = if (active) RedBright else Muted,
            fontSize = 19.sp
        )

        Spacer(Modifier.width(9.dp))

        Text(
            label,
            color = if (active) White else Muted,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1
        )
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current

    var games by remember {
        mutableStateOf(GameLibrary.getInstalledGames(context))
    }

    var selectedPackage by remember {
        mutableStateOf(games.firstOrNull()?.packageName.orEmpty())
    }

    var favorites by remember { mutableStateOf(setOf<String>()) }
    var recent by remember { mutableStateOf(listOf<String>()) }

    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Todos") }
    var message by remember { mutableStateOf("") }
    var time by remember { mutableStateOf(nowText()) }

    val battery by produceState(initialValue = batteryPercent(context)) {
        while (true) {
            value = batteryPercent(context)
            delay(30000)
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            time = nowText()
            delay(20000)
        }
    }

    val current = games.firstOrNull {
        it.packageName == selectedPackage
    }

    val filtered = games.filter { game ->
        val matchesName = game.name.contains(query, ignoreCase = true)

        val matchesTab = when (tab) {
            "Favoritos" -> favorites.contains(game.packageName)
            "Recientes" -> recent.contains(game.packageName)
            else -> true
        }

        matchesName && matchesTab
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF10070A),
                        Bg,
                        Color(0xFF090609)
                    )
                )
            )
            .padding(10.dp)
    ) {
        Column(Modifier.fillMaxSize()) {

            // ENCABEZADO
            NeonPanel(
                Modifier
                    .fillMaxWidth()
                    .height(58.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "◆",
                        color = Red,
                        fontSize = 32.sp,
                        style = TextStyle(
                            shadow = Shadow(Red, blurRadius = 16f)
                        )
                    )

                    Spacer(Modifier.width(12.dp))

                    Column {
                        Text(
                            "GAME TURBO",
                            color = White,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp,
                            style = TextStyle(
                                shadow = Shadow(Red, blurRadius = 12f)
                            )
                        )

                        Text(
                            "BIBLIOTECA DE JUEGOS",
                            color = Muted,
                            fontSize = 9.sp,
                            letterSpacing = 3.sp
                        )
                    }

                    Spacer(Modifier.weight(1f))

                    Text(
                        time,
                        color = White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.width(14.dp))

                    Text(
                        "▰ $battery%",
                        color = RedBright,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(9.dp))

            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // NAVEGACIÓN IZQUIERDA
                NeonPanel(
                    Modifier
                        .width(145.dp)
                        .fillMaxHeight()
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(9.dp)
                    ) {
                        Text(
                            "GAMING",
                            color = Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            modifier = Modifier.padding(
                                start = 7.dp,
                                top = 10.dp,
                                bottom = 13.dp
                            )
                        )

                        NavItem(
                            "▦",
                            "Todos",
                            tab == "Todos"
                        ) {
                            tab = "Todos"
                        }

                        NavItem(
                            "★",
                            "Favoritos",
                            tab == "Favoritos"
                        ) {
                            tab = "Favoritos"
                        }

                        NavItem(
                            "◷",
                            "Recientes",
                            tab == "Recientes"
                        ) {
                            tab = "Recientes"
                        }

                        Spacer(Modifier.weight(1f))

                        NeonButton(
                            "⟳  ACTUALIZAR",
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            games = GameLibrary.getInstalledGames(context)

                            if (games.none {
                                it.packageName == selectedPackage
                            }) {
                                selectedPackage =
                                    games.firstOrNull()?.packageName.orEmpty()
                            }

                            message = "Biblioteca actualizada."
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "RED • BLACK • GAMING",
                            color = Color(0xFF7E2935),
                            fontSize = 8.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // BIBLIOTECA CENTRAL
                NeonPanel(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "MIS JUEGOS",
                                    color = White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )

                                Text(
                                    "${filtered.size} juegos disponibles",
                                    color = Muted,
                                    fontSize = 11.sp
                                )
                            }

                            Text(
                                "● ONLINE",
                                color = RedBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(10.dp))

                        // BUSCADOR
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF08080B))
                                .border(
                                    1.dp,
                                    Edge,
                                    RoundedCornerShape(10.dp)
                                )
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "⌕",
                                color = Red,
                                fontSize = 23.sp
                            )

                            Spacer(Modifier.width(9.dp))

                            Box(Modifier.weight(1f)) {
                                if (query.isEmpty()) {
                                    Text(
                                        "Buscar juego...",
                                        color = Muted,
                                        fontSize = 12.sp
                                    )
                                }

                                BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = White,
                                        fontSize = 13.sp
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            Text(
                                "${filtered.size}",
                                color = RedBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(Modifier.height(11.dp))

                        // TARJETAS DE JUEGOS
                        if (filtered.isEmpty()) {
                            Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "🎮",
                                        fontSize = 42.sp
                                    )

                                    Spacer(Modifier.height(8.dp))

                                    Text(
                                        if (games.isEmpty()) {
                                            "No se encontraron juegos instalados"
                                        } else {
                                            "No hay juegos en esta sección"
                                        },
                                        color = Muted,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 145.dp),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                verticalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                items(
                                    filtered,
                                    key = { it.packageName }
                                ) { game ->
                                    GameCard(
                                        game = game,
                                        selected = game.packageName == selectedPackage,
                                        favorite = favorites.contains(game.packageName),
                                        onSelect = {
                                            selectedPackage = game.packageName
                                            message = ""
                                        },
                                        onFavorite = {
                                            favorites =
                                                if (favorites.contains(game.packageName)) {
                                                    favorites - game.packageName
                                                } else {
                                                    favorites + game.packageName
                                                }
                                        },
                                        onStart = {
                                            selectedPackage = game.packageName

                                            recent =
                                                (listOf(game.packageName) +
                                                    recent.filterNot {
                                                        it == game.packageName
                                                    }).take(20)

                                            startGame(context, game.packageName)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                // PANEL DEL JUEGO SELECCIONADO
                NeonPanel(
                    Modifier
                        .width(255.dp)
                        .fillMaxHeight(),
                    selected = current != null
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(13.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                "JUEGO SELECCIONADO",
                                color = RedBright,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )

                            Spacer(Modifier.height(15.dp))

                            if (current != null) {
                                val bitmap = remember(current.packageName) {
                                    current.icon.toBitmap(180, 180).asImageBitmap()
                                }

                                Image(
                                    bitmap,
                                    contentDescription = current.name,
                                    modifier = Modifier
                                        .size(105.dp)
                                        .align(Alignment.CenterHorizontally)
                                        .clip(RoundedCornerShape(18.dp))
                                        .border(
                                            2.dp,
                                            Red,
                                            RoundedCornerShape(18.dp)
                                        )
                                )

                                Spacer(Modifier.height(13.dp))

                                Text(
                                    current.name,
                                    color = White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        shadow = Shadow(Red, blurRadius = 10f)
                                    )
                                )

                                Spacer(Modifier.height(7.dp))

                                Text(
                                    current.packageName,
                                    color = Muted,
                                    fontSize = 9.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth(),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else {
                                Text(
                                    "Selecciona un juego",
                                    color = Muted,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        Column {
                            NeonButton(
                                "▶  INICIAR JUEGO",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                active = true
                            ) {
                                if (current != null) {
                                    recent =
                                        (listOf(current.packageName) +
                                            recent.filterNot {
                                                it == current.packageName
                                            }).take(20)

                                    startGame(context, current.packageName)
                                } else {
                                    message = "Selecciona un juego primero."
                                }
                            }

                            Spacer(Modifier.height(9.dp))

                            NeonButton(
                                "■  DETENER GAME PLAY",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                stopGameplay(context)
                                message = "HUD detenido."
                            }

                            Spacer(Modifier.height(9.dp))

                            NeonButton(
                                "⚙  PERMISO DE VENTANA",
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                openOverlaySettings(context)
                            }

                            if (message.isNotBlank()) {
                                Spacer(Modifier.height(9.dp))

                                Text(
                                    message,
                                    color = RedBright,
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Text(
                            "GAME TURBO • PERFORMANCE",
                            color = Color(0xFF772631),
                            fontSize = 8.sp,
                            letterSpacing = 1.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}
