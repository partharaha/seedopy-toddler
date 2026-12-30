package com.tinysprout.toddlerlearn.ui.screens.worlds

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.data.PEEKABOO_SPOTS
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.ui.artwork.PeekabooCoverArt
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard

@Composable
fun PeekabooWorldScreen(
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onFound: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialMessage = stringResource(R.string.peekaboo_initial)
    val hiddenAllMessage = stringResource(R.string.peekaboo_hidden_all)

    var revealedIds by remember { mutableStateOf(emptySet<String>()) }
    var message by remember { mutableStateOf(initialMessage) }

    val floatTransition = rememberInfiniteTransition(label = "peekabooFloat")
    val floatY by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "coverFloat",
    )

    fun toggleSpot(spotId: String) {
        val spot = PEEKABOO_SPOTS.find { it.id == spotId } ?: return
        if (spotId in revealedIds) {
            revealedIds = revealedIds - spotId
            soundEngine.playChime(261.63, settings.soundEnabled, 0.2)
            message = "Bye-bye, ${spot.hiddenLabel.pick(settings.language)}!"
        } else {
            revealedIds = revealedIds + spotId
            soundEngine.playGentleCelebration(settings.soundEnabled)
            val cue = spot.soundCue.pick(settings.language)
            message = cue
            soundEngine.speakWord(cue, settings)
            onFound()
        }
    }

    fun hideAll() {
        revealedIds = emptySet()
        message = hiddenAllMessage
        soundEngine.playChime(293.66, settings.soundEnabled, 0.2)
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 700.dp) 3 else 2

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item(span = { GridItemSpan(columns) }) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = WarmWhiteCard,
                    border = BorderStroke(1.dp, LinenBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.titleLarge,
                            color = CharcoalInk,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                        )
                        Surface(
                            onClick = { hideAll() },
                            shape = CircleShape,
                            color = SoftStonePill,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("peekaboo_hide_all_button"),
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
                                    text = stringResource(R.string.hide_all),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StoneInk,
                                )
                            }
                        }
                    }
                }
            }

            items(PEEKABOO_SPOTS, key = { it.id }) { spot ->
                val isOpen = spot.id in revealedIds
                Surface(
                    onClick = { toggleSpot(spot.id) },
                    shape = RoundedCornerShape(26.dp),
                    color = if (isOpen) spot.bgTint else Color(0xFFF5EFE6),
                    border = BorderStroke(
                        width = 2.dp,
                        color = if (isOpen) SagePrimary else LinenBorder,
                    ),
                    modifier = Modifier
                        .heightIn(min = 198.dp)
                        .testTag("peekaboo_spot_${spot.id}"),
                ) {
                    AnimatedContent(
                        targetState = isOpen,
                        transitionSpec = {
                            (fadeIn(tween(240)) + scaleIn(initialScale = 0.9f, animationSpec = tween(260))) togetherWith
                                fadeOut(tween(150))
                        },
                        label = "peekaboo_${spot.id}",
                    ) { revealed ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                        ) {
                            if (revealed) {
                                WordIllustration(
                                    id = spot.hiddenId,
                                    modifier = Modifier.size(104.dp),
                                )
                                Text(
                                    text = spot.hiddenLabel.pick(settings.language),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = CharcoalInk,
                                    textAlign = TextAlign.Center,
                                )
                            } else {
                                Box(modifier = Modifier.offset(y = floatY.dp)) {
                                    PeekabooCoverArt(
                                        type = spot.coverType,
                                        color = spot.coverColor,
                                        modifier = Modifier.size(96.dp),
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
                }
            }
        }
    }
}
