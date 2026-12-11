package edu.ucam.mangateka.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import dagger.hilt.android.qualifiers.ApplicationContext
import edu.ucam.mangateka.data.model.AppSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext context: Context
) {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
    private val systemDarkTheme = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == null || key == KEY_NOTIFICATIONS || key == KEY_DARK_THEME) {
            _settings.value = readSettings()
        }
    }

    init {
        preferences.registerOnSharedPreferenceChangeListener(listener)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_NOTIFICATIONS, enabled).apply()
    }

    fun setDarkThemeEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
    }

    private fun readSettings() = AppSettings(
        notificationsEnabled = preferences.getBoolean(KEY_NOTIFICATIONS, false),
        darkThemeEnabled = preferences.getBoolean(KEY_DARK_THEME, systemDarkTheme)
    )

    private companion object {
        const val PREFERENCES_NAME = "mangateka_settings"
        const val KEY_NOTIFICATIONS = "notifications_enabled"
        const val KEY_DARK_THEME = "dark_theme_enabled"
    }
}
