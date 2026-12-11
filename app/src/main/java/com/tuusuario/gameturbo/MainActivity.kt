
package com.tuusuario.gameturbo

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import androidx.core.view.WindowInsetsControllerCompat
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

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR

        window.statusBarColor = android.graphics.Color.rgb(5, 5, 7)
        window.navigationBarColor = android.graphics.Color.rgb(5, 5, 7)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }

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
        context.startService(
            Intent(context, OverlayService::class.java)
        )
    } catch (_: Exception) {
    }

    context.packageManager.getLaunchIntentForPackage(pkg)?.let {
        it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(it)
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
                if (selected) 10.dp else 4.dp,
                RoundedCornerShape(16.dp),
                ambientColor = Red.copy(alpha = 0.15f),
                spotColor = Red.copy(alpha = 0.20f)
            )
            .clip(RoundedCornerShape(16.dp))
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
                RoundedCornerShape(16.dp)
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
            .padding(horizontal = 10.dp, vertical = 10.dp),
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
            .height(166.dp)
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
                        .size(61.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .border(
                            1.dp,
                            Edge,
                            RoundedCornerShape(11.dp)
                        )
                )

                Spacer(Modifier.weight(1f))

                Text(
                    if (favorite) "♥" else "♡",
                    color = if (favorite) RedBright else Muted,
                    fontSize = 25.sp,
                    modifier = Modifier
                        .clickable { onFavorite() }
                        .padding(4.dp)
                )
            }

            Spacer(Modifier.height(7.dp))

            Text(
                game.name,
                color = White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.weight(1f))

            NeonButton(
                "▶  INICIAR",
                modifier = Modifier.fillMaxWidth(),
                active = true,
                onClick = onStart
            )
        }
    }
}

@Composable
private fun Header(time: String, battery: Int) {
    NeonPanel(
        Modifier
            .fillMaxWidth()
            .height(55.dp)
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "◆",
                color = Red,
                fontSize = 29.sp,
                style = TextStyle(shadow = Shadow(Red, blurRadius = 15f))
            )

            Spacer(Modifier.width(10.dp))

            Column {
                Text(
                    "GAME TURBO",
                    color = White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp
                )

                Text(
                    "BIBLIOTECA DE JUEGOS",
                    color = Muted,
                    fontSize = 8.sp,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.weight(1f))

            Text(
                time,
                color = White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.width(12.dp))

            Text(
                "▰ $battery%",
                color = RedBright,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SearchBox(
    query: String,
    onQueryChange: (String) -> Unit,
    count: Int
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF08080B))
            .border(1.dp, Edge, RoundedCornerShape(10.dp))
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("⌕", color = Red, fontSize = 22.sp)

        Spacer(Modifier.width(8.dp))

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
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = TextStyle(
                    color = White,
                    fontSize = 13.sp
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            "$count",
            color = RedBright,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FilterRow(
    tab: String,
    onTabChange: (String) -> Unit
) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        listOf("Todos", "Favoritos", "Recientes").forEach { item ->
            NeonButton(
                text = when (item) {
                    "Favoritos" -> "★  FAVORITOS"
                    "Recientes" -> "◷  RECIENTES"
                    else -> "▦  TODOS"
                },
                modifier = Modifier.weight(1f),
                active = tab == item
            ) {
                onTabChange(item)
            }
        }
    }
}

@Composable
private fun GameGrid(
    games: List<GameApp>,
    selectedPackage: String,
    favorites: Set<String>,
    onSelect: (GameApp) -> Unit,
    onFavorite: (String) -> Unit,
    onStart: (GameApp) -> Unit,
    columns: GridCells
) {
    if (games.isEmpty()) {
        Box(
            Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No hay juegos en esta sección",
                color = Muted,
                fontSize = 13.sp
            )
        }
    } else {
        LazyVerticalGrid(
            columns = columns,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(9.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(games, key = { it.packageName }) { game ->
                GameCard(
                    game = game,
                    selected = game.packageName == selectedPackage,
                    favorite = favorites.contains(game.packageName),
                    onSelect = { onSelect(game) },
                    onFavorite = { onFavorite(game.packageName) },
                    onStart = { onStart(game) }
                )
            }
        }
    }
}

@Composable
private fun SelectedGame(
    game: GameApp?,
    message: String,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onPermission: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(12.dp),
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

            Spacer(Modifier.height(12.dp))

            if (game != null) {
                val bitmap = remember(game.packageName) {
                    game.icon.toBitmap(160, 160).asImageBitmap()
                }

                Image(
                    bitmap,
                    contentDescription = game.name,
                    modifier = Modifier
                        .size(85.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(15.dp))
                        .border(2.dp, Red, RoundedCornerShape(15.dp))
                )

                Spacer(Modifier.height(9.dp))

                Text(
                    game.name,
                    color = White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(5.dp))

                Text(
                    game.packageName,
                    color = Muted,
                    fontSize = 8.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Text(
                    "Selecciona un juego",
                    color = Muted,
                    fontSize = 13.sp
                )
            }
        }

        Column {
            NeonButton(
                "▶  INICIAR JUEGO",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                active = true,
                onClick = onStart
            )

            Spacer(Modifier.height(7.dp))

            NeonButton(
                "■  DETENER GAME PLAY",
                modifier = Modifier.fillMaxWidth(),
                onClick = onStop
            )

            Spacer(Modifier.height(7.dp))

            NeonButton(
                "⚙  PERMISOS",
                modifier = Modifier.fillMaxWidth(),
                onClick = onPermission
            )

            if (message.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    message,
                    color = RedBright,
                    fontSize = 9.sp,
                    maxLines = 2
                )
            }
        }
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

    var loadingGame by remember {
        mutableStateOf<GameApp?>(null)
    }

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

    // Espera a que termine la animación antes de abrir el juego.
    LaunchedEffect(loadingGame?.packageName) {
        val game = loadingGame ?: return@LaunchedEffect

        delay(3300)

        startGame(context, game.packageName)
        loadingGame = null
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

    fun refreshGames() {
        games = GameLibrary.getInstalledGames(context)

        if (games.none { it.packageName == selectedPackage }) {
            selectedPackage = games.firstOrNull()?.packageName.orEmpty()
        }

        message = "Biblioteca actualizada."
    }

    fun launchGame(game: GameApp) {
        if (loadingGame != null) return

        selectedPackage = game.packageName

        recent = (
            listOf(game.packageName) +
                recent.filterNot { it == game.packageName }
            ).take(20)

        loadingGame = game
        message = ""
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Bg)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            Modifier
                .fillMaxSize()
                .padding(9.dp)
        ) {
            Header(time, battery)

            Spacer(Modifier.height(9.dp))

            if (isLandscape) {
                Row(
                    Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    NeonPanel(
                        Modifier
                            .width(125.dp)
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
                                    top = 9.dp,
                                    bottom = 12.dp
                                )
                            )

                            listOf(
                                "Todos",
                                "Favoritos",
                                "Recientes"
                            ).forEach { item ->
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (tab == item) {
                                                Color(0xFF42101A)
                                            } else {
                                                Color.Transparent
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            if (tab == item) Red else Color.Transparent,
                                            RoundedCornerShape(9.dp)
                                        )
                                        .clickable { tab = item }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        when (item) {
                                            "Favoritos" -> "★"
                                            "Recientes" -> "◷"
                                            else -> "▦"
                                        },
                                        color = if (tab == item) RedBright else Muted,
                                        fontSize = 18.sp
                                    )

                                    Spacer(Modifier.width(7.dp))

                                    Text(
                                        item,
                                        color = if (tab == item) White else Muted,
                                        fontSize = 11.sp
                                    )
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            NeonButton(
                                "⟳ ACTUALIZAR",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { refreshGames() }
                            )

                            Spacer(Modifier.height(8.dp))

                            Text(
                                "RED • BLACK",
                                color = Color(0xFF772631),
                                fontSize = 8.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                            )
                        }
                    }

                    NeonPanel(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "MIS JUEGOS",
                                        color = White,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Black
                                    )

                                    Text(
                                        "${filtered.size} juegos disponibles",
                                        color = Muted,
                                        fontSize = 10.sp
                                    )
                                }

                                Text(
                                    "● ONLINE",
                                    color = RedBright,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            SearchBox(
                                query,
                                { query = it },
                                filtered.size
                            )

                            Spacer(Modifier.height(8.dp))

                            GameGrid(
                                games = filtered,
                                selectedPackage = selectedPackage,
                                favorites = favorites,
                                onSelect = {
                                    selectedPackage = it.packageName
                                    message = ""
                                },
                                onFavorite = { pkg ->
                                    favorites =
                                        if (favorites.contains(pkg)) {
                                            favorites - pkg
                                        } else {
                                            favorites + pkg
                                        }
                                },
                                onStart = { launchGame(it) },
                                columns = GridCells.Adaptive(135.dp)
                            )
                        }
                    }

                    NeonPanel(
                        Modifier
                            .width(240.dp)
                            .fillMaxHeight(),
                        selected = current != null
                    ) {
                        SelectedGame(
                            game = current,
                            message = message,
                            onStart = {
                                if (current != null) launchGame(current)
                                else message = "Selecciona un juego."
                            },
                            onStop = {
                                stopGameplay(context)
                                message = "HUD detenido."
                            },
                            onPermission = {
                                openOverlaySettings(context)
                            }
                        )
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NeonPanel(
                        Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .padding(9.dp)
                        ) {
                            FilterRow(
                                tab = tab,
                                onTabChange = { tab = it }
                            )

                            Spacer(Modifier.height(8.dp))

                            SearchBox(
                                query,
                                { query = it },
                                filtered.size
                            )
                        }
                    }

                    NeonPanel(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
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
                                Text(
                                    "MIS JUEGOS",
                                    color = White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black
                                )

                                Spacer(Modifier.weight(1f))

                                Text(
                                    "${filtered.size} JUEGOS",
                                    color = RedBright,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(Modifier.width(8.dp))

                                Text(
                                    "⟳",
                                    color = RedBright,
                                    fontSize = 21.sp,
                                    modifier = Modifier.clickable {
                                        refreshGames()
                                    }
                                )
                            }

                            Spacer(Modifier.height(8.dp))

                            GameGrid(
                                games = filtered,
                                selectedPackage = selectedPackage,
                                favorites = favorites,
                                onSelect = {
                                    selectedPackage = it.packageName
                                    message = ""
                                },
                                onFavorite = { pkg ->
                                    favorites =
                                        if (favorites.contains(pkg)) {
                                            favorites - pkg
                                        } else {
                                            favorites + pkg
                                        }
                                },
                                onStart = { launchGame(it) },
                                columns = GridCells.Fixed(2)
                            )
                        }
                    }

                    NeonPanel(
                        Modifier
                            .fillMaxWidth()
                            .height(94.dp),
                        selected = current != null
                    ) {
                        Row(
                            Modifier
                                .fillMaxSize()
                                .padding(9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (current != null) {
                                val bitmap = remember(current.packageName) {
                                    current.icon.toBitmap(100, 100).asImageBitmap()
                                }

                                Image(
                                    bitmap,
                                    contentDescription = current.name,
                                    modifier = Modifier
                                        .size(57.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .border(
                                            1.5.dp,
                                            Red,
                                            RoundedCornerShape(11.dp)
                                        )
                                )

                                Spacer(Modifier.width(10.dp))

                                Column(Modifier.weight(1f)) {
                                    Text(
                                        "SELECCIONADO",
                                        color = RedBright,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        current.name,
                                        color = White,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        message,
                                        color = Muted,
                                        fontSize = 8.sp,
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Text(
                                    "Selecciona un juego",
                                    color = Muted,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(Modifier.width(8.dp))

                            Column(
                                Modifier.width(125.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                NeonButton(
                                    "▶ INICIAR",
                                    modifier = Modifier.fillMaxWidth(),
                                    active = true
                                ) {
                                    if (current != null) launchGame(current)
                                    else message = "Selecciona un juego."
                                }

                                NeonButton(
                                    "■ DETENER HUD",
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    stopGameplay(context)
                                    message = "HUD detenido."
                                }
                            }
                        }
                    }
                }
            }
        }

        if (loadingGame != null) {
            GameLoadingScreen(game = loadingGame!!)
        }
    }
}

@Composable
private fun GameLoadingScreen(game: GameApp) {
    val transition = rememberInfiniteTransition(label = "gameplay")

    val ring1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2600,
                easing = androidx.compose.animation.core.LinearEasing
            )
        ),
        label = "ring1"
    )

    val ring2 by transition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3800,
                easing = androidx.compose.animation.core.LinearEasing
            )
        ),
        label = "ring2"
    )

    val pulse by transition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val flash by transition.animateFloat(
        initialValue = -220f,
        targetValue = 220f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1500,
                easing = androidx.compose.animation.core.LinearEasing
            )
        ),
        label = "flash"
    )

    val progress = remember(game.packageName) {
        Animatable(0f)
    }

    LaunchedEffect(game.packageName) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 3000,
                easing = FastOutSlowInEasing
            )
        )
    }

    val particles = remember {
        List(35) { index ->
            Offset(
                x = ((index * 47 + 13) % 100) / 100f,
                y = ((index * 71 + 29) % 100) / 100f
            )
        }
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(Color(0xFF050507))
            .zIndex(100f),
        contentAlignment = Alignment.Center
    ) {
        val landscape = maxWidth > maxHeight
        val logoSize = if (landscape) 145.dp else 190.dp

        // Partículas animadas del fondo
        Canvas(Modifier.fillMaxSize()) {
            particles.forEachIndexed { index, point ->
                val movement =
                    (progress.value * 0.35f + index * 0.037f) % 1f

                drawCircle(
                    color = RedBright.copy(
                        alpha = 0.25f + (index % 4) * 0.12f
                    ),
                    radius = 1.5f + (index % 3),
                    center = Offset(
                        x = point.x * size.width,
                        y = ((point.y + movement) % 1f) * size.height
                    )
                )
            }
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "G A M E P L A Y",
                color = RedBright,
                fontSize = if (landscape) 13.sp else 17.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp
            )

            Spacer(Modifier.height(if (landscape) 10.dp else 30.dp))

            // Logo con dos anillos giratorios
            Box(
                Modifier.size(logoSize),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .rotate(ring1)
                        .border(
                            2.dp,
                            RedBright.copy(alpha = 0.85f),
                            RoundedCornerShape(35.dp)
                        )
                )

                Box(
                    Modifier
                        .fillMaxSize(0.82f)
                        .rotate(ring2)
                        .border(
                            2.dp,
                            Color(0xFFFF8995),
                            RoundedCornerShape(50)
                        )
                )

                Box(
                    Modifier
                        .fillMaxSize(0.58f)
                        .graphicsLayer {
                            scaleX = pulse
                            scaleY = pulse
                        }
                        .shadow(
                            22.dp,
                            RoundedCornerShape(28.dp),
                            ambientColor = Red,
                            spotColor = RedBright
                        )
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    Color(0xFFFF5265),
                                    Color(0xFF9B001B),
                                    Color(0xFF240008)
                                )
                            )
                        )
                        .border(
                            2.dp,
                            RedBright,
                            RoundedCornerShape(28.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "G",
                        color = White,
                        fontSize = if (landscape) 57.sp else 76.sp,
                        fontWeight = FontWeight.Black,
                        style = TextStyle(
                            shadow = Shadow(
                                RedBright,
                                blurRadius = 24f
                            )
                        )
                    )
                }

                // Destello que atraviesa el logo
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .offset(y = flash.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Transparent,
                                    White,
                                    RedBright,
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            Spacer(Modifier.height(if (landscape) 12.dp else 30.dp))

            Text(
                game.name.uppercase(),
                color = White,
                fontSize = if (landscape) 18.sp else 23.sp,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(9.dp))

            Text(
                "PREPARANDO TU PARTIDA",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(if (landscape) 15.dp else 28.dp))

            Row(
                Modifier.fillMaxWidth(0.78f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "LOADING",
                    color = RedBright,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.weight(1f))

                Text(
                    "${(progress.value * 100).toInt()}%",
                    color = White,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(Modifier.height(9.dp))

            // Barra de progreso dinámica
            Box(
                Modifier
                    .fillMaxWidth(0.78f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF321018))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.value)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFF9B001B),
                                    Red,
                                    Color(0xFFFF8995)
                                )
                            )
                        )
                )
            }

            Spacer(Modifier.height(15.dp))

            Text(
                "● GAMEPLAY ACTIVADO",
                color = RedBright,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
        }
    }
}
