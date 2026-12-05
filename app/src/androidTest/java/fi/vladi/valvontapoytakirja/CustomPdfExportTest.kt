package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.graphics.Color
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.AppSettings
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(androidx.test.ext.junit.runners.AndroidJUnit4::class)
class CustomPdfExportTest {
    @Test fun waterproofingPdfRenders101DistinctPhotosInOrder() {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val input = java.io.File(context.cacheDir, "pdf-photos-" + java.util.UUID.randomUUID())
        check(input.mkdir())
        val colors = List(101) { index ->
            Color.rgb(32 + index % 5 * 44, 32 + index / 5 % 5 * 44, 32 + index / 25 * 44)
        }
        try {
            val source = Bitmap.createBitmap(640, 480, Bitmap.Config.ARGB_8888)
            val photos = try {
                colors.mapIndexed { index, color ->
                    source.eraseColor(color)
                    val file = java.io.File(input, "photo-$index.jpg")
                    file.outputStream().use { check(source.compress(Bitmap.CompressFormat.JPEG, 90, it)) }
                    fi.vladi.valvontapoytakirja.model.ReportPhoto(filePath = file.path)
                }
            } finally {
                source.recycle()
            }
            val report = fi.vladi.valvontapoytakirja.model.InspectionReport(
                pdfLanguage = "en", photosPerPdfPage = 9, photos = photos
            )
            val generator = fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
            val settings = AppSettings()
            val frontPages = generator.collectionPageCount(context, report.copy(photos = emptyList()), settings)
            val pdf = generator.generate(context, report, settings, preview = true)
            try {
                val fd = android.os.ParcelFileDescriptor.open(pdf, android.os.ParcelFileDescriptor.MODE_READ_ONLY)
                android.graphics.pdf.PdfRenderer(fd).use { renderer ->
                    assertEquals(frontPages + 12, renderer.pageCount)
                    colors.chunked(9).forEachIndexed { sheet, expectedColors ->
                        renderer.openPage(frontPages + sheet).use { page ->
                            val rendered = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                            try {
                                rendered.eraseColor(Color.WHITE)
                                page.render(rendered, null, null, android.graphics.pdf.PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                                for (slot in 0 until 9) {
                                    val x = (2 * (slot % 3) + 1) * page.width / 6
                                    val y = (2 * (slot / 3) + 1) * page.height / 6
                                    val actual = rendered.getPixel(x, y)
                                    val expected = expectedColors.getOrElse(slot) { Color.WHITE }
                                    val delta = maxOf(
                                        kotlin.math.abs(Color.red(actual) - Color.red(expected)),
                                        kotlin.math.abs(Color.green(actual) - Color.green(expected)),
                                        kotlin.math.abs(Color.blue(actual) - Color.blue(expected))
                                    )
                                    assertTrue("Photo sheet $sheet, slot $slot has unexpected color", delta <= 12)
                                }
                            } finally {
                                rendered.recycle()
                            }
                        }
                    }
                }
            } finally {
                pdf.delete()
            }
        } finally {
            input.deleteRecursively()
        }
    }

    @Test fun exportWithAttachmentsAndSettingsPreservesPreviousPdf() {
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val store = CustomStore(context)
        val bitmap = Bitmap.createBitmap(120, 80, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.BLUE)
        val image = store.saveBitmap(bitmap)
        bitmap.recycle()
        ReportRepository(context).saveSettings(AppSettings(
            logoPath = store.image(image).absolutePath,
            signatureImagePath = store.image(image).absolutePath,
            headerText = "Company header", footerText = "Company footer", inspectorName = "Inspector"
        ))
        val photo = CustomField(label = "Photo", kind = CustomKind.PHOTOS)
        val signature = CustomField(label = "Signature", kind = CustomKind.SIGNATURE)
        val report = CustomDocument(
            template = CustomTemplate(title = "Export test", sections = listOf(CustomSection(fields = listOf(photo, signature)))),
            attachments = mapOf(photo.id to listOf(image), signature.id to listOf(image)),
            customerText = "Customer", siteText = "Site", pdfLanguage = "en"
        )
        store.saveDocument(report)
        val first = exportCustomPdf(context, store, report)
        fun read(uri: android.net.Uri): ByteArray = requireNotNull(context.contentResolver.openInputStream(uri)).use { it.readBytes() }
        val bytes = read(first)
        assertTrue(bytes.size > 100)
        assertEquals("%PDF-", bytes.copyOfRange(0,5).decodeToString())
        val second = exportCustomPdf(context, store, report.copy(useSharedSettings = false))
        assertNotEquals(first, second)
        assertArrayEquals(bytes, read(first))
        assertEquals("%PDF-", read(second).copyOfRange(0,5).decodeToString())
    }

    @Test fun mixedSitePackageIncludesAllFourReportTypes() {
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val settings=ReportRepository(context).loadSettings()
        val store=CustomStore(context)
        val key=ProCollectionKey("id:customer","id:site")
        val v=fi.vladi.valvontapoytakirja.model.InspectionReport(siteAddress="Test site",customerName="Test customer",
            customerId="customer",siteId="site",pdfLanguage="en",photosPerPdfPage=2)
        val fire0=newFireDocument("en")
        val fire=fire0.copy(customerId="customer",siteId="site",customerText="Test customer",siteText="Test site",
            pdfLanguage="en",values=fire0.values+("project/site" to "Test site"))
        var moisture=newMoisture("en").copy(customerId="customer",siteId="site",customerText="Test customer",siteText="Test site",pdfLanguage="en")
        val point=moisturePoints(moisture).single().id
        moisture=moistureUpdate(moisture,point,"material","Concrete")
        moisture=moistureUpdate(moisture,point,"location","Room A42")
        moisture=moistureUpdate(moisture,"project","site","Test site")
        moisture=moistureUpdate(moisture,"project","inspector","Test inspector")
        val reading=moistureReadings(moisture,point).single().id
        val data=mapOf("date" to "2026-11-01T12:00:00","material" to "Concrete","method" to "borehole",
            "unit" to "rh","value" to "88","depth" to "40","instrument" to "SHM40","serial" to "123","series" to "A")
        moisture=moisture.copy(values=moisture.values+data.mapKeys{moistureId(reading,it.key)})
        assertTrue(moistureExportIssues(moisture,"en").isEmpty())
        fun pages(doc:CustomDocument):Int {
            val native=android.graphics.pdf.PdfDocument()
            return try {
                if(isFireDocument(doc))renderCustomReportPages(context,store,firePdfProjection(doc),native,settings,firePins(doc),false)
                else renderCustomReportPages(context,store,moistureProjection(doc),native,settings,moisturePins(doc),false)
            }finally{native.close()}
        }
        val free=fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType="freeform",documentTitle="Free-form test",siteAddress="Test site",customerName="Test customer",customerId="customer",siteId="site",pdfLanguage="en",countryCode="EE",photosPerPdfPage=2,installer="Installer",
            customFields=listOf(fi.vladi.tarkastuspoytakirja.model.CustomReportField(label="Additional observation",value="Test content")))
        val freeSettings=fi.vladi.tarkastuspoytakirja.data.ReportRepository(context).loadSettings()
        val freePages=fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.collectionPageCount(context,free,freeSettings)
        val expected=2+fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator.collectionPageCount(context,v,settings)+pages(fire)+pages(moisture)+freePages
        val items=listOf(ProCollectionItem("v:"+v.id,"Waterproofing",v.inspectionDate,"Test customer","Test site",key,valvonta=v),
            ProCollectionItem("f:"+fire.id,"Fire",fire.values["project/date"].orEmpty(),"Test customer","Test site",key,custom=fire),
            ProCollectionItem("m:"+moisture.id,"Moisture",moisture.values["project/date"].orEmpty(),"Test customer","Test site",key,custom=moisture),
            ProCollectionItem("free:"+free.id,"Free",free.inspectionDate,"Test customer","Test site",key,freeform=free))
        val prefs=context.getSharedPreferences("pdf_creation_counter",android.content.Context.MODE_PRIVATE)
        val before=prefs.getLong("saved_pdfs_since_ad_v2",0L)
        val file=buildProCollectionPdf(context,items,"en")
        try {
            val first=readProPreviewPage(file,0)
            try{assertEquals(expected,first.count);assertEquals(0,first.index)}finally{first.bitmap.recycle()}
            val last=readProPreviewPage(file,expected-1)
            try{assertEquals(expected-1,last.index)}finally{last.bitmap.recycle()}
            assertEquals(before,prefs.getLong("saved_pdfs_since_ad_v2",0L))
            android.os.ParcelFileDescriptor.open(file,android.os.ParcelFileDescriptor.MODE_READ_ONLY).use{fd->
                android.graphics.pdf.PdfRenderer(fd).use{renderer->assertEquals(expected,renderer.pageCount)}
            }
        }finally{file.delete()}
        assertTrue(runCatching{buildProCollectionPdf(context,listOf(items.first(),items.last().copy(key=ProCollectionKey("id:other","id:site"))),"en")}.isFailure)
    }

    @Test fun specializedLayoutHasStablePageCountWithHeadersFootersAndLongObservations(){
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val d=newFireDocument("en").let{it.copy(countryProfile=newCountrySnapshot("SE","fire"),
            values=it.values+mapOf("project/customer" to "Customer","project/site" to "Building A","project/address" to "Street 1","project/installer" to "Installer","project/notes" to (1..180).joinToString("\n") { n -> "Observation $n: measured opening and installation condition recorded on site." }))}
        val projected=firePdfProjection(d)
        val settings=AppSettings(headerText="Company header",footerText="Company footer")
        fun render(total:Int?):Int{
            val doc=android.graphics.pdf.PdfDocument()
            return try{
                renderCustomReportPages(context,store,projected,doc,settings,includeSharedIdentity=false,documentTotal=total,localReportTotal=total)
            }finally{doc.close()}
        }
        val count=render(null)
        assertTrue("Actual report observations must span multiple pages",count>=2)
        assertEquals(count,render(count))
    }

    @Test fun allThreePreviewFilesArePrivateAndDoNotCountAsExports(){
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val prefs=context.getSharedPreferences("pdf_creation_counter",android.content.Context.MODE_PRIVATE)
        val before=prefs.getLong("saved_pdfs_since_ad_v2",0L)
        val store=CustomStore(context)
        val settings=ReportRepository(context).loadSettings()
        val fire=newFireDocument("en").copy(countryProfile=newCountrySnapshot("SE","fire"))
        val moisture=newMoisture("en").copy(countryProfile=newCountrySnapshot("EE","moisture"))
        val wet=fi.vladi.valvontapoytakirja.model.InspectionReport(pdfLanguage="en",countryProfile=newCountrySnapshot("EE","waterproofing"))
        val free=fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType="freeform",pdfLanguage="en",countryCode="EE",photosPerPdfPage=4)
        val creators=listOf<()->java.io.File>(
            {fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.generate(context,free,preview=true)},
            {fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator.generate(context,wet,settings,preview=true)},
            {generateCustomPdfFile(context,store,firePdfProjection(fire),"palokatkopoytakirja_",firePins(fire),includeSharedIdentity=false)},
            {generateCustomPdfFile(context,store,moistureProjection(moisture),"kosteusraportti_",moisturePins(moisture),includeSharedIdentity=false)}
        )
        for(create in creators){
            val file=create()
            try{
                assertEquals(context.cacheDir.canonicalFile,file.parentFile?.canonicalFile)
                assertTrue(file.length()>0L)
                val first=readProPreviewPage(file,0)
                val count=first.count
                try{assertEquals(0,first.index);assertTrue(count>0)}finally{first.bitmap.recycle()}
                val last=readProPreviewPage(file,count-1)
                try{assertEquals(count-1,last.index);assertEquals(count,last.count)}finally{last.bitmap.recycle()}
            }finally{file.delete()}
        }
        assertEquals(before,prefs.getLong("saved_pdfs_since_ad_v2",0L))
    }

    @Test fun referenceCatalogDoesNotAffectSpecializedPdfPages(){
        val context=androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val profile=newCountrySnapshot("SE","fire")
        val d=newFireDocument("en").copy(countryProfile=profile)
        fun generate(report:CustomDocument)=generateCustomPdfFile(context,store,firePdfProjection(report),"palokatkopoytakirja_",firePins(report),includeSharedIdentity=false)
        val original=generate(d)
        val withoutReferences=generate(d.copy(countryProfile=profile.copy(references=emptyList())))
        try{
            val a=readProPreviewPage(original,0)
            try{
                val b=readProPreviewPage(withoutReferences,0)
                try{
                    assertEquals(a.count,b.count)
                    assertTrue("Reference catalog must not change the rendered report",a.bitmap.sameAs(b.bitmap))
                }finally{b.bitmap.recycle()}
            }finally{a.bitmap.recycle()}
        }finally{original.delete();withoutReferences.delete()}
    }
}
