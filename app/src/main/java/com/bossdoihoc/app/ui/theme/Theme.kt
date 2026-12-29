package com.bossdoihoc.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CreamBg = Color(0xFFFFF6E8)
val WarmSurface = Color(0xFFFFFFFF)
val SoftPeach = Color(0xFFFFE9CB)
val WarmBorder = Color(0xFFF2D2AB)
val PeachPrimary = Color(0xFFFF8647)
val PeachDark = Color(0xFFD65A1F)
val AmberPrimary = PeachPrimary
val AmberDark = PeachDark
val MintPrimary = Color(0xFF2EC49A)
val MintDark = Color(0xFF1D9473)
val MintBg = Color(0xFFE3F9F2)
val SunnyYellow = Color(0xFFFFD147)
val SunnyDark = Color(0xFFD99B0E)
val GoldCoin = SunnyYellow
val GoldBg = Color(0xFFFFF4C2)
val CocoaInk = Color(0xFF3A2618)
val OutlineBrown = Color(0xFF4A3326)
val MutedCocoa = Color(0xFF7C614C)
val JadeSuccess = MintDark
val JadeBg = MintBg
val CrimsonError = Color(0xFFEE5253)
val CrimsonBg = Color(0xFFFDECEB)
val LanternRed = Color(0xFFEE5253)

private val BossColorScheme = lightColorScheme(
    primary = PeachPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftPeach,
    onPrimaryContainer = CocoaInk,
    secondary = MintPrimary,
    onSecondary = Color.White,
    background = CreamBg,
    onBackground = CocoaInk,
    surface = WarmSurface,
    onSurface = CocoaInk,
    surfaceVariant = Color(0xFFFFEFE0),
    onSurfaceVariant = MutedCocoa,
    outline = WarmBorder,
    error = CrimsonError,
    onError = Color.White
)

private val BossTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        color = CocoaInk,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        color = CocoaInk,
        lineHeight = 27.sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = CocoaInk
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        color = CocoaInk
    ),
    bodyLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        color = CocoaInk,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.Normal,
        color = MutedCocoa,
        lineHeight = 19.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = CocoaInk
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = MutedCocoa
    )
)

@Composable
fun BossDoiHocTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BossColorScheme,
        typography = BossTypography,
        content = content
    )
}
