package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val DarkBg = Color(0xFF0B0F17)
val DarkSurface = Color(0xFF121826)
val DarkSurfaceVariant = Color(0xFF192234)
val DarkText = Color(0xFFF3F6FB)
val DarkMuted = Color(0xFF94A3B8)
val DarkBorder = Color(0x14FFFFFF)

val LightBg = Color(0xFFF4F7FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEEF2F7)
val LightText = Color(0xFF0F172A)
val LightMuted = Color(0xFF64748B)
val LightBorder = Color(0x170F172A)

val DarkPc = Color(0xFF38BDF8)
val DarkPcSoft = Color(0x2438BDF8)
val DarkStudy = Color(0xFF34D399)
val DarkStudySoft = Color(0x2434D399)
val DarkHome = Color(0xFFFBBF24)
val DarkHomeSoft = Color(0x24FBBF24)
val DarkDanger = Color(0xFFF87171)
val DarkDangerSoft = Color(0x24F87171)

val LightPc = Color(0xFF0284C7)
val LightPcSoft = Color(0x1C0284C7)
val LightStudy = Color(0xFF059669)
val LightStudySoft = Color(0x1C059669)
val LightHome = Color(0xFFD97706)
val LightHomeSoft = Color(0x1FD97706)
val LightDanger = Color(0xFFDC2626)
val LightDangerSoft = Color(0x1ADC2626)

@Immutable
data class TrackerExtendedColors(
    val pc: Color,
    val pcSoft: Color,
    val onPc: Color,
    val study: Color,
    val studySoft: Color,
    val onStudy: Color,
    val home: Color,
    val homeSoft: Color,
    val onHome: Color,
    val danger: Color,
    val dangerSoft: Color,
    val border: Color,
    val muted: Color,
    val surfaceElevated: Color,
    val trackBg: Color,
)

val DarkTrackerColors = TrackerExtendedColors(
    pc = DarkPc,
    pcSoft = DarkPcSoft,
    onPc = Color(0xFF041E2B),
    study = DarkStudy,
    studySoft = DarkStudySoft,
    onStudy = Color(0xFF06281E),
    home = DarkHome,
    homeSoft = DarkHomeSoft,
    onHome = Color(0xFF271800),
    danger = DarkDanger,
    dangerSoft = DarkDangerSoft,
    border = DarkBorder,
    muted = DarkMuted,
    surfaceElevated = DarkSurfaceVariant,
    trackBg = Color(0x2994A3B8),
)

val LightTrackerColors = TrackerExtendedColors(
    pc = LightPc,
    pcSoft = LightPcSoft,
    onPc = Color.White,
    study = LightStudy,
    studySoft = LightStudySoft,
    onStudy = Color.White,
    home = LightHome,
    homeSoft = LightHomeSoft,
    onHome = Color.White,
    danger = LightDanger,
    dangerSoft = LightDangerSoft,
    border = LightBorder,
    muted = LightMuted,
    surfaceElevated = LightSurfaceVariant,
    trackBg = Color(0x2494A3B8),
)

val LocalTrackerColors = staticCompositionLocalOf { DarkTrackerColors }
