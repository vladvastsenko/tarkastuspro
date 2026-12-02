package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.plans.PlanPinStore
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class MoistureReportAndroidTest {
    @Test fun exportHistoryChartAndAnnotatedPlan(){
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        var d=newMoisture("fi").copy(pdfLanguage="ru")
        val p=moisturePoints(d).single().id
        d=moistureUpdate(d,p,"material","Concrete")
        d=moistureUpdate(d,p,"location","Room A42")
        d=moistureUpdate(d,"project","site","Test site")
        d=moistureUpdate(d,"project","inspector","Test inspector")
        d=addMoistureReading(d,p,"fi")
        moistureReadings(d,p).forEachIndexed{i,r->
            val data=mapOf("date" to "2026-11-0${i+1}T12:00:00","material" to "Concrete","method" to "borehole","unit" to "rh",
                "value" to (88-i*5).toString(),"depth" to "40","instrument" to "SHM40","serial" to "123","series" to "A")
            d=d.copy(values=d.values+data.mapKeys{moistureId(r.id,it.key)})
        }
        val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Test plan",0,standalone=true,annotatedSnapshotName="${UUID.randomUUID()}_0.png")
        val original=requireNotNull(PlanPinStore.file(context,d.id,page.snapshotName,root="custom_reports"))
        val annotation=requireNotNull(PlanPinStore.file(context,d.id,page.annotatedSnapshotName,root="custom_reports"))
        original.parentFile?.mkdirs()
        val bitmap=Bitmap.createBitmap(480,640,Bitmap.Config.ARGB_8888)
        var photo:String?=null
        try{
            bitmap.eraseColor(Color.WHITE)
            original.outputStream().use{assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))}
            bitmap.eraseColor(Color.BLUE)
            annotation.outputStream().use{assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it))}
            bitmap.eraseColor(Color.GREEN)
            photo=store.saveBitmap(bitmap)
            d=moistureWithPin(moistureWithPages(d,listOf(page)),p,page.pin(.5f,.5f))
            d=d.copy(attachments=mapOf(moistureId(p,"photos") to listOf(requireNotNull(photo))))
            store.saveDocument(d)
            assertTrue(moistureExportIssues(d,"fi").isEmpty())
            val trends=moistureTrends(d,p).map{"#1" to it}
            assertEquals(1,trends.size)
            val uri=exportCustomPdf(context,store,moistureProjection(d),"kosteusraportti_",moisturePins(d),false,trends)
            requireNotNull(context.contentResolver.openFileDescriptor(uri,"r")).use{descriptor->
                PdfRenderer(descriptor).use{renderer->
                    assertTrue(renderer.pageCount>=3)
                    var plan=false;var photograph=false;var chart=false
                    for(index in 0 until renderer.pageCount)renderer.openPage(index).use{pg->
                        val image=Bitmap.createBitmap(pg.width,pg.height,Bitmap.Config.ARGB_8888)
                        try{
                            pg.render(image,null,null,PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            var blue=0;var green=0;var line=0
                            for(y in 0 until image.height)for(x in 0 until image.width){
                                val c=image.getPixel(x,y)
                                if(Color.blue(c)>180 && Color.red(c)<60 && Color.green(c)<60)blue++
                                if(Color.green(c)>180 && Color.red(c)<60 && Color.blue(c)<60)green++
                                if(Color.red(c) in 25..50 && Color.green(c) in 80..105 && Color.blue(c) in 140..165)line++
                            }
                            if(blue>1000)plan=true
                            if(green>1000)photograph=true
                            if(line>100)chart=true
                        }finally{image.recycle()}
                    }
                    assertTrue(plan);assertTrue(photograph);assertTrue(chart)
                }
            }
            assertTrue(annotation.delete())
            assertTrue(runCatching{exportCustomPdf(context,store,moistureProjection(d),"kosteusraportti_",moisturePins(d),false,trends)}.isFailure)
        }finally{
            bitmap.recycle()
            store.deleteDocument(d.id)
            photo?.let{store.image(it).delete()}
            original.parentFile?.parentFile?.deleteRecursively()
        }
    }
}
