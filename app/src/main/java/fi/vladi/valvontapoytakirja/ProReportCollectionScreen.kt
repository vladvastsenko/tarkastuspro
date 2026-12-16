package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.storage.PdfAction
import fi.vladi.tarkastuspoytakirja.storage.PdfActionButton
import fi.vladi.tarkastuspoytakirja.storage.saveApprovedPdfOnDevice
import fi.vladi.tarkastuspoytakirja.storage.showLocalPdfSaved

import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton
import fi.vladi.tarkastuspoytakirja.SuiteCard as Card

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.ClientObjectScope
import fi.vladi.tarkastuspoytakirja.ClientObjectSelectors
import fi.vladi.tarkastuspoytakirja.PdfProgressDialog
import fi.vladi.tarkastuspoytakirja.pdfProgressText
import fi.vladi.tarkastuspoytakirja.reportCollectionLabels
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import fi.vladi.tarkastuspoytakirja.pdf.PdfCreationCounter
import kotlinx.coroutines.*

@Composable
internal fun ProReportCollectionScreen(onBack:()->Unit,reportListEffect:@Composable ()->Unit={}){
    val context=LocalContext.current
    val work=fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current
    val language=AppLanguage.selected(context)
    val l=reportCollectionLabels(language)
    val scope=rememberCoroutineScope()
    val loaded by produceState<Result<List<ProCollectionItem>>?>(null,context,language){
        value=withContext(Dispatchers.IO){runCatching{loadProCollectionItems(context,language)}}
    }
    val groups=remember(loaded){loaded?.getOrNull().orEmpty().groupBy{it.key}}
    var selectedSite by remember{mutableStateOf<ProCollectionKey?>(null)}
    var filter by remember{mutableStateOf(ClientObjectScope())}
    val groupSelections=remember{mutableStateMapOf<ProCollectionKey,List<String>>()}
    val ordering=compareBy<ProCollectionItem>{when(it.id.substringBefore(':')){"v"->0;"f"->1;"m"->2;else->3}}.thenByDescending{it.date}
    val selected=selectedSite?.let{groupSelections[it]}.orEmpty()
    fun setSelection(ids:List<String>){selectedSite?.let{groupSelections[it]=ids}}
    var expanded by remember{mutableStateOf(false)}
    var busy by remember{mutableStateOf(false)}
    var previewFile by remember{mutableStateOf<java.io.File?>(null)}
    var message by remember{mutableStateOf("")}
    val candidates=selectedSite?.let{groups[it]}.orEmpty().sortedWith(ordering)
    val chosen=selected.mapNotNull{id->candidates.firstOrNull{it.id==id}}
    fun move(id:String,delta:Int){
        val index=selected.indexOf(id);val target=index+delta
        if(index>=0&&target in selected.indices)setSelection(selected.toMutableList().apply{add(target,removeAt(index))})
    }
    BackHandler{if(!busy)onBack()}
    if(busy)PdfProgressDialog() else if(previewFile==null)reportListEffect()
    previewFile?.let{file->ProPdfPreviewDialog(file){previewFile=null}}
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),verticalArrangement=Arrangement.spacedBy(10.dp)){
        OutlinedButton(onClick=onBack,enabled=!busy){Text(l.back)}
        Text(l.bundle,style=MaterialTheme.typography.headlineSmall)
        Text(l.currentData,style=MaterialTheme.typography.bodySmall)
        if(loaded==null)LinearProgressIndicator(Modifier.fillMaxWidth())
        else if(loaded?.isFailure==true)Text(pdfProgressText(language).error)
        else if(groups.isEmpty())Text(l.noResults)
        if(message.isNotBlank())Text(message,color=MaterialTheme.colorScheme.error)
        ClientObjectSelectors(loaded?.getOrNull().orEmpty().map{it.clientObjectRow()},filter,!busy){filter=it}
        val visibleGroups=groups.filterValues{items->items.any{filter.contains(it.clientObjectRow())}}
        Text(l.customer+" / "+l.site)
        Box{
            OutlinedButton(onClick={expanded=true},modifier=Modifier.fillMaxWidth(),enabled=!busy&&visibleGroups.isNotEmpty()){
                Text(candidates.firstOrNull()?.siteLabel?:l.site+" ▾")
            }
            DropdownMenu(expanded,{expanded=false}){
                visibleGroups.forEach{(key,items)->DropdownMenuItem(text={Text(items.first().siteLabel+" ("+items.size+")")},onClick={
                    expanded=false;selectedSite=key
                    if(key !in groupSelections)groupSelections[key]=items.sortedWith(ordering).map{it.id}
                    message=""
                })}
            }
        }
        if(candidates.isNotEmpty()){
            Text(l.selectReports+" ("+chosen.size+"/"+candidates.size+")",style=MaterialTheme.typography.titleMedium)
            Row{
                TextButton(onClick={setSelection(candidates.map{it.id})},enabled=!busy){Text(l.all)}
                TextButton(onClick={setSelection(emptyList())},enabled=!busy){Text(l.clear)}
            }
            (chosen+candidates.filter{it.id !in selected}).forEach{report->key(report.id){
                val index=selected.indexOf(report.id)
                Card(Modifier.fillMaxWidth()){
                    Row(Modifier.padding(6.dp),verticalAlignment=Alignment.CenterVertically){
                        Row(
                            Modifier.weight(1f).toggleable(value=index>=0,enabled=!busy,role=Role.Checkbox){checked->
                                setSelection(if(checked)(selected+report.id).distinct()else selected.filterNot{it==report.id})
                            }.padding(vertical=10.dp),
                            verticalAlignment=Alignment.CenterVertically
                        ){
                            Checkbox(index>=0,onCheckedChange=null,enabled=!busy)
                            Column(Modifier.weight(1f).padding(start=8.dp)){
                                Text((if(index>=0)(index+1).toString()+". "else "")+report.title)
                                Text(report.date,style=MaterialTheme.typography.bodySmall)
                            }
                        }
                        if(index>=0){
                            TextButton(onClick={move(report.id,-1)},enabled=!busy&&index>0){Text("↑")}
                            TextButton(onClick={move(report.id,1)},enabled=!busy&&index<selected.lastIndex){Text("↓")}
                        }
                    }
                }
            }}
            OutlinedButton(enabled=work.allowed&&!busy&&chosen.isNotEmpty(),modifier=Modifier.fillMaxWidth(),onClick={
                if(!busy && chosen.isNotEmpty() && work.tryBegin()){
                    val snapshot=chosen.toList()
                    busy=true;message=""
                    scope.launch{
                        try{previewFile=withContext(Dispatchers.IO){buildProCollectionPdf(context,snapshot,language)}}
                        catch(cancelled:CancellationException){throw cancelled}
                        catch(error:Exception){message=error.localizedMessage?:pdfProgressText(language).error}
                        finally{busy=false}
                    }
                }
            }){Text(stringResource(R.string.ui_preview_pdf))}
            PdfActionButton(l.create+" ("+chosen.size+")",work.allowed&&!busy&&chosen.isNotEmpty(),Modifier.fillMaxWidth()){action->
                if(busy||chosen.isEmpty()||!work.tryBegin())return@PdfActionButton
                val snapshot=chosen.toList()
                busy=true;message=""
                scope.launch{
                    try{
                        if (action == PdfAction.SAVE) {
                            val saved=withContext(Dispatchers.IO) {
                                val file=buildProCollectionPdf(context,snapshot,language)
                                try {
                                    if(!fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,file))return@withContext null
                                    saveApprovedPdfOnDevice(context,file,proCollectionFileName(snapshot,l.bundle))
                                }finally{file.delete()}
                            } ?: return@launch
                            context.showLocalPdfSaved(saved)
                            return@launch
                        }
                        val uri=withContext(Dispatchers.IO){
                            val file=buildProCollectionPdf(context,snapshot,language)
                            try{
                                if(!fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,file))return@withContext null
                                val name=proCollectionFileName(snapshot,l.bundle)
                                if(android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q)
                                    return@withContext fi.vladi.tarkastuspoytakirja.storage.privatePdfShareUri(context,file,name)
                                val archived=checkNotNull(SharedDocumentsArchive.archiveNewPdf(context,file,
                                    "Raportit/PDF/Kokonaisraportit",name))
                                PdfCreationCounter.recordSuccess(context)
                                archived
                            }finally{file.delete()}
                        } ?: return@launch
                        val intent=Intent(Intent.ACTION_SEND).apply{
                            type="application/pdf";putExtra(Intent.EXTRA_STREAM,uri);addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent,l.bundle))
                    }catch(cancelled:CancellationException){throw cancelled}
                    catch(error:Exception){message=error.localizedMessage?:pdfProgressText(language).error}
                    finally{busy=false}
                }
            }
        }
        OutlinedButton(onClick=onBack,enabled=!busy,modifier=Modifier.fillMaxWidth()){Text(l.back)}
    }
}
