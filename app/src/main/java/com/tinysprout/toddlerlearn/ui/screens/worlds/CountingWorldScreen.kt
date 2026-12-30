package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.NUMBER_WORDS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.CountingTokenStyle
import com.tinysprout.toddlerlearn.ui.artwork.withViewBox
import com.tinysprout.toddlerlearn.ui.theme.AppleRed
import com.tinysprout.toddlerlearn.ui.theme.BeadColors
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.DisplayFontFamily
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSoft
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.SoftTrayBg
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.util.getTokenLayout
import com.tinysprout.toddlerlearn.util.toggleCountTile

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

    val words = NUMBER_WORDS[settings.language] ?: NUMBER_WORDS.values.first()
    val maxCount = 10

    fun announceNumber(num: Int) {
        if (num == maxCount) {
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
        } else {
            soundEngine.playChime(235.0, settings.soundEnabled, 0.18)
            onCountChange(result.selected)
        }
    }

    fun handleStartOver() {
        flipped = emptySet()
        selected = 0
        onCountChange(0)
        soundEngine.playChime(220.0, settings.soundEnabled, 0.22)
    }

    fun handleStepButton() {
        val next = if (selected < maxCount) selected + 1 else 0
        if (next == 0) {
            handleStartOver()
            return
        }
        flipped = flipped + next
        selected = next
        onCountChange(next)
        announceNumber(next)
    }

    val activeAccent = if (selected > 0) {
        if (tokenStyle == CountingTokenStyle.BEADS) BeadColors[selected - 1] else AppleRed
    } else {
        CharcoalInk
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Object style tabs + Start Over
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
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
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("counting_style_${style.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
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
                            )
                        }
                    }
                }
            }

            Surface(
                onClick = { handleStartOver() },
                shape = CircleShape,
                color = SoftStonePill,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("counting_start_over_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = StoneInk,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.start_over),
                        style = MaterialTheme.typography.labelLarge,
                        color = StoneInk,
                    )
                }
            }
        }

        // Main Flip Tray Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = if (selected > 0) selected.toString() else "–",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 60.sp,
                            lineHeight = 62.sp,
                            color = activeAccent,
                        )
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
                    }

                    if (selected > 0) {
                        Surface(
                            onClick = { soundEngine.speakWord(words[selected], settings) },
                            shape = CircleShape,
                            color = SoftTrayBg,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .size(52.dp)
                                .testTag("counting_say_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = words[selected],
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    }
                }

                // 10 Tactile 3D Flip Tiles
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val cols = when {
                        maxWidth >= 700.dp -> 5
                        maxWidth >= 480.dp -> 3
                        else -> 2
                    }
                    val rows = (1..maxCount).toList().chunked(cols)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowNums ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                                        tokenStyle = tokenStyle,
                                        accent = accent,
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
                }

                // Primary Count Button
                Button(
                    onClick = { handleStepButton() },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SagePrimary,
                        contentColor = CreamBackground,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .testTag("counting_step_button"),
                ) {
                    if (selected < maxCount) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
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
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.flip_all_back),
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                            color = CreamBackground,
                        )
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
    tokenStyle: CountingTokenStyle,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val flipEase = remember { CubicBezierEasing(0.22f, 1f, 0.36f, 1f) }
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(420, easing = flipEase),
        label = "flipTile_$num",
    )
    val density = LocalDensity.current.density
    val showBack = rotation > 90f

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = if (showBack) WarmWhiteCard else SoftTrayBg,
        border = BorderStroke(
            width = if (showBack && isSelected) 3.dp else 2.dp,
            color = if (showBack && isSelected) accent else LinenBorderSoft,
        ),
        modifier = modifier
            .aspectRatio(1f)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
            .testTag("counting_tile_$num"),
    ) {
        if (!showBack) {
            val layout = remember(num) { getTokenLayout(num) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    withViewBox(120f, 120f) {
                        val r = layout.radius
                        layout.points.forEach { pt ->
                            if (tokenStyle == CountingTokenStyle.BEADS) {
                                drawCircle(accent, r, Offset(pt.x, pt.y))
                                rotate(-24f, pivot = Offset(pt.x - r * 0.28f, pt.y - r * 0.3f)) {
                                    drawOval(
                                        color = WarmWhiteCard.copy(alpha = 0.24f),
                                        topLeft = Offset(pt.x - r * 0.64f, pt.y - r * 0.52f),
                                        size = Size(r * 0.72f, r * 0.44f),
                                    )
                                }
                                drawCircle(Color(0xFF3B2E26).copy(alpha = 0.24f), r * 0.24f, Offset(pt.x, pt.y))
                            } else {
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
                                        color = WarmWhiteCard.copy(alpha = 0.24f),
                                        topLeft = Offset(pt.x - r * 0.58f, pt.y - r * 0.46f),
                                        size = Size(r * 0.56f, r * 0.36f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = num.toString(),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (num == 10) 56.sp else 68.sp,
                    color = accent,
                )
            }
        }
    }
}
