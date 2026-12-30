package com.tinysprout.toddlerlearn.data

import android.content.Context
import android.content.SharedPreferences
import com.tinysprout.toddlerlearn.model.AgeMode
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.ProgressLog
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.VoiceStyle
import com.tinysprout.toddlerlearn.model.WorldId

/**
 * Strictly device-local offline persistence for TinySprout.
 * Zero analytics, zero cloud sync, zero personal data collected.
 */
class LocalStorage(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val langCode = prefs.getString(KEY_LANGUAGE, SupportedLanguage.EN.code)
        val ageId = prefs.getString(KEY_AGE_MODE, AgeMode.MONTHS_24_36.id)
        val voiceStyleId = prefs.getString(KEY_VOICE_STYLE, VoiceStyle.MOTHERLY.id)

        return AppSettings(
            language = SupportedLanguage.entries.find { it.code == langCode } ?: SupportedLanguage.EN,
            ageMode = AgeMode.entries.find { it.id == ageId } ?: AgeMode.MONTHS_24_36,
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            speechEnabled = prefs.getBoolean(KEY_SPEECH_ENABLED, true),
            speechRate = prefs.getFloat(KEY_SPEECH_RATE, 0.92f).coerceIn(0.75f, 1.15f),
            voiceStyle = VoiceStyle.entries.find { it.id == voiceStyleId } ?: VoiceStyle.MOTHERLY,
            sessionLimitMinutes = prefs.getInt(KEY_SESSION_LIMIT, 10),
            showWordLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            childName = prefs.getString(KEY_CHILD_NAME, "") ?: "",
        )
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putString(KEY_LANGUAGE, settings.language.code)
            .putString(KEY_AGE_MODE, settings.ageMode.id)
            .putBoolean(KEY_SOUND_ENABLED, settings.soundEnabled)
            .putBoolean(KEY_SPEECH_ENABLED, settings.speechEnabled)
            .putFloat(KEY_SPEECH_RATE, settings.speechRate)
            .putString(KEY_VOICE_STYLE, settings.voiceStyle.id)
            .putInt(KEY_SESSION_LIMIT, settings.sessionLimitMinutes)
            .putBoolean(KEY_SHOW_LABELS, settings.showWordLabels)
            .putString(KEY_CHILD_NAME, settings.childName)
            .apply()
    }

    fun loadProgress(): ProgressLog {
        val taps = mapOf(
            WorldId.WORDS to prefs.getInt(KEY_TAPS_WORDS, 0),
            WorldId.ALPHABET to prefs.getInt(KEY_TAPS_ALPHABET, 0),
            WorldId.COLORS to prefs.getInt(KEY_TAPS_COLORS, 0),
            WorldId.COUNTING to prefs.getInt(KEY_TAPS_COUNTING, 0),
            WorldId.PEEKABOO to prefs.getInt(KEY_TAPS_PEEKABOO, 0),
            WorldId.MATCH to prefs.getInt(KEY_TAPS_MATCH, 0),
        )
        return ProgressLog(
            tapsByWorld = taps,
            discoveredWords = prefs.getStringSet(KEY_DISCOVERED_WORDS, emptySet())?.toSet() ?: emptySet(),
            discoveredLetters = prefs.getStringSet(KEY_DISCOVERED_LETTERS, emptySet())?.toSet() ?: emptySet(),
            highestCount = prefs.getInt(KEY_HIGHEST_COUNT, 0),
            matchesCompleted = prefs.getInt(KEY_MATCHES_COMPLETED, 0),
            peekaboosFound = prefs.getInt(KEY_PEEKABOOS_FOUND, 0),
            lastPlayedAt = prefs.getString(KEY_LAST_PLAYED, null),
        )
    }

    fun saveProgress(progress: ProgressLog) {
        prefs.edit()
            .putInt(KEY_TAPS_WORDS, progress.tapsByWorld[WorldId.WORDS] ?: 0)
            .putInt(KEY_TAPS_ALPHABET, progress.tapsByWorld[WorldId.ALPHABET] ?: 0)
            .putInt(KEY_TAPS_COLORS, progress.tapsByWorld[WorldId.COLORS] ?: 0)
            .putInt(KEY_TAPS_COUNTING, progress.tapsByWorld[WorldId.COUNTING] ?: 0)
            .putInt(KEY_TAPS_PEEKABOO, progress.tapsByWorld[WorldId.PEEKABOO] ?: 0)
            .putInt(KEY_TAPS_MATCH, progress.tapsByWorld[WorldId.MATCH] ?: 0)
            .putStringSet(KEY_DISCOVERED_WORDS, progress.discoveredWords)
            .putStringSet(KEY_DISCOVERED_LETTERS, progress.discoveredLetters)
            .putInt(KEY_HIGHEST_COUNT, progress.highestCount)
            .putInt(KEY_MATCHES_COMPLETED, progress.matchesCompleted)
            .putInt(KEY_PEEKABOOS_FOUND, progress.peekaboosFound)
            .putString(KEY_LAST_PLAYED, progress.lastPlayedAt)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "tinysprout_prefs_v1"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_AGE_MODE = "age_mode"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_SPEECH_ENABLED = "speech_enabled"
        private const val KEY_SPEECH_RATE = "speech_rate"
        private const val KEY_VOICE_STYLE = "voice_style"
        private const val KEY_SESSION_LIMIT = "session_limit_minutes"
        private const val KEY_SHOW_LABELS = "show_word_labels"
        private const val KEY_CHILD_NAME = "child_name"
        private const val KEY_TAPS_WORDS = "taps_words"
        private const val KEY_TAPS_ALPHABET = "taps_alphabet"
        private const val KEY_TAPS_COLORS = "taps_colors"
        private const val KEY_TAPS_COUNTING = "taps_counting"
        private const val KEY_TAPS_PEEKABOO = "taps_peekaboo"
        private const val KEY_TAPS_MATCH = "taps_match"
        private const val KEY_DISCOVERED_WORDS = "discovered_words"
        private const val KEY_DISCOVERED_LETTERS = "discovered_letters"
        private const val KEY_HIGHEST_COUNT = "highest_count"
        private const val KEY_MATCHES_COMPLETED = "matches_completed"
        private const val KEY_PEEKABOOS_FOUND = "peekaboos_found"
        private const val KEY_LAST_PLAYED = "last_played_at"
    }
}
