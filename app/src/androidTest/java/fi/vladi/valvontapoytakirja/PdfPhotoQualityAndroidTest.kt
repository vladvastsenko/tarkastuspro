package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.pdf.PdfPhotoQuality
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.ReportPhoto
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfPhotoQualityAndroidTest {
    @Test fun fortyEightPhotosUseActualSlotsWithoutChangingLayoutOrEvidence(){
        org.junit.Assume.assumeTrue(android.os.Build.VERSION.SDK_INT >= 35)
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val folder=File(context.cacheDir,"pdf-photo-qa-"+System.nanoTime()).apply{mkdirs()}
        val outputs=mutableListOf<File>()
        val prefs=context.getSharedPreferences("pro_pdf_export_options",android.content.Context.MODE_PRIVATE)
        val old=prefs.getString("photo_quality",null)
        try{
            val bitmap=photographicFixture()
            val photoFiles=try{
                List(48){ index ->
                    val marked=index==47
                    val file=File(folder,if(marked)"marked_test.png" else "image_${index}.jpg")
                    val canvas=Canvas(bitmap)
                    val ink=Paint(Paint.ANTI_ALIAS_FLAG).apply{
                        color=if(marked) Color.RED else Color.WHITE
                        textSize=76f
                        style=Paint.Style.FILL
                    }
                    canvas.drawRect(20f,20f,480f,104f,Paint().apply{color=Color.DKGRAY})
                    canvas.drawText("QA ${index+1}",40f,92f,ink)
                    if(marked)canvas.drawRect(850f,610f,1810f,1060f,ink)
                    file.outputStream().use{assertTrue(bitmap.compress(if(marked)Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG,93,it))}
                    file
                }
            }finally{bitmap.recycle()}
            val hashes=photoFiles.map(::sha256)
            val report=InspectionReport(siteAddress="Synthetic QA 48",pdfLanguage="en",photosPerPdfPage=9,
                photos=photoFiles.mapIndexed{i,file->ReportPhoto(filePath=file.path,caption="Evidence caption ${i+1}")})
            fun pdf(mode:PdfPhotoQuality,doc:InspectionReport):File{
                PdfPhotoQuality.save(context,mode)
                return ReportPdfGenerator.generate(context,doc,AppSettings(),preview=true).also(outputs::add)
            }
            val high=pdf(PdfPhotoQuality.HIGH,report)
            val standard=pdf(PdfPhotoQuality.ORDINARY,report)
            val summaryHigh=summary(high)
            val summaryStandard=summary(standard)
            assertEquals(summaryHigh,summaryStandard)
            assertTrue(summaryStandard.count>=6)
            assertTrue(summaryStandard.captions.containsAll((1..48).map{"Evidence caption $it"}))
            assertTrue("Ordinary ${standard.length()} vs high ${high.length()}",standard.length()<high.length())
            android.util.Log.i("PRO_PDF_QUALITY","48 photos / 9 per page, ordinary=${standard.length()} B, high=${high.length()} B, pages=${summaryStandard.count}")
            val one=pdf(PdfPhotoQuality.ORDINARY,report.copy(photos=report.photos.take(4),photosPerPdfPage=1))
            val four=pdf(PdfPhotoQuality.ORDINARY,report.copy(photos=report.photos.take(4),photosPerPdfPage=4))
            assertEquals(summary(four).count+3,summary(one).count)
            assertEquals(hashes,photoFiles.map(::sha256))
            val preview=readProPreviewPage(standard,summaryStandard.count-1)
            assertEquals(summaryStandard.count,preview.count)
            try{
                var red=0
                for(y in 0 until preview.bitmap.height step 12)for(x in 0 until preview.bitmap.width step 12){
                    val color=preview.bitmap.getPixel(x,y)
                    if(Color.red(color)>200 && Color.green(color)<65 && Color.blue(color)<65)red++
                }
                assertTrue("Marked PNG should still be legible",red>30)
            }finally{preview.bitmap.recycle()}
        }finally{
            prefs.edit().apply{if(old==null)remove("photo_quality")else putString("photo_quality",old)}.commit()
            outputs.forEach{it.delete()}
            folder.deleteRecursively()
        }
    }

    private fun photographicFixture():Bitmap{
        val width=2800
        val height=1860
        val random=java.util.Random(4832L)
        val pixels=IntArray(width*height){ i->
            val x=i%width; val y=i/width
            val stone=if(y%124<4 || (x+y/124%2*149)%298<4) -22 else 0
            val pattern=(x*3+y*2)%57+random.nextInt(14)+stone
            Color.rgb(131+pattern,102+pattern,84+pattern)
        }
        return Bitmap.createBitmap(width,height,Bitmap.Config.ARGB_8888).apply{setPixels(pixels,0,width,0,0,width,height)}
    }

    private data class Summary(val count:Int,val pageSizes:List<Pair<Int,Int>>,val captions:List<String>)
    private fun summary(file:File):Summary {
        val sizes=mutableListOf<Pair<Int,Int>>()
        val captions=mutableListOf<String>()
        val descriptor=ParcelFileDescriptor.open(file,ParcelFileDescriptor.MODE_READ_ONLY)
        return PdfRenderer(descriptor).use{ renderer->
            repeat(renderer.pageCount){n->renderer.openPage(n).use{page->
                sizes.add(page.width to page.height)
                val text=page.textContents.joinToString("\n"){it.text}
                captions+=Regex("Evidence caption [0-9]+").findAll(text).map{it.value}
            }}
            Summary(renderer.pageCount,sizes,captions)
        }
    }

    private fun sha256(file:File):List<Byte> {
        val digest=MessageDigest.getInstance("SHA-256")
        file.inputStream().use{ input -> val bytes=ByteArray(32768); while(true){val n=input.read(bytes);if(n<0)break;digest.update(bytes,0,n)} }
        return digest.digest().toList()
    }
}
