package com.hongguo.remote.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * 主题：与 H5（hongguo-remote-h5）同一套设计语言，不再跟随系统壁纸取色。
 *
 * H5 是「深底 + 品牌红」：bg #0b0e13 / card #161c26 / line #263042 / 强调 #e0453a。
 * App 之前跟着壁纸取色，同一台手机上颜色和 H5 完全不像（2026-12-13 用户要求统一）。
 * 浅色模式用同一套色阶的亮色版本：白底 + 浅灰卡片 + 同一个品牌红。
 */
private val BrandRed = Color(0xFFE0453A)
private val BrandRedSoft = Color(0xFFFF6B5E)

private val LightScheme = lightColorScheme(
    primary = BrandRed,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE4E1),
    onPrimaryContainer = Color(0xFF5C1510),
    secondary = Color(0xFF8A5A00),
    onSecondary = Color.White,
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF12161C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF12161C),
    surfaceVariant = Color(0xFFF4F5F8),
    onSurfaceVariant = Color(0xFF6B7280),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFBFC),
    surfaceContainer = Color(0xFFF5F6F8),
    surfaceContainerHigh = Color(0xFFF0F1F4),
    surfaceContainerHighest = Color(0xFFEAECEF),
    surfaceDim = Color(0xFFEBEDF0),
    surfaceBright = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE4E1),
    onSecondaryContainer = Color(0xFF5C1510),
    outline = Color(0xFFE3E6EC),
    outlineVariant = Color(0xFFEDEFF3),
    error = Color(0xFFD93025),
    onError = Color.White,
    errorContainer = Color(0xFFFDE7E6),
    onErrorContainer = Color(0xFF7A1A13)
)

private val DarkScheme = darkColorScheme(
    primary = BrandRedSoft,
    onPrimary = Color(0xFF3A0F0B),
    primaryContainer = Color(0xFF3A1110),
    onPrimaryContainer = Color(0xFFFFD9D5),
    secondary = Color(0xFFF2B45A),
    onSecondary = Color(0xFF2A1A00),
    background = Color(0xFF0B0E13),
    onBackground = Color(0xFFEEF2F8),
    surface = Color(0xFF0B0E13),
    onSurface = Color(0xFFEEF2F8),
    surfaceVariant = Color(0xFF1F2735),
    onSurfaceVariant = Color(0xFF8A94A6),
    surfaceContainerLowest = Color(0xFF080A0E),
    surfaceContainerLow = Color(0xFF0F141B),
    surfaceContainer = Color(0xFF131A24),
    surfaceContainerHigh = Color(0xFF161C26),
    surfaceContainerHighest = Color(0xFF1F2735),
    surfaceDim = Color(0xFF0B0E13),
    surfaceBright = Color(0xFF2A3444),
    secondaryContainer = Color(0xFF3A1110),
    onSecondaryContainer = Color(0xFFFFD9D5),
    outline = Color(0xFF263042),
    outlineVariant = Color(0xFF1D2432),
    error = Color(0xFFFF6B5E),
    onError = Color(0xFF3A0F0B),
    errorContainer = Color(0xFF3A1110),
    onErrorContainer = Color(0xFFFFD9D5)
)

/** 圆角与 H5 的 .card 对齐（16dp），列表项统一这档 */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun HongguoRemoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        shapes = AppShapes,
        content = content
    )
}
