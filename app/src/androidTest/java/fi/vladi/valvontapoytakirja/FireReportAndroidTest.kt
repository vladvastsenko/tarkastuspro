package fi.vladi.valvontapoytakirja

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.plans.PlanPinStore
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class FireReportAndroidTest {
    @Test fun fireSaveConfirmsThenArchivesAReadableShareablePdf() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = CustomStore(context)
        val title = "Fire PDF " + UUID.randomUUID()
        val document = newFireDocument("en").let {
            it.copy(siteText=title, values=it.values+("project/site" to title))
        }
        var preview: java.io.File? = null
        assertNull(runBlocking { saveFireReportPdf(context,store,document) {
            assertTrue(it.isFile && it.length() > 0)
            preview = it
            false
        } })
        assertFalse(requireNotNull(preview).exists())
        val uri = requireNotNull(runBlocking { saveFireReportPdf(context,store,document) { file ->
            assertTrue(file.isFile && file.length() > 0)
            true
        } })
        try {
            PdfRenderer(requireNotNull(context.contentResolver.openFileDescriptor(uri,"r"))).use {
                assertTrue(it.pageCount > 0)
            }
            val share = firePdfShareIntent(uri)
            assertEquals(Intent.ACTION_SEND,share.action)
            assertEquals("application/pdf",share.type)
            assertEquals(uri,share.clipData?.getItemAt(0)?.uri)
            assertTrue(share.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        } finally {
            context.contentResolver.delete(uri,null,null)
        }
    }

    @Test fun exportFireReportWithNumberedPlanAndBeforePhoto() {
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val d=newFireDocument("fi")
        val id=d.template.sections.last().id
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Test plan",0,
            standalone=true, annotatedSnapshotName="${UUID.randomUUID()}_0.png", comment="Test comment")
        val path=requireNotNull(PlanPinStore.file(context,d.id,page.snapshotName,root="custom_reports"))
        val annotation=requireNotNull(PlanPinStore.file(context,d.id,page.annotatedSnapshotName,root="custom_reports"))
        path.parentFile?.mkdirs()
        val bitmap=Bitmap.createBitmap(480,640,Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        var photo:String?=null
        try {
            path.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
            bitmap.eraseColor(Color.BLUE)
            annotation.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
            bitmap.eraseColor(Color.GREEN)
            photo=store.saveBitmap(bitmap)
            val attached=withFirePin(withFirePages(d,listOf(page)),id,page.pin(.5f,.5f))
                .copy(values=d.values+mapOf("project/site" to "Test site",fireFieldId(id,"location") to "A1"),
                    attachments=mapOf(fireFieldId(id,"before") to listOf(requireNotNull(photo))))
            // Set pin after adding the fixture values to retain the serialized normalized coordinates.
            val report=withFirePin(attached,id,page.pin(.5f,.5f))
            store.saveDocument(report)
            assertEquals(1,firePins(report).size)
            val uri=exportCustomPdf(context,store,firePdfProjection(report),"palokatkopoytakirja_",firePins(report),includeSharedIdentity=false)
            requireNotNull(context.contentResolver.openFileDescriptor(uri,"r")).use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    assertTrue(renderer.pageCount>=2)
                    var markedPlanFound=false
                    var photoFound=false
                    // A long comment or legend can occupy pages after the marked plan.
                    for (index in 0 until renderer.pageCount) renderer.openPage(index).use { p ->
                        val image=Bitmap.createBitmap(p.width,p.height,Bitmap.Config.ARGB_8888)
                        try {
                            p.render(image,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            var red=0
                            var blue=0
                            var green=0
                            for(y in 0 until image.height) for(x in 0 until image.width) {
                                val c=image.getPixel(x,y)
                                if(Color.red(c)>150 && Color.green(c)<80 && Color.blue(c)<100) red++
                                if(Color.blue(c)>180 && Color.red(c)<60 && Color.green(c)<60) blue++
                                if(Color.green(c)>180 && Color.red(c)<60 && Color.blue(c)<60) green++
                            }
                            if (blue>1000 && red>20) markedPlanFound=true
                            if (green>1000) photoFound=true
                        } finally { image.recycle() }
                    }
                    assertTrue("The annotated plan and numbered marker must appear on the same PDF page",markedPlanFound)
                    assertTrue("The before-installation photograph must be rendered",photoFound)
                }
            }
            assertTrue(annotation.delete())
            assertTrue("Missing annotation must block PDF export",runCatching {
                exportCustomPdf(context,store,firePdfProjection(report),"palokatkopoytakirja_",firePins(report),includeSharedIdentity=false)
            }.isFailure)
        } finally {
            bitmap.recycle()
            store.deleteDocument(d.id)
            photo?.let { store.image(it).delete() }
            path.parentFile?.parentFile?.deleteRecursively()
        }
    }
}
