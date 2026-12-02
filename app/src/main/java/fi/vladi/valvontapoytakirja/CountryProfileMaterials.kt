package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.MaterialEntry
import fi.vladi.valvontapoytakirja.model.InspectionReport

// Manufacturer system guide, May 2026, printed pages 13–16.
// Options describe documented candidates, not an installed or approved system.
internal const val SWEDISH_FOIL_GUIDE="https://www.kiilto.se/wp-content/uploads/sites/6/2025/04/kerasafe-foliesystem-maj-2026.pdf"
internal const val LOCAL_FOIL_ADHESIVE="Folielim"
internal const val SWEDISH_D2_GUIDE="https://sewatek.se/wp-content/uploads/sites/2/Sewatek-D2-genomforing-installationsanvisning.pdf"
internal val swedishFoils=listOf("Kiilto KeraSafe+","Kiilto Pro KeraSafe Project")
internal val swedishFoilAdhesives=listOf("Kiilto Pro KeraSafe Foil Attach","Kiilto Pro KeraSafe Speed A+X","Kiilto M1000 ECO","Kiilto K2","Kiilto KeraSeal")
private val swedishPrimedAdhesives=swedishFoilAdhesives.filter{it !in listOf("Kiilto M1000 ECO","Kiilto KeraSeal")}
private val swedishSeamAdhesives=swedishFoilAdhesives.filter{it !in listOf("Kiilto M1000 ECO","Kiilto K2")}
internal fun localWetOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    // Require explicit Swedish profile. No automatic changes to old records or Finnish catalog.
    if(profile?.countryCode!="SE" || profile.references.none{it.url==SWEDISH_FOIL_GUIDE})return emptyList()
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.id!=entry.id && it.productName.isNotBlank()}
    if(selected.any{it.manufacturer!="Kiilto" || it.productName !in swedishFoils})return emptyList()
    if(category=="vedeneriste")return swedishFoils
    if(selected.isEmpty())return emptyList()
    val adhesives=materials.filter{it.category==LOCAL_FOIL_ADHESIVE && it.productName.isNotBlank()}
    val knownAdhesive=adhesives.isNotEmpty() && adhesives.all{it.manufacturer=="Kiilto" && it.productName in swedishFoilAdhesives}
    return when(category){
        "folielim"->if(materials.any{it.category.equals("Pohjuste (primer)",true) && it.productName.isNotBlank()})swedishPrimedAdhesives else swedishFoilAdhesives
        "pohjuste (primer)"->if(knownAdhesive && adhesives.all{it.productName in swedishPrimedAdhesives})listOf("Kiilto Pro Keraprimer","Kiilto PrimerOne")else emptyList()
        "kaivolaippa / lattiakaivovahvike"->listOf("Kerabrunnsmanschett")
        "nurkkavahvike / vahvikenauha"->listOf("Kiilto KeraSafe Skarvremsa","Kiilto Pro Corner Tape","KeraSafe Innerhörn","KeraSafe Ytterhörn")
        "läpivientivahvike"->listOf("Kiilto KeraSafe Kragmanschett")
        "läpivientien tiivistysmassa"->swedishSeamAdhesives
        "kiinnityslaasti"->listOf("Kiilto Highflex S2 DF","Kiilto Superfix DF","Kiilto Pro Lightfix","Kiilto Flexfix","Kiilto Kerapid DF")
        "tasoite"->when(entry.surface){
            "Seinä"->listOf("Kiilto TM DF","Kiilto OT","Kiilto KL","Kiilto SR DF")
            "Lattia"->listOf("Kiilto Floor Heat DF","Kiilto Pro Plan Vario","Kiilto Pro Plan Craft")
            else->emptyList()
        }
        "seinäsaumaus"->listOf("Kiilto Pro Tile grout")
        "lattiasaumaus"->listOf("Kiilto Pro Tile grout","Kiilto Pro Floor Tile grout")
        "elastinen saumausmassa"->listOf("Kiilto Pro Sanitary Silicone","Kiilto Pro Silicone E")
        else->emptyList()
    }
}
internal fun localWetSource(name:String)="Kiilto KeraSafe+ / Pro KeraSafe Project · 2026-05 · pp. 13–16 · $name · $SWEDISH_FOIL_GUIDE"
internal fun localFireProducts(profile:CountryProfileSnapshot?):Map<String,List<String>> =
    if(profile?.countryCode=="SE" && profile.references.any{it.url==SWEDISH_D2_GUIDE})
        mapOf("Sewatek" to listOf("D2-40","D2-60","D2-75","D2-90"))
    else emptyMap()
internal fun localFireSource(profile:CountryProfileSnapshot?,maker:String,product:String):String? =
    SWEDISH_D2_GUIDE.takeIf{product in localFireProducts(profile)[maker].orEmpty()}
internal fun localFoilLabel(language:String)=mapOf(
    "en" to "Membrane mounting adhesive","fi" to "Vedeneristekankaan kiinnitysliima","ru" to "Монтажный клей для мембраны",
    "sv" to "Monteringslim för folie","nb" to "Monteringslim for membran","da" to "Monteringslim til membran",
    "et" to "Membraani paigaldusliim","lv" to "Membrānas montāžas līme","lt" to "Membranos montavimo klijai",
    "fr" to "Colle de montage de membrane","es" to "Adhesivo de montaje de membrana","it" to "Adesivo di montaggio della membrana",
    "de" to "Montagekleber für Dichtbahn","pl" to "Klej montażowy do membrany"
)[language.substringBefore('-')]?:"Membrane mounting adhesive"

internal fun hasSwedishWetCatalog(profile:CountryProfileSnapshot?):Boolean =
    profile?.countryCode=="SE" && profile.references.any{it.url==SWEDISH_FOIL_GUIDE}
internal fun localWetReviewNeeded(report:InspectionReport):Boolean {
    if(!hasSwedishWetCatalog(report.countryProfile))return false
    val entries=report.materials
    if(entries.none{it.category.equals("Vedeneriste",true) && it.manufacturer=="Kiilto" && it.productName in swedishFoils})return entries.any{it.localCatalogSource.isNotBlank()}
    // Any manually recorded or previously selected product outside the current documented choices needs review.
    val knownCategories=setOf("vedeneriste","folielim","pohjuste (primer)","kaivolaippa / lattiakaivovahvike","nurkkavahvike / vahvikenauha",
        "läpivientivahvike","läpivientien tiivistysmassa","kiinnityslaasti","tasoite","seinäsaumaus","lattiasaumaus","elastinen saumausmassa")
    return entries.any{e->e.productName.isNotBlank() && e.category.trim().lowercase(java.util.Locale.ROOT) in knownCategories &&
        (e.manufacturer!="Kiilto" || e.productName !in localWetOptions(report.countryProfile,entries,e))}
}
internal fun changeLocalWetMaterials(report:InspectionReport,materials:List<MaterialEntry>):InspectionReport {
    if(report.materials==materials)return report
    val next=report.copy(materials=materials)
    if(!hasSwedishWetCatalog(report.countryProfile))return next
    val contextCategories=setOf("vedeneriste","folielim","pohjuste (primer)")
    fun context(items:List<MaterialEntry>)=items.filter{it.category.trim().lowercase(java.util.Locale.ROOT) in contextCategories}
        .map{listOf(it.id,it.manufacturer,it.productName,it.surface)}
    val revised=next.copy(inspectionResult="",signatureStrokes=emptyList(),signatureImagePath="")
    return if(context(report.materials)==context(materials))revised else revised.copy(
        waterproofingSpecProductKey="",waterproofingSpecSource="",
        wallRequiredWaterproofingConsumptionPerM2="",floorRequiredWaterproofingConsumptionPerM2="",
        wallRequiredMinimumThicknessMm="",floorRequiredMinimumThicknessMm="")
}
internal fun localWetReviewNotice(language:String)=mapOf(
    "en" to "Recorded materials are outside the current documented choices or need further context. Verify the combination against the installation guide.",
    "fi" to "Kirjatut tuotteet poikkeavat nykyisistä dokumentoiduista vaihtoehdoista tai tarvitsevat lisätietoja. Tarkista yhdistelmä asennusohjeesta.",
    "ru" to "Записанные материалы выходят за пределы текущего каталога или требуют уточнения. Проверьте сочетание по инструкции монтажа.",
    "sv" to "Registrerade produkter ligger utanför aktuella dokumenterade val eller behöver förtydligas. Kontrollera kombinationen mot monteringsanvisningen.",
    "nb" to "Registrerte produkter er utenfor dokumenterte valg eller trenger nærmere opplysninger. Kontroller kombinasjonen mot monteringsanvisningen.",
    "da" to "Registrerede produkter ligger uden for dokumenterede valg eller kræver yderligere oplysninger. Kontrollér kombinationen mod monteringsvejledningen.",
    "et" to "Kirjeldatud tooted jäävad dokumenteeritud valikutest välja või vajavad täpsustamist. Kontrolli kombinatsiooni paigaldusjuhendist.",
    "lv" to "Reģistrētie produkti neatbilst dokumentētajām izvēlēm vai prasa precizējumu. Pārbaudiet kombināciju montāžas instrukcijā.",
    "lt" to "Įrašyti produktai nepatenka į dokumentuotus pasirinkimus arba reikia patikslinimo. Patikrinkite derinį montavimo instrukcijoje.",
    "fr" to "Les produits saisis sortent des choix documentés ou nécessitent des précisions. Vérifiez la combinaison dans la notice de pose.",
    "es" to "Los productos registrados no están entre las opciones documentadas o requieren más datos. Compruebe la combinación en las instrucciones de montaje.",
    "it" to "I prodotti registrati non rientrano nelle opzioni documentate o richiedono ulteriori dati. Verificare la combinazione nelle istruzioni di posa.",
    "de" to "Erfasste Produkte liegen außerhalb der dokumentierten Auswahl oder erfordern weitere Angaben. Kombination anhand der Montageanleitung prüfen.",
    "pl" to "Zapisane produkty wykraczają poza udokumentowane opcje lub wymagają dodatkowych informacji. Sprawdź zestawienie według instrukcji montażu."
)[language.substringBefore('-')]?: "Verify the combination against the installation guide."
