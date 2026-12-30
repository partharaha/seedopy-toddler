package com.tinysprout.toddlerlearn.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.LocalStorage
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.model.ProgressLog
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.util.resolveAgeCheckDestination
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TinySproutUiState(
    val settings: AppSettings = AppSettings(),
    val progress: ProgressLog = ProgressLog(),
    val landingPhase: LandingPhase = LandingPhase.INTRO,
    val activeWorld: WorldId = WorldId.HOME,
    val remainingSeconds: Int? = null,
) {
    val isWoundDown: Boolean
        get() = landingPhase == LandingPhase.HOME &&
            settings.sessionLimitMinutes > 0 &&
            remainingSeconds == 0
}

class TinySproutViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalStorage(application)
    val soundEngine = ToddlerSoundEngine(application)

    private val initialSettings = storage.loadSettings()
    private val initialProgress = storage.loadProgress()

    private val _uiState = MutableStateFlow(
        TinySproutUiState(
            settings = initialSettings,
            progress = initialProgress,
            landingPhase = LandingPhase.INTRO,
            activeWorld = WorldId.HOME,
            remainingSeconds = if (initialSettings.sessionLimitMinutes > 0) {
                initialSettings.sessionLimitMinutes * 60
            } else {
                null
            },
        ),
    )
    val uiState: StateFlow<TinySproutUiState> = _uiState.asStateFlow()

    init {
        startSessionTimer()
    }

    private fun startSessionTimer() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _uiState.value
                if (current.settings.sessionLimitMinutes > 0 &&
                    current.landingPhase == LandingPhase.HOME
                ) {
                    _uiState.update { state ->
                        val prev = state.remainingSeconds ?: (state.settings.sessionLimitMinutes * 60)
                        state.copy(remainingSeconds = (prev - 1).coerceAtLeast(0))
                    }
                }
            }
        }
    }

    fun onIntroComplete() {
        _uiState.update { it.copy(landingPhase = LandingPhase.AGE_CHECK) }
    }

    fun onSelectAgeResponse(isToddlerTwoToThree: Boolean) {
        _uiState.update {
            it.copy(landingPhase = resolveAgeCheckDestination(isToddlerTwoToThree))
        }
    }

    fun onReturnToAgeCheck() {
        _uiState.update { it.copy(landingPhase = LandingPhase.AGE_CHECK) }
    }

    fun openWorld(worldId: WorldId) {
        soundEngine.stopSpeech()
        _uiState.update { it.copy(activeWorld = worldId) }
    }

    fun goHome() {
        soundEngine.stopSpeech()
        _uiState.update { it.copy(activeWorld = WorldId.HOME) }
    }

    fun toggleMute() {
        val turningOn = !_uiState.value.settings.soundEnabled
        if (!turningOn) {
            soundEngine.stopSpeech()
        }
        val updatedSettings = _uiState.value.settings.copy(
            soundEnabled = turningOn,
            speechEnabled = turningOn,
        )
        storage.saveSettings(updatedSettings)
        _uiState.update { it.copy(settings = updatedSettings) }
    }

    fun resetTimerAndReturnHome() {
        soundEngine.stopSpeech()
        _uiState.update { state ->
            state.copy(
                activeWorld = WorldId.HOME,
                remainingSeconds = if (state.settings.sessionLimitMinutes > 0) {
                    state.settings.sessionLimitMinutes * 60
                } else {
                    null
                },
            )
        }
    }

    fun recordWorldTap(world: WorldId, wordId: String? = null) {
        updateProgress { prev ->
            val updatedTaps = prev.tapsByWorld.toMutableMap()
            updatedTaps[world] = (updatedTaps[world] ?: 0) + 1
            val updatedWords = if (wordId != null) prev.discoveredWords + wordId else prev.discoveredWords
            prev.copy(
                tapsByWorld = updatedTaps,
                discoveredWords = updatedWords,
                lastPlayedAt = System.currentTimeMillis().toString(),
            )
        }
    }

    fun recordLetterTapped(letter: String) {
        updateProgress { prev ->
            val updatedTaps = prev.tapsByWorld.toMutableMap()
            updatedTaps[WorldId.ALPHABET] = (updatedTaps[WorldId.ALPHABET] ?: 0) + 1
            prev.copy(
                tapsByWorld = updatedTaps,
                discoveredLetters = prev.discoveredLetters + letter,
                lastPlayedAt = System.currentTimeMillis().toString(),
            )
        }
    }

    fun recordCountChange(value: Int) {
        updateProgress { prev ->
            val updatedTaps = prev.tapsByWorld.toMutableMap()
            updatedTaps[WorldId.COUNTING] = (updatedTaps[WorldId.COUNTING] ?: 0) + 1
            prev.copy(
                tapsByWorld = updatedTaps,
                highestCount = maxOf(prev.highestCount, value),
                lastPlayedAt = System.currentTimeMillis().toString(),
            )
        }
    }

    fun recordPeekabooFound() {
        updateProgress { prev ->
            val updatedTaps = prev.tapsByWorld.toMutableMap()
            updatedTaps[WorldId.PEEKABOO] = (updatedTaps[WorldId.PEEKABOO] ?: 0) + 1
            prev.copy(
                tapsByWorld = updatedTaps,
                peekaboosFound = prev.peekaboosFound + 1,
                lastPlayedAt = System.currentTimeMillis().toString(),
            )
        }
    }

    fun recordMatchSolved() {
        updateProgress { prev ->
            val updatedTaps = prev.tapsByWorld.toMutableMap()
            updatedTaps[WorldId.MATCH] = (updatedTaps[WorldId.MATCH] ?: 0) + 1
            prev.copy(
                tapsByWorld = updatedTaps,
                matchesCompleted = prev.matchesCompleted + 1,
                lastPlayedAt = System.currentTimeMillis().toString(),
            )
        }
    }

    private fun updateProgress(transform: (ProgressLog) -> ProgressLog) {
        val next = transform(_uiState.value.progress)
        storage.saveProgress(next)
        _uiState.update { it.copy(progress = next) }
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }
}
