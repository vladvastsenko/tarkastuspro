package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.MaterialEntry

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
        "folielim"->swedishFoilAdhesives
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
