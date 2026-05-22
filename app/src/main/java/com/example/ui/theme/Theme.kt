package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = EmeraldGreen,
    secondary = ElectricBlue,
    tertiary = OrangeWarning,
    background = DarkBg,
    surface = CharcoalSlate,
    onBackground = TextWhite,
    onSurface = TextWhite,
    primaryContainer = CharcoalSlate,
    secondaryContainer = CharcoalSlate
  )

private val LightColorScheme = DarkColorScheme // Keep app strictly dark mode-themed for clinical tech vibe

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark Theme for requested cinema aesthetics
  dynamicColor: Boolean = false, // Disable dynamic colors to keep precise custom design active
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
