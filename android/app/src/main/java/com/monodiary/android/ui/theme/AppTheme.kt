package com.monodiary.android.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.monodiary.android.data.StoredSettings

enum class AppearanceMode(val rawValue: String, val title: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色"),
    DARK("dark", "深色");

    companion object {
        fun from(value: String) = entries.firstOrNull { it.rawValue == value } ?: SYSTEM
    }
}

enum class AccentOption(val rawValue: String, val title: String, val value: Long) {
    CINNABAR("cinnabar", "朱砂", 0xFFC2472E),
    INDIGO("indigo", "黛蓝", 0xFF3B4A6B),
    PINE("pine", "松绿", 0xFF3D6B54);

    val color: Color get() = Color(value)

    companion object {
        fun from(value: String) = entries.firstOrNull { it.rawValue == value } ?: CINNABAR
    }
}

@Immutable
data class ThemeColors(
    val background: Color,
    val surface: Color,
    val surfaceSecondary: Color,
    val text: Color,
    val secondaryText: Color,
    val tertiaryText: Color,
    val separator: Color,
    val accent: Color
)

data class AppThemeState(
    val appearance: AppearanceMode,
    val isMonochrome: Boolean,
    val accent: AccentOption,
    val isDark: Boolean
)

fun StoredSettings.toThemeState(systemDark: Boolean): AppThemeState {
    val mode = AppearanceMode.from(appearance)
    val isDark = when (mode) {
        AppearanceMode.SYSTEM -> systemDark
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }
    return AppThemeState(
        appearance = mode,
        isMonochrome = isMonochrome,
        accent = AccentOption.from(accent),
        isDark = isDark
    )
}

@Composable
fun themeColors(state: AppThemeState): ThemeColors {
    val dark = state.isDark
    return if (state.isMonochrome) {
        ThemeColors(
            background = Color(if (dark) 0xFF0A0A0A else 0xFFFFFFFF),
            surface = Color(if (dark) 0xFF161616 else 0xFFF2F2F2),
            surfaceSecondary = Color(if (dark) 0xFF1E1E1E else 0xFFE9E9E9),
            text = Color(if (dark) 0xFFF5F5F5 else 0xFF111111),
            secondaryText = Color(if (dark) 0xFF8E8E8E else 0xFF757575),
            tertiaryText = Color(if (dark) 0xFF5A5A5A else 0xFFA8A8A8),
            separator = Color(if (dark) 0xFF2A2A2A else 0xFFE5E5E5),
            accent = Color(if (dark) 0xFFFFFFFF else 0xFF111111)
        )
    } else {
        ThemeColors(
            background = Color(if (dark) 0xFF121110 else 0xFFFAF8F4),
            surface = Color(if (dark) 0xFF1C1B19 else 0xFFFFFFFF),
            surfaceSecondary = Color(if (dark) 0xFF262422 else 0xFFF3F0EA),
            text = Color(if (dark) 0xFFF0EDE6 else 0xFF1B1917),
            secondaryText = Color(if (dark) 0xFF9B968C else 0xFF6E6A63),
            tertiaryText = Color(if (dark) 0xFF66615A else 0xFFA8A39A),
            separator = Color(if (dark) 0xFF2E2B28 else 0xFFEAE6DE),
            accent = state.accent.color
        )
    }
}
