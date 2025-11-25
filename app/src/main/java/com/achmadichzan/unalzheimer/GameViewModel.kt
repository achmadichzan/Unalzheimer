package com.achmadichzan.unalzheimer

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.achmadichzan.unalzheimer.data.UserPreferencesRepository
import com.achmadichzan.unalzheimer.data.dataStore
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.jvm.java

class GameViewModel(private val repository: UserPreferencesRepository) : ViewModel() {

    val isDarkMode = repository.isDarkMode
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val highScore = repository.highScore
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 3
        )

    val isSoundOn = repository.isSoundOn.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    fun toggleTheme(isChecked: Boolean) {
        viewModelScope.launch {
            repository.saveThemePreference(isChecked)
        }
    }

    fun checkHighScore(currentLevel: Int) {
        viewModelScope.launch {
            repository.updateHighScore(currentLevel)
        }
    }

    fun toggleSound(isEnabled: Boolean) {
        viewModelScope.launch { repository.saveSoundPreference(isEnabled) }
    }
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