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

private val CyberColorScheme = darkColorScheme(
  primary = CyberPrimary,
  secondary = CyberSecondary,
  tertiary = CyberAccent,
  background = CyberDarkBg,
  surface = CyberSurface,
  onPrimary = CyberDarkBg,
  onSecondary = CyberOnBg,
  onBackground = CyberOnBg,
  onSurface = CyberOnBg,
  error = CyberRedAccent,
  outline = CyberMuted
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to enforce Zyperix professional branding palette
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
    val context = LocalContext.current
    if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
  } else {
    // Both settings map to our beautiful cyber brand color system
    CyberColorScheme
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
