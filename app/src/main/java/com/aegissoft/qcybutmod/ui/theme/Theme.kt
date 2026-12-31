package com.aegissoft.qcybutmod.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp

@Composable
fun QcyTheme(
    shading: AppShading = AppShading.AUTO,
    color: AppThemeColor = AppThemeColor.DYNAMIC,
    content: @Composable () -> Unit
) {
    val dark = shading.isDark(isSystemInDarkTheme())
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val dynamic = remember(context, configuration, dark) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else null
    }
    val neutral = color == AppThemeColor.NEUTRAL
    val shadingSurfaces = appSurfaces(shading, dark)
    val surfaces = if (neutral) shadingSurfaces.withGrayscaleSurfaces() else shadingSurfaces
    val materialYou = dynamic?.primary ?: AppThemeColor.DYNAMIC.accent(dark)
    val primary = if (color == AppThemeColor.DYNAMIC) materialYou else color.accent(dark)
    val palette = AppColors(surfaces, dark, materialYou, primary)
    val wallpaperScheme = dynamic?.takeIf { color == AppThemeColor.DYNAMIC }
    val standardScheme = if (dark) darkColorScheme() else lightColorScheme()
    val base = wallpaperScheme ?: standardScheme
    val accentContainer = primary.copy(alpha = 0.14f).compositeOver(surfaces.surface)
    val inverseSurface = if (dark) Color(0xFFE6E6E6) else Color(0xFF303030)
    val colorScheme = base.copy(
        primary = primary,
        onPrimary = palette.onPrimary,
        primaryContainer = wallpaperScheme?.primaryContainer ?: accentContainer,
        onPrimaryContainer = wallpaperScheme?.onPrimaryContainer ?: surfaces.text,
        inversePrimary = wallpaperScheme?.inversePrimary ?: color.accent(!dark),
        secondary = wallpaperScheme?.secondary ?: primary,
        onSecondary = wallpaperScheme?.onSecondary ?: palette.onPrimary,
        secondaryContainer = wallpaperScheme?.secondaryContainer ?: accentContainer,
        onSecondaryContainer = wallpaperScheme?.onSecondaryContainer ?: surfaces.text,
        tertiary = wallpaperScheme?.tertiary ?: primary,
        onTertiary = wallpaperScheme?.onTertiary ?: palette.onPrimary,
        tertiaryContainer = wallpaperScheme?.tertiaryContainer ?: accentContainer,
        onTertiaryContainer = wallpaperScheme?.onTertiaryContainer ?: surfaces.text,
        background = surfaces.background,
        onBackground = surfaces.text,
        surface = surfaces.surface,
        onSurface = surfaces.text,
        surfaceVariant = surfaces.surfaceVariant,
        surfaceTint = primary,
        inverseSurface = if (neutral) inverseSurface else base.inverseSurface,
        inverseOnSurface = if (neutral) contrastingText(inverseSurface) else base.inverseOnSurface,
        onSurfaceVariant = surfaces.secondaryText,
        surfaceDim = surfaces.background,
        surfaceBright = surfaces.surfaceVariant,
        surfaceContainerLowest = surfaces.background,
        surfaceContainerLow = surfaces.surface,
        surfaceContainer = surfaces.surfaceVariant,
        surfaceContainerHigh = surfaces.surfaceVariant,
        surfaceContainerHighest = surfaces.surfaceVariant,
        outline = surfaces.mutedText,
        outlineVariant = surfaces.border,
        error = surfaces.danger,
        onError = palette.onDanger,
        errorContainer = standardScheme.errorContainer,
        onErrorContainer = standardScheme.onErrorContainer
    )

    CompositionLocalProvider(LocalAppColors provides palette) {
        MaterialTheme(colorScheme = colorScheme) {
            // Allow text with a custom font size to use its natural line height.
            CompositionLocalProvider(LocalTextStyle provides TextStyle(fontSize = 16.sp), content = content)
        }
    }
}
