package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.graphics.Color
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import fi.vladi.valvontapoytakirja.cloud.writeBackupArchive
import fi.vladi.valvontapoytakirja.cloud.extractBackup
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
class FireReportBackupTest {
    @Test fun realImagesAndAnnotatedPlanAreValidatedBeforeRestore() {
        val temp=java.nio.file.Files.createTempDirectory("fire-backup").toFile()
        try {
            val source=File(temp,"files").apply { mkdirs() }
            val restored=File(temp,"restore").apply { mkdirs() }
            val store=CustomStore(File(source,"custom_reports"))
            val d=newFireDocument("fi")
            val id=d.template.sections.last().id
            val page=ReportPlanPage("${UUID.randomUUID()}_0.png","Plan",0,
                standalone=true, annotatedSnapshotName="${UUID.randomUUID()}_0.png", comment="Door")
            val dir=File(source,"custom_reports/${d.id}/plans").apply { mkdirs() }
            val bitmap=Bitmap.createBitmap(32,16,Bitmap.Config.ARGB_8888)
            val photo=try {
                bitmap.eraseColor(Color.WHITE)
                File(dir,page.snapshotName).outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
                bitmap.eraseColor(Color.RED)
                File(dir,page.annotatedSnapshotName).outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG,100,it)) }
                store.saveBitmap(bitmap)
            } finally { bitmap.recycle() }
            val field=fireFieldId(id,"before")
            val original=withFirePin(withFirePages(d,listOf(page)),id,page.pin(.3f,.6f))
                .copy(attachments=mapOf(field to listOf(photo)))
            val captioned=setProPhotoCaption(original,field,photo,"Marked penetration · Läbiviik")
            val edited=store.saveBitmap(Bitmap.createBitmap(32,16,Bitmap.Config.ARGB_8888).also{it.eraseColor(Color.BLUE)})
            val report=replaceProPhoto(captioned,field,photo,edited)
            assertEquals("Marked penetration · Läbiviik",proPhotoCaption(report,field,edited))
            assertEquals("",proPhotoCaption(report,field,photo))
            assertEquals("",proPhotoCaption(setProPhotos(report,field,emptyList()),field,edited))
            store.saveDocument(report)
            validateStagedFireReports(source)
            val shared=fi.vladi.valvontapoytakirja.cloud.CloudSyncManager.referencedCustomPaths(source)
            assertTrue("Edited photo must be selected for Drive", "custom_reports/$edited" in shared)
            assertFalse("Superseded photo must not be shared", "custom_reports/$photo" in shared)
            val zip=File(temp,"backup.zip")
            writeBackupArchive(source,zip)
            extractBackup(zip.inputStream(),restored)
            validateStagedFireReports(restored)
            val roundTrip=CustomStore(File(restored,"custom_reports")).load().documents.single()
            assertEquals(report,roundTrip)
            assertEquals("Marked penetration · Läbiviik",proPhotoCaption(roundTrip,field,edited))
            assertTrue(File(restored,"custom_reports/$edited").isFile)
            val annotation=File(restored,"custom_reports/${d.id}/plans/${page.annotatedSnapshotName}")
            assertTrue(annotation.delete())
            assertTrue(runCatching { validateStagedFireReports(restored) }.isFailure)
            assertTrue(File(dir,page.annotatedSnapshotName).exists())
        } finally { temp.deleteRecursively() }
    }
}
