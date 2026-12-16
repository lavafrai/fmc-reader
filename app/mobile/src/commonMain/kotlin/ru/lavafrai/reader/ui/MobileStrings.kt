package ru.lavafrai.reader.ui

import androidx.compose.runtime.staticCompositionLocalOf
import ru.lavafrai.reader.Language

internal val LocalStrings = staticCompositionLocalOf { MobileStrings(Language.EN) }

internal class MobileStrings(private val language: Language) {
    // General
    val cancel = language.text("Cancel", "Отмена")
    val close = language.text("Close", "Закрыть")
    val ok = language.text("OK", "Понятно")
    val back = language.text("Back", "Назад")
    val backToDraft = language.text("Back to draft", "К черновику")
    val expand = language.text("Show more", "Развернуть")
    val collapse = language.text("Show less", "Свернуть")
    val save = language.text("Save", "Сохранить")
    val apply = language.text("Apply", "Применить")
    val openFile = language.text("Open file", "Открыть файл")
    val saveFile = language.text("Save to file", "Сохранить в файл")
    val copy = language.text("Save a copy", "Сохранить копию")
    val chooseDocument = language.text("Select a document", "Выберите документ")

    // Connection
    val welcome = language.text("Documents on your watch", "Документы на часах")
    val connect = language.text("Connect", "Подключить")
    val connectWatch = language.text("Connect watch", "Подключить часы")
    val connected = language.text("Connected", "Подключено")
    val disconnected = language.text("Watch disconnected", "Часы не подключены")
    val connection = language.text("Connection", "Подключение")
    val disconnect = language.text("Disconnect", "Завершить сеанс")
    val disconnectHint = language.text(
        "Disconnect to read on your watch. Your draft will stay open in the editor.",
        "Завершите сеанс, чтобы читать на часах. Открытый черновик останется в редакторе.",
    )
    val instructions = language.text("Instructions", "Инструкция")
    val howToConnect = language.text("How to connect", "Как подключиться")
    val openLibrary = language.text(
        "Turn on Bluetooth and open the Reader library on your watch.",
        "Включите Bluetooth и откройте на часах библиотеку Reader.",
    )
    val allowBluetooth = language.text(
        "Allow Reader to use Bluetooth on your phone. Select your watch if prompted.",
        "Разрешите Reader доступ к Bluetooth на телефоне. Выберите часы, если их несколько.",
    )
    val approveConnection = language.text(
        "Check that the six digits match on both screens, then tap “Allow” on your watch.",
        "Сверьте шесть цифр на обоих экранах и коснитесь «Разрешить» на часах.",
    )
    val checkCode = language.text("Check the code on your watch", "Сверьте код на часах")
    val uploadPending = language.text("Unfinished upload", "Передача не завершена")
    val saveAfterCancel = language.text(
        "After you cancel the upload, you can tap “Save” again.",
        "После отмены можно будет снова нажать «Сохранить».",
    )
    val cancelUpload = language.text("Cancel previous upload", "Отменить прежнюю передачу")
    val versionConflict = language.text("Different version on watch", "На часах другая версия")
    val actionFailed = language.text("Action failed", "Не удалось выполнить действие")
    val keepDraft = language.text(
        "Your draft is still open. You can save a copy from the document menu.",
        "Черновик открыт. В меню документа можно сохранить копию.",
    )

    // Library
    val library = language.text("Library", "Библиотека")
    val emptyLibrary = language.text("No documents on your watch yet", "На часах пока нет документов")
    val noResults = language.text("No results", "Ничего не найдено")
    val searchTitle = language.text("Search by title", "Поиск по названию")
    val resetSearch = language.text("Reset search", "Сбросить поиск")
    val clearSearch = language.text("Clear search", "Очистить поиск")
    val refresh = language.text("Refresh library", "Обновить библиотеку")
    val create = language.text("Create", "Создать")
    val add = language.text("Add", "Добавить")
    val addDocument = language.text("Add document", "Добавить документ")
    val newDocument = language.text("New document", "Новый документ")
    val document = language.text("Document", "Документ")
    val fullLibrary = language.text("Library full", "Библиотека заполнена")
    val fullLibraryHint = language.text(
        "Free up space on your watch to add another document. You can still edit existing documents.",
        "Чтобы добавить документ, освободите место на часах. Существующие документы можно редактировать.",
    )
    val saveOriginal = language.text("Save original", "Сохранить исходник")
    val confirmSaveOriginal = language.text("Save original?", "Сохранить исходник?")
    val rename = language.text("Rename", "Переименовать")
    val format = language.text("Format", "Формат")
    val documentFormat = language.text("Document format", "Формат документа")
    val formatHint = language.text(
        "Changing the format affects how the document looks. Your text stays the same.",
        "Формат меняет отображение. Исходный текст сохранится.",
    )
    val deleteFromWatch = language.text("Delete from watch", "Удалить с часов")
    val delete = language.text("Delete", "Удалить")
    val deleteWarning = language.text(
        "This permanently deletes the document, checkmarks, and bookmarks from your watch.",
        "На часах исчезнут документ, отметки и закладки. Отменить удаление нельзя.",
    )
    val title = language.text("Title", "Название")
    val missingTitle = language.text("Enter a title", "Введите название")
    val invalidTitle = language.text("Remove control characters", "Уберите управляющие символы")
    val longTitle = language.text("Titles can be up to 1024 UTF-8 bytes", "Для названия доступно 1024 байта UTF-8")
    val duplicateTitle = language.text(
        "This title is already in use. Your document will be saved separately.",
        "Такое название уже есть. Сохраним отдельным документом.",
    )
    val saveSeparately = language.text("Save separately", "Сохранить отдельно")

    // Editor
    val closeDocument = language.text("Close document", "Закрыть документ")
    val documentMenu = language.text("Document menu", "Меню документа")
    val unsaved = language.text("Unsaved changes", "Есть изменения")
    val fileSaved = language.text("File saved", "Файл сохранён")
    val savedOnWatch = language.text("Saved on watch", "Сохранено на часах")
    val localOnly = language.text("Not on watch", "Не на часах")
    val saveToWatch = language.text("Save to watch", "Сохранить на часах")
    val saveCopyToWatch = language.text("Save a copy to watch", "Сохранить копию на часах")
    val exportDraft = language.text("Export draft", "Экспортировать черновик")
    val reload = language.text("Open from watch", "Открыть с часов")
    val confirmReload = language.text("Open from watch?", "Открыть с часов?")
    val reloadWarning = language.text(
        "The version on your watch will replace this draft. Unsaved changes will be lost.",
        "Версия с часов заменит текущий черновик. Несохранённые изменения пропадут.",
    )
    val confirmOverwrite = language.text("Save to watch?", "Сохранить на часах?")
    val overwriteWarning = language.text(
        "Editing text near a bookmark or your reading position may reset it.",
        "Если текст рядом с закладкой изменился, часы могут потерять её или место чтения.",
    )
    val makeCopy = language.text("Create a copy", "Создать копию")
    val saveChanges = language.text("Save changes?", "Сохранить изменения?")
    val discardWarning = language.text(
        "If you leave without saving, you’ll lose your changes.",
        "При выходе без сохранения вы потеряете правки.",
    )
    val dontSave = language.text("Don’t save", "Не сохранять")
    val keepEditing = language.text("Keep editing", "Продолжить редактирование")
    val editor = language.text("Editor", "Редактор")
    val preview = language.text("Preview", "Просмотр")
    val emptyPreview = language.text("No text yet", "Здесь пока нет текста")
    val linkAddress = language.text("Link address", "Адрес ссылки")
    val documentText = language.text("Document text", "Текст документа")
    val startWriting = language.text("Start writing…", "Начните писать…")

    // Search and formatting
    val search = language.text("Search", "Поиск в тексте")
    val find = language.text("Find in text", "Найти в тексте")
    val noMatch = language.text("None", "Нет")
    val previousMatch = language.text("Previous match", "Предыдущее совпадение")
    val nextMatch = language.text("Next match", "Следующее совпадение")
    val closeSearch = language.text("Close search", "Закрыть поиск")
    val undo = language.text("Undo", "Отменить правку")
    val redo = language.text("Redo", "Повторить правку")
    val heading = language.text("Heading", "Заголовок")
    val bold = language.text("Bold", "Жирный")
    val italic = language.text("Italic", "Курсив")
    val task = language.text("Task", "Задача")
    val list = language.text("List", "Список")
    val highlight = language.text("Highlight", "Маркер")
    val quote = language.text("Quote", "Цитата")
    val code = language.text("Code", "Код")
    val link = language.text("Link", "Ссылка")

    fun capacity(count: Int, limit: Int) = language.text("$count of $limit", "$count из $limit")
    fun progress(percent: Int) = language.text("$percent%", "$percent %")
    fun number(id: Int) = language.text("#$id", "№$id")
    fun actions(id: Int, title: String) = language.text(
        "Actions for #$id “$title”",
        "Действия с документом №$id «$title»",
    )

    fun confirmDelete(id: Int, title: String) = language.text(
        "Delete #$id “$title”?",
        "Удалить №$id «$title»?",
    )

    fun originalHint(title: String) = language.text(
        "This copy of “$title” won’t include checkmarks made on the watch. The document on the watch won’t change.",
        "В копию «$title» не попадут отметки, сделанные на часах. Документ на часах останется без изменений.",
    )

    fun originalTitle(title: String) = language.text("$title (original)", "$title (исходник)")
    fun copyTitle(title: String) = language.text("$title · copy", "$title · копия")

    fun fileName(title: String, markdown: Boolean): String {
        val safe = title.map { if (it in "/\\:*?\"<>|" || it.isISOControl()) '_' else it }
            .joinToString("").trim(' ', '.').ifBlank { document }
        return safe + if (markdown) ".md" else ".txt"
    }

    fun sizeLabel(bytes: Int): String {
        if (bytes < 1024) return language.text("$bytes B", "$bytes Б")
        val megabytes = bytes >= 1024 * 1024
        val unit = if (megabytes) 1024 * 1024 else 1024
        val scale = if (megabytes) 100 else 10
        val rounded = (bytes.toLong() * scale + unit / 2) / unit
        val decimals = (rounded % scale).toString().padStart(if (megabytes) 2 else 1, '0').trimEnd('0')
        return buildString {
            append(rounded / scale)
            if (decimals.isNotEmpty()) append(language.text(".", ",")).append(decimals)
            append(if (megabytes) language.text(" MiB", " МиБ") else language.text(" KiB", " КиБ"))
        }
    }
}
