package com.tinysprout.toddlerlearn.ui.screens.worlds

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.PEEKABOO_SPOTS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.ui.artwork.PeekabooCoverArt
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private const val SHAKE_DURATION_MS = 1_050L
private const val REVERT_DELAY_MS = 2_000L

@Composable
fun PeekabooWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onFound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vibrator = remember(context) { getAppVibrator(context) }
    val scope = rememberCoroutineScope()

    val initialMessage = stringResource(R.string.peekaboo_initial)
    val hiddenAllMessage = stringResource(R.string.peekaboo_hidden_all)

    var shakingIds by remember { mutableStateOf(emptySet<String>()) }
    var revealedIds by remember { mutableStateOf(emptySet<String>()) }
    var message by remember { mutableStateOf(initialMessage) }
    val spotJobs = remember { mutableStateMapOf<String, Job>() }
    val revealBurstKeys = remember { mutableStateMapOf<String, Int>() }

    DisposableEffect(Unit) {
        onDispose {
            spotJobs.values.forEach { it.cancel() }
            spotJobs.clear()
            cancelVibration(vibrator)
        }
    }

    val floatTransition = rememberInfiniteTransition(label = "peekabooFloat")
    val floatPhaseState = floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "coverFloatPhase",
    )

    fun triggerSpot(spotId: String) {
        val spot = PEEKABOO_SPOTS.find { it.id == spotId } ?: return
        // Ignore repeat taps while this spot is mid-shake so the reveal sequence stays smooth
        if (spotId in shakingIds) return

        if (spotId in revealedIds) {
            spotJobs.remove(spotId)?.cancel()
            cancelVibration(vibrator)
            revealedIds = revealedIds - spotId
            soundEngine.playChime(261.63, settings.soundEnabled, 0.2)
            message = "Bye-bye, ${spot.hiddenLabel.pick(settings.language)}!"
            return
        }

        spotJobs.remove(spotId)?.cancel()
        val fullCue = spot.soundCue.pick(settings.language)
        val (peekabooLead, continuation) = splitPeekabooCue(fullCue, settings.language)

        // Phase 1: vibrate, shake cover art, and say "Peekaboo!" while shaking
        shakingIds = shakingIds + spotId
        message = peekabooLead
        startShakeVibration(vibrator)
        soundEngine.speakWord(peekabooLead, settings, excited = true)

        spotJobs[spotId] = scope.launch {
            delay(SHAKE_DURATION_MS)
            cancelVibration(vibrator)

            // Phase 2: stop shaking, reveal the hidden friend, continue narration
            shakingIds = shakingIds - spotId
            revealedIds = revealedIds + spotId
            revealBurstKeys[spotId] = (revealBurstKeys[spotId] ?: 0) + 1
            soundEngine.playGentleCelebration(settings.soundEnabled)
            message = fullCue
            soundEngine.speakWord(continuation, settings, excited = true)
            onFound()

            // Phase 3: after 2 seconds, revert back to the initial hidden state
            delay(REVERT_DELAY_MS)
            revealedIds = revealedIds - spotId
            spotJobs.remove(spotId)
            if (revealedIds.isEmpty() && shakingIds.isEmpty()) {
                message = initialMessage
            }
        }
    }

    fun hideAll() {
        spotJobs.values.forEach { it.cancel() }
        spotJobs.clear()
        cancelVibration(vibrator)
        shakingIds = emptySet()
        revealedIds = emptySet()
        message = hiddenAllMessage
        soundEngine.playChime(293.66, settings.soundEnabled, 0.2)
    }

    val layout = LocalAdaptiveLayout.current
    val columns = layout.peekabooColumns
    val compactVertical = layout.isTv || layout.isCompactHeight
    val spotMinHeight = if (compactVertical) 156.dp else 198.dp
    val artSizeRevealed = if (compactVertical) 86.dp else 104.dp
    val artSizeHidden = if (compactVertical) 80.dp else 96.dp

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        modifier = modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(columns) }) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = WarmWhiteCard,
                border = BorderStroke(1.dp, LinenBorder),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = if (compactVertical) 12.dp else 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AnimatedContent(
                        targetState = message,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                (fadeOut(tween(140)) + slideOutVertically { -it / 3 })
                        },
                        label = "peekabooBannerMessage",
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                    ) { currentMessage ->
                        Text(
                            text = currentMessage,
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalInk,
                        )
                    }
                    Surface(
                        onClick = { hideAll() },
                        shape = CircleShape,
                        color = SoftStonePill,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("peekaboo_hide_all_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_refresh),
                                contentDescription = null,
                                tint = StoneInk,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.hide_all),
                                style = MaterialTheme.typography.labelLarge,
                                color = StoneInk,
                            )
                        }
                    }
                }
            }
        }

        itemsIndexed(PEEKABOO_SPOTS, key = { _, it -> it.id }) { idx, spot ->
            val isShaking = spot.id in shakingIds
            val isOpen = spot.id in revealedIds
            val spotShape = RoundedCornerShape(26.dp)
            val interactionSource = remember(spot.id) { MutableInteractionSource() }
            val pressScale = rememberPressScale(interactionSource, pressedScale = 0.94f)
            val phaseOffset = idx * 1.15f

            val cardBgColor by animateColorAsState(
                targetValue = if (isOpen) spot.bgTint else Color(0xFFF5EFE6),
                animationSpec = tween(durationMillis = 320),
                label = "peekabooBg_${spot.id}",
            )
            val borderColor by animateColorAsState(
                targetValue = when {
                    isOpen -> SagePrimary
                    isShaking -> HoneyGold
                    else -> LinenBorder
                },
                animationSpec = tween(durationMillis = 260),
                label = "peekabooBorder_${spot.id}",
            )

            val shakeProgress = remember(spot.id) { Animatable(0f) }
            LaunchedEffect(isShaking) {
                if (isShaking) {
                    shakeProgress.snapTo(0f)
                    shakeProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = SHAKE_DURATION_MS.toInt(), easing = LinearEasing),
                    )
                } else {
                    shakeProgress.snapTo(0f)
                }
            }

            val shakeP = shakeProgress.value
            val wobble = if (isShaking) sin(shakeP * 2f * PI.toFloat() * 9f) else 0f
            val amp = 4f + 12f * shakeP
            val shakeOffsetX = wobble * amp
            val shakeTiltDeg = wobble * (5f + 7f * shakeP)
            val shakeScale = if (isShaking) 1f + shakeP * 0.06f else 1f
            val combinedScale = shakeScale * pressScale

            Surface(
                onClick = { triggerSpot(spot.id) },
                interactionSource = interactionSource,
                shape = spotShape,
                color = cardBgColor,
                shadowElevation = if (isOpen || isShaking) 4.dp else 2.dp,
                border = BorderStroke(width = if (isOpen || isShaking) 2.5.dp else 1.5.dp, color = borderColor),
                modifier = Modifier
                    .heightIn(min = spotMinHeight)
                    .staggeredEntrance(index = idx, baseDelayMs = 40, maxDelayMs = 240)
                    .adaptiveFocusHighlight(spotShape)
                    .graphicsLayer {
                        if (isShaking) {
                            translationX = shakeOffsetX * density
                            rotationZ = shakeTiltDeg
                        }
                        scaleX = combinedScale
                        scaleY = combinedScale
                    }
                    .testTag("peekaboo_spot_${spot.id}"),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isOpen) {
                        SunburstHalo(
                            tint = spot.coverColor,
                            rayCount = 10,
                            alpha = 0.16f,
                            modifier = Modifier.matchParentSize(),
                        )
                    }

                    AnimatedContent(
                        targetState = isOpen,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(
                                initialScale = 0.78f,
                                animationSpec = spring(dampingRatio = 0.56f, stiffness = 360f),
                            )) togetherWith fadeOut(tween(150))
                        },
                        label = "peekaboo_${spot.id}",
                        modifier = Modifier.fillMaxSize(),
                    ) { revealed ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (compactVertical) 14.dp else 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(
                                if (compactVertical) 8.dp else 12.dp,
                                Alignment.CenterVertically,
                            ),
                        ) {
                            if (revealed) {
                                WordIllustration(
                                    id = spot.hiddenId,
                                    modifier = Modifier.size(artSizeRevealed),
                                )
                                Text(
                                    text = spot.hiddenLabel.pick(settings.language),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CharcoalInk,
                                    textAlign = TextAlign.Center,
                                )
                            } else {
                                Box(
                                    modifier = Modifier.graphicsLayer {
                                        translationY = if (isShaking) 0f else sin(floatPhaseState.value + phaseOffset) * 5f * density
                                    },
                                ) {
                                    PeekabooCoverArt(
                                        type = spot.coverType,
                                        color = spot.coverColor,
                                        modifier = Modifier.size(artSizeHidden),
                                    )
                                }
                                Text(
                                    text = spot.coverLabel.pick(settings.language),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = WarmGrayInk,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }

                    if (isShaking) {
                        PeekabooRattleArcs(
                            progress = shakeP,
                            modifier = Modifier.matchParentSize(),
                        )
                    }

                    SparkleBurstOverlay(
                        burstKey = revealBurstKeys[spot.id] ?: 0,
                        particleCount = 14,
                        spreadFraction = 0.48f,
                        originYFraction = 0.45f,
                        modifier = Modifier.matchParentSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun PeekabooRattleArcs(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val pulse = 0.45f + 0.55f * ((sin(progress * 2f * PI.toFloat() * 6f) + 1f) * 0.5f)
        val arcColor = HoneyGold.copy(alpha = (0.35f + 0.45f * progress) * pulse)
        val strokeW = 3.5.dp.toPx()
        val cy = size.height * 0.42f
        val r = size.minDimension * 0.14f

        // Left comic wiggle arcs
        drawArc(
            color = arcColor,
            startAngle = 135f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(size.width * 0.08f, cy - r),
            size = Size(r * 1.4f, r * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )
        // Right comic wiggle arcs
        drawArc(
            color = arcColor,
            startAngle = -45f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(size.width * 0.92f - r * 1.4f, cy - r),
            size = Size(r * 1.4f, r * 2f),
            style = Stroke(width = strokeW, cap = StrokeCap.Round),
        )

        // Little excited giggle dust dots near top corners
        val dotAlpha = (0.4f + 0.5f * progress) * (1f - pulse * 0.35f)
        val dotColor = HoneyGold.copy(alpha = dotAlpha)
        drawCircle(
            color = dotColor,
            radius = 3.5.dp.toPx(),
            center = Offset(size.width * 0.18f, size.height * (0.24f - 0.04f * progress)),
        )
        drawCircle(
            color = dotColor,
            radius = 3.dp.toPx(),
            center = Offset(size.width * 0.82f, size.height * (0.26f - 0.05f * progress)),
        )
    }
}

private fun splitPeekabooCue(fullCue: String, language: SupportedLanguage): Pair<String, String> {
    val lead = when (language) {
        SupportedLanguage.EN -> "Peekaboo!"
        SupportedLanguage.ES -> "¡Cucú!"
        SupportedLanguage.HI -> "झाँकूँ!"
        SupportedLanguage.FR -> "Coucou !"
    }
    val continuation = fullCue.removePrefix(lead).trim()
    return lead to continuation.ifEmpty { fullCue }
}

private fun getAppVibrator(context: Context): Vibrator? {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }
}

private fun startShakeVibration(vibrator: Vibrator?) {
    if (vibrator == null || !vibrator.hasVibrator()) return
    try {
        // Gentle building-up rattle matching the ~1050ms tile shake
        val timings = longArrayOf(0, 75, 45, 75, 45, 85, 45, 95, 45, 110, 45, 115, 45, 120)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val amplitudes = intArrayOf(0, 140, 0, 175, 0, 200, 0, 220, 0, 235, 0, 245, 0, 255)
            vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings, -1)
        }
    } catch (_: Exception) {
        // Ignore on devices without vibration support
    }
}

private fun cancelVibration(vibrator: Vibrator?) {
    try {
        vibrator?.cancel()
    } catch (_: Exception) {
        // Ignore
    }
}
