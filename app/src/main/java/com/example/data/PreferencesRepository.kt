package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userPrefsDataStore by preferencesDataStore(name = "quran_shikhi_prefs")

data class UserPrefs(
  val lastSurahNumber: Int = 1,
  val lastAyahNumber: Int = 1,
  val arabicFontScale: Float = 1.0f,
  val showMistakeTips: Boolean = true,
  val showWordByWord: Boolean = false,
  val isDarkMode: Boolean = false,
  val useSystemTheme: Boolean = true,
)

class PreferencesRepository(private val context: Context) {
  private object Keys {
    val LAST_SURAH = intPreferencesKey("last_surah")
    val LAST_AYAH = intPreferencesKey("last_ayah")
    val ARABIC_FONT_SCALE = floatPreferencesKey("arabic_font_scale")
    val SHOW_MISTAKE_TIPS = booleanPreferencesKey("show_mistake_tips")
    val SHOW_WORD_BY_WORD = booleanPreferencesKey("show_word_by_word")
    val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    val USE_SYSTEM_THEME = booleanPreferencesKey("use_system_theme")
  }

  val userPrefs: Flow<UserPrefs> = context.userPrefsDataStore.data.map { prefs ->
    UserPrefs(
      lastSurahNumber = prefs[Keys.LAST_SURAH] ?: 1,
      lastAyahNumber = prefs[Keys.LAST_AYAH] ?: 1,
      arabicFontScale = prefs[Keys.ARABIC_FONT_SCALE] ?: 1.0f,
      showMistakeTips = prefs[Keys.SHOW_MISTAKE_TIPS] ?: true,
      showWordByWord = prefs[Keys.SHOW_WORD_BY_WORD] ?: false,
      isDarkMode = prefs[Keys.IS_DARK_MODE] ?: false,
      useSystemTheme = prefs[Keys.USE_SYSTEM_THEME] ?: true,
    )
  }

  suspend fun saveLastRead(surahNumber: Int, ayahNumber: Int) {
    context.userPrefsDataStore.edit {
      it[Keys.LAST_SURAH] = surahNumber
      it[Keys.LAST_AYAH] = ayahNumber
    }
  }

  suspend fun setArabicFontScale(scale: Float) {
    context.userPrefsDataStore.edit { it[Keys.ARABIC_FONT_SCALE] = scale.coerceIn(0.8f, 1.6f) }
  }

  suspend fun setShowMistakeTips(show: Boolean) {
    context.userPrefsDataStore.edit { it[Keys.SHOW_MISTAKE_TIPS] = show }
  }

  suspend fun setShowWordByWord(show: Boolean) {
    context.userPrefsDataStore.edit { it[Keys.SHOW_WORD_BY_WORD] = show }
  }

  suspend fun setThemeMode(useSystem: Boolean, darkMode: Boolean) {
    context.userPrefsDataStore.edit {
      it[Keys.USE_SYSTEM_THEME] = useSystem
      it[Keys.IS_DARK_MODE] = darkMode
    }
  }
}
