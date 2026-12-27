package com.northfield.crackgauge.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightBlueprintScheme = lightColorScheme(
    primary = TerracottaPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainerLight,
    onPrimaryContainer = OnTerracottaContainerLight,
    secondary = SteelSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = SteelContainerLight,
    onSecondaryContainer = OnSteelContainerLight,
    tertiary = AmberTertiaryLight,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainerLight,
    onTertiaryContainer = OnAmberContainerLight,
    error = EngineerErrorLight,
    onError = Color.White,
    errorContainer = EngineerErrorContainerLight,
    onErrorContainer = OnEngineerErrorContainerLight,
    background = BlueprintPaperBg,
    onBackground = BlueprintInk,
    surface = BlueprintPaperSurface,
    onSurface = BlueprintInk,
    surfaceVariant = BlueprintPaperContainer,
    onSurfaceVariant = BlueprintInkMuted,
    surfaceContainer = BlueprintPaperContainer,
    surfaceContainerHigh = BlueprintPaperContainerHigh,
    outline = BlueprintOutline,
    outlineVariant = BlueprintOutlineVariant,
)

private val DarkBlueprintScheme = darkColorScheme(
    primary = TerracottaPrimaryDark,
    onPrimary = OnTerracottaDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = OnTerracottaContainerDark,
    secondary = SteelSecondaryDark,
    onSecondary = OnSteelDark,
    secondaryContainer = SteelContainerDark,
    onSecondaryContainer = OnSteelContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    error = EngineerErrorDark,
    onError = OnEngineerErrorDark,
    errorContainer = EngineerErrorContainerDark,
    onErrorContainer = OnEngineerErrorContainerDark,
    background = DarkroomBg,
    onBackground = DarkroomInk,
    surface = DarkroomSurface,
    onSurface = DarkroomInk,
    surfaceVariant = DarkroomContainer,
    onSurfaceVariant = DarkroomInkMuted,
    surfaceContainer = DarkroomContainer,
    surfaceContainerHigh = DarkroomContainerHigh,
    outline = DarkroomOutline,
    outlineVariant = DarkroomOutlineVariant,
)

private val CrackGaugeShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun CrackGaugeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkBlueprintScheme
        else -> LightBlueprintScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CrackGaugeTypography,
        shapes = CrackGaugeShapes,
        content = content,
    )
}
