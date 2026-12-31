package com.tinysprout.toddlerlearn.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.data.WORLD_LIST
import com.tinysprout.toddlerlearn.model.AgeMode
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.model.WorldMeta
import com.tinysprout.toddlerlearn.ui.artwork.MatchWorldGraphic
import com.tinysprout.toddlerlearn.ui.components.AmbientStorybookBackdrop
import com.tinysprout.toddlerlearn.ui.components.rememberPressScale
import com.tinysprout.toddlerlearn.ui.components.staggeredEntrance
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.FooterGrayInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SageTintLight
import com.tinysprout.toddlerlearn.ui.theme.SproutBadgeBorder
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight

@Composable
fun HomeWorldsScreen(
    settings: AppSettings,
    onSelectWorld: (WorldId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val columns = layout.worldColumns

    Box(modifier = modifier.fillMaxSize()) {
        // Soft sunlit nursery bokeh & twinkling stars floating behind the world cards
        AmbientStorybookBackdrop()

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                top = if (layout.isTv) 12.dp else 10.dp,
                bottom = if (layout.isTv) 16.dp else 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(layout.gridSpacing),
            verticalArrangement = Arrangement.spacedBy(layout.gridSpacing),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(columns) }) {
                if (layout.isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = if (layout.isTv) 2.dp else 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        LivingMascotBadge(sizeDp = if (layout.isTv) 62 else 70)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = if (settings.childName.isNotBlank()) {
                                    stringResource(R.string.hello_child, settings.childName)
                                } else {
                                    stringResource(R.string.hello_explorer)
                                },
                                style = if (layout.isTv) {
                                    MaterialTheme.typography.headlineLarge
                                } else {
                                    MaterialTheme.typography.displayLarge
                                },
                                color = CharcoalInk,
                            )
                            Text(
                                text = stringResource(R.string.home_subtitle),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmGrayInk,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = WarmWhiteCard.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, LinenBorderSubtle),
                        ) {
                            Text(
                                text = if (settings.ageMode == AgeMode.MONTHS_18_24) {
                                    stringResource(R.string.mode_18_24)
                                } else {
                                    stringResource(R.string.mode_24_36)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedGrayInk,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            LivingMascotBadge(sizeDp = 58)
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = if (settings.childName.isNotBlank()) {
                                        stringResource(R.string.hello_child, settings.childName)
                                    } else {
                                        stringResource(R.string.hello_explorer)
                                    },
                                    style = MaterialTheme.typography.displayMedium,
                                    color = CharcoalInk,
                                )
                                Text(
                                    text = stringResource(R.string.home_subtitle),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = WarmGrayInk,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = CircleShape,
                            color = WarmWhiteCard.copy(alpha = 0.86f),
                            border = BorderStroke(1.dp, LinenBorderSubtle),
                        ) {
                            Text(
                                text = if (settings.ageMode == AgeMode.MONTHS_18_24) {
                                    stringResource(R.string.mode_18_24)
                                } else {
                                    stringResource(R.string.mode_24_36)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedGrayInk,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            itemsIndexed(WORLD_LIST, key = { _, world -> world.id.name }) { idx, world ->
                WorldCardItem(
                    world = world,
                    index = idx,
                    imageAspect = if (layout.isTv || layout.isCompactHeight) 16f / 9f else 4f / 3f,
                    compactTextPadding = layout.isTv || layout.isCompactHeight,
                    onClick = { onSelectWorld(world.id) },
                )
            }

            item(span = { GridItemSpan(columns) }) {
                Text(
                    text = stringResource(R.string.footer_tagline),
                    style = MaterialTheme.typography.labelMedium,
                    color = FooterGrayInk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 4.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun LivingMascotBadge(sizeDp: Int) {
    val infinite = rememberInfiniteTransition(label = "mascotIdle")
    val bobState = infinite.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mascotBob",
    )
    val tiltState = infinite.animateFloat(
        initialValue = -2.5f,
        targetValue = 2.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mascotTilt",
    )
    val glowAlphaState = infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "mascotGlow",
    )
    val glowBrush = remember {
        Brush.radialGradient(
            colors = listOf(SageTintLight, Color.Transparent),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size((sizeDp + 8).dp)
            .graphicsLayer {
                translationY = bobState.value * density
                rotationZ = tiltState.value
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = glowAlphaState.value }
                .clip(CircleShape)
                .background(glowBrush),
        )
        Image(
            painter = painterResource(id = R.drawable.seedopy_mascot),
            contentDescription = stringResource(R.string.icon_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(sizeDp.dp)
                .clip(CircleShape)
                .border(2.dp, SproutBadgeBorder, CircleShape),
        )
    }
}

@Composable
private fun WorldCardItem(
    world: WorldMeta,
    index: Int,
    imageAspect: Float,
    compactTextPadding: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(26.dp)
    val interactionSource = remember { MutableInteractionSource() }
    val pressScale = rememberPressScale(interactionSource, pressedScale = 0.95f)

    Surface(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = shape,
        color = world.bgTint,
        shadowElevation = 3.dp,
        tonalElevation = 1.dp,
        border = BorderStroke(1.5.dp, LinenBorderSubtle),
        modifier = Modifier
            .fillMaxWidth()
            .staggeredEntrance(index = index, baseDelayMs = 45, maxDelayMs = 270)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .adaptiveFocusHighlight(shape)
            .testTag("world_card_${world.id.name.lowercase()}"),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspect)
                    .background(Color(0xFFF3EDE2)),
            ) {
                if (world.imageRes != null) {
                    Image(
                        painter = painterResource(id = world.imageRes),
                        contentDescription = stringResource(world.titleRes),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    MatchWorldGraphic(modifier = Modifier.fillMaxSize())
                }
                // Delicate warm sunlit vignette along the bottom edge so art blends into the label band
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, world.bgTint.copy(alpha = 0.35f)),
                            ),
                        ),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(if (compactTextPadding) 14.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = stringResource(world.titleRes),
                    style = MaterialTheme.typography.headlineMedium,
                    color = CharcoalInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(world.subtitleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmGrayInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
