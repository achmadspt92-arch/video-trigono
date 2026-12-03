package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme =
  darkColorScheme(
    primary = StudioBlueLight,
    onPrimary = ChalkboardDeep,
    primaryContainer = StudioOnBlueContainer,
    onPrimaryContainer = StudioBlueContainer,
    secondary = StudioEmeraldLight,
    onSecondary = ChalkboardDeep,
    secondaryContainer = StudioOnEmeraldContainer,
    onSecondaryContainer = StudioEmeraldContainer,
    tertiary = StudioAmberLight,
    onTertiary = ChalkboardDeep,
    tertiaryContainer = StudioOnAmberContainer,
    onTertiaryContainer = StudioAmberContainer,
    error = StudioCoralLight,
    onError = ChalkboardDeep,
    background = ChalkboardDeep,
    onBackground = ChalkInk,
    surface = ChalkboardSurface,
    onSurface = ChalkInk,
    surfaceVariant = ChalkboardElevated,
    onSurfaceVariant = ChalkMuted,
    outline = OutlineDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = StudioBlue,
    onPrimary = Color.White,
    primaryContainer = StudioBlueContainer,
    onPrimaryContainer = StudioOnBlueContainer,
    secondary = StudioEmerald,
    onSecondary = Color.White,
    secondaryContainer = StudioEmeraldContainer,
    onSecondaryContainer = StudioOnEmeraldContainer,
    tertiary = StudioAmber,
    onTertiary = Color.White,
    tertiaryContainer = StudioAmberContainer,
    onTertiaryContainer = StudioOnAmberContainer,
    error = StudioCoral,
    onError = Color.White,
    background = ParchmentBg,
    onBackground = InkOnLight,
    surface = ParchmentSurface,
    onSurface = InkOnLight,
    surfaceVariant = ParchmentSurfaceVariant,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight,
  )

val StudioShapes =
  Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
  )

@Composable
fun TrigonoStudioTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    shapes = StudioShapes,
    content = content,
  )
}
