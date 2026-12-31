package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.COLOR_SHAPE_ITEMS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.ColorShapeItem
import com.tinysprout.toddlerlearn.model.ColorShapeKind
import com.tinysprout.toddlerlearn.model.ShapeKind
import com.tinysprout.toddlerlearn.model.SupportedLanguage
import com.tinysprout.toddlerlearn.ui.artwork.ShapeGraphic
import com.tinysprout.toddlerlearn.ui.components.SparkleBurstOverlay
import com.tinysprout.toddlerlearn.ui.components.SunburstHalo
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight

@Composable
fun ColorsShapesWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeKind by remember { mutableStateOf(ColorShapeKind.COLOR) }
    var selected by remember { mutableStateOf<ColorShapeItem?>(null) }
    var rippleKey by remember { mutableIntStateOf(0) }

    val items = remember(activeKind) {
        COLOR_SHAPE_ITEMS.filter { it.kind == activeKind }
    }

    val rippleProgress = remember { Animatable(1f) }
    LaunchedEffect(rippleKey) {
        if (rippleKey > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(760, easing = FastOutSlowInEasing))
        }
    }

    val stageFloatState = rememberInfiniteTransition(label = "stageFloat").animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "swatchFloat",
    )

    val animatedStageBg by animateColorAsState(
        targetValue = selected?.softBg ?: WarmWhiteCard,
        animationSpec = tween(320),
        label = "stageSoftBg",
    )

    fun switchKind(next: ColorShapeKind) {
        activeKind = next
        selected = null
    }

    fun handleTap(item: ColorShapeItem) {
        selected = item
        rippleKey += 1
        soundEngine.playChime(item.noteFreq, settings.soundEnabled)
        soundEngine.speakWord(item.label.pick(settings.language), settings)
        onExplore()
    }

    val layout = LocalAdaptiveLayout.current
    val columns = layout.colorsColumns
    val compactVertical = layout.isTv || layout.isCompactHeight
    val showListenLabel = layout.availableWidth >= 420.dp
    val stageBoxSize = if (compactVertical) 104.dp else 132.dp
    val stageSwatchSize = if (compactVertical) 84.dp else 104.dp
    val tileMinHeight = if (compactVertical) 144.dp else 164.dp

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
        modifier = modifier.fillMaxSize(),
    ) {
        // Mode tabs
        item(span = { GridItemSpan(columns) }) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SoftStonePill)
                    .padding(5.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ColorShapeKind.entries.forEach { kind ->
                    val isActive = activeKind == kind
                    Surface(
                        onClick = { switchKind(kind) },
                        shape = CircleShape,
                        color = if (isActive) WarmWhiteCard else Color.Transparent,
                        shadowElevation = if (isActive) 1.5.dp else 0.dp,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .adaptiveFocusHighlight(CircleShape)
                            .testTag("colors_tab_${kind.name.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (kind == ColorShapeKind.COLOR) {
                                    stringResource(R.string.colors_tab)
                                } else {
                                    stringResource(R.string.shapes_tab)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isActive) CharcoalInk else WarmGrayInk,
                            )
                        }
                    }
                }
            }
        }

        // Focus Stage with watercolor splash ripples, sunburst halo, & glossy swatch
        item(span = { GridItemSpan(columns) }) {
            val selectedItem = selected
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = animatedStageBg,
                shadowElevation = 2.5.dp,
                border = BorderStroke(1.5.dp, LinenBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(if (compactVertical) 16.dp else 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier.size(stageBoxSize),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (selectedItem != null) {
                            SunburstHalo(
                                tint = selectedItem.color,
                                modifier = Modifier.fillMaxSize(),
                                alpha = 0.20f,
                            )
                            if (rippleProgress.value < 1f) {
                                val r = rippleProgress.value
                                Box(
                                    modifier = Modifier
                                        .size(stageBoxSize)
                                        .graphicsLayer {
                                            val s = 0.72f + r * 0.90f
                                            scaleX = s
                                            scaleY = s
                                            alpha = (1f - r) * 0.34f
                                        }
                                        .clip(CircleShape)
                                        .background(selectedItem.color),
                                )
                                val r2 = ((r - 0.16f) / 0.84f).coerceIn(0f, 1f)
                                if (r2 > 0f && r2 < 1f) {
                                    Box(
                                        modifier = Modifier
                                            .size(stageBoxSize)
                                            .graphicsLayer {
                                                val s = 0.65f + r2 * 0.95f
                                                scaleX = s
                                                scaleY = s
                                                alpha = (1f - r2) * 0.26f
                                            }
                                            .clip(CircleShape)
                                            .background(selectedItem.color),
                                    )
                                }
                            }
                            Box(modifier = Modifier.graphicsLayer { translationY = stageFloatState.value * density }) {
                                AnimatedContent(
                                    targetState = selectedItem,
                                    transitionSpec = {
                                        (fadeIn(tween(180)) + scaleIn(
                                            initialScale = 0.7f,
                                            animationSpec = spring(dampingRatio = 0.48f, stiffness = 400f),
                                        )) togetherWith fadeOut(tween(100))
                                    },
                                    label = "colorStageSwap",
                                ) { targetItem ->
                                    if (targetItem.kind == ColorShapeKind.COLOR) {
                                        GlossyColorDisc(
                                            color = targetItem.color,
                                            modifier = Modifier.size(stageSwatchSize),
                                        )
                                    } else {
                                        ShapeGraphic(
                                            shapeType = targetItem.shapeType ?: ShapeKind.CIRCLE,
                                            color = targetItem.color,
                                            modifier = Modifier.size(stageSwatchSize),
                                        )
                                    }
                                }
                            }
                            SparkleBurstOverlay(
                                burstKey = rippleKey,
                                particleCount = 12,
                                spreadFraction = 0.52f,
                                colors = listOf(selectedItem.color, WarmWhiteCard, selectedItem.color.copy(alpha = 0.75f)),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(stageSwatchSize)
                                    .clip(RoundedCornerShape(26.dp))
                                    .background(SoftStonePill),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (activeKind == ColorShapeKind.COLOR) {
                                            R.drawable.ic_palette
                                        } else {
                                            R.drawable.ic_category
                                        },
                                    ),
                                    contentDescription = if (activeKind == ColorShapeKind.COLOR) {
                                        stringResource(R.string.colors_prompt_title)
                                    } else {
                                        stringResource(R.string.shapes_prompt_title)
                                    },
                                    tint = SagePrimary.copy(alpha = 0.85f),
                                    modifier = Modifier.size(if (compactVertical) 42.dp else 52.dp),
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        if (selectedItem != null) {
                            Text(
                                text = selectedItem.label.pick(settings.language),
                                style = MaterialTheme.typography.displayMedium,
                                color = CharcoalInk,
                            )
                            if (settings.language != SupportedLanguage.EN) {
                                Text(
                                    text = "English: ${selectedItem.label.en}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrayInk,
                                )
                            }
                        } else {
                            Text(
                                text = if (activeKind == ColorShapeKind.COLOR) {
                                    stringResource(R.string.colors_prompt_title)
                                } else {
                                    stringResource(R.string.shapes_prompt_title)
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = CharcoalInk,
                            )
                            Text(
                                text = stringResource(R.string.colors_shapes_prompt_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmGrayInk,
                            )
                        }
                    }

                    if (selectedItem != null) {
                        Surface(
                            onClick = { handleTap(selectedItem) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .adaptiveFocusHighlight(CircleShape)
                                .testTag("colors_listen_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (showListenLabel) 16.dp else 15.dp,
                                    vertical = 14.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_volume_up),
                                    contentDescription = stringResource(R.string.listen),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(22.dp),
                                )
                                if (showListenLabel) {
                                    Text(
                                        text = stringResource(R.string.listen),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CharcoalInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Palette grid with glossy paint discs, press squish, & staggered entrance
        itemsIndexed(items, key = { _, item -> item.id }) { idx, item ->
            val isActive = selected?.id == item.id
            val tileShape = RoundedCornerShape(24.dp)
            val interactionSource = remember { MutableInteractionSource() }
            val pressScale = rememberPressScale(interactionSource, pressedScale = 0.92f)

            Surface(
                onClick = { handleTap(item) },
                interactionSource = interactionSource,
                shape = tileShape,
                color = item.softBg,
                shadowElevation = if (isActive) 4.dp else 1.5.dp,
                border = BorderStroke(
                    width = if (isActive) 2.5.dp else 1.5.dp,
                    color = if (isActive) SagePrimary else LinenBorderGrid,
                ),
                modifier = Modifier
                    .heightIn(min = tileMinHeight)
                    .staggeredEntrance(index = idx, triggerKey = activeKind, baseDelayMs = 36, maxDelayMs = 220)
                    .graphicsLayer {
                        scaleX = pressScale
                        scaleY = pressScale
                    }
                    .adaptiveFocusHighlight(tileShape)
                    .testTag("color_shape_tile_${item.id}"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (compactVertical) 14.dp else 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (item.kind == ColorShapeKind.COLOR) {
                        GlossyColorDisc(
                            color = item.color,
                            modifier = Modifier.size(if (compactVertical) 70.dp else 80.dp),
                        )
                    } else {
                        ShapeGraphic(
                            shapeType = item.shapeType ?: ShapeKind.CIRCLE,
                            color = item.color,
                            modifier = Modifier.size(if (compactVertical) 70.dp else 80.dp),
                        )
                    }
                    if (settings.showWordLabels) {
                        Spacer(modifier = Modifier.height(if (compactVertical) 10.dp else 14.dp))
                        Text(
                            text = item.label.pick(settings.language),
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GlossyColorDisc(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = size.minDimension * 0.44f
        // Ground shadow
        drawOval(
            color = Color(0xFF292524).copy(alpha = 0.14f),
            topLeft = Offset(cx - r * 0.85f, cy + r * 0.72f),
            size = Size(r * 1.7f, r * 0.36f),
        )
        // Creamy wooden rim
        drawCircle(color = WarmWhiteCard, radius = r * 1.07f, center = Offset(cx, cy))
        // Painterly radial gradient fill
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.28f), color, Color.Black.copy(alpha = 0.14f)),
                center = Offset(cx - r * 0.32f, cy - r * 0.34f),
                radius = r * 1.45f,
            ),
            radius = r,
            center = Offset(cx, cy),
        )
        drawCircle(color = color.copy(alpha = 0.65f), radius = r, center = Offset(cx, cy))
        // Glossy specular sheen oval
        rotate(-26f, pivot = Offset(cx - r * 0.30f, cy - r * 0.32f)) {
            drawOval(
                color = WarmWhiteCard.copy(alpha = 0.42f),
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.54f),
                size = Size(r * 0.66f, r * 0.38f),
            )
        }
        drawCircle(
            color = WarmWhiteCard.copy(alpha = 0.55f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f),
        )
    }
}
