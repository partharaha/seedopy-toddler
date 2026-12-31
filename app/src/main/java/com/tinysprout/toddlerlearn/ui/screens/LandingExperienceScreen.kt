package com.tinysprout.toddlerlearn.ui.screens

import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.audio.ToddlerSoundEngine
import com.tinysprout.toddlerlearn.model.AppSettings
import com.tinysprout.toddlerlearn.model.LandingPhase
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.CreamBackground
import com.tinysprout.toddlerlearn.ui.theme.IntroVideoBg
import com.tinysprout.toddlerlearn.ui.theme.LinenBorder
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderAlt
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderSubtle
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.SagePrimary
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.SproutBadgeBorder
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.WarmWhiteCard
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.abs

private const val INTRO_VIDEO_WIDTH = 720
private const val INTRO_VIDEO_HEIGHT = 1280

@Composable
fun LandingExperienceScreen(
    phase: LandingPhase,
    settings: AppSettings,
    soundEngine: ToddlerSoundEngine,
    onToggleMute: () -> Unit,
    onIntroComplete: () -> Unit,
    onSelectAgeResponse: (Boolean) -> Unit,
    onSubmitChildName: (String) -> Unit,
    onReturnToNameEntry: () -> Unit,
    onFinishGreeting: () -> Unit,
    onReturnToAgeCheck: () -> Unit,
    isSubmittingConsent: Boolean,
    consentError: String?,
    onClearConsentError: () -> Unit,
    onAgreeConsent: (Boolean, Boolean) -> Unit,
    onDisagreeExit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (phase) {
        LandingPhase.INTRO -> IntroVideoPhaseContent(
            soundEnabled = settings.soundEnabled,
            onToggleMute = onToggleMute,
            onIntroComplete = onIntroComplete,
            modifier = modifier,
        )
        LandingPhase.PARENTAL_CONSENT -> ParentalConsentContent(
            isSubmitting = isSubmittingConsent,
            submissionError = consentError,
            onClearError = onClearConsentError,
            onAgreeConsent = onAgreeConsent,
            onDisagreeExit = onDisagreeExit,
            modifier = modifier,
        )
        LandingPhase.AGE_CHECK -> AgeCheckContent(onSelectAgeResponse = onSelectAgeResponse, modifier = modifier)
        LandingPhase.NAME_ENTRY -> {
            BackHandler(onBack = onReturnToAgeCheck)
            NameEntryContent(
                initialName = settings.childName,
                onSubmitName = onSubmitChildName,
                onBack = onReturnToAgeCheck,
                modifier = modifier,
            )
        }
        LandingPhase.GREETING -> {
            BackHandler(onBack = onReturnToNameEntry)
            GreetingCelebrationContent(
                childName = settings.childName,
                settings = settings,
                soundEngine = soundEngine,
                onContinue = onFinishGreeting,
                modifier = modifier,
            )
        }
        LandingPhase.UNDER_DEVELOPMENT -> {
            BackHandler(onBack = onReturnToAgeCheck)
            UnderDevelopmentContent(onReturnToAgeCheck = onReturnToAgeCheck, modifier = modifier)
        }
        LandingPhase.HOME -> Unit
    }
}

@Composable
internal fun IntroVideoPhaseContent(
    soundEnabled: Boolean,
    onToggleMute: () -> Unit,
    onIntroComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val layout = LocalAdaptiveLayout.current

    val currentOnComplete by rememberUpdatedState(onIntroComplete)
    val currentSoundEnabled by rememberUpdatedState(soundEnabled)

    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    // Dedicated HandlerThread with a Looper so MediaPlayer callbacks run strictly off the UI thread
    val videoThread = remember {
        HandlerThread("SeedopyVideoThread", android.os.Process.THREAD_PRIORITY_AUDIO).apply { start() }
    }
    val videoHandler = remember { Handler(videoThread.looper) }

    val controller = remember {
        object {
            @Volatile
            var mediaPlayer: MediaPlayer? = null

            val isPrepared = AtomicBoolean(false)
            val completed = AtomicBoolean(false)
            val isLifecycleStarted = AtomicBoolean(
                lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED),
            )
            val isSurfaceAvailable = AtomicBoolean(false)
            val soundEnabledFlag = AtomicBoolean(soundEnabled)
            val threadQuitRequested = AtomicBoolean(false)
        }
    }

    var isFirstFrameRendered by remember { mutableStateOf(false) }
    var isVideoActivelyPlaying by remember { mutableStateOf(false) }
    var videoDurationMs by remember { mutableIntStateOf(10_000) }
    var videoAspectRatio by remember { mutableFloatStateOf(720f / 1280f) }
    val progressAnim = remember { Animatable(0f) }

    val fallbackRevealRunnable = remember {
        Runnable {
            if (!controller.completed.get() && controller.isPrepared.get()) {
                isFirstFrameRendered = true
                isVideoActivelyPlaying = true
            }
        }
    }

    fun releasePlayerAsync(
        mp: MediaPlayer?,
        quitThreadAfter: Boolean = false,
    ) {
        val cleanup = {
            if (mp != null) {
                runCatching { if (mp.isPlaying) mp.stop() }
                runCatching { mp.setDisplay(null) }
                runCatching { mp.reset() }
                runCatching { mp.release() }
            }
            if (quitThreadAfter && controller.threadQuitRequested.compareAndSet(false, true)) {
                videoThread.quitSafely()
            }
        }
        val posted = if (!controller.threadQuitRequested.get()) {
            videoHandler.post(cleanup)
        } else {
            false
        }
        if (!posted) {
            Thread(Runnable { cleanup() }, "SeedopyVideoCleanup").apply { isDaemon = true }.start()
        }
    }

    fun finishIntroOnce() {
        if (controller.completed.compareAndSet(false, true)) {
            mainHandler.removeCallbacks(fallbackRevealRunnable)
            val mp = controller.mediaPlayer
            controller.mediaPlayer = null
            controller.isPrepared.set(false)
            releasePlayerAsync(mp = mp, quitThreadAfter = false)
            mainHandler.post {
                isVideoActivelyPlaying = false
                currentOnComplete()
            }
        }
    }

    // Drive smooth GPU progress bar from cached duration with zero Binder IPC polling during playback
    LaunchedEffect(isVideoActivelyPlaying, videoDurationMs) {
        if (!isVideoActivelyPlaying || controller.completed.get()) return@LaunchedEffect
        val totalMs = videoDurationMs.coerceAtLeast(1_000)
        val remaining = ((1f - progressAnim.value) * totalMs).toInt().coerceAtLeast(1)
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = remaining, easing = LinearEasing),
        )
    }

    // Apply mute/unmute toggle live off the main thread
    LaunchedEffect(soundEnabled) {
        controller.soundEnabledFlag.set(soundEnabled)
        val mp = controller.mediaPlayer
        if (mp != null && controller.isPrepared.get() && !controller.threadQuitRequested.get()) {
            val vol = if (soundEnabled) 1f else 0f
            videoHandler.post {
                if (controller.mediaPlayer === mp && controller.isPrepared.get()) {
                    runCatching { mp.setVolume(vol, vol) }
                }
            }
        }
    }

    // Safety timeout in case a device decoder fails to fire completion
    LaunchedEffect(Unit) {
        delay(13_500L)
        finishIntroOnce()
    }

    // Pause/resume cleanly with activity lifecycle and always release MediaPlayer off the UI thread
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    controller.isLifecycleStarted.set(true)
                }
                Lifecycle.Event.ON_STOP -> {
                    controller.isLifecycleStarted.set(false)
                }
                Lifecycle.Event.ON_PAUSE -> {
                    isVideoActivelyPlaying = false
                    val mp = controller.mediaPlayer ?: return@LifecycleEventObserver
                    if (!controller.threadQuitRequested.get()) {
                        videoHandler.post {
                            if (controller.mediaPlayer === mp) {
                                runCatching { if (mp.isPlaying) mp.pause() }
                            }
                        }
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    controller.isLifecycleStarted.set(true)
                    val mp = controller.mediaPlayer ?: return@LifecycleEventObserver
                    if (controller.isPrepared.get() && !controller.completed.get() && !controller.threadQuitRequested.get()) {
                        videoHandler.post {
                            if (controller.mediaPlayer === mp &&
                                controller.isPrepared.get() &&
                                !controller.completed.get() &&
                                controller.isSurfaceAvailable.get()
                            ) {
                                runCatching {
                                    if (!mp.isPlaying) {
                                        mp.start()
                                        mainHandler.post {
                                            if (!controller.completed.get()) {
                                                isFirstFrameRendered = true
                                                isVideoActivelyPlaying = true
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mainHandler.removeCallbacks(fallbackRevealRunnable)
            controller.isSurfaceAvailable.set(false)
            val mp = controller.mediaPlayer
            controller.mediaPlayer = null
            controller.isPrepared.set(false)
            releasePlayerAsync(mp = mp, quitThreadAfter = true)
        }
    }

    val coverAlphaState = animateFloatAsState(
        targetValue = if (isFirstFrameRendered) 0f else 1f,
        animationSpec = tween(160),
        label = "introCoverFade",
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        val containerAspect = if (maxHeight.value > 0f) maxWidth.value / maxHeight.value else 9f / 16f
        val videoSizeModifier = if (containerAspect > videoAspectRatio) {
            Modifier.fillMaxHeight().aspectRatio(videoAspectRatio)
        } else {
            Modifier.fillMaxWidth().aspectRatio(videoAspectRatio)
        }

        // Hardware-backed zero-copy video plane directly composited by SurfaceFlinger
        AndroidView(
            modifier = videoSizeModifier,
            factory = { viewContext ->
                SurfaceView(viewContext).apply {
                    contentDescription = context.getString(R.string.intro_video_desc)
                    // Set native video buffer dimensions once before attach so SurfaceView never triggers mid-sync resize
                    holder.setFixedSize(INTRO_VIDEO_WIDTH, INTRO_VIDEO_HEIGHT)
                    holder.addCallback(object : SurfaceHolder.Callback {
                        override fun surfaceCreated(holder: SurfaceHolder) {
                            controller.isSurfaceAvailable.set(true)
                            if (controller.completed.get() || controller.threadQuitRequested.get()) return
                            val appContext = viewContext.applicationContext
                            videoHandler.post {
                                if (controller.completed.get() || !controller.isSurfaceAvailable.get()) return@post
                                val oldPlayer = controller.mediaPlayer
                                if (oldPlayer != null) {
                                    controller.mediaPlayer = null
                                    controller.isPrepared.set(false)
                                    runCatching { if (oldPlayer.isPlaying) oldPlayer.stop() }
                                    runCatching { oldPlayer.setDisplay(null) }
                                    runCatching { oldPlayer.reset() }
                                    runCatching { oldPlayer.release() }
                                }

                                val player = MediaPlayer()
                                controller.mediaPlayer = player

                                runCatching {
                                    player.setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                                            .build(),
                                    )
                                    player.setDisplay(holder)
                                    val afd = appContext.resources.openRawResourceFd(R.raw.seedopy_intro)
                                    try {
                                        player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                                    } finally {
                                        afd.close()
                                    }
                                    player.isLooping = false
                                    player.setOnVideoSizeChangedListener { mp, vw, vh ->
                                        if (controller.completed.get() || controller.mediaPlayer !== mp) {
                                            return@setOnVideoSizeChangedListener
                                        }
                                        if (vw > 0 && vh > 0) {
                                            val newRatio = vw.toFloat() / vh.toFloat()
                                            mainHandler.post {
                                                if (abs(newRatio - videoAspectRatio) > 0.01f) {
                                                    videoAspectRatio = newRatio
                                                }
                                            }
                                        }
                                    }
                                    player.setOnInfoListener { mp, what, _ ->
                                        if (what == MediaPlayer.MEDIA_INFO_VIDEO_RENDERING_START &&
                                            controller.mediaPlayer === mp &&
                                            !controller.completed.get()
                                        ) {
                                            mainHandler.removeCallbacks(fallbackRevealRunnable)
                                            mainHandler.post {
                                                if (!controller.completed.get()) {
                                                    isFirstFrameRendered = true
                                                    isVideoActivelyPlaying = true
                                                }
                                            }
                                        }
                                        false
                                    }
                                    player.setOnPreparedListener { mp ->
                                        if (controller.completed.get() ||
                                            controller.mediaPlayer !== mp ||
                                            !controller.isSurfaceAvailable.get()
                                        ) {
                                            return@setOnPreparedListener
                                        }
                                        val duration = runCatching { mp.duration }.getOrDefault(10_000)
                                        val vw = mp.videoWidth
                                        val vh = mp.videoHeight
                                        if (vw > 0 && vh > 0) {
                                            val newRatio = vw.toFloat() / vh.toFloat()
                                            mainHandler.post {
                                                if (duration > 0) videoDurationMs = duration
                                                if (abs(newRatio - videoAspectRatio) > 0.01f) {
                                                    videoAspectRatio = newRatio
                                                }
                                            }
                                        } else if (duration > 0) {
                                            mainHandler.post { videoDurationMs = duration }
                                        }
                                        val vol = if (controller.soundEnabledFlag.get()) 1f else 0f
                                        runCatching { mp.setVolume(vol, vol) }
                                        controller.isPrepared.set(true)
                                        if (controller.isLifecycleStarted.get()) {
                                            runCatching {
                                                mp.start()
                                                // Fallback reveal in case MEDIA_INFO_VIDEO_RENDERING_START isn't emitted
                                                mainHandler.postDelayed(fallbackRevealRunnable, 220L)
                                            }.onFailure {
                                                finishIntroOnce()
                                            }
                                        }
                                    }
                                    player.setOnCompletionListener { mp ->
                                        if (controller.mediaPlayer === mp) {
                                            finishIntroOnce()
                                        }
                                    }
                                    player.setOnErrorListener { mp, _, _ ->
                                        if (controller.mediaPlayer === mp) {
                                            finishIntroOnce()
                                        }
                                        true
                                    }
                                    player.prepareAsync()
                                }.onFailure {
                                    if (controller.mediaPlayer === player) {
                                        controller.mediaPlayer = null
                                        controller.isPrepared.set(false)
                                    }
                                    runCatching { player.setDisplay(null) }
                                    runCatching { player.reset() }
                                    runCatching { player.release() }
                                    finishIntroOnce()
                                }
                            }
                        }

                        override fun surfaceChanged(
                            holder: SurfaceHolder,
                            format: Int,
                            width: Int,
                            height: Int,
                        ) = Unit

                        override fun surfaceDestroyed(holder: SurfaceHolder) {
                            controller.isSurfaceAvailable.set(false)
                            mainHandler.removeCallbacks(fallbackRevealRunnable)
                            isVideoActivelyPlaying = false
                            val mp = controller.mediaPlayer
                            controller.mediaPlayer = null
                            controller.isPrepared.set(false)
                            releasePlayerAsync(mp = mp, quitThreadAfter = false)
                        }
                    })
                }
            },
        )

        // Opaque cream cover faded purely on GPU once first video frame renders
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = coverAlphaState.value }
                .background(IntroVideoBg),
        )

        // Overlay controls safely inside system bars and TV overscan margins
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(
                    horizontal = layout.horizontalPadding,
                    vertical = if (layout.isTv) layout.verticalOverscanPadding else 16.dp,
                ),
        ) {
            IconButton(
                onClick = onToggleMute,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .adaptiveFocusHighlight(CircleShape)
                    .clip(CircleShape)
                    .background(WarmWhiteCard.copy(alpha = 0.85f))
                    .border(1.dp, LinenBorder, CircleShape)
                    .testTag("intro_mute_button"),
            ) {
                Icon(
                    painter = painterResource(
                        id = if (currentSoundEnabled) {
                            R.drawable.ic_volume_up
                        } else {
                            R.drawable.ic_volume_off
                        },
                    ),
                    contentDescription = if (currentSoundEnabled) {
                        stringResource(R.string.mute_sound)
                    } else {
                        stringResource(R.string.turn_sound_on)
                    },
                    tint = StoneInk,
                    modifier = Modifier.size(22.dp),
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 260.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(SoftStonePill.copy(alpha = 0.85f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth()
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0.5f)
                                scaleX = progressAnim.value
                            }
                            .clip(CircleShape)
                            .background(SagePrimary),
                    )
                }

                Surface(
                    onClick = { finishIntroOnce() },
                    shape = CircleShape,
                    color = WarmWhiteCard.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, LinenBorder),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .adaptiveFocusHighlight(CircleShape)
                        .testTag("intro_skip_button"),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = stringResource(R.string.intro_skip),
                            style = MaterialTheme.typography.labelLarge,
                            color = StoneInk,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AgeCheckContent(
    onSelectAgeResponse: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val yesShape = RoundedCornerShape(50)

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
                .widthIn(max = if (layout.isLandscapeLike) 720.dp else 520.dp),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            if (layout.isLandscapeLike && layout.isCompactHeight) {
                Row(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 28.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(28.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.seedopy_mascot),
                        contentDescription = stringResource(R.string.icon_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(112.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .border(1.dp, LinenBorderSubtle, RoundedCornerShape(26.dp)),
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.age_check_title),
                                style = MaterialTheme.typography.headlineLarge,
                                color = CharcoalInk,
                            )
                            Text(
                                text = stringResource(R.string.age_check_body),
                                style = MaterialTheme.typography.bodyLarge,
                                color = WarmGrayInk,
                            )
                        }
                        AgeCheckButtons(yesShape, onSelectAgeResponse)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 36.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.seedopy_mascot),
                        contentDescription = stringResource(R.string.icon_desc),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (layout.isTv) 128.dp else 96.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .border(1.dp, LinenBorderSubtle, RoundedCornerShape(24.dp)),
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.age_check_title),
                            style = if (layout.isTv) MaterialTheme.typography.displayMedium else MaterialTheme.typography.headlineLarge,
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
                    AgeCheckButtons(yesShape, onSelectAgeResponse)
                }
            }
        }
    }
}

@Composable
private fun AgeCheckButtons(
    shape: RoundedCornerShape,
    onSelectAgeResponse: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Button(
            onClick = { onSelectAgeResponse(true) },
            shape = shape,
            colors = ButtonDefaults.buttonColors(
                containerColor = SagePrimary,
                contentColor = CreamBackground,
            ),
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .adaptiveFocusHighlight(shape, focusColor = CharcoalInk)
                .testTag("age_check_yes_button"),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_check),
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
            shape = shape,
            border = BorderStroke(1.dp, LinenBorderAlt),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SoftStonePill,
                contentColor = CharcoalInk,
            ),
            modifier = Modifier
                .weight(1f)
                .height(56.dp)
                .adaptiveFocusHighlight(shape)
                .testTag("age_check_no_button"),
        ) {
            Text(
                text = stringResource(R.string.age_check_no),
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
            )
        }
    }
}

@Composable
private fun UnderDevelopmentContent(
    onReturnToAgeCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val buttonShape = RoundedCornerShape(50)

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
                .widthIn(max = 540.dp),
            shape = RoundedCornerShape(28.dp),
            color = WarmWhiteCard,
            border = BorderStroke(1.dp, LinenBorder),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 34.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.seedopy_mascot),
                    contentDescription = stringResource(R.string.icon_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(if (layout.isTv) 112.dp else 88.dp)
                        .clip(CircleShape)
                        .border(1.dp, SproutBadgeBorder, CircleShape),
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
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
                    shape = buttonShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SoftStonePill,
                        contentColor = CharcoalInk,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(50.dp)
                        .adaptiveFocusHighlight(buttonShape)
                        .testTag("under_dev_back_button"),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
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
