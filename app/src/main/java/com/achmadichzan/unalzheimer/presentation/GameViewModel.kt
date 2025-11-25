package com.achmadichzan.unalzheimer.presentation

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.achmadichzan.unalzheimer.data.UserPreferencesRepository
import com.achmadichzan.unalzheimer.data.dataStore
import com.achmadichzan.unalzheimer.domain.model.MemoryCard
import com.achmadichzan.unalzheimer.domain.model.SoundType
import com.achmadichzan.unalzheimer.domain.model.TimerMode
import com.achmadichzan.unalzheimer.domain.model.VibrationMode
import com.achmadichzan.unalzheimer.presentation.state.GameState
import com.achmadichzan.unalzheimer.presentation.state.GameUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.jvm.java

class GameViewModel(private val repository: UserPreferencesRepository) : ViewModel() {

    val isDarkMode = repository.isDarkMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = false
    )

    val highScore = repository.highScore.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = 3
    )

    val isSoundOn = repository.isSoundOn.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val _cards = mutableStateListOf<MemoryCard>()
    val cards: List<MemoryCard> = _cards

    private var timerJob: Job? = null

    val maxGridSize = 5
    val maxLives = 3

    init {
        setupLevel(isNextLevel = false, isRetry = false)
    }

    fun setupLevel(isNextLevel: Boolean, isRetry: Boolean = false) {
        // Reset efek sekali pakai
        _uiState.value = _uiState.value.copy(showConfetti = false, triggerSoundEffect = null, triggerVibration = null)
        timerJob?.cancel()

        var newLevelCount = _uiState.value.currentLevelCount
        var newLives = _uiState.value.lives

        if (isNextLevel) {
            newLevelCount = (newLevelCount + 1).coerceAtMost(maxGridSize * maxGridSize)
            checkHighScore(newLevelCount)
        } else if (!isRetry) {
            newLevelCount = 3
            newLives = maxLives
        }

        _cards.clear()
        _cards.addAll(generateLevelCards(maxGridSize * maxGridSize, newLevelCount))

        val currentTimerMode = _uiState.value.timerMode
        val newGameState = if (currentTimerMode == TimerMode.OFF) GameState.READY else GameState.MEMORIZE
        val newTimeLeft = if (currentTimerMode == TimerMode.OFF) 0 else currentTimerMode.seconds

        _uiState.value = _uiState.value.copy(
            currentLevelCount = newLevelCount,
            lives = newLives,
            nextTarget = 1,
            gameState = newGameState,
            timeLeft = newTimeLeft
        )

        if (newGameState == GameState.MEMORIZE) {
            startTimer()
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeLeft > 0) {
                delay(1000L)
                _uiState.value = _uiState.value.copy(timeLeft = _uiState.value.timeLeft - 1)
            }
            if (_uiState.value.gameState == GameState.MEMORIZE) {
                val hiddenCards = _cards.map { it.copy(isVisible = false) }
                _cards.clear()
                _cards.addAll(hiddenCards)
                _uiState.value = _uiState.value.copy(gameState = GameState.PLAYING)
            }
        }
    }

    fun onCardClick(clickedCardId: Int) {
        val currentState = _uiState.value
        if (currentState.gameState == GameState.MEMORIZE ||
            currentState.gameState == GameState.LOST ||
            currentState.gameState == GameState.WON) return

        val cardIndex = _cards.indexOfFirst { it.id == clickedCardId }
        if (cardIndex == -1) return
        val clickedCard = _cards[cardIndex]

        if (clickedCard.value == 0 || clickedCard.isSolved) return

        if (clickedCard.value == currentState.nextTarget) {
            handleCorrectClick(clickedCard, cardIndex, currentState)
        } else {
            handleWrongClick(currentState)
        }
    }

    private fun handleCorrectClick(clickedCard: MemoryCard, index: Int, currentState: GameUiState) {
        val nextTarget = currentState.nextTarget
        var newGameState = currentState.gameState
        var triggerSound = SoundType.SUCCESS
        var triggerVibroDur: Long? = currentState.vibrationMode.duration
        var showConfetti = false

        if (nextTarget == 1) {
            if (currentState.timerMode == TimerMode.OFF) {
                val updatedCards = _cards.map { card ->
                    if (card.value == 1) card.copy(isSolved = true, isVisible = true)
                    else if (card.value > 1) card.copy(isVisible = false)
                    else card
                }
                _cards.clear()
                _cards.addAll(updatedCards)
                newGameState = GameState.PLAYING
            } else {
                _cards[index] = clickedCard.copy(isVisible = true, isSolved = true)
            }
        } else {
            _cards[index] = clickedCard.copy(isVisible = true, isSolved = true)
        }

        val newNextTarget = nextTarget + 1
        if (newNextTarget > currentState.currentLevelCount) {
            newGameState = GameState.WON
            triggerSound = SoundType.LEVELUP
            triggerVibroDur = 100L
            showConfetti = true
        }

        _uiState.value = currentState.copy(
            nextTarget = newNextTarget,
            gameState = newGameState,
            triggerSoundEffect = triggerSound,
            triggerVibration =
                if(currentState.vibrationMode != VibrationMode.OFF) triggerVibroDur
                else null,
            showConfetti = showConfetti
        )
    }

    private fun handleWrongClick(currentState: GameUiState) {
        val newLives = currentState.lives - 1
        var newGameState = currentState.gameState

        _uiState.value = currentState.copy(
            triggerSoundEffect = SoundType.FAIL,
            triggerVibration =
                if(currentState.vibrationMode != VibrationMode.OFF) 300L
                else null,
            lives = newLives
        )

        if (newLives <= 0) {
            val revealedCards = _cards.map {
                if (it.value != 0) it.copy(isVisible = true) else it
            }
            _cards.clear()
            _cards.addAll(revealedCards)
            newGameState = GameState.LOST
            _uiState.value = _uiState.value.copy(gameState = newGameState)
        } else {
            viewModelScope.launch {
                delay(500)
                setupLevel(isNextLevel = false, isRetry = true)
            }
        }
    }

    fun updateTimerMode(mode: TimerMode) {
        _uiState.value = _uiState.value.copy(timerMode = mode)
        setupLevel(isNextLevel = false, isRetry = true)
    }

    fun updateVibrationMode(mode: VibrationMode) {
        _uiState.value = _uiState.value.copy(vibrationMode = mode)
        if (mode != VibrationMode.OFF) {
            _uiState.value = _uiState.value.copy(triggerVibration = mode.duration)
        }
    }

    fun onSoundEffectConsumed() {
        _uiState.value = _uiState.value.copy(triggerSoundEffect = null)
    }
    fun onVibrationConsumed() {
        _uiState.value = _uiState.value.copy(triggerVibration = null)
    }
    fun onConfettiConsumed() {
        _uiState.value = _uiState.value.copy(showConfetti = false)
    }

    fun toggleTheme(isChecked: Boolean) {
        viewModelScope.launch {
            repository.saveThemePreference(isChecked)
        }
    }

    fun toggleSound(isEnabled: Boolean) {
        viewModelScope.launch { repository.saveSoundPreference(isEnabled) }
    }

    fun checkHighScore(currentLevel: Int) {
        viewModelScope.launch {
            repository.updateHighScore(currentLevel)
        }
    }
}

@Suppress("SameParameterValue")
private fun generateLevelCards(totalSlots: Int, activeCount: Int): List<MemoryCard> {
    val activeNumbers = (1..activeCount).toList()
    val emptySlots = List(totalSlots - activeCount) { 0 }
    val allValues = (activeNumbers + emptySlots).shuffled()
    return allValues.mapIndexed { index, value -> MemoryCard(id = index, value = value) }
}

class GameViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return GameViewModel(UserPreferencesRepository(context.dataStore)) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}