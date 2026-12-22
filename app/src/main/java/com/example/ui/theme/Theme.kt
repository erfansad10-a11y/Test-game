package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShahDarkColorScheme = darkColorScheme(
    primary = ShahGold,
    onPrimary = ShahDarkBg,
    primaryContainer = ShahPersianBlue,
    onPrimaryContainer = ShahIvory,
    secondary = ShahTurquoise,
    onSecondary = ShahDarkBg,
    secondaryContainer = ShahSurfaceVariant,
    onSecondaryContainer = ShahTurquoiseLight,
    tertiary = ShahCrimson,
    onTertiary = ShahIvory,
    background = ShahDarkBg,
    onBackground = ShahIvory,
    surface = ShahSurface,
    onSurface = ShahIvory,
    surfaceVariant = ShahSurfaceVariant,
    onSurfaceVariant = ShahIvoryMuted,
    outline = ShahSurfaceBorder,
    error = ShahCrimsonBright,
    onError = ShahIvory
)

val ShahShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ShahanshahTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShahDarkColorScheme,
        typography = ShahTypography,
        shapes = ShahShapes,
        content = content
    )
}
