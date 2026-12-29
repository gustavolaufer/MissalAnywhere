package com.bestdatatable.missalanywhere.data

/**
 * A selectable reading language. [feedCode] is the Evangelizo `lang` query parameter and
 * determines the actual Bible/lectionary text. [uiLocaleTag] is a BCP-47 tag used to pick
 * the app's own interface translation (`values-<tag>/strings.xml`) and can be more specific
 * than [feedCode] -- e.g. Evangelizo has only one Portuguese text, but the app's own chrome
 * can still read naturally in either Brazilian or European Portuguese.
 */
enum class AppLanguage(
    val feedCode: String,
    val uiLocaleTag: String,
    val displayName: String,
    val isRtl: Boolean = false
) {
    ENGLISH("AM", "en", "English"),
    PORTUGUESE_BR("PT", "pt-BR", "Português (Brasil)"),
    PORTUGUESE_PT("PT", "pt-PT", "Português (Portugal)"),
    SPANISH("SP", "es", "Español"),
    FRENCH("FR", "fr", "Français"),
    ITALIAN("IT", "it", "Italiano"),
    GERMAN("DE", "de", "Deutsch"),
    POLISH("PL", "pl", "Polski"),
    DUTCH("NL", "nl", "Nederlands"),
    GREEK("GR", "el", "Ελληνικά"),
    ARABIC("AR", "ar", "العربية", isRtl = true),
    MALAGASY("MG", "mg", "Malagasy");

    companion object {
        val DEFAULT = ENGLISH

        fun fromStorageName(name: String?): AppLanguage =
            entries.find { it.name == name } ?: DEFAULT
    }
}
