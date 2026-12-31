package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.ALPHABET_CARDS
import com.tinysprout.toddlerlearn.data.NUMBER_WORDS
import com.tinysprout.toddlerlearn.model.AlphabetCard
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.CountingTokenStyle
import com.tinysprout.toddlerlearn.model.LetterCaseMode
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.ui.artwork.AlphabetIllustration
import com.tinysprout.toddlerlearn.ui.artwork.withViewBox
import com.tinysprout.toddlerlearn.ui.components.PLAYFUL_SPARK_PALETTE
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.TinyGoldStarBadge
import com.tinysprout.toddlerlearn.ui.components.drawSparkleStar
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.theme.AppleRed
import com.tinysprout.toddlerlearn.ui.theme.BeadColors
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSoft
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import com.tinysprout.toddlerlearn.util.formatAlphabetText
import com.tinysprout.toddlerlearn.util.getTokenLayout
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val NUMBER_CARD_SCALE_NOTES =
    listOf(261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25, 587.33, 659.25)

/**
 * Computes the largest font size that safely fits [text] inside [maxWidth] x [maxHeight]
 * while preserving cushion for continuous playful bouncing and tilting.
 */
@Composable
private fun rememberMaxFitFontSize(
    text: String,
    maxWidth: Dp,
    maxHeight: Dp,
    widthFillFraction: Float = 0.88f,
    heightFillFraction: Float = 0.80f,
): TextUnit {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(text, maxWidth, maxHeight, density, widthFillFraction, heightFillFraction) {
        val refSp = 100f
        val result = measurer.measure(
            text = text,
            style = TextStyle(
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = refSp.sp,
                lineHeight = (refSp * 1.02f).sp,
            ),
            maxLines = 1,
            softWrap = false,
        )
        val measuredW = result.size.width.coerceAtLeast(1)
        val measuredH = result.size.height.coerceAtLeast(1)
        val targetW = with(density) { (maxWidth * widthFillFraction).toPx() }.coerceAtLeast(1f)
        val targetH = with(density) { (maxHeight * heightFillFraction).toPx() }.coerceAtLeast(1f)
        val scale = minOf(targetW / measuredW, targetH / measuredH)
        (refSp * scale).coerceIn(72f, 460f).sp
    }
}

private data class AmbientParticle(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val driftDp: Float,
    val phaseOffset: Float,
    val speedMult: Int,
    val isStar: Boolean,
    val colorIndex: Int,
)

/**
 * Continuous never-ending twinkling stars & floating pastel dots framing each flashcard
 * so the card feels lively and magical the entire time a toddler looks at it.
 */
@Composable
private fun CardAmbientSparkles(
    accent: Color,
    seed: Int,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!isActive) return
    val particles = remember(seed) {
        val rng = Random(seed * 97 + 13)
        List(14) { idx ->
            val edgeAngle = (idx.toFloat() / 14f) * 2f * PI.toFloat()
            val dist = if (idx % 2 == 0) 0.41f + rng.nextFloat() * 0.06f else 0.34f + rng.nextFloat() * 0.11f
            AmbientParticle(
                xFrac = (0.5f + cos(edgeAngle) * dist).coerceIn(0.06f, 0.94f),
                yFrac = (0.5f + sin(edgeAngle) * dist).coerceIn(0.08f, 0.92f),
                radiusDp = if (idx % 2 == 0) 8f + rng.nextFloat() * 6f else 4.5f + rng.nextFloat() * 4f,
                driftDp = 6f + rng.nextFloat() * 10f,
                phaseOffset = rng.nextFloat() * 2f * PI.toFloat(),
                speedMult = if (idx % 3 == 0) 2 else 1,
                isStar = idx % 2 == 0,
                colorIndex = idx,
            )
        }
    }
    val palette = remember(accent) { listOf(accent) + PLAYFUL_SPARK_PALETTE }

    val infinite = rememberInfiniteTransition(label = "cardSparkles_$seed")
    val phaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7_500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "cardSparklePhase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val phase = phaseState.value
        val d = density
        particles.forEach { p ->
            val wave = (sin(phase * p.speedMult + p.phaseOffset) + 1f) * 0.5f
            val cx = size.width * p.xFrac + sin(phase + p.phaseOffset) * p.driftDp * d * 0.65f
            val cy = size.height * p.yFrac + cos(phase * p.speedMult + p.phaseOffset) * p.driftDp * d
            val alpha = 0.24f + 0.58f * wave
            val r = p.radiusDp * d * (0.72f + 0.45f * wave)
            val color = palette[p.colorIndex % palette.size].copy(alpha = alpha)
            if (p.isStar) {
                drawSparkleStar(Offset(cx, cy), r, color)
            } else {
                drawCircle(color = color, radius = r * 0.72f, center = Offset(cx, cy))
            }
        }
    }
}

/**
 * Endless playful hero animation phase read exclusively inside GPU graphicsLayer
 * so letters, numbers, and illustrations animate smoothly at 60/120fps with zero recompositions.
 */
@Composable
private fun rememberContinuousHeroPhase(
    label: String,
    periodMs: Int,
    isActive: Boolean,
): State<Float> {
    if (!isActive) return remember { mutableFloatStateOf(0f) }
    val infinite = rememberInfiniteTransition(label = label)
    return infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = periodMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "${label}_phase",
    )
}

private fun Modifier.continuousHeroMotion(
    phaseState: State<Float>,
    floatDp: Float,
    tiltDeg: Float,
    bounceAmp: Float,
): Modifier = this.graphicsLayer {
    val t = phaseState.value
    val bob = sin(t)
    val sway = sin(t * 0.5f + 0.7f)
    val breath = abs(sin(t))
    translationY = -bob * floatDp * density
    rotationZ = sway * tiltDeg
    scaleX = 1f + breath * bounceAmp - bob * 0.015f
    scaleY = 1f + breath * bounceAmp + bob * 0.02f
}

/**
 * Toggle pill placed directly beside the existing Alphabet / Numbers mode pills.
 * Displays "CARDS" and shows an active close cue when Cards carousel mode is open.
 */
@Composable
fun CardsModeTogglePill(
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isActive) SagePrimary else SoftStonePill,
        animationSpec = tween(220),
        label = "cardsPillBg",
    )
    val contentColor by animateColorAsState(
        targetValue = if (isActive) CreamBackground else CharcoalInk,
        animationSpec = tween(220),
        label = "cardsPillInk",
    )
    val exitDescription = stringResource(R.string.card_exit_cards)
    val layout = LocalAdaptiveLayout.current

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = bgColor,
        shadowElevation = if (isActive) 2.5.dp else 0.dp,
        border = if (isActive) null else BorderStroke(1.dp, LinenBorderControl),
        modifier = modifier
            .heightIn(min = 48.dp)
            .adaptiveFocusHighlight(CircleShape)
            .then(
                if (isActive) {
                    Modifier.semantics { contentDescription = exitDescription }
                } else {
                    Modifier
                },
            )
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (layout.isWide) 18.dp else 13.dp,
                vertical = 10.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_style),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.cards_tab),
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
            )
            if (isActive) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_close),
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.9f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/**
 * Shared wooden-bead / apple Canvas renderer used by both the Counting grid tiles
 * and the full-screen Counting flashcard carousel backs.
 */
@Composable
fun CountTokensCanvas(
    num: Int,
    tokenStyle: CountingTokenStyle,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val layout = remember(num) { getTokenLayout(num) }
    Canvas(modifier = modifier) {
        withViewBox(120f, 120f) {
            val r = layout.radius
            val shadowColor = Color(0xFF292524).copy(alpha = 0.12f)
            layout.points.forEach { pt ->
                if (tokenStyle == CountingTokenStyle.BEADS) {
                    drawOval(
                        color = shadowColor,
                        topLeft = Offset(pt.x - r * 0.85f, pt.y + r * 0.62f),
                        size = Size(r * 1.7f, r * 0.44f),
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.25f),
                                accent,
                                Color.Black.copy(alpha = 0.12f),
                            ),
                            center = Offset(pt.x - r * 0.3f, pt.y - r * 0.3f),
                            radius = r * 1.45f,
                        ),
                        radius = r,
                        center = Offset(pt.x, pt.y),
                    )
                    drawCircle(accent.copy(alpha = 0.55f), r, Offset(pt.x, pt.y))
                    rotate(-24f, pivot = Offset(pt.x - r * 0.28f, pt.y - r * 0.3f)) {
                        drawOval(
                            color = WarmWhiteCard.copy(alpha = 0.42f),
                            topLeft = Offset(pt.x - r * 0.64f, pt.y - r * 0.54f),
                            size = Size(r * 0.72f, r * 0.42f),
                        )
                    }
                    drawCircle(Color(0xFF3B2E26).copy(alpha = 0.26f), r * 0.24f, Offset(pt.x, pt.y))
                } else {
                    drawOval(
                        color = shadowColor,
                        topLeft = Offset(pt.x - r * 0.8f, pt.y + r * 0.66f),
                        size = Size(r * 1.6f, r * 0.40f),
                    )
                    val stem = Path().apply {
                        moveTo(pt.x, pt.y - r * 0.85f)
                        quadraticTo(
                            pt.x + r * 0.14f,
                            pt.y - r * 1.25f,
                            pt.x + r * 0.32f,
                            pt.y - r * 1.32f,
                        )
                    }
                    drawPath(
                        stem,
                        Color(0xFF6E4F3A),
                        style = Stroke(maxOf(1.8f, r * 0.18f), cap = StrokeCap.Round),
                    )
                    rotate(-22f, pivot = Offset(pt.x + r * 0.38f, pt.y - r * 1.08f)) {
                        drawOval(
                            color = Color(0xFF5D8C63),
                            topLeft = Offset(pt.x + r * 0.04f, pt.y - r * 1.25f),
                            size = Size(r * 0.68f, r * 0.34f),
                        )
                    }
                    drawCircle(AppleRed, r, Offset(pt.x, pt.y))
                    rotate(-24f, pivot = Offset(pt.x - r * 0.3f, pt.y - r * 0.28f)) {
                        drawOval(
                            color = WarmWhiteCard.copy(alpha = 0.38f),
                            topLeft = Offset(pt.x - r * 0.58f, pt.y - r * 0.46f),
                            size = Size(r * 0.58f, r * 0.34f),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen swipeable Alphabet flashcard carousel (A..Z).
 * - Front shows a giant letter filling as much of the card as possible and speaks only the letter name (e.g., "A").
 * - Tap flips the card in 3D to reveal the oversized animated illustration + word and plays the bundled phrase ("A... A is for Apple.").
 * - Continuous ambient sparkles, rotating sunburst halo, and joyful motion never stop.
 * - Left button is absent on A (first card); Right button is absent on Z (last card).
 */
@Composable
fun AlphabetCardsCarousel(
    settings: AppSettings,
    caseMode: LetterCaseMode,
    discoveredLetters: Set<String>,
    initialIndex: Int,
    soundEngine: ToddlerSoundEngine,
    onLetterTapped: (String) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onExit)

    val safeInitial = initialIndex.coerceIn(0, ALPHABET_CARDS.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { ALPHABET_CARDS.size })
    var flippedPage by remember { mutableStateOf<Int?>(null) }
    var burstKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val layout = LocalAdaptiveLayout.current
    val compactVertical = layout.isTv || layout.isCompactHeight

    DisposableEffect(Unit) {
        onDispose { soundEngine.stopSpeech() }
    }

    LaunchedEffect(pagerState.settledPage) {
        val page = pagerState.settledPage
        flippedPage = null
        val card = ALPHABET_CARDS[page]
        delay(180L)
        soundEngine.speakWord(card.letter, settings, languageOverride = SupportedLanguage.EN)
    }

    val currentPage = pagerState.currentPage
    val currentCard = ALPHABET_CARDS[currentPage]

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(if (compactVertical) 8.dp else 10.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            contentPadding = PaddingValues(horizontal = if (layout.isWide) 18.dp else 2.dp),
            pageSpacing = if (layout.isWide) 14.dp else 8.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            val card = ALPHABET_CARDS[page]
            val isFlipped = flippedPage == page
            val isSeen = card.letter in discoveredLetters
            val isCurrentPage = page == pagerState.currentPage
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val focusFactor = (1f - abs(pageOffset)).coerceIn(0f, 1f)

            AlphabetFlashcard(
                card = card,
                caseMode = caseMode,
                isFlipped = isFlipped,
                isSeen = isSeen,
                isCurrentPage = isCurrentPage,
                burstKey = if (page == pagerState.settledPage) burstKey else 0,
                onFlipToggle = {
                    val nextFlipped = !isFlipped
                    flippedPage = if (nextFlipped) page else null
                    if (nextFlipped) {
                        burstKey += 1
                        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
                        soundEngine.speakWord(card.speechPhrase, settings, languageOverride = SupportedLanguage.EN)
                        onLetterTapped(card.letter)
                    } else {
                        soundEngine.playChime(card.noteFreq * 0.85, settings.soundEnabled, 0.18)
                        soundEngine.speakWord(card.letter, settings, languageOverride = SupportedLanguage.EN)
                    }
                },
                onReplay = {
                    if (isFlipped) {
                        burstKey += 1
                        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
                        soundEngine.speakWord(card.speechPhrase, settings, languageOverride = SupportedLanguage.EN)
                    } else {
                        soundEngine.playChime(card.noteFreq, settings.soundEnabled)
                        soundEngine.speakWord(card.letter, settings, languageOverride = SupportedLanguage.EN)
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 0.93f + 0.07f * focusFactor
                        scaleX = s
                        scaleY = s
                        alpha = 0.65f + 0.35f * focusFactor
                    },
            )
        }

        CarouselNavBar(
            canGoPrev = currentPage > 0,
            canGoNext = currentPage < ALPHABET_CARDS.lastIndex,
            currentIndex = currentPage,
            totalCount = ALPHABET_CARDS.size,
            accentColor = currentCard.accentColor,
            prevContentDescription = stringResource(R.string.previous_letter),
            nextContentDescription = stringResource(R.string.next_letter),
            prevTestTag = "alphabet_cards_prev_button",
            nextTestTag = "alphabet_cards_next_button",
            counterTestTag = "alphabet_cards_counter",
            showDots = false,
            dotColors = emptyList(),
            onPrev = {
                scope.launch { pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0)) }
            },
            onNext = {
                scope.launch { pagerState.animateScrollToPage((currentPage + 1).coerceAtMost(ALPHABET_CARDS.lastIndex)) }
            },
        )
    }
}

@Composable
private fun AlphabetFlashcard(
    card: AlphabetCard,
    caseMode: LetterCaseMode,
    isFlipped: Boolean,
    isSeen: Boolean,
    isCurrentPage: Boolean,
    burstKey: Int,
    onFlipToggle: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(480, easing = flipEase),
        label = "alphaCardFlip_${card.letter}",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.97f)
    val density = LocalDensity.current.density
    val showBack = rotation > 90f
    val cardShape = RoundedCornerShape(32.dp)
    val letterDisplay = if (caseMode == LetterCaseMode.LOWER) card.lower else card.letter
    val heroPhaseState = rememberContinuousHeroPhase(
        label = "alphaHero_${card.letter}",
        periodMs = if (showBack) 2_100 else 2_500,
        isActive = isCurrentPage,
    )
    val sparkleSeed = remember(card.letter) { card.letter[0].code }

    Box(modifier = modifier) {
        Surface(
            onClick = onFlipToggle,
            interactionSource = interactionSource,
            shape = cardShape,
            color = if (showBack) WarmWhiteCard else card.bgTint,
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = if (showBack) 3.dp else 2.5.dp,
                color = if (showBack) card.accentColor else card.accentColor.copy(alpha = 0.34f),
            ),
            modifier = Modifier
                .fillMaxSize()
                .adaptiveFocusHighlight(cardShape)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    rotationY = rotation
                    cameraDistance = 16f * density
                }
                .testTag(
                    if (showBack) {
                        "alphabet_card_back_${card.letter.lowercase()}"
                    } else {
                        "alphabet_card_front_${card.letter.lowercase()}"
                    },
                ),
        ) {
            if (!showBack) {
                // FRONT: Maximized letter filling the card area with endless sunburst, sparkles & bounce
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    val letterAreaHeight = (maxHeight - 86.dp).coerceAtLeast(120.dp)
                    val letterSp = rememberMaxFitFontSize(
                        text = letterDisplay,
                        maxWidth = maxWidth,
                        maxHeight = letterAreaHeight,
                        widthFillFraction = 0.90f,
                        heightFillFraction = 0.86f,
                    )

                    if (isCurrentPage) {
                        SunburstHalo(
                            tint = card.accentColor,
                            rayCount = 14,
                            alpha = 0.24f,
                            durationMs = 14_000,
                            modifier = Modifier
                                .size(maxOf(maxWidth, maxHeight) * 1.05f)
                                .align(Alignment.Center),
                        )
                    }

                    CardAmbientSparkles(
                        accent = card.accentColor,
                        seed = sparkleSeed,
                        isActive = isCurrentPage,
                        modifier = Modifier.fillMaxSize(),
                    )

                    if (isSeen) {
                        TinyGoldStarBadge(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(6.dp)
                                .size(30.dp),
                        )
                    }

                    CardReplayButton(
                        tint = card.accentColor,
                        onClick = onReplay,
                        testTag = "alphabet_cards_say_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 42.dp, bottom = 42.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = letterDisplay,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = letterSp,
                            lineHeight = letterSp,
                            color = card.accentColor,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.continuousHeroMotion(
                                phaseState = heroPhaseState,
                                floatDp = 9f,
                                tiltDeg = 4.2f,
                                bounceAmp = 0.048f,
                            ),
                        )
                    }

                    FlipHintPill(
                        text = stringResource(R.string.tap_to_flip),
                        tint = card.accentColor,
                        isActive = isCurrentPage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp),
                    )
                }
            } else {
                // BACK: Oversized animated illustration filling nearly the entire card area
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    val minDim = minOf(maxWidth, maxHeight)
                    val useWideLayout = maxWidth > maxHeight * 1.18f && maxWidth >= 500.dp

                    CardAmbientSparkles(
                        accent = card.accentColor,
                        seed = sparkleSeed + 100,
                        isActive = isCurrentPage,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Surface(
                        shape = CircleShape,
                        color = card.bgTint,
                        border = BorderStroke(1.5.dp, card.accentColor.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(2.dp),
                    ) {
                        Text(
                            text = letterDisplay,
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = card.accentColor,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    CardReplayButton(
                        tint = card.accentColor,
                        onClick = onReplay,
                        testTag = "alphabet_cards_say_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                    )

                    if (useWideLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 42.dp, bottom = 38.dp, start = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isCurrentPage) {
                                    SunburstHalo(
                                        tint = card.accentColor,
                                        rayCount = 14,
                                        alpha = 0.26f,
                                        durationMs = 14_000,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                AlphabetIllustration(
                                    id = card.illustrationId,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                        .continuousHeroMotion(
                                            phaseState = heroPhaseState,
                                            floatDp = 12f,
                                            tiltDeg = 6.5f,
                                            bounceAmp = 0.06f,
                                        ),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(0.7f),
                            ) {
                                Text(
                                    text = formatAlphabetText(card.word, caseMode),
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (minDim.value * 0.14f).coerceIn(32f, 58f).sp,
                                    color = CharcoalInk,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = formatAlphabetText(card.phonics, caseMode),
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Medium),
                                    color = WarmGrayInk,
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 44.dp, bottom = 44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isCurrentPage) {
                                    SunburstHalo(
                                        tint = card.accentColor,
                                        rayCount = 14,
                                        alpha = 0.26f,
                                        durationMs = 14_000,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                AlphabetIllustration(
                                    id = card.illustrationId,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .continuousHeroMotion(
                                            phaseState = heroPhaseState,
                                            floatDp = 12f,
                                            tiltDeg = 6.5f,
                                            bounceAmp = 0.06f,
                                        ),
                                )
                            }
                            Text(
                                text = formatAlphabetText(card.word, caseMode),
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (minDim.value * 0.13f).coerceIn(34f, 58f).sp,
                                lineHeight = (minDim.value * 0.14f).coerceIn(36f, 62f).sp,
                                color = CharcoalInk,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = formatAlphabetText(card.phonics, caseMode),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                                color = WarmGrayInk,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    FlipHintPill(
                        text = stringResource(R.string.tap_to_flip_back),
                        tint = MutedGrayInk,
                        isActive = isCurrentPage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp),
                    )
                }
            }
        }

        SparkleBurstOverlay(
            burstKey = burstKey,
            particleCount = 20,
            spreadFraction = 0.52f,
            durationMs = 780,
            modifier = Modifier.matchParentSize(),
        )
    }
}

/**
 * Full-screen swipeable Numbers flashcard carousel (1..10).
 * - Front shows a giant numeral filling as much of the card as possible and speaks the number word ("One" .. "Ten").
 * - Tap flips the card in 3D to display oversized animated Wooden Beads or Apples and replays the note + voiceover.
 * - Continuous ambient sparkles, rotating sunburst halo, and joyful motion never stop.
 * - Left button is absent on 1 (first card); Right button is absent on 10 (last card).
 */
@Composable
fun CountingCardsCarousel(
    settings: AppSettings,
    tokenStyle: CountingTokenStyle,
    initialNumber: Int,
    soundEngine: ToddlerSoundEngine,
    onCountChange: (Int) -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onExit)

    val maxCount = 10
    val words = NUMBER_WORDS[settings.language] ?: NUMBER_WORDS.values.first()
    val safeInitial = (initialNumber - 1).coerceIn(0, maxCount - 1)
    val pagerState = rememberPagerState(initialPage = safeInitial, pageCount = { maxCount })
    var flippedPage by remember { mutableStateOf<Int?>(null) }
    var burstKey by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val layout = LocalAdaptiveLayout.current
    val compactVertical = layout.isTv || layout.isCompactHeight

    DisposableEffect(Unit) {
        onDispose { soundEngine.stopSpeech() }
    }

    LaunchedEffect(pagerState.settledPage) {
        val page = pagerState.settledPage
        val num = page + 1
        flippedPage = null
        delay(180L)
        soundEngine.speakWord(words[num], settings)
    }

    val currentPage = pagerState.currentPage
    val currentNum = currentPage + 1
    val currentAccent = if (tokenStyle == CountingTokenStyle.BEADS) {
        BeadColors[currentNum - 1]
    } else {
        AppleRed
    }
    val dotPalette = remember(tokenStyle) {
        List(maxCount) { i ->
            if (tokenStyle == CountingTokenStyle.BEADS) BeadColors[i] else AppleRed
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(if (compactVertical) 8.dp else 10.dp),
    ) {
        HorizontalPager(
            state = pagerState,
            beyondViewportPageCount = 0,
            contentPadding = PaddingValues(horizontal = if (layout.isWide) 18.dp else 2.dp),
            pageSpacing = if (layout.isWide) 14.dp else 8.dp,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { page ->
            val num = page + 1
            val accent = if (tokenStyle == CountingTokenStyle.BEADS) {
                BeadColors[num - 1]
            } else {
                AppleRed
            }
            val isFlipped = flippedPage == page
            val isCurrentPage = page == pagerState.currentPage
            val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
            val focusFactor = (1f - abs(pageOffset)).coerceIn(0f, 1f)

            CountingFlashcard(
                num = num,
                wordLabel = if (num == maxCount) {
                    stringResource(R.string.hooray_suffix, words[num])
                } else {
                    words[num]
                },
                tokenStyle = tokenStyle,
                accent = accent,
                isFlipped = isFlipped,
                isCurrentPage = isCurrentPage,
                burstKey = if (page == pagerState.settledPage) burstKey else 0,
                onFlipToggle = {
                    val nextFlipped = !isFlipped
                    flippedPage = if (nextFlipped) page else null
                    if (nextFlipped) {
                        burstKey += 1
                        if (num == maxCount) {
                            soundEngine.playGentleCelebration(settings.soundEnabled)
                        } else {
                            soundEngine.playChime(NUMBER_CARD_SCALE_NOTES[num - 1], settings.soundEnabled)
                        }
                        soundEngine.speakWord(words[num], settings)
                        onCountChange(num)
                    } else {
                        soundEngine.playChime(NUMBER_CARD_SCALE_NOTES[num - 1] * 0.85, settings.soundEnabled, 0.18)
                        soundEngine.speakWord(words[num], settings)
                    }
                },
                onReplay = {
                    if (isFlipped && num == maxCount) {
                        burstKey += 1
                        soundEngine.playGentleCelebration(settings.soundEnabled)
                    } else {
                        soundEngine.playChime(NUMBER_CARD_SCALE_NOTES[num - 1], settings.soundEnabled)
                    }
                    soundEngine.speakWord(words[num], settings)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val s = 0.93f + 0.07f * focusFactor
                        scaleX = s
                        scaleY = s
                        alpha = 0.65f + 0.35f * focusFactor
                    },
            )
        }

        CarouselNavBar(
            canGoPrev = currentPage > 0,
            canGoNext = currentPage < maxCount - 1,
            currentIndex = currentPage,
            totalCount = maxCount,
            accentColor = currentAccent,
            prevContentDescription = stringResource(R.string.previous_number),
            nextContentDescription = stringResource(R.string.next_number),
            prevTestTag = "counting_cards_prev_button",
            nextTestTag = "counting_cards_next_button",
            counterTestTag = "counting_cards_counter",
            showDots = true,
            dotColors = dotPalette,
            onPrev = {
                scope.launch { pagerState.animateScrollToPage((currentPage - 1).coerceAtLeast(0)) }
            },
            onNext = {
                scope.launch { pagerState.animateScrollToPage((currentPage + 1).coerceAtMost(maxCount - 1)) }
            },
        )
    }
}

@Composable
private fun CountingFlashcard(
    num: Int,
    wordLabel: String,
    tokenStyle: CountingTokenStyle,
    accent: Color,
    isFlipped: Boolean,
    isCurrentPage: Boolean,
    burstKey: Int,
    onFlipToggle: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(480, easing = flipEase),
        label = "countCardFlip_$num",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.97f)
    val density = LocalDensity.current.density
    val showBack = rotation > 90f
    val cardShape = RoundedCornerShape(32.dp)
    val heroPhaseState = rememberContinuousHeroPhase(
        label = "countHero_$num",
        periodMs = if (showBack) 2_150 else 2_500,
        isActive = isCurrentPage,
    )
    val softTint = remember(accent) {
        Color(
            red = WarmWhiteCard.red + (accent.red - WarmWhiteCard.red) * 0.14f,
            green = WarmWhiteCard.green + (accent.green - WarmWhiteCard.green) * 0.14f,
            blue = WarmWhiteCard.blue + (accent.blue - WarmWhiteCard.blue) * 0.14f,
            alpha = 1f,
        )
    }

    Box(modifier = modifier) {
        Surface(
            onClick = onFlipToggle,
            interactionSource = interactionSource,
            shape = cardShape,
            color = if (showBack) WarmWhiteCard else softTint,
            shadowElevation = 6.dp,
            border = BorderStroke(
                width = if (showBack) 3.dp else 2.5.dp,
                color = if (showBack) accent else accent.copy(alpha = 0.34f),
            ),
            modifier = Modifier
                .fillMaxSize()
                .adaptiveFocusHighlight(cardShape)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                    rotationY = rotation
                    cameraDistance = 16f * density
                }
                .testTag(
                    if (showBack) "counting_card_back_$num" else "counting_card_front_$num",
                ),
        ) {
            if (!showBack) {
                // FRONT: Maximized numeral filling the card area with endless sunburst, sparkles & bounce
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                ) {
                    val numAreaHeight = (maxHeight - 86.dp).coerceAtLeast(120.dp)
                    val numSp = rememberMaxFitFontSize(
                        text = num.toString(),
                        maxWidth = maxWidth,
                        maxHeight = numAreaHeight,
                        widthFillFraction = 0.90f,
                        heightFillFraction = 0.86f,
                    )

                    if (isCurrentPage) {
                        SunburstHalo(
                            tint = accent,
                            rayCount = 14,
                            alpha = 0.24f,
                            durationMs = 14_000,
                            modifier = Modifier
                                .size(maxOf(maxWidth, maxHeight) * 1.05f)
                                .align(Alignment.Center),
                        )
                    }

                    CardAmbientSparkles(
                        accent = accent,
                        seed = num * 7 + 3,
                        isActive = isCurrentPage,
                        modifier = Modifier.fillMaxSize(),
                    )

                    CardReplayButton(
                        tint = accent,
                        onClick = onReplay,
                        testTag = "counting_cards_say_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 42.dp, bottom = 42.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = num.toString(),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = numSp,
                            lineHeight = numSp,
                            color = accent,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.continuousHeroMotion(
                                phaseState = heroPhaseState,
                                floatDp = 9f,
                                tiltDeg = 4.2f,
                                bounceAmp = 0.048f,
                            ),
                        )
                    }

                    FlipHintPill(
                        text = stringResource(R.string.tap_to_flip),
                        tint = accent,
                        isActive = isCurrentPage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp),
                    )
                }
            } else {
                // BACK: Oversized animated Wooden Beads / Apples filling nearly the entire card area
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationY = 180f }
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    val minDim = minOf(maxWidth, maxHeight)
                    val useWideLayout = maxWidth > maxHeight * 1.18f && maxWidth >= 500.dp

                    CardAmbientSparkles(
                        accent = accent,
                        seed = num * 11 + 50,
                        isActive = isCurrentPage,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Surface(
                        shape = CircleShape,
                        color = softTint,
                        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.30f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(2.dp),
                    ) {
                        Text(
                            text = num.toString(),
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                        )
                    }

                    CardReplayButton(
                        tint = accent,
                        onClick = onReplay,
                        testTag = "counting_cards_say_button",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp),
                    )

                    if (useWideLayout) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 42.dp, bottom = 38.dp, start = 8.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(20.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxHeight(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isCurrentPage) {
                                    SunburstHalo(
                                        tint = accent,
                                        rayCount = 14,
                                        alpha = if (num == 10) 0.32f else 0.24f,
                                        durationMs = if (num == 10) 10_000 else 14_000,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                CountTokensCanvas(
                                    num = num,
                                    tokenStyle = tokenStyle,
                                    accent = accent,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                        .continuousHeroMotion(
                                            phaseState = heroPhaseState,
                                            floatDp = 11f,
                                            tiltDeg = 5.5f,
                                            bounceAmp = 0.055f,
                                        ),
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(0.7f),
                            ) {
                                Text(
                                    text = wordLabel,
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (minDim.value * 0.14f).coerceIn(30f, 54f).sp,
                                    color = accent,
                                )
                                Text(
                                    text = if (tokenStyle == CountingTokenStyle.BEADS) {
                                        stringResource(R.string.wooden_beads)
                                    } else {
                                        stringResource(R.string.apples)
                                    },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmGrayInk,
                                )
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 44.dp, bottom = 44.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isCurrentPage) {
                                    SunburstHalo(
                                        tint = accent,
                                        rayCount = 14,
                                        alpha = if (num == 10) 0.32f else 0.24f,
                                        durationMs = if (num == 10) 10_000 else 14_000,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                                CountTokensCanvas(
                                    num = num,
                                    tokenStyle = tokenStyle,
                                    accent = accent,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp)
                                        .continuousHeroMotion(
                                            phaseState = heroPhaseState,
                                            floatDp = 11f,
                                            tiltDeg = 5.5f,
                                            bounceAmp = 0.055f,
                                        ),
                                )
                            }
                            Text(
                                text = wordLabel,
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = (minDim.value * 0.13f).coerceIn(32f, 54f).sp,
                                lineHeight = (minDim.value * 0.14f).coerceIn(34f, 58f).sp,
                                color = accent,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    FlipHintPill(
                        text = stringResource(R.string.tap_to_flip_back),
                        tint = MutedGrayInk,
                        isActive = isCurrentPage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 2.dp),
                    )
                }
            }
        }

        SparkleBurstOverlay(
            burstKey = burstKey,
            particleCount = if (num == 10) 26 else 18,
            spreadFraction = if (num == 10) 0.58f else 0.48f,
            durationMs = if (num == 10) 920 else 760,
            modifier = Modifier.matchParentSize(),
        )
    }
}

@Composable
private fun CardReplayButton(
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = WarmWhiteCard.copy(alpha = 0.94f),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, LinenBorderControl),
        modifier = modifier
            .size(52.dp)
            .adaptiveFocusHighlight(CircleShape)
            .testTag(testTag),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(id = R.drawable.ic_volume_up),
                contentDescription = stringResource(R.string.replay_sound),
                tint = tint,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun FlipHintPill(
    text: String,
    tint: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val pulseState = if (isActive) {
        rememberInfiniteTransition(label = "flipHintPulse").animateFloat(
            initialValue = 0.97f,
            targetValue = 1.045f,
            animationSpec = infiniteRepeatable(
                animation = tween(1_100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "flipHintScale",
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }
    Surface(
        shape = CircleShape,
        color = WarmWhiteCard.copy(alpha = 0.90f),
        border = BorderStroke(1.dp, LinenBorderSoft),
        modifier = modifier.graphicsLayer {
            val s = pulseState.value
            scaleX = s
            scaleY = s
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_touch_app),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = WarmGrayInk,
            )
        }
    }
}

/**
 * Clean carousel navigation bar:
 * - Left arrow is omitted entirely on the first card (A or 1).
 * - Right arrow is omitted entirely on the last card (Z or 10).
 */
@Composable
private fun CarouselNavBar(
    canGoPrev: Boolean,
    canGoNext: Boolean,
    currentIndex: Int,
    totalCount: Int,
    accentColor: Color,
    prevContentDescription: String,
    nextContentDescription: String,
    prevTestTag: String,
    nextTestTag: String,
    counterTestTag: String,
    showDots: Boolean,
    dotColors: List<Color>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
) {
    val layout = LocalAdaptiveLayout.current
    val buttonSize = if (layout.isWide) 62.dp else 56.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (canGoPrev) {
            Surface(
                onClick = onPrev,
                shape = CircleShape,
                color = WarmWhiteCard,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, LinenBorderControl),
                modifier = Modifier
                    .size(buttonSize)
                    .adaptiveFocusHighlight(CircleShape)
                    .testTag(prevTestTag),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_left),
                        contentDescription = prevContentDescription,
                        tint = CharcoalInk,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.size(buttonSize))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showDots && dotColors.size == totalCount) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    for (i in 0 until totalCount) {
                        val isCurrent = i == currentIndex
                        val dotScale by animateFloatAsState(
                            targetValue = if (isCurrent) 1.3f else 0.88f,
                            animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                            label = "carouselDot_$i",
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .graphicsLayer {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                                .clip(CircleShape)
                                .background(
                                    if (i <= currentIndex) dotColors[i] else SoftStonePill,
                                ),
                        )
                    }
                }
            }

            Surface(
                shape = CircleShape,
                color = WarmWhiteCard,
                border = BorderStroke(1.dp, LinenBorder),
                modifier = Modifier.testTag(counterTestTag),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(accentColor),
                    )
                    Text(
                        text = stringResource(R.string.card_position_format, currentIndex + 1, totalCount),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalInk,
                    )
                }
            }
        }

        if (canGoNext) {
            Surface(
                onClick = onNext,
                shape = CircleShape,
                color = WarmWhiteCard,
                shadowElevation = 3.dp,
                border = BorderStroke(1.5.dp, LinenBorderControl),
                modifier = Modifier
                    .size(buttonSize)
                    .adaptiveFocusHighlight(CircleShape)
                    .testTag(nextTestTag),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_chevron_right),
                        contentDescription = nextContentDescription,
                        tint = CharcoalInk,
                        modifier = Modifier.size(32.dp),
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.size(buttonSize))
        }
    }
}
