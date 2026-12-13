package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

interface PreferencesDataSource {
  val themeMode: Flow<ThemeMode>
  val language: Flow<AppLanguage>

  suspend fun setThemeMode(mode: ThemeMode)

  suspend fun setLanguage(language: AppLanguage)
}

class UserPreferencesRepository(private val context: Context) : PreferencesDataSource {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("app_language")
  }

  override val themeMode: Flow<ThemeMode> =
    context.dataStore.data.map { prefs -> ThemeMode.fromKey(prefs[Keys.THEME_MODE] ?: "system") }

  override val language: Flow<AppLanguage> =
    context.dataStore.data.map { prefs -> AppLanguage.fromCode(prefs[Keys.LANGUAGE] ?: "en") }

  override suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode.key }
  }

  override suspend fun setLanguage(language: AppLanguage) {
    context.dataStore.edit { prefs -> prefs[Keys.LANGUAGE] = language.code }
  }
}
