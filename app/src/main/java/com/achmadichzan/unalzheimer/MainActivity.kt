package com.achmadichzan.unalzheimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.achmadichzan.unalzheimer.presentation.GameViewModel
import com.achmadichzan.unalzheimer.presentation.GameViewModelFactory
import com.achmadichzan.unalzheimer.presentation.screen.UnalzheimerGame
import com.achmadichzan.unalzheimer.presentation.ui.theme.DarkColors
import com.achmadichzan.unalzheimer.presentation.ui.theme.LightColors
import com.achmadichzan.unalzheimer.presentation.ui.theme.UnalzheimerTheme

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
                viewModel = viewModel,
                isDarkMode = isDarkMode,
                onToggleTheme = { viewModel.toggleTheme(it) },
                isSoundOn = isSoundOn,
                onToggleSound = { viewModel.toggleSound(it) },
                highScore = highScore,
            )
        }
    }
}