package com.example.studyhub.util

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import java.util.Locale

object AppLanguage {

    data class Option(val code: String, val name: String)

    const val DEFAULT_CODE = "en"

    val options = listOf(
        Option("en", "English"),
        Option("af", "Afrikaans"),
        Option("zu", "isiZulu"),
        Option("es", "Español"),
        Option("fr", "Français"),
        Option("tn", "Setswana")
    )

    val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun currentCode(): String {
        val language = AppCompatDelegate.getApplicationLocales()[0]?.language
            ?: Locale.getDefault().language
        return options.firstOrNull { it.code == language }?.code ?: DEFAULT_CODE
    }

    fun displayName(code: String): String =
        options.firstOrNull { it.code == code }?.name ?: options.first().name

    fun apply(code: String) {
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(code))
    }
}
