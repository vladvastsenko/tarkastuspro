package fi.vladi.tarkastuspoytakirja.storage

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.InputStream
import java.security.MessageDigest

/**
 * Shared public archive for both report types.
 * On Android 10+ MediaStore creates Documents/TarkastusPro and its subfolders
 * without asking for broad storage permission.
 */
object SharedDocumentsArchive {
    private const val ROOT = "TarkastusPro"

    /** Create a visible marker on first launch so the user can immediately find the shared folder. */
    fun ensureFolder(context: Context) {
        val preferences = context.getSharedPreferences("shared_documents_archive", Context.MODE_PRIVATE)
        if (preferences.getBoolean("root_folder_created_v1", false)) return
        val marker = File(context.cacheDir, "Kansion_sijainti.txt")
        runCatching {
            marker.writeText("Tarkastuksen raportit ja asetukset tallennetaan tähän kansioon.\\n")
            val created = archiveFile(
                context,
                marker,
                "Asetukset",
                "Kansion_sijainti.txt",
                "text/plain",
                overwrite = false
            )
            if (created != null) preferences.edit().putBoolean("root_folder_created_v1", true).apply()
        }
        marker.delete()
    }

    /**
     * Remove legacy photo copies that earlier versions exported into the public
     * Documents archive. Report photos now remain only in app-private storage.
     */
    fun removeArchivedReportPhotos(context: Context) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/$ROOT/Raportit/Kuvat/%"
                val ids = mutableListOf<Uri>()
                resolver.query(
                    collection,
                    arrayOf(MediaStore.MediaColumns._ID),
                    "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ? AND ${MediaStore.MediaColumns.MIME_TYPE} LIKE ?",
                    arrayOf(relativePath, "image/%"),
                    null
                )?.use { cursor ->
                    val idColumn = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    while (cursor.moveToNext()) {
                        ids += Uri.withAppendedPath(collection, cursor.getLong(idColumn).toString())
                    }
                }
                ids.forEach { resolver.delete(it, null, null) }
            } else {
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    "$ROOT/Raportit/Kuvat"
                )
                directory.walkTopDown()
                    .filter { it.isFile && it.extension.lowercase() in setOf("jpg", "jpeg", "png", "webp", "heic") }
                    .forEach { it.delete() }
            }
        }
    }

    /** Locate an already verified publication without touching the document provider again. */
    fun hasVerifiedPdf(context: Context, directory: String, name: String, expectedSha256: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return false
        val resolver = context.contentResolver
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/$ROOT/${directory.trim('/')}/"
        return resolver.query(collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=? AND ${MediaStore.MediaColumns.IS_PENDING}=0",
            arrayOf(name, relativePath), null)?.use { cursor ->
            (0 until cursor.count).any {
                check(cursor.moveToNext())
                val uri = Uri.withAppendedPath(collection, cursor.getString(0))
                resolver.openInputStream(uri)?.buffered()?.use { input -> sha256(input) } == expectedSha256
            }
        } ?: error("Cannot check PDF archive")
    }

    private fun sha256(input: InputStream): String {
        val hash = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            hash.update(buffer, 0, count)
        }
        return hash.digest().joinToString("") { "%02x".format(it) }
    }

    /** Publish only a new PDF. Never reuse or remove a previously exported entry. */
    @Synchronized
    fun archiveNewPdf(
        context: Context, source: File, directory: String, name: String, expectedSha256: String? = null,
        keepExactName: Boolean = false
    ): Uri? {
        if (!source.isFile || source.length() == 0L) return null
        return runCatching {
            if (expectedSha256 != null) {
                check(source.inputStream().buffered().use(::sha256) == expectedSha256) {
                    "PDF source no longer matches the expected checksum"
                }
            }
            val folder = "$ROOT/${directory.trim('/')}"
            val available = fi.vladi.tarkastuspoytakirja.pdf.PdfFileNames::available
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/$folder/"
                val displayName = available(name) { candidate ->
                    resolver.query(collection, arrayOf(MediaStore.MediaColumns._ID),
                        "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
                        arrayOf(candidate, relativePath), null)?.use { it.moveToFirst() }
                        ?: error("Cannot check PDF archive")
                }
                check(!keepExactName || displayName == name) { "PDF archive path already exists" }
                val uri = resolver.insert(collection, ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }) ?: error("Cannot create PDF archive entry")
                try {
                    val size = resolver.openOutputStream(uri, "w")?.use { out ->
                        source.inputStream().buffered().use { it.copyTo(out) }
                    } ?: error("Cannot open PDF archive entry")
                    check(size == source.length())
                    if (expectedSha256 != null) {
                        check(resolver.openInputStream(uri)?.buffered()?.use(::sha256) == expectedSha256) {
                            "PDF archive destination did not preserve the checked bytes"
                        }
                    }
                    val ready = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                    check(resolver.update(uri, ready, null, null) == 1)
                    uri
                } catch (failure: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw failure
                }
            } else {
                val parent = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), folder)
                check(parent.isDirectory || parent.mkdirs())
                val target = File(parent, available(name) { !File(parent, it).createNewFile() })
                try {
                    target.outputStream().use { out ->
                        check(source.inputStream().buffered().use { it.copyTo(out) } == source.length())
                    }
                    if (expectedSha256 != null) {
                        check(target.inputStream().buffered().use(::sha256) == expectedSha256)
                    }
                    Uri.fromFile(target)
                } catch (failure: Throwable) {
                    target.delete()
                    throw failure
                }
            }
        }.getOrNull()
    }

    fun archiveFile(
        context: Context,
        source: File,
        relativeDirectory: String,
        displayName: String = source.name,
        mimeType: String = mimeTypeFor(displayName),
        overwrite: Boolean = true
    ): Uri? {
        if (!source.isFile || !source.exists()) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                val relativePath = "${Environment.DIRECTORY_DOCUMENTS}/$ROOT/${relativeDirectory.trim('/')}/"
                resolver.query(
                    collection,
                    arrayOf(MediaStore.MediaColumns._ID),
                    "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
                    arrayOf(displayName, relativePath),
                    null
                )?.use { cursor ->
                    if (!overwrite && cursor.moveToFirst()) {
                        return@runCatching Uri.withAppendedPath(collection, cursor.getLong(0).toString())
                    }
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(0)
                        resolver.delete(Uri.withAppendedPath(collection, id.toString()), null, null)
                    }
                }
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = resolver.insert(collection, values) ?: error("Cannot create archive entry")
                try {
                    resolver.openOutputStream(uri, "w")?.use { output ->
                        source.inputStream().buffered().use { input -> input.copyTo(output) }
                    } ?: error("Cannot open archive output")
                    val ready = ContentValues().apply { put(MediaStore.MediaColumns.IS_PENDING, 0) }
                    resolver.update(uri, ready, null, null)
                } catch (error: Throwable) {
                    resolver.delete(uri, null, null)
                    throw error
                }
                uri
            } else {
                val directory = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),
                    "$ROOT/${relativeDirectory.trim('/')}"
                )
                if (!directory.exists() && !directory.mkdirs()) error("Cannot create archive directory")
                val target = File(directory, displayName)
                if (!overwrite && target.exists()) return@runCatching Uri.fromFile(target)
                source.copyTo(target, overwrite = true)
                Uri.fromFile(target)
            }
        }.getOrNull()
    }

    fun archiveText(
        context: Context,
        text: String,
        relativeDirectory: String,
        displayName: String,
        mimeType: String = "application/json"
    ): Uri? {
        val temporary = File(context.cacheDir, "archive_${displayName.hashCode()}_${System.nanoTime()}.tmp")
        return runCatching {
            temporary.writeText(text, Charsets.UTF_8)
            archiveFile(context, temporary, relativeDirectory, displayName, mimeType)
        }.getOrNull().also { temporary.delete() }
    }

    private fun mimeTypeFor(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "pdf" -> "application/pdf"
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        else -> "application/octet-stream"
    }
}
