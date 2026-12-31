package com.tinysprout.toddlerlearn.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tinysprout.toddlerlearn.R
import com.tinysprout.toddlerlearn.ui.artwork.WordIllustration
import com.tinysprout.toddlerlearn.ui.theme.CharcoalInk
import com.tinysprout.toddlerlearn.ui.theme.LinenBorderAlt
import com.tinysprout.toddlerlearn.ui.theme.LocalAdaptiveLayout
import com.tinysprout.toddlerlearn.ui.theme.MoonBadgeBg
import com.tinysprout.toddlerlearn.ui.theme.MoonBadgeBorder
import com.tinysprout.toddlerlearn.ui.theme.SoftStonePill
import com.tinysprout.toddlerlearn.ui.theme.StoneInk
import com.tinysprout.toddlerlearn.ui.theme.WarmGrayInk
import com.tinysprout.toddlerlearn.ui.theme.adaptiveFocusHighlight

@Composable
fun SleepyWindDownScreen(
    childName: String,
    onRequestMoreTime: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = LocalAdaptiveLayout.current
    val floatTransition = rememberInfiniteTransition(label = "moonFloat")
    val floatY by floatTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2250, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "moonOffset",
    )

    val title = if (childName.isNotBlank()) {
        stringResource(R.string.wind_down_title_child, childName)
    } else {
        stringResource(R.string.wind_down_title)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (layout.isLandscapeLike && layout.isCompactHeight) {
            Row(
                modifier = Modifier.widthIn(max = 760.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(32.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .size(144.dp)
                        .offset(y = floatY.dp),
                    shape = CircleShape,
                    color = MoonBadgeBg,
                    border = BorderStroke(1.dp, MoonBadgeBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        WordIllustration(id = "moon", modifier = Modifier.size(98.dp))
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(text = title, style = MaterialTheme.typography.displayMedium, color = CharcoalInk)
                    Text(
                        text = stringResource(R.string.wind_down_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                    )
                    PlayAgainButton(onRequestMoreTime)
                }
            }
        } else {
            Column(
                modifier = Modifier.widthIn(max = 460.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .size(if (layout.isTv) 180.dp else 160.dp)
                        .offset(y = floatY.dp),
                    shape = CircleShape,
                    color = MoonBadgeBg,
                    border = BorderStroke(1.dp, MoonBadgeBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        WordIllustration(
                            id = "moon",
                            modifier = Modifier.size(if (layout.isTv) 126.dp else 112.dp),
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayMedium,
                        color = CharcoalInk,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = stringResource(R.string.wind_down_body),
                        style = MaterialTheme.typography.bodyLarge,
                        color = WarmGrayInk,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                PlayAgainButton(onRequestMoreTime)
            }
        }
    }
}

@Composable
private fun PlayAgainButton(onRequestMoreTime: () -> Unit) {
    val shape = RoundedCornerShape(50)
    OutlinedButton(
        onClick = onRequestMoreTime,
        shape = shape,
        border = BorderStroke(1.dp, LinenBorderAlt),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = SoftStonePill,
            contentColor = StoneInk,
        ),
        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
        modifier = Modifier
            .adaptiveFocusHighlight(shape)
            .testTag("wind_down_play_again_button"),
    ) {
        Text(
            text = stringResource(R.string.play_again),
            style = MaterialTheme.typography.labelLarge,
        )
    }
}
