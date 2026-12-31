package com.aegissoft.qcybutmod.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.pow
import com.aegissoft.qcybutmod.R

enum class AppShading(val id: String, val titleRes: Int) {
    AUTO("auto", R.string.shading_auto),
    LIGHT("light", R.string.shading_light),
    DARK("dark", R.string.shading_dark),
    BLACK("black", R.string.shading_black);

    fun isDark(systemDark: Boolean): Boolean = when (this) {
        AUTO -> systemDark
        LIGHT -> false
        DARK, BLACK -> true
    }

    companion object {
        fun fromId(id: String?): AppShading = entries.firstOrNull { it.id == id } ?: AUTO
    }
}

enum class AppThemeColor(
    val id: String,
    val titleRes: Int,
    private val darkAccent: Color,
    private val lightAccent: Color
) {
    DYNAMIC("dynamic", R.string.theme_dynamic, Color(0xFFFF7094), Color(0xFF9B2549)),
    NEUTRAL("neutral", R.string.theme_neutral, Color.White, Color.Black),
    CRIMSON("crimson", R.string.theme_crimson, Color(0xFFFF1744), Color(0xFFAE1138)),
    CYAN("cyan", R.string.theme_cyan, Color(0xFF00E5FF), Color(0xFF006681)),
    VIOLET("violet", R.string.theme_violet, Color(0xFFB388FF), Color(0xFF6540A5)),
    EMERALD("emerald", R.string.theme_emerald, Color(0xFF00E676), Color(0xFF006A43)),
    AMBER("amber", R.string.theme_amber, Color(0xFFFFAB00), Color(0xFF815500)),
    COBALT("cobalt", R.string.theme_cobalt, Color(0xFF478CFF), Color(0xFF1550B8));

    internal fun accent(dark: Boolean): Color = if (dark) darkAccent else lightAccent

    companion object {
        fun fromId(id: String?): AppThemeColor = entries.firstOrNull { it.id == id } ?: DYNAMIC
    }
}

internal data class AppSurfaces(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val text: Color,
    val secondaryText: Color,
    val mutedText: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val charging: Color
)

private val LightSurfaces = AppSurfaces(
    background = Color(0xFFF7F8FC),
    surface = Color.White,
    surfaceVariant = Color(0xFFEAEFF6),
    border = Color(0xFFC6CEDB),
    text = Color.Black,
    secondaryText = Color(0xFF414D60),
    mutedText = Color(0xFF526073),
    success = Color(0xFF006C42),
    warning = Color(0xFF805000),
    danger = Color(0xFFBA1A35),
    charging = Color(0xFF755700)
)

private val DarkSurfaces = AppSurfaces(
    background = Color(0xFF06070A),
    surface = Color(0xFF0E1017),
    surfaceVariant = Color(0xFF151924),
    border = Color(0xFF232836),
    text = Color.White,
    secondaryText = Color(0xFF9AA5B8),
    mutedText = Color(0xFF8490A4),
    success = Color(0xFF00E676),
    warning = Color(0xFFFFAB00),
    danger = Color(0xFFFF5252),
    charging = Color(0xFFFFD740)
)

private val BlackSurfaces = DarkSurfaces.copy(
    background = Color.Black,
    surface = Color(0xFF06070A),
    surfaceVariant = Color(0xFF0B0D12),
    border = Color(0xFF1A1C21)
)

internal fun appSurfaces(shading: AppShading, dark: Boolean): AppSurfaces = when {
    shading == AppShading.BLACK -> BlackSurfaces
    dark -> DarkSurfaces
    else -> LightSurfaces
}

internal fun AppSurfaces.withGrayscaleSurfaces(): AppSurfaces = copy(
    background = background.grayscale(),
    surface = surface.grayscale(),
    surfaceVariant = surfaceVariant.grayscale(),
    border = border.grayscale(),
    secondaryText = secondaryText.grayscale(),
    mutedText = mutedText.grayscale()
)

private fun Color.grayscale(): Color {
    val light = luminance()
    val gray = if (light <= 0.0031308f) {
        12.92f * light
    } else {
        1.055f * light.pow(1f / 2.4f) - 0.055f
    }.coerceIn(0f, 1f)
    return Color(gray, gray, gray, alpha)
}

internal data class AppColors(
    val surfaces: AppSurfaces,
    val dark: Boolean,
    val materialYou: Color,
    val primary: Color
) {
    val onPrimary: Color get() = contrastingText(primary)
    val onDanger: Color get() = contrastingText(surfaces.danger)

    fun accentFor(color: AppThemeColor): Color =
        if (color == AppThemeColor.DYNAMIC) materialYou else color.accent(dark)
}

internal fun contrastingText(color: Color): Color =
    if (color.luminance() >= 0.179f) Color.Black else Color.White

internal val LocalAppColors = staticCompositionLocalOf<AppColors> {
    error("QcyTheme must provide app colors")
}
