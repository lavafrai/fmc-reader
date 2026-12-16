package ru.lavafrai.reader

enum class EditsIssue(private val title: LocalizedText, internal val help: LocalizedText) {
    DAMAGED(Messages.damagedEdits, Messages.damagedEditsHelp),
    UNAVAILABLE(Messages.unavailableEdits, Messages.unavailableEditsHelp);

    val label: String get() = title.resolve()
    val guidance: String get() = help.resolve()
}

data class Document(
    val id: Int,
    val title: String,
    val size: Int,
    val markdown: Boolean,
    val hash: ByteArray,
    val overlayHash: ByteArray?,
    val titleHash: ByteArray,
    val editsIssue: EditsIssue? = null,
) {
    val editsAvailable: Boolean get() = editsIssue == null
}

data class Catalog(val documents: List<Document>, val capacity: Int)

/** Only the final command that publishes a change cannot be cancelled. */
enum class WritePhase { CLEANUP, TRANSFER, COMMIT }
typealias WritePhaseListener = (WritePhase) -> Unit

interface LibrarySession {
    val hasPendingUpload: Boolean get() = false
    suspend fun verifyUpload(draft: Draft): Document? = null
    suspend fun discardUpload(phase: WritePhaseListener = {}) {}
    suspend fun open(onCode: (String) -> Unit)
    suspend fun ping()
    suspend fun list(): Catalog
    suspend fun read(document: Document, progress: (Int) -> Unit): String
    suspend fun readBase(document: Document, progress: (Int) -> Unit): String
    suspend fun save(
        original: Document?,
        title: String,
        markdown: Boolean,
        text: String,
        phase: WritePhaseListener = {},
        progress: (Int) -> Unit,
    ): Document
    suspend fun rename(document: Document, title: String, phase: WritePhaseListener = {}): Document
    suspend fun changeFormat(document: Document, markdown: Boolean, phase: WritePhaseListener = {}): Document
    suspend fun delete(document: Document, phase: WritePhaseListener = {})
    suspend fun close()
}

interface ReaderPackets {
    suspend fun send(packet: ByteArray)
    suspend fun receive(timeoutMillis: Long): ByteArray?
}

fun interface Codec {
    fun invoke(op: Int, bytes: ByteArray): ByteArray
}

class Conflict(override val reason: LocalizedText, val current: Document? = null) :
    Exception(reason.resolve()), LocalizedFailure
