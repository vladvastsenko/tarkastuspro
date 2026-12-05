package fi.vladi.valvontapoytakirja

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.model.PdfPhotoLayout

private val photoCountLabels=mapOf(
    "nl" to "Foto's per PDF-pagina",
    "en" to "Photos per PDF page",
    "fi" to "Kuvia PDF-sivulla",
    "sv" to "Foton per PDF-sida",
    "nb" to "Bilder per PDF-side",
    "da" to "Fotos pr. PDF-side",
    "et" to "Fotosid PDF-lehel",
    "lv" to "Foto PDF lapā",
    "lt" to "Nuotraukų PDF puslapyje",
    "ru" to "Фотографий на странице PDF",
    "fr" to "Photos par page PDF",
    "es" to "Fotos por página PDF",
    "it" to "Foto per pagina PDF",
    "de" to "Fotos pro PDF-Seite",
    "pl" to "Zdjęcia na stronie PDF",
    "pt" to "Fotografias por página PDF",
    "cs" to "Fotografie na stránce PDF",
    "ro" to "Fotografii pe pagină PDF",
    "hu" to "Fotók PDF-oldalanként",
    "el" to "Φωτογραφίες ανά σελίδα PDF",
    "sk" to "Fotografie na strane PDF",
    "bg" to "Снимки на PDF страница",
    "hr" to "Fotografije po PDF stranici",
    "sl" to "Fotografije na strani PDF",
    "uk" to "Фотографій на сторінці PDF",
    "is" to "Myndir á PDF-síðu"
)
internal fun proPhotoCountLabel(language:String)=photoCountLabels[language.substringBefore('-')]?:photoCountLabels.getValue("en")
@Composable internal fun ProPhotoCountChoice(value:Int,enabled:Boolean=true,onChange:(Int)->Unit) {
    val label=proPhotoCountLabel(AppLanguage.selected(LocalContext.current))
    var open by remember{mutableStateOf(false)}
    Text(label)
    Box {
        OutlinedButton(onClick={open=true},enabled=enabled,modifier=Modifier.fillMaxWidth()){Text((value.takeIf{it in PdfPhotoLayout.choices}?:9).toString()+" ▾")}
        DropdownMenu(expanded=open,onDismissRequest={open=false}){
            PdfPhotoLayout.choices.forEach{count->DropdownMenuItem(text={Text(count.toString())},onClick={open=false;onChange(count)})}
        }
    }
}
