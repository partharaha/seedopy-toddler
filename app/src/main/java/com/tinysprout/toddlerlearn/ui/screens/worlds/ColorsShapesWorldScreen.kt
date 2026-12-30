package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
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
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderControl
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderGrid
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard

@Composable
fun ColorsShapesWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var activeKind by remember { mutableStateOf(ColorShapeKind.COLOR) }
    var selected by remember { mutableStateOf(COLOR_SHAPE_ITEMS.first()) }
    var rippleKey by remember { mutableIntStateOf(0) }

    val items = remember(activeKind) {
        COLOR_SHAPE_ITEMS.filter { it.kind == activeKind }
    }

    val rippleProgress = remember { Animatable(1f) }
    LaunchedEffect(rippleKey) {
        if (rippleKey > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
    }

    fun switchKind(next: ColorShapeKind) {
        activeKind = next
        COLOR_SHAPE_ITEMS.firstOrNull { it.kind == next }?.let { selected = it }
    }

    fun handleTap(item: ColorShapeItem) {
        selected = item
        rippleKey += 1
        soundEngine.playChime(item.noteFreq, settings.soundEnabled)
        soundEngine.speakWord(item.label.pick(settings.language), settings)
        onExplore()
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 560.dp) 3 else 2

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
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
                            modifier = Modifier
                                .heightIn(min = 48.dp)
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

            // Focus Stage with soft ripple
            item(span = { GridItemSpan(columns) }) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = selected.softBg,
                    border = BorderStroke(1.dp, LinenBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(124.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (rippleProgress.value < 1f) {
                                val r = rippleProgress.value
                                Box(
                                    modifier = Modifier
                                        .size(124.dp)
                                        .graphicsLayer {
                                            val s = 0.8f + r * 0.85f
                                            scaleX = s
                                            scaleY = s
                                            alpha = (1f - r) * 0.35f
                                        }
                                        .clip(CircleShape)
                                        .background(selected.color),
                                )
                            }
                            if (selected.kind == ColorShapeKind.COLOR) {
                                Box(
                                    modifier = Modifier
                                        .size(108.dp)
                                        .clip(CircleShape)
                                        .background(selected.color)
                                        .border(4.dp, WarmWhiteCard, CircleShape),
                                )
                            } else {
                                ShapeGraphic(
                                    shapeType = selected.shapeType ?: ShapeKind.CIRCLE,
                                    color = selected.color,
                                    modifier = Modifier.size(108.dp),
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = selected.label.pick(settings.language),
                                style = MaterialTheme.typography.displayMedium,
                                color = CharcoalInk,
                            )
                            if (settings.language != SupportedLanguage.EN) {
                                Text(
                                    text = "English: ${selected.label.en}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedGrayInk,
                                )
                            }
                        }

                        Surface(
                            onClick = { handleTap(selected) },
                            shape = CircleShape,
                            color = WarmWhiteCard,
                            border = BorderStroke(1.dp, LinenBorderControl),
                            modifier = Modifier
                                .heightIn(min = 52.dp)
                                .testTag("colors_listen_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.listen),
                                    tint = CharcoalInk,
                                    modifier = Modifier.size(20.dp),
                                )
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

            // Palette grid
            items(items, key = { it.id }) { item ->
                val isActive = selected.id == item.id
                Surface(
                    onClick = { handleTap(item) },
                    shape = RoundedCornerShape(24.dp),
                    color = item.softBg,
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isActive) SagePrimary else LinenBorderGrid,
                    ),
                    modifier = Modifier
                        .heightIn(min = 164.dp)
                        .testTag("color_shape_tile_${item.id}"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        if (item.kind == ColorShapeKind.COLOR) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(item.color)
                                    .border(4.dp, WarmWhiteCard, CircleShape),
                            )
                        } else {
                            ShapeGraphic(
                                shapeType = item.shapeType ?: ShapeKind.CIRCLE,
                                color = item.color,
                                modifier = Modifier.size(76.dp),
                            )
                        }
                        if (settings.showWordLabels) {
                            Spacer(modifier = Modifier.height(14.dp))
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
}
