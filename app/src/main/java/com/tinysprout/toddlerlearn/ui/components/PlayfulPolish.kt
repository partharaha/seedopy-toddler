package com.tinysprout.toddlerlearn.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import com.tinysprout.toddlerlearn.ui.theme.ApricotOrange
import com.tinysprout.toddlerlearn.ui.theme.ForestGreen
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SlateBlue
import com.tinysprout.toddlerlearn.ui.theme.SoftPlum
import com.tinysprout.toddlerlearn.ui.theme.Terracotta
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val PLAYFUL_SPARK_PALETTE = listOf(
    HoneyGold,
    ApricotOrange,
    Terracotta,
    SagePrimary,
    SlateBlue,
    SoftPlum,
    ForestGreen,
)

/**
 * Tactile rubbery squish on press-down and playful spring rebound on release.
 * Gives toddlers instant, satisfying physical feedback the moment their finger touches a card.
 */
@Composable
fun rememberPressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.94f,
    restingScale: Float = 1f,
): Float {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else restingScale,
        animationSpec = spring(
            dampingRatio = if (isPressed) 0.72f else 0.48f,
            stiffness = if (isPressed) 750f else 420f,
        ),
        label = "pressSquish",
    )
    return scale
}

/**
 * Gentle staggered fade + lift + scale entrance for cards inside grids or rounds.
 */
fun Modifier.staggeredEntrance(
    index: Int,
    triggerKey: Any = Unit,
    baseDelayMs: Int = 20,
    maxDelayMs: Int = 90,
): Modifier = if (index >= 12) {
    this
} else {
    composed {
        val progress = remember(triggerKey) { Animatable(0f) }
        LaunchedEffect(triggerKey) {
            val delayMs = (index * baseDelayMs).coerceAtMost(maxDelayMs)
            if (delayMs > 0) kotlinx.coroutines.delay(delayMs.toLong())
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing),
            )
        }
        this.graphicsLayer {
            val p = progress.value
            alpha = p
            val s = 0.96f + 0.04f * p
            scaleX = s
            scaleY = s
            translationY = (1f - p) * 14f * density
        }
    }
}

/**
 * Subtle idle breathing pulse for guiding toddler attention to a primary action button
 * or the next unflipped counting tile.
 */
@Composable
fun rememberBreathingScale(
    enabled: Boolean = true,
    amplitude: Float = 0.032f,
    durationMs: Int = 1800,
): Float {
    if (!enabled) return 1f
    val transition = rememberInfiniteTransition(label = "breathingPulse")
    val value by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f + amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breathingScale",
    )
    return value
}

/**
 * Softly rotating pastel radial rays rendered behind spotlight illustrations to give
 * every discovered letter, word, or match a joyful storybook "ta-da!" halo.
 */
@Composable
fun SunburstHalo(
    tint: Color,
    modifier: Modifier = Modifier,
    rayCount: Int = 12,
    alpha: Float = 0.22f,
    durationMs: Int = 22_000,
) {
    val infinite = rememberInfiniteTransition(label = "sunburst")
    val angleState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sunburstAngle",
    )

    Spacer(
        modifier = modifier
            .graphicsLayer {
                rotationZ = angleState.value
            }
            .drawWithCache {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val outerR = size.minDimension * 0.5f
                val innerR = outerR * 0.12f
                val stepDeg = 360f / rayCount
                val halfSlice = stepDeg * 0.26f
                val path = Path().apply {
                    for (i in 0 until rayCount) {
                        val base = i * stepDeg
                        val a1 = (base - halfSlice) * (PI.toFloat() / 180f)
                        val a2 = (base + halfSlice) * (PI.toFloat() / 180f)
                        moveTo(cx + cos(a1) * innerR, cy + sin(a1) * innerR)
                        lineTo(cx + cos(a1) * outerR, cy + sin(a1) * outerR)
                        lineTo(cx + cos(a2) * outerR, cy + sin(a2) * outerR)
                        lineTo(cx + cos(a2) * innerR, cy + sin(a2) * innerR)
                        close()
                    }
                }
                val brush = if (outerR > 0f) {
                    Brush.radialGradient(
                        colors = listOf(tint.copy(alpha = alpha), tint.copy(alpha = 0f)),
                        center = Offset(cx, cy),
                        radius = outerR,
                    )
                } else {
                    null
                }
                onDrawBehind {
                    if (brush != null) {
                        drawPath(path = path, brush = brush)
                    }
                }
            },
    )
}

private data class SparkDot(
    val angleRad: Float,
    val distFrac: Float,
    val sizePx: Float,
    val isStar: Boolean,
    val color: Color,
)

/**
 * Crisp non-blocking radial star & dot burst triggered whenever `burstKey` increments (> 0).
 * Perfect for rewarding taps on words, letters, colors, counting beads, and peekaboo reveals.
 */
@Composable
fun SparkleBurstOverlay(
    burstKey: Int,
    modifier: Modifier = Modifier,
    particleCount: Int = 14,
    spreadFraction: Float = 0.46f,
    durationMs: Int = 680,
    colors: List<Color> = PLAYFUL_SPARK_PALETTE,
    originYFraction: Float = 0.5f,
) {
    val progress = remember(burstKey) { Animatable(if (burstKey > 0) 0f else 1f) }
    val particles = remember(burstKey, particleCount, colors) {
        val rng = Random(burstKey * 131 + 17)
        List(particleCount) { idx ->
            val baseAngle = (idx.toFloat() / particleCount) * 2f * PI.toFloat()
            SparkDot(
                angleRad = baseAngle + (rng.nextFloat() - 0.5f) * 0.35f,
                distFrac = spreadFraction * (0.65f + rng.nextFloat() * 0.5f),
                sizePx = if (idx % 2 == 0) 9f + rng.nextFloat() * 6f else 5f + rng.nextFloat() * 4f,
                isStar = idx % 2 == 0,
                color = colors[idx % colors.size],
            )
        }
    }

    LaunchedEffect(burstKey) {
        if (burstKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(durationMs, easing = FastOutSlowInEasing))
        }
    }

    if (burstKey <= 0 || progress.value >= 0.995f) return

    val starPath = remember { Path() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val t = progress.value
        val easeOut = 1f - (1f - t) * (1f - t)
        val alpha = (1f - t * t).coerceIn(0f, 1f)
        val origin = Offset(size.width / 2f, size.height * originYFraction)
        val baseRadius = size.minDimension

        // Delicate expanding ring on burst start
        if (t < 0.7f) {
            val rp = t / 0.7f
            drawCircle(
                color = colors.first().copy(alpha = (1f - rp) * 0.36f),
                radius = baseRadius * (0.14f + rp * spreadFraction * 0.85f),
                center = origin,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = (5f * (1f - rp)).coerceAtLeast(1.5f),
                ),
            )
        }

        particles.forEach { p ->
            val d = baseRadius * p.distFrac * easeOut
            val x = origin.x + cos(p.angleRad) * d
            val y = origin.y + sin(p.angleRad) * d - t * 14f
            val sz = p.sizePx * (1.1f - t * 0.55f)
            val c = p.color.copy(alpha = alpha)
            if (p.isStar) {
                drawSparkleStar(Offset(x, y), sz, c, reusePath = starPath)
            } else {
                drawCircle(color = c, radius = sz * 0.55f, center = Offset(x, y))
            }
        }
    }
}

private data class AmbientOrb(
    val xFrac: Float,
    val yFrac: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val driftDp: Float,
    val color: Color,
    val alpha: Float,
)

/**
 * Calm, sensory-friendly drifting pastel orbs and tiny twinkling stars behind Home
 * so Seedopy feels like a living sunlit nursery storybook.
 */
@Composable
fun AmbientStorybookBackdrop(modifier: Modifier = Modifier) {
    val orbs = remember {
        listOf(
            AmbientOrb(0.10f, 0.14f, 44f, 0.0f, 14f, HoneyGold, 0.08f),
            AmbientOrb(0.88f, 0.10f, 52f, 1.4f, 18f, SagePrimary, 0.07f),
            AmbientOrb(0.76f, 0.44f, 36f, 2.7f, 12f, SlateBlue, 0.06f),
            AmbientOrb(0.14f, 0.58f, 48f, 4.1f, 16f, ApricotOrange, 0.06f),
            AmbientOrb(0.90f, 0.80f, 56f, 5.2f, 14f, SoftPlum, 0.06f),
            AmbientOrb(0.24f, 0.90f, 38f, 3.3f, 12f, SagePrimary, 0.06f),
        )
    }
    val stars = remember {
        listOf(
            Triple(0.22f, 0.08f, 0.0f),
            Triple(0.72f, 0.18f, 0.35f),
            Triple(0.08f, 0.36f, 0.62f),
            Triple(0.93f, 0.52f, 0.18f),
            Triple(0.50f, 0.72f, 0.81f),
        )
    }

    val starPath = remember { Path() }
    val infinite = rememberInfiniteTransition(label = "storybookAmbient")
    val phaseState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ambientPhase",
    )

    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val d = density
                val orbBrushes = orbs.map { orb ->
                    val r = orb.radiusDp * d
                    Brush.radialGradient(
                        colors = listOf(orb.color.copy(alpha = orb.alpha), orb.color.copy(alpha = 0f)),
                        center = Offset.Zero,
                        radius = r,
                    )
                }
                onDrawBehind {
                    val phase = phaseState.value
                    orbs.forEachIndexed { idx, orb ->
                        val cx = size.width * orb.xFrac + sin(phase + orb.phaseOffset) * orb.driftDp * d * 0.6f
                        val cy = size.height * orb.yFrac + cos(phase + orb.phaseOffset) * orb.driftDp * d
                        translate(left = cx, top = cy) {
                            drawCircle(
                                brush = orbBrushes[idx],
                                radius = orb.radiusDp * d,
                                center = Offset.Zero,
                            )
                        }
                    }
                    stars.forEach { (xf, yf, offset) ->
                        val wave = (sin(phase * 2f + offset * 2f * PI.toFloat()) + 1f) * 0.5f
                        drawSparkleStar(
                            center = Offset(size.width * xf, size.height * yf),
                            radius = (4.5f + 4f * wave) * d,
                            color = HoneyGold.copy(alpha = 0.14f + 0.24f * wave),
                            reusePath = starPath,
                        )
                    }
                }
            },
    )
}

/**
 * Tiny golden 4-point star drawn cleanly inside any Canvas or overlay.
 */
fun DrawScope.drawSparkleStar(
    center: Offset,
    radius: Float,
    color: Color,
    reusePath: Path? = null,
) {
    if (radius <= 0.4f) return
    val inner = radius * 0.28f
    val path = (reusePath ?: Path()).apply {
        reset()
        moveTo(center.x, center.y - radius)
        quadraticTo(center.x + inner * 0.4f, center.y - inner * 0.4f, center.x + radius, center.y)
        quadraticTo(center.x + inner * 0.4f, center.y + inner * 0.4f, center.x, center.y + radius)
        quadraticTo(center.x - inner * 0.4f, center.y + inner * 0.4f, center.x - radius, center.y)
        quadraticTo(center.x - inner * 0.4f, center.y - inner * 0.4f, center.x, center.y - radius)
        close()
    }
    drawPath(path, color = color)
}

/**
 * Soft floating star badge for explored tiles (e.g., Alphabet letters discovered).
 */
@Composable
fun TinyGoldStarBadge(
    modifier: Modifier = Modifier,
    color: Color = HoneyGold,
) {
    val starPath = remember { Path() }
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f)
            val r = size.minDimension * 0.48f
            drawCircle(color = WarmWhiteCard, radius = r * 1.15f, center = c)
            drawSparkleStar(center = c, radius = r * 0.92f, color = color, reusePath = starPath)
        }
    }
}
