package fi.vladi.valvontapoytakirja.cloud

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import com.google.firebase.auth.FirebaseAuth
import fi.vladi.valvontapoytakirja.PremiumAccess
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.text.Normalizer
import java.time.LocalDate
import java.util.Locale
import java.util.UUID

internal const val SUITE_PDF_FOLDER = "Tarkastus_PDF"
private const val PDF_MIME = "application/pdf"
private const val MAX_PDF_BYTES = 64L * 1024 * 1024
private val pdfUploadLock = Mutex()

internal fun isSharedPdfRow(name: String, mime: String?, insideCommon: Boolean = false): Boolean {
    if (name.isBlank()) return false
    val normalized = name.lowercase(Locale.ROOT)
    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
        if (insideCommon && " — " in name) return true
        if (name.startsWith(".suite-", true) || name.endsWith(".part", true)) return false
        return !normalized.startsWith("_") &&
            !normalized.endsWith("_sync") && !normalized.endsWith("_workspace") &&
            normalized !in setOf("sync", "shared_v2", "conflicts", "backups", "private backups")
    }
    if (name.startsWith(DrivePdfPublication.PENDING_PREFIX, true) ||
        name.startsWith(".suite-", true) || name.endsWith(".part", true)) return false
    return mime.equals(PDF_MIME, true) || name.endsWith(".pdf", true)
}

internal fun suitePdfPathComponent(value: String?): String? {
    val safe = Normalizer.normalize(value.orEmpty(), Normalizer.Form.NFC)
    val collapsed = buildString {
        var pendingSpace = false
        safe.forEach { raw ->
            val char = if (raw == '/' || raw == '\\' || raw <= '\u001f' || raw == '\u007f') '_' else raw
            if (char.isWhitespace() || Character.isSpaceChar(char)) {
                if (isNotEmpty()) pendingSpace = true
            } else {
                if (pendingSpace) append(' ')
                append(char)
                pendingSpace = false
            }
        }
    }
    val count = collapsed.codePointCount(0, collapsed.length).coerceAtMost(70)
    return collapsed.substring(0, collapsed.offsetByCodePoints(0, count)).trim()
        .takeUnless { it.isEmpty() || it == "." || it == ".." }
}

internal fun suitePdfObjectFolder(customer: String?, site: String?): String? {
    val c = suitePdfPathComponent(customer) ?: return null
    val s = suitePdfPathComponent(site) ?: return null
    return "$c — $s"
}

internal fun suitePdfFolderPath(objectFolder: String?): List<String> =
    listOfNotNull(SUITE_PDF_FOLDER, objectFolder)

internal fun suitePdfName(displayName: String, date: LocalDate = LocalDate.now(),
                          nonce: String = UUID.randomUUID().toString().replace("-", "").take(12)): String {
    val name = displayName.replace(Regex("(?i)\\.pdf$"), "")
        .map { if (it.isISOControl() || it in "/\\:*?\"<>|") '_' else it }.joinToString("")
        .trim(' ', '.').take(52).trim(' ', '.').ifBlank { "Report" }
    return "$name - $date - $nonce.pdf"
}

internal class SuitePdfAccess(private val context: Context, private val tree: Uri, private val uid: String) {
    fun check(write: Boolean = false) {
        PremiumAccess.requireCloud()
        check(FirebaseAuth.getInstance().currentUser?.uid == uid) { "Shared folder account changed" }
        check(context.contentResolver.persistedUriPermissions.any {
            it.uri == tree && it.isReadPermission && (!write || it.isWritePermission)
        }) { "Shared folder permission revoked" }
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = cm?.getNetworkCapabilities(cm.activeNetwork)
        check(capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) { "Internet unavailable" }
    }
}

internal fun selectedPdfRoot(tree: Uri): Uri =
    DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))

private fun Context.documentName(uri: Uri): String? =
    contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
        if (it.moveToFirst()) it.getString(0) else null
    }

// Verify the input header, check the bound session per block,
// impose a size bound, and stream rather than copying a collaborator's PDF into app cache.
internal fun streamSuitePdf(input: InputStream, output: OutputStream?, checkAccess: () -> Unit): ByteArray {
    val digest = MessageDigest.getInstance("SHA-256")
    val header = ByteArray(5)
    var offset = 0
    while (offset < header.size) {
        checkAccess()
        val count = input.read(header, offset, header.size - offset)
        require(count > 0) { "Not a complete PDF" }
        offset += count
    }
    require(header.contentEquals("%PDF-".toByteArray(Charsets.US_ASCII))) { "Not a PDF" }
    digest.update(header)
    output?.write(header)
    val buffer = ByteArray(64 * 1024)
    var total = header.size.toLong()
    while (true) {
        checkAccess()
        val count = input.read(buffer)
        if (count < 0) break
        check(count > 0) { "PDF stream did not advance" }
        total += count
        check(total <= MAX_PDF_BYTES) { "PDF too large" }
        digest.update(buffer, 0, count)
        output?.write(buffer, 0, count)
    }
    checkAccess()
    return digest.digest()
}

internal interface SuitePdfOutput<T> {
    fun stage(): T
    fun write(staged: T): ByteArray
    fun digest(staged: T): ByteArray
    suspend fun exists(name: String): Boolean
    /** Returns false only when the provider explicitly lacks a rename path. */
    fun rename(staged: T, name: String): Boolean
    fun publishCopy(staged: T, name: String, expected: ByteArray)
    fun abandon(staged: T)
}

internal suspend fun <T> publishNewSuitePdf(output: SuitePdfOutput<T>, newName: () -> String): String {
    val staged = output.stage()
    var renamed = false
    try {
        val expected = output.write(staged)
        check(expected.contentEquals(output.digest(staged))) { "PDF checksum mismatch" }
        repeat(5) {
            val name = newName()
            if (!output.exists(name)) {
                renamed = output.rename(staged, name)
                if (!renamed) output.publishCopy(staged, name, expected)
                return name
            }
        }
        error("Unable to select unique name")
    } finally {
        if (!renamed) runCatching { output.abandon(staged) }
    }
}

internal suspend fun <T> withValidatedSuitePdf(
    tempDirectory: File, source: () -> InputStream, checkAccess: () -> Unit,
    afterValidation: suspend (File, ByteArray) -> T,
): T {
    val stagedLocal = File.createTempFile("suite-pdf-", ".part", tempDirectory)
    return try {
        val digest = source().use { input ->
            stagedLocal.outputStream().use { streamSuitePdf(input, it, checkAccess) }
        }
        checkAccess()
        afterValidation(stagedLocal, digest)
    } finally { stagedLocal.delete() }
}

internal suspend fun <T> ensureSharedPdfDirectory(
    existing: suspend () -> T?, create: () -> T?, verified: (T) -> Boolean,
    retryDelay: suspend () -> Unit = { kotlinx.coroutines.delay(600) },
): T {
    existing()?.let { return it }
    val created = create()
    // Drive may return a successful create and an old child listing at the same time.
    // Recheck long enough to expose name collisions before trusting exact returned metadata.
    repeat(5) { attempt ->
        existing()?.let { return it }
        if (attempt < 4) retryDelay()
    }
    return created?.takeIf(verified) ?: error("Unable to open the shared PDF folder")
}

internal suspend fun publishSuitePdf(
    context: Context, tree: Uri, source: Uri, access: SuitePdfAccess, objectFolder: String? = null,
): String =
    pdfUploadLock.withLock {
        access.check(true)
        val resolver = context.contentResolver
        val sourceName = context.documentName(source) ?: "Report.pdf"
        withValidatedSuitePdf(context.cacheDir,
            source = { requireNotNull(resolver.openInputStream(source)) },
            checkAccess = { access.check(true) }) { local, expectedLocal ->
            suspend fun directory(parent: Uri, name: String): Uri {
                suspend fun existing(): Uri? {
                    access.check(true)
                    val matches = readSharedPdfChildren(context, tree, parent, includeAll = true)
                        .filter { it.name == name }.distinctBy { it.uri }
                    check(matches.size <= 1 && matches.all { it.directory }) { "Ambiguous shared PDF folder" }
                    return matches.singleOrNull()?.uri
                }
                return ensureSharedPdfDirectory(existing = ::existing, create = {
                    access.check(true)
                    DocumentsContract.createDocument(resolver, parent, DocumentsContract.Document.MIME_TYPE_DIR, name)
                }, verified = { created ->
                    access.check(true)
                    val inTree = created.authority == tree.authority && runCatching {
                        DocumentsContract.getTreeDocumentId(created) == DocumentsContract.getTreeDocumentId(tree) &&
                            DocumentsContract.getDocumentId(created) != DocumentsContract.getDocumentId(parent)
                    }.getOrDefault(false)
                    inTree && resolver.query(created, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                        DocumentsContract.Document.COLUMN_MIME_TYPE), null, null, null)?.use {
                        it.moveToFirst() && it.getString(0) == name &&
                            it.getString(1) == DocumentsContract.Document.MIME_TYPE_DIR
                    } == true
                })
            }
            var destination = selectedPdfRoot(tree)
            for (folder in suitePdfFolderPath(objectFolder)) destination = directory(destination, folder)
            publishNewSuitePdf(object : SuitePdfOutput<Uri> {
                override fun stage(): Uri {
                    access.check(true)
                    return requireNotNull(DocumentsContract.createDocument(resolver, destination, PDF_MIME,
                        ".suite-" + UUID.randomUUID() + ".pdf"))
                }
                override fun write(staged: Uri): ByteArray {
                    access.check(true)
                    return local.inputStream().use { input ->
                        requireNotNull(resolver.openOutputStream(staged, "wt")).use { out ->
                            streamSuitePdf(input, out) { access.check(true) }.also {
                                check(it.contentEquals(expectedLocal)) { "Local PDF staging checksum mismatch" }
                            }
                        }
                    }
                }
                override fun digest(staged: Uri): ByteArray {
                    access.check(true)
                    return requireNotNull(resolver.openInputStream(staged)).use {
                        streamSuitePdf(it, null) { access.check(true) }
                    }
                }
                override suspend fun exists(name: String): Boolean {
                    access.check(true)
                    return readSharedPdfChildren(context, tree, destination).any { it.name.equals(name, true) }
                }
                override fun rename(staged: Uri, name: String): Boolean {
                    access.check(true)
                    val flagsColumn = DocumentsContract.Document.COLUMN_FLAGS
                    val flags = runCatching {
                        resolver.query(staged, arrayOf(flagsColumn), null, null, null)?.use {
                            if (it.moveToFirst() && !it.isNull(0)) it.getLong(0) else 0L
                        } ?: 0L
                    }.getOrDefault(0L)
                    if (flags and DocumentsContract.Document.FLAG_SUPPORTS_RENAME.toLong() == 0L) return false
                    checkNotNull(DocumentsContract.renameDocument(resolver, staged, name))
                    return true
                }
                override fun publishCopy(staged: Uri, name: String, expected: ByteArray) {
                    access.check(true)
                    // Devices/providers unable to rename still publish via a completely new
                    // document. Never open an existing document URI for writing.
                    val fresh = requireNotNull(DocumentsContract.createDocument(resolver, destination, PDF_MIME, name))
                    check(fresh != staged)
                    var complete = false
                    try {
                        requireNotNull(resolver.openInputStream(staged)).use { input ->
                            requireNotNull(resolver.openOutputStream(fresh, "wt")).use { out ->
                                check(streamSuitePdf(input, out) { access.check(true) }.contentEquals(expected))
                            }
                        }
                        check(digest(fresh).contentEquals(expected)) { "PDF checksum mismatch" }
                        complete = true
                    } finally {
                        if (!complete) runCatching { abandon(fresh) }
                    }
                }
                override fun abandon(staged: Uri) {
                    access.check(true)
                    DocumentsContract.deleteDocument(resolver, staged)
                }
            }) { suitePdfName(sourceName) }
        }
    }

internal fun saveSuitePdf(context: Context, source: Uri, destination: Uri, access: SuitePdfAccess) {
    access.check()
    require(source != destination) { "Cannot replace source PDF" }
    val resolver = context.contentResolver
    requireNotNull(resolver.openInputStream(source)).use { input ->
        requireNotNull(resolver.openOutputStream(destination, "wt")).use { out ->
            streamSuitePdf(input, out) { access.check() }
        }
    }
}
