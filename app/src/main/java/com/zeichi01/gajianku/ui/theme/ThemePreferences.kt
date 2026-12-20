package com.zeichi01.gajianku.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemePreferences(
    context: Context,
    preferencesName: String = DEFAULT_PREFERENCES_NAME
) {
    private val preferences = context.applicationContext.getSharedPreferences(
        preferencesName,
        Context.MODE_PRIVATE
    )
    private val mutableThemeMode = MutableStateFlow(
        AppThemeMode.fromStorage(preferences.getString(KEY_THEME_MODE, null))
    )

    val themeMode: StateFlow<AppThemeMode> = mutableThemeMode.asStateFlow()

    fun setThemeMode(mode: AppThemeMode) {
        preferences.edit().putString(KEY_THEME_MODE, mode.name).apply()
        mutableThemeMode.value = mode
    }

    companion object {
        private const val DEFAULT_PREFERENCES_NAME = "gajianku_preferences"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}
