package com.tinysprout.toddlerlearn.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.ui.artwork.withViewBox
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.IntroStageBg
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderAlt
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SlateBlue
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.SproutBadgeBg
import com.tinysprout.toddlerlearn.ui.theme.SproutBadgeBorder
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.Terracotta
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.util.LANDING_INTRO_DURATION_MS
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LandingExperienceScreen(
    phase: LandingPhase,
    onIntroComplete: () -> Unit,
    onSelectAgeResponse: (Boolean) -> Unit,
    onReturnToAgeCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (phase) {
        LandingPhase.INTRO -> IntroPhaseContent(onIntroComplete = onIntroComplete, modifier = modifier)
        LandingPhase.AGE_CHECK -> AgeCheckContent(onSelectAgeResponse = onSelectAgeResponse, modifier = modifier)
        LandingPhase.UNDER_DEVELOPMENT -> {
            BackHandler(onBack = onReturnToAgeCheck)
            UnderDevelopmentContent(onReturnToAgeCheck = onReturnToAgeCheck, modifier = modifier)
        }
        LandingPhase.HOME -> Unit
    }
}

@Composable
private fun IntroPhaseContent(
    onIntroComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bloomEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val stemProgress = remember { Animatable(0f) }
    val leftLeafProgress = remember { Animatable(0f) }
    val rightLeafProgress = remember { Animatable(0f) }
    val bloom1 = remember { Animatable(0f) }
    val bloom2 = remember { Animatable(0f) }
    val bloom3 = remember { Animatable(0f) }
    val bloom4 = remember { Animatable(0f) }
    val barProgress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            delay(150)
            stemProgress.animateTo(1f, tween(900, easing = bloomEase))
        }
        launch {
            delay(550)
            leftLeafProgress.animateTo(1f, tween(800, easing = bloomEase))
        }
        launch {
            delay(750)
            rightLeafProgress.animateTo(1f, tween(800, easing = bloomEase))
        }
        launch {
            delay(1150)
            bloom1.animateTo(1f, tween(750, easing = bloomEase))
        }
        launch {
            delay(1850)
            bloom2.animateTo(1f, tween(750, easing = bloomEase))
        }
        launch {
            delay(2550)
            bloom3.animateTo(1f, tween(750, easing = bloomEase))
        }
        launch {
            delay(3250)
            bloom4.animateTo(1f, tween(750, easing = bloomEase))
        }
        launch {
            barProgress.animateTo(1f, tween(LANDING_INTRO_DURATION_MS.toInt(), easing = LinearEasing))
        }
        delay(LANDING_INTRO_DURATION_MS)
        onIntroComplete()
    }

    val infinite = rememberInfiniteTransition(label = "introFloat")
    val sunFloatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(2250, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sunY",
    )
    val noteFloatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "noteY",
    )
    val noteRotate by infinite.animateFloat(
        initialValue = -4f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "noteRot",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                // Storybook animation stage
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = IntroStageBg,
                    border = BorderStroke(1.dp, Color(0xFFEFE6D8)),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 22.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(44.dp)
                                    .offset(y = sunFloatY.dp),
                            ) {
                                withViewBox(60f, 60f) {
                                    drawCircle(Color(0xFFEAB44A), 15f, Offset(30f, 30f))
                                    drawCircle(Color(0xFF2D241E), 2f, Offset(25f, 28f))
                                    drawCircle(Color(0xFF2D241E), 2f, Offset(35f, 28f))
                                    val smile = Path().apply {
                                        moveTo(26f, 33f)
                                        quadraticTo(30f, 37f, 34f, 33f)
                                    }
                                    drawPath(smile, Color(0xFF2D241E), style = Stroke(2f, cap = StrokeCap.Round))
                                }
                            }
                            Canvas(
                                modifier = Modifier
                                    .size(36.dp)
                                    .graphicsLayer {
                                        translationY = noteFloatY * density
                                        rotationZ = noteRotate
                                    },
                            ) {
                                withViewBox(48f, 48f) {
                                    val stem = Path().apply {
                                        moveTo(20f, 34f); lineTo(20f, 14f); lineTo(34f, 10f); lineTo(34f, 30f)
                                    }
                                    drawPath(stem, SagePrimary, style = Stroke(3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    drawCircle(Terracotta, 5f, Offset(15f, 35f))
                                    drawCircle(HoneyGold, 5f, Offset(29f, 31f))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                IntroBloomPill(progress = bloom1.value) {
                                    Text(
                                        text = "Aa",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Terracotta,
                                    )
                                    Text(
                                        text = stringResource(R.string.intro_badge_letters),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = StoneInk,
                                    )
                                }
                                IntroBloomPill(progress = bloom3.value) {
                                    Canvas(modifier = Modifier.size(22.dp)) {
                                        withViewBox(40f, 40f) {
                                            drawCircle(Terracotta, 8f, Offset(14f, 20f))
                                            val tri = Path().apply {
                                                moveTo(28f, 12f); lineTo(36f, 28f); lineTo(20f, 28f); close()
                                            }
                                            drawPath(tri, HoneyGold)
                                        }
                                    }
                                    Text(
                                        text = stringResource(R.string.intro_badge_shapes),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = StoneInk,
                                    )
                                }
                            }

                            // Growing center sprout
                            Canvas(modifier = Modifier.size(96.dp)) {
                                withViewBox(120f, 120f) {
                                    drawOval(Color(0xFFC9B7A2), Offset(26f, 91f), Size(68f, 18f))
                                    val stemH = 50f * stemProgress.value
                                    if (stemH > 0.5f) {
                                        drawRoundRect(
                                            color = SagePrimary,
                                            topLeft = Offset(57f, 98f - stemH),
                                            size = Size(6f, stemH),
                                            cornerRadius = CornerRadius(3f, 3f),
                                        )
                                    }
                                    if (leftLeafProgress.value > 0.02f) {
                                        val s = leftLeafProgress.value
                                        val leafL = Path().apply {
                                            moveTo(58f, 64f)
                                            cubicTo(
                                                58f - 22f * s, 64f - 4f * s,
                                                58f - 30f * s, 64f - 22f * s,
                                                58f - 18f * s, 64f - 30f * s,
                                            )
                                            cubicTo(
                                                58f - 8f * s, 64f - 36f * s,
                                                58f, 64f - 20f * s,
                                                58f, 64f,
                                            )
                                            close()
                                        }
                                        drawPath(leafL, Color(0xFF6B9E78))
                                    }
                                    if (rightLeafProgress.value > 0.02f) {
                                        val s = rightLeafProgress.value
                                        val leafR = Path().apply {
                                            moveTo(62f, 56f)
                                            cubicTo(
                                                62f + 22f * s, 56f - 4f * s,
                                                62f + 30f * s, 56f - 22f * s,
                                                62f + 18f * s, 56f - 30f * s,
                                            )
                                            cubicTo(
                                                62f + 8f * s, 56f - 36f * s,
                                                62f, 56f - 20f * s,
                                                62f, 56f,
                                            )
                                            close()
                                        }
                                        drawPath(leafR, Color(0xFF4E8464))
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                IntroBloomPill(progress = bloom2.value) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(Terracotta))
                                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(HoneyGold))
                                        Box(modifier = Modifier.size(11.dp).clip(CircleShape).background(SlateBlue))
                                    }
                                    Text(
                                        text = stringResource(R.string.intro_badge_numbers),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = StoneInk,
                                    )
                                }
                                IntroBloomPill(progress = bloom4.value) {
                                    Canvas(modifier = Modifier.size(22.dp)) {
                                        withViewBox(36f, 36f) {
                                            drawCircle(Color(0xFFB5842A), 10f, Offset(18f, 20f))
                                            drawOval(Color(0xFFC99B3B), Offset(10f, 3f), Size(6f, 12f))
                                            drawOval(Color(0xFFC99B3B), Offset(20f, 3f), Size(6f, 12f))
                                            drawCircle(Color(0xFF2D241E), 1.5f, Offset(15f, 19f))
                                            drawCircle(Color(0xFF2D241E), 1.5f, Offset(21f, 19f))
                                        }
                                    }
                                    Text(
                                        text = stringResource(R.string.intro_badge_peekaboo),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = StoneInk,
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.intro_welcome),
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.intro_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.widthIn(max = 420.dp),
                    )
                }

                Column(
                    modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(SoftStonePill),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(barProgress.value.coerceIn(0f, 1f))
                                .clip(CircleShape)
                                .background(SagePrimary),
                        )
                    }

                    TextButton(
                        onClick = onIntroComplete,
                        modifier = Modifier.testTag("intro_skip_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.intro_skip),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedGrayInk,
                            textDecoration = TextDecoration.Underline,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IntroBloomPill(
    progress: Float,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .graphicsLayer {
                alpha = progress.coerceIn(0f, 1f)
                val s = 0.72f + 0.28f * progress
                scaleX = s
                scaleY = s
                translationY = (1f - progress) * 16f * density
                transformOrigin = TransformOrigin.Center
            },
        shape = RoundedCornerShape(16.dp),
        color = WarmWhiteCard,
        border = BorderStroke(1.dp, LinenBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            content()
        }
    }
}

@Composable
private fun AgeCheckContent(
    onSelectAgeResponse: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.tinysprout_icon),
                    contentDescription = stringResource(R.string.icon_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, LinenBorderSubtle, RoundedCornerShape(20.dp)),
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.age_check_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.age_check_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                        textAlign = TextAlign.Center,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { onSelectAgeResponse(true) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SagePrimary,
                            contentColor = CreamBackground,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("age_check_yes_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.age_check_yes),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        )
                    }

                    OutlinedButton(
                        onClick = { onSelectAgeResponse(false) },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LinenBorderAlt),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SoftStonePill,
                            contentColor = CharcoalInk,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("age_check_no_button"),
                    ) {
                        Text(
                            text = stringResource(R.string.age_check_no),
                            style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnderDevelopmentContent(
    onReturnToAgeCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                Surface(
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    color = SproutBadgeBg,
                    border = BorderStroke(1.dp, SproutBadgeBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = SagePrimary,
                            modifier = Modifier.size(40.dp),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.under_dev_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.under_dev_body_1),
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = StoneInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.under_dev_body_2),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                        textAlign = TextAlign.Center,
                    )
                }

                Button(
                    onClick = onReturnToAgeCheck,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftStonePill,
                        contentColor = CharcoalInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("under_dev_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.back_label),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}
