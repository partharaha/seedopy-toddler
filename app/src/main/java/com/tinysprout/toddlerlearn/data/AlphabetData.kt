package com.tinysprout.toddlerlearn.data

import androidx.compose.ui.graphics.Color
import com.tinysprout.toddlerlearn.model.AlphabetCard

private val PALETTE = listOf(
    Color(0xFFF7E7E2) to Color(0xFFB64F3E),
    Color(0xFFE6EFF4) to Color(0xFF4A7C9B),
    Color(0xFFFAF3DC) to Color(0xFFB5842A),
    Color(0xFFE7EFE6) to Color(0xFF3F6E5B),
    Color(0xFFF4EAE0) to Color(0xFF9C6644),
    Color(0xFFEFEBF5) to Color(0xFF7D6A96),
)

private val SCALE = listOf(261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25)

private data class RawLetter(
    val letter: String,
    val word: String,
    val illustrationId: String,
)

private val RAW_LETTERS = listOf(
    RawLetter("A", "Apple", "apple"),
    RawLetter("B", "Bus", "bus"),
    RawLetter("C", "Cat", "cat"),
    RawLetter("D", "Duck", "duck"),
    RawLetter("E", "Elephant", "elephant"),
    RawLetter("F", "Frog", "frog"),
    RawLetter("G", "Grapes", "grapes"),
    RawLetter("H", "Hat", "hat"),
    RawLetter("I", "Igloo", "igloo"),
    RawLetter("J", "Juice", "juice"),
    RawLetter("K", "Kite", "kite"),
    RawLetter("L", "Leaf", "leaf"),
    RawLetter("M", "Moon", "moon"),
    RawLetter("N", "Nest", "nest"),
    RawLetter("O", "Octopus", "octopus"),
    RawLetter("P", "Puppy", "dog"),
    RawLetter("Q", "Queen", "queen"),
    RawLetter("R", "Rainbow", "rainbow"),
    RawLetter("S", "Sun", "sun"),
    RawLetter("T", "Train", "train"),
    RawLetter("U", "Umbrella", "umbrella"),
    RawLetter("V", "Van", "van"),
    RawLetter("W", "Watermelon", "watermelon"),
    RawLetter("X", "X-ray", "xray"),
    RawLetter("Y", "Yo-yo", "yoyo"),
    RawLetter("Z", "Zebra", "zebra"),
)

val ALPHABET_CARDS: List<AlphabetCard> = RAW_LETTERS.mapIndexed { idx, item ->
    val (bg, accent) = PALETTE[idx % PALETTE.size]
    val phrase = "${item.letter} is for ${item.word}"
    AlphabetCard(
        letter = item.letter,
        lower = item.letter.lowercase(),
        word = item.word,
        phonics = phrase,
        speechPhrase = "${item.letter}..... $phrase.",
        illustrationId = item.illustrationId,
        bgTint = bg,
        accentColor = accent,
        noteFreq = SCALE[idx % SCALE.size],
    )
}
