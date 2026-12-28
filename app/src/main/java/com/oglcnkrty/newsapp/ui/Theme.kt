package com.oglcnkrty.newsapp.ui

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

private val LightColors = lightColorScheme(
    primary = Color(0xFF0B4F6C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCFE6F1),
    onPrimaryContainer = Color(0xFF062F41),
    secondary = Color(0xFF4A626E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5E5ED),
    onSecondaryContainer = Color(0xFF10303D),
    background = Color(0xFFFBFCFD),
    onBackground = Color(0xFF12191D),
    surface = Color(0xFFFBFCFD),
    onSurface = Color(0xFF12191D),
    surfaceVariant = Color(0xFFE4EAED),
    onSurfaceVariant = Color(0xFF4B585F),
    surfaceContainer = Color(0xFFF0F4F6),
    surfaceContainerHigh = Color(0xFFE9EEF1),
    surfaceContainerHighest = Color(0xFFE2E9EC),
    outline = Color(0xFF74828A),
    outlineVariant = Color(0xFFD3DBDF)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8CCBE6),
    onPrimary = Color(0xFF053446),
    primaryContainer = Color(0xFF104A61),
    onPrimaryContainer = Color(0xFFD0E9F5),
    secondary = Color(0xFFB2CAD6),
    onSecondary = Color(0xFF1C333E),
    secondaryContainer = Color(0xFF2B434E),
    onSecondaryContainer = Color(0xFFD5E5ED),
    background = Color(0xFF0E1417),
    onBackground = Color(0xFFE3E9EC),
    surface = Color(0xFF0E1417),
    onSurface = Color(0xFFE3E9EC),
    surfaceVariant = Color(0xFF2A3439),
    onSurfaceVariant = Color(0xFFB4C0C6),
    surfaceContainer = Color(0xFF172024),
    surfaceContainerHigh = Color(0xFF1F292E),
    surfaceContainerHighest = Color(0xFF283338),
    outline = Color(0xFF89979E),
    outlineVariant = Color(0xFF334046)
)

private val Default = Typography()

/** Serif headlines set news text apart from buttons and labels. */
private fun TextStyle.headline(size: Int, lineHeight: Int) = copy(
    fontFamily = FontFamily.Serif,
    fontWeight = FontWeight.Bold,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

private val NewsTypography = Typography(
    headlineLarge = Default.headlineLarge.headline(32, 40),
    headlineMedium = Default.headlineMedium.headline(27, 35),
    headlineSmall = Default.headlineSmall.headline(23, 30),
    titleLarge = Default.titleLarge.headline(22, 28),
    titleMedium = Default.titleMedium.headline(17, 23),
    bodyLarge = Default.bodyLarge.copy(fontSize = 17.sp, lineHeight = 27.sp, letterSpacing = 0.sp)
)

@Composable
fun NewsAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        typography = NewsTypography,
        content = content
    )
}
