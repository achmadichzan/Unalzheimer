package com.achmadichzan.unalzheimer

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.achmadichzan.unalzheimer.data.SoundManager
import com.achmadichzan.unalzheimer.ui.theme.UnalzheimerTheme
import kotlinx.coroutines.delay
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.OnParticleSystemUpdateListener
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.PartySystem
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installSplashScreen()
        setContent {
            UnalzheimerTheme {
                Scaffold { innerPadding ->
                    MainGameEntry(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

private val DarkColors = darkColorScheme(
    primary = Color(0xFFBB86FC),
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6200EE),
    background = Color(0xFFF0F0F0),
    surface = Color.White,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun MainGameEntry(modifier: Modifier) {
    val context = LocalContext.current
    val viewModel: GameViewModel = viewModel(
        factory = GameViewModelFactory(context)
    )

    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val isSoundOn by viewModel.isSoundOn.collectAsState()
    val highScore by viewModel.highScore.collectAsState()

    MaterialTheme(
        colorScheme = if (isDarkMode) DarkColors else LightColors
    ) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            UnalzheimerGame(
                isDarkMode = isDarkMode,
                onToggleTheme = { viewModel.toggleTheme(it) },
                isSoundOn = isSoundOn,
                onToggleSound = { viewModel.toggleSound(it) },
                highScore = highScore,
                onLevelUp = { level -> viewModel.checkHighScore(level) }
            )
        }
    }
}

enum class GameState {
    MEMORIZE, READY, PLAYING, WON, LOST
}

enum class TimerMode(val label: String, val seconds: Int) {
    OFF("Off", 0),
    S3("3s", 3),
    S5("5s", 5),
    S10("10s", 10)
}

enum class VibrationMode(val label: String, val duration: Long) {
    OFF("Off", 0),
    SHORT("20ms", 20),
    MEDIUM("50ms", 50),
    LONG("100ms", 100)
}

data class MemoryCard(
    val id: Int,
    val value: Int,
    var isVisible: Boolean = true,
    var isSolved: Boolean = false
)

@Composable
fun UnalzheimerGame(
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    isSoundOn: Boolean,
    onToggleSound: (Boolean) -> Unit,
    highScore: Int,
    onLevelUp: (Int) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val soundManager = remember { SoundManager(context) }
    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    var showConfetti by remember { mutableStateOf(false) }
    val confettiParty = remember {
        Party(
            speed = 10f,
            maxSpeed = 30f,
            damping = 0.9f,
            spread = 360,
            colors = listOf(0xfce18a, 0xff726d, 0xf4306d, 0xb48def),
            emitter = Emitter(
                duration = 100,
                TimeUnit.MILLISECONDS
            ).max(100),
            position = Position.Relative(0.5, 0.5)
        )
    }

    val maxGridSize = 5
    var currentLevelCount by remember { mutableIntStateOf(3) }

    val maxLives = 3
    var lives by remember { mutableIntStateOf(maxLives) }

    var vibrationMode by remember { mutableStateOf(VibrationMode.SHORT) }
    var timerMode by remember { mutableStateOf(TimerMode.OFF) }

    var cards by remember { mutableStateOf(generateLevelCards(maxGridSize * maxGridSize, currentLevelCount)) }
    var nextTarget by remember { mutableIntStateOf(1) }
    var gameState by remember { mutableStateOf(GameState.READY) }

    var timeLeft by remember { mutableIntStateOf(0) }

    LaunchedEffect(gameState, timeLeft) {
        if (gameState == GameState.MEMORIZE && timeLeft > 0) {
            delay(1000L)
            timeLeft--

            if (timeLeft == 0) {
                cards = cards.map { it.copy(isVisible = false) }
                gameState = GameState.PLAYING
            }
        }
    }

    fun triggerVibro(isError: Boolean = false) {
        if (vibrationMode == VibrationMode.OFF) return
        val duration = if (isError) 200L else vibrationMode.duration
        performVibration(context, duration)
    }

    fun setupLevel(isNextLevel: Boolean, isRetry: Boolean = false) {
        showConfetti = false

        if (isNextLevel) {
            currentLevelCount = (currentLevelCount + 1)
                .coerceAtMost(maxGridSize * maxGridSize)
            // if (lives < maxLives) lives++ // Optional healing
            onLevelUp(currentLevelCount)
        } else if (!isRetry) {
            currentLevelCount = 3
            lives = maxLives
        }

        cards = generateLevelCards(maxGridSize * maxGridSize, currentLevelCount)
        nextTarget = 1

        if (timerMode == TimerMode.OFF) {
            gameState = GameState.READY
            timeLeft = 0
        } else {
            gameState = GameState.MEMORIZE
            timeLeft = timerMode.seconds
        }
    }

    fun playSound(type: String) {
        if (!isSoundOn) return

        when(type) {
            "SUCCESS" -> soundManager.playSuccess()
            "FAIL" -> soundManager.playFail()
            "LEVELUP" -> soundManager.playLevelUp()
        }
    }

    fun onCardClick(clickedCard: MemoryCard) {
        if (gameState == GameState.MEMORIZE || clickedCard.value == 0 || clickedCard.isSolved) return
        if (gameState == GameState.LOST || gameState == GameState.WON) return

        val newCards = cards.toMutableList()
        val index = newCards.indexOfFirst { it.id == clickedCard.id }

        if (clickedCard.value == nextTarget) {
            if (nextTarget == 1) {
                if (timerMode == TimerMode.OFF) {
                    gameState = GameState.PLAYING
                    cards = cards.map { card ->
                        if (card.value == 1) card.copy(isSolved = true, isVisible = true)
                        else if (card.value > 1) card.copy(isVisible = false)
                        else card
                    }
                } else {
                    newCards[index] = clickedCard.copy(isVisible = true, isSolved = true)
                    cards = newCards
                }
            } else {
                newCards[index] = clickedCard.copy(isVisible = true, isSolved = true)
                cards = newCards
            }

            playSound("SUCCESS")
            triggerVibro()
            nextTarget++

            if (nextTarget > currentLevelCount) {
                gameState = GameState.WON
                if (vibrationMode != VibrationMode.OFF) performVibration(context, 200)
                playSound("LEVELUP")
                showConfetti = true
            }
        } else {
            triggerVibro(isError = true)
            playSound("FAIL")

            lives--
            if (lives <= 0) {
                cards = cards.map { if (it.value != 0) it.copy(isVisible = true) else it }
                gameState = GameState.LOST
            } else {
                setupLevel(isNextLevel = false, isRetry = true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Level ${currentLevelCount - 2}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row {
                        repeat(3) { index ->
                            Icon(
                                imageVector =
                                    if (index < lives) Icons.Filled.Favorite
                                    else Icons.Filled.FavoriteBorder,
                                contentDescription = "Sisa Nyawa",
                                tint = Color.Red,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Text(
                        text = "Level tertinggi: ${highScore - 2}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onToggleSound(!isSoundOn) }) {
                        Icon(
                            imageVector =
                                if (isSoundOn) Icons.AutoMirrored.Filled.VolumeUp
                                else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = "Toggle Sound",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = { onToggleTheme(!isDarkMode) }) {
                        Icon(
                            imageVector =
                                if (isDarkMode) Icons.Filled.DarkMode
                                else Icons.Filled.LightMode,
                            contentDescription = "Toggle Theme",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            when (gameState) {
                GameState.MEMORIZE -> Text(
                    "Hafalkan: $timeLeft detik",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                GameState.READY -> Text(
                    "Tekan 1",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                GameState.PLAYING -> Text(
                    "Cari: $nextTarget",
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )

                GameState.WON -> Text(
                    "LEVEL UP!",
                    fontSize = 32.sp,
                    color = Color.Green,
                    fontWeight = FontWeight.Bold
                )

                GameState.LOST -> Text(
                    "GAME OVER",
                    fontSize = 32.sp,
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(maxGridSize),
                modifier = Modifier.size(320.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                userScrollEnabled = false
            ) {
                items(cards.size) { index ->
                    val card = cards[index]
                    if (card.value == 0) {
                        Box(modifier = Modifier.aspectRatio(1f))
                    } else {
                        FlippableCard(card = card, onClick = { onCardClick(card) })
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (gameState == GameState.WON) {
                Button(
                    onClick = { setupLevel(isNextLevel = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Lanjut", color = MaterialTheme.colorScheme.onBackground)
                }
            } else if (gameState == GameState.LOST) {
                Button(
                    onClick = { setupLevel(isNextLevel = false, isRetry = false) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Main Ulang", color = MaterialTheme.colorScheme.onBackground)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Mode Waktu:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TimerMode.entries.forEach { mode ->
                    val isSelected = timerMode == mode
                    OutlinedButton(
                        onClick = {
                            timerMode = mode
                            setupLevel(isNextLevel = false, isRetry = true)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor =
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else Color.Transparent,
                            contentColor =
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(mode.label, fontSize = 10.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                "Vibrasi:",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                VibrationMode.entries.forEach { mode ->
                    val isSelected = vibrationMode == mode
                    OutlinedButton(
                        onClick = {
                            vibrationMode = mode
                            if (mode != VibrationMode.OFF)
                                performVibration(context, mode.duration)
                        },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor =
                                if (isSelected) MaterialTheme.colorScheme.primary
                                else Color.Transparent,
                            contentColor =
                                if (isSelected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp)
                    ) {
                        Text(mode.label, fontSize = 10.sp)
                    }
                }
            }
        }
        if (showConfetti) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = listOf(confettiParty),
                updateListener = object : OnParticleSystemUpdateListener {
                    override fun onParticleSystemEnded(
                        system: PartySystem,
                        activeSystems: Int
                    ) {
                        if (activeSystems == 0) {
                            showConfetti = false
                        }
                    }

                }
            )
        }
    }
}

fun generateLevelCards(totalSlots: Int, activeCount: Int): List<MemoryCard> {
    val activeNumbers = (1..activeCount).toList()
    val emptySlots = List(totalSlots - activeCount) { 0 }
    val allValues = (activeNumbers + emptySlots).shuffled()
    return allValues.mapIndexed { index, value -> MemoryCard(id = index, value = value) }
}

@Composable
fun FlippableCard(card: MemoryCard, onClick: () -> Unit) {
    if (card.value == 0) {
        Box(modifier = Modifier.aspectRatio(1f))
        return
    }

    val rotation by animateFloatAsState(
        targetValue = if (card.isVisible) 0f else 180f,
        animationSpec = tween(durationMillis = 400),
        label = "rotation"
    )

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clickable(enabled = !card.isSolved) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (rotation <= 90f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (card.isSolved) Color(0xFFA5D6A7)
                        else Color(0xFF90CAF9),
                        RoundedCornerShape(4.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = card.value.toString(),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .background(Color.Gray, RoundedCornerShape(4.dp))
            )
        }
    }
}

fun performVibration(context: Context, durationMs: Long) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }

    if (vibrator.hasVibrator()) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(
                VibrationEffect.createOneShot(
                    durationMs,
                    VibrationEffect.DEFAULT_AMPLITUDE
                )
            )
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(durationMs)
        }
    }
}