package com.northfield.clausecraft.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.northfield.clausecraft.domain.IndustryPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.clauseCraftDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "clausecraft_prefs",
)

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColorEnabled: Boolean = false,
    val selectedPreset: IndustryPreset = IndustryPreset.UGC_CREATOR,
    val appLanguageTag: String = "",
    val debugProPreview: Boolean = false,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val SELECTED_PRESET = stringPreferencesKey("selected_preset")
        val APP_LANGUAGE = stringPreferencesKey("app_language_tag")
        val DEBUG_PRO_PREVIEW = booleanPreferencesKey("debug_pro_preview")
    }

    val preferencesFlow: Flow<UserPreferences> = context.clauseCraftDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = runCatching {
                ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name)
            }.getOrDefault(ThemeMode.SYSTEM),
            dynamicColorEnabled = prefs[Keys.DYNAMIC_COLOR] ?: false,
            selectedPreset = runCatching {
                IndustryPreset.valueOf(prefs[Keys.SELECTED_PRESET] ?: IndustryPreset.UGC_CREATOR.name)
            }.getOrDefault(IndustryPreset.UGC_CREATOR),
            appLanguageTag = prefs[Keys.APP_LANGUAGE] ?: "",
            debugProPreview = prefs[Keys.DEBUG_PRO_PREVIEW] ?: false,
        )
    }

    suspend fun getSnapshot(): UserPreferences = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        withContext(Dispatchers.IO) {
            context.clauseCraftDataStore.edit { it[Keys.THEME_MODE] = mode.name }
        }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.clauseCraftDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setSelectedPreset(preset: IndustryPreset) {
        withContext(Dispatchers.IO) {
            context.clauseCraftDataStore.edit { it[Keys.SELECTED_PRESET] = preset.name }
        }
    }

    suspend fun setAppLanguageTag(tag: String) {
        withContext(Dispatchers.IO) {
            context.clauseCraftDataStore.edit { it[Keys.APP_LANGUAGE] = tag }
        }
    }

    suspend fun setDebugProPreview(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            context.clauseCraftDataStore.edit { it[Keys.DEBUG_PRO_PREVIEW] = enabled }
        }
    }
}
