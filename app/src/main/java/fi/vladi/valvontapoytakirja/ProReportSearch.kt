package fi.vladi.valvontapoytakirja

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import fi.vladi.tarkastuspoytakirja.AppLanguage
import java.util.Locale

private val searchLabels=mapOf(
    "nl" to ("Rapporten zoeken" to "Geen overeenkomende rapporten"),
    "en" to ("Search reports" to "No matching reports"),
    "fi" to ("Hae raportteja" to "Ei hakutuloksia"),
    "sv" to ("Sök rapporter" to "Inga träffar"),
    "nb" to ("Søk i rapporter" to "Ingen treff"),
    "da" to ("Søg i rapporter" to "Ingen resultater"),
    "et" to ("Otsi aruandeid" to "Vasteid ei leitud"),
    "lv" to ("Meklēt pārskatus" to "Nav atbilstošu pārskatu"),
    "lt" to ("Ieškoti ataskaitų" to "Ataskaitų nerasta"),
    "ru" to ("Поиск отчётов" to "Отчёты не найдены"),
    "fr" to ("Rechercher des rapports" to "Aucun résultat"),
    "es" to ("Buscar informes" to "No se encontraron informes"),
    "it" to ("Cerca rapporti" to "Nessun risultato"),
    "de" to ("Berichte suchen" to "Keine Treffer"),
    "pl" to ("Szukaj raportów" to "Brak wyników"),
    "pt" to ("Pesquisar relatórios" to "Nenhum resultado"),
    "cs" to ("Hledat zprávy" to "Žádné výsledky"),
    "ro" to ("Caută rapoarte" to "Niciun rezultat"),
    "hu" to ("Jelentések keresése" to "Nincs találat"),
    "el" to ("Αναζήτηση αναφορών" to "Δεν βρέθηκαν αναφορές"),
    "sk" to ("Hľadať správy" to "Žiadne výsledky"),
    "bg" to ("Търсене на доклади" to "Няма резултати"),
    "hr" to ("Pretraži izvješća" to "Nema rezultata"),
    "sl" to ("Iskanje poročil" to "Ni zadetkov"),
    "uk" to ("Пошук звітів" to "Звітів не знайдено"),
    "is" to ("Leita í skýrslum" to "Engar niðurstöður")
)
internal fun proSearchLabels(language:String)=searchLabels[language.substringBefore('-')]?:searchLabels.getValue("en")
internal fun matchesProReport(query:String,vararg fields:String):Boolean {
    val tokens=query.trim().lowercase(Locale.ROOT).split(Regex("\\s+")).filter{it.isNotBlank()}
    val haystack=fields.joinToString(" ").lowercase(Locale.ROOT)
    return tokens.all{it in haystack}
}
internal fun matchesCustomProReport(report:CustomDocument,query:String)=matchesProReport(query,report.template.title,report.customerText,report.siteText,report.inspectorText,report.countryProfile?.countryCode.orEmpty(),report.values.values.joinToString(" "))
@Composable internal fun ProReportSearch(value:String,onChange:(String)->Unit) {
    val labels=proSearchLabels(AppLanguage.selected(LocalContext.current))
    OutlinedTextField(value,onChange,label={Text(labels.first)},singleLine=true,modifier=Modifier.fillMaxWidth(),
        trailingIcon={if(value.isNotBlank())TextButton(onClick={onChange("")}){Text("×")}})
}
