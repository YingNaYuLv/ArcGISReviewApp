package com.yingnayulv.arcgisreview.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.yingnayulv.arcgisreview.model.AppSettings
import com.yingnayulv.arcgisreview.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val DAILY_NEW_QUOTA = intPreferencesKey("daily_new_quota")
        val AUTO_REMOVE_WRONG_THRESHOLD = intPreferencesKey("auto_remove_wrong_threshold")
        val INSTANT_JUDGE_SINGLE = booleanPreferencesKey("instant_judge_single")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        AppSettings(
            dailyNewQuota = (prefs[Keys.DAILY_NEW_QUOTA] ?: 15).coerceIn(5, 59),
            autoRemoveWrongThreshold = (prefs[Keys.AUTO_REMOVE_WRONG_THRESHOLD] ?: 2).coerceIn(1, 3),
            instantJudgeSingle = prefs[Keys.INSTANT_JUDGE_SINGLE] ?: true,
            themeMode = themeMode
        )
    }

    suspend fun setDailyNewQuota(quota: Int) {
        context.dataStore.edit { it[Keys.DAILY_NEW_QUOTA] = quota.coerceIn(5, 59) }
    }

    suspend fun setAutoRemoveWrongThreshold(threshold: Int) {
        context.dataStore.edit { it[Keys.AUTO_REMOVE_WRONG_THRESHOLD] = threshold.coerceIn(1, 3) }
    }

    suspend fun setInstantJudgeSingle(enabled: Boolean) {
        context.dataStore.edit { it[Keys.INSTANT_JUDGE_SINGLE] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }
}
