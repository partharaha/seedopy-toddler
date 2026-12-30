package com.tinysprout.toddlerlearn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TinySproutLightColorScheme = lightColorScheme(
    primary = SagePrimary,
    onPrimary = CreamBackground,
    primaryContainer = SageTintLight,
    onPrimaryContainer = SageInkDark,
    secondary = HoneyGold,
    onSecondary = CharcoalInk,
    secondaryContainer = SproutBadgeBg,
    onSecondaryContainer = CharcoalInk,
    tertiary = Terracotta,
    onTertiary = CreamBackground,
    background = CreamBackground,
    onBackground = CharcoalInk,
    surface = WarmWhiteCard,
    onSurface = CharcoalInk,
    surfaceVariant = SoftStonePill,
    onSurfaceVariant = WarmGrayInk,
    outline = LinenBorder,
    outlineVariant = LinenBorderSubtle,
)

val TinySproutShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun TinySproutTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TinySproutLightColorScheme,
        typography = TinySproutTypography,
        shapes = TinySproutShapes,
        content = content,
    )
}
