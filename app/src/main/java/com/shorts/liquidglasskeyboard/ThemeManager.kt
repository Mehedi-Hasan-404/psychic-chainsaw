package com.shorts.liquidglasskeyboard

import android.content.Context
import android.content.res.Configuration

enum class KeyboardTheme(val label: String) {
    LIQUID_GLASS("Liquid Glass"),
    TYPEWRITER("Typewriter"),
    CLASSIC("Classic")
}

enum class AppearanceMode(val label: String) {
    LIGHT("Light"), DARK("Dark"), SYSTEM("System")
}

data class ThemeColors(
    val background: Int,
    val keyFill: Int,
    val keyStroke: Int,
    val keyPressed: Int,
    val text: Int,
    val accent: Int
)

object ThemeManager {
    private const val PREFS = "liquid_glass_prefs"
    private const val KEY_THEME = "theme"
    private const val KEY_MODE = "mode"

    fun getTheme(context: Context): KeyboardTheme {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_THEME, KeyboardTheme.LIQUID_GLASS.name)
        return runCatching { KeyboardTheme.valueOf(name!!) }.getOrDefault(KeyboardTheme.LIQUID_GLASS)
    }

    fun setTheme(context: Context, theme: KeyboardTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_THEME, theme.name).apply()
    }

    fun getMode(context: Context): AppearanceMode {
        val name = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MODE, AppearanceMode.SYSTEM.name)
        return runCatching { AppearanceMode.valueOf(name!!) }.getOrDefault(AppearanceMode.SYSTEM)
    }

    fun setMode(context: Context, mode: AppearanceMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_MODE, mode.name).apply()
    }

    fun isDark(context: Context): Boolean {
        return when (getMode(context)) {
            AppearanceMode.LIGHT -> false
            AppearanceMode.DARK -> true
            AppearanceMode.SYSTEM -> {
                val uiMode = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
                uiMode == Configuration.UI_MODE_NIGHT_YES
            }
        }
    }

    fun colorsFor(context: Context): ThemeColors {
        val dark = isDark(context)
        return when (getTheme(context)) {
            KeyboardTheme.LIQUID_GLASS -> if (dark)
                ThemeColors(0xCC0D1117.toInt(), 0x33FFFFFF, 0x55FFFFFF, 0x66FFFFFF, 0xFFF5F5F7.toInt(), 0xFF6EC1FF.toInt())
            else
                ThemeColors(0xCCEFF3F8.toInt(), 0x66FFFFFF.toInt(), 0x80FFFFFF.toInt(), 0x99FFFFFF.toInt(), 0xFF1C1C1E.toInt(), 0xFF0A84FF.toInt())
            KeyboardTheme.TYPEWRITER -> if (dark)
                ThemeColors(0xFF1A1714.toInt(), 0xFF2E2A26.toInt(), 0xFF4A443D.toInt(), 0xFF3C3733.toInt(), 0xFFEFE7DA.toInt(), 0xFFC0392B.toInt())
            else
                ThemeColors(0xFFF4EFE4.toInt(), 0xFFFFFCF5.toInt(), 0xFFBDB09A.toInt(), 0xFFE8DCC8.toInt(), 0xFF2B2420.toInt(), 0xFFC0392B.toInt())
            KeyboardTheme.CLASSIC -> if (dark)
                ThemeColors(0xFF121212.toInt(), 0xFF2A2A2A.toInt(), 0xFF3A3A3A.toInt(), 0xFF444444.toInt(), 0xFFFFFFFF.toInt(), 0xFF4CAF50.toInt())
            else
                ThemeColors(0xFFECECEC.toInt(), 0xFFFFFFFF.toInt(), 0xFFD0D0D0.toInt(), 0xFFDDDDDD.toInt(), 0xFF000000.toInt(), 0xFF2196F3.toInt())
        }
    }
}
