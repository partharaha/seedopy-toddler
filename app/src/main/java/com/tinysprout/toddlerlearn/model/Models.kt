package com.tinysprout.toddlerlearn.model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color

enum class SupportedLanguage(val code: String, val speechCode: String, val displayName: String) {
    EN("en", "en-US", "English"),
    ES("es", "es-ES", "Español"),
    HI("hi", "hi-IN", "हिन्दी"),
    FR("fr", "fr-FR", "Français"),
}

enum class AgeMode(val id: String) {
    MONTHS_18_24("18-24"),
    MONTHS_24_36("24-36"),
}

enum class WorldId {
    HOME,
    ALPHABET,
    COUNTING,
    WORDS,
    COLORS,
    MATCH,
    PEEKABOO,
}

enum class LandingPhase {
    INTRO,
    PARENTAL_CONSENT,
    AGE_CHECK,
    NAME_ENTRY,
    GREETING,
    UNDER_DEVELOPMENT,
    HOME,
}

enum class LetterCaseMode(val label: String) {
    BOTH("Aa"),
    UPPER("ABC"),
    LOWER("abc"),
}

enum class VoiceStyle(val id: String) {
    MOTHERLY("motherly"),
    WHISPER("whisper"),
    SMILING("smiling"),
}

enum class WordCategory(val label: String) {
    ALL("All"),
    ANIMALS("Animals"),
    FRUITS("Fruits"),
    VEHICLES("Vehicles"),
    EVERYDAY("Sky & Garden"),
}

enum class ShapeKind {
    CIRCLE,
    SQUARE,
    TRIANGLE,
    STAR,
    HEART,
    OVAL,
}

enum class CoverType {
    BARN,
    BUSH,
    CLOUD,
    BOX,
    SHELL,
    LEAF,
}

enum class ColorShapeKind {
    COLOR,
    SHAPE,
}

enum class CountingTokenStyle {
    BEADS,
    APPLES,
}

data class LocalizedLabel(
    val en: String,
    val es: String,
    val hi: String,
    val fr: String,
) {
    fun pick(language: SupportedLanguage): String = when (language) {
        SupportedLanguage.EN -> en
        SupportedLanguage.ES -> es
        SupportedLanguage.HI -> hi
        SupportedLanguage.FR -> fr
    }.ifEmpty { en }
}

data class AlphabetCard(
    val letter: String,
    val lower: String,
    val word: String,
    val phonics: String,
    val speechPhrase: String,
    val illustrationId: String,
    val bgTint: Color,
    val accentColor: Color,
    val noteFreq: Double,
)

data class WordCard(
    val id: String,
    val category: WordCategory,
    val label: LocalizedLabel,
    val soundCue: LocalizedLabel,
    val speechLine: LocalizedLabel,
    val phrase: LocalizedLabel,
    val bgTint: Color,
    val accentColor: Color,
    val noteFreq: Double,
)

data class ColorShapeItem(
    val id: String,
    val kind: ColorShapeKind,
    val label: LocalizedLabel,
    val color: Color,
    val softBg: Color,
    val shapeType: ShapeKind? = null,
    val noteFreq: Double,
)

data class PeekabooSpot(
    val id: String,
    val coverLabel: LocalizedLabel,
    val coverType: CoverType,
    val coverColor: Color,
    val hiddenId: String,
    val hiddenLabel: LocalizedLabel,
    val soundCue: LocalizedLabel,
    val bgTint: Color,
    val noteFreq: Double,
)

data class WorldMeta(
    val id: WorldId,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val bgTint: Color,
    @DrawableRes val imageRes: Int? = null,
)

data class AppSettings(
    val language: SupportedLanguage = SupportedLanguage.EN,
    val ageMode: AgeMode = AgeMode.MONTHS_24_36,
    val soundEnabled: Boolean = true,
    val speechEnabled: Boolean = true,
    val speechRate: Float = 0.92f,
    val voiceStyle: VoiceStyle = VoiceStyle.MOTHERLY,
    val sessionLimitMinutes: Int = 10,
    val showWordLabels: Boolean = true,
    val childName: String = "",
)

data class ProgressLog(
    val tapsByWorld: Map<WorldId, Int> = mapOf(
        WorldId.WORDS to 0,
        WorldId.ALPHABET to 0,
        WorldId.COLORS to 0,
        WorldId.COUNTING to 0,
        WorldId.PEEKABOO to 0,
        WorldId.MATCH to 0,
    ),
    val discoveredWords: Set<String> = emptySet(),
    val discoveredLetters: Set<String> = emptySet(),
    val highestCount: Int = 0,
    val matchesCompleted: Int = 0,
    val peekaboosFound: Int = 0,
)

data class TokenPoint(val x: Float, val y: Float)

data class TokenLayout(
    val radius: Float,
    val points: List<TokenPoint>,
)

data class TapMatchPrompts(
    val question: String,
    val nudge: String,
    val celebration: String,
)
