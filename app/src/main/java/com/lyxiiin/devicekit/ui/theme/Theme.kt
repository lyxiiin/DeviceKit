// ============================================================
//  02-Theme.kt
//  包路径：com.devicekit.ui.theme
//  级别：🔵 可抄
//  作用：设计 Token（对应 02-UI设计规范.md）+ Material3 主题
// ============================================================
package com.lyxiiin.devicekit.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// ------------------------------------------------------------
//  颜色 Token —— 浅色
// ------------------------------------------------------------
private val LightColors = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF0842A0),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF1F2329),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1F2329),
    surfaceVariant = Color(0xFFF1F4F9),
    onSurfaceVariant = Color(0xFF5F6B7A),
    outline = Color(0xFFE1E5EA),
    error = Color(0xFFD93025),
    onError = Color(0xFFFFFFFF)
)

// ------------------------------------------------------------
//  颜色 Token —— 深色
// ------------------------------------------------------------
private val DarkColors = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    background = Color(0xFF121417),
    onBackground = Color(0xFFE6E8EB),
    surface = Color(0xFF1E2024),
    onSurface = Color(0xFFE6E8EB),
    surfaceVariant = Color(0xFF262A2F),
    onSurfaceVariant = Color(0xFF9AA4B2),
    outline = Color(0xFF30353B),
    error = Color(0xFFF28B82),
    onError = Color(0xFF3B0906)
)

// ------------------------------------------------------------
//  语义色（不随 MaterialTheme 变化，需配合深色模式手动切换）
// ------------------------------------------------------------
object StatusColors {
    val success = Color(0xFF1E8E3E)
    val warning = Color(0xFFE37400)
    val error = Color(0xFFD93025)
    val codeBg = Color(0xFF0F172A)
    val codeText = Color(0xFFE2E8F0)
}

object ModuleColors {
    val bleBg = Color(0xFFD3E3FD)
    val bleFg = Color(0xFF0842A0)
    val mqttBg = Color(0xFFDDF4E4)
    val mqttFg = Color(0xFF146C2E)
    val dslBg = Color(0xFFFDE8D3)
    val dslFg = Color(0xFF8F4A00)
    val kitBg = Color(0xFFEADDFF)
    val kitFg = Color(0xFF4F378B)
}

// ------------------------------------------------------------
//  字体
// ------------------------------------------------------------
val MonoFontFamily = FontFamily.Monospace

private val AppTypography = Typography(
    // 大数字（解析结果）
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp
    ),
    // 页面标题
    headlineSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    // 卡片标题 / AppBar
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    // 正文
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    // 标签
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

// ------------------------------------------------------------
//  主题入口
// ------------------------------------------------------------
@Composable
fun DeviceKitTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}

// ------------------------------------------------------------
//  等宽文本样式（Hex 数据必用）
// ------------------------------------------------------------
val MonoTextStyle = TextStyle(
    fontFamily = MonoFontFamily,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.sp
)
