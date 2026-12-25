package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldBright,
    secondary = MembershipTeal,
    onSecondary = StudioNavyVoid,
    secondaryContainer = MembershipContainer,
    onSecondaryContainer = MembershipTeal,
    tertiary = SuperChatGold,
    onTertiary = StudioNavyVoid,
    tertiaryContainer = SuperChatContainer,
    onTertiaryContainer = SuperChatGold,
    background = StudioNavyVoid,
    onBackground = StudioTextPrimary,
    surface = StudioNavyBase,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioNavySurface,
    onSurfaceVariant = StudioTextSecondary,
    surfaceContainerLowest = StudioNavyVoid,
    surfaceContainerLow = StudioNavyBase,
    surfaceContainer = StudioNavySurface,
    surfaceContainerHigh = StudioNavyElevated,
    surfaceContainerHighest = StudioNavyBorder,
    outline = StudioOutline,
    outlineVariant = StudioNavyBorder,
    error = LiveCrimson,
    onError = StudioTextPrimary,
    errorContainer = LiveCrimsonContainer,
    onErrorContainer = LiveCrimson,
)

private val StudioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BdLiveVoiceReaderTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudioDarkColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content
    )
}
