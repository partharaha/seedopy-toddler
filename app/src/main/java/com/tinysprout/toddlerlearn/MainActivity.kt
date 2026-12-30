package com.tinysprout.toddlerlearn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tinysprout.toddlerlearn.data.WORLD_LIST
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.ui.TinySproutUiState
import com.tinysprout.toddlerlearn.ui.TinySproutViewModel
import com.tinysprout.toddlerlearn.ui.screens.HomeWorldsScreen
import com.tinysprout.toddlerlearn.ui.screens.LandingExperienceScreen
import com.tinysprout.toddlerlearn.ui.screens.SleepyWindDownScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.AlphabetWorldScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.ColorsShapesWorldScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.CountingWorldScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.FirstWordsWorldScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.PeekabooWorldScreen
import com.tinysprout.toddlerlearn.ui.screens.worlds.TapMatchWorldScreen
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.TinySproutTheme
import com.tinysprout.toddlerlearn.util.formatSessionTimer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TinySproutTheme {
                TinySproutApp()
            }
        }
    }
}

@Composable
private fun TinySproutApp(
    viewModel: TinySproutViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    if (state.landingPhase == LandingPhase.HOME && state.activeWorld != WorldId.HOME && !state.isWoundDown) {
        BackHandler(onBack = viewModel::goHome)
    }

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TinySproutTopBar(
                state = state,
                onBackHome = viewModel::goHome,
                onToggleMute = viewModel::toggleMute,
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 1040.dp)
                    .padding(horizontal = 16.dp),
            ) {
                val routeKey = when {
                    state.landingPhase != LandingPhase.HOME -> "landing_${state.landingPhase.name}"
                    state.isWoundDown -> "wind_down"
                    else -> "world_${state.activeWorld.name}"
                }

                AnimatedContent(
                    targetState = routeKey,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                    label = "rootScreenTransition",
                ) { key ->
                    when {
                        state.landingPhase != LandingPhase.HOME -> {
                            LandingExperienceScreen(
                                phase = state.landingPhase,
                                onIntroComplete = viewModel::onIntroComplete,
                                onSelectAgeResponse = viewModel::onSelectAgeResponse,
                                onReturnToAgeCheck = viewModel::onReturnToAgeCheck,
                            )
                        }
                        key == "wind_down" -> {
                            SleepyWindDownScreen(
                                childName = state.settings.childName,
                                onRequestMoreTime = viewModel::resetTimerAndReturnHome,
                            )
                        }
                        state.activeWorld == WorldId.HOME -> {
                            HomeWorldsScreen(
                                settings = state.settings,
                                onSelectWorld = viewModel::openWorld,
                            )
                        }
                        state.activeWorld == WorldId.ALPHABET -> {
                            AlphabetWorldScreen(
                                settings = state.settings,
                                discoveredLetters = state.progress.discoveredLetters,
                                soundEngine = viewModel.soundEngine,
                                onLetterTapped = viewModel::recordLetterTapped,
                            )
                        }
                        state.activeWorld == WorldId.COUNTING -> {
                            CountingWorldScreen(
                                settings = state.settings,
                                soundEngine = viewModel.soundEngine,
                                onCountChange = viewModel::recordCountChange,
                            )
                        }
                        state.activeWorld == WorldId.WORDS -> {
                            FirstWordsWorldScreen(
                                settings = state.settings,
                                soundEngine = viewModel.soundEngine,
                                onWordTapped = { wordId -> viewModel.recordWorldTap(WorldId.WORDS, wordId) },
                            )
                        }
                        state.activeWorld == WorldId.COLORS -> {
                            ColorsShapesWorldScreen(
                                settings = state.settings,
                                soundEngine = viewModel.soundEngine,
                                onExplore = { viewModel.recordWorldTap(WorldId.COLORS) },
                            )
                        }
                        state.activeWorld == WorldId.PEEKABOO -> {
                            PeekabooWorldScreen(
                                settings = state.settings,
                                soundEngine = viewModel.soundEngine,
                                onFound = viewModel::recordPeekabooFound,
                            )
                        }
                        state.activeWorld == WorldId.MATCH -> {
                            TapMatchWorldScreen(
                                settings = state.settings,
                                soundEngine = viewModel.soundEngine,
                                onMatchSolved = viewModel::recordMatchSolved,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TinySproutTopBar(
    state: TinySproutUiState,
    onBackHome: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val activeMeta = WORLD_LIST.find { it.id == state.activeWorld }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CreamBackground),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 1040.dp)
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (state.landingPhase == LandingPhase.HOME && state.activeWorld != WorldId.HOME && !state.isWoundDown) {
                Surface(
                    onClick = onBackHome,
                    shape = CircleShape,
                    color = SoftStonePill,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("top_bar_home_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.home_back),
                            tint = CharcoalInk,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(R.string.home_back),
                            style = MaterialTheme.typography.labelLarge,
                            color = CharcoalInk,
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.tinysprout_icon),
                        contentDescription = stringResource(R.string.icon_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, LinenBorderSubtle, RoundedCornerShape(10.dp)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = CharcoalInk,
                        maxLines = 1,
                    )
                }
            }

            // Center title or calm timer
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    activeMeta != null && state.landingPhase == LandingPhase.HOME && !state.isWoundDown -> {
                        Text(
                            text = stringResource(activeMeta.titleRes),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = StoneInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    state.landingPhase == LandingPhase.HOME &&
                        !state.isWoundDown &&
                        state.settings.sessionLimitMinutes > 0 &&
                        state.remainingSeconds != null -> {
                        Text(
                            text = stringResource(
                                R.string.time_left_format,
                                formatSessionTimer(state.remainingSeconds),
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGrayInk,
                            maxLines = 1,
                        )
                    }
                    else -> {
                        Text(
                            text = stringResource(R.string.no_ads_calm_play),
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedGrayInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(SoftStonePill)
                    .testTag("top_bar_mute_button"),
            ) {
                Icon(
                    imageVector = if (state.settings.soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = if (state.settings.soundEnabled) {
                        stringResource(R.string.mute_sound)
                    } else {
                        stringResource(R.string.turn_sound_on)
                    },
                    tint = StoneInk,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        HorizontalDivider(color = LinenBorderSubtle, thickness = 1.dp)
    }
}
