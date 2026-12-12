package com.hongguo.remote.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

/**
 * 主题：跟随系统（Android 12+ 用系统壁纸取色），旧系统回落到红果品牌色。
 *
 * 之前只覆盖了 primary/secondary/tertiary 三个槽位，其余全靠 Material 默认值，
 * 导致卡片 surface 与页面背景几乎同色、看不出层次（2026-12-12 要求按系统风格美化）。
 */
private val RedPrimary = Color(0xFFE1251B)      // 红果品牌红
private val YellowSecondary = Color(0xFFF2A900)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF5C1512),
    primaryContainer = Color(0xFF5C1512),
    onPrimaryContainer = Color(0xFFFFDAD6),
    secondary = YellowSecondary,
    tertiary = Color(0xFFEF5350)
)

private val LightScheme = lightColorScheme(
    primary = RedPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = YellowSecondary,
    tertiary = Color(0xFFBA1A1A)
)

@Composable
fun HongguoRemoteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        // 系统能提供壁纸取色就用系统的：和其它 App 观感一致，也自动跟深/浅色切换
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)

        darkTheme -> DarkScheme
        else -> LightScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
