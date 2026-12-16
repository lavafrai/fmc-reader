package ru.lavafrai.reader.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.lavafrai.reader.Document
import ru.lavafrai.reader.ReaderController
import ru.lavafrai.reader.ReaderState

@Composable
internal fun WatchCard(device: String, onClick: (() -> Unit)? = null) {
    BoxWithConstraints(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(colors.tertiaryContainer)
            .then(if (onClick == null) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)),
    ) {
        val showDial = maxWidth >= 280.dp * LocalDensity.current.fontScale
        val dialWidth = minOf(145.dp, maxWidth * .38f)
        if (showDial) Box(Modifier.matchParentSize(), contentAlignment = Alignment.CenterEnd) {
            WatchDial(Modifier.width(dialWidth).fillMaxHeight())
        }
        Column(
            Modifier.fillMaxWidth(if (showDial) .62f else 1f).heightIn(min = 82.dp)
                .padding(start = 18.dp, top = 14.dp, end = if (showDial) 0.dp else 12.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                device, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, maxLines = if (showDial) 1 else 2,
                letterSpacing = (-.2).sp, overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val green = if (colors.primary == Day.primary) Color(0xff3c773e) else colors.primaryContainer
                Box(Modifier.size(9.dp).background(green, CircleShape))
                Text(LocalStrings.current.connected, fontSize = 14.sp)
                if (onClick != null) Symbol(Glyph.Down, 16.dp)
            }
        }
    }
}

private enum class LibraryAction { Add, Full, Menu, Rename, Format, Delete, ExportBase }

private fun Document.details(strings: MobileStrings, showNumber: Boolean): String = buildString {
    if (showNumber) append(strings.number(id)).append(" · ")
    append(format(markdown))
    append(" · ")
    append(strings.sizeLabel(size).replace(' ', '\u00A0'))
    editsIssue?.let { append(" · ").append(it.label) }
}

@Composable
internal fun Library(
    controller: ReaderController,
    state: ReaderState,
    list: LazyListState,
    query: String,
    updateQuery: (String) -> Unit,
    openFile: (() -> Unit)?,
    saveFile: ((String, String, () -> Unit) -> Unit)?,
    navigate: (() -> Unit) -> Unit,
    session: () -> Unit,
    modifier: Modifier,
) {
    val strings = LocalStrings.current
    var action by retain { mutableStateOf<LibraryAction?>(null) }
    var document by retain { mutableStateOf<Document?>(null) }
    val dismiss = { action = null }
    val documents = state.documents
    val showing = documents.filter { it.title.contains(query, ignoreCase = true) }
    val full = documents.size >= state.capacity && !state.hasPendingUpload
    val largeText = LocalDensity.current.fontScale > 1.3f

    Column(modifier.fillMaxHeight().padding(horizontal = 16.dp)) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = list,
            contentPadding = PaddingValues(top = 16.dp, bottom = 6.dp),
        ) {
            item {
                WatchCard(state.device.orEmpty(), session)
                FlowRow(
                    Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, top = 20.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically,
                    maxItemsInEachRow = if (largeText) 1 else 2,
                ) {
                    Text(
                        strings.library, fontSize = if (largeText) 22.sp else 28.sp, lineHeight = if (largeText) 26.sp else 32.sp,
                        fontWeight = FontWeight.SemiBold, letterSpacing = (-.8).sp,
                    )
                    Text(strings.capacity(documents.size, state.capacity), color = colors.onSurfaceVariant, fontSize = 14.sp)
                }
                if (documents.isNotEmpty()) LibrarySearch(query, updateQuery)
                Spacer(Modifier.height(10.dp))
            }
            if (showing.isEmpty()) item {
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 30.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        if (documents.isEmpty()) strings.emptyLibrary else strings.noResults,
                        fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                    )
                    if (query.isNotEmpty()) TextButton(onClick = { updateQuery("") }) { Text(strings.resetSearch) }
                }
            }
            items(showing, key = { it.id }) { doc ->
                val duplicate = documents.count { it.title == doc.title } > 1
                val active = state.isOpen(doc)
                fun showMenu() {
                    document = doc
                    action = LibraryAction.Menu
                }
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 2.dp).clip(RoundedCornerShape(15.dp))
                        .background(if (active) colors.secondaryContainer else Color.Transparent),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        Modifier.weight(1f).heightIn(min = 64.dp)
                            .clickable(enabled = !active || !doc.editsAvailable, role = Role.Button) {
                                if (doc.editsAvailable) navigate { controller.open(doc) } else showMenu()
                            }
                            .padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FileIcon(doc.markdown)
                        Column {
                            Text(
                                doc.title, maxLines = 1, overflow = TextOverflow.Ellipsis, lineHeight = 21.sp,
                                fontSize = 16.sp, fontWeight = FontWeight.Medium, letterSpacing = (-.15).sp,
                            )
                            Text(
                                doc.details(strings, showNumber = duplicate),
                                color = colors.onSurfaceVariant, fontSize = 13.5.sp, lineHeight = 19.sp,
                            )
                        }
                    }
                    if (!active || !doc.editsAvailable) {
                        Tool(Glyph.More, strings.actions(doc.id, doc.title)) { showMenu() }
                    }
                }
            }
        }
        MainAction(
            if (largeText) strings.add else strings.addDocument,
            Glyph.Plus, Modifier.fillMaxWidth().padding(top = 9.dp, bottom = 13.dp)
                .heightIn(min = 56.dp),
        ) { action = if (full) LibraryAction.Full else LibraryAction.Add }
    }

    val doc = document
    when (action) {
        LibraryAction.Add -> ReaderDialog(strings.addDocument, dismiss) {
            Column {
                ActionRow(strings.newDocument, Glyph.Edit) {
                    dismiss()
                    navigate { controller.newDraft() }
                }
                if (openFile != null) ActionRow(strings.openFile, Glyph.Upload) {
                    dismiss()
                    navigate(openFile)
                }
            }
        }
        LibraryAction.Full -> FullLibrary(dismiss)
        LibraryAction.Menu -> if (doc != null) ReaderDialog(doc.title, dismiss) {
            Text(doc.details(strings, showNumber = true), color = colors.onSurfaceVariant)
            doc.editsIssue?.let { issue ->
                Text(issue.guidance)
                Column {
                    ActionRow(strings.refresh, Glyph.Redo) {
                        dismiss()
                        controller.refresh()
                    }
                    if (saveFile != null) ActionRow(strings.saveOriginal, Glyph.Download) {
                        action = LibraryAction.ExportBase
                    }
                }
                TextButton(onClick = dismiss, modifier = Modifier.align(Alignment.End)) { Text(strings.close) }
                return@ReaderDialog
            }
            Column {
                HorizontalDivider()
                ActionRow(strings.rename, Glyph.Edit) { action = LibraryAction.Rename }
                ActionRow(strings.format, Glyph.Format) { action = LibraryAction.Format }
                if (saveFile != null) ActionRow(strings.saveFile, Glyph.Download) {
                    dismiss()
                    controller.export(doc) { text -> saveFile(strings.fileName(doc.title, doc.markdown), text) {} }
                }
                ActionRow(strings.deleteFromWatch, Glyph.Trash, destructive = true) { action = LibraryAction.Delete }
            }
        }
        LibraryAction.ExportBase -> if (doc != null && saveFile != null) ReaderDialog(strings.confirmSaveOriginal, dismiss) {
            Text(strings.originalHint(doc.title))
            Confirm(strings.save, dismiss) {
                dismiss()
                controller.exportBase(doc) { text ->
                    saveFile(strings.fileName(strings.originalTitle(doc.title), doc.markdown), text) {}
                }
            }
        }
        LibraryAction.Rename -> if (doc != null) NameDialog(strings.rename, doc.title, dismiss) { title, _ ->
            dismiss()
            if (title != doc.title) controller.rename(doc, title)
        }
        LibraryAction.Format -> if (doc != null) ReaderDialog(strings.documentFormat, dismiss) {
            var md by retain { mutableStateOf(doc.markdown) }
            Text(strings.formatHint)
            FormatPicker(md) { md = it }
            Confirm(strings.apply, dismiss, enabled = md != doc.markdown) {
                dismiss()
                controller.setFormat(doc, md)
            }
        }
        LibraryAction.Delete -> if (doc != null) ReaderDialog(strings.confirmDelete(doc.id, doc.title), dismiss) {
            Text(strings.deleteWarning)
            Confirm(strings.delete, dismiss, destructive = true) {
                dismiss()
                controller.delete(doc)
            }
        }
        null -> Unit
    }
}

@Composable
internal fun FullLibrary(dismiss: () -> Unit) {
    val strings = LocalStrings.current
    ReaderDialog(strings.fullLibrary, dismiss) {
        Text(strings.fullLibraryHint)
        TextButton(onClick = dismiss, modifier = Modifier.align(Alignment.End)) { Text(strings.ok) }
    }
}

@Composable
private fun LibrarySearch(query: String, update: (String) -> Unit) {
    val strings = LocalStrings.current
    BasicTextField(
        value = query, onValueChange = update, singleLine = true,
        textStyle = TextStyle(fontSize = 16.sp, color = colors.onSurface),
        cursorBrush = SolidColor(colors.primary),
        modifier = Modifier.fillMaxWidth().background(colors.surfaceVariant, RoundedCornerShape(14.dp))
            .semantics { contentDescription = strings.searchTitle },
    ) { field ->
        Row(
            Modifier.heightIn(min = 48.dp).padding(start = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Symbol(Glyph.Search, 20.dp, colors.onSurfaceVariant)
            Spacer(Modifier.width(13.dp))
            Box(Modifier.weight(1f)) {
                if (query.isEmpty()) Text(strings.searchTitle, color = colors.onSurfaceVariant)
                field()
            }
            if (query.isNotEmpty()) Tool(Glyph.Close, strings.clearSearch) { update("") }
        }
    }
}
