package fi.vladi.valvontapoytakirja

import android.graphics.Bitmap
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.plans.PlanPin
import fi.vladi.tarkastuspoytakirja.plans.PlanPinButton
import fi.vladi.tarkastuspoytakirja.plans.PlanPinStore
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class Android16PlanUiTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun markAndSaveFromTopOfFullScreenPlan() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals(36, context.applicationInfo.targetSdkVersion)
        assertTrue("Android 16 emulator required", Build.VERSION.SDK_INT >= 36)
        val prefs = context.getSharedPreferences("tarkastus_cloud_language", android.content.Context.MODE_PRIVATE)
        val previous = prefs.getString("ui_language", null)
        AppLanguage.save(context, "en")
        val id = UUID.randomUUID().toString()
        val page = ReportPlanPage("${UUID.randomUUID()}_0.png", "Test plan", 0)
        val file = requireNotNull(PlanPinStore.file(context, id, page.snapshotName))
        requireNotNull(file.parentFile).mkdirs()
        val bitmap = Bitmap.createBitmap(480, 640, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)
        try {
            file.outputStream().use { assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            assertTrue("Plan fixture must exist before opening the dialog", file.isFile)
            val decoded = requireNotNull(PlanPinStore.loadDisplay(context, id, page)) { "Plan fixture cannot be decoded" }
            assertEquals(480, decoded.width)
            assertEquals(640, decoded.height)
            decoded.recycle()
            val saved = mutableStateOf<PlanPin?>(null)
            compose.setContent {
                MaterialTheme {
                    Surface(modifier = Modifier.fillMaxSize()) {
                        PlanPinButton(id, 1, saved.value, listOf(page), emptyList()) { saved.value = it }
                    }
                }
            }
            // Open via the button's accessibility action; actual marker placement still uses touch.
            compose.onNodeWithText("Mark on plan").assertIsDisplayed().performClick()
            try {
                compose.waitUntil(60_000) {
                    compose.onAllNodesWithTag("plan-pin-dialog", useUnmergedTree = true)
                        .fetchSemanticsNodes().isNotEmpty()
                }
                compose.waitUntil(60_000) {
                    val failed = compose.onAllNodesWithTag("plan-pin-load-error", useUnmergedTree = true)
                        .fetchSemanticsNodes().isNotEmpty()
                    check(!failed) { "Plan dialog reported a snapshot loading error" }
                    compose.onAllNodesWithTag("plan-pin-canvas", useUnmergedTree = true)
                        .fetchSemanticsNodes().isNotEmpty()
                }
            } catch (failure: Throwable) {
                val roots = compose.onAllNodes(isRoot(), useUnmergedTree = true)
                roots.fetchSemanticsNodes().indices.forEach { index ->
                    roots[index].printToLog("Android16PlanUiTest")
                }
                throw failure
            }
            val save = compose.onNodeWithTag("plan-pin-save", useUnmergedTree = true)
            val canvas = compose.onNodeWithTag("plan-pin-canvas", useUnmergedTree = true)
            save.assertIsDisplayed().assertIsNotEnabled()
            assertTrue("Save must be above the drawing area",
                save.fetchSemanticsNode().boundsInRoot.bottom <= canvas.fetchSemanticsNode().boundsInRoot.top)
            canvas.performTouchInput { click(center) }
            save.assertIsEnabled().performTouchInput { click(center) }
            compose.runOnIdle {
                val pin = requireNotNull(saved.value)
                assertTrue(pin.valid())
                assertEquals(page.snapshotName, pin.snapshotName)
                assertEquals(0.5f, pin.x, 0.06f)
                assertEquals(0.5f, pin.y, 0.06f)
            }
        } finally {
            bitmap.recycle()
            file.parentFile?.parentFile?.deleteRecursively()
            if (previous != null) prefs.edit().putString("ui_language", previous).commit()
            else prefs.edit().remove("ui_language").commit()
        }
    }

    @Test fun previewNavigatesPagesAndDeletesPrivateFileOnClose(){
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val file=java.io.File.createTempFile("pro-preview-test-", ".pdf", context.cacheDir)
        val document=android.graphics.pdf.PdfDocument()
        try{
            for(i in 1..2){
                val page=document.startPage(android.graphics.pdf.PdfDocument.PageInfo.Builder(595,842,i).create())
                page.canvas.drawText("Page "+i,40f,40f,android.graphics.Paint())
                document.finishPage(page)
            }
            file.outputStream().use{document.writeTo(it)}
        }finally{document.close()}
        val opened=mutableStateOf(true)
        try{
            compose.setContent{MaterialTheme{if(opened.value)ProPdfPreviewDialog(file){opened.value=false}}}
            fun awaitPage(label:String){
                compose.waitUntil(60_000){
                    compose.onAllNodesWithContentDescription(label,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()
                }
            }
            awaitPage("1 / 2")
            compose.onNodeWithTag("pro-preview-next",useUnmergedTree=true).performClick()
            awaitPage("2 / 2")
            compose.onNodeWithTag("pro-preview-next",useUnmergedTree=true).assertIsNotEnabled()
            compose.onNodeWithTag("pro-preview-previous",useUnmergedTree=true).performClick()
            awaitPage("1 / 2")
            compose.onNodeWithTag("pro-preview-close",useUnmergedTree=true).performClick()
            compose.waitUntil(30_000){!file.exists()}
        }finally{file.delete()}
    }

    @Test fun allPhotoCardsRemainInOneScrollableForm(){
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val image=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888)
        val names=try{List(10){store.saveBitmap(image)}}finally{image.recycle()}
        try{
            compose.setContent{
                MaterialTheme{
                    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())){
                        CustomPhotos(names,store,{}, {},customLabels("en"),{},captionFor={"Caption "+it},onCaption={_,_->})
                    }
                }
            }
            compose.onNodeWithTag("custom-photo-"+names.first(),useUnmergedTree=true).performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("custom-photo-"+names.last(),useUnmergedTree=true).performScrollTo().assertIsDisplayed()
            compose.onNodeWithTag("custom-photo-"+names.first(),useUnmergedTree=true).performScrollTo().assertIsDisplayed()
        }finally{names.forEach{store.image(it).delete()}}
    }
    @Test fun fireEntryAndEarlierPhotoStayVisibleWhenAddingAnotherEntry(){
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val draft=newFireDocument("en")
        val section=draft.template.sections.last().id
        val bmp=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888)
        val photo=try{store.saveBitmap(bmp)}finally{bmp.recycle()}
        val saved=draft.copy(siteText="Visibility test "+draft.id,attachments=mapOf(fireFieldId(section,"before") to listOf(photo)))
        store.saveDocument(saved)
        try{
            compose.setContent{MaterialTheme{FireReportScreen(onBack={})}}
            compose.waitUntil(60_000){compose.onAllNodesWithTag("fire-open-"+saved.id,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
            compose.onNodeWithTag("fire-open-"+saved.id,useUnmergedTree=true).performScrollTo().performClick()
            compose.onNodeWithTag("fire-add-entry",useUnmergedTree=true).performScrollTo().performClick()
            compose.onNodeWithTag("fire-section-"+section,useUnmergedTree=true).assertExists()
            compose.onNodeWithTag("custom-photo-"+photo,useUnmergedTree=true).performScrollTo().assertIsDisplayed()
        }finally{store.deleteDocument(saved.id);store.image(photo).delete()}
    }
    @Test fun previousMeasurementAndPointStayVisibleWhenAddingNewOnes(){
        val context=InstrumentationRegistry.getInstrumentation().targetContext
        val store=CustomStore(context)
        val draft=newMoisture("en")
        val point=moisturePoints(draft).single().id
        val reading=moistureReadings(draft,point).single().id
        val bmp=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888)
        val photo=try{store.saveBitmap(bmp)}finally{bmp.recycle()}
        val saved=draft.copy(siteText="Visibility test "+draft.id,attachments=mapOf(moistureId(reading,"photos") to listOf(photo)))
        store.saveDocument(saved)
        try{
            compose.setContent{MaterialTheme{MoistureReportScreen(onBack={})}}
            compose.waitUntil(60_000){compose.onAllNodesWithTag("moisture-open-"+saved.id,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()}
            compose.onNodeWithTag("moisture-open-"+saved.id,useUnmergedTree=true).performScrollTo().performClick()
            compose.onNodeWithTag("moisture-add-reading-"+point,useUnmergedTree=true).performScrollTo().performClick()
            compose.onNodeWithTag("moisture-reading-"+reading,useUnmergedTree=true).assertExists()
            compose.onNodeWithTag("moisture-add-point",useUnmergedTree=true).performScrollTo().performClick()
            compose.onNodeWithTag("moisture-point-"+point,useUnmergedTree=true).assertExists()
            compose.onNodeWithTag("custom-photo-"+photo,useUnmergedTree=true).performScrollTo().assertIsDisplayed()
        }finally{store.deleteDocument(saved.id);store.image(photo).delete()}
    }
}
