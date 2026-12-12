package fi.vladi.valvontapoytakirja

import android.app.Activity
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess
import fi.vladi.tarkastuspoytakirja.ReportWorkAccess
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.InspectionReport
import java.io.File
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProPhotoResultAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    // Keeps the app's buttons, launch contracts, result parsing, file provider and storage real.
    // Only the external app's response is supplied by the test.
    private class ExternalResult(private val context: Context) : ActivityResultRegistryOwner {
        var request: Int? = null
        var opened: Intent? = null

        override val activityResultRegistry = object : ActivityResultRegistry() {
            override fun <I, O> onLaunch(
                requestCode: Int, contract: ActivityResultContract<I, O>, input: I,
                options: ActivityOptionsCompat?
            ) {
                request = requestCode
                opened = contract.createIntent(context, input)
            }
        }

        fun finish(result: Intent? = null) {
            assertTrue(activityResultRegistry.dispatchResult(checkNotNull(request), Activity.RESULT_OK, result))
            request = null
            opened = null
        }

        @Suppress("DEPRECATION")
        fun capture() {
            val launch = checkNotNull(opened)
            assertEquals(MediaStore.ACTION_IMAGE_CAPTURE, launch.action)
            val output = checkNotNull(launch.getParcelableExtra<Uri>(MediaStore.EXTRA_OUTPUT))
            image(context, output)
        }
    }

    private companion object {
        fun image(context: Context, target: Uri) {
            val bitmap = Bitmap.createBitmap(20, 20, Bitmap.Config.ARGB_8888)
            try {
                bitmap.eraseColor(android.graphics.Color.RED)
                checkNotNull(context.contentResolver.openOutputStream(target, "wt")).use {
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it))
                }
            } finally { bitmap.recycle() }
        }

        fun picked(context: Context, uris: List<Uri>) = Intent().apply {
            clipData = ClipData.newUri(context.contentResolver, "Photos", uris.first()).also {
                for (other in uris.drop(1)) it.addItem(ClipData.Item(other))
            }
        }

        fun uri(context: Context, file: File) =
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    @Test fun waterproofingGalleryAndCameraSurviveRestorationAndPersistInTheSameReport() {
        val context = compose.activity
        val registry = ExternalResult(context)
        val restore = StateRestorationTester(compose)
        val repository = ReportRepository(context)
        val report = InspectionReport(siteAddress = "photo-result-waterproof-" + java.util.UUID.randomUUID())
        val selected = List(2) { File.createTempFile("pro-picked-", ".jpg", context.cacheDir) }
        val allowed = mutableStateOf(true)
        try {
            repository.save(report)
            val uris = selected.map { uri(context, it).also { source -> image(context, source) } }
            restore.setContent {
                CompositionLocalProvider(
                    LocalActivityResultRegistryOwner provides registry,
                    LocalReportWorkAccess provides ReportWorkAccess(allowed.value, tryBegin = { allowed.value }),
                ) { MaterialTheme { ValvontaApp() } }
            }
            compose.onNodeWithText(report.siteAddress).performScrollTo().performClick()
            val gallery = compose.onNodeWithText(context.getString(R.string.ui_gallery))
            val camera = compose.onNodeWithText(context.getString(R.string.ui_camera))

            gallery.performScrollTo().assertIsEnabled().performClick()
            compose.runOnIdle { assertNotNull(registry.opened) }
            restore.emulateSavedInstanceStateRestore()
            // Free is not allowed to start more editing offline, but must keep an accepted result.
            compose.runOnIdle { allowed.value = false; registry.finish(picked(context, uris)) }
            compose.waitUntil(20_000) {
                repository.listReports().firstOrNull { it.id == report.id }?.photos?.size == 2
            }
            gallery.performScrollTo().assertIsNotEnabled()

            compose.runOnIdle { allowed.value = true }
            camera.performScrollTo().assertIsEnabled().performClick()
            compose.runOnIdle { registry.capture() }
            restore.emulateSavedInstanceStateRestore()
            compose.runOnIdle { registry.finish() }
            compose.waitUntil(20_000) {
                repository.listReports().firstOrNull { it.id == report.id }?.photos?.size == 3
            }
            assertTrue(repository.listReports().first { it.id == report.id }.photos
                .all { File(it.filePath).length() > 0L && android.graphics.BitmapFactory.decodeFile(it.filePath)?.let { image -> image.recycle(); true } == true })
        } finally {
            selected.forEach { it.delete() }
            repository.deleteReport(report.id)
        }
    }

    @Test fun sharedEditorImportsDocumentProviderImageAndRestoredCameraResult() {
        val context = compose.activity
        val registry = ExternalResult(context)
        val restore = StateRestorationTester(compose)
        val store = CustomStore(context.applicationContext)
        val source = File.createTempFile("pro-document-", ".jpg", context.cacheDir)
        val staged = java.util.concurrent.CopyOnWriteArraySet<String>()
        val allowed = mutableStateOf(true)
        try {
            val sourceUri = uri(context, source).also { image(context, it) }
            restore.setContent {
                var photos by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
                CompositionLocalProvider(
                    LocalActivityResultRegistryOwner provides registry,
                    LocalReportWorkAccess provides ReportWorkAccess(allowed.value, tryBegin = { allowed.value }),
                ) {
                    MaterialTheme {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            CustomPhotos(photos, store, { names ->
                                staged.addAll(names)
                                photos = ArrayList(names)
                            }, { error("Could not import test photo") }, customLabels("en"), {})
                        }
                    }
                }
            }
            compose.onNodeWithText(context.getString(R.string.ui_gallery)).assertIsEnabled().performClick()
            compose.runOnIdle {
                assertEquals(Intent.ACTION_GET_CONTENT, registry.opened?.action)
                registry.finish(picked(context, listOf(sourceUri)))
            }
            val cards = compose.onAllNodes(hasTestTagPrefix("custom-photo-"))
            compose.waitUntil(20_000) { cards.fetchSemanticsNodes().size == 1 }
            compose.onNodeWithText(context.getString(R.string.ui_camera)).assertIsEnabled().performClick()
            compose.runOnIdle { registry.capture() }
            restore.emulateSavedInstanceStateRestore()
            compose.runOnIdle { allowed.value = false; registry.finish() }
            // The second card may be below the viewport after restore; verify the committed result.
            try {
                compose.waitUntil(20_000) { staged.size == 2 }
            } catch (failure: androidx.compose.ui.test.ComposeTimeoutException) {
                throw AssertionError("Camera callback did not commit: names=$staged, visible cards=${cards.fetchSemanticsNodes().size}", failure)
            }
            compose.onNodeWithText(context.getString(R.string.ui_gallery)).assertIsNotEnabled()
            assertTrue(staged.all { store.image(it).length() > 0 })
        } finally {
            source.delete()
            staged.forEach { store.image(it).delete() }
        }
    }

    private fun hasTestTagPrefix(prefix: String) = SemanticsMatcher("test tag starts with " + prefix) {
        it.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { "" }.startsWith(prefix)
    }
}
