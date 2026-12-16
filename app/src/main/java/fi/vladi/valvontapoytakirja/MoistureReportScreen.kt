package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.storage.PdfAction
import fi.vladi.tarkastuspoytakirja.storage.PdfActionButton
import fi.vladi.tarkastuspoytakirja.storage.showLocalPdfSaved

import fi.vladi.tarkastuspoytakirja.SuiteActionFlow

import fi.vladi.tarkastuspoytakirja.SuiteDangerText

import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton
import fi.vladi.tarkastuspoytakirja.SuiteCard as Card

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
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
internal fun MoistureReportScreen(onBack: () -> Unit, reportListEffect: @Composable () -> Unit = {}) {
    val context = LocalContext.current
    val work = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current
    val uriHandler = LocalUriHandler.current
    val language = AppLanguage.selected(context)
    val l = remember(language) { moistureLabels(language) }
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
    var reports by remember { mutableStateOf(initialLibrary.documents.filter(::isMoistureReport).map{normalizeMoisture(it,language)}) }
    var editorId by rememberSaveable { mutableStateOf<String?>(null) }
    var draft by remember { mutableStateOf(reports.firstOrNull { it.id == editorId }) }
    var graphs by rememberSaveable { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var search by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var pdfBusy by remember { mutableStateOf(false) }
    var previewFile by remember { mutableStateOf<java.io.File?>(null) }
    var imports by remember { mutableIntStateOf(0) }
    var planWorking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var deleteId by remember { mutableStateOf<String?>(null) }
    var deleteSection by remember { mutableStateOf<String?>(null) }
    var deleteReading by remember { mutableStateOf<String?>(null) }
    var pendingReference by remember { mutableStateOf<Pair<String,MoistureLimitReference>?>(null) }
    var incompleteAction by remember { mutableStateOf(PdfAction.SHARE) }
    var incompleteExport by remember { mutableStateOf<List<String>?>(null) }
    val scope = rememberCoroutineScope()
    val writer = remember { Mutex() }
    val lastWritten = remember { java.util.concurrent.atomic.AtomicReference<CustomDocument?>(draft) }
    fun acceptedUpdate(transform: (CustomDocument) -> CustomDocument) {
        draft?.let { if (!busy) { draft = moistureRevise(it,transform(it)); message = "" } }
    }
    fun update(transform: (CustomDocument) -> CustomDocument) {
        if (work.tryBegin()) acceptedUpdate(transform)
    }
    suspend fun persist(value: CustomDocument) = writer.withLock {
        withContext(Dispatchers.IO) { validateMoistureReferences(value); store.saveDocument(value); lastWritten.set(value) }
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
                            validateMoistureReferences(value)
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
                            validateMoistureReferences(value)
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
        val configured = if (work.tryBegin()) withProDefaultInspector(value,repository.loadSettings(),repository.listInspectors().singleOrNull()) else value
        lastWritten.set(configured)
        editorId = configured.id
        draft = configured
        message = ""
    }
    fun create() {
        if (!work.tryBegin()) return
        busy = true
        scope.launch {
            try {
                val settings=repository.loadSettings()
                val value = withProDefaultInspector(newMoisture(language).copy(countryProfile=newCountrySnapshot(settings.defaultCountryCode,"moisture")),settings,repository.listInspectors().singleOrNull())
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
                if (lastWritten.get() != value) persist(value)
                draft = null
                editorId = null
                message = ""
            } catch (_: Exception) { message = common[24] }
            finally { busy = false }
        }
    }
    fun save(export: Boolean, preview: Boolean = false, confirmedIncomplete: Boolean = false, action: PdfAction = PdfAction.SHARE) {
        if (busy || imports > 0 || planWorking || !work.tryBegin()) return
        val value = draft ?: return
        if(export && !confirmedIncomplete) {
            val issues=moistureExportIssues(value,language)
            if(issues.isNotEmpty()){incompleteAction=action;incompleteExport=issues;return}
        }
        busy = true
        pdfBusy = export || preview
        scope.launch {
            try {
                if(!preview)persist(value)
                if(preview){
                    previewFile=withContext(Dispatchers.IO){
                        validateMoistureReferences(value)
                        val charts=if(graphs)moisturePoints(value).flatMap{p->moistureTrends(value,p.id).map{t->"#"+moistureNumber(value,p.id)+" · "+moistureValue(value,p.id,"location") to t}}else emptyList()
                        generateCustomPdfFile(context,store,moistureProjection(value),"kosteusraportti_",moisturePins(value),includeSharedIdentity=false,moistureCharts=charts)
                    }
                }else if (export && action == PdfAction.SAVE) {
                    val saved=withContext(Dispatchers.IO){
                        validateMoistureReferences(value)
                        val charts=if(graphs)moisturePoints(value).flatMap{p->moistureTrends(value,p.id).map{t->"#"+moistureNumber(value,p.id)+" · "+moistureValue(value,p.id,"location") to t}}else emptyList()
                        saveCustomPdfToDeviceConfirmed(context,store,moistureProjection(value),
                            "kosteusraportti_",moisturePins(value),includeSharedIdentity=false,moistureCharts=charts)
                    } ?: return@launch
                    message = common[23]
                    context.showLocalPdfSaved(saved)
                }else if (export) {
                    val uri = withContext(Dispatchers.IO) {
                        validateMoistureReferences(value)
                        val charts = if (graphs) moisturePoints(value).flatMap { p -> moistureTrends(value,p.id).map { t -> "#"+moistureNumber(value,p.id)+" · "+moistureValue(value,p.id,"location") to t } } else emptyList()
                        exportCustomPdfConfirmed(context,store,moistureProjection(value),"kosteusraportti_",moisturePins(value),includeSharedIdentity=false,moistureCharts=charts,shareFromCacheOnLegacy=true)
                    } ?: return@launch
                    message = common[23]
                    val intent=Intent(Intent.ACTION_SEND).apply{
                        type="application/pdf"
                        putExtra(Intent.EXTRA_STREAM,uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(intent,context.getString(R.string.share_report)))
                } else message = common[23]
            } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
            catch (error: Exception) {
                android.util.Log.e("MoistureReport","PDF or report save failed",error)
                message = if (export || preview) fi.vladi.tarkastuspoytakirja.pdfProgressText(language).error else common[24]
                if(export)android.widget.Toast.makeText(context,message,android.widget.Toast.LENGTH_LONG).show()
            }
            finally { busy = false; pdfBusy = false }
        }
    }
    BackHandler { if (!pdfBusy) close() }
    if (pdfBusy) fi.vladi.tarkastuspoytakirja.PdfProgressDialog()
    previewFile?.let{file->ProPdfPreviewDialog(file){previewFile=null}}
    incompleteExport?.let{issues->
        AlertDialog(onDismissRequest={incompleteExport=null},
            title={Text(moistureLabels(language).getValue("invalid"))},
            text={Column(Modifier.heightIn(max=300.dp).verticalScroll(rememberScrollState())){
                Text(proIncompleteMoistureText(language))
                Spacer(Modifier.height(8.dp))
                issues.forEach{Text(it)}
            }},
            confirmButton={TextButton(onClick={incompleteExport=null;save(true,confirmedIncomplete=true,action=incompleteAction)}){Text(stringResource(R.string.ui_create_pdf))}},
            dismissButton={TextButton(onClick={incompleteExport=null}){Text(common[16])}})
    }
    deleteReading?.let { id ->
        AlertDialog(onDismissRequest={deleteReading=null},title={SuiteDangerText(common[17])},text={Text(l.getValue("reading"))},
            confirmButton={TextButton(onClick={update{deleteMoistureReading(it,id)};deleteReading=null}){SuiteDangerText(common[17])}},
            dismissButton={TextButton(onClick={deleteReading=null}){Text(common[16])}})
    }
    pendingReference?.takeIf{(id,ref)->draft?.let{moistureReferenceAvailable(it,id,ref)}==true}?.let { (id,ref) ->
        AlertDialog(onDismissRequest={pendingReference=null},title={Text(l.getValue("applyReference"))},
            text={Column(Modifier.verticalScroll(rememberScrollState())){Text(ref.name+" "+(if(ref.operator=="inclusive")"≤" else "<")+" "+ref.rh+"% RH");Text(ref.conditions);Text(l.getValue("warning"))
                draft?.countryProfile?.references?.firstOrNull{it.url==ref.url && it.notes.isNotEmpty()}?.let{CountryEvidenceCard(it,language)}
                TextButton(onClick={runCatching{uriHandler.openUri(ref.url)}}){Text(l.getValue("source"))}}},
            confirmButton={TextButton(onClick={update{moistureApplyReference(it,id,ref)};pendingReference=null}){Text(l.getValue("applyReference"))}},
            dismissButton={TextButton(onClick={pendingReference=null}){Text(common[16])}})
    }
    deleteId?.let { id ->
        AlertDialog(onDismissRequest = { deleteId = null }, title = { SuiteDangerText(common[17]) },
            text = { Text(l.getValue("title")) },
            confirmButton = { TextButton(enabled = work.allowed, onClick = {
                if (!work.tryBegin()) return@TextButton
                deleteId = null
                busy = true
                scope.launch {
                    try {
                        writer.withLock { withContext(Dispatchers.IO) { store.deleteDocument(id) } }
                        reports = reports.filterNot { it.id == id }
                    } catch (_: Exception) { message = common[24] }
                    finally { busy = false }
                }
            }) { SuiteDangerText(common[17]) } },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text(common[16]) } })
    }
    deleteSection?.let { id ->
        AlertDialog(onDismissRequest = { deleteSection = null }, title = { SuiteDangerText(common[17]) },
            text = { Text(l.getValue("point")) },
            confirmButton = { TextButton(onClick = {
                update { deleteMoisturePoint(it,id) }; deleteSection = null
            }) { SuiteDangerText(common[17]) } },
            dismissButton = { TextButton(onClick = { deleteSection = null }) { Text(common[16]) } })
    }
    val d = draft
    val canNavigate = !busy && imports == 0 && !planWorking
    val enabled = work.allowed && canNavigate
    val screenScroll=rememberScrollState()
    LaunchedEffect(d?.id){screenScroll.scrollTo(0)}
    Column(Modifier.fillMaxSize().verticalScroll(screenScroll).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)) {
        SuiteActionFlow {
            OutlinedButton(enabled=canNavigate,onClick=::close){Text(common[16])}
            if(d!=null)OutlinedButton(enabled=enabled,onClick={save(false)}){Text(common[14])}
        }
        Text(l.getValue("title"),style=MaterialTheme.typography.headlineSmall,fontWeight=androidx.compose.ui.text.font.FontWeight.Bold)
        if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
        if(message.isNotBlank())Text(message)
        if(d==null){
            reportListEffect()
            Button(enabled=enabled,onClick={create()},modifier=Modifier.fillMaxWidth()){Text(stringResource(R.string.ui_new_report))}
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
                ProReportSearch(search, { search = it })
                val groupedReports = fi.vladi.tarkastuspoytakirja.clientObjectFiltered(reports, ::customClientObjectRow)
                val visibleReports = groupedReports.filter { matchesCustomProReport(it, search) }
                if(reports.isEmpty())Text(stringResource(R.string.ui_no_reports))
                else if(visibleReports.isEmpty())Text(proSearchLabels(language).second)
                visibleReports.forEach{report->key(report.id){
                    Card(Modifier.fillMaxWidth().padding(vertical=4.dp)){Column(Modifier.padding(12.dp)){
                        Text(moistureValue(report,"project","site").ifBlank{l.getValue("title")})
                        Text(l[moistureValue(report,"project","purpose")].orEmpty()+" · "+moisturePoints(report).size)
                        Text(moistureValue(report,"project","date"))
                        Row{Button(enabled=canNavigate,modifier=Modifier.testTag("moisture-open-"+report.id),onClick={open(report)}){Text(common[13])};TextButton(enabled=enabled,onClick={deleteId=report.id}){SuiteDangerText(common[17])}}
                    }}
                }}
            }
        }else{
            Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
                OutlinedButton(enabled=enabled,modifier=Modifier.fillMaxWidth(),onClick={save(false,preview=true)}){Text(stringResource(R.string.ui_preview_pdf))}
                MoistureChoice(stringResource(R.string.report_pdf_language),AppLanguage.flaggedLabel(d.pdfLanguage.ifBlank{language}),AppLanguage.options.map{it.first to AppLanguage.flaggedLabel(it.first)},enabled){v->update{it.copy(pdfLanguage=v)}}
                ProReportPdfLayout(d.id, d.pdfLayout, enabled) { layout ->
                    update { it.copy(pdfLayout = layout) }
                }
                CountryReportProfile(d.countryProfile)
                ProPhotoCountChoice(d.photosPerPdfPage ?: 4, enabled = enabled){count->update{it.copy(photosPerPdfPage=count)}}
                Text(l.getValue("warning"),style=MaterialTheme.typography.bodySmall)
                ProPartiesCard(d,repository,language,enabled){transform->
                    update{old->val next=transform(old);moistureWithPages(next,next.planPages)}
                }
                fun change(s:String,k:String,v:String){
                    update{old->
                        val next=moistureUpdate(old,s,k,v)
                        if(s!="project")next else when(k){
                            "customer"->moistureWithPages(next.copy(customerId="",customerText=v,siteId="",siteText="",values=next.values+("project/site" to "")),next.planPages.filter{it.standalone})
                            "site"->moistureWithPages(next.copy(siteId="",siteText=v),next.planPages.filter{it.standalone})
                            "inspector"->next.copy(inspectorId="",inspectorText=v)
                            else->next
                        }
                    }
                }
                Text(l.getValue("project"),style=MaterialTheme.typography.titleMedium)
                moistureProjectFields.filter{it!="signature" && it !in proSharedPartyKeys}.forEach{k->
                    val v=moistureValue(d,"project",k)
                    if(k=="purpose")MoistureChoice(l.getValue(k),l[v].orEmpty(),moisturePurposes.map{it to l.getValue(it)},enabled){change("project",k,it)}
                    else MoistureText(l.getValue(k),v,enabled,k){change("project",k,it)}
                }
                ReportPlanAttachments(d.siteId,d.id,d.planPages,root="custom_reports",pins=moisturePins(d),onWorkingChange={planWorking=it}){pages->acceptedUpdate{moistureWithPages(it,pages)}}
                Button(enabled=enabled,modifier=Modifier.fillMaxWidth().testTag("moisture-add-point"),onClick={
                    update{addMoisturePoint(it,language)}
                }){Text(l.getValue("addPoint"))}
                // Do not collapse previous points or readings when adding new ones.
                for(p in moisturePoints(d))key(p.id){
                    Column(Modifier.fillMaxWidth().testTag("moisture-point-"+p.id),verticalArrangement=Arrangement.spacedBy(10.dp)){
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider()
                        val n=moistureNumber(d,p.id)
                        Text(l.getValue("point")+" #"+n,style=MaterialTheme.typography.titleMedium)
                        Text(moistureValue(d,p.id,"location"))
                        Text(l.getValue("history")+": "+moistureReadings(d,p.id).size)
                        Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(10.dp)){
                            PlanPinButton(d.id,n,moisturePin(d,p.id),d.planPages,moisturePins(d),root="custom_reports"){pin->acceptedUpdate{moistureWithPin(it,p.id,pin)}}
                            for(k in moisturePointFields){
                                if(k=="photos"){Text(l.getValue(k));CustomPhotos(d.attachments[moistureId(p.id,k)].orEmpty(),store,{names->acceptedUpdate{setProPhotos(it,moistureId(p.id,k),names)}},{message=common[24]},common,{started->imports=(imports+if(started)1 else -1).coerceAtLeast(0)},captionFor={name->proPhotoCaption(d,moistureId(p.id,k),name)},onCaption={name,caption->update{setProPhotoCaption(it,moistureId(p.id,k),name,caption)}},onReplace={old,new->acceptedUpdate{replaceProPhoto(it,moistureId(p.id,k),old,new)}})}
                                else MoistureText(l.getValue(k),moistureValue(d,p.id,k),enabled,k){change(p.id,k,it)}
                            }
                            for(rr in moistureReadings(d,p.id))key(rr.id){
                                val id=rr.id;val method=moistureValue(d,id,"method");val unit=moistureValue(d,id,"unit")
                                Text(l.getValue("reading")+" "+(moistureReadings(d,p.id).indexOf(rr)+1)+" · "+moistureValue(d,id,"date"),
                                    modifier=Modifier.testTag("moisture-reading-"+id),style=MaterialTheme.typography.titleMedium)
                                Text(l.getValue(moistureComparison(d,id)))
                                if(method in rbkMethods)Text(l.getValue("rbkNotice"),style=MaterialTheme.typography.bodySmall)
                                if(moistureTimingIssue(d,id))Text(l.getValue("timeWarning"),style=MaterialTheme.typography.bodySmall)
                                // Keep conditional field visibility outside the inline Compose key block.
                                for(k in moistureEditorReadingFields(d,id))key(k){
                                    val v=moistureValue(d,id,k);val set:(String)->Unit={change(id,k,it)}
                                    val fieldLabel=if(method in rbkMethods && k=="value")l.getValue("rbkFinal") else if(method in rbkMethods && k=="uncertainty")l.getValue(k)+" (% RH)" else if(k in listOf("value","limit","uncertainty") && method in listOf("carbide","hood","gravimetric"))l.getValue(k)+" ("+l[unit].orEmpty()+")" else l.getValue(k)
                                    when(k){
                                        "seal","reviewed","dryEnd"->MoistureChoice(l.getValue(k),l[v]?:l.getValue("no"),listOf("yes","no").map{it to l.getValue(it)},enabled,set)
                                        "method"->MoistureChoice(l.getValue(k),l[v].orEmpty(),moistureMethods.map{it to l.getValue(it)},enabled,set)
                                        "unit"->MoistureChoice(l.getValue(k),l[v].orEmpty(),moistureDeviceUnits(method,moistureValue(d,id,"instrument")).map{it to l.getValue(it)},enabled,set)
                                        "assessmentDepth"->{
                                            MoistureText(l.getValue(k),v,enabled,k,set)
                                            val thickness=moistureDecimal(moistureValue(d,"project","thickness"))
                                            if(thickness!=null)for(sides in 1..2)simpleSlabDepth(thickness,sides)?.let{depth->Text(l.getValue("depthHint")+" · "+l.getValue(if(sides==1)"oneSide" else "twoSides")+": "+java.math.BigDecimal.valueOf(depth).setScale(1,java.math.RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()+" mm",style=MaterialTheme.typography.bodySmall)}
                                        }
                                        "scope"->MoistureChoice(l.getValue("limit"),l[v].orEmpty(),listOf("strict","inclusive").map{it to l.getValue(it)},enabled,set)
                                        "instrument"->{
                                            val devices=moistureDevices.filter{method in it.methods}
                                            MoistureChoice(l.getValue("catalog"),v,devices.map{it.name to it.name},enabled,set)
                                            MoistureText(l.getValue(k),v,enabled,k,set)
                                            devices.firstOrNull{it.name==v}?.let{device->TextButton(onClick={runCatching{uriHandler.openUri(device.url)}}){Text(device.name)}}
                                        }
                                        "limit"->{
                                            var showCatalog by rememberSaveable(id){mutableStateOf(false)}
                                            if(unit=="rh" && method in listOf("borehole","sample","monitor") && moistureReferencesFor(d.countryProfile).isNotEmpty())OutlinedButton(enabled=enabled,modifier=Modifier.fillMaxWidth(),onClick={showCatalog=!showCatalog}){Text(l.getValue("catalog")+(if(showCatalog)" ▴" else " ▾"))}
                                            if(showCatalog && unit=="rh" && method in listOf("borehole","sample","monitor"))moistureReferencesFor(d.countryProfile).forEach{ref->
                                                    TextButton(onClick={runCatching{uriHandler.openUri(ref.url)}}){Text(ref.name+" "+(if(ref.operator=="inclusive")"≤" else "<")+" "+ref.rh+"% RH")}
                                                    if(ref.conditions.isNotBlank())Text(ref.conditions,style=MaterialTheme.typography.bodySmall)
                                                    d.countryProfile?.references?.firstOrNull{it.url==ref.url && it.notes.isNotEmpty()}?.let{CountryEvidenceCard(it,language)}
                                                    if(!ref.historical)OutlinedButton(enabled=enabled,onClick={pendingReference=id to ref}){Text(l.getValue("applyReference"))}
                                                }
                                            MoistureText(fieldLabel,v,enabled,k,set)
                                        }
                                        "rbkCapacityCorrection"->{
                                            MoistureText(fieldLabel,v,enabled,k,set)
                                            rbkKnownCapacityCorrection(moistureValue(d,id,"instrument"))?.let{expected->Text("RBK · Flik 28 · 28.2: +$expected % RH",style=MaterialTheme.typography.bodySmall)}
                                        }
                                        "rbkTempCorrection"->MoistureText(fieldLabel,v,enabled&&method!="rbkScreed",k,set)
                                        "value"->{
                                            MoistureText(fieldLabel,v,enabled&&method!="gravimetric"&&method !in rbkMethods,k,set)
                                        }
                                        "protocol"->{
                                            MoistureText(l.getValue(k),v,enabled,k,set)
                                            val (name,reference)=when(method){
                                                "carbide"->"Knauf · VT05.de (2017-10)" to "https://knauf.com/api/download-center/v1/assets/f1f5400a-e44d-4f5c-a008-b6e3b5dcc3b0?download=true"
                                                "rbkConcrete","rbkScreed"->"RBK · Flik 28 · 7:2 (2026-09-01)" to "https://www.rbk.nu/UserFiles/Fuktmatningsmanualen/Ver-72/Flik_28_ver_72.pdf"
                                                "gravimetric"->"Historic England · 43/2016, p. 1" to "https://historicengland.org.uk/research/results/reports/43-2016"
                                                else->"Tramex · MRH III, p. 47" to "https://tramexmeters.com/perch/resources/downloads/user-guides/mrh3-online-user-guide.pdf"
                                            }
                                            TextButton(onClick={runCatching{uriHandler.openUri(reference)}}){Text(name)}
                                            localCmProtocols(d.countryProfile,method,unit).forEach{ref->
                                                CountryEvidenceCard(ref,language)
                                                OutlinedButton(enabled=enabled,onClick={update{applyLocalCmProtocol(it,id,ref)}}){Text(l.getValue("protocol")+" · "+ref.title)}
                                            }
                                        }
                                        "source"->{
                                            MoistureText(l.getValue(k),moistureSourceText(d,id,language),enabled,k,set)
                                            if(unit=="rh" && method!="hood" && permitsFinnishProductCatalog(d.countryProfile))moistureMaterialSources.forEach{(name,url)->TextButton(onClick={runCatching{uriHandler.openUri(url)}}){Text(name)}}
                                        }
                                        "photos"->{Text(l.getValue(k));CustomPhotos(d.attachments[moistureId(id,k)].orEmpty(),store,{names->acceptedUpdate{setProPhotos(it,moistureId(id,k),names)}},{message=common[24]},common,{started->imports=(imports+if(started)1 else -1).coerceAtLeast(0)},captionFor={name->proPhotoCaption(d,moistureId(id,k),name)},onCaption={name,caption->update{setProPhotoCaption(it,moistureId(id,k),name,caption)}},onReplace={old,new->acceptedUpdate{replaceProPhoto(it,moistureId(id,k),old,new)}})}
                                        else->MoistureText(fieldLabel,v,enabled,k,set)
                                    }
                                }
                                OutlinedButton(enabled=enabled,modifier=Modifier.fillMaxWidth(),onClick={
                                    update{repeatMoistureSetup(it,p.id,id,language)}
                                }){Text(l.getValue("repeatSetup"))}
                                if(moistureReadings(d,p.id).size>1)
                                    TextButton(enabled=enabled,onClick={deleteReading=id}){SuiteDangerText(common[17]+" · "+l.getValue("reading"))}
                            }
                            Button(enabled=enabled,modifier=Modifier.fillMaxWidth().testTag("moisture-add-reading-"+p.id),onClick={update{addMoistureReading(it,p.id,language)}}){Text(l.getValue("addReading"))}
                            moistureTrends(d,p.id).forEach{trend->MoistureChart(trend,l)}
                            TextButton(enabled=enabled,onClick={deleteSection=p.id}){SuiteDangerText(common[17])}
                        }
                    }
                }
                Row{Checkbox(checked=graphs,onCheckedChange={graphs=it},enabled=enabled);Text(l.getValue("chart"))}
            }
            OutlinedButton(enabled=enabled,modifier=Modifier.fillMaxWidth(),onClick={save(false,preview=true)}){Text(stringResource(R.string.ui_preview_pdf))}
            PdfActionButton(stringResource(R.string.ui_create_pdf),enabled,Modifier.fillMaxWidth()) { save(true,action=it) }
            OutlinedButton(enabled=enabled,onClick=::close,modifier=Modifier.fillMaxWidth()){Text(stringResource(R.string.ui_back))}
            Spacer(Modifier.height(28.dp))
        }
    }
}
@Composable
private fun MoistureText(label:String,value:String,enabled:Boolean,key:String,onChange:(String)->Unit){
    if(key in listOf("date","prepared","probeTime","stabilized","casting","calibration")) {
        Text(label,style=MaterialTheme.typography.bodySmall)
        if(enabled)CustomDateTime(value.replace('T',' ')){ onChange(it.replace(' ','T')) } else Text(value)
        return
    }
    OutlinedTextField(value,onChange,label={Text(label)},modifier=Modifier.fillMaxWidth(),enabled=enabled,
        singleLine=key !in listOf("rbkEvidence","notes","reason","structure","limitations","conclusion","action","conditions","source","scope"))
}
@Composable
private fun MoistureChoice(label:String,value:String,choices:List<Pair<String,String>>,enabled:Boolean,onSelect:(String)->Unit){
    var open by remember{mutableStateOf(false)}
    Column{Text(label,style=MaterialTheme.typography.bodySmall);Box{
        OutlinedButton(enabled=enabled&&choices.isNotEmpty(),modifier=Modifier.fillMaxWidth(),onClick={open=true}){Text(value.ifBlank{"—"}+" ▾")}
        DropdownMenu(expanded=open,onDismissRequest={open=false}){choices.forEach{(id,name)->DropdownMenuItem(text={Text(name)},onClick={open=false;onSelect(id)})}}
    }}
}
@Composable
private fun MoistureChart(t:MoistureTrend,l:Map<String,String>){
    val (min,max)=moistureChartBounds(t)
    val range=max-min
    Text(l.getValue("chart")+" · "+t.label+" · "+l.getValue(t.unit))
    Text("$min – $max")
    Canvas(Modifier.fillMaxWidth().height(150.dp)){
        val start=Offset(8f,size.height-8f)
        drawLine(Color.Gray,start,Offset(size.width-8f,start.y),2f)
        drawLine(Color.Gray,start,Offset(start.x,8f),2f)
        val fractions=moistureTimeFractions(t)
        val pts=t.values.mapIndexed{i,v->Offset(8f+(size.width-16f)*fractions[i],8f+(size.height-16f)*(1-(v-min)/range).toFloat())}
        pts.zipWithNext().forEach{(a,b)->drawLine(Color(0xff225b99),a,b,3f)}
        pts.forEach{drawCircle(Color(0xff225b99),5f,it)}
    }
    t.dates.zip(t.values).forEach{(date,value)->Text("$date · $value "+l.getValue(t.unit),style=MaterialTheme.typography.bodySmall)}
}
