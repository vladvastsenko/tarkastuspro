package fi.vladi.valvontapoytakirja.cloud

import org.junit.Assert.*
import org.junit.Test
import java.io.ByteArrayOutputStream

class ProSuitePdfTest {
    private val dir = "vnd.android.document/directory"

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

}
