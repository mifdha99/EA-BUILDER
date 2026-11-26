package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "jarvis_settings")

data class AppSettings(
    val language: String = "id", // "id" = Bahasa Indonesia, "en" = English
    val isDarkMode: Boolean = true,
    val selectedAiModel: String = "gemini-3.8-flash",
    val autoAnalyzeCode: Boolean = true,
    val offlineDocsEnabled: Boolean = true,
    val defaultAccountMode: String = "AUTO_DETECT"
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val SELECTED_AI_MODEL = stringPreferencesKey("selected_ai_model")
        val AUTO_ANALYZE_CODE = booleanPreferencesKey("auto_analyze_code")
        val OFFLINE_DOCS_ENABLED = booleanPreferencesKey("offline_docs_enabled")
        val DEFAULT_ACCOUNT_MODE = stringPreferencesKey("default_account_mode")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            language = prefs[Keys.LANGUAGE] ?: "id",
            isDarkMode = prefs[Keys.IS_DARK_MODE] ?: true,
            selectedAiModel = prefs[Keys.SELECTED_AI_MODEL] ?: "gemini-3.8-flash",
            autoAnalyzeCode = prefs[Keys.AUTO_ANALYZE_CODE] ?: true,
            offlineDocsEnabled = prefs[Keys.OFFLINE_DOCS_ENABLED] ?: true,
            defaultAccountMode = prefs[Keys.DEFAULT_ACCOUNT_MODE] ?: "AUTO_DETECT"
        )
    }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun setDarkMode(dark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_MODE] = dark }
    }

    suspend fun setAiModel(model: String) {
        context.dataStore.edit { it[Keys.SELECTED_AI_MODEL] = model }
    }

    suspend fun setAutoAnalyzeCode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_ANALYZE_CODE] = enabled }
    }

    suspend fun setOfflineDocsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_DOCS_ENABLED] = enabled }
    }

    suspend fun setDefaultAccountMode(mode: String) {
        context.dataStore.edit { it[Keys.DEFAULT_ACCOUNT_MODE] = mode }
    }
}
