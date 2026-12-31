package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.WORD_CARDS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.WordCard
import com.tinysprout.toddlerlearn.model.WordCategory
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun FirstWordsWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onWordTapped: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var category by remember { mutableStateOf(WordCategory.ALL) }
    var activeCard by remember { mutableStateOf<WordCard?>(null) }
    var expandedCard by remember { mutableStateOf<WordCard?>(null) }
    var bouncingId by remember { mutableStateOf<String?>(null) }
    var burstKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    val visibleCards = remember(category) {
        if (category == WordCategory.ALL) WORD_CARDS
        else WORD_CARDS.filter { it.category == category }
    }

    fun playCardSpeech(card: WordCard) {
        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
        soundEngine.speakWord(card.speechLine.pick(settings.language), settings)
    }

    fun handleTap(card: WordCard) {
        activeCard = card
        expandedCard = card
        bouncingId = card.id
        burstKey += 1
        scope.launch {
            delay(430)
            if (bouncingId == card.id) bouncingId = null
        }
        playCardSpeech(card)
        onWordTapped(card.id)
    }

    fun stepExpanded(delta: Int) {
        val current = expandedCard ?: return
        val idx = visibleCards.indexOfFirst { it.id == current.id }.takeIf { it >= 0 } ?: 0
        val nextIdx = ((idx + delta) % visibleCards.size + visibleCards.size) % visibleCards.size
        val next = visibleCards[nextIdx]
        activeCard = next
        expandedCard = next
        burstKey += 1
        playCardSpeech(next)
        onWordTapped(next.id)
    }

    val layout = LocalAdaptiveLayout.current
    val columns = layout.wordsColumns
    val compactVertical = layout.isTv || layout.isCompactHeight
    val showSayItLabel = layout.availableWidth >= 420.dp
    val tileMinHeight = if (compactVertical) 136.dp else 158.dp
    val tileArtSize = if (compactVertical) 70.dp else 84.dp

    val animatedBannerBg by animateColorAsState(
        targetValue = activeCard?.bgTint ?: WarmWhiteCard,
        animationSpec = tween(320),
        label = "wordBannerBg",
    )

    Box(modifier = modifier.fillMaxSize()) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        modifier = Modifier.fillMaxSize(),
    ) {
        // Category filter pills
        item(span = { GridItemSpan(columns) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WordCategory.entries.forEach { cat ->
                    val isActive = category == cat
                    val pillColor by animateColorAsState(
                        targetValue = if (isActive) SagePrimary else SoftStonePill,
                        animationSpec = tween(220),
                        label = "catPill_${cat.name}",
                    )
                    Surface(
                        onClick = {
                            category = cat
                            activeCard = null
                        },
                        shape = CircleShape,
                        color = pillColor,
                        shadowElevation = if (isActive) 2.dp else 0.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("words_cat_${cat.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = cat.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) CreamBackground else StoneInk,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Spotlight Banner with rotating sunburst & watercolor tint transition
        item(span = { GridItemSpan(columns) }) {
            val selectedWord = activeCard
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = animatedBannerBg,
                shadowElevation = 2.dp,
                border = BorderStroke(1.5.dp, LinenBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (compactVertical) 14.dp else 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier.size(if (compactVertical) 88.dp else 100.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selectedWord != null) {
                            SunburstHalo(
                                tint = selectedWord.accentColor,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.20f,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = if (selectedWord != null) WarmWhiteCard else SoftStonePill,
                            shadowElevation = if (selectedWord != null) 2.dp else 0.dp,
                            border = BorderStroke(1.dp, LinenBorderSubtle),
                            modifier = Modifier.size(if (compactVertical) 80.dp else 90.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(10.dp)) {
                                if (selectedWord != null) {
                                    AnimatedContent(
                                        targetState = selectedWord.id,
                                        transitionSpec = {
                                            (fadeIn(tween(180)) + scaleIn(
                                                initialScale = 0.72f,
                                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                                            )) togetherWith fadeOut(tween(110))
                                        },
                                        label = "wordSpotlightSwap",
                                    ) { id ->
                                        WordIllustration(id = id, modifier = Modifier.fillMaxSize())
                                    }
                                } else {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_touch_app),
                                        contentDescription = stringResource(R.string.words_prompt_title),
                                        tint = SagePrimary.copy(alpha = 0.85f),
                                        modifier = Modifier.size(if (compactVertical) 38.dp else 44.dp),
                                    )
                                }
                            }
                        }
                        SparkleBurstOverlay(burstKey = burstKey, particleCount = 10, spreadFraction = 0.48f)
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (selectedWord != null) {
                            Text(
                                text = selectedWord.label.pick(settings.language),
                                style = MaterialTheme.typography.headlineLarge,
                                color = CharcoalInk,
                            )
                            Text(
                                text = selectedWord.soundCue.pick(settings.language),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                color = selectedWord.accentColor,
                            )
                            if (settings.language != SupportedLanguage.EN) {
                                Text(
                                    text = "English: ${selectedWord.label.en}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrayInk,
                                )
                            }
                        } else {
                            Text(
                                text = stringResource(R.string.words_prompt_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = CharcoalInk,
                            )
                            Text(
                                text = stringResource(R.string.words_prompt_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedGrayInk,
                            )
                        }
                    }

                    if (selectedWord != null) {
                        Surface(
                            onClick = { handleTap(selectedWord) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("words_say_it_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (showSayItLabel) 16.dp else 15.dp,
                                    vertical = 14.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_volume_up),
                                    contentDescription = stringResource(R.string.say_it),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(22.dp),
                                )
                                if (showSayItLabel) {
                                    Text(
                                        text = stringResource(R.string.say_it),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CharcoalInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Forgiving Word Grid with tactile squish & staggered entrance
        itemsIndexed(visibleCards, key = { _, card -> card.id }) { idx, card ->
            val isSelected = activeCard?.id == card.id
            val cardShape = RoundedCornerShape(24.dp)
            val interactionSource = remember { MutableInteractionSource() }
            val pressScale = rememberPressScale(interactionSource, pressedScale = 0.93f)
            val bounceScale by animateFloatAsState(
                targetValue = if (bouncingId == card.id) 1.07f else 1f,
                animationSpec = spring(dampingRatio = 0.50f, stiffness = 420f),
                label = "wordBounce_${card.id}",
            )

            Surface(
                onClick = { handleTap(card) },
                interactionSource = interactionSource,
                shape = cardShape,
                color = card.bgTint,
                shadowElevation = if (isSelected) 4.dp else 1.5.dp,
                border = BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.5.dp,
                    color = if (isSelected) SagePrimary else LinenBorderGrid,
                ),
                modifier = Modifier
                    .heightIn(min = tileMinHeight)
                    .staggeredEntrance(index = idx, triggerKey = category, baseDelayMs = 28, maxDelayMs = 220)
                    .adaptiveFocusHighlight(cardShape)
                    .graphicsLayer {
                        val s = pressScale * bounceScale
                        scaleX = s
                        scaleY = s
                    }
                    .testTag("word_card_${card.id}"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (compactVertical) 12.dp else 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        WordIllustration(
                            id = card.id,
                            modifier = Modifier.size(tileArtSize),
                        )
                        if (settings.showWordLabels) {
                            Spacer(modifier = Modifier.height(if (compactVertical) 8.dp else 10.dp))
                            Text(
                                text = card.label.pick(settings.language),
                                style = MaterialTheme.typography.titleLarge,
                                color = CharcoalInk,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    if (bouncingId == card.id) {
                        SparkleBurstOverlay(burstKey = burstKey, particleCount = 10, spreadFraction = 0.44f)
                    }
                }
            }
        }
    }

    AnimatedVisibility(
        visible = expandedCard != null,
        enter = fadeIn(tween(180)) + scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = 360f),
        ),
        exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.92f, animationSpec = tween(150)),
    ) {
        expandedCard?.let { card ->
            FirstWordExpandedOverlay(
                card = card,
                settings = settings,
                onReplaySound = { playCardSpeech(card) },
                onStep = ::stepExpanded,
                onDismiss = { expandedCard = null },
            )
        }
    }
    }
}
