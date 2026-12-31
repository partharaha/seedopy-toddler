package com.tinysprout.toddlerlearn.ui.theme

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceFormFactor {
    COMPACT,
    MEDIUM,
    EXPANDED,
    TV,
}

@Immutable
data class AdaptiveLayoutInfo(
    val formFactor: DeviceFormFactor = DeviceFormFactor.COMPACT,
    val availableWidth: Dp = 400.dp,
    val availableHeight: Dp = 800.dp,
) {
    val isTv: Boolean get() = formFactor == DeviceFormFactor.TV
    val isWide: Boolean get() = formFactor != DeviceFormFactor.COMPACT
    val isCompactHeight: Boolean get() = availableHeight < 520.dp
    val isLandscapeLike: Boolean get() = availableWidth > availableHeight && availableWidth >= 560.dp

    val horizontalPadding: Dp
        get() = when (formFactor) {
            DeviceFormFactor.TV -> 48.dp
            DeviceFormFactor.EXPANDED -> 32.dp
            DeviceFormFactor.MEDIUM -> 24.dp
            DeviceFormFactor.COMPACT -> 16.dp
        }

    val verticalOverscanPadding: Dp
        get() = if (isTv) 24.dp else 0.dp

    val maxContentWidth: Dp
        get() = when (formFactor) {
            DeviceFormFactor.TV -> 1440.dp
            DeviceFormFactor.EXPANDED -> 1280.dp
            DeviceFormFactor.MEDIUM -> 960.dp
            DeviceFormFactor.COMPACT -> 600.dp
        }

    val gridSpacing: Dp
        get() = when (formFactor) {
            DeviceFormFactor.TV -> 20.dp
            DeviceFormFactor.EXPANDED -> 18.dp
            DeviceFormFactor.MEDIUM -> 16.dp
            DeviceFormFactor.COMPACT -> 12.dp
        }

    val worldColumns: Int
        get() = when {
            isTv -> 3
            availableWidth >= 840.dp -> 3
            availableWidth >= 540.dp -> 2
            else -> 1
        }

    val alphabetColumns: Int
        get() = when {
            isTv || availableWidth >= 1040.dp -> 9
            availableWidth >= 780.dp -> 7
            availableWidth >= 540.dp -> 6
            else -> 4
        }

    val countingColumns: Int
        get() = when {
            isTv || availableWidth >= 680.dp -> 5
            availableWidth >= 480.dp -> 3
            else -> 2
        }

    val wordsColumns: Int
        get() = when {
            isTv || availableWidth >= 800.dp -> 5
            availableWidth >= 520.dp -> 3
            else -> 2
        }

    val colorsColumns: Int
        get() = when {
            isTv && availableWidth >= 960.dp -> 6
            availableWidth >= 540.dp -> 3
            else -> 2
        }

    val peekabooColumns: Int
        get() = when {
            isTv || availableWidth >= 660.dp -> 3
            else -> 2
        }
}

val LocalAdaptiveLayout = compositionLocalOf { AdaptiveLayoutInfo() }

@Composable
fun rememberIsTelevision(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    }
}

fun resolveAdaptiveLayout(
    availableWidth: Dp,
    availableHeight: Dp,
    isTelevision: Boolean,
): AdaptiveLayoutInfo {
    val formFactor = when {
        isTelevision -> DeviceFormFactor.TV
        availableWidth >= 840.dp -> DeviceFormFactor.EXPANDED
        availableWidth >= 600.dp -> DeviceFormFactor.MEDIUM
        else -> DeviceFormFactor.COMPACT
    }
    return AdaptiveLayoutInfo(
        formFactor = formFactor,
        availableWidth = availableWidth,
        availableHeight = availableHeight,
    )
}

/**
 * Adds a crisp D-pad / TV-remote / keyboard focus ring and gentle lift animation.
 * Completely invisible on touchscreens unless a control actually receives focus.
 */
@Composable
fun Modifier.adaptiveFocusHighlight(
    shape: Shape,
    focusColor: Color = SagePrimary,
    focusedScale: Float = 1.035f,
    borderWidth: Dp = 3.5.dp,
): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 420f),
        label = "adaptiveFocusScale",
    )
    return this
        .onFocusChanged { isFocused = it.isFocused }
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(
            if (isFocused) {
                Modifier.border(width = borderWidth, color = focusColor, shape = shape)
            } else {
                Modifier
            },
        )
}
