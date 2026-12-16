package ru.lavafrai.reader.android

import android.content.Context
import androidx.annotation.StringRes
import ru.lavafrai.reader.LocalizedText

/** A prompt can outlive an activity when the user changes the app language. */
internal fun Context.localized(@StringRes id: Int, vararg args: Any): LocalizedText {
    val app = applicationContext
    return LocalizedText { app.getString(id, *args) }
}
