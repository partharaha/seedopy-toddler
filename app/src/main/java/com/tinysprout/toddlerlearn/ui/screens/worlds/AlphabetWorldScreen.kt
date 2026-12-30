package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.ALPHABET_CARDS
import com.tinysprout.toddlerlearn.model.AlphabetCard
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.LetterCaseMode
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.ui.artwork.AlphabetIllustration
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SageSeenBorder
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.util.formatAlphabetText
import com.tinysprout.toddlerlearn.util.formatLetterDisplay
import com.tinysprout.toddlerlearn.util.getNextAlphabetIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AlphabetWorldScreen(
    settings: AppSettings,
    discoveredLetters: Set<String>,
    soundEngine: ToddlerSoundEngine,
    onLetterTapped: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeIndex by remember { mutableIntStateOf(0) }
    var caseMode by remember { mutableStateOf(LetterCaseMode.BOTH) }
    var bouncingLetter by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val activeCard = ALPHABET_CARDS[activeIndex]

    fun announceCard(card: AlphabetCard, idx: Int) {
        activeIndex = idx
        bouncingLetter = card.letter
        scope.launch {
            delay(420)
            if (bouncingLetter == card.letter) bouncingLetter = null
        }
        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
        soundEngine.speakWord(card.speechPhrase, settings, languageOverride = SupportedLanguage.EN)
        onLetterTapped(card.letter)
    }

    fun stepLetter(delta: Int) {
        val nextIdx = getNextAlphabetIndex(activeIndex, delta, ALPHABET_CARDS.size)
        announceCard(ALPHABET_CARDS[nextIdx], nextIdx)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 820.dp -> 7
            maxWidth >= 560.dp -> 6
            else -> 4
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            // Case selector + explored counter
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(SoftStonePill)
                            .padding(5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        LetterCaseMode.entries.forEach { mode ->
                            val isActive = caseMode == mode
                            Surface(
                                onClick = { caseMode = mode },
                                shape = CircleShape,
                                color = if (isActive) WarmWhiteCard else Color.Transparent,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("alphabet_case_${mode.name.lowercase()}"),
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isActive) CharcoalInk else WarmGrayInk,
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.letters_explored_format, discoveredLetters.size),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MutedGrayInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }

            // Big Calm Letter Spotlight
            item(span = { GridItemSpan(columns) }) {
                val spotlightScale by animateFloatAsState(
                    targetValue = if (bouncingLetter == activeCard.letter) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
                    label = "spotlightBounce",
                )

                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = activeCard.bgTint,
                    border = BorderStroke(1.dp, LinenBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Surface(
                                onClick = { announceCard(activeCard, activeIndex) },
                                shape = RoundedCornerShape(24.dp),
                                color = WarmWhiteCard,
                                border = BorderStroke(1.dp, LinenBorderSubtle),
                                modifier = Modifier
                                    .size(124.dp)
                                    .graphicsLayer {
                                        scaleX = spotlightScale
                                        scaleY = spotlightScale
                                    }
                                    .testTag("alphabet_spotlight_image"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                    AlphabetIllustration(
                                        id = activeCard.illustrationId,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = formatLetterDisplay(activeCard.letter, activeCard.lower, caseMode),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 48.sp,
                                    lineHeight = 50.sp,
                                    color = activeCard.accentColor,
                                )
                                Text(
                                    text = formatAlphabetText(activeCard.word, caseMode),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CharcoalInk,
                                )
                                Text(
                                    text = formatAlphabetText(activeCard.phonics, caseMode),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = WarmGrayInk,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { stepLetter(-1) },
                                shape = CircleShape,
                                color = WarmWhiteCard,
                                border = BorderStroke(1.dp, LinenBorderControl),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("alphabet_prev_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = stringResource(R.string.previous_letter),
                                        tint = CharcoalInk,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }

                            Button(
                                onClick = { announceCard(activeCard, activeIndex) },
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SagePrimary,
                                    contentColor = CreamBackground,
                                ),
                                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("alphabet_say_it_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.say_it),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }

                            Surface(
                                onClick = { stepLetter(1) },
                                shape = CircleShape,
                                color = WarmWhiteCard,
                                border = BorderStroke(1.dp, LinenBorderControl),
                                modifier = Modifier
                                    .size(52.dp)
                                    .testTag("alphabet_next_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = stringResource(R.string.next_letter),
                                        tint = CharcoalInk,
                                        modifier = Modifier.size(28.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Forgiving A–Z Grid
            itemsIndexed(ALPHABET_CARDS, key = { _, card -> card.letter }) { idx, card ->
                val isActive = idx == activeIndex
                val isSeen = card.letter in discoveredLetters
                val tileScale by animateFloatAsState(
                    targetValue = if (bouncingLetter == card.letter) 1.07f else 1f,
                    animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                    label = "tileBounce_${card.letter}",
                )

                Surface(
                    onClick = { announceCard(card, idx) },
                    shape = RoundedCornerShape(20.dp),
                    color = card.bgTint,
                    border = BorderStroke(
                        width = if (isActive) 2.5.dp else 1.5.dp,
                        color = when {
                            isActive -> SagePrimary
                            isSeen -> SageSeenBorder
                            else -> LinenBorderGrid
                        },
                    ),
                    modifier = Modifier
                        .heightIn(min = 88.dp)
                        .graphicsLayer {
                            scaleX = tileScale
                            scaleY = tileScale
                        }
                        .testTag("alphabet_tile_${card.letter.lowercase()}"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = formatLetterDisplay(card.letter, card.lower, caseMode),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            lineHeight = 28.sp,
                            color = card.accentColor,
                        )
                        if (settings.showWordLabels) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatAlphabetText(card.word, caseMode),
                                style = MaterialTheme.typography.labelMedium,
                                color = WarmGrayInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}
