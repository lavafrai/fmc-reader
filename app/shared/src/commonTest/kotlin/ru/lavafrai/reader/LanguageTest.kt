package ru.lavafrai.reader

import kotlinx.coroutines.test.runTest
import kotlin.test.*

class LanguageTest {
    @Test
    fun matchesLanguageSubtagsAndFallsBackToEnglish() {
        for (tag in listOf("ru", "ru-RU", "ru-KZ", "RU_ru", "ru-Cyrl-RU")) {
            assertEquals(Language.RU, Language.fromTag(tag), tag)
        }
        for (tag in listOf("en", "en-GB", "fr-FR", "rue", "en-RU", "")) {
            assertEquals(Language.EN, Language.fromTag(tag), tag)
        }
    }

    @Test
    fun localeChangesRelabelRetainedProgressAndErrorsWithoutTouchingTheDraft() = runTest {
        val original = ReaderLocale.language
        val controller = ReaderController(backgroundScope) { throw LinkLost(Messages.sessionEnded) }
        try {
            ReaderLocale.language = Language.EN
            controller.newDraft("Конспект", "東京 · hello")
            controller.connect()
            val state = controller.state.value
            val progress = state.copy(operation = Messages.connecting, operationHint = Messages.openReader)
            assertEquals("The session ended on the watch.", state.error)
            assertEquals("Connecting", progress.busy)
            assertEquals("Open Reader on your watch and keep the library on screen.", progress.busyHint)
            assertEquals("Damaged checkmarks", EditsIssue.DAMAGED.label)

            ReaderLocale.language = Language.RU
            assertEquals("Сеанс завершён на часах.", state.error)
            assertEquals("Подключение", progress.busy)
            assertEquals("Откройте приложение Reader на часах и оставьте библиотеку на экране.", progress.busyHint)
            assertEquals("Отметки повреждены", EditsIssue.DAMAGED.label)
            assertEquals("Конспект", state.draft?.title)
            assertEquals("東京 · hello", state.draft?.text)
            assertSame(state, controller.state.value)
        } finally {
            ReaderLocale.language = original
            controller.dispose()
        }
    }
}
