package ru.lavafrai.reader

internal object Messages {
    val connecting = localized("Connecting", "Подключение")
    val loadingLibrary = localized("Loading library", "Читаем библиотеку")
    val disconnecting = localized("Ending session", "Завершаем сеанс")
    val cancelling = localized("Cancelling…", "Отменяем…")
    val refreshingDocument = localized("Updating document", "Обновляем документ")
    val loadingDocument = localized("Loading document", "Читаем документ")
    val loadingOriginal = localized("Loading original text", "Читаем исходный текст")
    val openingFile = localized("Opening file", "Открываем файл")
    val freeingSpace = localized("Freeing up space on the watch", "Освобождаем место на часах")
    val changingFormat = localized("Changing format", "Меняем формат")
    val saving = localized("Saving to watch", "Сохраняем на часах")
    val cancellingTransfer = localized("Cancelling transfer", "Отменяем передачу")
    val renaming = localized("Renaming document", "Меняем название")
    val deleting = localized("Deleting document", "Удаляем документ")

    // Connection prompts
    val openReader = localized(
        "Open Reader on your watch and keep the library on screen.",
        "Откройте приложение Reader на часах и оставьте библиотеку на экране.",
    )
    val confirmCode = localized(
        "If the codes match, approve the connection in Reader on your watch within one minute.",
        "Если код совпадает, подтвердите подключение в Reader на часах в течение минуты.",
    )
    val connectFirst = localized(
        "Connect to your watch and open the Reader library.",
        "Подключите часы и откройте библиотеку Reader.",
    )
    val disconnected = localized(
        "Lost connection to the watch. Reconnect to continue.",
        "Связь с часами потеряна. Подключитесь снова.",
    )
    val actionFailed = localized("Couldn’t complete the action.", "Не удалось выполнить действие.")

    // Library and drafts
    val damagedEdits = localized("Damaged checkmarks", "Отметки повреждены")
    val damagedEditsHelp = localized(
        "Save the original text and check the copy. You can then remove the damaged checkmarks with reader-cli.",
        "Сохраните и проверьте исходный текст. После этого повреждённые отметки можно удалить через reader-cli.",
    )
    val unavailableEdits = localized("Checkmarks unavailable", "Отметки недоступны")
    val unavailableEditsHelp = localized(
        "Couldn’t read the checkmarks. Refresh the library and try again.",
        "Не удалось прочитать отметки. Обновите библиотеку и попробуйте снова.",
    )
    val otherWatch = localized(
        "You selected a different watch. Save a copy or reconnect to the original watch.",
        "Выбраны другие часы. Сохраните копию или вернитесь к исходным часам.",
    )
    val documentRemoved = localized(
        "This document was deleted from the watch. Save a copy to keep your text.",
        "Документ удалён с часов. Сохраните копию, чтобы оставить текст.",
    )
    val draftConflict = localized(
        "The version on the watch has changed. Your edits are still in the editor.",
        "На часах другая версия. Ваши правки остались в редакторе.",
    )
    val changedWhileReading = localized(
        "The text changed while it was loading. Your edits are still in the editor.",
        "Текст изменился во время чтения. Ваши правки остались в редакторе.",
    )
    val finishDraft = localized(
        "Save your changes or close the current draft first.",
        "Сохраните изменения или закройте текущий черновик.",
    )
    val fileTooLarge = localized("The file exceeds 16 MiB.", "Файл больше 16 МиБ.")
    val invalidFile = localized("Choose a UTF-8 text file.", "Откройте текстовый файл в кодировке UTF-8.")
    val saveOnOtherWatch = localized(
        "This is a different watch. Save the document as a copy.",
        "Это другие часы. Сохраните документ как копию.",
    )
    val libraryFull = localized(
        "The library is full. Delete a document to make room.",
        "Библиотека заполнена. Освободите место для нового документа.",
    )

    // SDK channel
    val channelTimeout = localized(
        "Reader isn’t responding. Check the loader version on your watch.",
        "Канал Reader не отвечает. Проверьте версию загрузчика.",
    )
    val openAndRetry = localized(
        "Open the Reader library on your watch and reconnect.",
        "Откройте библиотеку Reader на часах и подключитесь снова.",
    )
    val invalidChannelResponse = localized("Invalid response from the watch.", "Некорректный ответ канала часов.")
    val reconnect = localized("Reconnect to the watch.", "Подключитесь к часам заново.")
    val packetTimeout = localized(
        "The watch didn’t confirm receipt of the data.",
        "Часы не подтвердили получение пакета.",
    )
    val openOnWatch = localized("Open Reader on your watch.", "Откройте Reader на часах.")
    val packetRejected = localized("The watch rejected the data.", "Часы отклонили пакет.")
    val notAcceptingData = localized(
        "Reader on your watch isn’t accepting data.",
        "Reader на часах не принимает данные.",
    )
    val queueFull = localized("The watch message queue is full.", "Очередь сообщений часов переполнена.")

    // Watch protocol
    val invalidReply = localized(
        "Invalid response from Reader. Reconnect to the watch.",
        "Некорректный ответ Reader. Подключитесь заново.",
    )
    val versionMismatch = localized(
        "Protocol versions don’t match. Update Reader on both devices.",
        "Версии протокола не совпадают. Обновите Reader на часах и приложение.",
    )
    val connectionRejected = localized("The watch declined the connection.", "Часы отклонили подключение.")
    val sessionEnded = localized("The session ended on the watch.", "Сеанс завершён на часах.")
    val outOfSequence = localized(
        "Messages arrived out of order. Reconnect to the watch.",
        "Нарушена последовательность обмена. Подключитесь заново.",
    )
    val storageError = localized(
        "Couldn’t read or write data on the watch.",
        "Не удалось прочитать или записать данные на часах.",
    )
    val storageFull = localized(
        "The watch is out of space or the library is full.",
        "На часах не хватает места или библиотека заполнена.",
    )
    val corruptData = localized("The watch detected damaged data.", "Часы обнаружили повреждённые данные.")
    val invalidRequest = localized(
        "The watch rejected the request. Check the document.",
        "Часы отклонили запрос. Проверьте документ.",
    )
    val missingData = localized(
        "All or part of the document is unavailable on the watch.",
        "Документ или его часть недоступны на часах.",
    )
    val versionChanged = localized("The document has changed on the watch.", "На часах другая версия документа.")
    val sessionBusy = localized(
        "Reader is busy. End the previous session on the watch and reconnect.",
        "Reader занят. Завершите предыдущий сеанс на часах и подключитесь снова.",
    )
    val writeBusy = localized(
        "Reader is busy. Finish the interrupted transfer from the original device.",
        "Reader занят. Завершите прерванную запись с исходного устройства.",
    )
    fun unknownReply(code: Int) = localized(
        "Unknown response from Reader ($code).",
        "Неизвестный ответ Reader ($code).",
    )
    val confirmationTimeout = localized(
        "Confirmation timed out. Reconnect to the watch.",
        "Время подтверждения истекло. Подключитесь заново.",
    )
    val disconnectTimeout = localized(
        "The watch didn’t confirm the session ended. Check the connection on your watch.",
        "Часы не подтвердили завершение сеанса. Проверьте подключение на часах.",
    )
    val cancelTimeout = localized(
        "The watch didn’t respond when cancelling. Reconnect and check the result.",
        "Часы не ответили при отмене. Подключитесь снова и проверьте результат.",
    )
    val readerTimeout = localized(
        "Reader isn’t responding. Open the library on your watch.",
        "Reader не отвечает. Откройте библиотеку на часах.",
    )
    val unknownResult = localized(
        "Couldn’t confirm the change. Reconnect and check the library.",
        "Результат изменения неизвестен. Подключитесь снова и проверьте библиотеку.",
    )
    val cancelUnconfirmed = localized(
        "Couldn’t confirm cancellation. Reconnect to the watch.",
        "Не удалось подтвердить отмену. Подключитесь снова.",
    )
    val linkLost = localized("Lost connection to the watch.", "Потеряна связь с часами.")
    val readerUnresponsive = localized(
        "Reader isn’t responding. Open the library on your watch and reconnect.",
        "Reader не отвечает. Откройте библиотеку на часах и подключитесь заново.",
    )

    // Transfers
    val invalidTitle = localized(
        "Enter a title of up to 1024 UTF-8 bytes without control characters.",
        "Введите название до 1024 байт UTF-8 без управляющих символов.",
    )
    val documentTooLarge = localized("The document exceeds 16 MiB.", "Документ больше 16 МиБ.")
    val pendingUpload = localized(
        "Save again with the same title, format, and text, or cancel the transfer.",
        "Повторите сохранение с тем же названием, форматом и текстом или отмените передачу.",
    )
    val changedDuringUpload = localized(
        "The document changed on the watch. Cancel the transfer and open the latest version.",
        "Документ изменился на часах. Отмените передачу и откройте актуальную версию.",
    )
    val cancelWriteFailed = localized(
        "Couldn’t confirm that saving was cancelled. Reconnect and check the result.",
        "Не удалось подтвердить отмену записи. Подключитесь снова и проверьте результат.",
    )
    val renameSeparately = localized(
        "Rename the document separately from saving the text.",
        "Переименуйте документ отдельно от сохранения текста.",
    )
    val checkLastWrite = localized(
        "Check whether the last save appears in the watch library.",
        "Проверьте результат предыдущей записи в библиотеке часов.",
    )
    val reloadWithEdits = localized(
        "Open the latest version with the checkmarks from the watch before replacing it.",
        "Перед заменой откройте актуальный текст с отметками на часах.",
    )
    val interruptedSave = localized(
        "Lost connection while saving. Reconnect to check the result.",
        "Связь прервалась при сохранении. Подключитесь снова, чтобы проверить результат.",
    )
}
