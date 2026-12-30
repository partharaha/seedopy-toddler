package com.tinysprout.toddlerlearn.util

import com.tinysprout.toddlerlearn.model.AgeMode
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.model.LetterCaseMode
import com.tinysprout.toddlerlearn.model.TapMatchPrompts
import com.tinysprout.toddlerlearn.model.TokenLayout
import com.tinysprout.toddlerlearn.model.TokenPoint
import com.tinysprout.toddlerlearn.model.WordCard
import kotlin.math.abs

const val LANDING_INTRO_DURATION_MS = 5000L

fun resolveAgeCheckDestination(isToddlerTwoToThree: Boolean): LandingPhase =
    if (isToddlerTwoToThree) LandingPhase.HOME else LandingPhase.UNDER_DEVELOPMENT

fun getMatchChoiceCount(ageMode: AgeMode): Int =
    if (ageMode == AgeMode.MONTHS_18_24) 2 else 3

fun getMatchChoices(
    pool: List<WordCard>,
    targetId: String,
    ageMode: AgeMode,
    seed: Int = 0,
): List<WordCard> {
    val target = pool.find { it.id == targetId } ?: return emptyList()
    val desired = minOf(getMatchChoiceCount(ageMode), pool.size)
    val distractors = pool.filter { it.id != targetId }

    val selected = mutableListOf(target)
    val startOffset = abs(seed) % maxOf(1, distractors.size)
    var i = 0
    while (i < distractors.size && selected.size < desired) {
        selected.add(distractors[(startOffset + i) % distractors.size])
        i += 1
    }

    val rotateBy = abs(seed) % selected.size
    return selected.drop(rotateBy) + selected.take(rotateBy)
}

fun formatSessionTimer(remainingSeconds: Int): String {
    val safe = maxOf(0, remainingSeconds)
    val mins = safe / 60
    val secs = safe % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}

fun getNextAlphabetIndex(current: Int, delta: Int, total: Int = 26): Int {
    if (total <= 0) return 0
    return ((current + delta) % total + total) % total
}

fun formatLetterDisplay(upper: String, lower: String, mode: LetterCaseMode): String = when (mode) {
    LetterCaseMode.UPPER -> upper
    LetterCaseMode.LOWER -> lower
    LetterCaseMode.BOTH -> "$upper$lower"
}

fun formatAlphabetText(text: String, mode: LetterCaseMode): String =
    if (mode == LetterCaseMode.LOWER) text.lowercase() else text

data class CountTileToggleResult(
    val flipped: Set<Int>,
    val selected: Int,
    val revealed: Boolean,
)

fun toggleCountTile(
    flipped: Set<Int>,
    selected: Int,
    target: Int,
): CountTileToggleResult {
    return if (target in flipped) {
        CountTileToggleResult(
            flipped = flipped - target,
            selected = if (selected == target) 0 else selected,
            revealed = false,
        )
    } else {
        CountTileToggleResult(
            flipped = flipped + target,
            selected = target,
            revealed = true,
        )
    }
}

private val TOKEN_LAYOUTS: Map<Int, TokenLayout> = mapOf(
    1 to TokenLayout(26f, listOf(TokenPoint(60f, 62f))),
    2 to TokenLayout(17f, listOf(TokenPoint(38f, 62f), TokenPoint(82f, 62f))),
    3 to TokenLayout(15f, listOf(TokenPoint(60f, 38f), TokenPoint(36f, 80f), TokenPoint(84f, 80f))),
    4 to TokenLayout(14f, listOf(TokenPoint(39f, 40f), TokenPoint(81f, 40f), TokenPoint(39f, 82f), TokenPoint(81f, 82f))),
    5 to TokenLayout(12.5f, listOf(TokenPoint(34f, 36f), TokenPoint(86f, 36f), TokenPoint(60f, 61f), TokenPoint(34f, 86f), TokenPoint(86f, 86f))),
    6 to TokenLayout(11.5f, listOf(TokenPoint(29f, 43f), TokenPoint(60f, 43f), TokenPoint(91f, 43f), TokenPoint(29f, 81f), TokenPoint(60f, 81f), TokenPoint(91f, 81f))),
    7 to TokenLayout(10.5f, listOf(TokenPoint(29f, 32f), TokenPoint(60f, 32f), TokenPoint(91f, 32f), TokenPoint(60f, 62f), TokenPoint(29f, 91f), TokenPoint(60f, 91f), TokenPoint(91f, 91f))),
    8 to TokenLayout(10.5f, listOf(TokenPoint(29f, 32f), TokenPoint(60f, 32f), TokenPoint(91f, 32f), TokenPoint(43f, 62f), TokenPoint(77f, 62f), TokenPoint(29f, 91f), TokenPoint(60f, 91f), TokenPoint(91f, 91f))),
    9 to TokenLayout(10.5f, listOf(TokenPoint(29f, 32f), TokenPoint(60f, 32f), TokenPoint(91f, 32f), TokenPoint(29f, 62f), TokenPoint(60f, 62f), TokenPoint(91f, 62f), TokenPoint(29f, 91f), TokenPoint(60f, 91f), TokenPoint(91f, 91f))),
    10 to TokenLayout(9.5f, listOf(TokenPoint(34f, 32f), TokenPoint(60f, 32f), TokenPoint(86f, 32f), TokenPoint(21f, 62f), TokenPoint(47f, 62f), TokenPoint(73f, 62f), TokenPoint(99f, 62f), TokenPoint(34f, 92f), TokenPoint(60f, 92f), TokenPoint(86f, 92f))),
)

fun getTokenLayout(count: Int): TokenLayout =
    TOKEN_LAYOUTS[count.coerceIn(1, 10)] ?: TOKEN_LAYOUTS.getValue(1)

fun buildTapMatchPrompts(targetName: String, soundCue: String? = null): TapMatchPrompts {
    val cleanName = targetName.trim()
    val cleanCue = soundCue?.trim().orEmpty()
    return TapMatchPrompts(
        question = "Where is the $cleanName?",
        nudge = "Let's look for the $cleanName.",
        celebration = if (cleanCue.isNotEmpty()) {
            "Yay! You found the $cleanName! $cleanCue"
        } else {
            "Yay! You found the $cleanName!"
        },
    )
}
