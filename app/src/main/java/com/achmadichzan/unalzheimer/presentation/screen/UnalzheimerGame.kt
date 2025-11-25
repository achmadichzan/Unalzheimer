package com.achmadichzan.unalzheimer.presentation.screen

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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.achmadichzan.unalzheimer.data.SoundManager
import com.achmadichzan.unalzheimer.data.VibrationManager
import com.achmadichzan.unalzheimer.domain.model.SoundType
import com.achmadichzan.unalzheimer.domain.model.TimerMode
import com.achmadichzan.unalzheimer.domain.model.VibrationMode
import com.achmadichzan.unalzheimer.presentation.GameViewModel
import com.achmadichzan.unalzheimer.presentation.components.FlippableCard
import com.achmadichzan.unalzheimer.presentation.state.GameState
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.compose.OnParticleSystemUpdateListener
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.PartySystem
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

@Composable
fun UnalzheimerGame(
    viewModel: GameViewModel,
    isDarkMode: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    isSoundOn: Boolean,
    onToggleSound: (Boolean) -> Unit,
    highScore: Int,
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    val uiState by viewModel.uiState.collectAsState()

    val cards = viewModel.cards

    val vibrationManager = remember { VibrationManager(context) }

    val soundManager = remember { SoundManager(context) }
    DisposableEffect(Unit) {
        onDispose {
            soundManager.release()
        }
    }

    fun playSound(type: SoundType) {
        if (!isSoundOn) return

        when(type) {
            SoundType.SUCCESS -> soundManager.playSuccess()
            SoundType.FAIL -> soundManager.playFail()
            SoundType.LEVELUP -> soundManager.playLevelUp()
        }
    }

    LaunchedEffect(uiState.triggerSoundEffect) {
        uiState.triggerSoundEffect?.let { soundType ->
            playSound(soundType)
            viewModel.onSoundEffectConsumed()
        }
    }

    LaunchedEffect(uiState.triggerVibration) {
        uiState.triggerVibration?.let { duration ->
            vibrationManager.performVibration(duration)
            viewModel.onVibrationConsumed()
        }
    }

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
                        "Level ${uiState.currentLevelCount - 2}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row {
                        repeat(viewModel.maxLives) { index ->
                            Icon(
                                imageVector =
                                    if (index < uiState.lives) Icons.Filled.Favorite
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

            when (uiState.gameState) {
                GameState.MEMORIZE -> Text(
                    "Hafalkan dalam ${uiState.timeLeft} detik",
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
                    "Cari: ${uiState.nextTarget}",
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
                columns = GridCells.Fixed(viewModel.maxGridSize),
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
                        FlippableCard(
                            card = card,
                            onClick = { viewModel.onCardClick(card.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (uiState.gameState == GameState.WON) {
                Button(
                    onClick = { viewModel.setupLevel(isNextLevel = true) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Lanjut", color = MaterialTheme.colorScheme.onBackground)
                }
            } else if (uiState.gameState == GameState.LOST) {
                Button(
                    onClick = { viewModel.setupLevel(isNextLevel = false, isRetry = false) },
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
                    val isSelected = uiState.timerMode == mode
                    OutlinedButton(
                        onClick = { viewModel.updateTimerMode(mode) },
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
                    val isSelected = uiState.vibrationMode == mode
                    OutlinedButton(
                        onClick = { viewModel.updateVibrationMode(mode) },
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
        if (uiState.showConfetti) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = listOf(confettiParty),
                updateListener = object : OnParticleSystemUpdateListener {
                    override fun onParticleSystemEnded(
                        system: PartySystem,
                        activeSystems: Int
                    ) {
                        if (activeSystems == 0) {
                            viewModel.onConfettiConsumed()
                        }
                    }

                }
            )
        }
    }
}