package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.storage.PdfAction
import fi.vladi.tarkastuspoytakirja.storage.PdfActionButton
import fi.vladi.tarkastuspoytakirja.storage.saveApprovedPdfOnDevice
import fi.vladi.tarkastuspoytakirja.storage.showLocalPdfSaved


import fi.vladi.tarkastuspoytakirja.SuiteActionFlow

import fi.vladi.tarkastuspoytakirja.SuiteDangerText

import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton
import fi.vladi.tarkastuspoytakirja.SuiteCard as Card
import fi.vladi.tarkastuspoytakirja.SuiteStatusCard

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import androidx.core.content.FileProvider
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.MainActivity as TarkastusMainActivity
import fi.vladi.valvontapoytakirja.cloud.CloudBackupScreen
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.CustomerProfile
import fi.vladi.valvontapoytakirja.model.CustomerSite
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.pdf.ProductDisplay
import fi.vladi.valvontapoytakirja.pdf.WaterproofingCatalogDisplay
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.model.ReportPhoto
import fi.vladi.valvontapoytakirja.model.SiteFieldValue
import fi.vladi.valvontapoytakirja.pdf.ReportPdfGenerator
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val WATERPROOFING_FAMILY_CATEGORIES = setOf(
    "pohjuste (primer)",
    "vedeneriste",
    "kaivolaippa / lattiakaivovahvike",
    "nurkkavahvike / vahvikenauha",
    "läpivientivahvike",
    "läpivientien tiivistysmassa",
    "kiinnityslaasti"
)

private fun isWaterproofingFamilyCategory(category: String): Boolean =
    category.trim().lowercase() in WATERPROOFING_FAMILY_CATEGORIES

@Composable
internal fun ValvontaApp(
    createImmediately: Boolean = false,
    initialShowSettings: Boolean = false,
    onBackToLauncher: () -> Unit = {},
    onBackFromSettings: () -> Unit = {},
    reportListEffect: @Composable () -> Unit = {}
) {
    val context = LocalContext.current
    val work = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current
    val repository = remember { ReportRepository(context) }
    var reports by remember { mutableStateOf(repository.listReports()) }
    var templates by remember { mutableStateOf(repository.listTemplates()) }
    var appSettings by remember { mutableStateOf(repository.loadSettings()) }
    var customers by remember { mutableStateOf(repository.listCustomers()) }
    var inspectors by remember { mutableStateOf(repository.listInspectors()) }
    var sites by remember { mutableStateOf(repository.listSites()) }
    var showSettings by remember { mutableStateOf(initialShowSettings) }
    // Keep only identifiers in Android saved state. The report itself and its images stay on disk.
    var activeReportId by rememberSaveable { mutableStateOf<String?>(null) }
    var currentReport by remember { mutableStateOf(reports.firstOrNull { it.id == activeReportId }) }
    var pendingCameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingCameraReportId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingGalleryReportId by rememberSaveable { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var pendingSaveJob by remember { mutableStateOf<Job?>(null) }
    var pdfBusy by remember { mutableStateOf(false) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var pendingGalleryJob by remember { mutableStateOf<Job?>(null) }
    var pendingSettingsSaveJob by remember { mutableStateOf<Job?>(null) }

    fun saveAppSettings(settings: AppSettings) {
        appSettings = settings
        pendingSettingsSaveJob?.cancel()
        pendingSettingsSaveJob = coroutineScope.launch {
            delay(300)
            withContext(Dispatchers.IO) { repository.saveSettings(settings) }
        }
    }

    fun applySettingsSnapshot(report: InspectionReport): InspectionReport {
        val onlyInspector = inspectors.singleOrNull()
        val profile=newCountrySnapshot(appSettings.defaultCountryCode,"waterproofing")
        val configured=changeValvontaCountry(report,profile).let{value->
            if(!permitsFinnishProductCatalog(profile) && report.materials.all{it.productName.isBlank() && it.notes.isBlank()})
                value.copy(materials=value.materials.map{it.copy(manufacturer="")}) else value
        }
        return configured.copy(
            inspectorName = onlyInspector?.name ?: appSettings.inspectorName.ifBlank { report.inspectorName },
            inspectorCertificateNumber = onlyInspector?.certificateNumber ?: appSettings.inspectorCertificateNumber.ifBlank { report.inspectorCertificateNumber },
            inspectorPhone = onlyInspector?.phone ?: appSettings.inspectorPhone.ifBlank { report.inspectorPhone },
            inspectorEmail = onlyInspector?.email ?: appSettings.inspectorEmail.ifBlank { report.inspectorEmail },
            signatureStrokes = onlyInspector?.signatureStrokes ?: appSettings.signatureStrokes.ifEmpty { report.signatureStrokes },
            signatureImagePath = onlyInspector?.signatureImagePath ?: appSettings.signatureImagePath,
            logoPath = appSettings.logoPath,
            headerText = appSettings.headerText,
            footerText = appSettings.footerText,
            settingsSnapshotCreated = true
        )
    }

    var approvedDraft by remember { mutableStateOf(false) }
    fun saveReport(report: InspectionReport, previouslyAccepted: Boolean = false) {
        if (!previouslyAccepted && !work.tryBegin()) return
        approvedDraft = true
        val isNewReport = currentReport == null
        activeReportId = report.id
        currentReport = report
        if (isNewReport) reports = listOf(report) + reports.filterNot { it.id == report.id }
        val previousSave = pendingSaveJob
        previousSave?.cancel()
        pendingSaveJob = coroutineScope.launch {
            previousSave?.join()
            if (!isNewReport) delay(350)
            try {
                val latestReports = withContext(Dispatchers.IO) {
                    repository.save(report)
                    repository.listReports()
                }
                reports = latestReports
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.widget.Toast.makeText(context, error.localizedMessage ?: "Unable to save report", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }

    fun showPhotoError() {
        android.widget.Toast.makeText(context, customLabels(AppLanguage.selected(context))[24], android.widget.Toast.LENGTH_LONG).show()
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraPath?.let(::File)
        val reportId = pendingCameraReportId
        pendingCameraPath = null
        pendingCameraReportId = null
        val report = currentReport
        if (success && file != null && report != null && report.id == reportId && file.length() > 0) {
            saveReport(report.copy(photos = report.photos + ReportPhoto(filePath = file.absolutePath)), previouslyAccepted = true)
        } else {
            file?.delete()
            if (success && report?.id == reportId) showPhotoError()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(12)
    ) { uris ->
        val reportId = pendingGalleryReportId
        pendingGalleryReportId = null
        if (reportId != null && currentReport?.id == reportId && uris.isNotEmpty()) {
            pendingGalleryJob = coroutineScope.launch {
                val imported = withContext(Dispatchers.IO) {
                    uris.mapNotNull { uri ->
                        repository.importPhoto(reportId, uri)?.let { ReportPhoto(filePath = it.absolutePath) }
                    }
                }
                val latest = currentReport
                if (latest?.id == reportId) {
                    if (imported.isNotEmpty()) saveReport(latest.copy(photos = latest.photos + imported), previouslyAccepted = true)
                    if (imported.size != uris.size) showPhotoError()
                }
            }
        }
    }

    var pendingSettingsLogo by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val settingsLogoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val onImported = pendingSettingsLogo
        pendingSettingsLogo = null
        if (uri != null && onImported != null) {
            repository.importSettingsLogo(uri)?.let { logo -> onImported(logo.absolutePath) }
        }
    }

    var pendingInspectorSignature by remember { mutableStateOf<Pair<String, (String) -> Unit>?>(null) }
    val inspectorSignatureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val pending = pendingInspectorSignature
        pendingInspectorSignature = null
        if (uri != null && pending != null) {
            repository.importInspectorSignature(pending.first, uri)?.let { image ->
                pending.second(image.absolutePath)
            }
        }
    }

    var pendingSettingsSignature by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val settingsSignatureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val onImported = pendingSettingsSignature
        pendingSettingsSignature = null
        if (uri != null && onImported != null) {
            repository.importSettingsSignature(uri)?.let { signature -> onImported(signature.absolutePath) }
        }
    }

    LaunchedEffect(Unit) {
        if (createImmediately && currentReport == null) saveReport(applySettingsSnapshot(InspectionReport(workStartDate = LocalDate.now().toString())))
    }
    val active = currentReport
    fun closeReport() {
        coroutineScope.launch {
            try {
                pendingGalleryJob?.join()
                pendingSaveJob?.cancel()
                pendingSaveJob?.join()
                val latest = currentReport ?: return@launch
                reports = withContext(Dispatchers.IO) {
                    if (approvedDraft) repository.save(latest)
                    repository.listReports()
                }
                approvedDraft = false
                activeReportId = null
                currentReport = null
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                android.widget.Toast.makeText(context, error.localizedMessage ?: "Unable to save report", android.widget.Toast.LENGTH_LONG).show()
            }
        }
    }
    androidx.activity.compose.BackHandler {
        if (!pdfBusy) { if (currentReport == null) onBackToLauncher() else closeReport() }
    }
    if (active == null && showSettings) {
        SettingsScreen(
            settings = appSettings,
            customers = customers,
            inspectors = inspectors,
            onSaveInspector = { inspector ->
                repository.saveInspector(inspector)
                inspectors = repository.listInspectors()
            },
            onPickInspectorSignature = { inspector, onImported ->
                pendingInspectorSignature = inspector.id to onImported
                inspectorSignatureLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onDeleteInspector = { id ->
                repository.deleteInspector(id)
                inspectors = repository.listInspectors()
            },
            sites = sites,
            onSettingsChange = ::saveAppSettings,
            onSaveCustomer = { customer ->
                repository.saveCustomer(customer)
                customers = repository.listCustomers()
            },
            onDeleteCustomer = { id ->
                repository.deleteCustomer(id)
                customers = repository.listCustomers()
                sites = repository.listSites()
            },
            onSaveSite = { site ->
                repository.saveSite(site)
                sites = repository.listSites()
            },
            onDeleteSite = { id ->
                repository.deleteSite(id)
                sites = repository.listSites()
            },
            onPickLogo = { onImported ->
                pendingSettingsLogo = onImported
                settingsLogoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onPickSignature = { onImported ->
                pendingSettingsSignature = onImported
                settingsSignatureLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onBack = onBackFromSettings
        )
    } else if (active == null) {
        reportListEffect()
        HomeScreen(
            reports = reports,
            templates = templates,
            onCreateFromTemplate = { template ->
                saveReport(applySettingsSnapshot(template.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    createdAt = LocalDate.now().toString(),
                    templateName = "",
                    planPages = emptyList(),
                    photos = emptyList(),
                    signatureStrokes = emptyList(),
                    signatureImagePath = ""
                )))
            },
            onCreate = {
                val newReport = InspectionReport(
                    inspectionDate = LocalDate.now().toString(),
                    workStartDate = LocalDate.now().toString()
                )
                saveReport(applySettingsSnapshot(newReport))
            },
            onOpen = { approvedDraft = false; activeReportId = it.id; currentReport = it },
            onDelete = { report ->
                if (work.tryBegin()) {
                    repository.deleteReport(report.id)
                    reports = repository.listReports()
                }
            },
            onBackToLauncher = onBackToLauncher
        )
    } else {
        EditorScreen(
            report = active,
            inspectors = inspectors,
            customers = customers,
            sites = sites,
            onChange = { saveReport(it) },
            onAcceptedAttachment = { saveReport(it, previouslyAccepted = true) },
            pdfBusy = pdfBusy,
            onBack = { if (!pdfBusy) closeReport() },
            onCamera = {
                if (work.tryBegin() && pendingCameraReportId == null && pendingGalleryReportId == null) {
                    pendingCameraReportId = active.id
                    coroutineScope.launch {
                        // A just-created or edited report must be restorable before leaving the activity.
                        pendingSaveJob?.join()
                        if (currentReport?.id != active.id) {
                            pendingCameraReportId = null
                            return@launch
                        }
                        runCatching {
                            val file = repository.createCameraPhotoFile(active.id)
                            pendingCameraPath = file.absolutePath
                            cameraLauncher.launch(repository.cameraUri(file))
                        }.onFailure {
                            pendingCameraPath?.let { File(it).delete() }
                            pendingCameraPath = null
                            pendingCameraReportId = null
                            showPhotoError()
                        }
                    }
                }
            },
            onGallery = {
                if (work.tryBegin() && pendingCameraReportId == null && pendingGalleryReportId == null) {
                    pendingGalleryReportId = active.id
                    coroutineScope.launch {
                        pendingSaveJob?.join()
                        if (currentReport?.id != active.id) {
                            pendingGalleryReportId = null
                            return@launch
                        }
                        runCatching {
                            galleryLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }.onFailure {
                            pendingGalleryReportId = null
                            showPhotoError()
                        }
                    }
                }
            },
            onSaveTemplate = { name ->
                if (work.tryBegin()) {
                    repository.saveTemplate(active, name)
                    templates = repository.listTemplates()
                }
            },
            onPreview = {
                if (!pdfBusy && work.tryBegin()) {
                pdfBusy = true
                coroutineScope.launch {
                    try {
                    pendingGalleryJob?.join()
                    val latest = currentReport ?: active
                    previewFile = withContext(Dispatchers.IO) {
                        ReportPdfGenerator.generate(context, latest, appSettings, preview=true)
                    }
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        android.widget.Toast.makeText(context, fi.vladi.tarkastuspoytakirja.pdfProgressText(AppLanguage.selected(context)).error, android.widget.Toast.LENGTH_LONG).show()
                    } finally { pdfBusy = false }
                }
                }
            },
            onExport = { action ->
                if (!pdfBusy && work.tryBegin()) {
                pdfBusy = true
                coroutineScope.launch {
                    try {
                    pendingGalleryJob?.join()
                    pendingSaveJob?.cancel()
                    pendingSaveJob?.join()
                    val latest = currentReport ?: active
                    val pdf = withContext(Dispatchers.IO) {
                        repository.save(latest)
                        ReportPdfGenerator.generate(context, latest, appSettings)
                    }
                    val confirmed = try {
                        fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,pdf)
                    } catch(error:Throwable) {
                        pdf.delete();pdf.parentFile?.delete();throw error
                    }
                    if(!confirmed){pdf.delete();pdf.parentFile?.delete();return@launch}
                    if (action == PdfAction.SAVE) {
                        try {
                            val saved = withContext(Dispatchers.IO) { saveApprovedPdfOnDevice(context,pdf) }
                            context.showLocalPdfSaved(saved)
                        } finally { pdf.delete();pdf.parentFile?.delete() }
                        return@launch
                    }
                    val archived = withContext(Dispatchers.IO) {
                        SharedDocumentsArchive.archiveNewPdf(
                            context,
                            pdf,
                            "Raportit/PDF/Valvontapoytakirja",
                            pdf.name
                        ).also { if (it != null && pdf.isFile && pdf.length() > 0L) {
                            fi.vladi.tarkastuspoytakirja.pdf.PdfCreationCounter.recordSuccess(context)
                        } }
                    }
                    if (archived == null) android.widget.Toast.makeText(context,
                        fi.vladi.tarkastuspoytakirja.storage.pdfArchiveFailureMessage(context),
                        android.widget.Toast.LENGTH_LONG).show()
                    val uri = if (archived != null && archived.scheme == "content") {
                        pdf.delete()
                        pdf.parentFile?.delete()
                        archived
                    } else FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdf)
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/pdf"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(sendIntent, context.getString(R.string.share_report)))
                    } catch (cancelled: kotlinx.coroutines.CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        android.widget.Toast.makeText(context, fi.vladi.tarkastuspoytakirja.pdfProgressText(AppLanguage.selected(context)).error, android.widget.Toast.LENGTH_LONG).show()
                    } finally { pdfBusy = false }
                }
                }
            },
            onDeletePhoto = { photoPath ->
                val latest = currentReport ?: active
                saveReport(latest.copy(photos = latest.photos.filterNot { it.filePath == photoPath }))
            }
        )
    }
    if (pdfBusy) fi.vladi.tarkastuspoytakirja.PdfProgressDialog()
    previewFile?.let{file->ProPdfPreviewDialog(file){previewFile=null}}
}

@Composable
private fun HomeScreen(
    reports: List<InspectionReport>,
    templates: List<InspectionReport>,
    onCreateFromTemplate: (InspectionReport) -> Unit,
    onCreate: () -> Unit,
    onOpen: (InspectionReport) -> Unit,
    onDelete: (InspectionReport) -> Unit,
    onBackToLauncher: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.report_valvonta), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.loc3_waterproof_intro))
        OutlinedButton(onClick = onBackToLauncher) { Text(stringResource(R.string.ui_back_reports)) }
        Button(onClick = onCreate, enabled = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.ui_new_report))
        }
        if (templates.isNotEmpty()) {
            Text(stringResource(R.string.loc_templates), style = MaterialTheme.typography.titleLarge)
            templates.forEach { template ->
                OutlinedButton(onClick = { onCreateFromTemplate(template) }, enabled = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, modifier = Modifier.fillMaxWidth()) {
                    Text(template.templateName + " • " + template.siteAddress + " • " + (template.materials.firstOrNull { it.manufacturer.isNotBlank() }?.manufacturer ?: stringResource(R.string.manufacturer_missing)))
                }
            }
        }
        Text(stringResource(R.string.loc_saved), style = MaterialTheme.typography.titleLarge)
        var search by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
        ProReportSearch(search, { search = it })
        val groupedReports = fi.vladi.tarkastuspoytakirja.clientObjectFiltered(reports) {
            fi.vladi.tarkastuspoytakirja.ClientObjectRow(it.id, it.customerId, it.siteId,
                it.customerName.ifBlank { it.clientOrRepresentative }, proCollectionSiteLabel(it.siteName, it.siteAddress))
        }
        val visibleReports = groupedReports.filter { matchesProReport(search, it.siteName, it.siteAddress, it.customerName, it.clientOrRepresentative, it.inspectorName, it.inspectionDate, it.folderPath, it.countryProfile?.countryCode.orEmpty()) }
        if (reports.isEmpty()) {
            SuiteStatusCard(stringResource(R.string.ui_no_reports))
        } else if (visibleReports.isEmpty()) {
            Text(proSearchLabels(AppLanguage.selected(LocalContext.current)).second)
        } else {
            visibleReports.forEach { report ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpen(report) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(report.siteAddress.ifBlank { stringResource(R.string.new_report_fallback) }, fontWeight = FontWeight.SemiBold)
                        if (report.folderPath.isNotBlank()) Text(stringResource(R.string.loc3_folder) + report.folderPath, style = MaterialTheme.typography.bodySmall)
                        Text(stringResource(R.string.loc4_inspection_date_prefix, report.inspectionDate.ifBlank { "—" }))
                        Text(stringResource(R.string.loc4_result_prefix, when (report.inspectionResult.trim().uppercase(java.util.Locale.ROOT)) {
                            "HYVÄKSYTTY" -> stringResource(R.string.ui_approved)
                            "HYLÄTTY" -> stringResource(R.string.ui_rejected)
                            "" -> stringResource(R.string.ui_not_selected)
                            else -> report.inspectionResult
                        }))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.weight(1f)) {
                                Text(stringResource(R.string.loc4_photo_count, report.photos.size), style = MaterialTheme.typography.bodySmall)
                            }
                            fi.vladi.tarkastuspoytakirja.ConfirmDeleteReportIconButton(
                                reportId = report.id,
                                enabled = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed
                            ) { onDelete(report) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(stringResource(R.string.loc4_local_save_valvoja), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
internal fun EditorScreen(
    report: InspectionReport,
    inspectors: List<InspectorProfile>,
    customers: List<CustomerProfile>,
    sites: List<CustomerSite>,
    onChange: (InspectionReport) -> Unit,
    onAcceptedAttachment: (InspectionReport) -> Unit,
    pdfBusy: Boolean,
    onBack: () -> Unit,
    onCamera: () -> Unit,
    onGallery: () -> Unit,
    onSaveTemplate: (String) -> Unit,
    onExport: (PdfAction) -> Unit,
    onPreview: () -> Unit,
    onDeletePhoto: (String) -> Unit
) {
    val personalTools = LocalProPersonalTools.current
    var manualMaterials by rememberSaveable(report.id) { mutableStateOf(false) }
    val catalogEnabled = personalTools.visible && !manualMaterials
    var customerMenuExpanded by remember(report.id) { mutableStateOf(false) }
    var siteMenuExpanded by remember(report.id) { mutableStateOf(false) }
    val selectedCustomer = customers.firstOrNull { it.id == report.customerId }
    val availableSites = sites.filter { it.customerId == report.customerId }

    val defaultTemplateName = stringResource(R.string.new_template_fallback)
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        var reportLanguageMenu by remember(report.id) { mutableStateOf(false) }
        val pdfContext = LocalContext.current
        val reportLanguage = report.pdfLanguage.ifBlank {
            AppLanguage.selected(pdfContext)
        }
        CountryReportProfile(report.countryProfile)
        // Do not erase manually documented products when a country is changed to Finland.
        val waterproofing = WaterproofingSurfaces(report)
        val technicalReport = report.copy(materials = waterproofing.effective)
        val knownFamily=waterproofing.visible.filter{isWaterproofingFamilyCategory(it.category) && it.productName.isNotBlank()}
        val canUseCatalog=catalogEnabled && knownFamily.map{it.manufacturer}.distinct().size<=1 && knownFamily.all{item->MaterialCatalog.productsFor(item.category,item.manufacturer).any{it.name==item.productName}}
        val finnishCatalog=permitsFinnishProductCatalog(report.countryProfile) && canUseCatalog
        if (inspectors.size > 1) {
            var inspectorMenuExpanded by remember(report.id) { mutableStateOf(false) }
            Text(stringResource(R.string.report_inspector_title), fontWeight = FontWeight.SemiBold)
            Box {
                OutlinedButton(onClick = { inspectorMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(report.inspectorName.ifBlank { pdfContext.getString(R.string.inspector_select) } + " ▾")
                }
                DropdownMenu(expanded = inspectorMenuExpanded, onDismissRequest = { inspectorMenuExpanded = false }) {
                    inspectors.forEach { inspector ->
                        DropdownMenuItem(text = { Text(inspector.name) }, onClick = {
                            inspectorMenuExpanded = false
                            onChange(report.copy(
                                inspectorName = inspector.name,
                                inspectorCertificateNumber = inspector.certificateNumber,
                                inspectorPhone = inspector.phone,
                                inspectorEmail = inspector.email,
                                signatureStrokes = inspector.signatureStrokes,
                                signatureImagePath = inspector.signatureImagePath
                            ))
                        })
                    }
                }
            }
        }
        Text(stringResource(R.string.report_pdf_language), fontWeight = FontWeight.SemiBold)
        Box {
            OutlinedButton(onClick = { reportLanguageMenu = true }, modifier = Modifier.fillMaxWidth()) {
                Text(AppLanguage.flaggedLabel(reportLanguage) + " ▾")
            }
            DropdownMenu(expanded = reportLanguageMenu, onDismissRequest = { reportLanguageMenu = false }) {
                AppLanguage.options.forEach { (code, label) ->
                    DropdownMenuItem(text = { Text(label) }, onClick = {
                        reportLanguageMenu = false
                        onChange(report.copy(pdfLanguage = code))
                    })
                }
            }
        }

        ProReportPdfLayout(report.id, report.pdfLayout,
            !pdfBusy && fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed) { onChange(report.copy(pdfLayout = it)) }

        SuiteActionFlow {
            OutlinedButton(onClick = onBack) { Text(stringResource(R.string.ui_back)) }
            PdfActionButton(stringResource(R.string.ui_create_pdf), !pdfBusy && fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, onAction = onExport)
        }
        OutlinedButton(onClick=onPreview,enabled=!pdfBusy && fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed,modifier=Modifier.fillMaxWidth()){Text(stringResource(R.string.ui_preview_pdf))}
        ProPhotoCountChoice(report.photosPerPdfPage) { onChange(report.copy(photosPerPdfPage = it)) }
        Text(stringResource(R.string.loc2_pdf_title_valvonta), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.loc_fill), style = MaterialTheme.typography.bodySmall)

        SectionTitle(stringResource(R.string.loc2_site_parties))
        Box {
            OutlinedButton(onClick = { customerMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selectedCustomer?.name ?: stringResource(R.string.ui_select_saved_customer))
            }
            DropdownMenu(expanded = customerMenuExpanded, onDismissRequest = { customerMenuExpanded = false }) {
                customers.forEach { customer ->
                    DropdownMenuItem(text = { Text(customer.name) }, onClick = {
                        onChange(report.copy(
                            customerId = customer.id,
                            siteId = "",
                            planPages = report.planPages.filter { it.standalone },
                            customerName = customer.name,
                            customerBusinessId = customer.businessId,
                            customerAddress = customer.address,
                            customerPostalCode = customer.postalCode,
                            customerCity = customer.city,
                            siteName = "",
                            siteAddress = "",
                            clientOrRepresentative = customer.contactPerson,
                            clientPhone = customer.phone,
                            clientEmail = customer.email,
                            siteFieldValues = emptyList()
                        ))
                        customerMenuExpanded = false
                    })
                }
            }
        }
        if (selectedCustomer != null) {
            Box {
                OutlinedButton(
                    onClick = { siteMenuExpanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(report.siteName.ifBlank { stringResource(R.string.choose_site_fallback) })
                        report.siteAddress.takeIf { it.isNotBlank() }?.let {
                            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                DropdownMenu(expanded = siteMenuExpanded, onDismissRequest = { siteMenuExpanded = false }) {
                    availableSites.forEach { site ->
                        DropdownMenuItem(text = {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(site.name, fontWeight = FontWeight.Medium)
                                if (site.address.isNotBlank()) {
                                    Text(site.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }, onClick = {
                            val previousValues = report.siteFieldValues.associateBy { it.definitionId }
                            onChange(report.copy(
                                siteId = site.id,
                                planPages = if (report.siteId == site.id) report.planPages else report.planPages.filter { it.standalone },
                                siteName = site.name,
                                siteAddress = site.address,
                                siteFieldValues = site.fieldDefinitions.map { definition ->
                                    SiteFieldValue(
                                        definitionId = definition.id,
                                        label = definition.label,
                                        value = previousValues[definition.id]?.value.orEmpty()
                                    )
                                }
                            ))
                            siteMenuExpanded = false
                        })
                    }
                }
            }
            if (report.siteFieldValues.isNotEmpty()) {
                Text(stringResource(R.string.loc_site_info), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                report.siteFieldValues.forEachIndexed { index, field ->
                    Field(field.label, field.value) { value ->
                        onChange(report.copy(siteFieldValues = report.siteFieldValues.mapIndexed { fieldIndex, item ->
                            if (fieldIndex == index) item.copy(value = value) else item
                        }))
                    }
                }
            }
        }

        SectionTitle(stringResource(R.string.loc_site_parties))
        Field(stringResource(R.string.loc4_folder_path), report.folderPath) {
            onChange(report.copy(folderPath = it.trim('/')))
        }
        Field(fireLabels(AppLanguage.selected(LocalContext.current)).getValue("customer"), report.customerName) { value ->
            if(value!=report.customerName)onChange(report.copy(customerName=value,customerId="",siteId="",
                customerBusinessId="",customerAddress="",customerPostalCode="",customerCity="",
                planPages=report.planPages.filter{it.standalone},siteFieldValues=emptyList()))
        }
        Field(stringResource(R.string.settings_site_name), report.siteName) { value ->
            if(value!=report.siteName)onChange(report.copy(siteName=value,siteId="",planPages=report.planPages.filter{it.standalone},siteFieldValues=emptyList()))
        }
        Field(stringResource(R.string.loc_site_address), report.siteAddress) { value ->
            if(value!=report.siteAddress)onChange(report.copy(siteAddress=value,siteId="",planPages=report.planPages.filter{it.standalone},siteFieldValues=emptyList()))
        }
        Field(stringResource(R.string.loc4_client_rep), report.clientOrRepresentative) { onChange(report.copy(clientOrRepresentative = it)) }
        Field(stringResource(R.string.loc_phone), report.clientPhone) { onChange(report.copy(clientPhone = it)) }
        Field(stringResource(R.string.loc_email), report.clientEmail) { onChange(report.copy(clientEmail = it)) }
        Field(stringResource(R.string.loc2_installer), report.installerName) { onChange(report.copy(installerName = it)) }
        Field(stringResource(R.string.loc2_certificate), report.installerCertificateNumber) { onChange(report.copy(installerCertificateNumber = it)) }
        Field(stringResource(R.string.loc2_installer_phone), report.installerPhone) { onChange(report.copy(installerPhone = it)) }
        Field(stringResource(R.string.loc2_installer_email), report.installerEmail) { onChange(report.copy(installerEmail = it)) }
        DateField(stringResource(R.string.loc2_start_date), report.workStartDate) {
            onChange(report.copy(workStartDate = it))
        }
        DateField(stringResource(R.string.loc2_end_date), report.workEndDate) {
            onChange(report.copy(workEndDate = it))
        }

        fi.vladi.tarkastuspoytakirja.plans.ReportPlanAttachments(
            report.siteId, report.id, report.planPages.filter { it.valid() }.distinctBy { it.snapshotName }, root = "reports"
        ) { pages -> onAcceptedAttachment(report.copy(planPages = pages)) }
        SectionTitle(stringResource(R.string.loc2_surfaces))
        Field(stringResource(R.string.loc4_wall_base), report.wallSubstrate) { onChange(report.copy(wallSubstrate = it)) }
        Field(stringResource(R.string.loc4_floor_base), report.floorSubstrate) { onChange(report.copy(floorSubstrate = it)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.loc2_instructions), modifier = Modifier.weight(1f))
            Switch(
                checked = report.workInstructionsProvidedAndRead,
                onCheckedChange = { onChange(report.copy(workInstructionsProvidedAndRead = it)) }
            )
        }
        Field(stringResource(R.string.loc2_temperature), report.roomTemperatureC) { onChange(report.copy(roomTemperatureC = it)) }
        Field(stringResource(R.string.loc2_humidity), report.relativeHumidityPercent) { onChange(report.copy(relativeHumidityPercent = it)) }
        Field(stringResource(R.string.loc2_substrate_moisture), report.substrateMoisturePercent) { onChange(report.copy(substrateMoisturePercent = it)) }

        SectionTitle(stringResource(R.string.loc_materials))
        if (personalTools.visible && (permitsFinnishProductCatalog(report.countryProfile) || hasLocalWetCatalog(report.countryProfile))) {
            OutlinedButton(onClick = { if (personalTools.check()) manualMaterials = !manualMaterials }) {
                Text(stringResource(if (manualMaterials) R.string.ui_choose_product else R.string.loc4_other_product))
            }
        }
        if(finnishCatalog)Text(stringResource(R.string.loc4_family_hint))
        val knownFamilyManufacturers = if(finnishCatalog)MaterialCatalog.manufacturersFor("vedeneriste")else emptyList()
        val familyManufacturer = report.materials.firstOrNull {
            isWaterproofingFamilyCategory(it.category) && it.manufacturer in knownFamilyManufacturers
        }?.manufacturer.orEmpty()
        val familyAnchorIndex = report.materials.indexOfFirst {
            isWaterproofingFamilyCategory(it.category) &&
                it.manufacturer == familyManufacturer &&
                familyManufacturer.isNotBlank() &&
                MaterialCatalog.manufacturersFor(it.category).containsAll(knownFamilyManufacturers)
        }.takeIf { it >= 0 } ?: report.materials.indexOfFirst {
            isWaterproofingFamilyCategory(it.category) &&
                it.manufacturer == familyManufacturer &&
                familyManufacturer.isNotBlank()
        }

        // Migrate old reports with one Tasoite entry into separate wall and floor entries.
        LaunchedEffect(report.id, report.materials) {
            val screedEntries = report.materials.filter { it.category.equals("tasoite", ignoreCase = true) }
            if (screedEntries.size == 1) {
                val existing = screedEntries.first()
                val updated = report.materials.map {
                    if (it.id == existing.id) it.copy(surface = "Seinä") else it
                } + existing.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    surface = "Lattia",
                    productName = "",
                    notes = ""
                )
                onChange(report.copy(materials = updated))
            } else if (screedEntries.size > 1 && screedEntries.any { it.surface.isBlank() }) {
                var assigned = 0
                val updated = report.materials.map { item ->
                    if (item.category.equals("tasoite", ignoreCase = true) && item.surface.isBlank()) {
                        item.copy(surface = if (assigned++ == 0) "Seinä" else "Lattia")
                    } else item
                }
                onChange(report.copy(materials = updated))
            }
        }

        // Clean up legacy reports that may contain products from another manufacturer.
        LaunchedEffect(report.id, familyManufacturer, report.materials,finnishCatalog) {
            if (finnishCatalog && familyManufacturer.isNotBlank()) {
                val normalizedMaterials = report.materials.map { item ->
                    if (isWaterproofingFamilyCategory(item.category) && item in waterproofing.visible) {
                        val validProduct = MaterialCatalog.productsFor(
                            item.category,
                            familyManufacturer
                        ).any { it.name == item.productName }
                        item.copy(
                            manufacturer = familyManufacturer,
                            productName = if (validProduct) item.productName else ""
                        )
                    } else item
                }
                if (normalizedMaterials != report.materials) {
                    onChange(report.copy(materials = normalizedMaterials))
                }
            }
        }

        LaunchedEffect(report.id, report.materials, report.separateFloorWaterproofing,
            report.waterproofingSpecProductKey, report.waterproofingFloorSpecProductKey, finnishCatalog) {
            if (finnishCatalog) {
                val updated = fillFinnishWaterproofingRequirements(report, waterproofing)
                if (updated != report) onChange(updated)
            }
        }

        if(localWetReviewNeeded(technicalReport))Text(localWetReviewNotice(AppLanguage.selected(LocalContext.current)),style=MaterialTheme.typography.bodySmall)
        if(offersLocalFoilAdhesive(report.countryProfile) && report.materials.none{it.category==LOCAL_FOIL_ADHESIVE}){
            OutlinedButton(onClick={onChange(changeLocalWetMaterials(report,report.materials+MaterialEntry(category=LOCAL_FOIL_ADHESIVE)))},modifier=Modifier.fillMaxWidth()){
                Text(localFoilLabel(AppLanguage.selected(LocalContext.current)))
            }
        }
        report.materials.forEachIndexed { index, material ->
            if (material !in waterproofing.visible) return@forEachIndexed
            val sharedWaterproofing = waterproofing.isSharedWall(material)
            MaterialCard(
                material = material,
                sharedWaterproofing = sharedWaterproofing,
                familyManufacturer = familyManufacturer,
                isFamilyAnchor = index == familyAnchorIndex,
                useCatalog=finnishCatalog,
                localOptions=if(catalogEnabled)localWetOptions(report.countryProfile,waterproofing.effective,material) else emptyList(),
                canSelectCatalog=personalTools.check,
                localManufacturer={name->localWetProductManufacturer(report.countryProfile,name)},
                localSource={name->localWetSourceForEntry(report.countryProfile,waterproofing.effective,material,name)},
                localEvidence=localWetMembraneEvidence(report.countryProfile,waterproofing.effective,material),
                onChange = { changed ->
                    val updatedMaterials = report.materials.toMutableList()
                    updatedMaterials[index] = changed
                    // Manual product edits cannot inherit an unrelated catalog source.
                    if(changed.localCatalogSource!=material.localCatalogSource && changed.localCatalogSource.isNotBlank() && (changed.manufacturer!=localWetProductManufacturer(report.countryProfile,changed.productName) || changed.productName !in localWetOptions(report.countryProfile,waterproofing.effective,material)))
                        updatedMaterials[index]=changed.copy(localCatalogSource="")

                    val selectedFamilyManufacturer = when {
                        isWaterproofingFamilyCategory(changed.category) &&
                            changed.manufacturer in knownFamilyManufacturers -> changed.manufacturer
                        familyManufacturer.isNotBlank() -> familyManufacturer
                        else -> ""
                    }

                    if (finnishCatalog && selectedFamilyManufacturer.isNotBlank() &&
                        isWaterproofingFamilyCategory(changed.category)
                    ) {
                        updatedMaterials.indices.forEach { familyIndex ->
                            val familyItem = updatedMaterials[familyIndex]
                            if (isWaterproofingFamilyCategory(familyItem.category) && report.materials[familyIndex] in waterproofing.visible) {
                                val productBelongsToFamily = MaterialCatalog.productsFor(
                                    familyItem.category,
                                    selectedFamilyManufacturer
                                ).any { it.name == familyItem.productName }
                                val keepPosition = familyIndex == index || productBelongsToFamily
                                updatedMaterials[familyIndex] = familyItem.copy(
                                    manufacturer = if (keepPosition) selectedFamilyManufacturer else "",
                                    productName = if (keepPosition) familyItem.productName else ""
                                )
                            }
                        }
                    }
                    onChange(changeLocalWetMaterials(report,updatedMaterials))
                },
                onRemove = {
                    onChange(changeLocalWetMaterials(report,report.materials.filterNot { it.id == material.id }))
                }
            )
            if (material.id == waterproofing.wall?.id && (sharedWaterproofing || waterproofing.needsFloorEntry)) {
                OutlinedButton(onClick = { onChange(waterproofing.openFloor()) }, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.ui_floor_different_waterproofing))
                }
            } else if (material.surface == "Lattia" && material.id == waterproofing.separateFloor?.id &&
                waterproofing.canShare && !waterproofing.shared) {
                TextButton(onClick = {
                    // Keep the separately entered draft so switching back is reversible.
                    onChange(waterproofing.useWallForFloor())
                }) { Text(stringResource(R.string.ui_floor_same_waterproofing)) }
            }
        }
        OutlinedButton(
            onClick = { onChange(changeLocalWetMaterials(report,report.materials+MaterialEntry(category="Lisää:"))) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(stringResource(R.string.ui_add_material)) }

        SectionTitle(stringResource(R.string.loc2_structures))
        Field(stringResource(R.string.loc2_heating), report.floorHeating) { onChange(report.copy(floorHeating = it)) }
        Field(stringResource(R.string.loc4_threshold), report.thresholdOrDrainLiftMm) { onChange(report.copy(thresholdOrDrainLiftMm = it)) }
        Text(stringResource(R.string.ui_floor_slope))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf("1:50", "1:100").forEach { ratio ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = ratio in report.floorSlopeRatios,
                        onCheckedChange = { checked ->
                            val updated = if (checked) {
                                (report.floorSlopeRatios + ratio).distinct()
                            } else {
                                report.floorSlopeRatios.filterNot { it == ratio }
                            }
                            onChange(report.copy(floorSlopeRatios = updated))
                        }
                    )
                    Text(ratio)
                }
            }
        }
        Field(stringResource(R.string.loc4_slopes_info), report.floorSlopes, minLines = 2) {
            onChange(report.copy(floorSlopes = it))
        }

        SectionTitle(stringResource(R.string.loc2_areas))
        // Show evidence where the inspector records required values, without filling unverified limits.
        val technicalLanguage=AppLanguage.selected(LocalContext.current)
        var pendingLocalSpec by remember(report.id,report.countryProfile){mutableStateOf<LocalWetReferenceValues?>(null)}
        technicalReport.materials.filter{it.category.equals("Vedeneriste",true)}.forEach{membrane->
            val evidence=localWetMembraneEvidence(report.countryProfile,technicalReport.materials,membrane)
            if(evidence.isNotEmpty()){
                Text(membrane.productName+" · "+localizedMaterialValue(membrane.surface),fontWeight=FontWeight.SemiBold)
                evidence.filter{it.notes.isNotEmpty()}.forEach{CountryEvidenceCard(it,technicalLanguage)}
                localWetReferenceValues(technicalReport,membrane)?.takeIf{catalogEnabled}?.let{spec->
                    OutlinedButton(onClick={pendingLocalSpec=spec},modifier=Modifier.fillMaxWidth()){
                        Text(moistureLabels(technicalLanguage).getValue("applyReference")+" · "+spec.minimumMm+" mm"+if(spec.consumption.isBlank())"" else " · "+spec.consumption)
                    }
                }
            }
        }
        pendingLocalSpec?.takeIf{catalogEnabled}?.let{spec->
            val words=countryWords(technicalLanguage)
            AlertDialog(onDismissRequest={pendingLocalSpec=null},
                title={Text(moistureLabels(technicalLanguage).getValue("applyReference"))},
                text={
                    Column(Modifier.verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(6.dp)){
                        Text(spec.product+" · "+localizedMaterialValue(spec.surface))
                        Text(spec.minimumMm+" mm"+if(spec.consumption.isBlank())"" else " · "+spec.consumption)
                        Text(words[3])
                        CountryEvidenceCard(spec.reference,technicalLanguage)
                    }
                },
                confirmButton={TextButton(onClick={pendingLocalSpec=null;if(personalTools.check())onChange(applyLocalWetReferenceValues(technicalReport,spec).copy(materials=report.materials))}){Text(words[7])}},
                dismissButton={TextButton(onClick={pendingLocalSpec=null}){Text(words[8])}})
        }
        if (report.waterproofingSpecSource.isNotBlank()) {
            Text(
                stringResource(R.string.ui_prefilled_material_warning, WaterproofingCatalogDisplay.specSource(report.waterproofingSpecSource, AppLanguage.selected(LocalContext.current))),
                style = MaterialTheme.typography.bodySmall
            )
        }
        Field(stringResource(R.string.loc2_wall_area), report.wallAreaM2) { onChange(report.copy(wallAreaM2 = it)) }
        Field(stringResource(R.string.loc4_wall_consumption), report.wallRequiredWaterproofingConsumptionPerM2) {
            onChange(report.copy(wallRequiredWaterproofingConsumptionPerM2 = it))
        }
        Field(stringResource(R.string.loc3_wall_coating), report.wallWaterproofingConsumptionLitres) {
            onChange(report.copy(wallWaterproofingConsumptionLitres = it))
        }
        Field(stringResource(R.string.loc2_floor_area), report.floorAreaM2) { onChange(report.copy(floorAreaM2 = it)) }
        Field(stringResource(R.string.loc4_floor_consumption), report.floorRequiredWaterproofingConsumptionPerM2) {
            onChange(report.copy(floorRequiredWaterproofingConsumptionPerM2 = it))
        }
        Field(stringResource(R.string.loc3_floor_coating), report.floorWaterproofingConsumptionLitres) {
            onChange(report.copy(floorWaterproofingConsumptionLitres = it))
        }

        SectionTitle(stringResource(R.string.loc2_film))
        Field(stringResource(R.string.loc3_wall_film), report.wallDryFilmThicknessMm) { onChange(report.copy(wallDryFilmThicknessMm = it)) }
        Field(stringResource(R.string.loc4_wall_minfilm), report.wallRequiredMinimumThicknessMm) { onChange(report.copy(wallRequiredMinimumThicknessMm = it)) }
        Field(stringResource(R.string.loc3_floor_film), report.floorDryFilmThicknessMm) { onChange(report.copy(floorDryFilmThicknessMm = it)) }
        Field(stringResource(R.string.loc4_floor_minfilm), report.floorRequiredMinimumThicknessMm) { onChange(report.copy(floorRequiredMinimumThicknessMm = it)) }

        SectionTitle(stringResource(R.string.loc_photos_section))
        Text(stringResource(R.string.loc2_pdf_photo_hint))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCamera, enabled = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.ui_camera)) }
            OutlinedButton(onClick = onGallery, enabled = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.ui_gallery)) }
        }
        report.photos.forEach { photo ->
            PhotoCard(
                photo = photo,
                onCaptionChange = { caption ->
                    onChange(report.copy(photos = report.photos.map { if (it.id == photo.id) it.copy(caption = caption) else it }))
                },
                onDelete = { onDeletePhoto(photo.filePath) },
                onMarked = { path -> onAcceptedAttachment(report.copy(photos=report.photos.map{if(it.id==photo.id)it.copy(filePath=path)else it})) }
            )
        }

        SectionTitle(stringResource(R.string.loc_result_section))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (report.inspectionResult == "HYVÄKSYTTY") {
                Button(
                    onClick = { onChange(report.copy(inspectionResult = "HYVÄKSYTTY")) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) { Text(stringResource(R.string.ui_approved)) }
            } else {
                OutlinedButton(
                    onClick = { onChange(report.copy(inspectionResult = "HYVÄKSYTTY")) },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.ui_approved)) }
            }
            if (report.inspectionResult == "HYLÄTTY") {
                Button(
                    onClick = { onChange(report.copy(inspectionResult = "HYLÄTTY")) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.ui_rejected)) }
            } else {
                OutlinedButton(
                    onClick = { onChange(report.copy(inspectionResult = "HYLÄTTY")) },
                    modifier = Modifier.weight(1f)
                ) { Text(stringResource(R.string.ui_rejected)) }
            }
        }
        Field(stringResource(R.string.loc2_additional_notes), report.additionalNotes, minLines = 3) { onChange(report.copy(additionalNotes = it)) }

        SectionTitle(stringResource(R.string.loc2_inspection_date_section))
        DateField(stringResource(R.string.loc_date), report.inspectionDate) {
            onChange(report.copy(inspectionDate = it))
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { onSaveTemplate(report.siteAddress.ifBlank { defaultTemplateName }) }, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.ui_save_template))
        }
        OutlinedButton(onClick = onPreview, enabled = !pdfBusy && fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_preview_pdf)) }
        PdfActionButton(stringResource(R.string.ui_create_pdf), !pdfBusy && fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed, Modifier.fillMaxWidth(), onAction = onExport)
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_back)) }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun SectionTitle(title: String) {
    Spacer(Modifier.height(10.dp))
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    value: String,
    onDateSelected: (String) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd.MM.yyyy") }
    val initialMillis = remember(value) {
        runCatching {
            LocalDate.parse(value).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }.getOrElse {
            LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
    }
    val displayDate = remember(value) {
        runCatching { LocalDate.parse(value).format(dateFormatter) }.getOrDefault("")
    }

    OutlinedButton(
        onClick = { showPicker = true },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall)
            Text(displayDate.ifBlank { stringResource(R.string.ui_choose_date) })
        }
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDateSelected(selectedDate.toString())
                        }
                        showPicker = false
                    }
                ) {
                    Text(stringResource(R.string.ui_select))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) {
                    Text(stringResource(R.string.ui_cancel))
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    minLines: Int = 1,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        readOnly = !fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current.allowed,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        minLines = minLines,
        singleLine = minLines == 1
    )
}

@Composable
private fun localizedMaterialValue(value: String): String {
    val language = AppLanguage.selected(LocalContext.current)
    if (value.trim() == "Lisää:") return stringResource(R.string.ui_add_category)
    if (language == "fi") return value
    val labels = mapOf(
        "tasoite" to listOf("Шпаклёвка / выравнивающая смесь", "Levelling compound", "Spackel / avjämningsmassa", "Tasandussegu", "Išlyginamasis mišinys", "Izlīdzinošais maisījums", "Sparkel / avrettingsmasse", "Spartel / afretningsmasse"),
        "pohjuste (primer)" to listOf("Грунтовка (праймер)", "Primer", "Primer", "Krunt", "Gruntas", "Grunts", "Primer", "Primer"),
        "vedeneriste" to listOf("Гидроизоляция", "Waterproofing membrane", "Tätskikt", "Hüdroisolatsioon", "Hidroizoliacija", "Hidroizolācija", "Membran", "Membran"),
        "kaivotyyppi" to listOf("Тип трапа", "Floor drain type", "Golvbrunnstyp", "Trapi tüüp", "Trapo tipas", "Trapa veids", "Sluktype", "Afløbstype"),
        "kaivolaippa / lattiakaivovahvike" to listOf("Манжета / усиление трапа", "Drain flange / reinforcement", "Brunnsmanschett / förstärkning", "Trapi mansett / tugevdus", "Trapo manžetė / sutvirtinimas", "Trapa manšete / stiprinājums", "Slukmansjett / forsterkning", "Afløbsmanchet / forstærkning"),
        "nurkkavahvike / vahvikenauha" to listOf("Угловое усиление / армирующая лента", "Corner reinforcement / reinforcing tape", "Hörnförstärkning / armeringsband", "Nurgatugevdus / tugevduslint", "Kampų sutvirtinimas / armavimo juosta", "Stūra stiprinājums / armēšanas lente", "Hjørneforsterkning / armeringsbånd", "Hjørneforstærkning / armeringsbånd"),
        "läpivientivahvike" to listOf("Манжета для проходок", "Pipe penetration reinforcement", "Rörgenomföringsförstärkning", "Läbiviigu mansett", "Vamzdžių įvadų manžetė", "Cauruļu izvadu manšete", "Rørmansjett", "Rørmanchet"),
        "läpivientien tiivistysmassa" to listOf("Герметик для проходок", "Penetration sealant", "Tätningsmassa för genomföringar", "Läbiviikude tihendusmass", "Įvadų sandarinimo masė", "Izvadu hermētiķis", "Tetningsmasse for gjennomføringer", "Tætningsmasse til gennemføringer"),
        "kiinnityslaasti" to listOf("Плиточный клей", "Tile adhesive", "Fästmassa", "Plaadiliim", "Plytelių klijai", "Flīžu līme", "Flislim", "Fliseklæb"),
        "laatat" to listOf("Плитка", "Tiles", "Plattor", "Plaadid", "Plytelės", "Flīzes", "Fliser", "Fliser"),
        "seinäsaumaus" to listOf("Затирка швов стен", "Wall tile grouting", "Fogning av väggplattor", "Seinaplaatide vuukimine", "Sienų plytelių glaistymas", "Sienas flīžu šuvošana", "Fuging av veggfliser", "Fugning af vægfliser"),
        "lattiasaumaus" to listOf("Затирка швов пола", "Floor tile grouting", "Fogning av golvplattor", "Põrandaplaatide vuukimine", "Grindų plytelių glaistymas", "Grīdas flīžu šuvošana", "Fuging av gulvfliser", "Fugning af gulvfliser"),
        "elastinen saumausmassa" to listOf("Эластичный герметик", "Elastic joint sealant", "Elastisk fogmassa", "Elastne vuugimass", "Elastingas siūlių sandariklis", "Elastīgais šuvju hermētiķis", "Elastisk fugemasse", "Elastisk fugemasse"),
        "saumalaasti" to listOf("Затирочная смесь", "Grout", "Fogmassa", "Vuugisegu", "Siūlių glaistas", "Šuvju java", "Fugemasse", "Fugemørtel"),
        "seinä" to listOf("Стена", "Wall", "Vägg", "Sein", "Siena", "Siena", "Vegg", "Væg"),
        "seinät" to listOf("Стены", "Walls", "Väggar", "Seinad", "Sienos", "Sienas", "Vegger", "Vægge"),
        "lattia" to listOf("Пол", "Floor", "Golv", "Põrand", "Grindys", "Grīda", "Gulv", "Gulv"),
        "lattiat" to listOf("Полы", "Floors", "Golv", "Põrandad", "Grindys", "Grīdas", "Gulv", "Gulve")
    )
    fi.vladi.tarkastuspoytakirja.model.EuropeanReportText.caption(language,value)?.let{return it}
    val index = when (language) { "ru" -> 0; "en" -> 1; "sv" -> 2; "et" -> 3; "lt" -> 4; "lv" -> 5; "nb" -> 6; "da" -> 7; else -> return value }
    return labels[value.trim().lowercase()]?.getOrNull(index) ?: value
}

@Composable
internal fun MaterialCard(
    material: MaterialEntry,
    familyManufacturer: String,
    isFamilyAnchor: Boolean,
    useCatalog:Boolean,
    canSelectCatalog: () -> Boolean,
    localOptions:List<String> = emptyList(),
    localManufacturer:(String)->String={""},
    localSource:(String)->String={""},
    localEvidence:List<CountryReference> = emptyList(),
    sharedWaterproofing:Boolean = false,
    onChange: (MaterialEntry) -> Unit,
    onRemove: () -> Unit
) {
    var expanded by remember(material.id) { mutableStateOf(false) }
    var manufacturerExpanded by remember(material.id) { mutableStateOf(false) }
    val isFamilyMaterial = useCatalog && isWaterproofingFamilyCategory(material.category)
    val lockedFamilyManufacturer = familyManufacturer.isNotBlank() && isFamilyMaterial
    val effectiveManufacturer = if (lockedFamilyManufacturer) familyManufacturer else material.manufacturer
    val manufacturers = (if(useCatalog)MaterialCatalog.manufacturersFor(material.category)else emptyList()).let { options ->
        if (lockedFamilyManufacturer && !isFamilyAnchor) listOf(familyManufacturer) else options
    }
    val productOptions = if(useCatalog)MaterialCatalog.productsFor(material.category, effectiveManufacturer)else emptyList()
    val selectedProductName = material.productName.takeIf { name ->
        productOptions.any { it.name == name }
    }.orEmpty()
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(if(material.category==LOCAL_FOIL_ADHESIVE)localFoilLabel(AppLanguage.selected(LocalContext.current)) else localizedMaterialValue(material.category), fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                TextButton(onClick = onRemove) { SuiteDangerText(stringResource(R.string.ui_delete)) }
            }
            if (lockedFamilyManufacturer && !isFamilyAnchor) {
                Text(stringResource(R.string.manufacturer_family, familyManufacturer))
            } else if (manufacturers.isNotEmpty()) {
                Box {
                    OutlinedButton(onClick = { manufacturerExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(effectiveManufacturer.ifBlank { stringResource(R.string.ui_choose_manufacturer) })
                    }
                    DropdownMenu(expanded = manufacturerExpanded, onDismissRequest = { manufacturerExpanded = false }) {
                        manufacturers.forEach { manufacturer ->
                            DropdownMenuItem(text = { Text(manufacturer) }, onClick = {
                                if (canSelectCatalog()) onChange(material.copy(manufacturer = manufacturer, productName = ""))
                                manufacturerExpanded = false
                            })
                        }
                    }
                }
            }
            if (productOptions.isNotEmpty()) {
                Box {
                    OutlinedButton(onClick = { expanded = true }) {
                        Text(if (selectedProductName.isBlank()) stringResource(R.string.ui_choose_product) else ProductDisplay.name(selectedProductName, AppLanguage.selected(LocalContext.current)))
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        productOptions.forEach { product ->
                            DropdownMenuItem(
                                text = { Text(ProductDisplay.name(product.name, AppLanguage.selected(LocalContext.current))) },
                                onClick = {
                                    if (canSelectCatalog()) onChange(material.copy(manufacturer = effectiveManufacturer.ifBlank { product.manufacturer }, productName = product.name, catalogProductSelected = true))
                                    expanded = false
                                }
                            )
                        }
                        if (!isFamilyMaterial && !lockedFamilyManufacturer) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.loc4_other_product)) },
                                onClick = {
                                    if (canSelectCatalog()) onChange(material.copy(manufacturer = "", productName = ""))
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            if(localOptions.isNotEmpty()){
                Box {
                    OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth()){
                        Text(material.productName.takeIf{it in localOptions} ?: stringResource(R.string.ui_choose_product))
                    }
                    DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){
                        localOptions.forEach{name->DropdownMenuItem(text={Text(localManufacturer(name)+" · "+name)},onClick={
                            expanded=false
                            if (canSelectCatalog()) onChange(material.copy(manufacturer=localManufacturer(name),productName=name,localCatalogSource=localSource(name),catalogProductSelected=true))
                        })}
                    }
                }
            }
            if (!isFamilyMaterial) {
                Field(stringResource(R.string.loc_manufacturer), material.manufacturer) { onChange(material.copy(manufacturer = it,localCatalogSource="",catalogProductSelected=false)) }
                Field(stringResource(R.string.loc_product_name), material.productName) { onChange(material.copy(productName = it,localCatalogSource="",catalogProductSelected=false)) }
            } else if (productOptions.isEmpty()) {
                Text(stringResource(R.string.loc4_family_missing))
            }
            if (material.category.equals("vedeneriste", ignoreCase = true) ||
                material.category.equals("tasoite", ignoreCase = true)
            ) {
                Text(if (sharedWaterproofing) localizedMaterialValue("Seinät") + " / " + localizedMaterialValue("Lattia")
                    else if (material.surface.isBlank()) stringResource(R.string.ui_surface_unspecified) else localizedMaterialValue(material.surface))
            }
            val evidenceLanguage=AppLanguage.selected(LocalContext.current)
            localEvidence.forEach{CountryEvidenceCard(it,evidenceLanguage)}
            if(material.localCatalogSource.isNotBlank() && localEvidence.isEmpty())Text(material.localCatalogSource,style=MaterialTheme.typography.bodySmall)
            Field(stringResource(R.string.loc_additional), material.notes) { onChange(material.copy(notes = it)) }
        }
    }
}

@Composable
private fun PhotoCard(
    photo: ReportPhoto,
    onCaptionChange: (String) -> Unit,
    onDelete: () -> Unit,
    onMarked: (String) -> Unit
) {
    var editing by remember(photo.id){mutableStateOf(false)}
    val bitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null,photo.filePath){
        value=null
        value=withContext(Dispatchers.IO){
            fi.vladi.tarkastuspoytakirja.decodeReportThumbnail(photo.filePath)?.asImageBitmap()
        }
    }
    val loadedBitmap=bitmap
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (loadedBitmap != null) {
                Image(
                    bitmap = loadedBitmap,
                    contentDescription = "Valokuva",
                    modifier = Modifier.fillMaxWidth().height(180.dp).clickable { editing=true },
                    contentScale = ContentScale.Fit
                )
            } else {
                Text(stringResource(R.string.loc4_image_failed, File(photo.filePath).name))
            }
            Field(stringResource(R.string.loc_comment), photo.caption, minLines = 2, onValueChange = onCaptionChange)
            OutlinedButton(onClick={editing=true},modifier=Modifier.fillMaxWidth()){
                Text(stringResource(fi.vladi.tarkastuspoytakirja.R.string.loc3_photo_edit_title))
            }
            TextButton(onClick = onDelete) { SuiteDangerText(stringResource(R.string.ui_remove_photo)) }
        }
    }
    if(editing)androidx.compose.ui.window.Dialog(onDismissRequest={editing=false},
        properties=androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth=false)){
        Surface(Modifier.fillMaxSize()){
            fi.vladi.tarkastuspoytakirja.PhotoMarkupEditor(
                photo=fi.vladi.tarkastuspoytakirja.model.ReportPhoto(id=photo.id,filePath=photo.filePath),
                controlsAboveImage=true,onCancel={editing=false},onSave={path->onMarked(path);editing=false})
        }
    }
}
