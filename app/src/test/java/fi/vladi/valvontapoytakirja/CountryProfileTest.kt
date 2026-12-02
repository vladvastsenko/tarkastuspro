package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.cloud.CloudSyncManager
import fi.vladi.valvontapoytakirja.cloud.writeBackupArchive
import fi.vladi.valvontapoytakirja.cloud.extractBackup
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
class CountryProfileTest {
    @Test fun profilesAreDomainSpecificAndLanguagesIndependent(){
        assertEquals(AppLanguage.supported,countryTranslations.keys)
        countryTranslations.keys.forEach{lang->assertEquals(10,countryWords(lang).size)}
        assertEquals(europeanCountries.size,europeanCountries.distinct().size)
        for(code in listOf("FI","EE","SE","NO","DK","DE","AT","ES","PL","NL","GB","LT","IE","PT","CZ","FR","BE","HU","SK","SI"))for(domain in listOf("fire","waterproofing","moisture")){
            val p=newCountrySnapshot(code,domain)
            assertTrue(p.references.isNotEmpty())
            validateCountryProfile(p,domain)
            assertTrue(p.references.all{domain in it.domains})
        }
        val norway=newCountrySnapshot("NO","waterproofing")
        assertTrue(countrySummary(norway,"ru").any{it.contains("1:50")})
        assertTrue(norway.references.single().notes.keys.containsAll(AppLanguage.supported))
        assertTrue(newCountrySnapshot("LV","waterproofing").references.isEmpty())
        assertTrue(newCountrySnapshot("LV","moisture").references.single().title.contains("envelope"))
        assertTrue(newCountrySnapshot("LV","fire").references.isNotEmpty())
        assertEquals(2,newCountrySnapshot("IE","fire").references.size)
        assertTrue(newCountrySnapshot("LT","waterproofing").references.single().title.contains("floor waterproofing only"))
        assertTrue(newCountrySnapshot("IS","moisture").references.isEmpty())
        for(code in europeanCountries)for(domain in listOf("fire","waterproofing","moisture")){
            val snapshot=newCountrySnapshot(code,domain)
            validateCountryProfile(snapshot,domain)
            assertFalse(permitsFinnishProductCatalog(snapshot) && code!="FI")
            for(lang in AppLanguage.supported)assertTrue(countrySummary(snapshot,lang).isNotEmpty())
        }
        assertTrue(newCountrySnapshot("FR","fire").references.isNotEmpty())
        assertTrue(newCountrySnapshot("FR","waterproofing").references.isNotEmpty())
        assertTrue(newCountrySnapshot("IT","waterproofing").references.isEmpty())
        for(code in listOf("CH","HR")){
            assertTrue(newCountrySnapshot(code,"fire").references.isNotEmpty())
            assertTrue(newCountrySnapshot(code,"moisture").references.isEmpty())
        }
        assertTrue(newCountrySnapshot("SE","waterproofing").references.any{it.kind=="manufacturer"})
        assertTrue(newCountrySnapshot("DE","waterproofing").references.any{it.title.contains("S 1-K PLUS")})
        assertTrue(newCountrySnapshot("DE","fire").references.any{it.title.startsWith("DIBt")})
        assertTrue(newCountrySnapshot("SE","fire").references.any{it.title.startsWith("Sewatek SE")})
        assertTrue(newCountrySnapshot("CH","fire").references.any{it.kind=="manufacturer"})
        assertFalse(newCountrySnapshot("DE","moisture").references.any{it.title.startsWith("DIBt")})
        assertTrue(newCountrySnapshot("IT","fire").references.isNotEmpty())
        assertTrue(newCountrySnapshot("SE","moisture").references.any{it.title.contains("7:2")})
        assertTrue(newCountrySnapshot("PT","waterproofing").references.any{it.title.contains("108/2026")})
        assertTrue(newCountrySnapshot("BE","moisture").references.isNotEmpty())
        assertTrue(newCountrySnapshot("GB","fire").references.all{it.title.contains("England ONLY")})
        assertFalse(permitsFinnishProductCatalog(newCountrySnapshot("EE","waterproofing")))
        assertFalse(permitsFinnishProductCatalog(newCountrySnapshot("","waterproofing")))
        assertTrue(permitsFinnishProductCatalog(newCountrySnapshot("FI","waterproofing")))
        assertTrue(permitsFinnishProductCatalog(null))
        assertFalse(safeCountryReferenceUrl("file:///data/local/test"))
        assertFalse(safeCountryReferenceUrl("intent://invalid"))
    }
    @Test fun changingDefaultCannotRewriteExistingSnapshots(){
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val settings=AppSettings(defaultCountryCode="FI")
        val wet=InspectionReport(countryProfile=newCountrySnapshot(settings.defaultCountryCode,"waterproofing"),pdfLanguage="ru")
        val fire=newFireDocument("fi").copy(countryProfile=newCountrySnapshot(settings.defaultCountryCode,"fire"))
        val moisture=newMoisture("fi").copy(countryProfile=newCountrySnapshot(settings.defaultCountryCode,"moisture"))
        val changed=settings.copy(defaultCountryCode="EE")
        assertEquals("EE",newCountrySnapshot(changed.defaultCountryCode,"fire").countryCode)
        assertEquals("FI",json.decodeFromString<InspectionReport>(json.encodeToString(wet)).countryProfile!!.countryCode)
        assertEquals(fire,json.decodeFromString<CustomDocument>(json.encodeToString(fire)))
        assertEquals(moisture,json.decodeFromString<CustomDocument>(json.encodeToString(moisture)))
        assertNull(json.decodeFromString<InspectionReport>("{}").countryProfile)
        assertEquals("",json.decodeFromString<AppSettings>("{}").defaultCountryCode)
        assertEquals("FI",moistureProjection(moisture.copy(pdfLanguage="ru")).countryProfile!!.countryCode)
        assertEquals("FI",firePdfProjection(fire.copy(pdfLanguage="et")).countryProfile!!.countryCode)
    }
    @Test fun changingReportCountryInvalidatesReviewWithoutErasingMeasurements(){
        val fi=newCountrySnapshot("FI","waterproofing")
        val no=newCountrySnapshot("NO","waterproofing")
        val wet=InspectionReport(countryProfile=fi,inspectionResult="HYVÄKSYTTY",wallDryFilmThicknessMm="0.5",
            wallRequiredMinimumThicknessMm="0.4",signatureImagePath="signature.png")
        val switched=changeValvontaCountry(wet,no)
        assertEquals("0.5",switched.wallDryFilmThicknessMm)
        assertEquals("",switched.wallRequiredMinimumThicknessMm)
        assertEquals("",switched.inspectionResult)
        assertEquals("",switched.signatureImagePath)
        var fire=newFireDocument("fi").copy(countryProfile=newCountrySnapshot("FI","fire"))
        val f=fire.template.sections.last().id
        fire=fire.copy(values=fire.values+mapOf(fireFieldId(f,"result") to "accepted",fireFieldId(f,"depth") to "25"),
            attachments=mapOf("project/signature" to listOf("signature.png")))
        val next=changeFireCountry(fire,newCountrySnapshot("EE","fire"))
        assertEquals("pending",next.values[fireFieldId(f,"result")])
        assertEquals("25",next.values[fireFieldId(f,"depth")])
        assertFalse(next.attachments.containsKey("project/signature"))
        var moisture=newMoisture("fi").copy(countryProfile=newCountrySnapshot("FI","moisture"))
        val id=moistureReadings(moisture,moisturePoints(moisture).single().id).single().id
        moisture=moisture.copy(values=moisture.values+mapOf(moistureId(id,"value") to "87.5",moistureId(id,"reviewed") to "yes",moistureId(id,"limit") to "90"))
        val result=changeMoistureCountry(moisture,newCountrySnapshot("SE","moisture"))
        assertEquals("87.5",moistureValue(result,id,"value"))
        assertEquals("",moistureValue(result,id,"reviewed"))
        assertEquals("",moistureValue(result,id,"limit"))
    }
    @Test fun zipAndDriveKeepVersionedReferenceSnapshot(){
        val temp=java.nio.file.Files.createTempDirectory("country-snapshot").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restore").apply{mkdirs()}
            val store=CustomStore(File(root,"custom_reports"))
            val moisture=newMoisture("fi").copy(countryProfile=newCountrySnapshot("DK","moisture"))
            val fire=newFireDocument("fi").copy(countryProfile=newCountrySnapshot("NO","fire"))
            store.saveDocument(moisture);store.saveDocument(fire)
            assertEquals(2,CloudSyncManager.referencedCustomPaths(root).size)
            val zip=File(temp,"data.zip");writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            validateStagedMoistureReports(restored);validateStagedFireReports(restored)
            val docs=CustomStore(File(restored,"custom_reports")).load().documents.associateBy{it.id}
            assertEquals(moisture,docs[moisture.id])
            assertEquals(fire,docs[fire.id])
        }finally{temp.deleteRecursively()}
    }
    @Test fun previousCatalogVersionRemainsInSerializedReportUntilExplicitUpdate(){
        val old=CountryProfileSnapshot("NO","2026-01-01.1",listOf(CountryReference("Old source","https://www.dibk.no/",listOf("waterproofing"))))
        val wet=InspectionReport(countryProfile=old,wallDryFilmThicknessMm="0.5")
        val json=Json{ignoreUnknownKeys=true}
        val restored=json.decodeFromString<InspectionReport>(json.encodeToString(wet))
        assertEquals(old,restored.countryProfile)
        assertFalse(countrySummary(old,"fi").any{it.contains("1:50")})
        val updated=changeValvontaCountry(restored,newCountrySnapshot("NO","waterproofing"))
        assertEquals(COUNTRY_PROFILE_VERSION,updated.countryProfile!!.version)
        assertEquals("0.5",updated.wallDryFilmThicknessMm)
        assertNotEquals(old,updated.countryProfile)
    }
}
