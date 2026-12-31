package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.painterResource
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
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.TinyGoldStarBadge
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SageSeenBorder
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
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
    var activeIndex by remember { mutableStateOf<Int?>(null) }
    var caseMode by remember { mutableStateOf(LetterCaseMode.BOTH) }
    var isCardsMode by remember { mutableStateOf(false) }
    var bouncingLetter by remember { mutableStateOf<String?>(null) }
    var burstKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val activeCard = activeIndex?.let { ALPHABET_CARDS[it] }

    fun announceCard(card: AlphabetCard, idx: Int) {
        activeIndex = idx
        bouncingLetter = card.letter
        burstKey += 1
        scope.launch {
            delay(420)
            if (bouncingLetter == card.letter) bouncingLetter = null
        }
        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
        soundEngine.speakWord(card.speechPhrase, settings, languageOverride = SupportedLanguage.EN)
        onLetterTapped(card.letter)
    }

    fun stepLetter(delta: Int) {
        val currentIdx = activeIndex
        val nextIdx = if (currentIdx == null) {
            if (delta >= 0) 0 else ALPHABET_CARDS.lastIndex
        } else {
            getNextAlphabetIndex(currentIdx, delta, ALPHABET_CARDS.size)
        }
        announceCard(ALPHABET_CARDS[nextIdx], nextIdx)
    }

    val layout = LocalAdaptiveLayout.current
    val columns = layout.alphabetColumns
    val compactVertical = layout.isTv || layout.isCompactHeight
    val tileSpacing = if (compactVertical) 10.dp else 12.dp
    val spotlightImageSize = if (compactVertical) 96.dp else 124.dp
    val tileMinHeight = if (compactVertical) 74.dp else 88.dp

    val animatedBg by animateColorAsState(
        targetValue = activeCard?.bgTint ?: WarmWhiteCard,
        animationSpec = tween(320),
        label = "alphaSpotlightBg",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Pinned case selector pills + CARDS toggle pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        shadowElevation = if (isActive) 1.5.dp else 0.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("alphabet_case_${mode.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = if (layout.isWide) 18.dp else 13.dp,
                                vertical = 10.dp,
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) CharcoalInk else WarmGrayInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            CardsModeTogglePill(
                isActive = isCardsMode,
                onClick = { isCardsMode = !isCardsMode },
                testTag = "alphabet_cards_tab",
            )
        }

        AnimatedContent(
            targetState = isCardsMode,
            transitionSpec = {
                (fadeIn(tween(160)) togetherWith fadeOut(tween(90))) using null
            },
            label = "alphabetViewMode",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { cardsActive ->
            if (cardsActive) {
                AlphabetCardsCarousel(
                    settings = settings,
                    caseMode = caseMode,
                    discoveredLetters = discoveredLetters,
                    initialIndex = activeIndex ?: 0,
                    soundEngine = soundEngine,
                    onLetterTapped = onLetterTapped,
                    onExit = { isCardsMode = false },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(tileSpacing),
                    verticalArrangement = Arrangement.spacedBy(tileSpacing),
                    modifier = Modifier.fillMaxSize(),
                ) {

        // Big Calm Letter Spotlight with sunburst halo & sparkle burst
        item(span = { GridItemSpan(columns) }) {
            val selectedCard = activeCard
            val selectedIdx = activeIndex
            val spotlightScale by animateFloatAsState(
                targetValue = if (selectedCard != null && bouncingLetter == selectedCard.letter) 1.07f else 1f,
                animationSpec = spring(dampingRatio = 0.50f, stiffness = 400f),
                label = "spotlightBounce",
            )

            val spotlightControls: @Composable () -> Unit = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = { stepLetter(-1) },
                        shape = CircleShape,
                        color = WarmWhiteCard,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, LinenBorderControl),
                        modifier = Modifier
                            .size(52.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("alphabet_prev_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_left),
                                contentDescription = stringResource(R.string.previous_letter),
                                tint = CharcoalInk,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }

                    if (selectedCard != null && selectedIdx != null) {
                        Button(
                            onClick = { announceCard(selectedCard, selectedIdx) },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SagePrimary,
                                contentColor = CreamBackground,
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("alphabet_say_it_button"),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_volume_up),
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.say_it),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }

                    Surface(
                        onClick = { stepLetter(1) },
                        shape = CircleShape,
                        color = WarmWhiteCard,
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, LinenBorderControl),
                        modifier = Modifier
                            .size(52.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("alphabet_next_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_right),
                                contentDescription = stringResource(R.string.next_letter),
                                tint = CharcoalInk,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = animatedBg,
                shadowElevation = 2.5.dp,
                border = BorderStroke(1.5.dp, LinenBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (compactVertical) 16.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(spotlightImageSize + 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selectedCard != null) {
                                SunburstHalo(
                                    tint = selectedCard.accentColor,
                                    modifier = Modifier.fillMaxSize(),
                                    alpha = 0.22f,
                                )
                            }
                            Surface(
                                onClick = {
                                    if (selectedCard != null && selectedIdx != null) {
                                        announceCard(selectedCard, selectedIdx)
                                    }
                                },
                                enabled = selectedCard != null,
                                shape = RoundedCornerShape(24.dp),
                                color = if (selectedCard != null) WarmWhiteCard else SoftStonePill,
                                shadowElevation = if (selectedCard != null) 3.dp else 0.dp,
                                border = BorderStroke(1.dp, LinenBorderSubtle),
                                modifier = Modifier
                                    .size(spotlightImageSize)
                                    .adaptiveFocusHighlight(RoundedCornerShape(24.dp))
                                    .graphicsLayer {
                                        scaleX = spotlightScale
                                        scaleY = spotlightScale
                                    }
                                    .testTag("alphabet_spotlight_image"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                                    if (selectedCard != null) {
                                        AnimatedContent(
                                            targetState = selectedCard.illustrationId,
                                            transitionSpec = {
                                                (fadeIn(tween(180)) + scaleIn(
                                                    initialScale = 0.7f,
                                                    animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
                                                )) togetherWith fadeOut(tween(100))
                                            },
                                            label = "alphaIllustSwap",
                                        ) { illustId ->
                                            AlphabetIllustration(
                                                id = illustId,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                    } else {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_touch_app),
                                            contentDescription = stringResource(R.string.alphabet_prompt_title),
                                            tint = SagePrimary.copy(alpha = 0.85f),
                                            modifier = Modifier.size(if (compactVertical) 44.dp else 54.dp),
                                        )
                                    }
                                }
                            }
                            SparkleBurstOverlay(
                                burstKey = burstKey,
                                particleCount = 14,
                                spreadFraction = 0.50f,
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (selectedCard != null) {
                                AnimatedContent(
                                    targetState = formatLetterDisplay(selectedCard.letter, selectedCard.lower, caseMode),
                                    transitionSpec = {
                                        (fadeIn(tween(160)) + scaleIn(
                                            initialScale = 0.78f,
                                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                                        )) togetherWith fadeOut(tween(90))
                                    },
                                    label = "alphaLetterPop",
                                ) { display ->
                                    Text(
                                        text = display,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (compactVertical) 42.sp else 48.sp,
                                        lineHeight = if (compactVertical) 44.sp else 50.sp,
                                        color = selectedCard.accentColor,
                                    )
                                }
                                Text(
                                    text = formatAlphabetText(selectedCard.word, caseMode),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CharcoalInk,
                                )
                                Text(
                                    text = formatAlphabetText(selectedCard.phonics, caseMode),
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                    color = WarmGrayInk,
                                )
                            } else {
                                Text(
                                    text = stringResource(R.string.alphabet_prompt_title),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CharcoalInk,
                                )
                                Text(
                                    text = stringResource(R.string.alphabet_prompt_subtitle),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = WarmGrayInk,
                                )
                            }
                        }

                        if (layout.isWide) {
                            spotlightControls()
                        }
                    }

                    if (!layout.isWide) {
                        spotlightControls()
                    }
                }
            }
        }

        // Forgiving A–Z Grid with tactile squish, star badges, & staggered entrance
        itemsIndexed(ALPHABET_CARDS, key = { _, card -> card.letter }) { idx, card ->
            val isActive = idx == activeIndex
            val isSeen = card.letter in discoveredLetters
            val tileShape = RoundedCornerShape(20.dp)
            val interactionSource = remember { MutableInteractionSource() }
            val pressScale = rememberPressScale(interactionSource, pressedScale = 0.91f)
            val tileScale by animateFloatAsState(
                targetValue = if (bouncingLetter == card.letter) 1.09f else 1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = 440f),
                label = "tileBounce_${card.letter}",
            )

            Surface(
                onClick = { announceCard(card, idx) },
                interactionSource = interactionSource,
                shape = tileShape,
                color = card.bgTint,
                shadowElevation = if (isActive) 4.dp else 1.dp,
                border = BorderStroke(
                    width = if (isActive) 2.5.dp else 1.5.dp,
                    color = when {
                        isActive -> SagePrimary
                        isSeen -> SageSeenBorder
                        else -> LinenBorderGrid
                    },
                ),
                modifier = Modifier
                    .heightIn(min = tileMinHeight)
                    .adaptiveFocusHighlight(tileShape)
                    .graphicsLayer {
                        val s = pressScale * tileScale
                        scaleX = s
                        scaleY = s
                    }
                    .testTag("alphabet_tile_${card.letter.lowercase()}"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.dp, vertical = if (compactVertical) 8.dp else 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = formatLetterDisplay(card.letter, card.lower, caseMode),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compactVertical) 24.sp else 26.sp,
                            lineHeight = if (compactVertical) 26.sp else 28.sp,
                            color = card.accentColor,
                        )
                        if (settings.showWordLabels) {
                            Spacer(modifier = Modifier.height(if (compactVertical) 2.dp else 4.dp))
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
                    if (isSeen) {
                        TinyGoldStarBadge(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .size(14.dp),
                        )
                    }
                    if (bouncingLetter == card.letter) {
                        SparkleBurstOverlay(burstKey = burstKey, particleCount = 8, spreadFraction = 0.48f)
                    }
                }
            }
        }
                }
            }
        }
    }
}

