package com.tinysprout.toddlerlearn.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.VoiceStyle
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/**
 * 100% offline, non-blocking audio engine for Seedopy:
 * - Synthesizes and caches soft wooden marimba chimes off the main thread without blocking queues.
 * - Loads, prepares, plays, and releases bundled neural clips from assets/audio/en/ on a dedicated background thread.
 * - Caches the best local TextToSpeech Voice per language so utterance dispatch is instantaneous.
 */
class ToddlerSoundEngine(context: Context) : TextToSpeech.OnInitListener {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val speechExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val chimeExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()

    @Volatile
    private var bundledEnglishClips: Map<String, String> = emptyMap()
    private val pcmCache = ConcurrentHashMap<Long, ShortArray>()
    private val cachedVoices = ConcurrentHashMap<SupportedLanguage, Voice>()
    private val speechGeneration = AtomicLong(0L)
    private val released = AtomicBoolean(false)
    private val ttsInitStarted = AtomicBoolean(false)

    @Volatile
    private var activePlayer: MediaPlayer? = null

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady = false

    @Volatile
    private var pendingUtterance: PendingUtterance? = null

    private var pendingSpeechRunnable: Runnable? = null

    private data class PendingUtterance(
        val generation: Long,
        val text: String,
        val language: SupportedLanguage,
        val speechRate: Float,
        val voiceStyle: VoiceStyle,
        val excited: Boolean = false,
    )

    init {
        // Load bundled audio index off the main thread; TTS itself stays dormant until intro finishes
        dispatchSpeech {
            if (released.get()) return@dispatchSpeech
            bundledEnglishClips = loadBundledClipIndex()
        }
    }

    /**
     * Warms up the system TextToSpeech service off the main thread.
     * Called after the intro video completes so cold-start video playback has zero CPU/IPC contention.
     */
    fun warmUpTts() {
        if (released.get()) return
        if (!ttsInitStarted.compareAndSet(false, true)) return
        dispatchSpeech {
            if (released.get() || tts != null) return@dispatchSpeech
            try {
                tts = TextToSpeech(appContext, this)
            } catch (_: Exception) {
                tts = null
                ttsReady = false
                ttsInitStarted.set(false)
            }
        }
    }

    override fun onInit(status: Int) {
        if (released.get()) return
        if (status == TextToSpeech.SUCCESS) {
            ttsReady = true
            val pending = pendingUtterance
            pendingUtterance = null
            if (pending != null && pending.generation == speechGeneration.get()) {
                dispatchSpeech {
                    if (pending.generation == speechGeneration.get()) {
                        speakNow(
                            pending.text,
                            pending.language,
                            pending.speechRate,
                            pending.voiceStyle,
                            pending.excited,
                        )
                    }
                }
            }
        }
    }

    fun playChime(freq: Double = 392.0, enabled: Boolean = true, durationSec: Double = 0.28) {
        if (!enabled || released.get()) return
        try {
            chimeExecutor.execute {
                renderAndPlayMarimba(freq, durationSec)
            }
        } catch (_: Exception) {
            // Executor already shut down
        }
    }

    fun playGentleCelebration(enabled: Boolean = true) {
        if (!enabled || released.get()) return
        val notes = doubleArrayOf(392.0, 493.88, 587.33)
        notes.forEachIndexed { idx, freq ->
            try {
                chimeExecutor.schedule(
                    { renderAndPlayMarimba(freq, 0.34) },
                    idx * 90L,
                    TimeUnit.MILLISECONDS,
                )
            } catch (_: Exception) {
                // Ignore if released
            }
        }
    }

    fun playExcitingCelebration(enabled: Boolean = true) {
        if (!enabled || released.get()) return
        val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1046.50)
        notes.forEachIndexed { idx, freq ->
            val duration = if (idx == notes.lastIndex) 0.44 else 0.24
            try {
                chimeExecutor.schedule(
                    { renderAndPlayMarimba(freq, duration) },
                    idx * 72L,
                    TimeUnit.MILLISECONDS,
                )
            } catch (_: Exception) {
                // Ignore if released
            }
        }
    }

    fun playSoftNudge(enabled: Boolean = true) {
        if (!enabled || released.get()) return
        playChime(246.94, true, 0.20)
    }

    fun speakWord(
        text: String,
        settings: AppSettings,
        languageOverride: SupportedLanguage? = null,
        excited: Boolean = false,
    ) {
        if (!settings.speechEnabled || released.get()) return
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return

        val gen = speechGeneration.incrementAndGet()
        cancelPendingSpeechCallback()
        pendingUtterance = null

        val language = languageOverride ?: settings.language
        val speechRate = settings.speechRate
        val voiceStyle = settings.voiceStyle

        val runnable = Runnable {
            pendingSpeechRunnable = null
            if (gen != speechGeneration.get() || released.get()) return@Runnable
            dispatchSpeech {
                if (gen != speechGeneration.get() || released.get()) return@dispatchSpeech
                stopPlaybackSync()
                if (gen != speechGeneration.get() || released.get()) return@dispatchSpeech
                if (tryPlayBundledClip(gen, trimmed, language, voiceStyle, excited)) {
                    return@dispatchSpeech
                }
                if (gen != speechGeneration.get() || released.get()) return@dispatchSpeech
                if (!ttsReady) {
                    warmUpTts()
                    pendingUtterance = PendingUtterance(
                        generation = gen,
                        text = trimmed,
                        language = language,
                        speechRate = speechRate,
                        voiceStyle = voiceStyle,
                        excited = excited,
                    )
                    return@dispatchSpeech
                }
                speakNow(trimmed, language, speechRate, voiceStyle, excited)
            }
        }
        pendingSpeechRunnable = runnable
        mainHandler.postDelayed(runnable, MIN_VOICE_LEAD_MS)
    }

    fun stopSpeech() {
        speechGeneration.incrementAndGet()
        cancelPendingSpeechCallback()
        pendingUtterance = null
        if (released.get()) return
        dispatchSpeech { stopPlaybackSync() }
    }

    private fun cancelPendingSpeechCallback() {
        pendingSpeechRunnable?.let { mainHandler.removeCallbacks(it) }
        pendingSpeechRunnable = null
    }

    private fun dispatchSpeech(task: () -> Unit) {
        try {
            speechExecutor.execute(task)
        } catch (_: Exception) {
            // Executor already shut down
        }
    }

    private fun stopPlaybackSync() {
        releaseActivePlayer()
        try {
            tts?.stop()
        } catch (_: Exception) {
            // Ignore TTS stop errors
        }
    }

    private fun tryPlayBundledClip(
        gen: Long,
        text: String,
        language: SupportedLanguage,
        voiceStyle: VoiceStyle,
        excited: Boolean,
    ): Boolean {
        if (language != SupportedLanguage.EN || bundledEnglishClips.isEmpty()) return false
        val fileName = bundledEnglishClips[normalizeClipKey(text)] ?: return false

        var createdPlayer: MediaPlayer? = null
        return try {
            val afd = appContext.assets.openFd("audio/en/$fileName")
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build(),
                )
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                val volume = when {
                    excited -> 1.0f
                    voiceStyle == VoiceStyle.WHISPER -> 0.78f
                    else -> 0.96f
                }
                setVolume(volume, volume)
                setOnCompletionListener { mp ->
                    dispatchSpeech {
                        if (activePlayer === mp) {
                            activePlayer = null
                        }
                        safeReleasePlayer(mp)
                    }
                }
                setOnErrorListener { mp, _, _ ->
                    dispatchSpeech {
                        if (activePlayer === mp) {
                            activePlayer = null
                        }
                        safeReleasePlayer(mp)
                    }
                    true
                }
                prepare()
                if (excited) {
                    try {
                        playbackParams = PlaybackParams()
                            .setSpeed(1.08f)
                            .setPitch(1.06f)
                    } catch (_: Exception) {
                        // Keep natural clip speed/pitch if device rejects PlaybackParams
                    }
                }
            }
            createdPlayer = player
            if (gen != speechGeneration.get() || released.get()) {
                safeReleasePlayer(player)
                return true
            }
            activePlayer = player
            player.start()
            true
        } catch (_: Exception) {
            createdPlayer?.let { safeReleasePlayer(it) }
            releaseActivePlayer()
            false
        }
    }

    private fun loadBundledClipIndex(): Map<String, String> {
        return try {
            val json = appContext.assets.open("audio/en/index.json").bufferedReader().use { it.readText() }
            val obj = JSONObject(json)
            val map = HashMap<String, String>(obj.length())
            val keys = obj.keys()
            while (keys.hasNext()) {
                val rawKey = keys.next()
                val fileName = obj.optString(rawKey)
                if (fileName.isNotBlank()) {
                    map[normalizeClipKey(rawKey)] = fileName
                }
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun speakNow(
        text: String,
        language: SupportedLanguage,
        speechRate: Float,
        voiceStyle: VoiceStyle,
        excited: Boolean = false,
    ) {
        val engine = tts ?: return
        try {
            val locale = Locale.forLanguageTag(language.speechCode)
            val langResult = engine.setLanguage(locale)
            if (langResult == TextToSpeech.LANG_MISSING_DATA || langResult == TextToSpeech.LANG_NOT_SUPPORTED) {
                engine.language = Locale.US
            }

            val baseRate = (speechRate * 0.95f).coerceIn(0.75f, 1.0f)
            engine.setSpeechRate(if (excited) (baseRate * 1.12f).coerceIn(0.88f, 1.12f) else baseRate)
            val basePitch = when (voiceStyle) {
                VoiceStyle.WHISPER -> 1.02f
                VoiceStyle.SMILING -> 1.09f
                VoiceStyle.MOTHERLY -> 1.05f
            }
            engine.setPitch(if (excited) (basePitch + 0.14f).coerceAtMost(1.25f) else basePitch)

            // Resolve and cache the warmest local voice once per language
            val preferredVoice = cachedVoices[language] ?: resolveBestVoice(engine, locale)?.also {
                cachedVoices[language] = it
            }
            if (preferredVoice != null) {
                try {
                    engine.voice = preferredVoice
                } catch (_: Exception) {
                    // Keep default voice if engine rejects cached voice
                }
            }

            val volume = when {
                excited -> 1.0f
                voiceStyle == VoiceStyle.WHISPER -> 0.78f
                else -> 0.92f
            }
            val params = Bundle().apply {
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume)
            }
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, "ts_${System.nanoTime()}")
        } catch (_: Exception) {
            // Safe fallback on devices without a TTS engine
        }
    }

    private fun resolveBestVoice(engine: TextToSpeech, locale: Locale): Voice? {
        return try {
            val voices = engine.voices ?: return null
            voices
                .filter { !it.isNetworkConnectionRequired }
                .filter { it.locale.language.equals(locale.language, ignoreCase = true) }
                .maxByOrNull { voice ->
                    var score = 0
                    if (voice.locale.country.equals(locale.country, ignoreCase = true)) score += 30
                    val lowerName = voice.name.lowercase(Locale.ROOT)
                    if (WARM_VOICE_PATTERN.containsMatchIn(lowerName)) score += 20
                    if (voice.quality >= Voice.QUALITY_HIGH) score += 15
                    if (COMPACT_VOICE_PATTERN.containsMatchIn(lowerName)) score -= 25
                    score
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun releaseActivePlayer() {
        val mp = activePlayer ?: return
        activePlayer = null
        safeReleasePlayer(mp)
    }

    private fun safeReleasePlayer(mp: MediaPlayer) {
        try {
            if (mp.isPlaying) {
                mp.stop()
            }
        } catch (_: Exception) {
            // Ignore
        }
        try {
            mp.release()
        } catch (_: Exception) {
            // Ignore
        }
    }

    fun release() {
        if (!released.compareAndSet(false, true)) return
        speechGeneration.incrementAndGet()
        cancelPendingSpeechCallback()
        pendingUtterance = null
        try {
            speechExecutor.execute {
                stopPlaybackSync()
                try {
                    tts?.shutdown()
                } catch (_: Exception) {
                    // Ignore
                }
                tts = null
                ttsReady = false
            }
        } catch (_: Exception) {
            // Ignore
        }
        speechExecutor.shutdown()
        chimeExecutor.shutdownNow()
    }

    private fun getOrBuildMarimbaPcm(freq: Double, durationSec: Double): ShortArray {
        val cacheKey = (freq.toLong() shl 20) xor (durationSec * 1000.0).toLong()
        pcmCache[cacheKey]?.let { return it }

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
            val sine = sin(2.0 * PI * freq * t)
            val overtonePhase = (2.0 * freq * t) % 1.0
            val triangle = 4.0 * abs(overtonePhase - 0.5) - 1.0
            val overtoneEnv = if (t < durationSec * 0.5) env * (1.0 - t / (durationSec * 0.5)) else 0.0

            val sample = (sine * 0.14 * env) + (triangle * 0.03 * overtoneEnv)
            pcm[i] = (sample.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        if (pcmCache.size < 48) {
            pcmCache[cacheKey] = pcm
        }
        return pcm
    }

    private fun renderAndPlayMarimba(freq: Double, durationSec: Double) {
        if (released.get()) return
        try {
            val pcm = getOrBuildMarimbaPcm(freq, durationSec)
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

            val releaseDelayMs = ((durationSec + 0.12) * 1000).toLong()
            try {
                chimeExecutor.schedule(
                    {
                        try {
                            track.stop()
                        } catch (_: Exception) {
                        }
                        try {
                            track.release()
                        } catch (_: Exception) {
                        }
                    },
                    releaseDelayMs,
                    TimeUnit.MILLISECONDS,
                )
            } catch (_: Exception) {
                track.release()
            }
        } catch (_: Exception) {
            // Ignore audio playback errors on restricted devices
        }
    }

    companion object {
        private const val SAMPLE_RATE = 24000
        private const val MIN_VOICE_LEAD_MS = 90L
        private val WHITESPACE_REGEX = Regex("\\s+")
        private val WARM_VOICE_PATTERN =
            Regex("samantha|karen|moira|tessa|ava|allison|susan|aria|jenny|sonia|veena|lekha|amelie|audrey|paulina|monica|lucia|natural|neural|female|woman")
        private val COMPACT_VOICE_PATTERN =
            Regex("compact|espeak|festival|robot")

        private fun normalizeClipKey(text: String): String =
            text.trim().lowercase(Locale.ROOT).replace(WHITESPACE_REGEX, " ")
    }
}
