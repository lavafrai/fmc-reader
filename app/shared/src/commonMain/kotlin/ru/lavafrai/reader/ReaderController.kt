package ru.lavafrai.reader

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import ru.lavafrai.reader.protocol.PendingUpload
import ru.lavafrai.reader.protocol.UploadJournal
import ru.lavafrai.reader.protocol.WatchClient
import ru.lavafrai.reader.protocol.matches
import kotlin.random.Random

internal class Connection(
    val id: String,
    val name: String,
    val session: LibrarySession,
    val release: () -> Unit,
)

/** No document data. A browser tab can also hand off its own abandoned session on reload. */
fun interface Recovery {
    fun journal(deviceId: String, previous: UploadJournal?): UploadJournal
    fun previousSession(deviceId: String): Int? = null
    fun rememberSession(deviceId: String, sessionId: Int) {}
}

private class WatchConnector(
    val codec: Codec,
    val recovery: Recovery,
    val openLink: suspend () -> GattLink,
) {
    private val transfers = mutableMapOf<String, UploadJournal>()
    private val sessions = mutableMapOf<String, Int>()

    suspend fun open(): Connection {
        val link = openLink()
        val sdk = SdkChannel(link, codec)
        try {
            sdk.start()
            val prior = transfers[link.id]
            val journal = recovery.journal(link.id, prior)
            if (prior != null && prior !== journal) journal.readOverlays.putAll(prior.readOverlays)
            transfers[link.id] = journal
            val id = Random.nextInt(1, Int.MAX_VALUE)
            val client = WatchClient(sdk, codec, id, journal)
            val previous = sessions[link.id] ?: recovery.previousSession(link.id)
            if (previous != null) client.closePrevious(previous)
            sessions[link.id] = id
            recovery.rememberSession(link.id, id)
            return Connection(link.id, link.name, client) {
                sdk.clear()
                link.close()
            }
        } catch (e: Throwable) {
            sdk.clear()
            link.close()
            throw e
        }
    }
}

/** UI-scoped owner of one Reader session. Calls are made on the UI dispatcher. */
class ReaderController internal constructor(
    private val scope: CoroutineScope,
    private val openConnection: suspend () -> Connection,
) {
    constructor(
        scope: CoroutineScope,
        codec: Codec,
        recovery: Recovery = Recovery { _, prior -> prior ?: UploadJournal() },
        openLink: suspend () -> GattLink,
    ) : this(scope, WatchConnector(codec, recovery, openLink)::open)

    private val current = MutableStateFlow(ReaderState())
    val state = current.asStateFlow()
    private var connection: Connection? = null
    private var work: Job? = null
    private var heartbeat: Job? = null
    private var foreground = true
    private var disposed = false

    private fun update(block: ReaderState.() -> ReaderState) {
        current.update { it.block() }
    }

    private fun progress(percent: Int) {
        if (state.value.progress != percent) update {
            copy(progress = percent, canCancel = canCancel && percent < 99)
        }
    }

    fun clearError() = update { copy(failure = null, conflict = false, canDiscardUpload = false) }

    fun reportError(message: String) = reportError(LocalizedText { message })

    fun reportError(message: LocalizedText) = update {
        copy(failure = message, conflict = false, canDiscardUpload = false)
    }

    private fun launch(
        label: LocalizedText,
        cancellable: Boolean = true,
        saving: Boolean = false,
        hint: LocalizedText? = null,
        action: suspend () -> Unit,
    ) {
        if (disposed || state.value.operation != null) return
        val connected = state.value.connected
        val monitor = heartbeat
        monitor?.cancel()
        update {
            copy(
                operation = label, operationHint = hint, saving = saving, canCancel = cancellable,
                progress = null, code = null,
                failure = null, conflict = false, canDiscardUpload = false,
            )
        }
        work = scope.launch(start = CoroutineStart.UNDISPATCHED) {
            var cancelled = false
            try {
                // A pending INFO can still report a remote disconnect.
                monitor?.join()
                if (!connected || connection != null) action()
            } catch (e: CancellationException) {
                cancelled = true
                if (!state.value.connected && !disposed) {
                    // There is no approved session to return to during setup.
                    withContext(NonCancellable) {
                        runCatching { connection?.session?.close() }
                    }
                    dropConnection()
                }
                throw e
            } catch (e: Exception) {
                if (e is LinkLost || !state.value.connected) dropConnection()
                val latest = (e as? Conflict)?.current
                update {
                    copy(
                        documents = if (latest == null) documents else documents.map {
                            if (it.id == latest.id) latest else it
                        },
                        failure = (e as? LocalizedFailure)?.reason ?: Messages.actionFailed,
                        conflict = e is Conflict,
                        canDiscardUpload = e is PendingUpload && this.connected,
                    )
                }
            } finally {
                update {
                    copy(
                        operation = null, operationHint = null, saving = false, canCancel = false, progress = null, code = null,
                        hasPendingUpload = connection?.session?.hasPendingUpload == true,
                    )
                }
                schedulePing(immediate = cancelled)
            }
        }
    }

    private fun withWatch(
        label: LocalizedText,
        cancellable: Boolean = true,
        saving: Boolean = false,
        action: suspend LibrarySession.() -> Unit,
    ) {
        val selected = connection
        if (selected == null || !state.value.connected) {
            reportError(Messages.connectFirst)
            return
        }
        launch(label, cancellable, saving) { selected.session.action() }
    }

    fun connect() {
        if (connection != null) return
        launch(Messages.connecting, hint = Messages.openReader) {
            val link = openConnection()
            connection = link
            link.session.open { digits ->
                update {
                    copy(
                        code = digits,
                        operationHint = Messages.confirmCode,
                    )
                }
            }
            update { copy(code = null, operationHint = null, operation = Messages.loadingLibrary) }
            link.session.reload()
            link.session.reconcileDraft()
        }
    }

    fun setForeground(active: Boolean) {
        if (foreground == active) return
        foreground = active
        if (active && state.value.operation == null) schedulePing(immediate = true) else heartbeat?.cancel()
    }

    private fun schedulePing(immediate: Boolean = false) {
        heartbeat?.cancel()
        if (disposed || !foreground) return
        val link = connection ?: return
        heartbeat = scope.launch {
            if (!immediate) delay(IDLE_CHECK_MS)
            while (isActive) {
                try {
                    link.session.ping()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (connection === link) {
                        dropConnection()
                        reportError((e as? LinkLost)?.reason ?: Messages.disconnected)
                    }
                    break
                }
                delay(IDLE_CHECK_MS)
            }
        }
    }

    private fun dropConnection() {
        val old = connection
        connection = null
        heartbeat?.cancel()
        runCatching { old?.release?.invoke() }
        update {
            copy(
                device = null, deviceId = null, code = null, documents = emptyList(), capacity = 0,
                hasPendingUpload = false, canDiscardUpload = false,
            )
        }
    }

    fun disconnect() = withWatch(Messages.disconnecting, cancellable = false) {
        try {
            close()
        } finally {
            dropConnection()
        }
    }

    fun cancel() {
        if (!state.value.canCancel) return
        update {
            copy(operation = Messages.cancelling, operationHint = null, code = null, canCancel = false, progress = null)
        }
        work?.cancel()
    }

    fun dispose() {
        disposed = true
        work?.cancel()
        dropConnection()
        current.value = ReaderState()
    }

    private suspend fun LibrarySession.reload() {
        val catalog = list()
        val link = connection ?: return
        update {
            copy(
                device = link.name, deviceId = link.id,
                documents = catalog.documents, capacity = catalog.capacity,
                hasPendingUpload = link.session.hasPendingUpload,
            )
        }
    }

    fun refresh() = withWatch(Messages.loadingLibrary) {
        reload()
        reconcileDraft()
    }

    // A changed overlay is a different text, even when the underlying file hash is unchanged.
    private suspend fun LibrarySession.reconcileDraft(discard: Draft? = null) {
        val snapshot = state.value
        val active = snapshot.draft ?: return
        if (active.deviceId != null && active.deviceId != snapshot.deviceId) {
            throw Conflict(Messages.otherWatch)
        }
        if (hasPendingUpload && discard == null) {
            val saved = verifyUpload(active)
            if (saved != null) {
                acknowledge(active, saved)
                return
            }
        }
        val original = active.original ?: return
        if (!snapshot.stale) return
        val latest = snapshot.documents.firstOrNull { it.id == original.id }
            ?: throw Conflict(Messages.documentRemoved)
        // A lost SET_FORMAT reply can be verified without replacing any newer edits.
        if (discard == null && active.markdown != original.markdown &&
            original.copy(markdown = active.markdown).matches(latest)
        ) {
            checkDraft(active)
            updateMetadata(original, latest)
            return
        }
        if (active.dirty && discard == null) {
            throw Conflict(Messages.draftConflict)
        }
        update { copy(operation = Messages.refreshingDocument) }
        readDraft(latest, discard ?: active)
    }

    /** The caller confirms discarding any local edits before invoking this action. */
    fun reloadDraft() {
        val confirmed = state.value.draft ?: return
        withWatch(Messages.loadingLibrary) {
            reload()
            reconcileDraft(discard = confirmed)
        }
    }

    fun open(document: Document) {
        if (!canReplaceDraft()) return
        val previous = state.value.draft
        withWatch(Messages.loadingDocument) { readDraft(document, previous) }
    }

    private fun checkDraft(previous: Draft?) {
        if (state.value.draft !== previous) {
            throw Conflict(Messages.changedWhileReading)
        }
    }

    private suspend fun LibrarySession.readDraft(document: Document, previous: Draft?) {
        checkDraft(previous)
        val text = read(document, ::progress)
        currentCoroutineContext().ensureActive()
        checkDraft(previous)
        replaceDraft(Draft(document, document.title, text, document.markdown, text, connection?.id))
    }

    fun export(document: Document, onText: (String) -> Unit) =
        withWatch(Messages.loadingDocument) { onText(read(document, ::progress)) }

    fun exportBase(document: Document, onText: (String) -> Unit) =
        withWatch(Messages.loadingOriginal) { onText(readBase(document, ::progress)) }

    private fun canReplaceDraft(): Boolean {
        if (disposed || state.value.operation != null) return false
        if (state.value.draft?.needsDiscard == true) {
            reportError(Messages.finishDraft)
            return false
        }
        return true
    }

    private fun replaceDraft(next: Draft) = update { copy(draft = next, draftKey = draftKey + 1) }

    fun newDraft(title: String = "", text: String = "", markdown: Boolean = true) {
        if (canReplaceDraft()) replaceDraft(Draft(null, title, text, markdown))
    }

    fun importFile(name: String, bytes: ByteArray) {
        if (!canReplaceDraft()) return
        try {
            replaceDraft(decodeFile(name, bytes))
        } catch (e: InvalidInput) {
            reportError(e.reason)
        }
    }

    fun importFile(load: suspend () -> Pair<String, ByteArray>) {
        if (!canReplaceDraft()) return
        val previous = state.value.draft
        launch(Messages.openingFile) {
            val (name, bytes) = load()
            currentCoroutineContext().ensureActive()
            val next = withContext(Dispatchers.Default) { decodeFile(name, bytes) }
            currentCoroutineContext().ensureActive()
            if (state.value.draft === previous) replaceDraft(next)
        }
    }

    private fun decodeFile(name: String, bytes: ByteArray): Draft {
        if (bytes.size > MAX_FILE_BYTES) throw InvalidInput(Messages.fileTooLarge)
        val text = runCatching { bytes.utf8() }.getOrNull()
        if (text == null || '\u0000' in text) throw InvalidInput(Messages.invalidFile)
        val title = name.substringBeforeLast('.').ifBlank { name }
        val markdown = name.substringAfterLast('.').lowercase() in setOf("md", "markdown")
        val file = FileSnapshot(title, text, markdown, exported = false)
        return Draft(null, title, text, markdown, file = file)
    }

    /** Capture the exact editor snapshot while the platform file picker is open. */
    fun onFileWritten(text: String): () -> Unit {
        val key = state.value.draftKey
        val source = state.value.draft ?: return {}
        val file = FileSnapshot(source.title, text, source.markdown, exported = true)
        return {
            update {
                if (draftKey == key && draft != null && file.matches(draft)) {
                    copy(draft = draft.copy(file = file))
                } else this
            }
        }
    }

    fun edit(text: String, title: String? = null, markdown: Boolean? = null) {
        update {
            val active = draft ?: return@update this
            copy(draft = active.copy(
                text = text,
                title = if (active.original == null) title ?: active.title else active.title,
                markdown = markdown ?: active.markdown,
            ))
        }
    }

    fun closeDraft() {
        if (state.value.operation == null) update { copy(draft = null) }
    }

    private fun write(
        label: LocalizedText,
        saving: Boolean = false,
        action: suspend LibrarySession.(WritePhaseListener) -> Unit,
    ) = withWatch(label, saving = saving) {
        action { phase ->
            update {
                when (phase) {
                    WritePhase.CLEANUP -> copy(operation = Messages.freeingSpace, progress = null)
                    WritePhase.TRANSFER -> copy(operation = label, progress = 0)
                    WritePhase.COMMIT -> copy(operation = label, canCancel = false)
                }
            }
        }
    }

    fun save(title: String, markdown: Boolean, copy: Boolean = false) {
        val initial = state.value.draft ?: return
        val original = initial.original.takeUnless { copy }
        if (original != null && initial.deviceId != connection?.id) {
            update { this.copy(conflict = true, failure = Messages.saveOnOtherWatch) }
            return
        }
        // A lost COMMIT reply may account for the last occupied slot. Let the
        // session verify TX_STATUS and META before rejecting a retry as full.
        if (original == null && state.value.connected && !state.value.hasPendingUpload &&
            state.value.documents.size >= state.value.capacity
        ) {
            return reportError(Messages.libraryFull)
        }
        // The editor contains the effective text with checkbox edits already applied.
        // Replacing the base here would change block identities and drop bookmarks.
        if (original != null && initial.text == initial.baseline) {
            write(Messages.changingFormat) { phase ->
                acknowledge(initial, changeFormat(original, markdown, phase))
            }
            return
        }
        write(Messages.saving, saving = true) { phase ->
            val saved = save(original, original?.title ?: title.trim(), markdown, initial.text, phase, ::progress)
            acknowledge(initial, saved)
        }
    }

    private fun acknowledge(initial: Draft, saved: Document) = update {
        // Acknowledgement only covers the snapshot that started the write.
        val live = draft ?: return@update this
        val next = live.copy(
            original = saved, title = saved.title, baseline = initial.text, deviceId = deviceId,
            markdown = if (live.markdown == initial.markdown) saved.markdown else live.markdown,
            file = null,
        )
        val updated = if (documents.any { it.id == saved.id }) {
            documents.map { if (it.id == saved.id) saved else it }
        } else documents + saved
        copy(draft = next, documents = updated)
    }

    fun discardUpload() = write(Messages.cancellingTransfer) { phase ->
        discardUpload(phase)
    }

    fun rename(document: Document, title: String) = write(Messages.renaming) { phase ->
        updateMetadata(document, rename(document, title.trim(), phase))
    }

    fun setFormat(document: Document, markdown: Boolean) = write(Messages.changingFormat) { phase ->
        updateMetadata(document, changeFormat(document, markdown, phase))
    }

    // Both operations verify the previous document and leave its bytes and edits intact.
    private fun updateMetadata(previous: Document, latest: Document) = update {
        val next = documents.map { if (it.id == previous.id) latest else it }
        if (draft?.deviceId != deviceId || draft?.original?.matches(previous) != true) {
            return@update copy(documents = next)
        }
        val format = if (draft.markdown == previous.markdown) latest.markdown else draft.markdown
        copy(documents = next, draft = draft.copy(original = latest, title = latest.title, markdown = format))
    }

    fun delete(document: Document) = write(Messages.deleting) { phase ->
        val active = state.value.draft
        if (active?.dirty == true && active.deviceId == connection?.id && active.original?.id == document.id) {
            throw ReaderFailure(Messages.finishDraft)
        }
        delete(document, phase)
        update {
            copy(
                documents = documents.filterNot { it.id == document.id },
                draft = draft?.takeUnless { isOpen(document) && !it.dirty },
            )
        }
    }

    companion object {
        private const val IDLE_CHECK_MS = 2_000L
        const val MAX_FILE_BYTES = 16 * 1024 * 1024
    }
}
