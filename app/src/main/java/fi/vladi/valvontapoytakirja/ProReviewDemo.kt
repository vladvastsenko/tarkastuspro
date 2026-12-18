package fi.vladi.valvontapoytakirja

import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import fi.vladi.valvontapoytakirja.data.CatalogProduct
import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ProReviewAccessSection(review: ProReviewAccessStore) {
    if (!review.available) return
    var granted by remember(review) { mutableStateOf(review.active()) }
    var showCode by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var rejected by remember { mutableStateOf(false) }
    var cannotEnd by remember { mutableStateOf(false) }
    var showDemo by remember { mutableStateOf(false) }
    fun closeCode() {
        showCode = false
        code = ""
        rejected = false
    }
    if (!granted) {
        TextButton(onClick = { showCode = true }) { Text("Google Play review access") }
    } else {
        Text("Review access active · sample data only")
        OutlinedButton(
            onClick = { if (review.active()) showDemo = true else granted = false },
            modifier = Modifier.testTag("pro-review-open-demo"),
        ) {
            Text("Review demo")
        }
        TextButton(onClick = {
            cannotEnd = !review.deactivate()
            granted = review.active()
        }) { Text("End review access") }
        if (cannotEnd) Text("Unable to end review access.", color = MaterialTheme.colorScheme.error)
    }
    if (showCode) AlertDialog(
        onDismissRequest = ::closeCode,
        title = { Text("Google Play review access") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("For authorized Google Play reviewers. Activates the sample demo only; no purchase, free trial, personal data or Google account is required.")
                OutlinedTextField(
                    value = code, onValueChange = { code = it.take(128); rejected = false },
                    label = { Text("Review access code") },
                    singleLine = true, isError = rejected,
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (rejected) Text("Invalid or unavailable review access.", color = MaterialTheme.colorScheme.error)
            }
        },
        confirmButton = {
            Button(enabled = code.isNotBlank(), onClick = {
                if (review.activate(code)) {
                    granted = true
                    closeCode()
                } else rejected = true
            }) { Text("Activate") }
        },
        dismissButton = { TextButton(onClick = ::closeCode) { Text("Cancel") } },
    )
    if (showDemo && granted) ProReviewDemo(onClose = { showDemo = false })
}

/** The active app's repositories never receive this context or any demo files. */
private class DemoContext(base: Context, root: File) : ContextWrapper(base) {
    private val files = File(root, "files").apply { check(mkdirs()) }
    private val cache = File(root, "cache").apply { check(mkdirs()) }
    override fun getApplicationContext(): Context = this
    override fun getFilesDir(): File = files
    override fun getCacheDir(): File = cache
    override fun getSharedPreferences(name: String, mode: Int) =
        super.getSharedPreferences("pro_review_demo_" + name, mode)
}

private fun renderSample(context: Context, material: CatalogProduct): File =
    ReportPdfGenerator.generate(
        context,
        InspectionReport(
            siteAddress = "Sample site / Demo project", customerName = "Sample customer",
            siteName = "Demo project", clientOrRepresentative = "Sample representative",
            inspectorName = "Sample inspector", settingsSnapshotCreated = true,
            pdfLanguage = "en", materials = listOf(MaterialEntry(
                category = "Vedeneriste", manufacturer = material.manufacturer, productName = material.name,
            )), additionalNotes = "Google Play review demo. Sample data only. This is not a real inspection.",
        ),
        AppSettings(), preview = true,
    )

private fun validateSampleBackup(context: Context, pdf: File) {
    val zip = File(context.cacheDir, "Sample backup.zip")
    ZipOutputStream(zip.outputStream()).use {
        it.putNextEntry(ZipEntry("Sample inspection.pdf"))
        pdf.inputStream().use { source -> source.copyTo(it) }
        it.closeEntry()
    }
    ZipInputStream(zip.inputStream()).use {
        check(it.nextEntry?.name == "Sample inspection.pdf")
        check(it.readBytes().contentEquals(pdf.readBytes()))
        check(it.nextEntry == null)
    }
}

@Composable
private fun ProReviewDemo(onClose: () -> Unit) {
    val app = LocalContext.current.applicationContext
    val root = remember(app) { Files.createTempDirectory(app.cacheDir.toPath(), "review-pro-").toFile() }
    val demo = remember(root) { DemoContext(app, root) }
    val scope = rememberCoroutineScope()
    val materials = remember { MaterialCatalog.productsFor("vedeneriste") }
    var material by remember { mutableStateOf(materials.first()) }
    var chooseMaterial by remember { mutableStateOf(false) }
    var showSampleFolder by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var pdfToView by remember { mutableStateOf<File?>(null) }
    DisposableEffect(root) { onDispose { root.deleteRecursively() } }
    fun sample(backup: Boolean) {
        if (busy) return
        busy = true
        status = ""
        val chosen = material
        scope.launch {
            val result = try {
                withContext(Dispatchers.IO) {
                    val pdf = renderSample(demo, chosen)
                    if (backup) validateSampleBackup(demo, pdf)
                    pdf
                }
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                null
            }
            busy = false
            if (result == null) status = "Could not create the sample."
            else if (backup) status = "Sample ZIP backup verified."
            else pdfToView = result
        }
    }

    Dialog(
        onDismissRequest = { if (!busy) onClose() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(.90f).fillMaxHeight(.87f),
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(
                Modifier.fillMaxSize().testTag("pro-review-demo-panel")
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Review demo", style = MaterialTheme.typography.headlineSmall)
                Text("Sample data only. This demo works offline without ads. Your trial, subscription, saved reports, and Drive folders are unchanged.")
                Text("Materials catalog", style = MaterialTheme.typography.titleMedium)
                Box {
                    OutlinedButton(onClick = { chooseMaterial = true }, enabled = !busy) {
                        Text(material.manufacturer + " · " + material.name)
                    }
                    DropdownMenu(expanded = chooseMaterial, onDismissRequest = { chooseMaterial = false }) {
                        materials.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.manufacturer + " · " + item.name) },
                                onClick = { material = item; chooseMaterial = false },
                            )
                        }
                    }
                }
                OutlinedButton(onClick = { sample(backup = false) }, enabled = !busy) { Text("Preview sample inspection PDF") }
                OutlinedButton(
                    onClick = { sample(backup = true) }, enabled = !busy,
                    modifier = Modifier.testTag("pro-review-sample-backup"),
                ) { Text("Create and verify sample ZIP backup") }
                Text("Google Drive · simulated folder", style = MaterialTheme.typography.titleMedium)
                Text("This sample models a shared PDF folder. It does not connect to Google Drive or ask for an account.")
                OutlinedButton(onClick = { showSampleFolder = !showSampleFolder }, enabled = !busy) {
                    Text(if (showSampleFolder) "Close sample folder" else "Open sample folder")
                }
                if (showSampleFolder) TextButton(onClick = { sample(backup = false) }, enabled = !busy) {
                    Text("Open sample shared PDF")
                }
                if (busy) CircularProgressIndicator()
                if (status.isNotEmpty()) Text(status)
                TextButton(onClick = onClose, enabled = !busy) { Text("Close demo") }
            }
        }
    }
    pdfToView?.let { pdf ->
        ProPdfPreviewDialog(pdf, onClose = { pdfToView = null })
    }
}
