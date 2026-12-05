package fi.vladi.valvontapoytakirja
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import fi.vladi.valvontapoytakirja.cloud.CloudSyncManager
import fi.vladi.valvontapoytakirja.cloud.writeBackupArchive
import fi.vladi.valvontapoytakirja.cloud.extractBackup
import android.graphics.Bitmap
import android.graphics.Color
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.util.UUID
@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MoistureReportTest {
    @Test fun allLanguagesAndPurposes(){
        assertEquals(AppLanguage.supported,moistureTranslations.keys+pendingMoistureTranslations.keys)
        assertEquals(5,moisturePurposes.size);assertEquals(10,moistureMethods.size)
        AppLanguage.supported.forEach{lang->
            assertEquals(moistureKeys.size,moistureLabels(lang).size)
            assertTrue(moistureLabels(lang).values.all(String::isNotBlank))
            validateMoistureReferences(newMoisture(lang))
        }
    }
    private fun reading(d:CustomDocument,id:String,date:String,value:String,unit:String="rh",method:String="borehole"):CustomDocument {
        val fields=mapOf("date" to date,"value" to value,"unit" to unit,"method" to method,"series" to "A","depth" to "40",
            "instrument" to "SHM40","serial" to "123","calibration" to "2026-10-01","conditions" to "Verified procedure","sampleTemp" to "20",
            "source" to "Technical data","limit" to "90","uncertainty" to "2","scope" to "strict","scale" to "A",
            "assessmentDepth" to "40","reviewed" to "yes","prepared" to "2026-10-25T10:00:00","probeTime" to "2026-10-25T11:00:00","stabilized" to "2026-10-29T10:00:00")
        return d.copy(values=d.values+fields.mapKeys{moistureId(id,it.key)})
    }
    @Test fun distinctUnitsHistoryAndUncertainty(){
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val first=moistureReadings(d,p).single().id
        d=reading(d,first,"2026-11-01T10:00:00","87,5")
        assertEquals("below",moistureComparison(d,first))
        val border=moistureUpdate(moistureUpdate(d,first,"value","88"),first,"reviewed","yes")
        assertEquals("borderline",moistureComparison(border,first))
        val surface=reading(d,first,"2026-11-01T10:00:00","87","index","surface")
        assertEquals("unknown",moistureComparison(surface,first))
        assertFalse(moistureReadingValid(moistureUpdate(d,first,"value","101"),first))
        d=addMoistureReading(d,p,"fi");val second=moistureReadings(d,p).last().id
        d=reading(d,second,"2026-11-02T10:00:00","82")
        d=addMoistureReading(d,p,"fi");val third=moistureReadings(d,p).last().id
        d=reading(d,third,"2026-11-05T10:00:00","80")
        val t=moistureTrends(d,p).single()
        assertEquals(listOf(87.5,82.0,80.0),t.values)
        assertEquals(listOf(0f,.25f,1f),moistureTimeFractions(t))
        assertEquals("87,5",moistureValue(d,first,"value"))
        val changed=moistureUpdate(d,second,"method","surface")
        assertEquals("",moistureValue(changed,second,"value"))
        assertEquals(2,moistureTrends(changed,p).single().values.size)
        assertEquals(3,moistureReadings(d,p).size)
        val translated=moistureProjection(d.copy(pdfLanguage="ru"))
        assertEquals(moistureLabels("ru").getValue("title"),translated.template.title)
    }
    @Test fun zipAndSyncKeepPointHistoryAndAnnotatedPlan(){
        val tmp=java.nio.file.Files.createTempDirectory("moisture-zip").toFile()
        try{
            val root=File(tmp,"files").apply{mkdirs()}
            val restored=File(tmp,"restored").apply{mkdirs()}
            val store=CustomStore(File(root,"custom_reports"))
            var d=newMoisture("fi");val p=moisturePoints(d).single().id
            d=addMoistureReading(d,p,"fi")
            val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0,standalone=true,annotatedSnapshotName="${UUID.randomUUID()}_0.png")
            val dir=File(root,"custom_reports/${d.id}/plans").apply{mkdirs()}
            val bm=Bitmap.createBitmap(32,16,Bitmap.Config.ARGB_8888)
            val photo=try{
                bm.eraseColor(Color.WHITE)
                File(dir,page.snapshotName).outputStream().use{assertTrue(bm.compress(Bitmap.CompressFormat.PNG,100,it))}
                bm.eraseColor(Color.BLUE)
                File(dir,page.annotatedSnapshotName).outputStream().use{assertTrue(bm.compress(Bitmap.CompressFormat.PNG,100,it))}
                store.saveBitmap(bm)
            }finally{bm.recycle()}
            d=moistureWithPin(moistureWithPages(d,listOf(page)),p,page.pin(.3f,.6f)).copy(attachments=mapOf(moistureId(p,"photos") to listOf(photo)))
            store.saveDocument(d)
            validateStagedMoistureReports(root)
            val paths=CloudSyncManager.referencedCustomPaths(root)
            assertEquals(4,paths.size)
            val zip=File(tmp,"backup.zip");writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            validateStagedMoistureReports(restored)
            assertEquals(d,CustomStore(File(restored,"custom_reports")).load().documents.single())
            assertEquals(2,moistureReadings(d,p).size)
            assertTrue(File(restored,"custom_reports/${d.id}/plans/${page.annotatedSnapshotName}").delete())
            assertTrue(runCatching{validateStagedMoistureReports(restored)}.isFailure)
            val next=addMoisturePoint(deleteMoisturePoint(d,p),"fi")
            assertEquals(2,moistureNumber(next,moisturePoints(next).single().id))
        }finally{tmp.deleteRecursively()}
    }
    @Test fun pointMaterialChangeDoesNotRewriteMeasuredHistoryAndReferencesStayExplicit(){
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","87")
        d=moistureUpdate(d,p,"material","Wood")
        assertEquals("Concrete",moistureValue(d,id,"material"))
        d=addMoistureReading(d,p,"fi")
        val second=moistureReadings(d,p).last().id
        assertEquals("Wood",moistureValue(d,second,"material"))
        val ref=moistureLimitReferences.first()
        val withReference=moistureApplyReference(d,id,ref)
        assertEquals(ref.rh.toString(),moistureValue(withReference,id,"limit"))
        assertTrue(moistureValue(withReference,id,"source").contains(ref.url))
        assertTrue(runCatching{moistureApplyReference(d,id,moistureLimitReferences.first{it.historical})}.isFailure)
        assertEquals(1,moistureReadings(deleteMoistureReading(d,second),p).size)
    }
    @Test fun depthAndTimingMustBeVerifiedBeforeComparison(){
        assertEquals(40.0,simpleSlabDepth(100.0,1)!!,0.001)
        assertEquals(20.0,simpleSlabDepth(100.0,2)!!,0.001)
        assertNull(simpleSlabDepth(-10.0,1))
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","87")
        assertEquals("below",moistureComparison(d,id))
        assertEquals("unknown",moistureComparison(moistureUpdate(d,id,"reviewed","no"),id))
        assertEquals("unknown",moistureComparison(moistureUpdate(d,id,"assessmentDepth","25"),id))
        val early=moistureUpdate(moistureUpdate(d,id,"prepared","2026-10-31T10:00:00"),id,"reviewed","yes")
        assertTrue(moistureTimingIssue(early,id))
        assertEquals("unknown",moistureComparison(early,id))
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
        val marked=moistureWithPin(moistureWithPages(d,listOf(page)),p,page.pin(.5f,.5f))
        assertEquals("moisture-below",moisturePins(marked).single().status)
        assertTrue(moisturePlanLegend(moistureProjection(marked),moisturePins(marked),page.snapshotName,"ru").single().contains("87"))
        val new=addMoistureReading(marked,p,"fi")
        val next=moistureUpdate(new,moistureReadings(new,p).last().id,"date","2026-11-06T10:00:00")
        assertEquals("moisture-unknown",moisturePins(next).single().status)
        assertEquals("unknown",moistureComparison(moistureRevise(d,moistureUpdate(d,"project","thickness","200")),id))
    }
    @Test fun distinctSchonoxSystemsAndRenovationLimits(){
        val refs=moistureLimitReferences.filter{it.name.startsWith("SCHÖNOX")}
        assertEquals(6,refs.size)
        assertEquals(listOf(90,85,95,90,85,80),refs.map{it.rh})
        assertTrue(refs.all{it.operator=="inclusive" && it.conditions.contains("arviointisyvyys A")})
    }
    @Test fun catalogModesAndNumericBounds(){
        assertEquals(listOf("index","deviceMass"),moistureDeviceUnits("surface","Tramex CME5"))
        assertTrue(moistureDeviceUnits("borehole","Tramex CME5").isEmpty())
        assertEquals(listOf("rh"),moistureDeviceUnits("borehole","Tramex CMEX5 + Hygro-i2"))
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","87")
        assertFalse(moistureReadingValid(moistureUpdate(d,id,"airRh","110"),id))
        assertFalse(moistureReadingValid(moistureUpdate(d,id,"depth","-2"),id))
        val wrong=moistureUpdate(d,id,"instrument","Tramex CME5")
        assertEquals("",moistureValue(wrong,id,"value"))
        assertFalse(moistureReadingValid(wrong,id))
        assertEquals(0.0 to 100.0,moistureChartBounds(MoistureTrend("rh","A",listOf("2026-11-01T10:00:00"),listOf(87.0))))
    }
    @Test fun latestAmbiguityAndExportRequirements(){
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val first=moistureReadings(d,p).single().id
        d=reading(d,first,"2026-11-01T10:00:00","87")
        d=addMoistureReading(d,p,"fi")
        val second=moistureReadings(d,p).last().id
        d=reading(d,second,"2026-11-01T10:00:00","95")
        assertNull(moistureLatestReading(d,p))
        assertEquals("unknown",moisturePointStatus(d,p))
        assertTrue(moistureTrends(d,p).isEmpty())
        assertTrue(moistureExportIssues(d,"fi").contains(moistureLabels("fi").getValue("site")))
        assertNull(moistureLatestReading(moistureUpdate(d,second,"date","invalid"),p))
    }
    @Test fun repeatSetupPreservesActualReadingsAndSearchDoesNotRenumber(){
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        d=moistureUpdate(d,p,"location","Bathroom A42")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","87")
        val copy=repeatMoistureSetup(d,p,id,"fi")
        val fresh=moistureReadings(copy,p).last().id
        assertEquals("87",moistureValue(copy,id,"value"))
        assertEquals("SHM40",moistureValue(copy,fresh,"instrument"))
        assertEquals("rh",moistureValue(copy,fresh,"unit"))
        assertEquals("40",moistureValue(copy,fresh,"depth"))
        for(k in listOf("value","limit","source","series","reviewed","prepared","probeTime","calibration","uncertainty"))
            assertTrue(moistureValue(copy,fresh,k).isBlank())
        assertEquals(listOf(p),matchingMoisturePoints(copy,"#1").map{it.id})
        assertEquals(listOf(p),matchingMoisturePoints(copy,"a42").map{it.id})
        assertTrue(matchingMoisturePoints(copy,"Other room").isEmpty())
    }
    @Test fun finalAuditClearsObsoleteEvidenceAndUsesExactDecimalComparison(){
        var d=newMoisture("fi");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","87")
        val changed=moistureUpdate(d,id,"method","surface")
        for(k in listOf("value","instrument","serial","calibration","prepared","probeTime","stabilized","assessmentDepth","reviewed","limit","source"))
            assertTrue(k,moistureValue(changed,id,k).isBlank())
        assertNull(moistureDecimal("NaN"));assertNull(moistureDecimal("1e2"));assertEquals(87.5,moistureDecimal("87,5")!!,0.0)
        val boundary=d.copy(values=d.values+mapOf(moistureId(id,"value") to "89.9",moistureId(id,"uncertainty") to "0.1"))
        assertEquals("borderline",moistureComparison(boundary,id))
        assertEquals("below",moistureComparison(boundary.copy(values=boundary.values+(moistureId(id,"scope") to "inclusive")),id))
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0)
        val marked=moistureWithPin(moistureWithPages(d,listOf(page)),p,page.pin(.5f,.5f))
        val moved=moistureRevise(marked,moistureWithPin(marked,p,page.pin(.3f,.6f)))
        assertEquals("unknown",moisturePointStatus(moved,p))
        assertEquals("87",moistureValue(moved,id,"value"))
        val photoChange=moistureRevise(d,d.copy(attachments=mapOf(moistureId(id,"photos") to listOf("${UUID.randomUUID()}.png"))))
        assertEquals("unknown",moistureComparison(photoChange,id))
        val reviewerChange=moistureRevise(d,moistureUpdate(d,"project","inspector","Another inspector"))
        assertEquals("unknown",moistureComparison(reviewerChange,id))
    }
    @Test fun carbideAndHoodStaySeparateFromDepthRh(){
        var d=newMoisture("de");val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Cement screed")
        val id=moistureReadings(d,p).single().id
        val cm=mapOf("method" to "carbide","unit" to "cmPct","material" to "Cement screed","instrument" to "Gann Hydromat CM-B Pro",
            "serial" to "123","calibration" to "2026-10-01","date" to "2026-11-01T10:00:00","value" to "1,8",
            "sampleMass" to "50","pressure" to "0.5","testMinutes" to "10","screedThickness" to "50","sampleRange" to "Full section",
            "heating" to "No","coveringType" to "Project covering","protocol" to "Test procedure","conditions" to "Verified",
            "sampleTemp" to "20","limit" to "2.0","uncertainty" to "0.1","source" to "Project source","scope" to "strict","reviewed" to "yes")
        d=d.copy(values=d.values+cm.mapKeys{moistureId(id,it.key)})
        assertTrue(moistureReadingValid(d,id));assertEquals("below",moistureComparison(d,id))
        assertEquals("CM-%",moistureProjection(d.copy(pdfLanguage="ru")).values[moistureId(id,"unit")])
        assertFalse(moistureReadingValid(moistureUpdate(d,id,"sampleMass","0"),id))
        assertFalse(moistureReadingValid(moistureUpdate(d,id,"unit","rh"),id))
        assertEquals("unknown",moistureComparison(moistureUpdate(d,id,"method","hood"),id))
        val hood=mapOf("method" to "hood","unit" to "rh","instrument" to "Tramex MRH III + Hygrohood",
            "date" to "2026-11-05T10:00:00","prepared" to "2026-11-01T10:00:00","stabilized" to "2026-11-05T09:00:00",
            "requiredWait" to "4320","seal" to "yes","protocol" to "Hood procedure","value" to "72","limit" to "75","uncertainty" to "1")
        val h=d.copy(values=d.values+hood.mapKeys{moistureId(id,it.key)})
        assertTrue(moistureReadingValid(h,id));assertEquals("below",moistureComparison(h,id))
        assertFalse(moistureReadingValid(moistureUpdate(h,id,"requiredWait","10000"),id))
        assertFalse(moistureFieldVisible("assessmentDepth","hood","rh"))
        assertTrue(moistureFieldVisible("sampleMass","carbide","cmPct"))
        assertEquals(listOf("cmPct"),moistureDeviceUnits("carbide","Gann Hydromat CM-B Pro"))
        assertTrue(moistureDeviceUnits("borehole","Gann Hydromat CM-B Pro").isEmpty())
    }
    @Test fun europeanMethodsRoundTripWithCountryAndKeepGraphsSeparate(){
        val tmp=java.nio.file.Files.createTempDirectory("moisture-europe").toFile()
        try {
            val root=File(tmp,"files").apply{mkdirs()}
            val restored=File(tmp,"restored").apply{mkdirs()}
            val store=CustomStore(File(root,"custom_reports"))
            var d=newMoisture("de").copy(countryProfile=newCountrySnapshot("DE","moisture"))
            val p=moisturePoints(d).single().id
            d=moistureUpdate(d,p,"material","Cement screed")
            val common=mapOf("material" to "Cement screed","serial" to "123","calibration" to "2026-10-01","series" to "A","conditions" to "Verified",
                "sampleTemp" to "20","uncertainty" to "0.1","scope" to "strict","source" to "Project instruction","reviewed" to "yes")
            for(i in 0..3){
                if(i>0)d=addMoistureReading(d,p,"de")
                val id=moistureReadings(d,p).last().id
                val date="2026-11-0${i+1}T10:00:00"
                val fields=if(i<2) mapOf("method" to "carbide","unit" to "cmPct","instrument" to "Gann Hydromat CM-B Pro","value" to (2.1-i*0.2).toString(),
                    "sampleMass" to "50","pressure" to "0.5","testMinutes" to "10","screedThickness" to "50","sampleRange" to "Full section",
                    "heating" to "No","coveringType" to "Project covering","protocol" to "CM procedure","limit" to "2.5")
                else mapOf("method" to "hood","unit" to "rh","instrument" to "Tramex MRH III + Hygrohood","value" to (74-i).toString(),
                    "prepared" to "2026-10-25T10:00:00","stabilized" to "2026-10-30T10:00:00","requiredWait" to "4320","seal" to "yes","protocol" to "Hood procedure","limit" to "75")
                d=d.copy(values=d.values+(common+fields+("date" to date)).mapKeys{moistureId(id,it.key)})
                assertTrue(moistureReadingValid(d,id))
            }
            assertEquals(setOf("cmPct","rh"),moistureTrends(d,p).map{it.unit}.toSet())
            assertTrue(moistureTrends(d,p).all{it.values.size==2})
            store.saveDocument(d)
            validateStagedMoistureReports(root)
            assertEquals(1,CloudSyncManager.referencedCustomPaths(root).size)
            val zip=File(tmp,"backup.zip");writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            validateStagedMoistureReports(restored)
            val reopened=CustomStore(File(restored,"custom_reports")).load().documents.single()
            assertEquals(d,reopened)
            val pdf=moistureProjection(reopened.copy(pdfLanguage="ru"))
            assertEquals(d.countryProfile,pdf.countryProfile)
            val cm=moistureReadings(d,p).first().id
            val hood=moistureReadings(d,p).last().id
            assertEquals("CM-%",pdf.values[moistureId(cm,"unit")])
            assertTrue(pdf.template.sections.single{it.id==cm}.fields.any{it.id==moistureId(cm,"sampleMass")})
            assertFalse(pdf.template.sections.single{it.id==hood}.fields.any{it.id==moistureId(hood,"assessmentDepth")})
            val legacy=d.copy(template=d.template.copy(sections=d.template.sections.map{section->
                section.copy(fields=section.fields.filterNot{moistureKey(it) in listOf("sampleMass","pressure","sampleRange","heating","coveringType","testMinutes","requiredWait","protocol","seal","screedThickness")})
            }))
            validateMoistureReferences(legacy)
            val normalized=normalizeMoisture(legacy,"de")
            assertEquals(legacy.values,normalized.values)
            assertEquals(legacy.countryProfile,normalized.countryProfile)
            validateMoistureReferences(normalized)
        }finally{tmp.deleteRecursively()}
    }

    @Test fun gravimetricDryBasisIsCalculatedAndPersistedWithoutRhOrCmConversion(){
        assertEquals("10",gravimetricReading("110","100"))
        assertEquals("150",gravimetricReading("250","100"))
        assertEquals("33.333",gravimetricReading("4","3"))
        assertEquals("0",gravimetricReading("100,5","100.5"))
        assertNull(gravimetricReading("10","0"))
        assertNull(gravimetricReading("9","10"))
        assertNull(gravimetricReading("NaN","10"))
        val tmp=java.nio.file.Files.createTempDirectory("gravimetric-report").toFile()
        try {
            val root=File(tmp,"files").apply{mkdirs()}
            val restored=File(tmp,"restored").apply{mkdirs()}
            var d=newMoisture("de").copy(countryProfile=newCountrySnapshot("DE","moisture"))
            val point=moisturePoints(d).single().id
            val id=moistureReadings(d,point).single().id
            val fields=linkedMapOf("method" to "gravimetric","material" to "Brick","instrument" to "Laboratory balance / oven",
                "serial" to "Lab 1","calibration" to "2026-10-01","date" to "2026-11-01T10:00:00","depth" to "20",
                "sampleRange" to "Brick sample A","wetMass" to "110","dryMass" to "100","ovenTemp" to "65",
                "testMinutes" to "720","protocol" to "Material-specific laboratory procedure","dryEnd" to "yes")
            for((key,value) in fields)d=moistureUpdate(d,id,key,value)
            assertEquals("dryMassPct",moistureValue(d,id,"unit"))
            assertEquals("10",moistureValue(d,id,"value"))
            assertTrue(moistureReadingValid(d,id))
            assertEquals("unknown",moistureComparison(d,id))
            assertFalse(moistureFieldVisible("limit","gravimetric","dryMassPct"))
            assertFalse(moistureFieldVisible("pressure","gravimetric","dryMassPct"))
            assertFalse(moistureReadingValid(moistureUpdate(d,id,"wetMass","111"),id))
            assertEquals("",moistureValue(moistureUpdate(d,id,"dryMass","0"),id,"value"))
            assertFalse(moistureReadingValid(d.copy(values=d.values+(moistureId(id,"value") to "90")),id))
            assertEquals("",moistureValue(moistureUpdate(d,id,"method","carbide"),id,"wetMass"))
            val repeated=repeatMoistureSetup(d,point,id,"fi")
            val repeat=moistureReadings(repeated,point).last().id
            assertEquals("dryMassPct",moistureValue(repeated,repeat,"unit"))
            assertEquals("",moistureValue(repeated,repeat,"wetMass"))
            assertEquals("",moistureValue(repeated,repeat,"dryEnd"))
            CustomStore(File(root,"custom_reports")).saveDocument(d)
            validateStagedMoistureReports(root)
            assertEquals(1,CloudSyncManager.referencedCustomPaths(root).size)
            val zip=File(tmp,"backup.zip");writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            validateStagedMoistureReports(restored)
            val reopened=CustomStore(File(restored,"custom_reports")).load().documents.single()
            assertEquals(d,reopened)
            for(lang in AppLanguage.supported){
                val pdf=moistureProjection(reopened.copy(pdfLanguage=lang))
                assertEquals(moistureLabels(lang).getValue("dryMassPct"),pdf.values[moistureId(id,"unit")])
                assertTrue(pdf.template.sections.single{it.id==id}.fields.any{it.id==moistureId(id,"wetMass")})
                assertFalse(pdf.template.sections.single{it.id==id}.fields.any{it.id==moistureId(id,"pressure")})
            }
        }finally{tmp.deleteRecursively()}
    }

    @Test fun rbkFinalValueIsSeparateAndUncertaintyIsNotAddedAgain(){
        var d=newMoisture("sv").copy(countryProfile=newCountrySnapshot("SE","moisture"))
        val p=moisturePoints(d).single().id
        val id=moistureReadings(d,p).single().id
        val setup=linkedMapOf("method" to "rbkConcrete","material" to "Concrete","instrument" to "Vaisala HMP40S (RBK)",
            "serial" to "Test 123","calibration" to "2026-10-01","depth" to "40","protocol" to "RBK flik 11 / 28 7:2",
            "prepared" to "2026-11-01T10:00:00","probeTime" to "2026-11-04T10:00:00","stabilized" to "2026-11-07T10:00:00",
            "date" to "2026-11-07T10:00:00","sampleTemp" to "23.5","rbkRaw" to "90.5","rbkCalibrated" to "89.0",
            "rbkTempCorrection" to "-0.4","rbkCapacityCorrection" to "0.5","uncertainty" to "2.4",
            "conditions" to "External documented conditions","rbkEvidence" to "Signed external protocol 123")
        for((k,v) in setup)d=moistureUpdate(d,id,k,v)
        assertEquals("rbkFinal",moistureValue(d,id,"unit"))
        assertEquals("91.5",moistureValue(d,id,"value"))
        assertTrue(moistureReadingValid(d,id))
        assertEquals("unknown",moistureComparison(d,id))
        assertFalse(moistureFieldVisible("limit","rbkConcrete","rbkFinal"))
        assertFalse(moistureFieldVisible("series","rbkConcrete","rbkFinal"))
        val changed=moistureUpdate(d,id,"uncertainty","3.0")
        assertEquals("92.1",moistureValue(changed,id,"value"))
        assertEquals("",moistureValue(changed,id,"rbkEvidence"))
        assertFalse(moistureReadingValid(changed,id))
        val early=moistureUpdate(moistureUpdate(d,id,"date","2026-11-07T09:59:59"),id,"rbkEvidence","External")
        assertFalse(moistureReadingValid(early,id))
        for(depth in listOf("34.9","170.1")){
            val outOfRange=moistureUpdate(moistureUpdate(d,id,"depth",depth),id,"rbkEvidence","External")
            assertFalse(moistureReadingValid(outOfRange,id))
        }
        for(depth in listOf("35","170")){
            val inRange=moistureUpdate(moistureUpdate(d,id,"depth",depth),id,"rbkEvidence","External")
            assertTrue(moistureReadingValid(inRange,id))
        }
        val relocated=moistureRevise(d,moistureUpdate(d,p,"location","Other room"))
        assertEquals("",moistureValue(relocated,id,"rbkEvidence"))
        assertEquals("91.5",moistureValue(relocated,id,"value"))
        assertEquals("0.5",rbkKnownCapacityCorrection("Testo 605-H1 (RBK)"))
        assertNull(rbkKnownCapacityCorrection("Testo 606-2"))
        val badCapacity=moistureUpdate(moistureUpdate(d,id,"rbkCapacityCorrection","0.4"),id,"rbkEvidence","External")
        assertFalse(moistureReadingValid(badCapacity,id))
        assertEquals(listOf("rbkFinal"),moistureDeviceUnits("rbkConcrete","Testo 605-H1 (RBK)"))
        assertTrue(moistureDeviceUnits("pin","Testo 605-H1 (RBK)").isEmpty())
        var testo=moistureUpdate(d,id,"instrument","Testo 605-H1 (RBK)")
        assertEquals("",moistureValue(testo,id,"serial"))
        for((k,v) in linkedMapOf("serial" to "Testo 123","calibration" to "2026-10-01","uncertainty" to "2.4","conditions" to "Verified",
            "depth" to "90","rbkEvidence" to "External"))testo=moistureUpdate(testo,id,k,v)
        assertTrue(moistureReadingValid(testo,id))
        assertFalse(moistureReadingValid(moistureUpdate(moistureUpdate(testo,id,"depth","90.1"),id,"rbkEvidence","External"),id))
        val badTemperature=moistureUpdate(moistureUpdate(d,id,"sampleTemp","25.1"),id,"rbkEvidence","External")
        assertFalse(moistureReadingValid(badTemperature,id))
        assertNull(rbkFinalReading(moistureUpdate(d,id,"rbkTempCorrection","-100"),id))
        assertFalse(moistureReadingValid(d.copy(values=d.values+(moistureId(id,"value") to "90")),id))
        val next=repeatMoistureSetup(d,p,id,"sv")
        val n=moistureReadings(next,p).last().id
        assertEquals("rbkFinal",moistureValue(next,n,"unit"))
        assertEquals("",moistureValue(next,n,"rbkCalibrated"))
        assertEquals("",moistureValue(next,n,"rbkEvidence"))
        val tmp=java.nio.file.Files.createTempDirectory("rbk-record").toFile()
        try {
            val root=File(tmp,"files").apply{mkdirs()}
            val restored=File(tmp,"restored").apply{mkdirs()}
            CustomStore(File(root,"custom_reports")).saveDocument(d)
            validateStagedMoistureReports(root)
            assertEquals(1,CloudSyncManager.referencedCustomPaths(root).size)
            val zip=File(tmp,"data.zip");writeBackupArchive(root,zip);extractBackup(zip.inputStream(),restored)
            validateStagedMoistureReports(restored)
            val result=CustomStore(File(restored,"custom_reports")).load().documents.single()
            assertEquals(d,result)
            for(lang in AppLanguage.supported){
                val pdf=moistureProjection(result.copy(pdfLanguage=lang))
                assertEquals(moistureLabels(lang).getValue("rbkFinal"),pdf.values[moistureId(id,"unit")])
                assertTrue(pdf.template.sections.single{it.id==id}.fields.any{it.id==moistureId(id,"rbkEvidence")})
                assertFalse(pdf.template.sections.single{it.id==id}.fields.any{it.id==moistureId(id,"limit")})
            }
        }finally{tmp.deleteRecursively()}
        var screed=moistureUpdate(d,id,"method","rbkScreed")
        val inputs=linkedMapOf("instrument" to "External lab RH sensor","serial" to "Sensor 2","calibration" to "2026-10-01",
            "screedThickness" to "25","sampleRange" to "Whole layer","protocol" to "RBK sample method",
            "prepared" to "2026-11-01T10:00:00","stabilized" to "2026-11-07T10:00:00","date" to "2026-11-07T10:00:00",
            "sampleTemp" to "20.7","rbkRaw" to "90.5","rbkCalibrated" to "89.0","rbkTempCorrection" to "-0.1",
            "rbkCapacityCorrection" to "0.5","uncertainty" to "2.9","conditions" to "External conditions","rbkEvidence" to "Signed external protocol")
        for((k,v) in inputs)screed=moistureUpdate(screed,id,k,v)
        assertEquals("92",moistureValue(screed,id,"value"))
        assertEquals("-0.1",moistureValue(screed,id,"rbkTempCorrection"))
        assertEquals("1.0",rbkScreedTemperatureCorrection("15"))
        assertEquals("-1.0",rbkScreedTemperatureCorrection("25"))
        assertEquals("0.0",rbkScreedTemperatureCorrection("20"))
        assertNull(rbkScreedTemperatureCorrection("25.01"))
        assertNull(rbkScreedTemperatureCorrection("14.99"))
        assertNull(rbkScreedTemperatureCorrection("invalid"))
        val changedTemp=moistureUpdate(screed,id,"sampleTemp","15")
        assertEquals("1.0",moistureValue(changedTemp,id,"rbkTempCorrection"))
        assertEquals("93",moistureValue(changedTemp,id,"value"))
        assertEquals("",moistureValue(changedTemp,id,"rbkEvidence"))
        val forged=screed.copy(values=screed.values+(moistureId(id,"rbkTempCorrection") to "0.5"))
        assertFalse(moistureReadingValid(forged,id))
        assertTrue(moistureReadingValid(screed,id))
        assertEquals("unknown",moistureComparison(screed,id))
    }

    @Test fun selectedSourceUsesSavedProfileInPdfLanguageAndManualTextStaysVerbatim() {
        val document = newMoisture("en").copy(countryProfile = newCountrySnapshot("EE", "moisture"))
        val point = moisturePoints(document).single().id
        val id = moistureReadings(document, point).single().id
        val measured = reading(document, id, "2026-11-01T10:00:00", "82")
        val applied = moistureApplyReference(measured, id, estonianMoistureReferences.single())
        val notes = document.countryProfile!!.references.single { it.url == ESTONIAN_FIBERGUM }.notes
        for (language in AppLanguage.supported) {
            val exported = moistureProjection(applied.copy(pdfLanguage = language))
            val text = moistureValue(exported, id, "source")
            assertTrue(text.contains(ESTONIAN_FIBERGUM))
            assertTrue(text.endsWith(notes.getValue(language)))
        }
        val manual = moistureUpdate(applied, id, "source", "Inspector's observation")
        assertEquals("Inspector's observation", moistureSourceText(manual, id, "ru"))
        val legacy = measured.copy(values = measured.values + (moistureId(id, "source") to "Legacy note"))
        assertEquals("Legacy note", moistureValue(moistureProjection(legacy), id, "source"))
    }

    @Test fun swedishLimitsAreScopedAndNeverAppliedToRbkFinalOrCm(){
        val se=newCountrySnapshot("SE","moisture")
        var d=newMoisture("sv").copy(countryProfile=se)
        val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        val id=moistureReadings(d,p).single().id
        d=reading(d,id,"2026-11-01T10:00:00","82")
        val ref=swedishMoistureReferences.first()
        assertEquals(4,moistureReferencesFor(se).size)
        assertTrue(moistureReferenceAvailable(d,id,ref))
        assertFalse(moistureReferenceAvailable(d,id,moistureLimitReferences.first()))
        val applied=moistureApplyReference(d,id,ref)
        assertEquals("85",moistureValue(applied,id,"limit"))
        assertTrue(moistureValue(applied,id,"source").contains(SWEDISH_FOIL_GUIDE))
        assertEquals("",moistureValue(applied,id,"reviewed"))
        assertEquals("",moistureValue(applied,id,"assessmentDepth"))
        assertFalse(moistureReferenceAvailable(moistureUpdate(d,id,"method","rbkConcrete"),id,ref))
        assertFalse(moistureReferenceAvailable(moistureUpdate(d,id,"method","carbide"),id,ref))
        assertFalse(moistureReferenceAvailable(moistureUpdate(d,id,"method","hood"),id,ref))
        assertTrue(moistureReferencesFor(newCountrySnapshot("DE","moisture")).isEmpty())
        assertTrue(moistureReferencesFor(se.copy(references=emptyList())).isEmpty())
        assertEquals("",moistureValue(changeMoistureCountry(applied,newCountrySnapshot("FI","moisture")),id,"limit"))
    }

    @Test fun germanCmProtocolSwitchKeepsReadingAndClearsPriorCriteria(){
        var d=newMoisture("de").copy(countryProfile=newCountrySnapshot("DE","moisture"))
        val id=moistureReadings(d,moisturePoints(d).single().id).single().id
        d=moistureUpdate(d,id,"method","carbide")
        for((k,v) in mapOf("value" to "1.8","pressure" to "0.5","sampleMass" to "50","limit" to "2.0","scope" to "inclusive","source" to "Previous source","reviewed" to "yes"))
            d=moistureUpdate(d,id,k,v)
        val refs=localCmProtocols(d.countryProfile,"carbide","cmPct")
        val selected=applyLocalCmProtocol(d,id,refs.first())
        assertEquals("1.8",moistureValue(selected,id,"value"))
        assertEquals("0.5",moistureValue(selected,id,"pressure"))
        assertEquals("50",moistureValue(selected,id,"sampleMass"))
        assertTrue(moistureValue(selected,id,"protocol").contains(refs.first().url))
        assertEquals("",moistureValue(selected,id,"limit"))
        assertEquals("",moistureValue(selected,id,"source"))
        assertEquals("",moistureValue(selected,id,"reviewed"))
        assertEquals(selected,applyLocalCmProtocol(selected,id,refs.first()))
        assertTrue(runCatching{applyLocalCmProtocol(changeMoistureCountry(d,newCountrySnapshot("SE","moisture")),id,refs.first())}.isFailure)
    }
}
