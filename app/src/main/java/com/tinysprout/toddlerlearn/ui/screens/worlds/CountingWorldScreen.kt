package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.NUMBER_WORDS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.CountingTokenStyle
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.rememberBreathingScale
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.theme.AppleRed
import com.tinysprout.toddlerlearn.ui.theme.BeadColors
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSoft
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.SoftTrayBg
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import com.tinysprout.toddlerlearn.util.toggleCountTile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SCALE_NOTES = listOf(261.63, 293.66, 329.63, 349.23, 392.0, 440.0, 493.88, 523.25, 587.33, 659.25)

@Composable
fun CountingWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selected by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(emptySet<Int>()) }
    var tokenStyle by remember { mutableStateOf(CountingTokenStyle.BEADS) }
    var isCardsMode by remember { mutableStateOf(false) }
    var bigBurstKey by remember { mutableIntStateOf(0) }

    val words = NUMBER_WORDS[settings.language] ?: NUMBER_WORDS.values.first()
    val maxCount = 10
    val scope = rememberCoroutineScope()
    val revertJobs = remember { mutableMapOf<Int, Job>() }

    DisposableEffect(Unit) {
        onDispose {
            revertJobs.values.forEach { it.cancel() }
            revertJobs.clear()
        }
    }

    fun scheduleAutoRevert(num: Int) {
        revertJobs.remove(num)?.cancel()
        revertJobs[num] = scope.launch {
            delay(2_000L)
            flipped = flipped - num
            if (selected == num) {
                selected = flipped.maxOrNull() ?: 0
            }
            revertJobs.remove(num)
        }
    }

    fun announceNumber(num: Int) {
        if (num == maxCount) {
            bigBurstKey += 1
            soundEngine.playGentleCelebration(settings.soundEnabled)
        } else {
            soundEngine.playChime(SCALE_NOTES[num - 1], settings.soundEnabled)
        }
        soundEngine.speakWord(words[num], settings)
    }

    fun handleTileTap(num: Int) {
        val result = toggleCountTile(flipped, selected, num)
        flipped = result.flipped
        selected = result.selected
        if (result.revealed) {
            onCountChange(num)
            announceNumber(num)
            scheduleAutoRevert(num)
        } else {
            revertJobs.remove(num)?.cancel()
            soundEngine.playChime(235.0, settings.soundEnabled, 0.18)
            onCountChange(result.selected)
        }
    }

    fun handleStepButton() {
        val next = if (selected < maxCount) selected + 1 else maxCount
        if (selected == maxCount) {
            announceNumber(maxCount)
            scheduleAutoRevert(maxCount)
            return
        }
        flipped = flipped + next
        selected = next
        onCountChange(next)
        announceNumber(next)
        scheduleAutoRevert(next)
    }

    val activeAccent by animateColorAsState(
        targetValue = if (selected > 0) {
            if (tokenStyle == CountingTokenStyle.BEADS) BeadColors[selected - 1] else AppleRed
        } else {
            CharcoalInk
        },
        animationSpec = tween(260),
        label = "countAccent",
    )

    val layout = LocalAdaptiveLayout.current
    val compactVertical = layout.isTv || layout.isCompactHeight
    val ctaPulse = rememberBreathingScale(enabled = selected < maxCount, amplitude = 0.022f, durationMs = 1900)
    val nextHintNum = (selected + 1).takeIf { selected in 1 until maxCount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(if (compactVertical) 10.dp else 12.dp),
    ) {
        // Pinned object style tabs + CARDS toggle pill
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
                CountingTokenStyle.entries.forEach { style ->
                    val isActive = tokenStyle == style
                    Surface(
                        onClick = { tokenStyle = style },
                        shape = CircleShape,
                        color = if (isActive) WarmWhiteCard else Color.Transparent,
                        shadowElevation = if (isActive) 1.5.dp else 0.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("counting_style_${style.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = if (layout.isWide) 16.dp else 12.dp,
                                vertical = 10.dp,
                            ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (style == CountingTokenStyle.BEADS) {
                                    stringResource(R.string.wooden_beads)
                                } else {
                                    stringResource(R.string.apples)
                                },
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
                testTag = "counting_cards_tab",
            )
        }

        AnimatedContent(
            targetState = isCardsMode,
            transitionSpec = {
                (fadeIn(tween(160)) togetherWith fadeOut(tween(90))) using null
            },
            label = "countingViewMode",
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) { cardsActive ->
            if (cardsActive) {
                CountingCardsCarousel(
                    settings = settings,
                    tokenStyle = tokenStyle,
                    initialNumber = if (selected > 0) selected else 1,
                    soundEngine = soundEngine,
                    onCountChange = onCountChange,
                    onExit = { isCardsMode = false },
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactVertical) 12.dp else 18.dp),
                ) {
                    // Main Flip Tray Card with celebration burst layer
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            shadowElevation = 2.5.dp,
            border = BorderStroke(1.5.dp, LinenBorder),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(if (compactVertical) 16.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compactVertical) 14.dp else 18.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            AnimatedContent(
                                targetState = selected,
                                transitionSpec = {
                                    (fadeIn(tween(150)) + scaleIn(
                                        initialScale = 0.65f,
                                        animationSpec = spring(dampingRatio = 0.45f, stiffness = 420f),
                                    )) togetherWith fadeOut(tween(90))
                                },
                                label = "countNumberPop",
                            ) { num ->
                                Text(
                                    text = if (num > 0) num.toString() else "–",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (compactVertical) 48.sp else 60.sp,
                                    lineHeight = if (compactVertical) 50.sp else 62.sp,
                                    color = activeAccent,
                                )
                            }
                            Text(
                                text = when {
                                    selected == maxCount -> stringResource(R.string.hooray_suffix, words[selected])
                                    selected > 0 -> words[selected]
                                    tokenStyle == CountingTokenStyle.BEADS -> stringResource(R.string.tap_bead_to_flip)
                                    else -> stringResource(R.string.tap_apple_to_flip)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = SagePrimary,
                            )
                            // Tactile 10-bead progress ribbon
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                for (i in 1..maxCount) {
                                    val filled = i <= selected
                                    val dotColor = if (tokenStyle == CountingTokenStyle.BEADS) {
                                        BeadColors[i - 1]
                                    } else {
                                        AppleRed
                                    }
                                    val dotScale by animateFloatAsState(
                                        targetValue = if (filled) 1.15f else 0.85f,
                                        animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f),
                                        label = "dot_$i",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .graphicsLayer {
                                                scaleX = dotScale
                                                scaleY = dotScale
                                            }
                                            .clip(CircleShape)
                                            .background(if (filled) dotColor else SoftStonePill),
                                    )
                                }
                            }
                        }

                        if (selected > 0) {
                            Surface(
                                onClick = { soundEngine.speakWord(words[selected], settings) },
                                shape = CircleShape,
                                color = SoftTrayBg,
                                shadowElevation = 1.5.dp,
                                border = BorderStroke(1.dp, LinenBorderControl),
                                modifier = Modifier
                                    .size(52.dp)
                                    .adaptiveFocusHighlight(CircleShape)
                                    .testTag("counting_say_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_volume_up),
                                        contentDescription = words[selected],
                                        tint = CharcoalInk,
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            }
                        }
                    }

                    // 10 Tactile 3D Flip Tiles
                    val cols = layout.countingColumns
                    val tileAspect = if (compactVertical && cols >= 5) 1.2f else 1f
                    val rows = (1..maxCount).toList().chunked(cols)
                    Column(verticalArrangement = Arrangement.spacedBy(if (compactVertical) 10.dp else 12.dp)) {
                        rows.forEach { rowNums ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (compactVertical) 10.dp else 12.dp),
                            ) {
                                rowNums.forEach { num ->
                                    val accent = if (tokenStyle == CountingTokenStyle.BEADS) {
                                        BeadColors[num - 1]
                                    } else {
                                        AppleRed
                                    }
                                    CountingFlipTile(
                                        num = num,
                                        isFlipped = num in flipped,
                                        isSelected = selected == num,
                                        isNextHint = num == nextHintNum && num !in flipped,
                                        tokenStyle = tokenStyle,
                                        accent = accent,
                                        aspectRatio = tileAspect,
                                        onClick = { handleTileTap(num) },
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                repeat(cols - rowNums.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Primary Count Button with subtle inviting breathing pulse
                    Button(
                        onClick = { handleStepButton() },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected == maxCount) HoneyGold else SagePrimary,
                            contentColor = CreamBackground,
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (compactVertical) 56.dp else 64.dp)
                            .graphicsLayer {
                                scaleX = ctaPulse
                                scaleY = ctaPulse
                            }
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("counting_step_button"),
                    ) {
                        if (selected < maxCount) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_add),
                                contentDescription = null,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.tap_to_count_format, selected + 1),
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = CreamBackground,
                            )
                        } else {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_volume_up),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.hooray_suffix, words[maxCount]),
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                                color = CreamBackground,
                            )
                        }
                    }
                }

                // Joyful star burst across the tray when reaching 10!
                SparkleBurstOverlay(
                    burstKey = bigBurstKey,
                    particleCount = 24,
                    spreadFraction = 0.56f,
                    durationMs = 950,
                    originYFraction = 0.35f,
                    modifier = Modifier.matchParentSize(),
                )
                }
            }
        }
            }
        }
    }
}

@Composable
private fun CountingFlipTile(
    num: Int,
    isFlipped: Boolean,
    isSelected: Boolean,
    isNextHint: Boolean,
    tokenStyle: CountingTokenStyle,
    accent: Color,
    aspectRatio: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(420, easing = flipEase),
        label = "flipTile_$num",
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.92f)
    val hintPulse = rememberBreathingScale(enabled = isNextHint, amplitude = 0.035f, durationMs = 1350)
    val density = LocalDensity.current.density
    val showBack = rotation > 90f
    val tileShape = RoundedCornerShape(22.dp)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = tileShape,
        color = if (showBack) WarmWhiteCard else SoftTrayBg,
        shadowElevation = if (showBack && isSelected) 4.dp else 1.5.dp,
        border = BorderStroke(
            width = when {
                showBack && isSelected -> 3.dp
                isNextHint -> 2.5.dp
                else -> 2.dp
            },
            color = when {
                showBack && isSelected -> accent
                isNextHint -> accent.copy(alpha = 0.55f)
                else -> LinenBorderSoft
            },
        ),
        modifier = modifier
            .aspectRatio(aspectRatio)
            .adaptiveFocusHighlight(tileShape)
            .graphicsLayer {
                val s = pressScale * hintPulse
                scaleX = s
                scaleY = s
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .testTag("counting_tile_$num"),
    ) {
        if (!showBack) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                CountTokensCanvas(
                    num = num,
                    tokenStyle = tokenStyle,
                    accent = accent,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                contentAlignment = Alignment.Center,
            ) {
                val baseSize = (minOf(maxWidth, maxHeight).value * if (num == 10) 0.44f else 0.54f)
                    .coerceIn(32f, 68f)
                Text(
                    text = num.toString(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = baseSize.sp,
                    color = accent,
                )
            }
        }
    }
}
