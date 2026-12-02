package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import org.junit.Assert.*
import fi.vladi.valvontapoytakirja.cloud.CloudSyncManager
import fi.vladi.valvontapoytakirja.cloud.writeBackupArchive
import fi.vladi.valvontapoytakirja.cloud.extractBackup
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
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
    @Test fun templateDoesNotCopySiteMeasurementsApprovalOrSignature() {
        val d = newFireDocument("en")
        val id = d.template.sections.last().id
        val photo = "${UUID.randomUUID()}.png"
        val edited = d.copy(values=d.values+mapOf("project/site" to "Private site",fireFieldId(id,"location") to "A1",
            fireFieldId(id,"manufacturer") to "Hilti",fireFieldId(id,"product") to "CFS-C P",
            fireFieldId(id,"depth") to "40",fireFieldId(id,"result") to "accepted"),
            attachments=mapOf("project/signature" to listOf(photo)))
        val template=makeFireTemplate(edited,"Example")
        val result=newFireFromTemplate(template,"fi")
        val newId=result.template.sections.last().id
        assertNotEquals(id,newId)
        assertEquals("Hilti",result.values[fireFieldId(newId,"manufacturer")])
        assertEquals("CFS-C P",result.values[fireFieldId(newId,"product")])
        assertEquals("pending",result.values[fireFieldId(newId,"result")])
        assertNull(result.values[fireFieldId(newId,"depth")])
        assertNull(result.values["project/site"])
        assertTrue(result.attachments.isEmpty())
        assertTrue(result.planPages.isEmpty())
        val changed=updateFireField(edited,id,"manufacturer","Sewatek")
        assertNull(changed.values[fireFieldId(id,"product")])
        assertEquals("pending",changed.values[fireFieldId(id,"result")])
    }
    @Test fun archiveAndDriveReferenceContractIncludeFireReportPhotosAndPlans() {
        val temp=createTempDir(prefix="palokatko-backup")
        try {
            val root=File(temp,"files").apply { mkdirs() }
            val store=CustomStore(File(root,"custom_reports"))
            val d=newFireDocument("en")
            val entry=d.template.sections.last().id
            val photo="${UUID.randomUUID()}.png"
            val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
            val attached=withFirePin(withFirePages(d,listOf(page)),entry,page.pin(.2f,.3f))
                .copy(attachments=mapOf(fireFieldId(entry,"before") to listOf(photo)))
            store.saveDocument(attached)
            store.image(photo).writeBytes(byteArrayOf(1,2,3))
            val planFile=File(root,"custom_reports/${d.id}/plans/${page.snapshotName}")
            planFile.parentFile?.mkdirs()
            planFile.writeBytes(byteArrayOf(4,5,6))
            val hash=MessageDigest.getInstance("SHA-256").digest(d.id.toByteArray()).joinToString("") { "%02x".format(it.toInt() and 255) }
            val refs=CloudSyncManager.customReferences("custom_reports/records/d-$hash.json",Json.encodeToString(attached).encodeToByteArray())
            assertEquals(setOf("custom_reports/$photo","custom_reports/${d.id}/plans/${page.snapshotName}"),refs)
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip)
            val restored=File(temp,"restored").apply { mkdirs() }
            zip.inputStream().use { extractBackup(it,restored) }
            assertEquals(attached,CustomStore(File(restored,"custom_reports")).load().documents.single())
            assertArrayEquals(planFile.readBytes(),File(restored,"custom_reports/${d.id}/plans/${page.snapshotName}").readBytes())
            assertArrayEquals(store.image(photo).readBytes(),File(restored,"custom_reports/$photo").readBytes())
        } finally { temp.deleteRecursively() }
    }
}
