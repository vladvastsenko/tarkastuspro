package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.MaterialEntry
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
        assertEquals(AppLanguage.supported,countryTranslations.keys+pendingCountryTranslations.keys)
        AppLanguage.supported.forEach{lang->assertEquals(10,countryWords(lang).size)}
        assertEquals(europeanCountries.size,europeanCountries.distinct().size)
        for(code in listOf("FI","EE","SE","NO","DK","DE","AT","ES","PL","NL","GB","LT","IE","PT","CZ","FR","BE","HU","SK","SI","IS"))for(domain in listOf("fire","waterproofing","moisture")){
            val p=newCountrySnapshot(code,domain)
            assertTrue(p.references.isNotEmpty())
            validateCountryProfile(p,domain)
            assertTrue(p.references.all{domain in it.domains})
        }
        val norway=newCountrySnapshot("NO","waterproofing")
        assertTrue(countrySummary(norway,"ru").any{it.contains("1:50")})
        assertTrue(norway.references.single{it.title.contains("TEK17 § 13-15")}.notes.keys.containsAll(AppLanguage.supported))
        assertTrue(newCountrySnapshot("LV","waterproofing").references.any{it.title.startsWith("LBN 221-15")})
        assertTrue(newCountrySnapshot("LV","moisture").references.single{it.kind=="regulation"}.title.contains("envelope"))
        assertTrue(newCountrySnapshot("LV","moisture").references.any{it.url==LATVIAN_FIBERGUM && it.kind=="manufacturer"})
        assertTrue(newCountrySnapshot("LV","fire").references.isNotEmpty())
        assertEquals(2,newCountrySnapshot("IE","fire").references.size)
        assertTrue(newCountrySnapshot("LT","waterproofing").references.single{it.kind=="regulation"}.title.contains("floor waterproofing only"))
        assertTrue(newCountrySnapshot("IS","moisture").references.isNotEmpty())
        assertTrue(newCountrySnapshot("GR","fire").references.isNotEmpty())
        assertTrue(newCountrySnapshot("GR","moisture").references.isEmpty())
        assertTrue(newCountrySnapshot("BG","waterproofing").references.isNotEmpty())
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
        assertEquals(setOf("England","Scotland","Wales","Northern Ireland"),newCountrySnapshot("GB","fire").references.map{it.title.substringBefore(" ONLY")}.toSet())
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

    @Test fun swedishMaterialCatalogPreservesRolesAndHistoricalData(){
        val se=newCountrySnapshot("SE","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",manufacturer="Kiilto",productName=swedishFoils.first(),surface="Seinä")
        val mount=MaterialEntry(category=LOCAL_FOIL_ADHESIVE,manufacturer="Kiilto",productName="Kiilto M1000 ECO")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val seam=MaterialEntry(category="Läpivientien tiivistysmassa")
        val rows=listOf(membrane,mount,primer,seam)
        assertEquals(swedishFoils+SWEDISH_SCHOENOX_WSF,localWetOptions(se,rows,membrane))
        assertTrue(localWetOptions(se,rows,primer).isEmpty())
        assertFalse("Kiilto M1000 ECO" in localWetOptions(se,rows,seam))
        assertFalse("Kiilto K2" in localWetOptions(se,rows,seam))
        assertTrue("Kiilto KeraSeal" in localWetOptions(se,rows,seam))
        val primed=mount.copy(productName="Kiilto Pro KeraSafe Foil Attach")
        assertTrue("Kiilto PrimerOne" in localWetOptions(se,listOf(membrane,primed,primer,seam),primer))
        val selectedPrimer=primer.copy(manufacturer="Kiilto",productName="Kiilto PrimerOne")
        assertFalse("Kiilto M1000 ECO" in localWetOptions(se,listOf(membrane,mount,selectedPrimer,seam),mount))
        val report=InspectionReport(countryProfile=se,materials=listOf(membrane.copy(localCatalogSource=localWetSource(membrane.productName)),mount,selectedPrimer),
            inspectionResult="HYVÄKSYTTY",wallRequiredMinimumThicknessMm="0.5",wallDryFilmThicknessMm="0.6")
        assertTrue(localWetReviewNeeded(report))
        val revised=changeLocalWetMaterials(report,listOf(membrane,primed,selectedPrimer))
        assertFalse(localWetReviewNeeded(revised))
        assertEquals("",revised.inspectionResult)
        assertEquals("",revised.wallRequiredMinimumThicknessMm)
        assertEquals("0.6",revised.wallDryFilmThicknessMm)
        assertTrue(localWetOptions(newCountrySnapshot("FI","waterproofing"),rows,primer).isEmpty())
        assertTrue(localWetOptions(se.copy(references=emptyList()),rows,seam).isEmpty())
        assertEquals(4,localFireProducts(newCountrySnapshot("SE","fire"))["Sewatek"]!!.size)
        assertNull(localFireSource(newCountrySnapshot("FI","fire"),"Sewatek","D2-40"))
        assertEquals(SWEDISH_D2_GUIDE,localFireSource(newCountrySnapshot("SE","fire"),"Sewatek","D2-40"))
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        assertEquals(report,json.decodeFromString<InspectionReport>(json.encodeToString(report)))
        val temp=java.nio.file.Files.createTempDirectory("local-material-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip)
            extractBackup(zip.inputStream(),restored)
            val imported=json.decodeFromString<InspectionReport>(File(restored,path).readText())
            assertEquals(report,imported)
            assertEquals(report.materials.first().localCatalogSource,imported.materials.first().localCatalogSource)
        }finally{temp.deleteRecursively()}
        assertEquals("",json.decodeFromString<MaterialEntry>("""{"category":"Vedeneriste"}""").localCatalogSource)
        val changedCountry=changeValvontaCountry(report,newCountrySnapshot("NO","waterproofing"))
        assertEquals(report.materials,changedCountry.materials)
        assertTrue(AppLanguage.supported.all{localFoilLabel(it).isNotBlank() && localWetReviewNotice(it).isNotBlank()})
    }

    @Test fun germanCatalogUsesSurfaceAndSystemSpecificChoices(){
        val de=newCountrySnapshot("DE","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="ARDEX",productName=germanS1.first())
        val floor=MaterialEntry(category="Vedeneriste",surface="Lattia",manufacturer="ARDEX",productName=GERMAN_S7_NAME)
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        assertEquals("ARDEX",localWetManufacturer(de))
        assertTrue(germanS1.first() in localWetOptions(de,listOf(wall,floor),wall))
        assertFalse(germanS1.first() in localWetOptions(de,listOf(wall,floor),floor))
        assertTrue(GERMAN_S7_NAME in localWetOptions(de,listOf(wall,floor),floor))
        val shared=localWetOptions(de,listOf(wall,floor,glue),glue)
        assertTrue("ARDEX X 77" in shared)
        assertFalse("ARDEX X 77 W" in shared)
        assertFalse("ARDEX X 80 W" in shared)
        assertFalse(GERMAN_S7_NAME in shared)
        assertTrue("ARDEX X 77 W" in localWetOptions(de,listOf(wall,glue),glue))
        assertTrue("ARDEX X 80 W" in localWetOptions(de,listOf(floor,glue),glue))
        assertTrue(localWetOptions(de,listOf(wall,drain),drain).isEmpty())
        assertTrue("ARDEX SK-G" in localWetOptions(de,listOf(floor,drain),drain))
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=de,materials=listOf(wall,floor))))
        val wrongFloor=floor.copy(productName=germanS1.first())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=de,materials=listOf(wrongFloor))))
        assertTrue(localWetOptions(de,listOf(wrongFloor,glue),glue).isEmpty())
        assertTrue(localWetOptions(de.copy(references=emptyList()),listOf(wall),wall).isEmpty())
        assertTrue(localWetSource(de,wall.productName).contains(GERMAN_ARDEX_S1))
        assertFalse(localWetSource(de,wall.productName).contains(SWEDISH_FOIL_GUIDE))
        assertEquals(8,localFireProducts(newCountrySnapshot("DE","fire"))["Hilti"]!!.size)
        assertEquals(GERMAN_HILTI,localFireSource(newCountrySnapshot("DE","fire"),"Hilti","CFS-C EL"))
        assertNull(localFireSource(newCountrySnapshot("SE","fire"),"Hilti","CFS-C EL"))
        assertEquals(2,localCmProtocols(newCountrySnapshot("DE","moisture"),"carbide","cmPct").size)
        assertTrue(localCmProtocols(newCountrySnapshot("DE","moisture"),"borehole","rh").isEmpty())
        assertTrue(localCmProtocols(newCountrySnapshot("SE","moisture"),"carbide","cmPct").isEmpty())
        for(ref in de.references.filter{it.url in listOf(GERMAN_ARDEX_S1,GERMAN_ARDEX_S7)})assertTrue(ref.notes.keys.containsAll(AppLanguage.supported))
    }

    @Test fun estonianFibergumCatalogIsIndependentOfFinnishAndSwedishSystems(){
        val ee=newCountrySnapshot("EE","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Kiilto",productName=ESTONIAN_FIBERGUM_NAME)
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        assertTrue(hasEstonianWetCatalog(ee))
        assertEquals(listOf(ESTONIAN_FIBERGUM_NAME,ESTONIAN_KERAMIX_NAME),localWetOptions(ee,listOf(membrane),membrane))
        assertEquals(listOf("Kiilto Pro Fibergum Primer"),localWetOptions(ee,listOf(membrane,primer),primer))
        assertTrue(localWetOptions(ee,listOf(membrane,drain),drain).isEmpty())
        assertEquals(2,localWetOptions(ee,listOf(membrane.copy(surface="Lattia"),drain),drain).size)
        assertTrue(localWetOptions(ee,listOf(membrane.copy(productName="Kiilto KeraSafe+"),primer),primer).isEmpty())
        assertTrue(localWetSource(ee,membrane.productName).contains(ESTONIAN_FIBERGUM))
        assertFalse(localWetSource(ee,membrane.productName).contains(SWEDISH_FOIL_GUIDE))
        assertTrue(localWetOptions(ee.copy(references=emptyList()),listOf(membrane),membrane).isEmpty())
        assertEquals(1,moistureReferencesFor(newCountrySnapshot("EE","moisture")).size)
        assertEquals(90,moistureReferencesFor(newCountrySnapshot("EE","moisture")).single().rh)
        assertTrue(newCountrySnapshot("RO","fire").references.any{it.title.contains("P 118/1-2025")})
        assertTrue(newCountrySnapshot("RO","moisture").references.isEmpty())
    }

    @Test fun germanCatalogSeparatesBrandsAndLimitsDispersionMembranesToWalls(){
        val de=newCountrySnapshot("DE","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Weber",productName=GERMAN_WEBER_MEMBRANE)
        val floor=wall.copy(surface="Lattia",manufacturer="ARDEX",productName=GERMAN_S7_NAME,id="floor")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        assertTrue(GERMAN_WEBER_MEMBRANE in localWetOptions(de,listOf(wall),wall))
        assertTrue(germanSchoenoxMembranes.all{it in localWetOptions(de,listOf(wall),wall)})
        assertEquals(listOf(GERMAN_S7_NAME,GERMAN_WEBER_FOIL)+germanSchoenoxFoils,localWetOptions(de,listOf(floor),floor))
        assertEquals("Weber",localWetProductManufacturer(de,GERMAN_WEBER_MEMBRANE))
        assertEquals("Schönox",localWetProductManufacturer(de,germanSchoenoxMembranes.first()))
        assertEquals(listOf("weber.xerm 861"),localWetOptions(de,listOf(wall,glue),glue))
        assertTrue(localWetOptions(de,listOf(wall,drain),drain).isEmpty())
        assertTrue(localWetOptions(de,listOf(wall,floor,glue),glue).isEmpty())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=de,materials=listOf(wall,floor))))
        val sx=wall.copy(manufacturer="Schönox",productName=germanSchoenoxMembranes.first())
        assertTrue("SCHÖNOX Q12" in localWetOptions(de,listOf(sx,glue),glue))
        assertTrue("SCHÖNOX KH FIX" in localWetOptions(de,listOf(sx,primer),primer))
        assertFalse("weber.xerm 861" in localWetOptions(de,listOf(sx,glue),glue))
        assertTrue(localWetSource(de,GERMAN_WEBER_MEMBRANE).contains(GERMAN_WEBER_822))
        assertFalse(localWetSource(de,GERMAN_WEBER_MEMBRANE).contains(GERMAN_ARDEX_S1))
        assertTrue(localWetSource(de,sx.productName).contains(GERMAN_SCHOENOX_HA))
        val old=de.copy(references=de.references.filterNot{it.url in listOf(GERMAN_WEBER_822,GERMAN_SCHOENOX_HA)})
        assertFalse(GERMAN_WEBER_MEMBRANE in localWetOptions(old,listOf(wall),wall))
        assertFalse(sx.productName in localWetOptions(old,listOf(wall),wall))
        assertTrue(de.references.filter{it.url in listOf(GERMAN_WEBER_822,GERMAN_SCHOENOX_HA)}.all{it.notes.keys.containsAll(AppLanguage.supported)})
    }

    @Test fun norwegianMapeiCatalogIsCountryAndSourceScoped(){
        val no=newCountrySnapshot("NO","waterproofing")
        val membrane=fi.vladi.valvontapoytakirja.model.MaterialEntry(category="Vedeneriste",manufacturer="Mapei",productName=NORWEGIAN_MAPEI_MEMBRANE,surface="Seinä")
        val floor=membrane.copy(id="floor",surface="Lattia")
        val primer=fi.vladi.valvontapoytakirja.model.MaterialEntry(category="Pohjuste (primer)")
        val drain=fi.vladi.valvontapoytakirja.model.MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        val glue=fi.vladi.valvontapoytakirja.model.MaterialEntry(category="Kiinnityslaasti")
        assertTrue(hasNorwegianMapei(no))
        assertEquals("Mapei",localWetProductManufacturer(no,NORWEGIAN_MAPEI_MEMBRANE))
        assertTrue(NORWEGIAN_MAPEI_MEMBRANE in localWetOptions(no,listOf(membrane),membrane))
        assertEquals(listOf("Primer VT Plus"),localWetOptions(no,listOf(membrane,primer),primer))
        assertTrue(localWetOptions(no,listOf(membrane,drain),drain).isEmpty())
        assertTrue("Mapeband B DC" in localWetOptions(no,listOf(floor,drain),drain))
        assertTrue("Keraflex" in localWetOptions(no,listOf(membrane,glue),glue))
        assertFalse("Keraflex Maxi S1 Zero" in localWetOptions(no,listOf(membrane,glue),glue))
        assertTrue(localWetOptions(no,listOf(membrane.copy(manufacturer="Other"),glue),glue).isEmpty())
        assertTrue(localWetOptions(no.copy(references=emptyList()),listOf(membrane),membrane).isEmpty())
        assertTrue(localWetOptions(newCountrySnapshot("FI","waterproofing"),listOf(membrane),membrane).isEmpty())
        assertTrue(localWetSource(no,NORWEGIAN_MAPEI_MEMBRANE).contains(NORWEGIAN_MAPEI_PDF))
    }

    @Test fun norwegianSystemsKeepDistinctManufacturerComponentsAndSources(){
        val no=newCountrySnapshot("NO","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Kiilto",productName="Kiilto KeraPro")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        val choices=localWetOptions(no,listOf(membrane),membrane)
        assertTrue(listOf("Kiilto KeraPro","Schönox HA PRO","Ardex 7+8","Ardex 8+9","Ardex 8+9 LW",NORWEGIAN_MAPEI_MEMBRANE).all{it in choices})
        assertEquals(listOf("Kiilto K1"),localWetOptions(no,listOf(membrane,primer),primer))
        assertEquals(listOf("Kiilto Lightfix"),localWetOptions(no,listOf(membrane,glue),glue))
        assertEquals("Kiilto",localWetProductManufacturer(no,"Kiilto Lightfix"))
        assertTrue(localWetSource(no,"Kiilto Lightfix").contains(NORWEGIAN_KIILTO_PDF))
        assertTrue(localWetOptions(no,listOf(membrane,drain),drain).isEmpty())
        val floor=membrane.copy(id="floor",surface="Lattia",manufacturer="Schönox",productName="Schönox HA PRO")
        assertEquals(listOf("Schönox SPR"),localWetOptions(no,listOf(floor,primer),primer))
        assertEquals(listOf("Schönox ST BC1"),localWetOptions(no,listOf(floor,drain),drain))
        assertTrue(localWetOptions(no,listOf(membrane,floor,primer),primer).isEmpty())
        assertEquals("Schönox",localWetProductManufacturer(no,"Wetstop C"))
        assertTrue(localWetSource(no,"Wetstop C").contains(NORWEGIAN_SCHOENOX_PDF))
        val ardex=floor.copy(manufacturer="ARDEX",productName="Ardex 8+9")
        assertTrue("Ardex X 77" in localWetOptions(no,listOf(ardex,glue),glue))
        assertTrue(localWetOptions(no,listOf(ardex,ardex.copy(id="wall",surface="Seinä",productName="Ardex 7+8"),glue),glue).isEmpty())
        assertFalse("Kiilto KeraPro" in localWetOptions(no.copy(references=no.references.filterNot{it.url==NORWEGIAN_KIILTO_PDF}),listOf(membrane),membrane))
    }

    @Test fun frenchWeberCatalogDistinguishesFloorWaterproofingFromWallProtection(){
        val fr=newCountrySnapshot("FR","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Weber",productName=FRENCH_WEBER_WALL)
        val floor=wall.copy(id="floor",surface="Lattia",productName=FRENCH_WEBER_FLOOR)
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val tape=MaterialEntry(category="Nurkkavahvike / vahvikenauha")
        assertEquals(listOf(FRENCH_WEBER_WALL),localWetOptions(fr,listOf(wall,floor),wall))
        assertEquals(listOf(FRENCH_WEBER_FLOOR),localWetOptions(fr,listOf(wall,floor),floor))
        assertTrue(localWetOptions(fr,listOf(wall,floor),glue).isEmpty())
        assertEquals(listOf("weberfix premium²"),localWetOptions(fr,listOf(wall,floor),glue.copy(surface="Seinä")))
        assertEquals(listOf("weberepox easy"),localWetOptions(fr,listOf(wall,floor),glue.copy(surface="Lattia")))
        assertTrue("BE14" in localWetOptions(fr,listOf(wall,floor),tape))
        assertTrue(localWetOptions(fr,listOf(wall,floor.copy(productName=FRENCH_WEBER_WALL)),tape).isEmpty())
        assertTrue(localWetOptions(fr.copy(references=emptyList()),listOf(wall),wall).isEmpty())
        assertEquals("Weber",localWetProductManufacturer(fr,"BE14"))
        assertTrue(localWetSource(fr,FRENCH_WEBER_WALL).contains(FRENCH_WEBER_GUIDE))
    }

    @Test fun estonianKeramixAndBritishWpcKeepSystemsAndHistoricalSources(){
        val ee=newCountrySnapshot("EE","waterproofing")
        val gb=newCountrySnapshot("GB","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Kiilto",productName=ESTONIAN_KERAMIX_NAME)
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        val tape=MaterialEntry(category="Nurkkavahvike / vahvikenauha")
        assertTrue(hasEstonianKeramix(ee))
        assertEquals(listOf("Kiilto Pro Keraprimer","Kiilto PrimerOne"),localWetOptions(ee,listOf(membrane,primer),primer))
        assertTrue(localWetOptions(ee,listOf(membrane,membrane.copy(id="floor",surface="Lattia",productName=ESTONIAN_FIBERGUM_NAME),primer),primer).isEmpty())
        assertFalse("Kiilto Floorfix DF" in localWetOptions(ee,listOf(membrane,glue),glue))
        assertTrue("Kiilto Floorfix DF" in localWetOptions(ee,listOf(membrane.copy(surface="Lattia"),glue.copy(surface="Lattia")),glue.copy(surface="Lattia")))
        assertTrue(localWetSource(ee,ESTONIAN_KERAMIX_NAME).contains(ESTONIAN_KERAMIX))
        val old=ee.copy(references=ee.references.filterNot{it.url in listOf(ESTONIAN_KERAMIX,ESTONIAN_KERAMIX_SYSTEM)})
        assertEquals(listOf(ESTONIAN_FIBERGUM_NAME),localWetOptions(old,listOf(membrane),membrane))
        val wpc=membrane.copy(manufacturer="ARDEX",productName=BRITISH_WPC_NAME)
        assertTrue(hasBritishWpc(gb))
        assertEquals(listOf("ARDEX SK 12 Tricom Tape"),localWetOptions(gb,listOf(wpc,tape),tape))
        assertTrue(localWetOptions(gb,listOf(wpc,drain),drain).isEmpty())
        assertEquals(listOf("ARDEX STD Matting"),localWetOptions(gb,listOf(wpc.copy(surface="Lattia"),drain),drain))
        assertTrue(localWetOptions(gb,listOf(wpc,membrane,glue),glue).isEmpty())
        assertTrue(localWetOptions(gb.copy(references=gb.references.filterNot{it.url==BRITISH_WPC_GUIDE}),listOf(wpc),wpc).isEmpty())
        assertTrue(localWetSource(gb,BRITISH_WPC_NAME).contains(BRITISH_WPC_GUIDE))
        for(profile in listOf(ee,gb))for(lang in AppLanguage.supported){
            assertTrue(profile.references.filter{it.url in listOf(ESTONIAN_KERAMIX,BRITISH_WPC_GUIDE)}.all{lang in it.notes})
        }
        val report=InspectionReport(countryProfile=gb,materials=listOf(wpc.copy(localCatalogSource=localWetSource(gb,BRITISH_WPC_NAME))),inspectionResult="HYVÄKSYTTY")
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val temp=java.nio.file.Files.createTempDirectory("gb-wpc-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            val imported=json.decodeFromString<InspectionReport>(File(restored,path).readText())
            assertEquals(report,imported)
            val revised=changeValvontaCountry(imported,ee)
            assertEquals(report.materials,revised.materials)
            assertEquals("",revised.inspectionResult)
        }finally{temp.deleteRecursively()}
    }

    @Test fun germanWeberFoilUsesDistinctMountingRoleAndSource(){
        val de=newCountrySnapshot("DE","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",manufacturer="Weber",surface="Lattia",productName=GERMAN_WEBER_FOIL)
        val mount=MaterialEntry(category=LOCAL_FOIL_ADHESIVE,manufacturer="Weber",productName="weber.tec 824")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        assertTrue(offersLocalFoilAdhesive(de))
        assertEquals(listOf("weber.tec 824"),localWetOptions(de,listOf(membrane,mount),mount))
        assertEquals(listOf("weber.xerm 859 F"),localWetOptions(de,listOf(membrane,glue),glue))
        assertTrue(localWetOptions(de,listOf(membrane,membrane.copy(id="wall",surface="Seinä",productName=GERMAN_WEBER_MEMBRANE),glue),glue).isEmpty())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=de,materials=listOf(membrane))))
        assertFalse(localWetReviewNeeded(InspectionReport(countryProfile=de,materials=listOf(membrane,mount))))
        assertTrue(localWetSourceForEntry(de,listOf(membrane),primer,"weber.prim 801").contains(GERMAN_WEBER_FOIL_TDS))
        assertFalse(localWetSourceForEntry(de,listOf(membrane),primer,"weber.prim 801").contains(GERMAN_WEBER_822))
        val old=de.copy(references=de.references.filterNot{it.url==GERMAN_WEBER_FOIL_ABP})
        assertFalse(GERMAN_WEBER_FOIL in localWetOptions(old,listOf(membrane),membrane))
        assertTrue(de.references.single{it.url==GERMAN_WEBER_FOIL_TDS}.notes.keys.containsAll(AppLanguage.supported))
    }
    @Test fun germanSchoenoxFoilHasSeparateSystemAndSources(){
        val de=newCountrySnapshot("DE","waterproofing")
        val membrane=MaterialEntry(category="Vedeneriste",manufacturer="Schönox",surface="Lattia",productName=germanSchoenoxFoils.first())
        val mount=MaterialEntry(category=LOCAL_FOIL_ADHESIVE,manufacturer="Schönox",productName="SCHÖNOX iFIX")
        val tile=MaterialEntry(category="Kiinnityslaasti",manufacturer="Schönox",productName="SCHÖNOX Q12")
        assertTrue(germanSchoenoxFoils.all{it in localWetOptions(de,listOf(membrane),membrane)})
        assertEquals(listOf("SCHÖNOX iFIX"),localWetOptions(de,listOf(membrane),mount))
        assertTrue(tile.productName in localWetOptions(de,listOf(membrane),tile))
        assertTrue(localWetSourceForEntry(de,listOf(membrane),tile,tile.productName).contains(GERMAN_SCHOENOX_ABP))
        val liquid=membrane.copy(surface="Seinä",productName=germanSchoenoxMembranes.first())
        assertTrue(localWetOptions(de,listOf(membrane,liquid),tile).isEmpty())
        val old=de.copy(references=de.references.filterNot{it.url==GERMAN_SCHOENOX_ABP})
        assertFalse(membrane.productName in localWetOptions(old,listOf(membrane),membrane))
        assertTrue(de.references.single{it.url==GERMAN_SCHOENOX_AB_TDS}.notes.keys.containsAll(AppLanguage.supported))
    }

    @Test fun germanMapeiCandidatesKeepCountrySurfaceAndHistoricalEvidence(){
        val de=newCountrySnapshot("DE","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Mapei",productName=GERMAN_MAPEI_MEMBRANE)
        val floor=wall.copy(id="floor",surface="Lattia")
        val glue=MaterialEntry(category="Kiinnityslaasti",surface="Seinä")
        val tape=MaterialEntry(category="Nurkkavahvike / vahvikenauha")
        val grout=MaterialEntry(category="Lattiasaumaus")
        assertTrue(hasGermanMapei(de))
        assertTrue(GERMAN_MAPEI_MEMBRANE in localWetOptions(de,listOf(wall),wall))
        assertFalse(GERMAN_MAPEI_MEMBRANE in localWetOptions(de,listOf(floor),floor))
        assertEquals("Mapei",localWetProductManufacturer(de,"Adesilex P9"))
        assertTrue("Adesilex P9" in localWetOptions(de,listOf(wall),glue))
        assertEquals(listOf("Mapeband","Mapeband PE 120","Mapeband Easy"),localWetOptions(de,listOf(wall),tape))
        assertTrue(localWetOptions(de,listOf(wall),glue.copy(surface="Lattia")).isEmpty())
        assertTrue(localWetOptions(de,listOf(wall),grout).isEmpty())
        assertTrue(localWetOptions(de,listOf(wall,wall.copy(id="other",manufacturer="ARDEX",productName=germanS1.first())),glue).isEmpty())
        val weber=wall.copy(manufacturer="Weber",productName=GERMAN_WEBER_MEMBRANE)
        val schoenox=wall.copy(manufacturer="Schönox",productName=germanSchoenoxMembranes.first())
        val ardex=wall.copy(manufacturer="ARDEX",productName=germanS1.first())
        for(membrane in listOf(weber,schoenox,ardex)){
            assertTrue(localWetOptions(de,listOf(membrane),glue.copy(surface="Lattia")).isEmpty())
            assertTrue(localWetOptions(de,listOf(membrane),grout).isEmpty())
        }
        val historical=de.copy(version="2026-12-03.3",references=de.references.filterNot{it.url in listOf(GERMAN_MAPEI_TDS,GERMAN_MAPEI_CATALOG)})
        assertFalse(GERMAN_MAPEI_MEMBRANE in localWetOptions(historical,listOf(wall),wall))
        assertFalse(hasGermanMapei(newCountrySnapshot("NO","waterproofing")))
        assertFalse(hasGermanMapei(newCountrySnapshot("DE","moisture")))
        assertTrue(de.references.single{it.url==GERMAN_MAPEI_TDS}.notes.keys.containsAll(AppLanguage.supported))
        val source=localWetSourceForEntry(de,listOf(wall),glue,"Adesilex P9")
        assertTrue(source.contains(GERMAN_MAPEI_TDS))
        assertFalse(source.contains(GERMAN_ARDEX_S1))
        val report=InspectionReport(countryProfile=de,materials=listOf(wall,glue.copy(manufacturer="Mapei",productName="Adesilex P9",localCatalogSource=source)))
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val temp=java.nio.file.Files.createTempDirectory("de-mapei-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            assertEquals(report,json.decodeFromString<InspectionReport>(File(restored,path).readText()))
        }finally{temp.deleteRecursively()}
    }

    @Test fun danishAndLatvianKiiltoKeepLocalComponentsAndHistoricalSnapshots(){
        val dk=newCountrySnapshot("DK","waterproofing")
        val lv=newCountrySnapshot("LV","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Kiilto",productName=DANISH_KERAFIBER_NAME)
        val floor=wall.copy(id="floor",surface="Lattia")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        assertEquals(listOf(DANISH_KERAFIBER_NAME)+danishArdexMembranes,localWetOptions(dk,listOf(wall),wall))
        assertEquals(listOf("Kiilto Pro Keraprimer","Kiilto Pro PrimerOne"),localWetOptions(dk,listOf(wall),primer))
        assertEquals(listOf("Kiilto Superfix DF","Kiilto Flexfix"),localWetOptions(dk,listOf(wall),glue))
        assertTrue(localWetOptions(dk,listOf(wall),drain).isEmpty())
        assertTrue("Kiilto Easy" in localWetOptions(dk,listOf(floor),drain))
        assertTrue(localWetOptions(dk,listOf(wall),glue.copy(surface="Lattia")).isEmpty())
        assertTrue(localWetOptions(dk,listOf(wall,wall.copy(id="mixed",manufacturer="Mapei")),primer).isEmpty())
        val lvWall=wall.copy(productName=LATVIAN_FIBERGUM_NAME)
        assertEquals(listOf(LATVIAN_FIBERGUM_NAME),localWetOptions(lv,listOf(lvWall),lvWall))
        assertEquals(listOf("Kiilto Pro Fibergum Primer"),localWetOptions(lv,listOf(lvWall),primer))
        assertEquals(listOf("Kiilto Kaivolaippa"),localWetOptions(lv,listOf(lvWall.copy(surface="Lattia")),drain))
        assertFalse("Kiilto Flexfix" in localWetOptions(lv,listOf(lvWall),glue))
        assertTrue(localWetOptions(lv,listOf(wall),primer).isEmpty())
        assertTrue(localWetOptions(dk,listOf(lvWall),primer).isEmpty())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=dk,materials=listOf(wall,primer.copy(manufacturer="Kiilto",productName="Kiilto Pro Fibergum Primer")))))
        assertTrue(localWetSourceForEntry(dk,listOf(wall),glue,"Kiilto Superfix DF").contains(DANISH_KERAFIBER))
        assertTrue(localWetSourceForEntry(lv,listOf(lvWall),glue,"Kiilto Superfix DF").contains(LATVIAN_FIBERGUM))
        assertFalse(localWetSourceForEntry(lv,listOf(lvWall),glue,"Kiilto Superfix DF").contains(ESTONIAN_FIBERGUM))
        val historical=dk.copy(version="2026-12-03.4",references=dk.references.filterNot{it.url in listOf(DANISH_KERAFIBER,DANISH_KERAFIBER_SYSTEM)})
        assertEquals(danishArdexMembranes,localWetOptions(historical,listOf(wall),wall))
        assertFalse(hasDanishKerafiber(newCountrySnapshot("DK","fire")))
        assertFalse(hasLatvianFibergum(newCountrySnapshot("LV","moisture")))
        assertTrue(dk.references.single{it.url==DANISH_KERAFIBER}.notes.keys.containsAll(AppLanguage.supported))
        assertTrue(lv.references.single{it.url==LATVIAN_FIBERGUM}.notes.keys.containsAll(AppLanguage.supported))
        val no=newCountrySnapshot("NO","waterproofing")
        assertFalse("webertec 822" in localWetOptions(no,listOf(wall),wall))
        assertTrue(no.references.any{it.title.contains("discontinued product archive")})
        val report=InspectionReport(countryProfile=lv,materials=listOf(lvWall.copy(localCatalogSource=localWetSource(lv,LATVIAN_FIBERGUM_NAME))))
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val temp=java.nio.file.Files.createTempDirectory("lv-fibergum-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            assertEquals(report,json.decodeFromString<InspectionReport>(File(restored,path).readText()))
        }finally{temp.deleteRecursively()}
    }

    @Test fun lithuanianAndPolishSystemsKeepLocalEvidenceAndSurfaceLimits(){
        val lt=newCountrySnapshot("LT","waterproofing")
        val pl=newCountrySnapshot("PL","waterproofing")
        val wall=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="Kiilto",productName=LITHUANIAN_FIBERGUM_NAME)
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val level=MaterialEntry(category="Tasoite",surface="Seinä")
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val tape=MaterialEntry(category="Nurkkavahvike / vahvikenauha")
        assertEquals(listOf(LITHUANIAN_FIBERGUM_NAME),localWetOptions(lt,listOf(wall),wall))
        assertEquals(listOf("Kiilto KL","Kiilto TT"),localWetOptions(lt,listOf(wall),level))
        assertEquals(listOf("Kiilto Pro Fibergum Primer"),localWetOptions(lt,listOf(wall),primer))
        assertTrue(localWetSourceForEntry(lt,listOf(wall),primer,"Kiilto Pro Fibergum Primer").contains(LITHUANIAN_FIBERGUM))
        assertFalse(localWetSource(lt,LITHUANIAN_FIBERGUM_NAME).contains(LATVIAN_FIBERGUM))
        assertTrue(localWetOptions(lt.copy(references=lt.references.filterNot{it.url==LITHUANIAN_FIBERGUM_SYSTEM}),listOf(wall),wall).isEmpty())
        val liquid=wall.copy(manufacturer="Weber",productName=POLISH_WEBER_LIQUID)
        val floor=liquid.copy(id="floor",surface="Lattia",productName=polishWeberMinerals.first())
        assertEquals(listOf(POLISH_WEBER_LIQUID)+polishWeberMinerals,localWetOptions(pl,listOf(liquid),liquid))
        assertEquals(polishWeberMinerals,localWetOptions(pl,listOf(floor),floor))
        assertEquals(listOf("UNI 120/70"),localWetOptions(pl,listOf(liquid),tape))
        assertEquals(listOf("weber.tec 828 DB 75","weber.tec 828 DB 150"),localWetOptions(pl,listOf(floor),tape))
        assertTrue(localWetOptions(pl,listOf(liquid,floor),glue).isEmpty())
        assertTrue(localWetOptions(pl,listOf(liquid),glue.copy(surface="Lattia")).isEmpty())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=pl,materials=listOf(floor))))
        assertTrue(localWetSourceForEntry(pl,listOf(floor),tape,"weber.tec 828 DB 75").contains(POLISH_WEBER_824))
        assertFalse(localWetSourceForEntry(pl,listOf(floor),tape,"weber.tec 828 DB 75").contains(GERMAN_WEBER_822))
        assertTrue(localWetOptions(pl.copy(references=pl.references.filterNot{it.url==POLISH_WEBER_D3}),listOf(liquid),liquid).isEmpty())
        assertTrue(pl.references.single{it.url==POLISH_WEBER_GUIDE}.notes.keys.containsAll(AppLanguage.supported))
        assertTrue(lt.references.single{it.url==LITHUANIAN_FIBERGUM}.notes.keys.containsAll(AppLanguage.supported))
        val report=InspectionReport(countryProfile=pl,materials=listOf(floor.copy(localCatalogSource=localWetSource(pl,floor.productName))))
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val temp=java.nio.file.Files.createTempDirectory("pl-weber-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            assertEquals(report,json.decodeFromString<InspectionReport>(File(restored,path).readText()))
        }finally{temp.deleteRecursively()}
    }

    @Test fun danishArdexAndSwedishSchoenoxUseLocalSystemEvidence(){
        val dk=newCountrySnapshot("DK","waterproofing")
        val se=newCountrySnapshot("SE","waterproofing")
        val s1=MaterialEntry(category="Vedeneriste",surface="Seinä",manufacturer="ARDEX",productName=danishArdexMembranes.first())
        val floor=s1.copy(id="floor",surface="Lattia",productName=danishArdexMembranes.last())
        val glue=MaterialEntry(category="Kiinnityslaasti")
        val drain=MaterialEntry(category="Kaivolaippa / lattiakaivovahvike")
        val primer=MaterialEntry(category="Pohjuste (primer)")
        val mount=MaterialEntry(category=LOCAL_FOIL_ADHESIVE)
        val kiilto=s1.copy(id="kiilto",manufacturer="Kiilto",productName=DANISH_KERAFIBER_NAME)
        assertTrue(hasDanishArdex(dk))
        assertEquals("ARDEX",localWetProductManufacturer(dk,"ARDEX STA"))
        assertEquals(listOf("ARDEX P 51"),localWetOptions(dk,listOf(s1),primer))
        assertTrue(localWetOptions(dk,listOf(s1),drain).isEmpty())
        assertEquals(listOf("ARDEX STA"),localWetOptions(dk,listOf(floor),drain))
        assertTrue(localWetOptions(dk,listOf(s1,floor),glue).isEmpty())
        assertTrue(localWetOptions(dk,listOf(s1,kiilto),glue).isEmpty())
        assertFalse("ARDEX X 78" in localWetOptions(dk,listOf(s1),glue))
        assertTrue("ARDEX X 78" in localWetOptions(dk,listOf(floor),glue))
        assertTrue(localWetSourceForEntry(dk,listOf(floor),glue,"ARDEX X 78").contains(DANISH_ARDEX_89))
        assertFalse(localWetSourceForEntry(dk,listOf(floor),glue,"ARDEX X 78").contains(DANISH_ARDEX_S1))
        val oldDk=dk.copy(version="2026-12-03.6",references=dk.references.filterNot{it.url in listOf(DANISH_ARDEX_S1,DANISH_ARDEX_89,DANISH_ARDEX_STA,DANISH_ARDEX_SK12)})
        assertEquals(listOf(DANISH_KERAFIBER_NAME),localWetOptions(oldDk,listOf(s1),s1))
        val foil=s1.copy(manufacturer="Schönox",productName=SWEDISH_SCHOENOX_WSF)
        assertEquals("Schönox",localWetProductManufacturer(se,"WetStop C Rörmanschett"))
        assertEquals(listOf(SWEDISH_SCHOENOX_MOUNT),localWetOptions(se,listOf(foil),mount))
        assertFalse("SCHÖNOX WSA" in localWetOptions(se,listOf(foil),mount))
        assertFalse("SCHÖNOX HA" in localWetOptions(se,listOf(foil),mount))
        assertTrue(localWetOptions(se,listOf(foil),drain).isEmpty())
        assertTrue("SCHÖNOX Q12" in localWetOptions(se,listOf(foil),glue))
        assertTrue(localWetOptions(se,listOf(foil,kiilto.copy(productName=swedishFoils.first())),glue).isEmpty())
        assertTrue(localWetReviewNeeded(InspectionReport(countryProfile=se,materials=listOf(foil))))
        val oldSe=se.copy(version="2026-12-03.6",references=se.references.filterNot{it.url in listOf(SWEDISH_SCHOENOX_GUIDE,SWEDISH_SCHOENOX_LIST)})
        assertFalse(SWEDISH_SCHOENOX_WSF in localWetOptions(oldSe,listOf(foil),foil))
        val source=localWetSourceForEntry(se,listOf(foil),mount,SWEDISH_SCHOENOX_MOUNT)
        assertTrue(source.contains(SWEDISH_SCHOENOX_GUIDE))
        assertFalse(source.contains(SWEDISH_FOIL_GUIDE))
        val report=InspectionReport(countryProfile=se,materials=listOf(foil.copy(localCatalogSource=localWetSource(se,foil.productName)),mount.copy(manufacturer="Schönox",productName=SWEDISH_SCHOENOX_MOUNT,localCatalogSource=source)))
        val json=Json{ignoreUnknownKeys=true;encodeDefaults=true}
        val temp=java.nio.file.Files.createTempDirectory("se-schoenox-zip").toFile()
        try{
            val root=File(temp,"files").apply{mkdirs()}
            val restored=File(temp,"restored").apply{mkdirs()}
            val path="reports/${report.id}.json"
            File(root,path).apply{parentFile!!.mkdirs();writeText(json.encodeToString(report))}
            val zip=File(temp,"backup.zip")
            writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            assertEquals(report,json.decodeFromString<InspectionReport>(File(restored,path).readText()))
        }finally{temp.deleteRecursively()}
    }
}
