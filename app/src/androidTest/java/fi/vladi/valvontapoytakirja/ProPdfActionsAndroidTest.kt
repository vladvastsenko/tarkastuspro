package fi.vladi.valvontapoytakirja

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.accessibility.AccessibilityNodeInfo
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.storage.LocalPdfCopy
import fi.vladi.tarkastuspoytakirja.storage.saveApprovedPdfOnDevice
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import java.util.UUID
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProPdfActionsAndroidTest {
    @get:Rule val compose=createEmptyComposeRule()
    private val instrumentation get()=InstrumentationRegistry.getInstrumentation()
    private val context get()=instrumentation.targetContext

    @Test fun freeEditorDoesNotSaveOrOpenAnotherAppBeforeExplicitChoice() {
        assumeTrue(BuildConfig.OFFLINE_PREVIEW && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q)
        val prefs=context.getSharedPreferences("tarkastus_cloud_language",Context.MODE_PRIVATE)
        val guide=context.getSharedPreferences("tarkastus_guide_reminder",Context.MODE_PRIVATE)
        val oldLanguage=prefs.getString("ui_language",null); val oldGuide=guide.all["dont_show_again"] as? Boolean
        val repository=ReportRepository(context)
        val tag="ProAction${UUID.randomUUID().toString().take(8)}"
        val report=InspectionReport(siteAddress=tag,pdfLanguage="en")
        val chooser=instrumentation.addMonitor(IntentFilter(Intent.ACTION_CHOOSER),null,true)
        val documentPicker=instrumentation.addMonitor(IntentFilter(Intent.ACTION_CREATE_DOCUMENT),null,true)
        try {
            AppLanguage.save(context,"en"); guide.edit().putBoolean("dont_show_again",true).commit()
            repository.save(report)
            ActivityScenario.launch(MainActivity::class.java).use {
                compose.waitUntil(20_000){compose.onAllNodesWithTag("suite-management").fetchSemanticsNodes().isNotEmpty()}
                val title=context.createConfigurationContext(android.content.res.Configuration(context.resources.configuration).apply{
                    setLocale(java.util.Locale.ENGLISH)
                }).getString(R.string.report_valvonta)
                compose.onNodeWithText(title).performScrollTo().performClick()
                compose.onNodeWithText(tag).performScrollTo().performClick()
                fun open(){
                    compose.onAllNodesWithTag("pdf-action-menu").onFirst().performScrollTo().performClick()
                    compose.onNodeWithTag("pdf-save-local").assertIsDisplayed()
                    compose.onNodeWithTag("pdf-share").assertIsDisplayed()
                }
                open()
                assertTrue(downloads(tag).isEmpty())
                assertEquals(0,chooser.hits); assertEquals(0,documentPicker.hits)
                compose.onNodeWithTag("pdf-action-cancel").performClick()
                assertTrue(downloads(tag).isEmpty())

                open()
                compose.onNodeWithTag("pdf-save-local").performClick()
                answer(false)
                compose.waitUntil(10_000){compose.onAllNodes(hasTestTag("pdf-action-menu") and isEnabled()).fetchSemanticsNodes().isNotEmpty()}
                assertTrue(downloads(tag).isEmpty())
                assertEquals(0,chooser.hits); assertEquals(0,documentPicker.hits)

                open()
                compose.onNodeWithTag("pdf-save-local").performClick()
                answer(true)
                compose.waitUntil(20_000){downloads(tag).size==1}
                assertPdf(downloads(tag).single())
                assertEquals(0,chooser.hits); assertEquals(0,documentPicker.hits)

                open()
                assertEquals(0,chooser.hits)
                compose.onNodeWithTag("pdf-share").performClick()
                assertEquals(0,chooser.hits)
                answer(true)
                compose.waitUntil(20_000){chooser.hits==1}
                assertEquals(1,downloads(tag).size)
                assertEquals(0,documentPicker.hits)
            }
        }finally{
            instrumentation.removeMonitor(chooser); instrumentation.removeMonitor(documentPicker)
            downloads(tag).forEach { context.contentResolver.delete(it,null,null) }
            pdfRows(MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), "Documents/TarkastusPro/Raportit/PDF/Valvontapoytakirja/",tag)
                .forEach { context.contentResolver.delete(it,null,null) }
            repository.deleteReport(report.id)
            prefs.edit().apply{if(oldLanguage==null)remove("ui_language")else putString("ui_language",oldLanguage)}.commit()
            guide.edit().apply{if(oldGuide==null)remove("dont_show_again")else putBoolean("dont_show_again",oldGuide)}.commit()
        }
    }

    @Suppress("DEPRECATION")
    @Test fun allFivePdfGeneratorsCanCreateReadableLocalCopiesWithoutReplacingExistingFiles() = runBlocking {
        assertFalse("Legacy emulator must grant storage before process start",LocalPdfCopy.needsLegacyPermission(context))
        val label="ProCopy${UUID.randomUUID().toString().take(8)}"
        val wet=InspectionReport(siteAddress=label,pdfLanguage="en")
        val free=fi.vladi.tarkastuspoytakirja.model.InspectionReport(reportType="freeform",siteAddress=label,pdfLanguage="en")
        val fire=newFireDocument("en").copy(siteText=label)
        val moisture=newMoisture("en").copy(siteText=label)
        val store=CustomStore(context)
        val saved=mutableListOf<LocalPdfCopy.Saved>()
        fun generate(file:File,name:String):LocalPdfCopy.Saved =
            try{saveApprovedPdfOnDevice(context,file,name).also{saved+=it}}
            finally{file.delete();if(file.parentFile?.name?.startsWith("pdf-")==true)file.parentFile?.delete()}
        try {
            val settings=ReportRepository(context).loadSettings()
            val first=generate(ReportPdfGenerator.generate(context,wet,settings),"${label}_Wet.pdf")
            val repeat=generate(ReportPdfGenerator.generate(context,wet,settings),"${label}_Wet.pdf")
            assertNotEquals(first.uri,repeat.uri)
            assertNotEquals(first.name,repeat.name)
            generate(fi.vladi.tarkastuspoytakirja.pdf.ReportPdfGenerator.generate(context,free),"${label}_Free.pdf")
            val fireOutput=firePdfProjection(fire).let{it.copy(template=it.template.copy(title="${label}_Fire"))}
            val moistureOutput=moistureProjection(moisture).let{it.copy(template=it.template.copy(title="${label}_Moisture"))}
            assertNull(saveCustomPdfToDeviceConfirmed(context,store,fireOutput,"palokatkopoytakirja_",emptyList(),false){false})
            saved+=requireNotNull(saveCustomPdfToDeviceConfirmed(context,store,fireOutput,"palokatkopoytakirja_",emptyList(),false){true})
            saved+=requireNotNull(saveCustomPdfToDeviceConfirmed(context,store,moistureOutput,"kosteusraportti_",emptyList(),false){true})
            val key=ProCollectionKey("manual:customer","manual:$label")
            val combined=listOf(
                ProCollectionItem("v:${wet.id}","Waterproofing","","Customer",label,key,valvonta=wet),
                ProCollectionItem("free:${free.id}","Freeform","","Customer",label,key,freeform=free),
                ProCollectionItem("f:${fire.id}","Fire","","Customer",label,key,custom=fire),
                ProCollectionItem("m:${moisture.id}","Moisture","","Customer",label,key,custom=moisture)
            )
            val combinedFile=generate(buildProCollectionPdf(context,combined,"en"),"${label}_Combined.pdf")
            saved.forEach{assertPdf(it.uri)}
            assertTrue(pdfPageCount(combinedFile.uri)>=6)
            val bad=File.createTempFile("pro-not-pdf-",".pdf",context.cacheDir).apply{writeText("not PDF")}
            try {
                assertTrue(runCatching { saveApprovedPdfOnDevice(context,bad,"${label}_Bad.pdf") }.isFailure)
                if(Build.VERSION.SDK_INT>=Build.VERSION_CODES.Q) assertTrue(downloads("${label}_Bad").isEmpty())
                else assertFalse(File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                    "${LocalPdfCopy.FOLDER}/${label}_Bad.pdf").exists())
            } finally { bad.delete() }
        }finally{
            saved.forEach{
                if(it.uri.scheme=="file") File(requireNotNull(it.uri.path)).delete()
                else context.contentResolver.delete(it.uri,null,null)
            }
        }
        Unit
    }

    @Suppress("DEPRECATION")
    @Test fun legacyDownloadsPermissionDoesNotPublishPrivateRecordsOrDeleteOlderPhotos() {
        assumeTrue(Build.VERSION.SDK_INT < Build.VERSION_CODES.Q)
        assertFalse(LocalPdfCopy.needsLegacyPermission(context))
        val repository=ReportRepository(context)
        val freeRepository=fi.vladi.tarkastuspoytakirja.data.ReportRepository(context)
        val archive=fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
        val id=UUID.randomUUID().toString()
        val previousSettings=repository.loadSettings()
        val privateLogo=File(context.filesDir,"settings/$id.png").apply{parentFile?.mkdirs();writeText("synthetic")}
        val publicRoot=File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS),"TarkastusPro")
        val sentinel=File(publicRoot,"Raportit/Kuvat/$id.png").apply{parentFile?.mkdirs();writeText("leave this photo untouched")}
        val other=UUID.randomUUID().toString()
        val wet=InspectionReport(id=id)
        val free=fi.vladi.tarkastuspoytakirja.model.InspectionReport(id=id,reportType="freeform")
        try {
            repository.save(wet); freeRepository.save(free)
            repository.saveSettings(previousSettings.copy(logoPath=privateLogo.path))
            repository.saveCustomer(fi.vladi.valvontapoytakirja.model.CustomerProfile(id=id,name="Privacy customer"))
            repository.saveSite(fi.vladi.valvontapoytakirja.model.CustomerSite(id=other,customerId=id,name="Privacy object"))
            repository.saveInspector(fi.vladi.valvontapoytakirja.model.InspectorProfile(id=id,name="Privacy inspector"))
            assertNull(archive.archiveText(context,"test payload","Asetukset","$id.json"))
            freeRepository.archiveExistingData()
            archive.removeArchivedReportPhotos(context)
            assertEquals("leave this photo untouched",sentinel.readText())
            assertFalse(publicRoot.walkTopDown().any{it.isFile && it!=sentinel && (id in it.name || other in it.name)})
            assertTrue(File(context.filesDir,"reports/$id.json").isFile)
            assertTrue(File(context.filesDir,"tarkastus_reports/$id.json").isFile)
            assertTrue(File(context.filesDir,"customers/$id.json").isFile)
            assertTrue(File(context.filesDir,"customer_sites/$other.json").isFile)
            assertTrue(File(context.filesDir,"inspectors/$id.json").isFile)
        }finally{
            sentinel.delete();privateLogo.delete()
            repository.saveSettings(previousSettings)
            repository.deleteReport(id);freeRepository.deleteReport(id)
            repository.deleteInspector(id);repository.deleteSite(other);repository.deleteCustomer(id)
        }
    }

    private fun answer(yes:Boolean){
        val id="android:id/button"+if(yes)"1" else "2"
        val automation=instrumentation.uiAutomation
        automation.serviceInfo=automation.serviceInfo.apply{flags=flags or AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS}
        fun button()=automation.rootInActiveWindow?.findAccessibilityNodeInfosByViewId(id)?.firstOrNull()
        compose.waitUntil(20_000){button()!=null}
        assertTrue(requireNotNull(button()).performAction(AccessibilityNodeInfo.ACTION_CLICK))
    }
    private fun downloads(label:String)=pdfRows(MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
        "${Environment.DIRECTORY_DOWNLOADS}/${LocalPdfCopy.FOLDER}/",label)
    private fun pdfRows(collection:android.net.Uri,path:String,label:String):List<android.net.Uri> =
        context.contentResolver.query(collection,arrayOf(MediaStore.MediaColumns._ID),
            "${MediaStore.MediaColumns.RELATIVE_PATH} = ? AND ${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?",
            arrayOf(path,"%$label%"),null)?.use{rows->
            buildList{while(rows.moveToNext())add(android.content.ContentUris.withAppendedId(collection,rows.getLong(0)))}
        }.orEmpty()
    private fun assertPdf(uri:android.net.Uri)=assertTrue(pdfPageCount(uri)>0)
    private fun pdfPageCount(uri:android.net.Uri):Int =
        requireNotNull(context.contentResolver.openFileDescriptor(uri,"r")).use{descriptor->
            PdfRenderer(descriptor).use{it.pageCount}
        }
}
