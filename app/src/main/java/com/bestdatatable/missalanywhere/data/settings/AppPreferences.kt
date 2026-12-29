package com.bestdatatable.missalanywhere.data.settings

import android.content.Context
import com.bestdatatable.missalanywhere.data.AppLanguage

/** Persists the user's chosen reading text size and language across launches. */
class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadFontSize(): FontSizeLevel {
        val name = prefs.getString(KEY_FONT_SIZE_LEVEL, null) ?: return FontSizeLevel.MEDIUM
        return runCatching { FontSizeLevel.valueOf(name) }.getOrDefault(FontSizeLevel.MEDIUM)
    }

    fun saveFontSize(level: FontSizeLevel) {
        prefs.edit().putString(KEY_FONT_SIZE_LEVEL, level.name).apply()
    }

    fun loadLanguage(): AppLanguage = AppLanguage.fromStorageName(prefs.getString(KEY_LANGUAGE, null))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "bible_anywhere_prefs"
        const val KEY_FONT_SIZE_LEVEL = "font_size_level"
        const val KEY_LANGUAGE = "language"
    }
}
