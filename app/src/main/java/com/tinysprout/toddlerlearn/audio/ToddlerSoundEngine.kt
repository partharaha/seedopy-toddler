package com.tinysprout.toddlerlearn.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.VoiceStyle
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline audio engine for TinySprout:
 * - Generates soft wooden marimba chimes using AudioTrack (sine + triangle overtone).
 * - Uses Android's on-device TextToSpeech engine with warm, calm toddler pacing.
 */
class ToddlerSoundEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val chimeExecutor: ExecutorService = Executors.newSingleThreadExecutor()

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeechRunnable: Runnable? = null
    private var pendingUtterance: PendingUtterance? = null

    private data class PendingUtterance(
        val text: String,
        val language: SupportedLanguage,
        val speechRate: Float,
        val voiceStyle: VoiceStyle,
    )

    init {
        try {
            tts = TextToSpeech(appContext, this)
        } catch (_: Exception) {
            tts = null
            ttsReady = false
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            pendingUtterance?.let { pending ->
                pendingUtterance = null
                speakNow(pending.text, pending.language, pending.speechRate, pending.voiceStyle)
            }
        }
    }

    fun playChime(freq: Double = 392.0, enabled: Boolean = true, durationSec: Double = 0.28) {
        if (!enabled) return
        chimeExecutor.execute {
            renderAndPlayMarimba(freq, durationSec)
        }
    }

    fun playGentleCelebration(enabled: Boolean = true) {
        if (!enabled) return
        val notes = doubleArrayOf(392.0, 493.88, 587.33)
        notes.forEachIndexed { idx, freq ->
            mainHandler.postDelayed({
                playChime(freq, true, 0.34)
            }, idx * 90L)
        }
    }

    fun playSoftNudge(enabled: Boolean = true) {
        if (!enabled) return
        playChime(246.94, true, 0.20)
    }

    fun speakWord(
        text: String,
        settings: AppSettings,
        languageOverride: SupportedLanguage? = null,
    ) {
        if (!settings.speechEnabled) return
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        stopSpeech()

        val language = languageOverride ?: settings.language
        val runnable = Runnable {
            pendingSpeechRunnable = null
            if (!ttsReady) {
                pendingUtterance = PendingUtterance(
                    text = trimmed,
                    language = language,
                    speechRate = settings.speechRate,
                    voiceStyle = settings.voiceStyle,
                )
                return@Runnable
            }
            speakNow(trimmed, language, settings.speechRate, settings.voiceStyle)
        }
        pendingSpeechRunnable = runnable
        mainHandler.postDelayed(runnable, MIN_VOICE_LEAD_MS)
    }

    private fun speakNow(
        text: String,
        language: SupportedLanguage,
        speechRate: Float,
        voiceStyle: VoiceStyle,
    ) {
        val engine = tts ?: return
        try {
            val locale = Locale.forLanguageTag(language.speechCode)
            val langResult = engine.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
            }

            engine.setSpeechRate((speechRate * 0.95f).coerceIn(0.75f, 1.0f))
            engine.setPitch(
                when (voiceStyle) {
                    VoiceStyle.WHISPER -> 1.02f
                    VoiceStyle.SMILING -> 1.09f
                    VoiceStyle.MOTHERLY -> 1.05f
                },
            )

            // Prefer a warm, non-compact local voice matching the language when available
            try {
                val voices = engine.voices
                if (!voices.isNullOrEmpty()) {
                    val best = voices
                        .filter { !it.isNetworkConnectionRequired }
                        .filter { it.locale.language.equals(locale.language, ignoreCase = true) }
                        .maxByOrNull { voice ->
                            var score = 0
                            if (voice.locale.country.equals(locale.country, ignoreCase = true)) score += 30
                            val lowerName = voice.name.lowercase(Locale.ROOT)
                            if (WARM_VOICE_PATTERN.containsMatchIn(lowerName)) score += 20
                            if (voice.quality >= android.speech.tts.Voice.QUALITY_HIGH) score += 15
                            if (COMPACT_VOICE_PATTERN.containsMatchIn(lowerName)) score -= 25
                            score
                        }
                    if (best != null) {
                        engine.voice = best
                    }
                }
            } catch (_: Exception) {
                // Keep default voice if inspecting voices fails on device
            }

            val volume = if (voiceStyle == VoiceStyle.WHISPER) 0.78f else 0.92f
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "ts_${System.nanoTime()}")
        } catch (_: Exception) {
            // Safe fallback on devices without a TTS engine
        }
    }

    fun stopSpeech() {
        pendingSpeechRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeechRunnable = null
        pendingUtterance = null
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore TTS stop errors
        }
    }

    fun release() {
        stopSpeech()
        try {
            tts?.shutdown()
        } catch (_: Exception) {
            // Ignore
        }
        tts = null
        ttsReady = false
        chimeExecutor.shutdownNow()
    }

    private fun renderAndPlayMarimba(freq: Double, durationSec: Double) {
        try {
            val totalSamples = (SAMPLE_RATE * (durationSec + 0.04)).toInt().coerceAtLeast(1)
            val pcm = ShortArray(totalSamples)
            val attackSamples = (SAMPLE_RATE * 0.015).toInt().coerceAtLeast(1)
            val decayTau = durationSec * 0.28

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = if (i < attackSamples) {
                    i.toDouble() / attackSamples
                } else {
                    exp(-(t - 0.015) / decayTau)
                }

                // Soft fundamental sine wave + gentle triangle 2x overtone
                val sine = sin(2.0 * PI * freq * t)
                val overtonePhase = (2.0 * freq * t) % 1.0
                val triangle = 4.0 * kotlin.math.abs(overtonePhase - 0.5) - 1.0
                val overtoneEnv = if (t < durationSec * 0.5) env * (1.0 - t / (durationSec * 0.5)) else 0.0

                val sample = (sine * 0.14 * env) + (triangle * 0.03 * overtoneEnv)
                pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
            }

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            track.play()

            val sleepMs = ((durationSec + 0.08) * 1000).toLong()
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // Ignore audio playback errors on restricted devices
        }
    }

    companion object {
        private const val SAMPLE_RATE = 24000
        private const val MIN_VOICE_LEAD_MS = 140L
        private val WARM_VOICE_PATTERN =
            Regex("samantha|karen|moira|tessa|ava|allison|susan|aria|jenny|sonia|veena|lekha|amelie|audrey|paulina|monica|lucia|natural|neural|female|woman")
        private val COMPACT_VOICE_PATTERN =
            Regex("compact|espeak|festival|robot")
    }
}
