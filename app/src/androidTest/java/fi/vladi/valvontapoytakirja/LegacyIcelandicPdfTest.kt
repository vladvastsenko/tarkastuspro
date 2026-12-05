package fi.vladi.valvontapoytakirja

import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LegacyIcelandicPdfTest {
    @Test
    @SdkSuppress(minSdkVersion = 35)
    fun legacyLibraryKeepsIcelandicWhenReopenedAndRendered() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = File(context.cacheDir, "legacy-library-${UUID.randomUUID()}")
        check(root.mkdir())
        try {
            File(root, "library.json").writeText(
                """{
                    "documents": [{
                        "id": "archived-report",
                        "template": {
                            "id": "original-template",
                            "title": "Site 43",
                            "sections": [{"fields": [{"id": "note", "kind": "TEXT"}]}]
                        },
                        "values": {"note": "Inspection 731"},
                        "pdfLanguage": "is",
                        "useSharedSettings": false
                    }]
                }""".trimIndent()
            )
            assertEquals("archived-report", CustomStore(root).load().documents.single().id)
            val store = CustomStore(root)
            val reopened = store.load().documents.single()
            assertEquals("is", reopened.pdfLanguage)

            val pdf = generateCustomPdfFile(context, store, reopened)
            try {
                val descriptor = ParcelFileDescriptor.open(pdf, ParcelFileDescriptor.MODE_READ_ONLY)
                PdfRenderer(descriptor).use { renderer ->
                    assertEquals(1, renderer.pageCount)
                    renderer.openPage(0).use { page ->
                        val text = page.textContents.joinToString(" ") { it.text }
                        assertTrue(text, text.contains("Texti"))
                        assertTrue(text, text.contains("Inspection 731"))
                    }
                }
            } finally {
                pdf.delete()
            }
        } finally {
            root.deleteRecursively()
        }
    }
}
