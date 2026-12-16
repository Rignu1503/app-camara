package com.koma.camera.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CanvasOled = Color(0xFF000000)
val SurfacePill = Color(0xFF121311)
val SurfaceThumbnail = Color(0xFF151614)
val SurfaceSheet = Color(0xFF111210)
val HairlineBorder = Color(0x1FFFFFFF)
val ScrimFloating = Color(0xB80C0D0B)
val DeckScrim16x9 = Color(0xC7000000)
val AccentSage = Color(0xFF9EAD8B)
val AccentChampagne = Color(0xFFD4B475)
val TextPrimary = Color(0xFFF4F4F1)
val TextMuted = Color(0xFF8E9089)
val GuideHaloDark = Color(0x8A000000)
val GuideStrokeWhite = Color(0xFFF4F4F1)

val TabularNumberStyle = TextStyle(
    fontFamily = FontFamily.SansSerif,
    fontFeatureSettings = "tnum"
)

private val KomaDarkColorScheme = darkColorScheme(
    primary = AccentSage,
    onPrimary = CanvasOled,
    secondary = AccentChampagne,
    onSecondary = CanvasOled,
    tertiary = AccentSage,
    background = CanvasOled,
    onBackground = TextPrimary,
    surface = SurfacePill,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceThumbnail,
    onSurfaceVariant = TextMuted,
    outline = HairlineBorder,
    outlineVariant = HairlineBorder
)

private val KomaTypography = Typography(
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.2).sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = TextMuted
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = TextMuted
    )
)

@Composable
fun KomaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KomaDarkColorScheme,
        typography = KomaTypography,
        content = content
    )
}
