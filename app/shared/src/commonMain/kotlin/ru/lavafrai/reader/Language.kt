package ru.lavafrai.reader

import kotlin.concurrent.Volatile

enum class Language {
    EN, RU;

    fun text(en: String, ru: String): String = when (this) {
        EN -> en
        RU -> ru
    }

    companion object {
        fun fromTag(tag: String): Language =
            if (tag.substringBefore('-').substringBefore('_').equals("ru", ignoreCase = true)) RU else EN
    }
}

/** Set by the platform before the first screen and on Android activity recreation. */
object ReaderLocale {
    @Volatile
    var language: Language = Language.EN
}

/** Resolve when displayed so a retained draft or transfer can survive a locale change. */
fun interface LocalizedText {
    fun resolve(): String
}

fun localized(en: String, ru: String) = LocalizedText { ReaderLocale.language.text(en, ru) }

// The protocol handles conflicts, connection loss and storage errors differently.
interface LocalizedFailure {
    val reason: LocalizedText
}

open class ReaderFailure(override val reason: LocalizedText) :
    IllegalStateException(reason.resolve()), LocalizedFailure

internal class InvalidInput(override val reason: LocalizedText) :
    IllegalArgumentException(reason.resolve()), LocalizedFailure
