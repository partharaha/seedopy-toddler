package com.tinysprout.toddlerlearn.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.CURRENT_CONSENT_VERSION
import com.tinysprout.toddlerlearn.data.ConsentEmailClient
import com.tinysprout.toddlerlearn.data.ConsentEmailStatus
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
    val isWoundDown: Boolean = false,
    val introPlayId: Int = 0,
    val isSubmittingConsent: Boolean = false,
    val consentError: String? = null,
)

class TinySproutViewModel(application: Application) : AndroidViewModel(application) {
    private val storage = LocalStorage(application)
    val soundEngine = ToddlerSoundEngine(application)

    private val initialSettings = storage.loadSettings()
    private val initialProgress = storage.loadProgress()

    private val _remainingSeconds = MutableStateFlow<Int?>(
        if (initialSettings.sessionLimitMinutes > 0) initialSettings.sessionLimitMinutes * 60 else null,
    )
    val remainingSeconds: StateFlow<Int?> = _remainingSeconds.asStateFlow()

    private val _uiState = MutableStateFlow(
        TinySproutUiState(
            settings = initialSettings,
            progress = initialProgress,
            landingPhase = LandingPhase.INTRO,
            activeWorld = WorldId.HOME,
            isWoundDown = false,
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
                    current.landingPhase == LandingPhase.HOME &&
                    !current.isWoundDown
                ) {
                    val prev = _remainingSeconds.value ?: (current.settings.sessionLimitMinutes * 60)
                    val next = (prev - 1).coerceAtLeast(0)
                    _remainingSeconds.value = next
                    if (next == 0) {
                        _uiState.update { it.copy(isWoundDown = true) }
                    }
                }
            }
        }
    }

    fun onIntroComplete() {
        soundEngine.warmUpTts()
        val nextPhase = if (storage.hasParentalConsent()) {
            LandingPhase.AGE_CHECK
        } else {
            LandingPhase.PARENTAL_CONSENT
        }
        _uiState.update { it.copy(landingPhase = nextPhase, consentError = null) }
    }

    fun clearConsentError() {
        _uiState.update { it.copy(consentError = null) }
    }

    fun submitParentalConsent(
        guardianConfirmed: Boolean,
        supervisionConfirmed: Boolean,
    ) {
        if (_uiState.value.isSubmittingConsent) return
        val app = getApplication<Application>()
        if (!guardianConfirmed || !supervisionConfirmed) {
            return
        }
        val user = FirebaseAuth.getInstance().currentUser
        if (user == null) {
            _uiState.update { it.copy(consentError = app.getString(R.string.consent_error_sign_in_first)) }
            return
        }
        val email = user.email?.trim().orEmpty()
        if (email.isBlank()) {
            _uiState.update { it.copy(consentError = app.getString(R.string.consent_error_missing_email)) }
            return
        }
        val uid = user.uid
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingConsent = true, consentError = null) }
            val emailStatus: ConsentEmailStatus = ConsentEmailClient.sendConsentNotification(
                accountId = uid,
                parentEmail = email,
                consentVersion = CURRENT_CONSENT_VERSION,
            )
            if (emailStatus == ConsentEmailStatus.FAILED) {
                _uiState.update {
                    it.copy(
                        isSubmittingConsent = false,
                        consentError = app.getString(R.string.consent_error_save_failed),
                    )
                }
                return@launch
            }
            storage.saveParentalConsent(
                accepted = true,
                version = CURRENT_CONSENT_VERSION,
                accountId = uid,
                emailStatus = emailStatus.name,
            )
            _uiState.update {
                it.copy(
                    isSubmittingConsent = false,
                    consentError = null,
                    landingPhase = LandingPhase.AGE_CHECK,
                )
            }
        }
    }

    fun replayIntro() {
        if (_uiState.value.landingPhase == LandingPhase.PARENTAL_CONSENT) return
        soundEngine.stopSpeech()
        _uiState.update {
            it.copy(
                landingPhase = LandingPhase.INTRO,
                activeWorld = WorldId.HOME,
                introPlayId = it.introPlayId + 1,
            )
        }
    }

    fun onSelectAgeResponse(isToddlerTwoToThree: Boolean) {
        _uiState.update {
            it.copy(landingPhase = resolveAgeCheckDestination(isToddlerTwoToThree))
        }
    }

    fun onReturnToAgeCheck() {
        soundEngine.stopSpeech()
        _uiState.update { it.copy(landingPhase = LandingPhase.AGE_CHECK) }
    }

    fun onSubmitChildName(rawName: String) {
        val cleanName = rawName.trim().take(24)
        if (cleanName.isEmpty()) return
        val updatedSettings = _uiState.value.settings.copy(childName = cleanName)
        storage.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                settings = updatedSettings,
                landingPhase = LandingPhase.GREETING,
            )
        }
    }

    fun onReturnToNameEntry() {
        soundEngine.stopSpeech()
        _uiState.update { it.copy(landingPhase = LandingPhase.NAME_ENTRY) }
    }

    fun onFinishGreeting() {
        soundEngine.stopSpeech()
        _uiState.update {
            it.copy(
                landingPhase = LandingPhase.HOME,
                activeWorld = WorldId.HOME,
            )
        }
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
        val limit = _uiState.value.settings.sessionLimitMinutes
        _remainingSeconds.value = if (limit > 0) limit * 60 else null
        _uiState.update { state ->
            state.copy(
                activeWorld = WorldId.HOME,
                isWoundDown = false,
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
