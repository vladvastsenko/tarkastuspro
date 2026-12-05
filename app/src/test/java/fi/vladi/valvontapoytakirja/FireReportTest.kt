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
        assertEquals(AppLanguage.supported+"nl", fireTranslations.keys+pendingFireTranslations.keys)
        AppLanguage.supported.forEach { lang ->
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
    @Test fun stableNumbersAndLegacyMigration() {
        var d=addFireEntry(newFireDocument("fi"),"fi")
        val first=d.template.sections[1].id
        val second=d.template.sections[2].id
        assertEquals(1,fireNumber(d,first))
        assertEquals(2,fireNumber(d,second))
        val legacy=d.copy(values=d.values.filterKeys { !it.endsWith("/number") && it != "project/nextNumber" },
            template=d.template.copy(sections=d.template.sections.map { section ->
                section.copy(fields=section.fields.filter { fireFieldKey(it) != "requiredEi" })
            }))
        val migrated=normalizeFireDocument(legacy,"fi")
        assertTrue(migrated.template.sections.last().fields.any { fireFieldKey(it) == "requiredEi" })
        assertEquals(2,fireNumber(migrated,second))
        d=addFireEntry(deleteFireEntry(migrated,first),"fi")
        assertEquals(2,fireNumber(d,second))
        assertEquals(3,fireNumber(d,d.template.sections.last().id))
        assertEquals(2,firePdfProjection(d).template.sections[1].title.substringAfter("#").toInt())
    }
    @Test fun changedEvidenceCannotRetainApprovalOrSignature() {
        val d=newFireDocument("en")
        val id=d.template.sections.last().id
        val signature="${UUID.randomUUID()}.png"
        val signed=d.copy(values=d.values+mapOf(fireFieldId(id,"result") to "accepted",
            fireFieldId(id,"manufacturer") to "Hilti",fireFieldId(id,"product") to "CFS-C P",
            fireFieldId(id,"eta") to "old reference",fireFieldId(id,"documentedEi") to "EI 60"),
            attachments=mapOf("project/signature" to listOf(signature)))
        val changed=reviseFireDocument(signed,updateFireField(signed,id,"product","CFS-C EL"))
        assertNull(changed.values[fireFieldId(id,"eta")])
        assertNull(changed.values[fireFieldId(id,"documentedEi")])
        assertEquals("pending",changed.values[fireFieldId(id,"result")])
        assertFalse(changed.attachments.containsKey("project/signature"))
        val photoChange=reviseFireDocument(signed,signed.copy(attachments=signed.attachments+
            (fireFieldId(id,"after") to listOf("${UUID.randomUUID()}.png"))))
        assertEquals("pending",photoChange.values[fireFieldId(id,"result")])
        assertFalse(photoChange.attachments.containsKey("project/signature"))
        val siteChange=reviseFireDocument(signed,updateFireField(signed,"project","site","New site"))
        assertEquals("pending",siteChange.values[fireFieldId(id,"result")])
        val translated=reviseFireDocument(signed,signed.copy(pdfLanguage="fi"))
        assertEquals(signed.attachments,translated.attachments)
    }
    @Test fun syncRejectsInvalidFirestopReferences() {
        val d=newFireDocument("en")
        val id=d.template.sections.last().id
        validateFireReferences(d)
        val invalid=d.copy(values=d.values+(fireFieldId(id,"pin") to "not a pin"))
        assertThrows(IllegalArgumentException::class.java) { validateFireReferences(invalid) }
        val invalidPhoto=d.copy(attachments=mapOf("unrelated" to listOf("${UUID.randomUUID()}.png")))
        assertThrows(IllegalArgumentException::class.java) { validateFireReferences(invalidPhoto) }
        val duplicate=addFireEntry(d,"en")
        val last=duplicate.template.sections.last().id
        assertThrows(IllegalArgumentException::class.java) {
            validateFireReferences(duplicate.copy(values=duplicate.values+(fireFieldId(last,"number") to "1")))
        }
    }
    @Test fun etaLinksAreReferencesAndEiContradictionsAreFlagged() {
        assertTrue(fireCatalogReferences("Sewatek","SWT-105").single().title.contains("2026-06-04"))
        assertTrue(fireCatalogReferences("Bison","Fireplace sealant").isEmpty())
        val d=newFireDocument("en")
        val id=d.template.sections.last().id
        val values=mapOf("manufacturer" to "Soudal","product" to "Firecryl FR","eta" to "ETA 13/0335",
            "requiredEi" to "EI 90","documentedEi" to "EI 60 U/C").mapKeys { fireFieldId(id,it.key) }
        val test=d.copy(values=d.values+values)
        val issues=fireEvidenceIssues(test,id)
        assertTrue("linearEta" in issues)
        assertTrue("eiBelow" in issues)
        assertTrue("etaDetail" in issues)
    }
    @Test fun signatureIsLastAndPhotoLabelsIdentifyThePassage() {
        val d=newFireDocument("en")
        val projection=firePdfProjection(d)
        assertEquals("final-signature",projection.template.sections.last().id)
        assertFalse(projection.template.sections.first().fields.any { fireFieldKey(it)=="signature" })
        assertTrue(projection.template.sections[1].fields.single { fireFieldKey(it)=="before" }.label.contains("#1"))
    }
    @Test fun catalogReferencesDistinguishTransitionCollarsAndLinearJoints() {
        assertTrue(fireCatalogReferences("Sewatek","Muunnosmansetti").any { it.title.contains("24/0670") })
        assertFalse(fireCatalogReferences("Sewatek","Muunnosmansetti").any { it.title.contains("20/0260") })
        assertTrue(fireCatalogReferences("Hilti","CFS-C EL").single().title.contains("14/0085"))
        assertTrue(fireCatalogReferences("Hilti","CFS-W SG").single().title.contains("10/0405"))
        val d=newFireDocument("en")
        val id=d.template.sections.last().id
        val invalid=d.copy(values=d.values+(fireFieldId(id,"eta") to "ETA 10/0389"))
        assertTrue("linearEta" in fireEvidenceIssues(invalid,id))
    }
    @Test fun searchAndDuplicateDoNotCopyObservationsOrRenumber() {
        val d=newFireDocument("en")
        val id=d.template.sections.last().id
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
        val edited=withFirePin(withFirePages(d,listOf(page)),id,page.pin(.3f,.6f)).let {
            it.copy(values=it.values+mapOf(fireFieldId(id,"location") to "Room A42",
                fireFieldId(id,"drawingId") to "PK-9",fireFieldId(id,"manufacturer") to "Hilti",
                fireFieldId(id,"product") to "CFS-C EL",fireFieldId(id,"etaDetail") to "Annex A",
                fireFieldId(id,"depth") to "35",fireFieldId(id,"result") to "accepted"),
                attachments=mapOf(fireFieldId(id,"before") to listOf("${UUID.randomUUID()}.png")))
        }
        val copy=duplicateFireEntry(edited,id,"en")
        val newId=copy.template.sections.last().id
        assertEquals(2,fireNumber(copy,newId))
        assertEquals("CFS-C EL",copy.values[fireFieldId(newId,"product")])
        assertEquals("Annex A",copy.values[fireFieldId(newId,"etaDetail")])
        assertEquals("pending",copy.values[fireFieldId(newId,"result")])
        assertNull(copy.values[fireFieldId(newId,"location")])
        assertNull(copy.values[fireFieldId(newId,"depth")])
        assertNull(firePin(copy,newId))
        assertNull(copy.attachments[fireFieldId(newId,"before")])
        assertEquals(listOf(id),matchingFireEntries(copy,"a42").map { it.id })
        assertEquals(listOf(id),matchingFireEntries(copy,"PK-9").map { it.id })
        assertEquals(listOf(newId),matchingFireEntries(copy,"#2","pending").map { it.id })
    }
    @Test fun manyEntriesRemainSearchableAndPlanLegendUsesPdfLanguage() {
        var d=newFireDocument("fi")
        repeat(24) { d=addFireEntry(d,"fi") }
        val id=d.template.sections.last().id
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
        val other=ReportPlanPage("${UUID.randomUUID()}_1.png","Plan",1)
        d=withFirePin(withFirePages(d,listOf(page,other)),id,page.pin(.1f,.9f))
        d=d.copy(values=d.values+mapOf(fireFieldId(id,"location") to "A25",
            fireFieldId(id,"drawingId") to "PK25",fireFieldId(id,"result") to "rejected"),pdfLanguage="ru")
        d=deleteFireEntry(d,d.template.sections[1].id)
        assertEquals(25,fireNumber(d,id))
        assertEquals(listOf(id),matchingFireEntries(d,"#25","rejected").map { it.id })
        val projected=firePdfProjection(d)
        val legend=firePlanLegend(projected,page.snapshotName,"ru").single()
        assertTrue(legend.contains("#25"))
        assertTrue(legend.contains("PK25"))
        assertTrue(legend.contains("A25"))
        assertTrue(legend.contains(fireText("ru","rejected")))
        assertTrue(firePlanLegend(projected,other.snapshotName,"ru").isEmpty())
    }
}
