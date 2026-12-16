package ru.lavafrai.reader.web

import ru.lavafrai.reader.localized

internal object BrowserMessages {
    val noSelection = localized(
        "No watch selected. Check Bluetooth and try again.",
        "Часы не выбраны. Проверьте Bluetooth и повторите поиск.",
    )
    val permissionDenied = localized(
        "The browser blocked Bluetooth access. Check this site’s permissions.",
        "Браузер запретил доступ к Bluetooth. Проверьте разрешения сайта.",
    )
    val pickerFailed = localized(
        "Couldn’t open the device list. Check Bluetooth.",
        "Не удалось открыть список устройств. Проверьте Bluetooth.",
    )
    val watchTimeout = localized(
        "The watch didn’t respond. Try connecting again.",
        "Часы не ответили. Подключитесь ещё раз.",
    )
    val connectFailed = localized(
        "Couldn’t connect. Check that the watch is available on this device.",
        "Не удалось подключиться. Проверьте, доступны ли часы на этом устройстве.",
    )
    val channelUnavailable = localized(
        "The Reader channel is unavailable on this watch.",
        "На часах недоступен канал Reader.",
    )
    val writeFailed = localized(
        "The watch didn’t accept the data. Reconnect and try again.",
        "Часы не приняли данные. Подключитесь заново.",
    )
    val disconnected = localized("Lost connection to the watch.", "Связь с часами потеряна.")
    val readFailed = localized(
        "Couldn’t read the file. Check file permissions and try again.",
        "Не удалось прочитать файл. Проверьте доступ и повторите попытку.",
    )
    val loadFailed = localized("Couldn’t load the Reader module.", "Не удалось загрузить модуль Reader.")
    val outOfMemory = localized("Not enough memory.", "Недостаточно памяти.")
    val codecFailed = localized("Reader couldn’t process the data.", "Reader не смог обработать данные.")
}
