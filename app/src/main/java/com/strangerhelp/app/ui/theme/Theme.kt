package com.strangerhelp.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Primary = Color(0xFF171717)
val OnPrimary = Color(0xFFFFFFFF)
val Cyan = Color(0xFF50E3C2)
val CyanDeep = Color(0xFF29BC9B)
val Link = Color(0xFF0070F3)
val Error = Color(0xFFEE0000)
val Warning = Color(0xFFF5A623)
val Surface = Color(0xFFFFFFFF)
val SurfaceVariant = Color(0xFFFAFAFA)
val Hairline = Color(0xFFEBEBEB)
val Body = Color(0xFF4D4D4D)
val Muted = Color(0xFF888888)

private val LightColors = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    secondary = CyanDeep,
    onSecondary = OnPrimary,
    error = Error,
    surface = Surface,
    onSurface = Primary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = Body,
    outline = Hairline,
    outlineVariant = Hairline,
)

private val DarkColors = darkColorScheme(
    primary = CyanDeep,
    onPrimary = Primary,
    secondary = Cyan,
    onSecondary = Primary,
    error = Error,
    surface = Color(0xFF1A1A1A),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFCCCCCC),
    outline = Color(0xFF333333),
    outlineVariant = Color(0xFF444444),
)

@Composable
fun StrangerHelpTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content
    )
}
