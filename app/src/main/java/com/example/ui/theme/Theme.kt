package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val EduLightColorScheme = lightColorScheme(
    primary = ScholarIndigo,
    onPrimary = Color.White,
    primaryContainer = ScholarIndigoSoft,
    onPrimaryContainer = ScholarIndigoDeep,
    secondary = BengalTerracotta,
    onSecondary = Color.White,
    secondaryContainer = BengalTerracottaContainer,
    onSecondaryContainer = Color(0xFF5D190A),
    tertiary = BotanicalEmerald,
    onTertiary = Color.White,
    tertiaryContainer = BotanicalEmeraldContainer,
    onTertiaryContainer = Color(0xFF0A3327),
    background = IvoryParchment,
    onBackground = InkCharcoal,
    surface = IvoryParchment,
    onSurface = InkCharcoal,
    surfaceVariant = WarmPaper,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color(0xFFFFFDFA),
    surfaceContainerLow = IvoryParchment,
    surfaceContainer = WarmPaper,
    surfaceContainerHigh = CreamFolio,
    outline = HairlineParchment,
    outlineVariant = Color(0xFFE6DEC9),
    error = ScholarError,
    onError = Color.White,
    errorContainer = ScholarErrorContainer,
    onErrorContainer = Color(0xFF410E0B)
)

private val EduDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9AB8E8),
    onPrimary = ScholarIndigoDeep,
    primaryContainer = ScholarIndigo,
    onPrimaryContainer = ScholarIndigoSoft,
    secondary = BengalTerracottaDark,
    onSecondary = Color(0xFF3E1006),
    secondaryContainer = Color(0xFF6B2413),
    onSecondaryContainer = BengalTerracottaContainer,
    tertiary = BotanicalEmeraldDark,
    onTertiary = Color(0xFF06291E),
    tertiaryContainer = Color(0xFF154D3D),
    onTertiaryContainer = BotanicalEmeraldContainer,
    background = MidnightInkwell,
    onBackground = PaperWhite,
    surface = MidnightInkwell,
    onSurface = PaperWhite,
    surfaceVariant = MidnightSlate,
    onSurfaceVariant = SlateMuted,
    surfaceContainerLowest = Color(0xFF0B1017),
    surfaceContainerLow = MidnightInkwell,
    surfaceContainer = MidnightSlate,
    surfaceContainerHigh = MidnightFolio,
    outline = HairlineSlate,
    outlineVariant = Color(0xFF253143),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC)
)

val EduMasterShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EduMasterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EduDarkColorScheme else EduLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EduMasterTypography,
        shapes = EduMasterShapes,
        content = content
    )
}
