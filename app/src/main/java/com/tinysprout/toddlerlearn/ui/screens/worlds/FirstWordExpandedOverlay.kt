package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.model.WordCard
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SlateBlue
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.Terracotta
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FirstWordExpandedOverlay(
    card: WordCard,
    settings: AppSettings,
    onReplaySound: () -> Unit,
    onStep: (Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onDismiss)
    val layout = LocalAdaptiveLayout.current
    val useSideBySide = layout.isWide && layout.isLandscapeLike
    val stageSize = when {
        layout.isTv -> 250.dp
        useSideBySide -> 210.dp
        else -> 220.dp
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalInk.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = card.bgTint,
            border = BorderStroke(2.dp, LinenBorder),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = if (useSideBySide) 860.dp else 520.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .testTag("word_expanded_card_${card.id}"),
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                val controls: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = { onStep(-1) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .size(52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("word_expanded_prev_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_chevron_left),
                                    contentDescription = stringResource(R.string.previous_word),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }

                        Button(
                            onClick = onReplaySound,
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SagePrimary,
                                contentColor = CreamBackground,
                            ),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                            modifier = Modifier
                                .height(52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("word_expanded_say_button"),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_volume_up),
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.say_it),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Surface(
                            onClick = { onStep(1) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .size(52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("word_expanded_next_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_chevron_right),
                                    contentDescription = stringResource(R.string.next_word),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                        }
                    }
                }

                val textAndControls: @Composable (TextAlign, Alignment.Horizontal) -> Unit = { align, horiz ->
                    Column(
                        horizontalAlignment = horiz,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Column(
                            horizontalAlignment = horiz,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = card.label.pick(settings.language),
                                style = MaterialTheme.typography.displayMedium,
                                color = CharcoalInk,
                                textAlign = align,
                            )
                            Surface(
                                shape = CircleShape,
                                color = SoftStonePill.copy(alpha = 0.75f),
                            ) {
                                Text(
                                    text = card.soundCue.pick(settings.language),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = card.accentColor,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                )
                            }
                            if (settings.language != SupportedLanguage.EN) {
                                Text(
                                    text = "English: ${card.label.en}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrayInk,
                                    textAlign = align,
                                )
                            }
                        }

                        Text(
                            text = card.phrase.pick(settings.language),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                            color = WarmGrayInk,
                            textAlign = align,
                            modifier = Modifier.widthIn(max = 380.dp),
                        )

                        Spacer(modifier = Modifier.height(4.dp))
                        controls()
                    }
                }

                if (useSideBySide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp, vertical = 28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                    ) {
                        AnimatedWordStage(
                            card = card,
                            stageSize = stageSize,
                            onTap = onReplaySound,
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            textAndControls(TextAlign.Start, Alignment.Start)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AnimatedWordStage(
                            card = card,
                            stageSize = stageSize,
                            onTap = onReplaySound,
                        )
                        textAndControls(TextAlign.Center, Alignment.CenterHorizontally)
                    }
                }

                Surface(
                    onClick = onDismiss,
                    shape = CircleShape,
                    color = WarmWhiteCard.copy(alpha = 0.94f),
                    border = BorderStroke(1.dp, LinenBorderControl),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .zIndex(2f)
                        .size(48.dp)
                        .adaptiveFocusHighlight(CircleShape)
                        .testTag("word_expanded_close_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_close),
                            contentDescription = stringResource(R.string.close_card),
                            tint = CharcoalInk,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Plays a lively, silent looping animation depicting the word's funny narration
 * so toddlers giggle and watch the story unfold while the short voiceover plays.
 */
@Composable
private fun AnimatedWordStage(
    card: WordCard,
    stageSize: Dp,
    onTap: () -> Unit,
) {
    val transition = rememberInfiniteTransition(label = "wordAnim_${card.id}")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = animDurationMs(card.id), easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wordPhase_${card.id}",
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "wordPulse_${card.id}",
    )

    val phase = t * 2f * PI.toFloat()

    // Per-word motion choreography matching the playful story
    var offsetX = 0f
    var offsetY = 0f
    var rotation = 0f
    var scaleX = 1f
    var scaleY = 1f

    when (card.id) {
        "dog" -> {
            // Happy tail-wag bounce + eager kiss lean-in
            rotation = sin(phase * 2f) * 9f
            offsetY = -abs(sin(phase * 2f)) * 14f
            val lean = (sin(phase - 0.8f) * 0.5f + 0.5f) * 0.10f
            scaleX = 1f + lean
            scaleY = 1f + lean
        }
        "cat" -> {
            // Cozy stretch & purr sway
            scaleX = 1f + sin(phase) * 0.08f
            scaleY = 1f - sin(phase) * 0.05f
            rotation = sin(phase) * 4f
            offsetY = -sin(phase) * 4f
        }
        "cow" -> {
            // Silly big tilt while mooing
            rotation = sin(phase) * 11f
            val moo = abs(sin(phase)) * 0.09f
            scaleX = 1f + moo
            scaleY = 1f + moo * 0.6f
        }
        "duck" -> {
            // Goofy waddle-waddle splash
            rotation = sin(phase * 2f) * 13f
            offsetX = sin(phase) * 16f
            offsetY = -abs(sin(phase * 2f)) * 10f
        }
        "elephant" -> {
            // Chunky stomp-stomp squash & lift
            val stomp = sin(phase * 2f)
            offsetY = if (stomp > 0f) -stomp * 18f else 0f
            scaleY = if (stomp < 0f) 1f + stomp * 0.12f else 1f + stomp * 0.04f
            scaleX = if (stomp < 0f) 1f - stomp * 0.10f else 1f
            rotation = sin(phase) * 5f
        }
        "frog" -> {
            // Springy BOING hop arc & landing squash
            val hop = if (t < 0.65f) sin((t / 0.65f) * PI.toFloat()) else 0f
            offsetY = -hop * 34f
            val squash = if (t >= 0.65f) sin(((t - 0.65f) / 0.35f) * PI.toFloat()) else 0f
            scaleX = 1f + squash * 0.14f - hop * 0.06f
            scaleY = 1f - squash * 0.14f + hop * 0.10f
        }
        "apple" -> {
            // Playful crunch-crunch chomp wiggle
            val chomp = abs(sin(phase * 3f))
            scaleX = 1f + chomp * 0.07f
            scaleY = 1f - chomp * 0.07f
            rotation = sin(phase * 2f) * 6f
        }
        "banana" -> {
            // Peel tilt + comic slip-slide wiggle
            val slide = if (t > 0.55f) sin(((t - 0.55f) / 0.45f) * PI.toFloat()) else 0f
            offsetX = slide * 20f
            rotation = sin(phase) * 10f + slide * 18f
            offsetY = -slide * 8f
        }
        "orange" -> {
            // Bouncy roll-roll spin
            offsetX = sin(phase) * 20f
            offsetY = -abs(sin(phase * 2f)) * 12f
            rotation = t * 360f
        }
        "bus" -> {
            // Bumpy cheerful drive-along bounce
            offsetX = sin(phase) * 14f
            offsetY = -abs(sin(phase * 4f)) * 7f
            rotation = sin(phase * 2f) * 2.5f
        }
        "train" -> {
            // Chugga-chugga fast rhythm bounce
            offsetX = sin(phase) * 16f
            offsetY = -abs(sin(phase * 3f)) * 8f
            scaleX = 1f + abs(sin(phase * 3f)) * 0.04f
        }
        "boat" -> {
            // Smooth wave bobbing rock
            offsetY = sin(phase) * 11f
            offsetX = cos(phase) * 7f
            rotation = sin(phase - 0.5f) * 8f
        }
        "sun" -> {
            // Peekaboo bright pulse
            val glow = 1f + pulse * 0.11f
            scaleX = glow
            scaleY = glow
            rotation = sin(phase) * 7f
        }
        "moon" -> {
            // Sleepy lullaby rock
            rotation = sin(phase) * 9f
            offsetY = sin(phase) * 7f
        }
        "flower" -> {
            // Sniff-sniff lean-in, then sudden comic ACHOO pop!
            when {
                t < 0.55f -> {
                    val sniff = abs(sin((t / 0.55f) * 3f * PI.toFloat()))
                    scaleX = 1f + sniff * 0.05f
                    scaleY = 1f + sniff * 0.05f
                    rotation = sin((t / 0.55f) * 3f * PI.toFloat()) * 4f
                }
                t < 0.72f -> {
                    // Big sneeze inhale!
                    val inhale = (t - 0.55f) / 0.17f
                    offsetY = -inhale * 10f
                    scaleX = 1f - inhale * 0.08f
                    scaleY = 1f + inhale * 0.12f
                    rotation = -inhale * 10f
                }
                else -> {
                    // ACHOO! Forward pop & shake
                    val sneeze = (t - 0.72f) / 0.28f
                    val snap = (1f - sneeze)
                    offsetY = snap * 8f
                    rotation = snap * 16f
                    scaleX = 1f + snap * 0.16f
                    scaleY = 1f - snap * 0.08f
                }
            }
        }
    }

    val stageShape = RoundedCornerShape(32.dp)
    Surface(
        onClick = onTap,
        shape = stageShape,
        color = WarmWhiteCard,
        border = BorderStroke(1.5.dp, LinenBorderSubtle),
        modifier = Modifier
            .size(stageSize)
            .adaptiveFocusHighlight(stageShape)
            .testTag("word_expanded_stage"),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            // Themed playful motion accents behind/around the illustration
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawWordStoryAccents(
                    wordId = card.id,
                    t = t,
                    accent = card.accentColor,
                )
            }

            WordIllustration(
                id = card.id,
                modifier = Modifier
                    .size(stageSize * 0.62f)
                    .graphicsLayer {
                        translationX = offsetX * density
                        translationY = offsetY * density
                        rotationZ = rotation
                        this.scaleX = scaleX
                        this.scaleY = scaleY
                    },
            )
        }
    }
}

private fun animDurationMs(wordId: String): Int = when (wordId) {
    "frog" -> 1250
    "orange" -> 2200
    "flower" -> 2100
    "boat", "moon" -> 2400
    "train", "bus" -> 1600
    "elephant" -> 1700
    else -> 1800
}

private fun DrawScope.drawWordStoryAccents(
    wordId: String,
    t: Float,
    accent: Color,
) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = size.minDimension * 0.42f

    when (wordId) {
        "dog", "cat" -> {
            // Floating cozy hearts / kiss pops
            val spots = listOf(0.18f to -0.7f, 0.55f to 0.75f, 0.82f to -0.15f)
            spots.forEachIndexed { idx, (phaseOff, xDir) ->
                val p = (t + phaseOff) % 1f
                val hx = cx + xDir * r * 0.75f
                val hy = cy - r * 0.1f - p * r * 0.85f
                val hs = (size.minDimension * 0.045f) * (0.7f + 0.4f * sin(p * PI.toFloat()))
                val alpha = (1f - p).coerceIn(0f, 1f) * 0.85f
                drawMiniHeart(Offset(hx, hy), hs, (if (idx % 2 == 0) Terracotta else HoneyGold).copy(alpha = alpha))
            }
        }
        "cow" -> {
            // Soft concentric "Moooo~" sound ripples
            repeat(2) { i ->
                val p = (t + i * 0.5f) % 1f
                drawCircle(
                    color = accent.copy(alpha = (1f - p) * 0.28f),
                    radius = r * (0.55f + p * 0.65f),
                    center = Offset(cx, cy),
                    style = Stroke(width = 4f),
                )
            }
        }
        "duck", "boat" -> {
            // Gentle splash droplets & rippling water wave
            val waveY = cy + r * 0.72f
            val wavePath = Path().apply {
                moveTo(cx - r * 0.9f, waveY)
                cubicTo(
                    cx - r * 0.4f, waveY + sin(t * 2f * PI.toFloat()) * 10f,
                    cx + r * 0.4f, waveY - sin(t * 2f * PI.toFloat()) * 10f,
                    cx + r * 0.9f, waveY,
                )
            }
            drawPath(wavePath, SlateBlue.copy(alpha = 0.35f), style = Stroke(width = 5f, cap = StrokeCap.Round))
            listOf(-0.6f, 0.6f).forEachIndexed { idx, dir ->
                val p = (t * 2f + idx * 0.45f) % 1f
                val dx = cx + dir * r * (0.45f + p * 0.45f)
                val dy = cy + r * 0.35f - sin(p * PI.toFloat()) * r * 0.45f
                drawCircle(SlateBlue.copy(alpha = (1f - p) * 0.55f), radius = 7f, center = Offset(dx, dy))
            }
        }
        "frog" -> {
            // Pond landing ripple ring underneath frog
            val ringP = if (t >= 0.65f) (t - 0.65f) / 0.35f else 0f
            if (ringP > 0f) {
                drawOval(
                    color = SagePrimary.copy(alpha = (1f - ringP) * 0.45f),
                    topLeft = Offset(cx - r * (0.35f + ringP * 0.5f), cy + r * 0.62f - 10f),
                    size = Size(r * (0.7f + ringP), 20f),
                    style = Stroke(width = 4f),
                )
            }
        }
        "elephant" -> {
            // Rising dust puffs on each big stomp
            val stompP = (t * 2f) % 1f
            listOf(-0.75f, 0.75f).forEach { dir ->
                drawCircle(
                    color = accent.copy(alpha = (1f - stompP) * 0.3f),
                    radius = 10f + stompP * 14f,
                    center = Offset(cx + dir * r * (0.55f + stompP * 0.3f), cy + r * 0.58f - stompP * 18f),
                )
            }
        }
        "train" -> {
            // Rising puffy steam clouds
            repeat(3) { i ->
                val p = (t + i * 0.33f) % 1f
                drawCircle(
                    color = SlateBlue.copy(alpha = (1f - p) * 0.25f),
                    radius = 9f + p * 18f,
                    center = Offset(cx - r * 0.35f + p * r * 0.45f, cy - r * 0.45f - p * r * 0.5f),
                )
            }
        }
        "bus" -> {
            // Cheerful moving road dashes
            val roadY = cy + r * 0.76f
            repeat(3) { i ->
                val p = (t + i * 0.33f) % 1f
                val x = cx + r * (1f - p * 2f)
                drawLine(
                    color = HoneyGold.copy(alpha = 0.45f),
                    start = Offset(x - 12f, roadY),
                    end = Offset(x + 12f, roadY),
                    strokeWidth = 6f,
                    cap = StrokeCap.Round,
                )
            }
        }
        "sun" -> {
            // Warm glowing rotating sun rays
            rotate(degrees = t * 360f, pivot = Offset(cx, cy)) {
                repeat(10) { i ->
                    val angle = i * 36f * (PI.toFloat() / 180f)
                    val sx = cx + cos(angle) * r * 0.78f
                    val sy = cy + sin(angle) * r * 0.78f
                    val ex = cx + cos(angle) * r * 1.02f
                    val ey = cy + sin(angle) * r * 1.02f
                    drawLine(
                        color = HoneyGold.copy(alpha = 0.42f),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey),
                        strokeWidth = 7f,
                        cap = StrokeCap.Round,
                    )
                }
            }
        }
        "moon" -> {
            // Twinkling little sleepy stars
            val stars = listOf(
                Offset(cx - r * 0.72f, cy - r * 0.52f) to 0.0f,
                Offset(cx + r * 0.7f, cy - r * 0.38f) to 0.35f,
                Offset(cx - r * 0.58f, cy + r * 0.52f) to 0.65f,
                Offset(cx + r * 0.56f, cy + r * 0.46f) to 0.2f,
            )
            stars.forEach { (pt, off) ->
                val tw = 0.35f + 0.65f * abs(sin((t + off) * 2f * PI.toFloat()))
                drawCircle(HoneyGold.copy(alpha = tw * 0.85f), radius = 6f + tw * 5f, center = pt)
            }
        }
        "flower" -> {
            // Burst of playful floating pink petals after the ACHOO sneeze!
            if (t >= 0.70f) {
                val p = (t - 0.70f) / 0.30f
                repeat(6) { i ->
                    val angle = (i * 60f - 15f) * (PI.toFloat() / 180f)
                    val px = cx + cos(angle) * r * (0.38f + p * 0.68f)
                    val py = cy + sin(angle) * r * (0.38f + p * 0.68f)
                    drawCircle(
                        color = Color(0xFFE18FA0).copy(alpha = (1f - p) * 0.85f),
                        radius = 9f,
                        center = Offset(px, py),
                    )
                }
            }
        }
        else -> {
            // Apple, banana, orange: joyful bouncing sparkles/droplets
            repeat(5) { i ->
                val p = (t + i * 0.2f) % 1f
                val angle = (i * 72f + 20f) * (PI.toFloat() / 180f)
                val sx = cx + cos(angle) * r * (0.62f + p * 0.38f)
                val sy = cy + sin(angle) * r * (0.62f + p * 0.38f)
                drawCircle(
                    color = accent.copy(alpha = (1f - p) * 0.55f),
                    radius = 7f,
                    center = Offset(sx, sy),
                )
            }
        }
    }
}

private fun DrawScope.drawMiniHeart(center: Offset, size: Float, color: Color) {
    val path = Path().apply {
        moveTo(center.x, center.y + size * 0.9f)
        cubicTo(
            center.x - size * 1.3f, center.y,
            center.x - size * 0.8f, center.y - size * 1.1f,
            center.x, center.y - size * 0.3f,
        )
        cubicTo(
            center.x + size * 0.8f, center.y - size * 1.1f,
            center.x + size * 1.3f, center.y,
            center.x, center.y + size * 0.9f,
        )
        close()
    }
    drawPath(path, color = color)
}
