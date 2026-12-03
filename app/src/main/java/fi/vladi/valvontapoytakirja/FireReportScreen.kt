package fi.vladi.valvontapoytakirja

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.plans.PlanPinButton
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanAttachments
import fi.vladi.valvontapoytakirja.data.ReportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Composable
internal fun FireReportScreen(onBack: () -> Unit, reportListEffect: @Composable () -> Unit = {}) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    val language = AppLanguage.selected(context)
    val l = remember(language) { fireLabels(language) }
    val common = remember(language) { customLabels(language) }
    val store = remember { CustomStore(context.applicationContext) }
    val repository = remember { ReportRepository(context) }
    val loaded by produceState<Result<CustomLibrary>?>(null, store) {
        value = withContext(Dispatchers.IO) { runCatching { store.load() } }
    }
    val initial = loaded
    if (initial == null) {
        Column(Modifier.fillMaxSize().padding(16.dp)) { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        return
    }
    if (initial.isFailure) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text(common[24])
            OutlinedButton(onClick = onBack) { Text(common[16]) }
        }
        return
    }
    val initialLibrary = initial.getOrThrow()
    var reports by remember { mutableStateOf(initialLibrary.documents.filter(::isFireDocument).map { normalizeFireDocument(it,language) }) }
    var templates by remember { mutableStateOf(initialLibrary.templates.filter(::isFireTemplate)) }
    var templateName by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteTemplateId by remember { mutableStateOf<String?>(null) }
    var editorId by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf(reports.firstOrNull { it.id == editorId }) }
    var expanded by rememberSaveable { mutableStateOf("project") }
    var entrySearch by rememberSaveable { mutableStateOf("") }
    var entryFilter by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var search by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var pdfBusy by remember { mutableStateOf(false) }
    var imports by remember { mutableIntStateOf(0) }
    var planWorking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var deleteId by remember { mutableStateOf<String?>(null) }
    var deleteSection by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val writer = remember { Mutex() }
    val lastWritten = remember { java.util.concurrent.atomic.AtomicReference<CustomDocument?>(null) }
    fun update(transform: (CustomDocument) -> CustomDocument) {
        draft?.let { if (!busy) { draft = reviseFireDocument(it,transform(it)); message = "" } }
    }
    suspend fun persist(value: CustomDocument) = writer.withLock {
        withContext(Dispatchers.IO) { store.saveDocument(value); lastWritten.set(value) }
        reports = listOf(value) + reports.filterNot { it.id == value.id }
    }
    // Autosave drafts, with atomic record writes; explicit save/back/export also flushes the latest snapshot.
    LaunchedEffect(draft) {
        val value = draft ?: return@LaunchedEffect
        delay(400)
        try {
            writer.withLock {
                withContext(Dispatchers.IO) {
                    CustomStore.withStorageLock {
                        if (draft == value && lastWritten.get() != value) {
                            store.saveDocument(value)
                            lastWritten.set(value)
                        }
                    }
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (_: Exception) { message = common[24] }
    }
    // Flush the current small JSON record when Android backgrounds/recreates the activity.
    // The same storage lock orders this flush against an already-running autosave.
    val owner = context as? androidx.lifecycle.LifecycleOwner
    DisposableEffect(owner,store) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                val value = draft
                if (value != null && lastWritten.get() != value) {
                    try {
                        CustomStore.withStorageLock {
                            store.saveDocument(value)
                            lastWritten.set(value)
                        }
                    } catch (_: Exception) { message = common[24] }
                }
            }
        }
        owner?.lifecycle?.addObserver(observer)
        onDispose { owner?.lifecycle?.removeObserver(observer) }
    }
    fun open(value: CustomDocument) {
        editorId = value.id
        expanded = "project"
        entrySearch = ""
        entryFilter = ""
        draft = value
        message = ""
    }
    fun create(template: CustomTemplate? = null) {
        busy = true
        scope.launch {
            try {
                val value = (if (template == null) newFireDocument(language) else newFireFromTemplate(template,language)).copy(countryProfile=newCountrySnapshot(repository.loadSettings().defaultCountryCode,"fire"))
                persist(value)
                open(value)
            } catch (_: Exception) { message = common[24] }
            finally { busy = false }
        }
    }
    fun close() {
        if (busy || imports > 0 || planWorking) return
        val value = draft
        if (value == null) { onBack(); return }
        busy = true
        scope.launch {
            try {
                persist(value)
                draft = null
                editorId = null
                message = ""
            } catch (_: Exception) { message = common[24] }
            finally { busy = false }
        }
    }
    fun save(export: Boolean) {
        if (busy || imports > 0 || planWorking) return
        val value = draft ?: return
        if (export && (missingFireEvidence(value) || value.template.sections.none(::isFireEntry))) {
            message = common[22] + "\n" + value.template.sections.filter(::isFireEntry)
                .filter { value.values[fireFieldId(it.id,"result")] == "accepted" }
                .mapNotNull { section ->
                    val issues = fireEvidenceIssues(value,section.id)
                    if (issues.isEmpty()) null else "#" + fireNumber(value,section.id) + ": " + issues.joinToString(", ") { l.getValue(it) }
                }.joinToString("\n")
            return
        }
        busy = true
        pdfBusy = export
        scope.launch {
            try {
                persist(value)
                if (export) {
                    val uri = withContext(Dispatchers.IO) {
                        validateFireReferences(value)
                        exportCustomPdf(context, store, firePdfProjection(value), "palokatkopoytakirja_", firePins(value), includeSharedIdentity = false)
                    }
                    message = common[23]
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri,"application/pdf")
                            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                    }
                } else message = common[23]
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (_: Exception) { message = if (export) fi.vladi.tarkastuspoytakirja.pdfProgressText(language).error else common[24] }
            finally { busy = false; pdfBusy = false }
        }
    }
    BackHandler { if (!pdfBusy) close() }
    if (pdfBusy) fi.vladi.tarkastuspoytakirja.PdfProgressDialog()
    templateName?.let { name ->
        AlertDialog(onDismissRequest = { templateName = null }, title = { Text(common[12]) },
            text = { OutlinedTextField(name,{ templateName = it },label = { Text(common[4]) }) },
            confirmButton = { TextButton(enabled = name.isNotBlank() && !busy, onClick = {
                val value = draft ?: return@TextButton
                val template = makeFireTemplate(value,name)
                templateName = null
                busy = true
                scope.launch {
                    try {
                        writer.withLock { withContext(Dispatchers.IO) { store.saveTemplate(template) } }
                        templates = listOf(template) + templates
                        message = common[23]
                    } catch (_: Exception) { message = common[24] }
                    finally { busy = false }
                }
            }) { Text(common[12]) } },
            dismissButton = { TextButton(onClick = { templateName = null }) { Text(common[16]) } })
    }
    deleteTemplateId?.let { id ->
        AlertDialog(onDismissRequest = { deleteTemplateId = null }, title = { Text(common[17]) },
            text = { Text(templates.firstOrNull { it.id == id }?.title.orEmpty()) },
            confirmButton = { TextButton(onClick = {
                deleteTemplateId = null
                busy = true
                scope.launch {
                    try {
                        writer.withLock { withContext(Dispatchers.IO) { store.deleteTemplate(id) } }
                        templates = templates.filterNot { it.id == id }
                    } catch (_: Exception) { message = common[24] }
                    finally { busy = false }
                }
            }) { Text(common[17]) } },
            dismissButton = { TextButton(onClick = { deleteTemplateId = null }) { Text(common[16]) } })
    }
    deleteId?.let { id ->
        AlertDialog(onDismissRequest = { deleteId = null }, title = { Text(common[17]) },
            text = { Text(l.getValue("title")) },
            confirmButton = { TextButton(onClick = {
                deleteId = null
                busy = true
                scope.launch {
                    try {
                        writer.withLock { withContext(Dispatchers.IO) { store.deleteDocument(id) } }
                        reports = reports.filterNot { it.id == id }
                    } catch (_: Exception) { message = common[24] }
                    finally { busy = false }
                }
            }) { Text(common[17]) } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text(common[16]) } })
    }
    deleteSection?.let { id ->
        AlertDialog(onDismissRequest = { deleteSection = null }, title = { Text(common[17]) },
            text = { Text(l.getValue("entry")) },
            confirmButton = { TextButton(onClick = {
                update { deleteFireEntry(it,id) }; expanded = "project"; deleteSection = null
            }) { Text(common[17]) } },
            dismissButton = { TextButton(onClick = { deleteSection = null }) { Text(common[16]) } })
    }
    val d = draft
    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton(enabled = !busy && imports == 0 && !planWorking, onClick = ::close) { Text(common[16]) }
            if (d != null) OutlinedButton(enabled = !busy && imports == 0 && !planWorking, onClick = { save(false) }) { Text(common[14]) }
        }
        Text(l.getValue("title"), style = MaterialTheme.typography.headlineSmall)
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
        if (message.isNotBlank()) Box(Modifier.heightIn(max = 112.dp).verticalScroll(rememberScrollState())) { Text(message) }
        if (d == null) {
            reportListEffect()
            Button(enabled = !busy, onClick = { create() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.ui_new_report)) }
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (templates.isNotEmpty()) {
                    Text(common[2], style = MaterialTheme.typography.titleMedium)
                    templates.forEach { template -> key(template.id) {
                        Row(Modifier.fillMaxWidth()) {
                            OutlinedButton(enabled = !busy, onClick = { create(template) }, modifier = Modifier.weight(1f)) { Text(template.title) }
                            TextButton(enabled = !busy, onClick = { deleteTemplateId = template.id }) { Text(common[17]) }
                        }
                    } }
                }
                Text(common[3], style = MaterialTheme.typography.titleMedium)
                ProReportSearch(search, { search = it })
                val visibleReports = reports.filter { matchesCustomProReport(it, search) }
                if (reports.isEmpty()) Text(stringResource(R.string.ui_no_reports))
                else if (visibleReports.isEmpty()) Text(proSearchLabels(language).second)
                visibleReports.forEach { report -> key(report.id) {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            val title = report.values["project/site"].orEmpty().ifBlank { report.siteText }.ifBlank { l.getValue("title") }
                            Text(title, style = MaterialTheme.typography.titleMedium)
                            Text(report.values["project/date"].orEmpty())
                            Text(l.getValue("entry") + ": " + report.template.sections.count(::isFireEntry))
                            Row {
                                Button(enabled = !busy, onClick = { open(report) }) { Text(common[13]) }
                                TextButton(enabled = !busy, onClick = { deleteId = report.id }) { Text(common[17]) }
                            }
                        }
                    }
                } }
            }
        } else {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FireChoice(stringResource(R.string.language), AppLanguage.flaggedLabel(d.pdfLanguage.ifBlank { language }),
                    AppLanguage.options.map { it.first to AppLanguage.flaggedLabel(it.first) }, !busy) { value ->
                    update { it.copy(pdfLanguage = value) }
                }
                CountryReportProfile(d.countryProfile,"fire",!busy && imports==0 && !planWorking){profile->update{changeFireCountry(it,profile)}}
                ProPhotoCountChoice(d.photosPerPdfPage ?: 4, enabled = !busy && imports==0 && !planWorking){count->update{it.copy(photosPerPdfPage=count)}}
                Text(l.getValue("warning"), style = MaterialTheme.typography.bodySmall)
                val customers = remember(repository) { repository.listCustomers() }
                val sites = remember(repository,d.customerId) { repository.listSites(d.customerId.takeIf { it.isNotBlank() }) }
                val inspectors = remember(repository) { repository.listInspectors() }
                val settings = remember(repository) { repository.loadSettings() }
                FireChoice(l.getValue("customer"), d.customerText.substringBefore("\n"), customers.map { it.id to it.name }, !busy && imports == 0 && !planWorking) { id ->
                    val p = customers.firstOrNull { it.id == id }
                    update { old ->
                        val next = listOfNotNull(p?.name,p?.businessId,p?.address).filter { it.isNotBlank() }.joinToString("\n")
                        if (old.customerId == id) old.copy(customerText=next,values=old.values+("project/customer" to next))
                        else withFirePages(old.copy(customerId = id, customerText = next, siteId = "", siteText = "",
                            values = old.values + ("project/customer" to next) + ("project/site" to "")),
                            old.planPages.filter { it.standalone })
                    }
                }
                FireChoice(l.getValue("site"), d.siteText.substringBefore("\n"), sites.map { it.id to it.name }, !busy && imports == 0 && !planWorking) { id ->
                    val p = sites.firstOrNull { it.id == id }
                    update { old ->
                        val next = listOfNotNull(p?.name,p?.address).filter { it.isNotBlank() }.joinToString("\n")
                        withFirePages(old.copy(siteId = id, siteText = next, values = old.values + ("project/site" to next)),
                            if (old.siteId == id) old.planPages else old.planPages.filter { it.standalone })
                    }
                }
                FireChoice(l.getValue("inspector"), d.inspectorText.substringBefore("\n"), inspectors.map { it.id to it.name }, !busy) { id ->
                    val p = inspectors.firstOrNull { it.id == id }
                    update { old ->
                        val next = listOfNotNull(p?.name,p?.certificateNumber,p?.phone,p?.email).filter { it.isNotBlank() }.joinToString("\n")
                        old.copy(inspectorId = id, inspectorText = next, values = old.values + ("project/inspector" to next))
                    }
                }
                if (d.values["project/inspector"].isNullOrBlank() && settings.inspectorName.isNotBlank()) {
                    TextButton(enabled = !busy, onClick = {
                        update { updateFireField(it,"project","inspector",settings.inspectorName) }
                    }) { Text(l.getValue("inspector") + ": " + settings.inspectorName) }
                }
                ReportPlanAttachments(d.siteId,d.id,d.planPages,root = "custom_reports", pins = firePins(d), onWorkingChange = { planWorking = it }) { pages ->
                    update { withFirePages(it,pages) }
                }
                val canNavigate = !busy && imports == 0 && !planWorking
                OutlinedTextField(entrySearch, { entrySearch = it }, label = { Text(l.getValue("search")) },
                    modifier = Modifier.fillMaxWidth(), singleLine = true, enabled = canNavigate,
                    trailingIcon = { if (entrySearch.isNotEmpty()) TextButton(enabled = canNavigate,onClick = { entrySearch = "" }) { Text("×") } })
                FireChoice(l.getValue("result"),l[entryFilter] ?: l.getValue("all"),
                    listOf("" to l.getValue("all")) + listOf("pending","accepted","rejected").map { it to l.getValue(it) },canNavigate) { entryFilter = it }
                val matching = matchingFireEntries(d,entrySearch,entryFilter)
                Text("${matching.size} / ${d.template.sections.count(::isFireEntry)}",style=MaterialTheme.typography.bodySmall)
                Button(enabled = canNavigate,modifier = Modifier.fillMaxWidth(),onClick = {
                    entrySearch = ""; entryFilter = ""
                    update { addFireEntry(it,language) }
                    expanded = draft?.template?.sections?.lastOrNull()?.id.orEmpty()
                }) { Text(l.getValue("add")) }
                if (matching.isEmpty()) Text(l.getValue("noMatches"))
                val visibleSections = d.template.sections.filter { !isFireEntry(it) || it.id == expanded || matching.any { match -> match.id == it.id } }
                for (section in visibleSections) key(section.id) {
                    val entry = isFireEntry(section)
                    val index = if (entry) fireNumber(d,section.id) else 0
                    val title = if (entry) l.getValue("entry") + " #" + index else l.getValue("project")
                    val open = expanded == section.id
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(enabled = !busy && imports == 0 && !planWorking, modifier = Modifier.fillMaxWidth(),
                                onClick = { expanded = if (open) "" else section.id }) { Text(title + if (open) " ▴" else " ▾") }
                            if (entry) Text(listOf(d.values[fireFieldId(section.id,"drawingId")].orEmpty(),d.values[fireFieldId(section.id,"location")].orEmpty()).filter { it.isNotBlank() }.joinToString(" · "))
                            if (entry) Text(l[d.values[fireFieldId(section.id,"result")].orEmpty()] ?: l.getValue("pending"),style=MaterialTheme.typography.bodySmall)
                            if (open) {
                                if (entry) {
                                    PlanPinButton(d.id,index,firePin(d,section.id),d.planPages,firePins(d),root = "custom_reports") { pin ->
                                        update { withFirePin(it,section.id,pin) }
                                    }
                                }
                                // Filter before entering the inline Compose key block: avoid non-local return bytecode.
                                for (f in section.fields.filterNot { fireFieldKey(it) == "rating" && d.values[it.id].isNullOrBlank() }) key(f.id) {
                                    val field = fireFieldKey(f)
                                    val label = if (field == "signature") common[33] else l[field] ?: f.label
                                    val value = d.values[f.id].orEmpty()
                                    val change: (String) -> Unit = { v ->
                                        update { updateFireField(it,section.id,field,v) }
                                    }
                                    when {
                                        field == "mode" || field == "result" -> {
                                            val options = if (field == "mode") listOf("installation","inspection") else listOf("pending","accepted","rejected")
                                            FireChoice(label,l[value].orEmpty(),options.map { it to l.getValue(it) },!busy,change)
                                        }
                                        field == "pipeEnds" -> {
                                            FireChoice(label,value,listOf("U/U","U/C","C/U","C/C").map { it to it },!busy,change)
                                            OutlinedTextField(value,change,label = { Text(label) },modifier = Modifier.fillMaxWidth(),enabled = !busy)
                                        }
                                        field == "manufacturer" -> {
                                            val makers=if(permitsFinnishProductCatalog(d.countryProfile))fireManufacturers.keys else localFireProducts(d.countryProfile).keys
                                            if(makers.isNotEmpty()) FireChoice(label,value,makers.map { it to it },!busy,change)
                                            OutlinedTextField(value,change,label = { Text(label) },modifier = Modifier.fillMaxWidth(),enabled = !busy)
                                        }
                                        field == "product" -> {
                                            val maker = d.values[fireFieldId(section.id,"manufacturer")].orEmpty()
                                            val options = if(permitsFinnishProductCatalog(d.countryProfile))fireManufacturers[maker].orEmpty()else localFireProducts(d.countryProfile)[maker].orEmpty()
                                            if (options.isNotEmpty()) FireChoice(label,value,options.map { it to it },!busy,change)
                                            OutlinedTextField(value,change,label = { Text(label) },modifier = Modifier.fillMaxWidth(),enabled = !busy)
                                            val references = if(permitsFinnishProductCatalog(d.countryProfile))fireCatalogReferences(maker,value)else emptyList()
                                            if (references.isNotEmpty()) {
                                                Text(l.getValue("references"), style = MaterialTheme.typography.bodySmall)
                                                references.forEach { reference ->
                                                    TextButton(onClick = { runCatching { uriHandler.openUri(reference.url) }.onFailure { message = common[24] } }) { Text(reference.title) }
                                                }
                                            }
                                            localFireSource(d.countryProfile,maker,value)?.let{url->
                                                TextButton(onClick={runCatching{uriHandler.openUri(url)}}){Text(l.getValue("source")+(if(d.countryProfile?.countryCode=="SE")" · 2026-01-23 · ETA-12/0045" else " · "+value))}
                                            }
                                            fireSources[maker]?.takeIf{permitsFinnishProductCatalog(d.countryProfile)}?.let { url ->
                                                TextButton(onClick = { runCatching { uriHandler.openUri(url) }.onFailure { message = common[24] } }) { Text(l.getValue("source")) }
                                            }
                                        }
                                        f.kind == CustomKind.PHOTOS -> {
                                            Text(label)
                                            CustomPhotos(d.attachments[f.id].orEmpty(),store,{ names ->
                                                update { it.copy(attachments = it.attachments + (f.id to names)) }
                                            },{ message = common[24] },common,{ started -> imports = (imports + if (started) 1 else -1).coerceAtLeast(0) })
                                        }
                                        f.kind == CustomKind.SIGNATURE -> {
                                            Text(label)
                                            if (!busy) CustomSignature(d.attachments[f.id].orEmpty(),store,{ names ->
                                                update { it.copy(attachments = it.attachments + (f.id to names)) }
                                            },{ message = common[24] },common)
                                        }
                                        f.kind == CustomKind.DATE_TIME -> {
                                            Text(label)
                                            CustomDateTime(value,change)
                                        }
                                        else -> OutlinedTextField(value,change,label = { Text(label) },modifier = Modifier.fillMaxWidth(),
                                            enabled = !busy, singleLine = field !in setOf("notes","correction","additional","conditions","detail","eta","dop","concealed"))
                                    }
                                }
                                if (entry) {
                                    OutlinedButton(enabled = canNavigate,modifier = Modifier.fillMaxWidth(),onClick = {
                                        entrySearch = ""; entryFilter = ""
                                        update { duplicateFireEntry(it,section.id,language) }
                                        expanded = draft?.template?.sections?.lastOrNull()?.id.orEmpty()
                                    }) { Text(l.getValue("copyEntry")) }
                                    TextButton(enabled = canNavigate, onClick = { deleteSection = section.id }) { Text(common[17]) }
                                }
                            }
                        }
                    }
                }
                Button(enabled = !busy && imports == 0 && !planWorking, modifier = Modifier.fillMaxWidth(), onClick = {
                    entrySearch = ""; entryFilter = ""
                    update { addFireEntry(it,language) }
                    expanded = draft?.template?.sections?.lastOrNull()?.id.orEmpty()
                }) { Text(l.getValue("add")) }
            }
            OutlinedButton(enabled = !busy && imports == 0 && !planWorking, modifier = Modifier.fillMaxWidth(),
                onClick = { templateName = "" }) { Text(common[12]) }
            Button(enabled = !busy && imports == 0 && !planWorking, modifier = Modifier.fillMaxWidth(), onClick = { save(true) }) { Text(common[15]) }
        }
    }
}

@Composable
private fun FireChoice(label: String, selected: String, choices: List<Pair<String,String>>, enabled: Boolean, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall)
        Box {
            OutlinedButton(enabled = enabled && choices.isNotEmpty(), onClick = { open = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selected.ifBlank { "—" } + " ▾")
            }
            DropdownMenu(expanded = open,onDismissRequest = { open = false }) {
                choices.forEach { (id,name) -> DropdownMenuItem(text = { Text(name) },onClick = { open = false; onSelect(id) }) }
            }
        }
    }
}
