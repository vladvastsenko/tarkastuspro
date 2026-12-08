package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton
import fi.vladi.tarkastuspoytakirja.SuiteCard as Card

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage

@Composable
internal fun CountryPicker(code:String,enabled:Boolean=true,defaultSetting:Boolean=false,onSelect:(String)->Unit){
    val language=AppLanguage.selected(LocalContext.current)
    val words=countryWords(language)
    var open by remember{mutableStateOf(false)}
    var search by remember{mutableStateOf("")}
    Text(if(defaultSetting) words[0]+" · "+words[9] else words[0],style=MaterialTheme.typography.titleMedium)
    OutlinedButton(enabled=enabled,onClick={search="";open=true},modifier=Modifier.fillMaxWidth()){
        Text(countryName(code,language)+(if(code in europeanCountries)" ($code)" else "")+" ▾")
    }
    if(open)AlertDialog(onDismissRequest={open=false},title={Text(words[0])},text={
        Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
            OutlinedTextField(search,{search=it},singleLine=true,modifier=Modifier.fillMaxWidth(),
                label={Text(words[0]+" / ISO")})
            val matches=remember(language,search){catalogCountryChoices(language,search)}
            LazyColumn(Modifier.fillMaxWidth().heightIn(max=360.dp)){
                if(search.isBlank())item{TextButton(onClick={open=false;onSelect(MANUAL_COUNTRY)}){Text(words[1])}}
                items(matches,key={it}){item->
                    TextButton(onClick={open=false;onSelect(item)},modifier=Modifier.fillMaxWidth()){
                        Text(countryName(item,language)+" ("+item+")"+if(item==code)" ✓" else "")
                    }
                }
            }
        }
    },confirmButton={TextButton(onClick={open=false}){Text(words[8])}})
}
@Composable
internal fun CountryReportProfile(snapshot:CountryProfileSnapshot?){
    val language=AppLanguage.selected(LocalContext.current)
    val words=countryWords(language)
    var expanded by remember(snapshot?.countryCode,snapshot?.version){mutableStateOf(false)}
    // Only settings can change the default country. Existing report snapshots remain unchanged.
    ReportCountryLabel(snapshot?.countryCode.orEmpty())
    if(snapshot!=null){
        Text(words[2]+": "+snapshot.version,style=MaterialTheme.typography.bodySmall)
        Text(words[3],style=MaterialTheme.typography.bodySmall)
        if(snapshot.references.isEmpty())Text(words[4],style=MaterialTheme.typography.bodySmall)
        if(snapshot.references.isNotEmpty()){
            OutlinedButton(onClick={expanded=!expanded},modifier=Modifier.fillMaxWidth()){
                Text((fireLabels(language)["references"]?:words[2])+" ("+snapshot.references.size+") "+if(expanded)"▴" else "▾")
            }
            if(expanded)snapshot.references.forEach{ref->CountryEvidenceCard(ref,language)}
        }
    }else Text(words[3],style=MaterialTheme.typography.bodySmall)
}

@Composable
internal fun ReportCountryLabel(code:String){
    val language=AppLanguage.selected(LocalContext.current)
    Text(countryWords(language)[0]+": "+countryName(code,language)+(if(code in europeanCountries)" ($code)" else ""),
        style=MaterialTheme.typography.bodyMedium)
}

/** A reference title and the verified local-language summary are separate from the source action. */
@Composable
internal fun CountryEvidenceCard(ref:CountryReference,language:String){
    val uriHandler=LocalUriHandler.current
    Card(Modifier.fillMaxWidth()){
        Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
            Text(ref.title,style=MaterialTheme.typography.titleSmall)
            (ref.notes[language.substringBefore('-')]?:ref.notes["en"])?.takeIf{it.isNotBlank()}?.let{Text(it)}
            TextButton(enabled=safeCountryReferenceUrl(ref.url),onClick={runCatching{uriHandler.openUri(ref.url)}}){
                Text(ref.url.substringAfter("https://").substringBefore('/'))
            }
        }
    }
}
