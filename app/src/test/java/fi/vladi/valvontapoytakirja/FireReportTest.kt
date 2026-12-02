package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.util.UUID

@RunWith(RobolectricTestRunner::class)
class FireReportTest {
    @Test fun allLanguagesHaveEveryFieldAndPdfProjectionUsesPdfLanguage() {
        assertEquals(AppLanguage.supported, fireTranslations.keys)
        fireTranslations.keys.forEach { lang ->
            assertEquals(fireLabelKeys.size,fireLabels(lang).size)
            assertTrue(fireLabels(lang).values.all(String::isNotBlank))
        }
        val d = newFireDocument("fi").copy(pdfLanguage="ru")
        val p = firePdfProjection(d)
        assertEquals(fireText("ru","title"),p.template.title)
        val entry = d.template.sections.last()
        assertEquals(fireText("ru","pending"),p.values[fireFieldId(entry.id,"result")])
        assertEquals("pending",d.values[fireFieldId(entry.id,"result")])
    }
    @Test fun reportsRoundTripAndDoNotMixWithGeneralDocuments() {
        val root = createTempDir(prefix="palokatko-test")
        try {
            val store = CustomStore(root)
            val d = addFireEntry(newFireDocument("fi"),"fi")
            store.saveDocument(d)
            store.saveDocument(CustomDocument())
            assertEquals(listOf(d),store.load().documents.filter(::isFireDocument))
            val removed = deleteFireEntry(d,d.template.sections.last().id)
            assertEquals(2,removed.template.sections.size)
        } finally { root.deleteRecursively() }
    }
    @Test fun acceptanceRequiresEvidenceAndRemovingPageClearsPin() {
        val d = newFireDocument("en")
        val id = d.template.sections.last().id
        assertTrue(missingFireEvidence(d.copy(values=d.values+(fireFieldId(id,"result") to "accepted"))))
        assertFalse(missingFireEvidence(d))
        val page = ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
        val marked = withFirePin(withFirePages(d,listOf(page)),id,page.pin(0.25f,0.5f))
        assertEquals(1,firePins(marked).size)
        assertTrue(firePins(withFirePages(marked,emptyList())).isEmpty())
        assertTrue(fireManufacturers.getValue("Bison").isEmpty())
    }
}
