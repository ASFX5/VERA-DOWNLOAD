package com.media.downloader.i18n

import android.content.Context
import androidx.compose.runtime.compositionLocalOf
import org.json.JSONObject
import java.util.Locale

data class AppLanguage(val code: String, val label: String)

object I18n {
    const val SYSTEM = "system"
    const val DEFAULT = "en"

    /** Idiomas mais usados em apps, com nomes nativos. */
    val LANGUAGES = listOf(
        AppLanguage("system", "Sistema / System"),
        AppLanguage("pt-BR", "Português (Brasil)"),
        AppLanguage("en", "English"),
        AppLanguage("es", "Español"),
        AppLanguage("fr", "Français"),
        AppLanguage("de", "Deutsch"),
        AppLanguage("it", "Italiano"),
        AppLanguage("ru", "Русский"),
        AppLanguage("ar", "العربية"),
        AppLanguage("hi", "हिन्दी"),
        AppLanguage("id", "Bahasa Indonesia"),
        AppLanguage("ja", "日本語"),
        AppLanguage("ko", "한국어"),
        AppLanguage("zh-CN", "简体中文"),
        AppLanguage("zh-TW", "繁體中文"),
        AppLanguage("tr", "Türkçe"),
        AppLanguage("vi", "Tiếng Việt"),
        AppLanguage("th", "ไทย"),
        AppLanguage("pl", "Polski"),
        AppLanguage("nl", "Nederlands"),
        AppLanguage("bn", "বাংলা"),
        AppLanguage("ur", "اردو"),
        AppLanguage("fa", "فارسی"),
        AppLanguage("ms", "Bahasa Melayu"),
        AppLanguage("fil", "Filipino"),
        AppLanguage("uk", "Українська"),
        AppLanguage("ro", "Română"),
        AppLanguage("el", "Ελληνικά"),
        AppLanguage("cs", "Čeština"),
        AppLanguage("sv", "Svenska"),
        AppLanguage("he", "עברית")
    )

    @Volatile
    private var appContext: Context? = null

    private val dictionaries = java.util.concurrent.ConcurrentHashMap<String, Map<String, String>>()

    private val rtlLanguages = setOf("ar", "he", "fa", "ur")
    private val batchDoneRegex = Regex("^(\\d+) adicionados à fila, (\\d+) falharam$")
    private val dynamicIntPatterns = listOf(
        Triple(Regex("^(\\d+) downloads$"), "__downloads", "%d downloads"),
        Triple(Regex("^(\\d+) downloads adicionados$"), "__added", "%d downloads adicionados"),
        Triple(Regex("^(\\d+) tentativas adicionadas à fila$"), "__attempts", "%d tentativas adicionadas à fila")
    )
    private val dynamicStringPatterns = listOf(
        Triple(Regex("^Vídeo (.+)$"), "__video", "Vídeo %s"),
        Triple(Regex("^Abrir no (.+)$"), "__open_in", "Abrir no %s"),
        Triple(Regex("^via (.+)$"), "__via", "via %s"),
        Triple(Regex("^Versão (.+)$"), "__version", "Versão %s"),
        Triple(Regex("^V(.+) \\(debug\\)$"), "__debug_version", "V%s (debug)"),
        Triple(Regex("^Este vídeo não tem (.+)$"), "__no_media", "Este vídeo não tem %s"),
        Triple(Regex("^Atualização (.+)$"), "__update_title", "Atualização %s"),
        Triple(
            Regex("^Você já está na versão mais recente \\((.+)\\)\\.$"),
            "__latest",
            "Você já está na versão mais recente (%s)."
        )
    )
    private val inlineMarkers = listOf("sem marca d'água", "com áudio", "somente áudio")

    fun load(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext ?: context
        }
    }

    private fun dictionaryFor(lang: String): Map<String, String>? {
        dictionaries[lang]?.let { return it }
        if (lang == SYSTEM) return null
        val ctx = appContext ?: return null
        val loaded = loadDictionary(ctx, lang)
        if (loaded != null) {
            dictionaries.putIfAbsent(lang, loaded)
            return dictionaries[lang]
        }
        return null
    }

    private fun loadDictionary(context: Context, lang: String): Map<String, String>? {
        val json = runCatching {
            context.assets.open("i18n/$lang.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
        }.getOrNull() ?: return null
        val obj = runCatching { JSONObject(json) }.getOrNull() ?: return null
        val values = HashMap<String, String>(obj.length())
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            values[key] = obj.optString(key)
        }
        return values
    }

    fun resolve(setting: String): String {
        if (setting != SYSTEM) {
            return if (setting == "pt") "pt-BR" else setting
        }
        val locale = Locale.getDefault()
        val language = locale.language.lowercase(Locale.ROOT)
        val country = locale.country.uppercase(Locale.ROOT)
        return when {
            language == "pt" -> "pt-BR"
            language == "zh" -> if (country == "TW" || country == "HK") "zh-TW" else "zh-CN"
            language == "he" -> "he"
            language == "in" -> "id"
            language == "iw" -> "he"
            LANGUAGES.any { it.code == language } -> language
            else -> DEFAULT
        }
    }

    fun isRtl(code: String): Boolean = code in rtlLanguages

    fun languageLabel(code: String): String =
        LANGUAGES.firstOrNull { it.code == code }?.label ?: code

    fun translate(lang: String, text: String): String {
        if (text.isBlank()) return text
        val dictionary = dictionaryFor(lang) ?: return text
        return translateWithDictionary(dictionary, text)
    }

    internal fun translateWithDictionary(dictionary: Map<String, String>, text: String): String {
        if (text.isBlank()) return text
        dictionary[text]?.let { return it }

        batchDoneRegex.find(text)?.let { match ->
            val ok = match.groupValues[1].toIntOrNull()
            val fail = match.groupValues[2].toIntOrNull()
            if (ok != null && fail != null) {
                val template = dictionary["__batch_done"] ?: "%d adicionados à fila, %d falharam"
                return runCatching { String.format(template, ok, fail) }.getOrDefault(text)
            }
        }

        for ((regex, key, fallback) in dynamicIntPatterns) {
            val match = regex.find(text)
            if (match != null) {
                val count = match.groupValues[1].toIntOrNull() ?: continue
                val template = dictionary[key] ?: fallback
                return runCatching { String.format(template, count) }.getOrDefault(text)
            }
        }

        for ((regex, key, fallback) in dynamicStringPatterns) {
            val match = regex.find(text)
            if (match != null) {
                val template = dictionary[key] ?: fallback
                return runCatching { String.format(template, match.groupValues[1]) }
                    .getOrDefault(text)
            }
        }

        if (text.contains(" • ")) {
            return text.split(" • ").joinToString(" • ") { part ->
                dictionary[part] ?: part
            }
        }

        var result = text
        inlineMarkers.forEach { marker ->
            dictionary[marker]?.let { translated ->
                result = result.replace(marker, translated)
            }
        }
        return result
    }

    fun t(context: Context, text: String): String {
        load(context)
        val setting = context
            .getSharedPreferences("media_link_settings", Context.MODE_PRIVATE)
            .getString("language", SYSTEM) ?: SYSTEM
        return translate(resolve(setting), text)
    }

    fun t(lang: String, text: String): String = translate(lang, text)
}

val LocalLang = compositionLocalOf { "pt-BR" }
