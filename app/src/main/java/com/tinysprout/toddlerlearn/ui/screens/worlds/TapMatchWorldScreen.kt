package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.platform.testTag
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
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmNudgeBorder
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.util.buildTapMatchPrompts
import com.tinysprout.toddlerlearn.util.getMatchChoices
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
            promptText = "Yay! You found $targetName!"
            soundEngine.playGentleCelebration(settings.soundEnabled)
            soundEngine.speakWord(prompts.celebration, settings)
            onMatchSolved()
        } else {
            gentleHintId = choiceId
            promptText = prompts.nudge
            soundEngine.playSoftNudge(settings.soundEnabled)
            soundEngine.speakWord(prompts.nudge, settings)
            scope.launch {
                delay(500)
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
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
                    Text(
                        text = promptText ?: prompts.question,
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            soundEngine.speakWord(
                                if (solved) prompts.celebration else prompts.question,
                                settings,
                            )
                        },
                        shape = CircleShape,
                        color = SoftStonePill,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("match_listen_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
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
                                .testTag("match_next_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.next_label),
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // Big forgiving choice cards
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useRow = maxWidth >= 560.dp
            if (useRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    choices.forEach { card ->
                        MatchChoiceCard(
                            cardId = card.id,
                            label = card.label.pick(settings.language),
                            bgTint = card.bgTint,
                            isMatch = solved && card.id == target.id,
                            isNudged = gentleHintId == card.id,
                            showLabel = settings.showWordLabels,
                            soundCue = targetSoundCue,
                            onClick = { handlePick(card.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    choices.forEach { card ->
                        MatchChoiceCard(
                            cardId = card.id,
                            label = card.label.pick(settings.language),
                            bgTint = card.bgTint,
                            isMatch = solved && card.id == target.id,
                            isNudged = gentleHintId == card.id,
                            showLabel = settings.showWordLabels,
                            soundCue = targetSoundCue,
                            onClick = { handlePick(card.id) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchChoiceCard(
    cardId: String,
    label: String,
    bgTint: androidx.compose.ui.graphics.Color,
    isMatch: Boolean,
    isNudged: Boolean,
    showLabel: Boolean,
    soundCue: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale by animateFloatAsState(
        targetValue = if (isMatch) 1.04f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = 360f),
        label = "matchBounce_$cardId",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = bgTint,
        border = BorderStroke(
            width = 2.5.dp,
            color = when {
                isMatch -> SagePrimary
                isNudged -> WarmNudgeBorder
                else -> LinenBorder
            },
        ),
        modifier = modifier
            .heightIn(min = 210.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (isNudged) 0.8f else 1f
            }
            .testTag("match_choice_$cardId"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            WordIllustration(
                id = cardId,
                modifier = Modifier.size(116.dp),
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
    }
}
