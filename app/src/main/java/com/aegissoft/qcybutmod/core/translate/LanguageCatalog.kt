package com.aegissoft.qcybutmod.core.translate

import android.content.Context
import java.util.Locale
import com.google.mlkit.nl.translate.TranslateLanguage

data class SupportedLanguage(
    val code: String,          // BCP-47 / ML Kit code
    val nativeName: String,    // Native language display name
    val flag: String           // Country flag representation or symbol
) {
    val displayName: String
        get() = Locale.forLanguageTag(code).getDisplayLanguage(Locale.ENGLISH)
}

object LanguageCatalog {
    private const val PREFS_NAME = "qcy_translate_prefs"
    private const val KEY_FAVORITES = "favorite_languages"

    val ALL_LANGUAGES: List<SupportedLanguage> = listOf(
        SupportedLanguage(TranslateLanguage.TURKISH, "Türkçe", "🇹🇷"),
        SupportedLanguage(TranslateLanguage.ENGLISH, "English", "🇬🇧"),
        SupportedLanguage(TranslateLanguage.GERMAN, "Deutsch", "🇩🇪"),
        SupportedLanguage(TranslateLanguage.FRENCH, "Français", "🇫🇷"),
        SupportedLanguage(TranslateLanguage.SPANISH, "Español", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.ITALIAN, "Italiano", "🇮🇹"),
        SupportedLanguage(TranslateLanguage.RUSSIAN, "Русский", "🇷🇺"),
        SupportedLanguage(TranslateLanguage.ARABIC, "العربية", "🇸🇦"),
        SupportedLanguage(TranslateLanguage.JAPANESE, "日本語", "🇯🇵"),
        SupportedLanguage(TranslateLanguage.KOREAN, "한국어", "🇰🇷"),
        SupportedLanguage(TranslateLanguage.CHINESE, "中文", "🇨🇳"),
        SupportedLanguage(TranslateLanguage.PORTUGUESE, "Português", "🇵🇹"),
        SupportedLanguage(TranslateLanguage.DUTCH, "Nederlands", "🇳🇱"),
        SupportedLanguage(TranslateLanguage.POLISH, "Polski", "🇵🇱"),
        SupportedLanguage(TranslateLanguage.UKRAINIAN, "Українська", "🇺🇦"),
        SupportedLanguage(TranslateLanguage.GREEK, "Ελληνικά", "🇬🇷"),
        SupportedLanguage(TranslateLanguage.SWEDISH, "Svenska", "🇸🇪"),
        SupportedLanguage(TranslateLanguage.NORWEGIAN, "Norsk", "🇳🇴"),
        SupportedLanguage(TranslateLanguage.DANISH, "Dansk", "🇩🇰"),
        SupportedLanguage(TranslateLanguage.FINNISH, "Suomi", "🇫🇮"),
        SupportedLanguage(TranslateLanguage.CZECH, "Čeština", "🇨🇿"),
        SupportedLanguage(TranslateLanguage.HUNGARIAN, "Magyar", "🇭🇺"),
        SupportedLanguage(TranslateLanguage.ROMANIAN, "Română", "🇷🇴"),
        SupportedLanguage(TranslateLanguage.BULGARIAN, "Български", "🇧🇬"),
        SupportedLanguage(TranslateLanguage.CROATIAN, "Hrvatski", "🇭🇷"),
        SupportedLanguage(TranslateLanguage.SLOVAK, "Slovenčina", "🇸🇰"),
        SupportedLanguage(TranslateLanguage.SLOVENIAN, "Slovenščina", "🇸🇮"),
        SupportedLanguage(TranslateLanguage.HINDI, "हिन्दी", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.INDONESIAN, "Bahasa Indonesia", "🇮🇩"),
        SupportedLanguage(TranslateLanguage.MALAY, "Bahasa Melayu", "🇲🇾"),
        SupportedLanguage(TranslateLanguage.THAI, "ไทย", "🇹🇭"),
        SupportedLanguage(TranslateLanguage.VIETNAMESE, "Tiếng Việt", "🇻🇳"),
        SupportedLanguage(TranslateLanguage.HEBREW, "עברית", "🇮🇱"),
        SupportedLanguage(TranslateLanguage.PERSIAN, "فارسی", "🇮🇷"),
        SupportedLanguage(TranslateLanguage.URDU, "اردو", "🇵🇰"),
        SupportedLanguage(TranslateLanguage.BENGALI, "বাংলা", "🇧🇩"),
        SupportedLanguage(TranslateLanguage.CATALAN, "Català", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.ALBANIAN, "Shqip", "🇦🇱"),
        SupportedLanguage(TranslateLanguage.ESTONIAN, "Eesti", "🇪🇪"),
        SupportedLanguage(TranslateLanguage.LATVIAN, "Latviešu", "🇱🇻"),
        SupportedLanguage(TranslateLanguage.LITHUANIAN, "Lietuvių", "🇱🇹"),
        SupportedLanguage(TranslateLanguage.MACEDONIAN, "Македонски", "🇲🇰"),
        SupportedLanguage(TranslateLanguage.BELARUSIAN, "Беларуская", "🇧🇾"),
        SupportedLanguage(TranslateLanguage.GEORGIAN, "ქართული", "🇬🇪"),
        SupportedLanguage(TranslateLanguage.IRISH, "Gaeilge", "🇮🇪"),
        SupportedLanguage(TranslateLanguage.ICELANDIC, "Íslenska", "🇮🇸"),
        SupportedLanguage(TranslateLanguage.AFRIKAANS, "Afrikaans", "🇿🇦"),
        SupportedLanguage(TranslateLanguage.SWAHILI, "Kiswahili", "🇰🇪"),
        SupportedLanguage(TranslateLanguage.TAGALOG, "Tagalog", "🇵🇭"),
        SupportedLanguage(TranslateLanguage.WELSH, "Cymraeg", "🏴󠁧󠁢󠁷󠁬󠁳󠁿"),
        SupportedLanguage(TranslateLanguage.GALICIAN, "Galego", "🇪🇸"),
        SupportedLanguage(TranslateLanguage.GUJARATI, "ગુજરાતી", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.KANNADA, "ಕನ್ನಡ", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.MARATHI, "मराठी", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.TAMIL, "தமிழ்", "🇮🇳"),
        SupportedLanguage(TranslateLanguage.TELUGU, "తెలుగు", "🇮🇳"),
        // Official ML Kit list (developers.google.com/ml-kit/language/translation/
        // translation-language-support) has 59 languages — these two completed it
        SupportedLanguage(TranslateLanguage.HAITIAN_CREOLE, "Kreyòl ayisyen", "🇭🇹"),
        SupportedLanguage(TranslateLanguage.MALTESE, "Malti", "🇲🇹"),
        SupportedLanguage(TranslateLanguage.ESPERANTO, "Esperanto", "🌐")
    )

    val DEFAULT_SOURCE: SupportedLanguage = ALL_LANGUAGES.first { it.code == TranslateLanguage.TURKISH }
    val DEFAULT_TARGET: SupportedLanguage = ALL_LANGUAGES.first { it.code == TranslateLanguage.ENGLISH }

    fun findByCode(code: String): SupportedLanguage {
        return ALL_LANGUAGES.find { it.code.equals(code, ignoreCase = true) } ?: DEFAULT_TARGET
    }

    fun getFavoriteLanguages(context: Context): List<SupportedLanguage> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getStringSet(KEY_FAVORITES, null)
        if (saved == null || saved.isEmpty()) {
            val defaults = listOf(
                TranslateLanguage.TURKISH,
                TranslateLanguage.ENGLISH,
                TranslateLanguage.GERMAN,
                TranslateLanguage.RUSSIAN,
                TranslateLanguage.ARABIC,
                TranslateLanguage.FRENCH,
                TranslateLanguage.SPANISH,
                TranslateLanguage.JAPANESE
            )
            return ALL_LANGUAGES.filter { defaults.contains(it.code) }
        }
        return ALL_LANGUAGES.filter { saved.contains(it.code) }
    }

    fun toggleFavorite(context: Context, code: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val current = prefs.getStringSet(KEY_FAVORITES, null)?.toMutableSet()
            ?: mutableSetOf(
                TranslateLanguage.TURKISH,
                TranslateLanguage.ENGLISH,
                TranslateLanguage.GERMAN,
                TranslateLanguage.RUSSIAN,
                TranslateLanguage.ARABIC,
                TranslateLanguage.FRENCH,
                TranslateLanguage.SPANISH,
                TranslateLanguage.JAPANESE
            )
        if (current.contains(code)) {
            if (current.size > 1) current.remove(code)
        } else {
            current.add(code)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, current).apply()
    }
}
