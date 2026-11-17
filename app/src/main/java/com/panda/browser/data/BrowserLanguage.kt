package com.panda.browser.data

/**
 * Model representing a supported browser language pack.
 */
data class BrowserLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val isPreinstalled: Boolean = false,
    val downloadSizeMb: Float = 0f
) {
    companion object {
        val SystemDefault = BrowserLanguage(
            code = "SYSTEM",
            displayName = "System default",
            nativeName = "Default",
            isPreinstalled = true
        )
        val English = BrowserLanguage(
            code = "en",
            displayName = "English (United States)",
            nativeName = "English",
            isPreinstalled = true
        )
        val Spanish = BrowserLanguage(
            code = "es",
            displayName = "Spanish",
            nativeName = "Español",
            downloadSizeMb = 12.4f
        )
        val French = BrowserLanguage(
            code = "fr",
            displayName = "French",
            nativeName = "Français",
            downloadSizeMb = 11.8f
        )
        val German = BrowserLanguage(
            code = "de",
            displayName = "German",
            nativeName = "Deutsch",
            downloadSizeMb = 13.1f
        )
        val Hindi = BrowserLanguage(
            code = "hi",
            displayName = "Hindi",
            nativeName = "हिन्दी",
            downloadSizeMb = 14.2f
        )
        val Japanese = BrowserLanguage(
            code = "ja",
            displayName = "Japanese",
            nativeName = "日本語",
            downloadSizeMb = 15.8f
        )
        val Chinese = BrowserLanguage(
            code = "zh",
            displayName = "Chinese (Simplified)",
            nativeName = "简体中文",
            downloadSizeMb = 16.5f
        )
        val Portuguese = BrowserLanguage(
            code = "pt",
            displayName = "Portuguese",
            nativeName = "Português",
            downloadSizeMb = 12.0f
        )
        val Arabic = BrowserLanguage(
            code = "ar",
            displayName = "Arabic",
            nativeName = "العربية",
            downloadSizeMb = 11.5f
        )

        val supportedLanguages = listOf(
            SystemDefault,
            English,
            Spanish,
            French,
            German,
            Hindi,
            Japanese,
            Chinese,
            Portuguese,
            Arabic
        )
    }
}
