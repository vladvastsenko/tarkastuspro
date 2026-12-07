package fi.vladi.valvontapoytakirja

import android.content.ContentUris
import android.content.Context
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.provider.MediaStore
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import fi.vladi.valvontapoytakirja.cloud.PdfArchiveSyncManager
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProInboundPdfAndroidTest {
    @Test fun failedAndValidIncomingRevisionsDoNotReplaceLocalPdfAndAreIdempotent() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val fixture = "sync-test-${UUID.randomUUID()}"
        val localDir = "Raportit/PDF/$fixture"
        val revisionDir = "${PdfArchiveSyncManager.INCOMING_VERSIONS_DIRECTORY}/$fixture"
        val title = "Building A.pdf"
        val old = pdf("Local revision")
        val incoming = pdf("Drive revision")
        val checksum = sha256(incoming)
        val localSource = File.createTempFile("pro-local-fixture-", ".pdf", context.cacheDir)
        try {
            localSource.writeBytes(old)
            val original = requireNotNull(SharedDocumentsArchive.archiveNewPdf(context, localSource, localDir, title))
            val path = "$localDir/$title"
            val broken = runCatching {
                PdfArchiveSyncManager.archiveInboundPdf(context, path, checksum, revision = true) {
                    object : InputStream() {
                        override fun read(): Int = throw IOException("Drive disconnected")
                    }
                }
            }
            assertTrue(broken.isFailure)
            val corrupt = runCatching {
                PdfArchiveSyncManager.archiveInboundPdf(context, path, checksum, revision = true) {
                    incoming.copyOf(20).inputStream()
                }
            }
            assertTrue(corrupt.isFailure)
            assertTrue(list(context, revisionDir).isEmpty())
            assertArrayEquals(old, read(context, original))
            assertTrue(PdfArchiveSyncManager.archiveInboundPdf(context, path, checksum, revision = true) {
                incoming.inputStream()
            })
            assertFalse(PdfArchiveSyncManager.archiveInboundPdf(context, path, checksum, revision = true) {
                throw AssertionError("A published Drive revision must not be downloaded twice")
            })
            assertArrayEquals(incoming, read(context, list(context, revisionDir).single()))
            assertEquals(listOf(original), list(context, localDir))
            assertArrayEquals(old, read(context, original))

            assertTrue(PdfArchiveSyncManager.archiveInboundPdf(
                context, "$localDir/New report.pdf", checksum, revision = false
            ) { incoming.inputStream() })
            val newEntry = list(context, localDir).first { it != original }
            assertArrayEquals(incoming, read(context, newEntry))
        } finally {
            localSource.delete()
            (list(context, localDir) + list(context, revisionDir)).forEach { context.contentResolver.delete(it, null, null) }
        }
    }

    private fun list(context: Context, relativeDir: String): List<Uri> {
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        return requireNotNull(context.contentResolver.query(collection, arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.RELATIVE_PATH}=?", arrayOf("Documents/TarkastusPro/$relativeDir/"), null)).use { cursor ->
            buildList { while (cursor.moveToNext()) add(ContentUris.withAppendedId(collection, cursor.getLong(0))) }
        }
    }

    private fun read(context: Context, uri: Uri): ByteArray =
        requireNotNull(context.contentResolver.openInputStream(uri)).use { it.readBytes() }

    private fun sha256(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256")
        .digest(bytes).joinToString("") { "%02x".format(it) }

    private fun pdf(label: String): ByteArray = ByteArrayOutputStream().use { output ->
        val document = PdfDocument()
        try {
            val page = document.startPage(PdfDocument.PageInfo.Builder(100, 100, 1).create())
            page.canvas.drawText(label, 10f, 20f, android.graphics.Paint())
            document.finishPage(page)
            document.writeTo(output)
        } finally {
            document.close()
        }
        output.toByteArray()
    }
}
