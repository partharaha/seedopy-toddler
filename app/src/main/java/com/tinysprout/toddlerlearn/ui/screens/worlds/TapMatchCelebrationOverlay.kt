package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.ui.theme.ApricotOrange
import com.tinysprout.toddlerlearn.ui.theme.ForestGreen
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SlateBlue
import com.tinysprout.toddlerlearn.ui.theme.SoftPlum
import com.tinysprout.toddlerlearn.ui.theme.Terracotta
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,
    val startY: Float,
    val speed: Float,
    val driftAmp: Float,
    val driftPhase: Float,
    val spinSpeed: Float,
    val width: Float,
    val height: Float,
    val color: Color,
    val isCircle: Boolean,
)

private data class SparkleParticle(
    val angleRad: Float,
    val maxDistFraction: Float,
    val phaseOffset: Float,
    val radius: Float,
    val color: Color,
)

private val CONFETTI_PALETTE = listOf(
    Terracotta,
    HoneyGold,
    SagePrimary,
    SlateBlue,
    ApricotOrange,
    SoftPlum,
    ForestGreen,
)

/**
 * Non-blocking joyful celebration layer featuring falling colorful confetti,
 * flying twinkling sparkles, and illustrated storybook clapping hands.
 */
@Composable
fun TapMatchCelebrationOverlay(
    roundKey: Int,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val confetti = remember(roundKey) {
        val rng = Random(roundKey * 97 + 13)
        List(44) { idx ->
            ConfettiPiece(
                xFraction = rng.nextFloat(),
                startY = -0.1f - rng.nextFloat() * 0.65f,
                speed = 0.34f + rng.nextFloat() * 0.38f,
                driftAmp = 0.025f + rng.nextFloat() * 0.045f,
                driftPhase = rng.nextFloat() * 2f * PI.toFloat(),
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (160f + rng.nextFloat() * 240f),
                width = 10f + rng.nextFloat() * 10f,
                height = 16f + rng.nextFloat() * 14f,
                color = CONFETTI_PALETTE[idx % CONFETTI_PALETTE.size],
                isCircle = idx % 4 == 0,
            )
        }
    }
    val sparkles = remember(roundKey) {
        val rng = Random(roundKey * 43 + 7)
        List(20) { idx ->
            SparkleParticle(
                angleRad = (idx / 20f) * 2f * PI.toFloat() + rng.nextFloat() * 0.2f,
                maxDistFraction = 0.26f + rng.nextFloat() * 0.28f,
                phaseOffset = rng.nextFloat(),
                radius = 10f + rng.nextFloat() * 12f,
                color = if (idx % 3 == 0) WarmWhiteCard else if (idx % 2 == 0) HoneyGold else ApricotOrange,
            )
        }
    }

    val burstProgress = remember(roundKey) { Animatable(0f) }
    LaunchedEffect(roundKey) {
        burstProgress.snapTo(0f)
        burstProgress.animateTo(1f, tween(durationMillis = 3200, easing = LinearEasing))
    }

    val infinite = rememberInfiniteTransition(label = "celebrationLoop")
    // Full double-clap cycle (0..2) so consecutive claps tilt playfully in opposite directions
    val cycle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1080, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "clapDoubleCycle",
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sparkleTwinkle",
    )

    val clapIndex = cycle.toInt() // 0 or 1
    val phase = cycle - clapIndex // 0..1 within a single clap
    val swayDir = if (clapIndex % 2 == 0) 1f else -1f

    // Crisp cartoon frame swap timing:
    // 0.00..0.38 -> hands open wide (anticipation pull-back)
    // 0.38..0.78 -> hands slapped together (held impact + juicy bounce)
    // 0.78..1.00 -> rebound back open
    val isClapClosed = phase in 0.38f..0.78f

    // Impact progress right after palms smack together (0..1)
    val impactProgress = if (phase in 0.38f..0.92f) {
        (phase - 0.38f) / 0.54f
    } else {
        -1f
    }
    val impactPop = if (impactProgress in 0f..0.36f) {
        sin((impactProgress / 0.36f) * PI.toFloat())
    } else {
        0f
    }

    // Playful squash, pop & alternating cheerful tilt
    val handScaleX: Float
    val handScaleY: Float
    val handTiltDeg: Float
    val handShiftY: Float
    when {
        phase < 0.38f -> {
            // Pull apart slightly wider in joyful anticipation
            val p = phase / 0.38f
            val ease = sin(p * PI.toFloat() * 0.5f)
            handScaleX = 1.0f + 0.06f * ease
            handScaleY = 1.0f - 0.03f * ease
            handTiltDeg = -4f * swayDir * ease
            handShiftY = 3f * ease
        }
        phase < 0.78f -> {
            // Snappy clap impact pop & joyful upward lift
            val p = (phase - 0.38f) / 0.40f
            val bounce = sin((p * 1.4f).coerceAtMost(1f) * PI.toFloat()) * (1f - p * 0.6f)
            handScaleX = 1.0f + 0.09f * bounce
            handScaleY = 1.0f + 0.11f * bounce
            handTiltDeg = 4.5f * swayDir * (0.4f + 0.6f * (1f - p))
            handShiftY = -9f * bounce
        }
        else -> {
            // Light bouncy rebound back open
            val p = (phase - 0.78f) / 0.22f
            handScaleX = 1.0f - 0.02f * (1f - p)
            handScaleY = 1.0f + 0.02f * (1f - p)
            handTiltDeg = 1.5f * swayDir * (1f - p)
            handShiftY = 2f * sin(p * PI.toFloat())
        }
    }

    val openPainter = painterResource(id = R.drawable.img_clap_open)
    val closedPainter = painterResource(id = R.drawable.img_clap_closed)
    val badgeSize = if (layout.isTv) 216.dp else 178.dp

    Box(modifier = modifier.fillMaxSize()) {
        // Confetti & flying sparkles layer across the whole viewport
        Canvas(modifier = Modifier.fillMaxSize()) {
            val t = burstProgress.value
            val fadeOut = if (t > 0.82f) (1f - t) / 0.18f else 1f

            // Falling confetti ribbons & dots
            confetti.forEach { piece ->
                val yNorm = piece.startY + t * (1.35f + piece.speed)
                if (yNorm in -0.1f..1.12f) {
                    val xNorm = piece.xFraction + sin(t * 7f + piece.driftPhase) * piece.driftAmp
                    val cx = xNorm * size.width
                    val cy = yNorm * size.height
                    val c = piece.color.copy(alpha = (0.92f * fadeOut).coerceIn(0f, 1f))
                    if (piece.isCircle) {
                        drawCircle(color = c, radius = piece.width * 0.65f, center = Offset(cx, cy))
                    } else {
                        rotate(degrees = t * piece.spinSpeed, pivot = Offset(cx, cy)) {
                            drawRoundRect(
                                color = c,
                                topLeft = Offset(cx - piece.width / 2f, cy - piece.height / 2f),
                                size = Size(piece.width, piece.height),
                                cornerRadius = CornerRadius(4f, 4f),
                            )
                        }
                    }
                }
            }

            // Flying 4-point sparkles radiating outward from center
            val origin = Offset(size.width / 2f, size.height * 0.42f)
            val maxDim = size.minDimension
            sparkles.forEach { sp ->
                val p = (twinkle + sp.phaseOffset) % 1f
                val dist = p * sp.maxDistFraction * maxDim
                val pos = Offset(
                    x = origin.x + cos(sp.angleRad) * dist,
                    y = origin.y + sin(sp.angleRad) * dist - p * 40f,
                )
                val alpha = (sin(p * PI.toFloat()) * 0.95f).coerceIn(0f, 1f)
                val rad = sp.radius * (0.55f + 0.6f * sin(p * PI.toFloat()))
                drawFourPointSparkle(
                    center = pos,
                    radius = rad,
                    color = sp.color.copy(alpha = alpha),
                )
            }
        }

        // Storybook illustrated clapping hands hovering cleanly at bottom-center
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = if (layout.isTv || layout.isCompactHeight) 10.dp else 20.dp)
                .size(badgeSize),
        ) {
            // Badge backdrop, pulsing golden halo, shockwave ring & burst rays
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.42f

                // Soft grounding shadow beneath badge
                drawCircle(
                    color = Color(0xFF292524).copy(alpha = 0.09f),
                    radius = r * (0.98f + impactPop * 0.06f),
                    center = Offset(cx, cy + 7f),
                )

                // Sunlit cream medallion
                drawCircle(
                    color = WarmWhiteCard.copy(alpha = 0.97f),
                    radius = r * (0.96f + impactPop * 0.07f),
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = HoneyGold.copy(alpha = 0.30f + impactPop * 0.48f),
                    radius = r * (0.96f + impactPop * 0.07f),
                    center = Offset(cx, cy),
                    style = Stroke(width = 6f),
                )

                // Expanding golden shockwave ring right at clap impact
                if (impactProgress in 0f..1f) {
                    val ringAlpha = (1f - impactProgress).coerceIn(0f, 1f) * 0.55f
                    drawCircle(
                        color = HoneyGold.copy(alpha = ringAlpha),
                        radius = r * (0.34f + impactProgress * 0.72f),
                        center = Offset(cx, cy - r * 0.14f),
                        style = Stroke(width = (8f * (1f - impactProgress)).coerceAtLeast(2f)),
                    )
                }

                // Radiating comic clap rays & twinkling mini-stars above fingertips
                if (impactProgress in 0f..0.72f) {
                    val p = impactProgress / 0.72f
                    val alpha = (1f - p).coerceIn(0f, 1f)
                    val rayOrigin = Offset(cx, cy - r * 0.24f)
                    val rayAngles = listOf(-142f, -116f, -90f, -64f, -38f)
                    rayAngles.forEachIndexed { idx, deg ->
                        val rad = deg * (PI.toFloat() / 180f)
                        val lenBoost = if (idx == 2) 1.2f else 1f
                        val startDist = r * (0.42f + p * 0.16f)
                        val endDist = r * (0.64f + p * 0.28f) * lenBoost
                        drawLine(
                            color = (if (idx % 2 == 0) HoneyGold else ApricotOrange).copy(alpha = alpha),
                            start = Offset(rayOrigin.x + cos(rad) * startDist, rayOrigin.y + sin(rad) * startDist),
                            end = Offset(rayOrigin.x + cos(rad) * endDist, rayOrigin.y + sin(rad) * endDist),
                            strokeWidth = (7f * (1f - p * 0.35f)).coerceAtLeast(3f),
                            cap = StrokeCap.Round,
                        )
                    }

                    drawFourPointSparkle(
                        center = Offset(cx - r * (0.68f + p * 0.18f), cy - r * (0.44f + p * 0.18f)),
                        radius = r * 0.13f * alpha,
                        color = Terracotta.copy(alpha = alpha),
                    )
                    drawFourPointSparkle(
                        center = Offset(cx + r * (0.68f + p * 0.18f), cy - r * (0.42f + p * 0.20f)),
                        radius = r * 0.13f * alpha,
                        color = SagePrimary.copy(alpha = alpha),
                    )
                }
            }

            // Crisp transparent storybook hands artwork animated with keyframed squash/bounce/tilt
            Image(
                painter = if (isClapClosed) closedPainter else openPainter,
                contentDescription = stringResource(R.string.clapping_hands_desc),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(badgeSize * 0.78f)
                    .graphicsLayer {
                        scaleX = handScaleX
                        scaleY = handScaleY
                        rotationZ = handTiltDeg
                        translationY = handShiftY * density
                    },
            )
        }
    }
}

private fun DrawScope.drawFourPointSparkle(
    center: Offset,
    radius: Float,
    color: Color,
) {
    if (radius <= 0.5f) return
    val inner = radius * 0.26f
    val path = Path().apply {
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}
