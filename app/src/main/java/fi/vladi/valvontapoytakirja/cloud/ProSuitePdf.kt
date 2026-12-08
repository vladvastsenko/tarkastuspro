package fi.vladi.valvontapoytakirja.cloud

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.DocumentsContract
import com.google.firebase.auth.FirebaseAuth
import fi.vladi.valvontapoytakirja.PremiumAccess
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Locale

internal const val SUITE_PDF_FOLDER = "Tarkastus_PDF"
private const val PDF_MIME = "application/pdf"
private const val MAX_PDF_BYTES = 64L * 1024 * 1024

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

internal class SuitePdfAccess(private val context: Context, private val tree: Uri, private val uid: String) {
    fun check() {
        PremiumAccess.requireCloud()
        check(FirebaseAuth.getInstance().currentUser?.uid == uid) { "Shared folder account changed" }
        check(context.contentResolver.persistedUriPermissions.any {
            it.uri == tree && it.isReadPermission
        }) { "Shared folder permission revoked" }
        val cm = context.getSystemService(ConnectivityManager::class.java)
        val capabilities = cm?.getNetworkCapabilities(cm.activeNetwork)
        check(capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) { "Internet unavailable" }
    }
}

internal fun selectedPdfRoot(tree: Uri): Uri =
    DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))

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

internal fun saveSuitePdf(context: Context, source: Uri, destination: Uri, access: SuitePdfAccess) {
    access.check()
    require(source != destination && (source.authority != destination.authority ||
        runCatching { DocumentsContract.getDocumentId(source) != DocumentsContract.getDocumentId(destination) }
            .getOrDefault(false))) { "Cannot replace source PDF" }
    val resolver = context.contentResolver
    requireNotNull(resolver.openInputStream(source)).use { input ->
        requireNotNull(resolver.openOutputStream(destination, "wt")).use { out ->
            streamSuitePdf(input, out) { access.check() }
        }
    }
}
