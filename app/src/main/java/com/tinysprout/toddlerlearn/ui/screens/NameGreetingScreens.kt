package com.tinysprout.toddlerlearn.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.ui.components.AmbientStorybookBackdrop
import com.tinysprout.toddlerlearn.ui.components.PLAYFUL_SPARK_PALETTE
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.drawSparkleStar
import com.tinysprout.toddlerlearn.ui.components.rememberBreathingScale
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.HoneyGold
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderAlt
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SageTintLight
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.SproutBadgeBorder
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.Terracotta
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
internal fun NameEntryContent(
    initialName: String,
    onSubmitName: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    val trimmed = nameInput.trim()
    val canContinue = trimmed.isNotEmpty()
    val layout = LocalAdaptiveLayout.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val pillShape = RoundedCornerShape(50)
    val ctaBreath = rememberBreathingScale(enabled = canContinue, amplitude = 0.025f, durationMs = 1700)

    fun submit() {
        if (!canContinue) return
        keyboardController?.hide()
        onSubmitName(trimmed)
    }

    val mascotBob by rememberInfiniteTransition(label = "nameMascot").animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nameMascotBob",
    )

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        AmbientStorybookBackdrop()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (layout.isLandscapeLike) 620.dp else 520.dp),
                shape = RoundedCornerShape(30.dp),
                color = WarmWhiteCard,
                shadowElevation = 4.dp,
                border = BorderStroke(1.5.dp, LinenBorder),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = if (layout.isCompactHeight) 24.dp else 34.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(if (layout.isTv) 118.dp else 96.dp)
                            .graphicsLayer { translationY = mascotBob * density },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(SageTintLight.copy(alpha = 0.65f), Color.Transparent),
                                    ),
                                ),
                        )
                        Image(
                            painter = painterResource(id = R.drawable.seedopy_mascot),
                            contentDescription = stringResource(R.string.icon_desc),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(if (layout.isTv) 104.dp else 84.dp)
                                .clip(CircleShape)
                                .border(2.dp, SproutBadgeBorder, CircleShape),
                        )
                    }

                    Text(
                        text = stringResource(R.string.name_entry_title),
                        style = if (layout.isTv) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { updated ->
                            if (updated.length <= 24) nameInput = updated
                        },
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = stringResource(R.string.name_entry_placeholder),
                                color = MutedGrayInk,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_face),
                                contentDescription = null,
                                tint = SagePrimary,
                            )
                        },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            color = CharcoalInk,
                            textAlign = TextAlign.Start,
                        ),
                        shape = RoundedCornerShape(22.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SagePrimary,
                            unfocusedBorderColor = LinenBorderAlt,
                            focusedContainerColor = CreamBackground,
                            unfocusedContainerColor = CreamBackground,
                            cursorColor = SagePrimary,
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { submit() },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("name_entry_input"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        OutlinedButton(
                            onClick = onBack,
                            shape = pillShape,
                            border = BorderStroke(1.dp, LinenBorderAlt),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = SoftStonePill,
                                contentColor = CharcoalInk,
                            ),
                            modifier = Modifier
                                .weight(0.9f)
                                .height(56.dp)
                                .adaptiveFocusHighlight(pillShape)
                                .testTag("name_entry_back_button"),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_back),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.back_label),
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        Button(
                            onClick = { submit() },
                            enabled = canContinue,
                            shape = pillShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SagePrimary,
                                contentColor = CreamBackground,
                                disabledContainerColor = SoftStonePill,
                                disabledContentColor = MutedGrayInk,
                            ),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = if (canContinue) 3.dp else 0.dp,
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(56.dp)
                                .graphicsLayer {
                                    scaleX = ctaBreath
                                    scaleY = ctaBreath
                                }
                                .adaptiveFocusHighlight(pillShape, focusColor = CharcoalInk)
                                .testTag("name_entry_continue_button"),
                        ) {
                            Text(
                                text = stringResource(R.string.name_entry_continue),
                                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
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
        }
    }
}

@Composable
internal fun GreetingCelebrationContent(
    childName: String,
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val pillShape = RoundedCornerShape(50)
    val voiceoverText = stringResource(R.string.greeting_voiceover_format, childName)
    var centerBurstKey by remember { mutableIntStateOf(0) }
    var leftBurstKey by remember { mutableIntStateOf(0) }
    var rightBurstKey by remember { mutableIntStateOf(0) }
    var tapHopKey by remember { mutableIntStateOf(0) }

    val heroPop = remember { Animatable(0f) }
    val ringWave = remember { Animatable(0f) }
    val namePop = remember { Animatable(0f) }
    val messageFade = remember { Animatable(0f) }
    val hopAnim = remember { Animatable(0f) }

    LaunchedEffect(childName) {
        centerBurstKey = 1
        soundEngine.playExcitingCelebration(settings.soundEnabled)
        heroPop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 260f))
    }

    LaunchedEffect(childName) {
        ringWave.snapTo(0f)
        ringWave.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    LaunchedEffect(childName) {
        delay(340L)
        namePop.animateTo(1f, spring(dampingRatio = 0.40f, stiffness = 290f))
    }

    LaunchedEffect(childName) {
        delay(560L)
        messageFade.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
    }

    // Playful staggered firework sparkle waves while the greeting plays
    LaunchedEffect(voiceoverText) {
        delay(240L)
        soundEngine.speakWord(voiceoverText, settings)
        delay(520L)
        leftBurstKey += 1
        delay(440L)
        rightBurstKey += 1
        delay(1200L)
        centerBurstKey += 1
        delay(950L)
        leftBurstKey += 1
        delay(320L)
        rightBurstKey += 1
    }

    LaunchedEffect(tapHopKey) {
        if (tapHopKey > 0) {
            hopAnim.snapTo(0f)
            hopAnim.animateTo(1f, tween(520, easing = LinearEasing))
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            soundEngine.stopSpeech()
        }
    }

    fun triggerFunPop(withSpeech: Boolean = false) {
        tapHopKey += 1
        centerBurstKey += 1
        leftBurstKey += 1
        rightBurstKey += 1
        if (withSpeech) {
            soundEngine.speakWord(voiceoverText, settings)
        } else {
            soundEngine.playGentleCelebration(settings.soundEnabled)
        }
    }

    val infinite = rememberInfiniteTransition(label = "greetingCelebration")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "letterWavePhase",
    )
    val mascotWaveTilt by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "waveTilt",
    )
    val mascotIdleBounce by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(920, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "idleBounce",
    )
    val nameFloatY by infinite.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nameFloat",
    )
    val nameTilt by infinite.animateFloat(
        initialValue = -2.2f,
        targetValue = 2.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "nameTilt",
    )
    val ctaBreath = rememberBreathingScale(enabled = true, amplitude = 0.036f, durationMs = 1280)

    val extraHopY = if (hopAnim.value > 0f && hopAnim.value < 1f) {
        -sin(hopAnim.value * PI.toFloat()) * 26f
    } else {
        0f
    }
    val extraHopScale = if (hopAnim.value > 0f && hopAnim.value < 1f) {
        1f + sin(hopAnim.value * PI.toFloat()) * 0.16f
    } else {
        1f
    }

    Box(modifier = modifier.fillMaxSize()) {
        AmbientStorybookBackdrop()
        RisingPartyBalloons()
        FloatingGreetingConfetti()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = if (layout.isLandscapeLike) 700.dp else 540.dp),
                shape = RoundedCornerShape(36.dp),
                color = WarmWhiteCard.copy(alpha = 0.96f),
                shadowElevation = 8.dp,
                border = BorderStroke(2.5.dp, HoneyGold.copy(alpha = 0.65f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    SunburstHalo(
                        tint = HoneyGold,
                        rayCount = 16,
                        alpha = 0.18f,
                        modifier = Modifier.matchParentSize(),
                    )

                    // Cheerful swaying rainbow pennant bunting draped along the top edge
                    RainbowBuntingGarland(
                        swayPhase = wavePhase,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .align(Alignment.TopCenter),
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = 24.dp,
                                end = 24.dp,
                                top = if (layout.isCompactHeight) 36.dp else 46.dp,
                                bottom = if (layout.isCompactHeight) 24.dp else 34.dp,
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(if (layout.isCompactHeight) 14.dp else 20.dp),
                    ) {
                        // Interactive hopping & waving Seedopy mascot with expanding shockwave ring
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(if (layout.isTv) 168.dp else 148.dp),
                        ) {
                            SunburstHalo(
                                tint = SagePrimary,
                                rayCount = 12,
                                alpha = 0.28f,
                                modifier = Modifier.fillMaxSize(),
                            )
                            if (ringWave.value < 0.99f) {
                                val rw = ringWave.value
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = HoneyGold.copy(alpha = (1f - rw) * 0.65f),
                                        radius = size.minDimension * (0.28f + rw * 0.30f),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                                            width = (8f * (1f - rw)).coerceAtLeast(2f),
                                        ),
                                    )
                                }
                            }
                            Surface(
                                onClick = { triggerFunPop(withSpeech = false) },
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(if (layout.isTv) 132.dp else 116.dp)
                                    .graphicsLayer {
                                        val s = (0.45f + 0.55f * heroPop.value) * extraHopScale
                                        scaleX = s
                                        scaleY = s
                                        translationY = (mascotIdleBounce + extraHopY) * density
                                        rotationZ = mascotWaveTilt
                                    },
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.seedopy_mascot),
                                    contentDescription = stringResource(R.string.icon_desc),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .border(3.5.dp, HoneyGold, CircleShape),
                                )
                            }
                            SparkleBurstOverlay(
                                burstKey = centerBurstKey,
                                particleCount = 20,
                                spreadFraction = 0.60f,
                                durationMs = 950,
                            )
                        }

                        // Fancy dancing rainbow "Hello!!!" + bouncy "<name>" ribbon
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            DancingRainbowWord(
                                word = "Hello!!!",
                                wavePhase = wavePhase,
                                fontSizeSp = if (layout.isTv) 50f else 44f,
                            )
                            Surface(
                                onClick = { triggerFunPop(withSpeech = false) },
                                shape = RoundedCornerShape(50),
                                color = SageTintLight.copy(alpha = 0.65f),
                                border = BorderStroke(2.dp, HoneyGold.copy(alpha = 0.65f)),
                                shadowElevation = 3.dp,
                                modifier = Modifier.graphicsLayer {
                                    val p = namePop.value
                                    alpha = p.coerceIn(0f, 1f)
                                    val s = (0.45f + 0.55f * p) * extraHopScale
                                    scaleX = s
                                    scaleY = s
                                    translationY = nameFloatY * density
                                    rotationZ = nameTilt
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    GreetingTwinkleStar(
                                        phase = wavePhase,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Text(
                                        text = childName,
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (layout.isTv) 52.sp else 42.sp,
                                        lineHeight = if (layout.isTv) 56.sp else 46.sp,
                                        color = Terracotta,
                                        textAlign = TextAlign.Center,
                                    )
                                    GreetingTwinkleStar(
                                        phase = wavePhase + PI.toFloat(),
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }

                        Text(
                            text = stringResource(R.string.greeting_message),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                            color = StoneInk,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .widthIn(max = 460.dp)
                                .graphicsLayer {
                                    val p = messageFade.value
                                    alpha = p
                                    translationY = (1f - p) * 14f * density
                                },
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = messageFade.value.coerceIn(0f, 1f) },
                        ) {
                            Surface(
                                onClick = { triggerFunPop(withSpeech = true) },
                                shape = pillShape,
                                color = SoftStonePill,
                                border = BorderStroke(1.dp, LinenBorderSubtle),
                                modifier = Modifier
                                    .height(54.dp)
                                    .adaptiveFocusHighlight(pillShape)
                                    .testTag("greeting_replay_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_volume_up),
                                        contentDescription = stringResource(R.string.greeting_replay),
                                        tint = CharcoalInk,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = stringResource(R.string.say_again),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CharcoalInk,
                                    )
                                }
                            }

                            Button(
                                onClick = onContinue,
                                shape = pillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SagePrimary,
                                    contentColor = CreamBackground,
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 14.dp),
                                modifier = Modifier
                                    .height(54.dp)
                                    .graphicsLayer {
                                        scaleX = ctaBreath
                                        scaleY = ctaBreath
                                    }
                                    .adaptiveFocusHighlight(pillShape, focusColor = CharcoalInk)
                                    .testTag("greeting_continue_button"),
                            ) {
                                Text(
                                    text = stringResource(R.string.greeting_lets_play),
                                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_forward),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    // Staggered side fireworks sparkles inside the card
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(end = 180.dp, bottom = 120.dp),
                    ) {
                        SparkleBurstOverlay(
                            burstKey = leftBurstKey,
                            particleCount = 14,
                            spreadFraction = 0.58f,
                            durationMs = 900,
                            originYFraction = 0.45f,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(start = 180.dp, bottom = 120.dp),
                    ) {
                        SparkleBurstOverlay(
                            burstKey = rightBurstKey,
                            particleCount = 14,
                            spreadFraction = 0.58f,
                            durationMs = 900,
                            originYFraction = 0.45f,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DancingRainbowWord(
    word: String,
    wavePhase: Float,
    fontSizeSp: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        word.forEachIndexed { idx, ch ->
            val pop = remember { Animatable(0f) }
            LaunchedEffect(word) {
                delay(120L + idx * 55L)
                pop.animateTo(1f, spring(dampingRatio = 0.40f, stiffness = 360f))
            }
            val color = PLAYFUL_SPARK_PALETTE[idx % PLAYFUL_SPARK_PALETTE.size]
            val bounceY = sin(wavePhase * 1.5f + idx * 0.65f) * 6f
            val wobbleDeg = sin(wavePhase * 1.2f + idx * 0.8f) * 6f
            Text(
                text = ch.toString(),
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 6f).sp,
                color = color,
                modifier = Modifier.graphicsLayer {
                    val p = pop.value
                    alpha = p.coerceIn(0f, 1f)
                    val s = 0.35f + 0.65f * p
                    scaleX = s
                    scaleY = s
                    translationY = bounceY * density
                    rotationZ = wobbleDeg
                },
            )
        }
    }
}

@Composable
private fun GreetingTwinkleStar(
    phase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val pulse = 0.78f + 0.28f * ((sin(phase * 2f) + 1f) * 0.5f)
        drawSparkleStar(
            center = Offset(size.width / 2f, size.height / 2f),
            radius = size.minDimension * 0.48f * pulse,
            color = HoneyGold,
        )
    }
}

@Composable
private fun RainbowBuntingGarland(
    swayPhase: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val flagCount = 9
        val margin = w * 0.04f
        val span = w - margin * 2f
        val step = span / flagCount
        val sway = sin(swayPhase) * 3.dp.toPx()

        val rope = androidx.compose.ui.graphics.Path().apply {
            moveTo(margin, 8.dp.toPx())
            quadraticTo(w / 2f, 28.dp.toPx() + sway, w - margin, 8.dp.toPx())
        }
        drawPath(
            path = rope,
            color = LinenBorderAlt,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.5.dp.toPx()),
        )

        for (i in 0 until flagCount) {
            val u0 = i.toFloat() / flagCount
            val u1 = (i + 1).toFloat() / flagCount
            val um = (u0 + u1) * 0.5f
            val x0 = margin + step * i + 2.dp.toPx()
            val x1 = margin + step * (i + 1) - 2.dp.toPx()
            val xm = (x0 + x1) * 0.5f
            val y0 = 8.dp.toPx() + 4f * u0 * (1f - u0) * (20.dp.toPx() + sway)
            val y1 = 8.dp.toPx() + 4f * u1 * (1f - u1) * (20.dp.toPx() + sway)
            val ym = 8.dp.toPx() + 4f * um * (1f - um) * (20.dp.toPx() + sway)
            val flagSway = sin(swayPhase * 1.3f + i * 0.6f) * 3.dp.toPx()

            val flag = androidx.compose.ui.graphics.Path().apply {
                moveTo(x0, y0)
                lineTo(x1, y1)
                lineTo(xm + flagSway, ym + 22.dp.toPx())
                close()
            }
            drawPath(
                path = flag,
                color = PLAYFUL_SPARK_PALETTE[i % PLAYFUL_SPARK_PALETTE.size].copy(alpha = 0.85f),
            )
        }
    }
}

private data class PartyBalloon(
    val xFrac: Float,
    val phaseOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val color: Color,
)

@Composable
private fun RisingPartyBalloons(modifier: Modifier = Modifier) {
    val balloons = remember {
        listOf(
            PartyBalloon(0.08f, 0.05f, 0.55f, 22f, Terracotta),
            PartyBalloon(0.18f, 0.58f, 0.45f, 18f, HoneyGold),
            PartyBalloon(0.84f, 0.25f, 0.52f, 23f, SagePrimary),
            PartyBalloon(0.93f, 0.72f, 0.48f, 19f, PLAYFUL_SPARK_PALETTE[4]),
            PartyBalloon(0.28f, 0.82f, 0.40f, 16f, PLAYFUL_SPARK_PALETTE[1]),
            PartyBalloon(0.74f, 0.45f, 0.42f, 17f, PLAYFUL_SPARK_PALETTE[5]),
        )
    }
    val progress by rememberInfiniteTransition(label = "partyBalloons").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "balloonRise",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val d = density
        balloons.forEach { b ->
            val t = (progress * b.speed + b.phaseOffset) % 1f
            val r = b.radiusDp * d
            val y = size.height + r * 2f - t * (size.height + r * 5f)
            val sway = sin(t * 2f * PI.toFloat() * 1.5f + b.phaseOffset * 8f) * 14f * d
            val x = size.width * b.xFrac + sway

            // Gentle curvy balloon string
            val stringPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(x, y + r * 1.15f)
                quadraticTo(x + sway * 0.35f, y + r * 2.1f, x - sway * 0.25f, y + r * 3.1f)
            }
            drawPath(
                path = stringPath,
                color = WarmGrayInk.copy(alpha = 0.28f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx()),
            )
            // Balloon body
            drawOval(
                color = b.color.copy(alpha = 0.72f),
                topLeft = Offset(x - r, y - r * 1.18f),
                size = androidx.compose.ui.geometry.Size(r * 2f, r * 2.34f),
            )
            // Soft glossy sheen highlight
            drawOval(
                color = Color.White.copy(alpha = 0.42f),
                topLeft = Offset(x - r * 0.56f, y - r * 0.76f),
                size = androidx.compose.ui.geometry.Size(r * 0.48f, r * 0.78f),
            )
        }
    }
}

private data class GreetingBit(
    val xFrac: Float,
    val phaseOffset: Float,
    val speed: Float,
    val sizeDp: Float,
    val shapeType: Int,
    val color: Color,
)

@Composable
private fun FloatingGreetingConfetti(modifier: Modifier = Modifier) {
    val bits = remember {
        val rng = Random(77)
        List(30) { idx ->
            GreetingBit(
                xFrac = 0.04f + rng.nextFloat() * 0.92f,
                phaseOffset = rng.nextFloat(),
                speed = 0.60f + rng.nextFloat() * 0.65f,
                sizeDp = if (idx % 3 == 0) 8f + rng.nextFloat() * 4f else 5f + rng.nextFloat() * 4f,
                shapeType = idx % 3,
                color = PLAYFUL_SPARK_PALETTE[idx % PLAYFUL_SPARK_PALETTE.size],
            )
        }
    }
    val infinite = rememberInfiniteTransition(label = "greetingConfetti")
    val progress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confettiFall",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val d = density
        bits.forEach { bit ->
            val t = (progress * bit.speed + bit.phaseOffset) % 1f
            val y = t * (size.height + 40f * d) - 20f * d
            val sway = sin((t * 2f * PI.toFloat()) + bit.phaseOffset * 6f) * 20f * d
            val x = size.width * bit.xFrac + sway
            val alpha = when {
                t < 0.08f -> t / 0.08f
                t > 0.86f -> (1f - t) / 0.14f
                else -> 1f
            } * 0.62f
            val c = bit.color.copy(alpha = alpha)
            val r = bit.sizeDp * d
            when (bit.shapeType) {
                0 -> drawSparkleStar(Offset(x, y), r, c)
                1 -> {
                    val spin = t * 360f + bit.phaseOffset * 180f
                    rotate(
                        degrees = spin,
                        pivot = Offset(x, y),
                    ) {
                        drawRoundRect(
                            color = c,
                            topLeft = Offset(x - r * 0.7f, y - r * 0.34f),
                            size = androidx.compose.ui.geometry.Size(r * 1.4f, r * 0.68f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                        )
                    }
                }
                else -> drawCircle(
                    color = c,
                    radius = r * 0.56f,
                    center = Offset(x + cos(t * 4f) * 3f, y),
                )
            }
        }
    }
}
