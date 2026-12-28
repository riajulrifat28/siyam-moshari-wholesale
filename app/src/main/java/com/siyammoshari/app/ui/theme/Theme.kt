package com.siyammoshari.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SiyamLightColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = PureWhite,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = BrandGold,
    onSecondary = PureWhite,
    secondaryContainer = GoldContainer,
    onSecondaryContainer = OnGoldContainer,
    tertiary = DeepInk,
    onTertiary = Cream,
    background = Cream,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = CreamVariant,
    onSurfaceVariant = MutedInk,
    outline = SoftOutline,
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorRed
)

@Composable
fun SiyamMoshariTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SiyamLightColorScheme,
        typography = SiyamTypography,
        content = content
    )
}
