package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.WORD_CARDS
import com.tinysprout.toddlerlearn.model.AgeMode
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.rememberBreathingScale
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmNudgeBorder
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import com.tinysprout.toddlerlearn.util.buildTapMatchPrompts
import com.tinysprout.toddlerlearn.util.getMatchChoices
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun TapMatchWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onMatchSolved: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var round by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    var gentleHintId by remember { mutableStateOf<String?>(null) }
    var promptText by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val target = WORD_CARDS[(round * 3) % WORD_CARDS.size]
    val choices = remember(target.id, settings.ageMode, round) {
        getMatchChoices(WORD_CARDS, target.id, settings.ageMode, round * 5 + 2)
    }

    val targetName = target.label.pick(settings.language)
    val targetSoundCue = target.soundCue.pick(settings.language)
    val prompts = remember(targetName, targetSoundCue) {
        buildTapMatchPrompts(targetName, targetSoundCue)
    }

    // Automatically speak the question on entry and on each new round
    LaunchedEffect(round, prompts.question) {
        if (round == 0) {
            delay(200L)
        }
        soundEngine.speakWord(prompts.question, settings)
    }
    DisposableEffect(Unit) {
        onDispose { soundEngine.stopSpeech() }
    }

    fun handlePick(choiceId: String) {
        if (solved) return
        if (choiceId == target.id) {
            solved = true
            gentleHintId = null
            promptText = prompts.celebration
            soundEngine.playExcitingCelebration(settings.soundEnabled)
            soundEngine.speakWord(prompts.celebration, settings, excited = true)
            onMatchSolved()
        } else {
            gentleHintId = choiceId
            promptText = prompts.nudge
            soundEngine.playSoftNudge(settings.soundEnabled)
            soundEngine.speakWord(prompts.nudge, settings)
            scope.launch {
                delay(520)
                if (gentleHintId == choiceId) gentleHintId = null
            }
        }
    }

    fun nextRound() {
        round += 1
        solved = false
        gentleHintId = null
        promptText = null
    }

    val layout = LocalAdaptiveLayout.current
    val compactVertical = layout.isTv || layout.isCompactHeight
    val useRow = layout.availableWidth >= 560.dp

    val promptBgColor by animateColorAsState(
        targetValue = if (solved) lerp(WarmWhiteCard, SagePrimary, 0.12f) else WarmWhiteCard,
        animationSpec = tween(durationMillis = 360),
        label = "matchPromptBg",
    )
    val nextBreath = rememberBreathingScale(enabled = solved, amplitude = 0.032f, durationMs = 1400)

    val promptControls: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                onClick = {
                    soundEngine.speakWord(
                        if (solved) prompts.celebration else prompts.question,
                        settings,
                        excited = solved,
                    )
                },
                shape = CircleShape,
                color = SoftStonePill,
                modifier = Modifier
                    .heightIn(min = 52.dp)
                    .adaptiveFocusHighlight(CircleShape)
                    .testTag("match_listen_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_volume_up),
                        contentDescription = null,
                        tint = CharcoalInk,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (solved) {
                            stringResource(R.string.say_again)
                        } else {
                            stringResource(R.string.hear_question)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = CharcoalInk,
                    )
                }
            }

            if (solved) {
                Button(
                    onClick = { nextRound() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SagePrimary,
                        contentColor = CreamBackground,
                    ),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .graphicsLayer {
                            scaleX = nextBreath
                            scaleY = nextBreath
                        }
                        .adaptiveFocusHighlight(CircleShape)
                        .testTag("match_next_button"),
                ) {
                    Text(
                        text = stringResource(R.string.next_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_forward),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactVertical) 14.dp else 20.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                color = promptBgColor,
                shadowElevation = 2.dp,
                border = BorderStroke(
                    width = if (solved) 1.5.dp else 1.dp,
                    color = if (solved) SagePrimary.copy(alpha = 0.55f) else LinenBorder,
                ),
            ) {
                if (layout.isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (compactVertical) 18.dp else 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (settings.ageMode == AgeMode.MONTHS_18_24) {
                                    stringResource(R.string.match_mode_18_24)
                                } else {
                                    stringResource(R.string.match_mode_24_36)
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MutedGrayInk,
                            )
                            AnimatedContent(
                                targetState = promptText ?: prompts.question,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                        (fadeOut(tween(140)) + slideOutVertically { -it / 3 })
                                },
                                label = "matchPromptWide",
                            ) { text ->
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = CharcoalInk,
                                )
                            }
                        }
                        promptControls()
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = if (settings.ageMode == AgeMode.MONTHS_18_24) {
                                    stringResource(R.string.match_mode_18_24)
                                } else {
                                    stringResource(R.string.match_mode_24_36)
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MutedGrayInk,
                            )
                            AnimatedContent(
                                targetState = promptText ?: prompts.question,
                                transitionSpec = {
                                    (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                        (fadeOut(tween(140)) + slideOutVertically { -it / 3 })
                                },
                                label = "matchPromptCompact",
                            ) { text ->
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = CharcoalInk,
                                )
                            }
                        }
                        promptControls()
                    }
                }
            }

            // Big forgiving choice cards
            if (useRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(layout.gridSpacing),
                ) {
                    choices.forEachIndexed { idx, card ->
                        MatchChoiceCard(
                            index = idx,
                            roundKey = round,
                            cardId = card.id,
                            label = card.label.pick(settings.language),
                            bgTint = card.bgTint,
                            isMatch = solved && card.id == target.id,
                            isOtherWhenSolved = solved && card.id != target.id,
                            isNudged = gentleHintId == card.id,
                            showLabel = settings.showWordLabels,
                            soundCue = targetSoundCue,
                            compactVertical = compactVertical,
                            onClick = { handlePick(card.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    choices.forEachIndexed { idx, card ->
                        MatchChoiceCard(
                            index = idx,
                            roundKey = round,
                            cardId = card.id,
                            label = card.label.pick(settings.language),
                            bgTint = card.bgTint,
                            isMatch = solved && card.id == target.id,
                            isOtherWhenSolved = solved && card.id != target.id,
                            isNudged = gentleHintId == card.id,
                            showLabel = settings.showWordLabels,
                            soundCue = targetSoundCue,
                            compactVertical = compactVertical,
                            onClick = { handlePick(card.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = solved,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180)),
        ) {
            TapMatchCelebrationOverlay(roundKey = round)
        }
    }
}

@Composable
private fun MatchChoiceCard(
    index: Int,
    roundKey: Int,
    cardId: String,
    label: String,
    bgTint: androidx.compose.ui.graphics.Color,
    isMatch: Boolean,
    isOtherWhenSolved: Boolean,
    isNudged: Boolean,
    showLabel: Boolean,
    soundCue: String,
    compactVertical: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember(roundKey, cardId) { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.94f)

    val stateScale by animateFloatAsState(
        targetValue = when {
            isMatch -> 1.045f
            isOtherWhenSolved -> 0.95f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 360f),
        label = "matchBounce_$cardId",
    )
    val stateAlpha by animateFloatAsState(
        targetValue = when {
            isOtherWhenSolved -> 0.56f
            isNudged -> 0.85f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 240),
        label = "matchAlpha_$cardId",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isMatch -> SagePrimary
            isNudged -> WarmNudgeBorder
            else -> LinenBorder
        },
        animationSpec = tween(durationMillis = 220),
        label = "matchBorder_$cardId",
    )

    val wiggleProgress = remember(roundKey, cardId) { Animatable(0f) }
    LaunchedEffect(isNudged) {
        if (isNudged) {
            wiggleProgress.snapTo(0f)
            wiggleProgress.animateTo(1f, tween(durationMillis = 420, easing = LinearEasing))
        } else {
            wiggleProgress.snapTo(0f)
        }
    }
    val wiggleDp = if (isNudged) {
        val p = wiggleProgress.value
        sin(p * 2f * PI.toFloat() * 3f) * 9f * (1f - p)
    } else {
        0f
    }

    val cardShape = RoundedCornerShape(26.dp)
    val combinedScale = stateScale * pressScale

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = cardShape,
        color = bgTint,
        shadowElevation = when {
            isMatch -> 6.dp
            isOtherWhenSolved -> 0.dp
            else -> 2.dp
        },
        border = BorderStroke(
            width = if (isMatch || isNudged) 2.5.dp else 1.5.dp,
            color = borderColor,
        ),
        modifier = modifier
            .heightIn(min = if (compactVertical) 176.dp else 210.dp)
            .staggeredEntrance(index = index, triggerKey = roundKey, baseDelayMs = 55, maxDelayMs = 180)
            .adaptiveFocusHighlight(cardShape)
            .graphicsLayer {
                translationX = wiggleDp * density
                scaleX = combinedScale
                scaleY = combinedScale
                alpha = stateAlpha
            }
            .testTag("match_choice_$cardId"),
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (isMatch) {
                SunburstHalo(
                    tint = SagePrimary,
                    rayCount = 12,
                    alpha = 0.24f,
                    modifier = Modifier.matchParentSize(),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (compactVertical) 18.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                WordIllustration(
                    id = cardId,
                    modifier = Modifier.size(if (compactVertical) 96.dp else 116.dp),
                )
                if (showLabel) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )
                }
                if (isMatch) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = soundCue,
                        style = MaterialTheme.typography.titleMedium,
                        color = SagePrimary,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (isMatch) {
                SparkleBurstOverlay(
                    burstKey = roundKey + 1,
                    particleCount = 16,
                    spreadFraction = 0.48f,
                    originYFraction = 0.44f,
                    modifier = Modifier.matchParentSize(),
                )
            }
        }
    }
}
