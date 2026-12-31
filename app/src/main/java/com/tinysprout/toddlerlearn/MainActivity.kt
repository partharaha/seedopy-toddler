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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tinysprout.toddlerlearn.data.WORLD_LIST
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.model.WorldId
import com.tinysprout.toddlerlearn.ui.TinySproutUiState
import com.tinysprout.toddlerlearn.ui.TinySproutViewModel
import com.tinysprout.toddlerlearn.ui.screens.HomeWorldsScreen
import com.tinysprout.toddlerlearn.ui.screens.IntroVideoPhaseContent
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
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MutedGrayInk
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.TinySproutTheme
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import com.tinysprout.toddlerlearn.ui.theme.rememberIsTelevision
import com.tinysprout.toddlerlearn.ui.theme.resolveAdaptiveLayout
import com.tinysprout.toddlerlearn.util.formatSessionTimer

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: TinySproutViewModel
    private var wasStopped = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel = ViewModelProvider(this)[TinySproutViewModel::class.java]
        setContent {
            TinySproutTheme {
                TinySproutApp(
                    viewModel = viewModel,
                    onExitApp = {
                        viewModel.soundEngine.stopSpeech()
                        finishAffinity()
                    },
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (wasStopped) {
            wasStopped = false
            viewModel.replayIntro()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations) {
            wasStopped = true
        }
    }
}

@Composable
private fun TinySproutApp(
    viewModel: TinySproutViewModel,
    onExitApp: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isTelevision = rememberIsTelevision()

    if (state.landingPhase == LandingPhase.HOME && state.activeWorld != WorldId.HOME && !state.isWoundDown) {
        BackHandler(onBack = viewModel::goHome)
    }

    val isIntroPlaying = state.landingPhase == LandingPhase.INTRO
    val rootBg = if (isIntroPlaying) Color.Transparent else CreamBackground

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(rootBg)) {
        val adaptiveLayout = resolveAdaptiveLayout(
            availableWidth = maxWidth,
            availableHeight = maxHeight,
            isTelevision = isTelevision,
        )

        CompositionLocalProvider(LocalAdaptiveLayout provides adaptiveLayout) {
            Scaffold(
                containerColor = rootBg,
                contentWindowInsets = if (isIntroPlaying) WindowInsets(0, 0, 0, 0) else WindowInsets.safeDrawing,
                topBar = {
                    if (!isIntroPlaying) {
                        TinySproutTopBar(
                            state = state,
                            remainingSecondsFlow = viewModel.remainingSeconds,
                            onBackHome = viewModel::goHome,
                            onToggleMute = viewModel::toggleMute,
                        )
                    }
                },
            ) { innerPadding ->
                if (isIntroPlaying) {
                    key(state.introPlayId) {
                        IntroVideoPhaseContent(
                            soundEnabled = state.settings.soundEnabled,
                            onToggleMute = viewModel::toggleMute,
                            onIntroComplete = viewModel::onIntroComplete,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(bottom = adaptiveLayout.verticalOverscanPadding),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = adaptiveLayout.maxContentWidth)
                                .padding(horizontal = adaptiveLayout.horizontalPadding),
                        ) {
                            val routeKey = when {
                                state.landingPhase != LandingPhase.HOME -> "landing_${state.landingPhase.name}"
                                state.isWoundDown -> "wind_down"
                                else -> "world_${state.activeWorld.name}"
                            }

                            AnimatedContent(
                                targetState = routeKey,
                                transitionSpec = {
                                    (fadeIn(tween(180)) togetherWith fadeOut(tween(110))) using null
                                },
                                label = "rootScreenTransition",
                            ) { key ->
                                when {
                                    key.startsWith("landing_") -> {
                                        val phaseFromKey = when (key) {
                                            "landing_${LandingPhase.PARENTAL_CONSENT.name}" -> LandingPhase.PARENTAL_CONSENT
                                            "landing_${LandingPhase.AGE_CHECK.name}" -> LandingPhase.AGE_CHECK
                                            "landing_${LandingPhase.NAME_ENTRY.name}" -> LandingPhase.NAME_ENTRY
                                            "landing_${LandingPhase.GREETING.name}" -> LandingPhase.GREETING
                                            "landing_${LandingPhase.UNDER_DEVELOPMENT.name}" -> LandingPhase.UNDER_DEVELOPMENT
                                            else -> state.landingPhase
                                        }
                                        LandingExperienceScreen(
                                            phase = phaseFromKey,
                                            settings = state.settings,
                                            soundEngine = viewModel.soundEngine,
                                            onToggleMute = viewModel::toggleMute,
                                            onIntroComplete = viewModel::onIntroComplete,
                                            onSelectAgeResponse = viewModel::onSelectAgeResponse,
                                            onSubmitChildName = viewModel::onSubmitChildName,
                                            onReturnToNameEntry = viewModel::onReturnToNameEntry,
                                            onFinishGreeting = viewModel::onFinishGreeting,
                                            onReturnToAgeCheck = viewModel::onReturnToAgeCheck,
                                            isSubmittingConsent = state.isSubmittingConsent,
                                            consentError = state.consentError,
                                            onClearConsentError = viewModel::clearConsentError,
                                            onAgreeConsent = viewModel::submitParentalConsent,
                                            onDisagreeExit = onExitApp,
                                        )
                                    }
                                    key == "wind_down" -> {
                                        SleepyWindDownScreen(
                                            childName = state.settings.childName,
                                            onRequestMoreTime = viewModel::resetTimerAndReturnHome,
                                        )
                                    }
                                    key == "world_${WorldId.HOME.name}" -> {
                                        HomeWorldsScreen(
                                            settings = state.settings,
                                            onSelectWorld = viewModel::openWorld,
                                        )
                                    }
                                    key == "world_${WorldId.ALPHABET.name}" -> {
                                        AlphabetWorldScreen(
                                            settings = state.settings,
                                            discoveredLetters = state.progress.discoveredLetters,
                                            soundEngine = viewModel.soundEngine,
                                            onLetterTapped = viewModel::recordLetterTapped,
                                        )
                                    }
                                    key == "world_${WorldId.COUNTING.name}" -> {
                                        CountingWorldScreen(
                                            settings = state.settings,
                                            soundEngine = viewModel.soundEngine,
                                            onCountChange = viewModel::recordCountChange,
                                        )
                                    }
                                    key == "world_${WorldId.WORDS.name}" -> {
                                        FirstWordsWorldScreen(
                                            settings = state.settings,
                                            soundEngine = viewModel.soundEngine,
                                            onWordTapped = { wordId -> viewModel.recordWorldTap(WorldId.WORDS, wordId) },
                                        )
                                    }
                                    key == "world_${WorldId.COLORS.name}" -> {
                                        ColorsShapesWorldScreen(
                                            settings = state.settings,
                                            soundEngine = viewModel.soundEngine,
                                            onExplore = { viewModel.recordWorldTap(WorldId.COLORS) },
                                        )
                                    }
                                    key == "world_${WorldId.PEEKABOO.name}" -> {
                                        PeekabooWorldScreen(
                                            settings = state.settings,
                                            soundEngine = viewModel.soundEngine,
                                            onFound = viewModel::recordPeekabooFound,
                                        )
                                    }
                                    key == "world_${WorldId.MATCH.name}" -> {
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
        }
    }
}

@Composable
private fun TinySproutTopBar(
    state: TinySproutUiState,
    remainingSecondsFlow: kotlinx.coroutines.flow.StateFlow<Int?>,
    onBackHome: () -> Unit,
    onToggleMute: () -> Unit,
) {
    val activeMeta = WORLD_LIST.find { it.id == state.activeWorld }
    val layout = LocalAdaptiveLayout.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CreamBackground)
            .padding(top = if (layout.isTv) 16.dp else 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = layout.maxContentWidth)
                .align(Alignment.CenterHorizontally)
                .heightIn(min = if (layout.isTv) 72.dp else 64.dp)
                .padding(horizontal = layout.horizontalPadding, vertical = 8.dp),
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
                        .adaptiveFocusHighlight(CircleShape)
                        .testTag("top_bar_home_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_back),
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
                        painter = painterResource(id = R.drawable.seedopy_mascot),
                        contentDescription = stringResource(R.string.icon_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (layout.isTv) 44.dp else 36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, LinenBorderSubtle, RoundedCornerShape(10.dp)),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = if (layout.isTv) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        },
                        color = CharcoalInk,
                        maxLines = 1,
                    )
                }
            }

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
                            style = if (layout.isTv) {
                                MaterialTheme.typography.titleLarge
                            } else {
                                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                            },
                            color = StoneInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    state.landingPhase == LandingPhase.HOME &&
                        !state.isWoundDown &&
                        state.settings.sessionLimitMinutes > 0 -> {
                        val remaining by remainingSecondsFlow.collectAsStateWithLifecycle()
                        remaining?.let { secs ->
                            Text(
                                text = stringResource(
                                    R.string.time_left_format,
                                    formatSessionTimer(secs),
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedGrayInk,
                                maxLines = 1,
                            )
                        }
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
                    .adaptiveFocusHighlight(CircleShape)
                    .clip(CircleShape)
                    .background(SoftStonePill)
                    .testTag("top_bar_mute_button"),
            ) {
                Icon(
                    painter = painterResource(
                        id = if (state.settings.soundEnabled) {
                            R.drawable.ic_volume_up
                        } else {
                            R.drawable.ic_volume_off
                        },
                    ),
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
