package com.example.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GoblinGreenPrimaryLight = Color(0xFF1E6B52)
private val GoblinGreenContainerLight = Color(0xFFA7F2D3)
private val GoblinAmberSecondaryLight = Color(0xFF7D5800)
private val GoblinAmberContainerLight = Color(0xFFFFDEA1)
private val GoblinSlateTertiaryLight = Color(0xFF3A6373)
private val GoblinSurfaceLight = Color(0xFFF6FBF7)
private val GoblinSurfaceContainerLight = Color(0xFFEAF2ED)
private val GoblinOnSurfaceLight = Color(0xFF161D19)
private val GoblinOutlineLight = Color(0xFF6F7973)

private val GoblinGreenPrimaryDark = Color(0xFF8CD5B7)
private val GoblinGreenContainerDark = Color(0xFF00513B)
private val GoblinAmberSecondaryDark = Color(0xFFF5BF48)
private val GoblinAmberContainerDark = Color(0xFF5F4100)
private val GoblinSlateTertiaryDark = Color(0xFFA3CCDE)
private val GoblinSurfaceDark = Color(0xFF0F1512)
private val GoblinSurfaceContainerDark = Color(0xFF1A221E)
private val GoblinOnSurfaceDark = Color(0xFFDEE4DF)
private val GoblinOutlineDark = Color(0xFF89938C)

private val LightColorScheme = lightColorScheme(
    primary = GoblinGreenPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = GoblinGreenContainerLight,
    onPrimaryContainer = Color(0xFF002116),
    secondary = GoblinAmberSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = GoblinAmberContainerLight,
    onSecondaryContainer = Color(0xFF271900),
    tertiary = GoblinSlateTertiaryLight,
    onTertiary = Color.White,
    background = GoblinSurfaceLight,
    onBackground = GoblinOnSurfaceLight,
    surface = GoblinSurfaceLight,
    onSurface = GoblinOnSurfaceLight,
    surfaceContainerLow = Color(0xFFF0F6F2),
    surfaceContainer = GoblinSurfaceContainerLight,
    surfaceContainerHigh = Color(0xFFE4ECE7),
    outline = GoblinOutlineLight
)

private val DarkColorScheme = darkColorScheme(
    primary = GoblinGreenPrimaryDark,
    onPrimary = Color(0xFF003828),
    primaryContainer = GoblinGreenContainerDark,
    onPrimaryContainer = Color(0xFFA7F2D3),
    secondary = GoblinAmberSecondaryDark,
    onSecondary = Color(0xFF422C00),
    secondaryContainer = GoblinAmberContainerDark,
    onSecondaryContainer = Color(0xFFFFDEA1),
    tertiary = GoblinSlateTertiaryDark,
    onTertiary = Color(0xFF003544),
    background = GoblinSurfaceDark,
    onBackground = GoblinOnSurfaceDark,
    surface = GoblinSurfaceDark,
    onSurface = GoblinOnSurfaceDark,
    surfaceContainerLow = Color(0xFF141B18),
    surfaceContainer = GoblinSurfaceContainerDark,
    surfaceContainerHigh = Color(0xFF242D28),
    outline = GoblinOutlineDark
)

private val GoblinTypography = Typography(
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Medium
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

private val GoblinShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun GoblinsBrainTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GoblinTypography,
        shapes = GoblinShapes,
        content = content
    )
}
