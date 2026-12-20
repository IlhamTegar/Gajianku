package com.zeichi01.gajianku.ui.theme

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ThemePreferencesTest {

    @Test
    fun selectedThemeSurvivesCreatingANewPreferencesInstance() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val preferencesName = "theme-preferences-test"
        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()

        val preferences = ThemePreferences(context, preferencesName)
        assertEquals(AppThemeMode.DEVICE, preferences.themeMode.value)

        preferences.setThemeMode(AppThemeMode.P3R)

        val restoredPreferences = ThemePreferences(context, preferencesName)
        assertEquals(AppThemeMode.P3R, restoredPreferences.themeMode.value)

        context.getSharedPreferences(preferencesName, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }
}
