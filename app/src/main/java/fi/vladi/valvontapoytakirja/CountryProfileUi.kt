package fi.vladi.valvontapoytakirja

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage

@Composable
internal fun CountryPicker(code:String,enabled:Boolean=true,onSelect:(String)->Unit){
    val language=AppLanguage.selected(LocalContext.current)
    val words=countryWords(language)
    var open by remember{mutableStateOf(false)}
    val choices=remember(language){europeanCountries.sortedBy{countryName(it,language)}}
    Text(words[0],style=MaterialTheme.typography.titleMedium)
    Box{
        OutlinedButton(enabled=enabled,onClick={open=true},modifier=Modifier.fillMaxWidth()){
            Text(countryName(code,language)+" ▾")
        }
        DropdownMenu(expanded=open,onDismissRequest={open=false}){
            DropdownMenuItem(text={Text(words[1])},onClick={open=false;onSelect(MANUAL_COUNTRY)})
            choices.forEach{item->DropdownMenuItem(text={Text(countryName(item,language)+" ("+item+")")},onClick={open=false;onSelect(item)})}
        }
    }
}
@Composable
internal fun CountryReportProfile(snapshot:CountryProfileSnapshot?,domain:String,enabled:Boolean=true,onChange:(CountryProfileSnapshot)->Unit){
    val language=AppLanguage.selected(LocalContext.current)
    val words=countryWords(language)
    val uriHandler=LocalUriHandler.current
    var pending by remember{mutableStateOf<String?>(null)}
    CountryPicker(snapshot?.countryCode.orEmpty(),enabled){code->if(countrySnapshot(code,domain)!=snapshot)pending=code}
    if(snapshot!=null){
        Text(words[2]+": "+snapshot.version,style=MaterialTheme.typography.bodySmall)
        Text(words[3],style=MaterialTheme.typography.bodySmall)
        if(snapshot.references.isEmpty())Text(words[4],style=MaterialTheme.typography.bodySmall)
        snapshot.references.forEach{ref->
            TextButton(enabled=safeCountryReferenceUrl(ref.url),onClick={runCatching{uriHandler.openUri(ref.url)}}){Text(ref.title)}
            (ref.notes[language.substringBefore('-')]?:ref.notes["en"])?.let{Text(it,style=MaterialTheme.typography.bodySmall)}
        }
    }else Text(words[3],style=MaterialTheme.typography.bodySmall)
    pending?.let{code->AlertDialog(onDismissRequest={pending=null},title={Text(words[5])},text={Text(words[6])},
        confirmButton={TextButton(onClick={pending=null;countrySnapshot(code,domain)?.let(onChange)}){Text(words[7])}},
        dismissButton={TextButton(onClick={pending=null}){Text(words[8])}})}
}
