package ru.lavafrai.reader.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import ru.lavafrai.reader.Language

class MobileStringsTest {
    private val en = MobileStrings(Language.EN)
    private val ru = MobileStrings(Language.RU)

    @Test
    fun localizedPromptsPreserveTheDocumentName() {
        val title = "旅行 · Книга 100% 📖"
        assertEquals("Delete #4 “$title”?", en.confirmDelete(4, title))
        assertEquals("Удалить №4 «$title»?", ru.confirmDelete(4, title))
        assertEquals("$title · copy", en.copyTitle(title))
        assertEquals("$title · копия", ru.copyTitle(title))
        for (strings in listOf(en, ru)) {
            assertEquals("$title.md", strings.fileName(title, true))
            assertEquals("x_y_z.txt", strings.fileName("x?y/z", false))
        }
        assertEquals("Document.txt", en.fileName("..", false))
        assertEquals("Документ.txt", ru.fileName("..", false))
    }

    @Test
    fun sizesUseBinaryUnitsAndTheLocalDecimalSeparator() {
        assertEquals("0 B", en.sizeLabel(0))
        assertEquals("1023 B", en.sizeLabel(1023))
        assertEquals("1 KiB", en.sizeLabel(1024))
        assertEquals("1.5 KiB", en.sizeLabel(1536))
        assertEquals("1,5 КиБ", ru.sizeLabel(1536))
        assertEquals("5.07 MiB", en.sizeLabel(5316280))
        assertEquals("16 МиБ", ru.sizeLabel(16 * 1024 * 1024))
    }

    @Test
    fun languageAppliesToControlsAndProgress() {
        assertEquals("Connect", en.connect)
        assertEquals("Подключить", ru.connect)
        assertEquals("1 of 16", en.capacity(1, 16))
        assertEquals("1 из 16", ru.capacity(1, 16))
        assertEquals("54%", en.progress(54))
        assertEquals("54 %", ru.progress(54))
    }
}
