package com.example.bibleanywhere.data.settings

import android.content.Context

/** Persists the user's chosen reading text size across launches. */
class FontSizePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): FontSizeLevel {
        val name = prefs.getString(KEY_LEVEL, null) ?: return FontSizeLevel.MEDIUM
        return runCatching { FontSizeLevel.valueOf(name) }.getOrDefault(FontSizeLevel.MEDIUM)
    }

    fun save(level: FontSizeLevel) {
        prefs.edit().putString(KEY_LEVEL, level.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "bible_anywhere_prefs"
        const val KEY_LEVEL = "font_size_level"
    }
}
