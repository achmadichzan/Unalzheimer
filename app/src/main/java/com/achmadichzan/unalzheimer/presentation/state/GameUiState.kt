package com.achmadichzan.unalzheimer.presentation.state

import com.achmadichzan.unalzheimer.domain.model.SoundType
import com.achmadichzan.unalzheimer.domain.model.TimerMode
import com.achmadichzan.unalzheimer.domain.model.VibrationMode

data class GameUiState(
    val gameState: GameState = GameState.READY,
    val currentLevelCount: Int = 3,
    val lives: Int = 3,
    val nextTarget: Int = 1,
    val timeLeft: Int = 0,
    val timerMode: TimerMode = TimerMode.OFF,
    val vibrationMode: VibrationMode = VibrationMode.SHORT,
    val showConfetti: Boolean = false,
    val triggerSoundEffect: SoundType? = null,
    val triggerVibration: Long? = null
)