package fi.vladi.valvontapoytakirja.cloud

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.time.LocalDate

class ProSuitePdfTest {
    private val dir = "vnd.android.document/directory"

    @Test fun renamedBackupCannotReachSharedFolderCreation() = runBlocking {
        val temp = java.nio.file.Files.createTempDirectory("shared-pdf-test").toFile()
        try {
            var reached = false
            val result = runCatching {
                withValidatedSuitePdf(temp, { byteArrayOf(80, 75, 3, 4, 0, 0).inputStream() }, {}) { _, _ ->
                    reached = true
                }
            }
            assertTrue(result.isFailure)
            assertFalse(reached)
            assertTrue(temp.listFiles().isNullOrEmpty())
            val data = "%PDF-1.6\nsafe".encodeToByteArray()
            withValidatedSuitePdf(temp, { data.inputStream() }, {}) { file, _ ->
                assertArrayEquals(data, file.readBytes())
            }
            assertTrue(temp.listFiles().isNullOrEmpty())
        } finally { temp.delete() }
    }

    @Test fun delayedDirectoryListingWaitsForTheExactNewObjectFolder() = runBlocking {
        var listed = 0
        var created = 0
        val folder = ensureSharedPdfDirectory(
            existing = { if (++listed >= 3) "object folder" else null },
            create = { created++; "object folder" }, verified = { error("Listing already resolved") },
            retryDelay = {},
        )
        assertEquals("object folder", folder)
        assertEquals(1, created)
    }

    @Test fun laggingListingRequiresExactCreatedFolderMetadata() = runBlocking {
        var verified = false
        assertEquals("exact folder", ensureSharedPdfDirectory<String>(
            existing = { null }, create = { "exact folder" }, verified = { name ->
                verified = true
                name == "exact folder"
            }, retryDelay = {},
        ))
        assertTrue(verified)
        assertTrue(runCatching {
            ensureSharedPdfDirectory<String>(existing = { null }, create = { "provider alias" },
                verified = { false }, retryDelay = {})
        }.isFailure)
    }

    @Test fun objectRouteRequiresTwoRealNames() {
        assertEquals(listOf("Tarkastus_PDF", "Clíent A — Tower _ 3"),
            suitePdfFolderPath(suitePdfObjectFolder(" Cli\u0301ent\u00a0  A ", "Tower / 3")))
        for ((client, site) in listOf("" to "object", "." to "object", "client" to null, "client" to "..")) {
            assertEquals(listOf("Tarkastus_PDF"), suitePdfFolderPath(suitePdfObjectFolder(client, site)))
        }
    }

    @Test fun routeReplacesControlsBeforeCollapsingSpaceAndCapsByCodePoint() {
        assertEquals("_A_B_C_", suitePdfPathComponent("\tA\u007fB\\C\n"))
        assertEquals("A B", suitePdfPathComponent(" A\u2003\u00a0B "))
        assertEquals("😀".repeat(70), suitePdfPathComponent("😀".repeat(72)))
        assertEquals("x".repeat(69), suitePdfPathComponent("x".repeat(69) + " y"))
    }

    @Test fun realObjectFoldersAreNotMistakenForLegacyTechnicalData() {
        assertTrue(isSharedPdfRow("_Клиент — Объект", dir, insideCommon = true))
        assertTrue(isSharedPdfRow("Клиент — объект_sync", dir, insideCommon = true))
        assertFalse(isSharedPdfRow("TarkastusPro_Sync", dir, insideCommon = true))
        assertFalse(isSharedPdfRow("Клиент — объект_sync", dir))
    }


    @Test fun nonemptyFolderRetainsFilesFromOtherAppsButHidesIncompleteOrTechnicalRows() {
        val existing = listOf(
            "Site report.pdf" to "application/octet-stream",
            "Cloud report.pdf" to "application/pdf",
            "Tarkastus_PDF" to dir,
            "TarkastusCloud_PDF" to dir,
            "TarkastusPro_PDF" to dir,
            "TarkastusCloud_Sync" to dir,
            "TarkastusSite_Workspace" to dir,
            "_TEP" to dir, "backup.zip" to "application/zip", "" to null,
            "tarkastus-pdf-upload-test.pdf" to "application/pdf",
            ".suite-test.pdf" to "application/pdf", "unready.part" to "application/pdf"
        )
        assertEquals(listOf("Site report.pdf", "Cloud report.pdf", "Tarkastus_PDF",
            "TarkastusCloud_PDF", "TarkastusPro_PDF"),
            existing.filter { (name, mime) -> isSharedPdfRow(name, mime) }.map { it.first })
    }

    private class Fixture(private val badDigest: Boolean = false, private val canRename: Boolean = true) : SuitePdfOutput<String> {
        val files = mutableMapOf("Site report.pdf" to "foreign original")
        val removed = mutableListOf<String>()
        override fun stage() = "pending"
        override fun write(staged: String): ByteArray {
            files[staged] = "new report"
            return byteArrayOf(1,2)
        }
        override fun digest(staged: String) = if (badDigest) byteArrayOf(3) else byteArrayOf(1,2)
        override suspend fun exists(name: String) = name in files
        override fun rename(staged: String, name: String): Boolean {
            if (!canRename) return false
            check(!files.containsKey(name))
            files[name] = checkNotNull(files.remove(staged))
            return true
        }
        override fun publishCopy(staged: String, name: String, expected: ByteArray) {
            check(!files.containsKey(name) && expected.contentEquals(digest(staged)))
            files[name] = checkNotNull(files[staged])
        }
        override fun abandon(staged: String) { removed += staged; files.remove(staged) }
    }

    @Test fun collisionProducesNewReadableNameWithoutAlteringForeignPdf() = runBlocking {
        val fs = Fixture()
        val names = listOf("Site report.pdf", "Pro report - revision.pdf").iterator()
        assertEquals("Pro report - revision.pdf", publishNewSuitePdf(fs, names::next))
        assertEquals(mapOf("Site report.pdf" to "foreign original", "Pro report - revision.pdf" to "new report"), fs.files)
        assertTrue(fs.removed.isEmpty())
    }

    @Test fun noRenameProviderCanPublishAndKeepEarlierFiles() = runBlocking {
        val fs = Fixture(canRename = false)
        val names = listOf("Site report.pdf", "Pro report - revision.pdf").iterator()
        assertEquals("Pro report - revision.pdf", publishNewSuitePdf(fs, names::next))
        assertEquals(mapOf("Site report.pdf" to "foreign original", "Pro report - revision.pdf" to "new report"), fs.files)
        assertEquals(listOf("pending"), fs.removed)
    }

    @Test fun failedVerificationRemovesOnlyTheNewStagingFile() = runBlocking {
        val fs = Fixture(badDigest = true)
        val result = runCatching { publishNewSuitePdf(fs) { "Site report.pdf" } }
        assertTrue(result.isFailure)
        assertEquals(mapOf("Site report.pdf" to "foreign original"), fs.files)
        assertEquals(listOf("pending"), fs.removed)
    }

    @Test fun pdfTransferRejectsWrongTypeAndChecksPermissionsDuringTransfer() {
        val data = "%PDF-1.6\n".encodeToByteArray() + ByteArray(150_000)
        val destination = ByteArrayOutputStream()
        var checks = 0
        streamSuitePdf(data.inputStream(), destination) { checks++ }
        assertArrayEquals(data, destination.toByteArray())
        assertTrue(checks >= 5)
        val bad = ByteArrayOutputStream()
        assertTrue(runCatching { streamSuitePdf("not PDF".byteInputStream(), bad) {} }.isFailure)
        assertEquals(0, bad.size())
    }

    @Test fun exportedNameKeepsReadableTitleAndStaysDistinct() {
        val day = LocalDate.of(2026, 12, 8)
        val first = suitePdfName("Project / Résumé.pdf", day, "one")
        val next = suitePdfName("Project / Résumé.pdf", day, "two")
        assertEquals("Project _ Résumé - 2026-12-08 - one.pdf", first)
        assertNotEquals(first, next)
    }
}
