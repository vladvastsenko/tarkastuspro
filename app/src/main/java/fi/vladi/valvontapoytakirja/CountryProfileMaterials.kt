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
internal const val GERMAN_ARDEX_S1="https://www.ardex.de/fileadmin/globalPimFiles/2026/Context/smart/TDS/DE/ARDEX_S_1-K_PLUS-S_1-K_C_PLUS_TDB_DE_2026-07-17.pdf"
internal const val GERMAN_ARDEX_S7="https://www.ardex.de/fileadmin/globalPimFiles/2026/Context/smart/TDS/DE/ARDEX_S7_PLUS_W_TDB_DE_2026-07-17.pdf"
internal const val GERMAN_TRICOM="https://www.ardex.de/ardex/ardex-tricom-dichtset-das-perfekte-system"
internal const val GERMAN_HILTI="https://www.hilti.de/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131"
internal const val GERMAN_CM_PROTOCOL="https://www.ardex.de/fileadmin/user_upload/CM-Messprotokolle/CM-Messung_FE_A58_A38_A60Flow.pdf"
internal const val ESTONIAN_FIBERGUM="https://www.kiilto.ee/toote/kiilto-fibergum/"
internal const val ESTONIAN_FIBERGUM_SYSTEM="https://www.kiilto.ee/ehitus/lahendused/hudroisoleerimine/kiilto-fibergum-susteem/"
internal const val ESTONIAN_FIBERGUM_NAME="Kiilto Fibergum"
internal fun hasEstonianWetCatalog(profile:CountryProfileSnapshot?):Boolean =
    profile?.countryCode=="EE" && listOf(ESTONIAN_FIBERGUM,ESTONIAN_FIBERGUM_SYSTEM).all{url->profile.references.any{it.url==url}}
private fun estonianWetOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))listOf(ESTONIAN_FIBERGUM_NAME)else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Kiilto" || it.productName!=ESTONIAN_FIBERGUM_NAME})return emptyList()
    return when(category){
        "pohjuste (primer)"->listOf("Kiilto Pro Fibergum Primer")
        "nurkkavahvike / vahvikenauha"->listOf("Kiilto Nurkkavahvikenauha","Kiilto Sisänurkkavahvike","Kiilto Ulkonurkkavahvike","Kiilto KeraSafe Saumanauha")
        "läpivientivahvike"->listOf("Kiilto Läpivientivahvike")
        "kaivolaippa / lattiakaivovahvike"->if(selected.any{it.surface=="Lattia"})listOf("Kiilto Iseliimuv Trapitugevdustükk","Kiilto Trapitugevdustükid (2 tk)")else emptyList()
        "läpivientien tiivistysmassa"->listOf(ESTONIAN_FIBERGUM_NAME,"Kiilto XPU")
        "kiinnityslaasti"->listOf("Kiilto Superfix DF","Kiilto Kerapid DF")
        "tasoite"->when(entry.surface){
            "Seinä"->listOf("Kiilto OT Light","Kiilto OT","Kiilto KL","Kiilto TT")
            "Lattia"->listOf("Kiilto 70","Kestonit Optio","Kestonit Termo")
            else->emptyList()
        }
        "seinäsaumaus"->listOf("Kiilto Pro Tile grout")
        "lattiasaumaus"->listOf("Kiilto Pro Tile grout","Kiilto Pro Floor Tile grout")
        "elastinen saumausmassa"->listOf("Kiilto Pro Sanitary Silicone")
        else->emptyList()
    }
}
internal const val ESTONIAN_KERAMIX="https://www.kiilto.ee/toote/kiilto-keramix-a-x/"
internal const val ESTONIAN_KERAMIX_SYSTEM="https://www.kiilto.ee/ehitus/lahendused/hudroisoleerimine/kiilto-keramix-susteem/kiilto-keramix-susteem-siseruumid/"
internal const val ESTONIAN_KERAMIX_NAME="Kiilto Pro Keramix A + X"
internal fun hasEstonianKeramix(profile:CountryProfileSnapshot?)=profile?.countryCode=="EE" &&
    listOf(ESTONIAN_KERAMIX,ESTONIAN_KERAMIX_SYSTEM).all{url->profile.references.any{it.url==url}}
private val keramixOptions=mapOf(
    "pohjuste (primer)" to listOf("Kiilto Pro Keraprimer","Kiilto PrimerOne"),
    "nurkkavahvike / vahvikenauha" to listOf("Kiilto Butyylinauha"),
    "läpivientivahvike" to listOf("Kiilto Läpivientivahvike"),
    "läpivientien tiivistysmassa" to listOf(ESTONIAN_KERAMIX_NAME,"Kiilto Pro XPU"),
    "kaivolaippa / lattiakaivovahvike" to listOf("Kiilto Pro Easy"),
    "kiinnityslaasti" to listOf("Kiilto Highflex S2 DF","Kiilto Superfix DF","Kiilto Pro Lightfix","Kiilto Flexfix","Kiilto Kerapid DF"),
    "seinäsaumaus" to listOf("Kiilto Pro Tile grout"),
    "lattiasaumaus" to listOf("Kiilto Pro Tile grout","Kiilto Pro Floor Tile grout"),
    "elastinen saumausmassa" to listOf("Kiilto Pro Sanitary Silicone","Kiilto Pro Silicone E")
)
private fun estonianMultiSystemOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    val choices=(if(hasEstonianWetCatalog(profile))listOf(ESTONIAN_FIBERGUM_NAME)else emptyList())+
        (if(hasEstonianKeramix(profile))listOf(ESTONIAN_KERAMIX_NAME)else emptyList())
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))choices else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Kiilto" || it.surface !in listOf("Seinä","Lattia") || it.productName !in choices})return emptyList()
    val membrane=selected.map{it.productName}.distinct().singleOrNull()?:return emptyList()
    if(membrane==ESTONIAN_FIBERGUM_NAME)return estonianWetOptions(materials,entry)
    if(category=="kaivolaippa / lattiakaivovahvike" && selected.none{it.surface=="Lattia"})return emptyList()
    if(category=="tasoite")return when(entry.surface){
        "Seinä"->listOf("Kiilto TM DF","Kiilto OT Light","Kiilto OT","Kiilto TT","Kiilto SK")
        "Lattia"->listOf("Kiilto 80","Kiilto Maxirapid","Kiilto 60","Kiilto 70")
        else->emptyList()
    }
    return keramixOptions[category].orEmpty()+
        (if(category=="kiinnityslaasti" && entry.surface=="Lattia")listOf("Kiilto Floorfix DF Rapid","Kiilto Floorfix DF")else emptyList())
}
// UK: offer the specifically named EAD/NHBC assembly. The bundled mesh scrim is not interchangeable.
internal const val BRITISH_WPC="https://ardex.co.uk/product/ardexwpc/"
internal const val BRITISH_WPC_GUIDE="https://ardex.co.uk/wp-content/uploads/2025/02/ARDEX-NHBC-READY-WPC-DL-Guide.pdf"
internal const val BRITISH_WPC_TDS="https://ardex.co.uk/wp-content/uploads/2022/01/ARDEX-WPC-TDS.pdf"
internal const val BRITISH_WPC_NAME="ARDEX WPC"
internal fun hasBritishWpc(profile:CountryProfileSnapshot?)=profile?.countryCode=="GB" &&
    listOf(BRITISH_WPC,BRITISH_WPC_GUIDE,BRITISH_WPC_TDS).all{url->profile.references.any{it.url==url}}
private fun britishWpcOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))listOf(BRITISH_WPC_NAME)else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="ARDEX" || it.productName!=BRITISH_WPC_NAME || it.surface !in listOf("Seinä","Lattia")})return emptyList()
    return when(category){
        "nurkkavahvike / vahvikenauha"->listOf("ARDEX SK 12 Tricom Tape")
        "läpivientivahvike"->listOf("ARDEX STD Matting","ARDEX SRM 12/22 Tape")
        "kaivolaippa / lattiakaivovahvike"->if(selected.any{it.surface=="Lattia"})listOf("ARDEX STD Matting")else emptyList()
        "läpivientien tiivistysmassa"->listOf(BRITISH_WPC_NAME)
        "kiinnityslaasti"->listOf("ARDEX X 7 G","ARDEX X77","ARDEX X78")
        "seinäsaumaus","lattiasaumaus"->listOf("ARDEX FLEX FS","ARDEX FLEX FL")
        else->emptyList()
    }
}
// Norwegian TG 2402: use only the intersection of consistently documented component names.
// No automatic requirements: published source revisions and component suffixes must be checked at the site.
internal const val NORWEGIAN_MAPEI_TG="https://www.sintefcertification.no/Product/Index/1445"
internal const val NORWEGIAN_MAPEI_PDF="https://www.sintefcertification.no/product/download/1551"
internal const val NORWEGIAN_MAPEI_FAQ="https://www.mapei.com/no/no/teknisk-support/faq"
internal const val NORWEGIAN_MAPEI_MEMBRANE="Mapegum WPS"
internal fun hasNorwegianMapei(profile:CountryProfileSnapshot?):Boolean =
    profile?.countryCode=="NO" && listOf(NORWEGIAN_MAPEI_TG,NORWEGIAN_MAPEI_PDF,NORWEGIAN_MAPEI_FAQ).all{url->profile.references.any{it.url==url}}
private fun norwegianMapeiOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))listOf(NORWEGIAN_MAPEI_MEMBRANE)else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Mapei" || it.productName!=NORWEGIAN_MAPEI_MEMBRANE})return emptyList()
    return when(category){
        // No vapour-resistance field yet: conservative primer selection, other documented options remain manual.
        "pohjuste (primer)"->listOf("Primer VT Plus")
        "nurkkavahvike / vahvikenauha"->listOf("Mapeguard ST","Mapeguard IC","Mapeguard EC","Mapeband BT","Mapeband Easy","Mapeband Easy 90°","Mapeband Easy 270°")
        "läpivientivahvike"->listOf("Mapeguard PC 10-24 mm","Mapeguard PC 28-50 mm","Mapeguard PC 32-55 mm","Mapeguard PC 50-75 mm","Mapeguard PC 75-110 mm","Mapeguard WC")
        "läpivientien tiivistysmassa"->listOf(NORWEGIAN_MAPEI_MEMBRANE)
        "kaivolaippa / lattiakaivovahvike"->if(selected.any{it.surface=="Lattia"})listOf("Mapeband B DC","Mapeband B DCL")else emptyList()
        "kiinnityslaasti"->listOf("Keraflex Vario S1 Quick","Keraflex","Ultralite Flex","Ultralite S1 Flex Quick","Ultralite S2 Flex","Ultralite S2 Flex Quick","Adesilex P9","Megafix","Megalite S1 Flex Quick","Megalite S2 Flex","Megalite S2 Flex Quick")
        else->emptyList()
    }
}
// SINTEF TG 20671, 20958 and 2101: tables 1 and 3, conditions in section 6.
// Restrict primers to the documented higher vapour resistance alternatives; other choices remain manual.
internal const val NORWEGIAN_KIILTO_PDF="https://www.sintefcertification.no/Product/Download/10734"
internal const val NORWEGIAN_SCHOENOX_PDF="https://www.sintefcertification.no/Product/Download/11695"
internal const val NORWEGIAN_ARDEX_PDF="https://www.sintefcertification.no/Product/Download/10605"
private data class NorwegianWetSystem(val maker:String,val source:String,val tg:String,val membranes:List<String>,val options:Map<String,List<String>>)
private val norwegianWetSystems=listOf(
    NorwegianWetSystem("Kiilto",NORWEGIAN_KIILTO_PDF,"20671",listOf("Kiilto KeraPro"),mapOf(
        "pohjuste (primer)" to listOf("Kiilto K1"),
        "nurkkavahvike / vahvikenauha" to listOf("Kiilto Sisänurkkavahvike","Kiilto Ulkonurkkavahvike","Kiilto KeraSafe saumanauha"),
        "läpivientivahvike" to listOf("10-16","18-34","34-55","55-75","100-140").map{"Kiilto Läpivientikappale $it mm"},
        "kaivolaippa / lattiakaivovahvike" to listOf("Kiilto Easy Kaivolaippa","Kiilto Lattiakaivovahvike"),
        "kiinnityslaasti" to listOf("Kiilto Lightfix"),
        "elastinen saumausmassa" to listOf("Kiilto Pro Sanitary Silicone")
    )),
    NorwegianWetSystem("Schönox",NORWEGIAN_SCHOENOX_PDF,"20958",listOf("Schönox HA PRO"),mapOf(
        "pohjuste (primer)" to listOf("Schönox SPR"),
        "nurkkavahvike / vahvikenauha" to listOf("Schönox ST IC","Schönox ST EA","Schönox ST","Schönox ST BT"),
        "läpivientivahvike" to listOf("Schönox CM","Wetstop C"),
        "kaivolaippa / lattiakaivovahvike" to listOf("Schönox ST BC1")
        // TG names the Q series, not individual adhesive products; keep those manual until verified.
    )),
    NorwegianWetSystem("ARDEX",NORWEGIAN_ARDEX_PDF,"2101",listOf("Ardex 7+8","Ardex 8+9","Ardex 8+9 LW"),mapOf(
        "pohjuste (primer)" to listOf("Ardex P2D"),
        "nurkkavahvike / vahvikenauha" to listOf("Ardex SK 12","Ardex SK 90","Ardex SK 270"),
        "läpivientivahvike" to listOf("12-22","25-35","40-60","50-80","80-110").map{"Ardex SRM $it mm"},
        "kaivolaippa / lattiakaivovahvike" to listOf("Ardex STA slukmansjetter"),
        "kiinnityslaasti" to listOf("Ardex X 7 G Plus","Ardex X 77","Ardex X 77W","Ardex X 77 S","Ardex X 78","Ardex X 32","Ardex S 48","Ardex X 701 F","Ardex X 78 S","Ardex X 90 Outdoor")
    ))
)
private fun norwegianSystems(profile:CountryProfileSnapshot?)=norwegianWetSystems.filter{system->
    profile?.countryCode=="NO" && profile.references.any{it.url==system.source}
}
private fun norwegianSystemForProduct(profile:CountryProfileSnapshot?,name:String)=
    norwegianSystems(profile).singleOrNull{system->name in system.membranes || system.options.values.any{name in it}}
private fun norwegianMultiSystemOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    val systems=norwegianSystems(profile)
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))
        (if(hasNorwegianMapei(profile))listOf(NORWEGIAN_MAPEI_MEMBRANE)else emptyList())+systems.flatMap{it.membranes}
        else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.surface !in listOf("Seinä","Lattia")})return emptyList()
    if(selected.all{it.manufacturer=="Mapei" && it.productName==NORWEGIAN_MAPEI_MEMBRANE} && hasNorwegianMapei(profile))return norwegianMapeiOptions(materials,entry)
    val system=systems.singleOrNull{s->selected.all{it.manufacturer==s.maker && it.productName in s.membranes}}?:return emptyList()
    // The certificate lists several membranes; a transition between different membranes still needs separate evidence.
    if(selected.map{it.productName}.distinct().size!=1)return emptyList()
    if(category=="kaivolaippa / lattiakaivovahvike" && selected.none{it.surface=="Lattia"})return emptyList()
    return system.options[category].orEmpty()
}
// Weber France publishes this particular walk-in shower assembly, not universal SPEC/SEL equivalence.
internal const val FRENCH_WEBER_GUIDE="https://www.fr.weber/pose-du-carrelage/realiser-letancheite-et-la-pose-de-carrelage-dans-une-douche-litalienne"
internal const val FRENCH_WEBER_HYDRO="https://www.fr.weber/pose-du-carrelage/les-systemes-sous-carrelage/webersys-hydro-stop"
internal const val FRENCH_WEBER_PROTEC="https://www.fr.weber/pose-du-carrelage/les-systemes-sous-carrelage/webersys-protec"
internal const val FRENCH_WEBER_FLOOR="webersys hydro stop"
internal const val FRENCH_WEBER_WALL="webersys protec"
internal fun hasFrenchWeber(profile:CountryProfileSnapshot?)=profile?.countryCode=="FR" &&
    listOf(FRENCH_WEBER_GUIDE,FRENCH_WEBER_HYDRO,FRENCH_WEBER_PROTEC).all{url->profile.references.any{it.url==url}}
private fun frenchWeberMembrane(surface:String)=when(surface){
    "Seinä"->listOf(FRENCH_WEBER_WALL)
    "Lattia"->listOf(FRENCH_WEBER_FLOOR)
    else->emptyList()
}
private fun frenchWeberOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return frenchWeberMembrane(entry.surface)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Weber" || it.productName !in frenchWeberMembrane(it.surface)})return emptyList()
    val wall=selected.any{it.surface=="Seinä"}
    val floor=selected.any{it.surface=="Lattia"}
    return when(category){
        "nurkkavahvike / vahvikenauha"->listOf("BE14")+(if(floor && entry.surface!="Seinä")listOf("AR12")else emptyList())
        "läpivientivahvike"->if(wall && entry.surface!="Lattia")listOf("PM12")else emptyList()
        "kiinnityslaasti"->when(entry.surface){
            "Seinä"->if(wall)listOf("weberfix premium²")else emptyList()
            "Lattia"->if(floor)listOf("weberepox easy")else emptyList()
            else->if(floor && !wall)listOf("weberepox easy")else if(wall && !floor)listOf("weberfix premium²")else emptyList()
        }
        "seinäsaumaus"->if(wall)listOf("weberepox easy")else emptyList()
        "lattiasaumaus"->if(floor)listOf("weberepox easy")else emptyList()
        "elastinen saumausmassa"->listOf("weberfug 881")
        // The guide does not identify a unique drain collar or universal primer. These remain manual.
        else->emptyList()
    }
}
// Ordinary indoor 825 sheet system, not an automatic approval for chemical exposure.
internal const val GERMAN_WEBER_FOIL_TDS="https://www.de.weber/files/de/2025-05/TM_weber_tec_825_447_de_20250506.pdf"
internal const val GERMAN_WEBER_FOIL_GUIDE="https://www.de.weber/baustoffe-zur-fliesenverlegung/herstellen-einer-verbundabdichtung"
internal const val GERMAN_WEBER_FOIL_ABP="https://www.de.weber/files/de/2024-04/abP_P-83631801.201.pdf"
internal const val GERMAN_WEBER_FOIL="weber.tec 825"
internal fun hasGermanWeberFoil(profile:CountryProfileSnapshot?)=profile?.countryCode=="DE" &&
    listOf(GERMAN_WEBER_FOIL_TDS,GERMAN_WEBER_FOIL_GUIDE,GERMAN_WEBER_FOIL_ABP).all{url->profile.references.any{it.url==url}}
internal fun offersLocalFoilAdhesive(profile:CountryProfileSnapshot?)=hasSwedishWetCatalog(profile) || hasSwedishSchoenox(profile) || hasGermanWeberFoil(profile) || hasGermanSchoenoxFoil(profile)
private val germanWeberFoilComponents=mapOf(
    "pohjuste (primer)" to listOf("weber.prim 801","weber.prim 803"),
    "folielim" to listOf("weber.tec 824"),
    "nurkkavahvike / vahvikenauha" to listOf("weber.tec 828 DBG","weber.tec 828 DIG","weber.tec 828 DAG"),
    "läpivientivahvike" to listOf("weber.tec 828 MDKG"),
    "läpivientien tiivistysmassa" to listOf("weber.tec 824"),
    "kiinnityslaasti" to listOf("weber.xerm 859 F"),
    "seinäsaumaus" to listOf("weber.fug 877","weber.fug 875 F","weber.fug 873"),
    "lattiasaumaus" to listOf("weber.fug 877","weber.fug 875 F","weber.fug 873")
)
private fun germanWeberFoilSource(name:String)="Weber DE · $name · TDB 2025-05-05 · abP P-83631801.201 · $GERMAN_WEBER_FOIL_TDS · $GERMAN_WEBER_FOIL_ABP · $GERMAN_WEBER_FOIL_GUIDE"
internal const val GERMAN_WEBER_822="https://www.de.weber/files/de/2025-05/TM_weber_tec_822_1886_de.pdf?cb=35bffd4a"
internal const val GERMAN_WEBER_SYSTEM="https://www.de.weber/baustoffe-zur-fliesenverlegung/ausfuehrung-einer-abdichtung-im-verbund-fuer-privat-genutzte-feuchtraeume-im-innenbereich"
internal const val GERMAN_WEBER_SCOPE="https://www.de.weber/en/tile-fixing-products/waterproofing-coats/webertec-822"
internal const val GERMAN_SCHOENOX_AB_TDS="https://deu.sika.com/schoenox/dam/dms/de-schoenox/5/pds-schoenox-ab-30ab10.pdf"
internal const val GERMAN_SCHOENOX_IFIX_TDS="https://deu.sika.com/schoenox/dam/dms/de-schoenox/o/pds-schoenox-ifixfubo.pdf"
internal const val GERMAN_SCHOENOX_ABP="https://deu.sika.com/schoenox/dam/dms/de-schoenox/3/abp-abdichtung-imverbundschoenoxab-plus-schoenoxifixp-512180211.pdf"
internal val germanSchoenoxFoils=listOf("SCHÖNOX AB 10","SCHÖNOX AB 30")
private fun hasGermanSchoenoxFoil(profile:CountryProfileSnapshot?)=profile?.countryCode=="DE" &&
    listOf(GERMAN_SCHOENOX_AB_TDS,GERMAN_SCHOENOX_IFIX_TDS,GERMAN_SCHOENOX_ABP).all{url->profile.references.any{it.url==url}}
private val germanSchoenoxFoilComponents=mapOf(
    "pohjuste (primer)" to listOf("SCHÖNOX KH","SCHÖNOX KH FIX"),
    "folielim" to listOf("SCHÖNOX iFIX"),
    "nurkkavahvike / vahvikenauha" to listOf("SCHÖNOX ST 25","SCHÖNOX ST 50","SCHÖNOX ST-IC INNENECKE","SCHÖNOX ST-EA AUSSENECKE"),
    "läpivientivahvike" to listOf("SCHÖNOX D DEHNZONENMANSCHETTE WAND","SCHÖNOX ST DICHTMANSCHETTE BODEN"),
    "läpivientien tiivistysmassa" to listOf("SCHÖNOX iFIX"),
    "kiinnityslaasti" to listOf("SCHÖNOX SFK","SCHÖNOX Q4 RAPID","SCHÖNOX Q9 W","SCHÖNOX KR","SCHÖNOX CF DESIGN","SCHÖNOX Q6","SCHÖNOX Q6W","SCHÖNOX Q8","SCHÖNOX Q12","SCHÖNOX Q30")
)
private fun germanSchoenoxFoilSource(name:String)="SCHÖNOX DE · $name · AB/iFIX · abP P-5121/802/11-MPA BS · 2026-09-08 / 2031-09-07 · $GERMAN_SCHOENOX_AB_TDS · $GERMAN_SCHOENOX_IFIX_TDS · $GERMAN_SCHOENOX_ABP"
internal const val GERMAN_SCHOENOX_HA="https://deu.sika.com/schoenox/dam/dms/de-schoenox/n/pds-schoenox-ha-pro.pdf"
internal const val GERMAN_SCHOENOX_MATRIX="https://deu.sika.com/schoenox/dam/dms/de-schoenox/q/scx-abdichtungen-aws.pdf"
internal const val GERMAN_WEBER_MEMBRANE="weber.tec 822"
internal val germanSchoenoxMembranes=listOf("SCHÖNOX HA PRO","SCHÖNOX HA PRO II")
private fun hasGermanWeber(profile:CountryProfileSnapshot?)=profile?.countryCode=="DE" &&
    listOf(GERMAN_WEBER_822,GERMAN_WEBER_SYSTEM,GERMAN_WEBER_SCOPE).all{url->profile.references.any{it.url==url}}
private fun hasGermanSchoenox(profile:CountryProfileSnapshot?)=profile?.countryCode=="DE" &&
    listOf(GERMAN_SCHOENOX_HA,GERMAN_SCHOENOX_MATRIX).all{url->profile.references.any{it.url==url}}
private fun germanWeberOptions(category:String):List<String> = when(category){
    "pohjuste (primer)"->listOf("weber.prim 801","weber.prim 803","weber.prim 804")
    "nurkkavahvike / vahvikenauha"->listOf("weber.tec 828 DB 75","weber.tec 828 DI","weber.tec 828 DA")
    "läpivientivahvike"->listOf("weber.tec 828 MA")
    "läpivientien tiivistysmassa"->listOf(GERMAN_WEBER_MEMBRANE)
    "kiinnityslaasti"->listOf("weber.xerm 861")
    "seinäsaumaus","lattiasaumaus"->listOf("weber.fug 875 BlueComfort")
    "elastinen saumausmassa"->listOf("weber.fug 880","weber.fug 881","weber.fug 883")
    else->emptyList()
}
private fun germanSchoenoxOptions(category:String):List<String> = when(category){
    "pohjuste (primer)"->listOf("SCHÖNOX KH","SCHÖNOX KH FIX","SCHÖNOX GEA","SCHÖNOX SHP")
    "nurkkavahvike / vahvikenauha"->listOf("SCHÖNOX ST50","SCHÖNOX ST25","SCHÖNOX IC","SCHÖNOX EC","SCHÖNOX SC")
    "läpivientivahvike"->listOf("SCHÖNOX D DEHNZONENMANSCHETTE WAND")
    "läpivientien tiivistysmassa"->germanSchoenoxMembranes
    "kiinnityslaasti"->listOf("SCHÖNOX Q12","SCHÖNOX Q8","SCHÖNOX Q6")
    else->emptyList()
}
internal val germanS1=listOf("ARDEX S 1-K PLUS","ARDEX S 1-K C PLUS")
internal const val GERMAN_S7_NAME="ARDEX S 7 PLUS W"
private val germanCommonTileAdhesives=listOf("ARDEX X 6","ARDEX X 7 G FLEX","ARDEX X 7 G S","ARDEX X 7 G Plus","ARDEX X 77","ARDEX X 78","ARDEX X 80","ARDEX X 80 S","ARDEX X 90","ARDEX X 32","ARDEX WA")
internal fun hasGermanWetCatalog(profile:CountryProfileSnapshot?):Boolean =
    profile?.countryCode=="DE" && listOf(GERMAN_ARDEX_S1,GERMAN_ARDEX_S7,GERMAN_TRICOM).all{url->profile.references.any{it.url==url}}
// German manufacturer catalog 2025, pp. 57 and 62, and German product TDS.
internal const val GERMAN_MAPEI_TDS="https://cdnmedia.mapei.com/docs/librariesprovider43/products-documents/1_02014_mapegum-wps_de-de_970d3c3a5a5046f1915a830413a67bc2.pdf?sfvrsn=ef6b2504_0"
internal const val GERMAN_MAPEI_CATALOG="https://cdnmedia.mapei.com/docs/librariesprovider43/lines-technical-documentation/mapei-gesamtkatalog-2025.pdf?sfvrsn=c5a37d8b_4"
internal const val GERMAN_MAPEI_MEMBRANE="Mapegum WPS"
internal fun hasGermanMapei(profile:CountryProfileSnapshot?)=profile?.countryCode=="DE" &&
    listOf(GERMAN_MAPEI_TDS,GERMAN_MAPEI_CATALOG).all{url->profile.references.any{it.url==url}}
// Only named products from the public TDS/catalog. Drain details and exact accessory variants stay manual.
private val germanMapeiComponents=mapOf(
    "pohjuste (primer)" to listOf("Eco Prim T Plus"),
    "nurkkavahvike / vahvikenauha" to listOf("Mapeband","Mapeband PE 120","Mapeband Easy"),
    "läpivientien tiivistysmassa" to listOf(GERMAN_MAPEI_MEMBRANE),
    "kiinnityslaasti" to listOf("Ultralite S1 Flex Zero","Ultralite S1 Flex Quick","Ultralite S2 Flex","Ultralite S2 Flex Quick","Keraflex Extra S1 LD Zero","Keraflex Maxi S1 Zero","Keraquick Maxi S1","Adesilex P9","Mapestone Maxi S1 Zero"),
    "seinäsaumaus" to listOf("Ultracolor Plus","Kerapoxy Easy Design")
)
private fun germanMapeiProduct(name:String)=name==GERMAN_MAPEI_MEMBRANE || germanMapeiComponents.values.any{name in it}
private fun germanMapeiSource(name:String)="Mapei DE · $name · TDB · Gesamtkatalog 2025 pp. 57, 62 · $GERMAN_MAPEI_TDS · $GERMAN_MAPEI_CATALOG"
// Local Kiilto systems are independent even where product names overlap.
internal const val DANISH_KERAFIBER="https://www.kiilto.dk/product/kiilto-kerafiber/"
internal const val DANISH_KERAFIBER_SYSTEM="https://www.kiilto.dk/byggeri/losninger/vadrumssikring/"
internal const val DANISH_KERAFIBER_NAME="Kiilto Kerafiber"
internal const val LATVIAN_FIBERGUM="https://www.kiilto.lv/produkts/kiilto-fibergum/"
internal const val LATVIAN_FIBERGUM_SYSTEM="https://www.kiilto.lv/celtnieciba/risinajumi/hidroizolacija/kiilto-fibergum-sistema/"
internal const val LATVIAN_FIBERGUM_NAME="Kiilto Fibergum"
internal const val LITHUANIAN_FIBERGUM="https://www.kiilto.lt/produktas/kiilto-fibergum/"
internal const val LITHUANIAN_FIBERGUM_SYSTEM="https://www.kiilto.lt/statybos-sektorius/sprendimai/hidroizoliavimas/kiilto-fibergum-sistema/"
internal const val LITHUANIAN_FIBERGUM_NAME="Kiilto Fibergum"
internal fun hasLithuanianFibergum(profile:CountryProfileSnapshot?)=profile?.countryCode=="LT" &&
    listOf(LITHUANIAN_FIBERGUM,LITHUANIAN_FIBERGUM_SYSTEM).all{url->profile.references.any{it.url==url}}
internal fun hasDanishKerafiber(profile:CountryProfileSnapshot?)=profile?.countryCode=="DK" &&
    listOf(DANISH_KERAFIBER,DANISH_KERAFIBER_SYSTEM).all{url->profile.references.any{it.url==url}}
internal fun hasLatvianFibergum(profile:CountryProfileSnapshot?)=profile?.countryCode=="LV" &&
    listOf(LATVIAN_FIBERGUM,LATVIAN_FIBERGUM_SYSTEM).all{url->profile.references.any{it.url==url}}
private fun localNordicBalticKiiltoOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val danish=hasDanishKerafiber(profile)
    val lithuanian=hasLithuanianFibergum(profile)
    if(!danish && !hasLatvianFibergum(profile) && !lithuanian)return emptyList()
    val membrane=if(danish)DANISH_KERAFIBER_NAME else if(lithuanian)LITHUANIAN_FIBERGUM_NAME else LATVIAN_FIBERGUM_NAME
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return if(entry.surface in listOf("Seinä","Lattia"))listOf(membrane)else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Kiilto" || it.productName!=membrane || it.surface !in listOf("Seinä","Lattia")})return emptyList()
    if(selected.none{it.surface=="Lattia"} && (entry.surface=="Lattia" || category in listOf("lattiasaumaus","kaivolaippa / lattiakaivovahvike")))return emptyList()
    if(selected.none{it.surface=="Seinä"} && (entry.surface=="Seinä" || category=="seinäsaumaus"))return emptyList()
    return if(danish)when(category){
        "pohjuste (primer)"->listOf("Kiilto Pro Keraprimer","Kiilto Pro PrimerOne")
        "nurkkavahvike / vahvikenauha"->listOf("Kiilto Nurkkavahvikenauha")
        "läpivientien tiivistysmassa"->listOf("Kiilto Pro XPU")
        "kaivolaippa / lattiakaivovahvike"->listOf("Kiilto Lattiakaivovahvike","Kiilto Easy")
        "kiinnityslaasti"->listOf("Kiilto Superfix DF","Kiilto Flexfix")
        // The system page does not name exact grout/silicone or pipe-collar variants.
        else->emptyList()
    }else when(category){
        "pohjuste (primer)"->listOf("Kiilto Pro Fibergum Primer")
        "nurkkavahvike / vahvikenauha"->listOf("Kiilto Nurkkavahvikenauha","Kiilto Butyylinauha","Kiilto KeraSafe Saumanauha","Kiilto Sisänurkkavahvike","Kiilto Ulkonurkkavahvike")
        "läpivientivahvike"->listOf("Kiilto Läpivientivahvike")
        "kaivolaippa / lattiakaivovahvike"->listOf("Kiilto Kaivolaippa")
        "kiinnityslaasti"->listOf("Kiilto Superfix DF","Kiilto Kerapid DF")
        "tasoite"->when(entry.surface){
            "Seinä"->if(lithuanian)listOf("Kiilto KL","Kiilto TT")else listOf("Kiilto OT Light","Kiilto OT","Kiilto KL","Kiilto TT")
            "Lattia"->if(lithuanian)listOf("Kestonit Optio","Kestonit Termo")else listOf("Kiilto 70","Kestonit Optio","Kestonit Termo")
            else->emptyList()
        }
        "seinäsaumaus"->listOf("Kiilto Pro Tile grout")
        "lattiasaumaus"->listOf("Kiilto Pro Tile grout","Kiilto Pro Floor Tile grout")
        "elastinen saumausmassa"->listOf("Kiilto Pro Sanitary Silicone")
        else->emptyList()
    }
}
// Poland: manufacturer distinguishes intermittent splash exposure from continuous flowing water.
internal const val POLISH_WEBER_GUIDE="https://www.pl.weber/lazienka"
internal const val POLISH_WEBER_ASSEMBLY="https://www.pl.weber/ukladanie-plytek/ukladanie-plytek-ceramicznych-w-lazience-oraz-pomieszczeniach-mokrych-i-wilgotnych"
internal const val POLISH_WEBER_822="https://www.pl.weber/hydroizolacje/srodki-uszczelniajace/webertec-822"
internal const val POLISH_WEBER_824="https://www.pl.weber/hydroizolacje/hydroizolacje-mineralne/webertec-824"
internal const val POLISH_WEBER_D3="https://www.pl.weber/hydroizolacje/hydroizolacje-mineralne/webertec-superflex-d3"
internal const val POLISH_WEBER_828="https://www.pl.weber/hydroizolacje/srodki-uszczelniajace/webertec-828-db-75-150"
internal const val POLISH_WEBER_LIQUID="weber.tec 822"
internal val polishWeberMinerals=listOf("weber.tec 824","webertec Superflex D3")
internal fun hasPolishWeber(profile:CountryProfileSnapshot?)=profile?.countryCode=="PL" &&
    listOf(POLISH_WEBER_GUIDE,POLISH_WEBER_ASSEMBLY,POLISH_WEBER_822,POLISH_WEBER_824,POLISH_WEBER_D3,POLISH_WEBER_828).all{url->profile.references.any{it.url==url}}
private fun polishWeberMembranes(surface:String)=when(surface){
    // No exposure field yet; do not suggest dispersion membrane on floor.
    "Seinä"->listOf(POLISH_WEBER_LIQUID)+polishWeberMinerals
    "Lattia"->polishWeberMinerals
    else->emptyList()
}
private fun polishWeberOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return polishWeberMembranes(entry.surface)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Weber" || it.productName !in polishWeberMembranes(it.surface)})return emptyList()
    val membrane=selected.map{it.productName}.distinct().singleOrNull()?:return emptyList()
    if(selected.none{it.surface=="Lattia"} && (entry.surface=="Lattia" || category in listOf("lattiasaumaus","kaivolaippa / lattiakaivovahvike")))return emptyList()
    if(selected.none{it.surface=="Seinä"} && (entry.surface=="Seinä" || category=="seinäsaumaus"))return emptyList()
    return if(membrane==POLISH_WEBER_LIQUID)when(category){
        "pohjuste (primer)"->listOf("weber PG212")
        "nurkkavahvike / vahvikenauha"->listOf("UNI 120/70")
        "läpivientien tiivistysmassa"->listOf(POLISH_WEBER_LIQUID)
        "kiinnityslaasti"->listOf("weber ZP414","weber ZP415","weber ZP418")
        "seinäsaumaus"->listOf("weber.fug 877")
        "elastinen saumausmassa"->listOf("weber.fug 881","weber.fug 882")
        else->emptyList()
    }else when(category){
        "nurkkavahvike / vahvikenauha"->listOf("weber.tec 828 DB 75","weber.tec 828 DB 150")
        "läpivientien tiivistysmassa"->listOf(membrane)
        "kiinnityslaasti"->listOf("weber ZP414")
        else->emptyList()
    }
}
private fun polishWeberSource(name:String,membrane:String?)=when(membrane){
    POLISH_WEBER_LIQUID->"Weber PL · $name · $POLISH_WEBER_822 · $POLISH_WEBER_GUIDE · $POLISH_WEBER_ASSEMBLY"
    "weber.tec 824"->"Weber PL · $name · $POLISH_WEBER_824 · $POLISH_WEBER_828 · $POLISH_WEBER_GUIDE"
    "webertec Superflex D3"->"Weber PL · $name · $POLISH_WEBER_D3 · $POLISH_WEBER_828 · $POLISH_WEBER_GUIDE"
    else->"Weber PL · $name · $POLISH_WEBER_GUIDE"
}
// Danish ARDEX July 2026 TDS, printed pp. 90–91 and 98–99.
internal const val DANISH_ARDEX_S1="https://ardex.dk/wp-content/uploads/2023/02/S1KPLUS.pdf"
internal const val DANISH_ARDEX_89="https://ardex.dk/wp-content/uploads/2019/03/8_9.pdf"
internal const val DANISH_ARDEX_STA="https://ardex.dk/produkt/ardex-sta/"
internal const val DANISH_ARDEX_SK12="https://ardex.dk/produkt/ardex-sk-12-tricom/"
internal val danishArdexMembranes=listOf("ARDEX S 1-K PLUS","ARDEX 8+9")
internal fun hasDanishArdex(profile:CountryProfileSnapshot?)=profile?.countryCode=="DK" &&
    listOf(DANISH_ARDEX_S1,DANISH_ARDEX_89,DANISH_ARDEX_STA,DANISH_ARDEX_SK12).all{url->profile.references.any{it.url==url}}
private fun danishArdexOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="ARDEX" || it.productName !in danishArdexMembranes || it.surface !in listOf("Seinä","Lattia")})return emptyList()
    val membrane=selected.map{it.productName}.distinct().singleOrNull()?:return emptyList()
    val wall=selected.any{it.surface=="Seinä"}
    val floor=selected.any{it.surface=="Lattia"}
    if((!floor && (entry.surface=="Lattia" || category in listOf("lattiasaumaus","kaivolaippa / lattiakaivovahvike"))) ||
        (!wall && (entry.surface=="Seinä" || category=="seinäsaumaus")))return emptyList()
    val s1=membrane==danishArdexMembranes.first()
    return when(category){
        "pohjuste (primer)"->if(s1)listOf("ARDEX P 51")else emptyList() // P2D is a vapour barrier, not a generic primer.
        "nurkkavahvike / vahvikenauha"->listOf("ARDEX SK 12 TRICOM")+(if(!s1)listOf("ARDEX SFB 10")else emptyList())
        "kaivolaippa / lattiakaivovahvike"->if(floor)listOf("ARDEX STA")else emptyList()
        "läpivientien tiivistysmassa"->listOf(membrane)
        "kiinnityslaasti"->listOf("ARDEX X 77","ARDEX X 77 W","ARDEX X 77 S","ARDEX X 90","ARDEX X 32","ARDEX S 48")+
            (if(floor && entry.surface!="Seinä")listOf("ARDEX X 78")else emptyList())
        "seinäsaumaus","lattiasaumaus"->if(s1)listOf("ARDEX WA","ARDEX RG 12")else emptyList()
        else->emptyList()
    }
}
private fun danishMultiSystemOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    if(entry.category.trim().equals("Vedeneriste",true))return if(entry.surface in listOf("Seinä","Lattia"))
        (if(hasDanishKerafiber(profile))listOf(DANISH_KERAFIBER_NAME)else emptyList())+
        (if(hasDanishArdex(profile))danishArdexMembranes else emptyList())else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    return when{
        selected.isEmpty()->emptyList()
        hasDanishArdex(profile) && selected.all{it.manufacturer=="ARDEX"}->danishArdexOptions(materials,entry)
        hasDanishKerafiber(profile) && selected.all{it.manufacturer=="Kiilto"}->localNordicBalticKiiltoOptions(profile,materials,entry)
        else->emptyList()
    }
}
private fun danishArdexSource(name:String,membrane:String?)="ARDEX DK · $name · TDS 07/2026 · "+(when(membrane){
    danishArdexMembranes.first()->DANISH_ARDEX_S1
    danishArdexMembranes.last()->DANISH_ARDEX_89
    else->"$DANISH_ARDEX_S1 · $DANISH_ARDEX_89"
})+" · $DANISH_ARDEX_STA · $DANISH_ARDEX_SK12"
// April 2026 Swedish guide supersedes October 2025. Only Folie 1 is selectable until
// the editor can distinguish Folie 2's absorbent-substrate and separate seam requirements.
internal const val SWEDISH_SCHOENOX_GUIDE="https://media-pms2.schoenox.net/schonox/brochures/schonox-folie-monteringsanvisning-202604-low-res_1.pdf"
internal const val SWEDISH_SCHOENOX_LIST="https://www.schonox.com/se/service-center/multi-nedladdning/"
internal const val SWEDISH_SCHOENOX_WSF="SCHÖNOX WSF"
internal const val SWEDISH_SCHOENOX_MOUNT="SCHÖNOX iFIX PLUS"
internal fun hasSwedishSchoenox(profile:CountryProfileSnapshot?)=profile?.countryCode=="SE" &&
    listOf(SWEDISH_SCHOENOX_GUIDE,SWEDISH_SCHOENOX_LIST).all{url->profile.references.any{it.url==url}}
private fun swedishSchoenoxOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="Schönox" || it.productName!=SWEDISH_SCHOENOX_WSF || it.surface !in listOf("Seinä","Lattia")})return emptyList()
    val wall=selected.any{it.surface=="Seinä"}
    val floor=selected.any{it.surface=="Lattia"}
    if((!floor && (entry.surface=="Lattia" || category in listOf("lattiasaumaus","kaivolaippa / lattiakaivovahvike"))) ||
        (!wall && (entry.surface=="Seinä" || category=="seinäsaumaus")))return emptyList()
    return when(category){
        "folielim"->listOf(SWEDISH_SCHOENOX_MOUNT)
        "pohjuste (primer)"->listOf("SCHÖNOX KH","SCHÖNOX KH FIX")
        "nurkkavahvike / vahvikenauha"->listOf("WetStop Tätband KL","WetStop Tätband Butyl","WetStop PC Innerhörn","WetStop PC-E Ytterhörn")
        "läpivientivahvike"->listOf("WetStop C Rörmanschett")
        "kaivolaippa / lattiakaivovahvike"->listOf("WetStop MG Brunnsmanschett 370 x 370 mm","WetStop MG-L Brunnsmanschett 250 x 1500 mm")
        "läpivientien tiivistysmassa"->listOf(SWEDISH_SCHOENOX_MOUNT)
        "kiinnityslaasti"->listOf("SCHÖNOX Q4","SCHÖNOX Q4 Rapid","SCHÖNOX Q6","SCHÖNOX Q6 W","SCHÖNOX Q8","SCHÖNOX Q9 W","SCHÖNOX Q12","SCHÖNOX PFK Plus")+
            (if(floor && entry.surface!="Seinä")listOf("SCHÖNOX TT S8")else emptyList())
        else->emptyList()
    }
}
private fun swedishSchoenoxSource(name:String)="SCHÖNOX SE · Folie 1 · $name · April 2026 pp. 9–12 · $SWEDISH_SCHOENOX_GUIDE · $SWEDISH_SCHOENOX_LIST"
internal fun localWetManufacturer(profile:CountryProfileSnapshot?):String=when{
    hasSwedishWetCatalog(profile)->"Kiilto"
    hasSwedishSchoenox(profile)->"Schönox"
    hasDanishKerafiber(profile) || hasLatvianFibergum(profile) || hasLithuanianFibergum(profile)->"Kiilto"
    hasDanishArdex(profile)->"ARDEX"
    hasPolishWeber(profile)->"Weber"
    hasGermanWetCatalog(profile)->"ARDEX"
    hasGermanMapei(profile)->"Mapei"
    hasEstonianWetCatalog(profile) || hasEstonianKeramix(profile)->"Kiilto"
    hasBritishWpc(profile)->"ARDEX"
    hasFrenchWeber(profile)->"Weber"
    hasNorwegianMapei(profile)->"Mapei"
    norwegianSystems(profile).isNotEmpty()->norwegianSystems(profile).first().maker
    else->""
}
internal fun hasLocalWetCatalog(profile:CountryProfileSnapshot?)=localWetManufacturer(profile).isNotBlank() || hasGermanWeber(profile) || hasGermanWeberFoil(profile) || hasGermanSchoenox(profile) || hasGermanSchoenoxFoil(profile)
internal fun localWetProductManufacturer(profile:CountryProfileSnapshot?,name:String):String=when{
    hasSwedishSchoenox(profile) && (name.startsWith("SCHÖNOX ") || name.startsWith("WetStop "))->"Schönox"
    hasDanishArdex(profile) && name.startsWith("ARDEX ")->"ARDEX"
    hasGermanMapei(profile) && germanMapeiProduct(name)->"Mapei"
    norwegianSystemForProduct(profile,name)!=null->norwegianSystemForProduct(profile,name)!!.maker
    (hasGermanWeber(profile) || hasGermanWeberFoil(profile)) && name.startsWith("weber.") -> "Weber"
    (hasGermanSchoenox(profile) || hasGermanSchoenoxFoil(profile)) && name.startsWith("SCHÖNOX ") -> "Schönox"
    else -> localWetManufacturer(profile)
}
private fun germanMembranes(profile:CountryProfileSnapshot?,entry:MaterialEntry):List<String> =
    (if(hasGermanWetCatalog(profile))germanWetOptions(emptyList(),entry)else emptyList())+
    (if(entry.surface=="Seinä" && hasGermanWeber(profile))listOf(GERMAN_WEBER_MEMBRANE)else emptyList())+
    (if(entry.surface in listOf("Seinä","Lattia") && hasGermanWeberFoil(profile))listOf(GERMAN_WEBER_FOIL)else emptyList())+
    (if(entry.surface=="Seinä" && hasGermanSchoenox(profile))germanSchoenoxMembranes else emptyList())+
    (if(entry.surface in listOf("Seinä","Lattia") && hasGermanSchoenoxFoil(profile))germanSchoenoxFoils else emptyList())+
    (if(entry.surface=="Seinä" && hasGermanMapei(profile))listOf(GERMAN_MAPEI_MEMBRANE)else emptyList())
private fun germanMultiSystemOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    if(category=="vedeneriste")return germanMembranes(profile,entry)
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.productName !in germanMembranes(profile,it) || it.manufacturer!=localWetProductManufacturer(profile,it.productName)})return emptyList()
    val maker=selected.map{it.manufacturer}.distinct().singleOrNull()?:return emptyList()
    // A wall-only documented selection must not suggest floor-specific components.
    if(selected.none{it.surface=="Lattia"} && (entry.surface=="Lattia" ||
        category in listOf("lattiasaumaus","kaivolaippa / lattiakaivovahvike")))return emptyList()
    if(selected.none{it.surface=="Seinä"} && (entry.surface=="Seinä" || category=="seinäsaumaus"))return emptyList()
    return when(maker){
        "Mapei"->if(hasGermanMapei(profile) && selected.all{it.productName==GERMAN_MAPEI_MEMBRANE})germanMapeiComponents[category].orEmpty()else emptyList()
        "ARDEX"->germanWetOptions(materials,entry)
        "Weber"->when(selected.map{it.productName}.distinct().singleOrNull()){
            GERMAN_WEBER_MEMBRANE->germanWeberOptions(category)
            GERMAN_WEBER_FOIL->germanWeberFoilComponents[category].orEmpty()
            else->emptyList()
        }
        "Schönox"->when{
            selected.all{it.productName in germanSchoenoxFoils}->germanSchoenoxFoilComponents[category].orEmpty()
            selected.all{it.productName in germanSchoenoxMembranes}->germanSchoenoxOptions(category)
            else->emptyList()
        }
        else->emptyList()
    }
}
private fun germanWetOptions(materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    val category=entry.category.trim().lowercase(java.util.Locale.ROOT)
    // No water-exposure-class field yet: deliberately restrict S1 to wall catalog choices.
    if(category=="vedeneriste")return if(entry.surface=="Seinä")germanS1+GERMAN_S7_NAME else if(entry.surface=="Lattia")listOf(GERMAN_S7_NAME)else emptyList()
    val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    if(selected.isEmpty() || selected.any{it.manufacturer!="ARDEX" || it.productName !in germanWetOptions(emptyList(),it)})return emptyList()
    val s1=selected.any{it.productName in germanS1}
    val s7=selected.any{it.productName==GERMAN_S7_NAME}
    return when(category){
        "pohjuste (primer)"->listOf("ARDEX P 51")
        "nurkkavahvike / vahvikenauha"->listOf("ARDEX SK 12","ARDEX SK 90","ARDEX SK 270")
        "läpivientivahvike"->listOf("ARDEX SK-M 15/30","ARDEX SK-M 40/65","ARDEX SK-M 70/100","ARDEX SK-M 75/130")
        // Drain detail must use a suitable cementitious polymer mortar and approved drain geometry.
        "kaivolaippa / lattiakaivovahvike"->if(selected.any{it.surface=="Lattia" && it.productName==GERMAN_S7_NAME})listOf("ARDEX SK-G","ARDEX SK-B")else emptyList()
        "kiinnityslaasti"->germanCommonTileAdhesives+
            (if(s1 && !s7)listOf("ARDEX X 77 W")else emptyList())+
            (if(s7 && !s1)listOf("ARDEX X 80 W",GERMAN_S7_NAME)else emptyList())
        // TRICOM example system lists these as an assembly with S7, not a universal substitute.
        "tasoite"->if(s7 && !s1)listOf("ARDEX AM 100","ARDEX A 46")else emptyList()
        "seinäsaumaus","lattiasaumaus"->if(s7 && !s1)listOf("ARDEX RG 12 1-6")else emptyList()
        "elastinen saumausmassa"->if(s7 && !s1)listOf("ARDEX SE")else emptyList()
        else->emptyList()
    }
}
internal fun localWetOptions(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<String>{
    if(profile?.countryCode=="DE" && hasLocalWetCatalog(profile))return germanMultiSystemOptions(profile,materials,entry)
    if(hasEstonianWetCatalog(profile) || hasEstonianKeramix(profile))return estonianMultiSystemOptions(profile,materials,entry)
    if(hasDanishKerafiber(profile) || hasDanishArdex(profile))return danishMultiSystemOptions(profile,materials,entry)
    if(hasLatvianFibergum(profile) || hasLithuanianFibergum(profile))return localNordicBalticKiiltoOptions(profile,materials,entry)
    if(hasPolishWeber(profile))return polishWeberOptions(materials,entry)
    if(hasBritishWpc(profile))return britishWpcOptions(materials,entry)
    if(hasFrenchWeber(profile))return frenchWeberOptions(materials,entry)
    if(profile?.countryCode=="NO" && hasLocalWetCatalog(profile))return norwegianMultiSystemOptions(profile,materials,entry)
    if(hasSwedishSchoenox(profile)){
        if(entry.category.trim().equals("Vedeneriste",true))return if(entry.surface in listOf("Seinä","Lattia"))
            (if(hasSwedishWetCatalog(profile))swedishFoils else emptyList())+SWEDISH_SCHOENOX_WSF else emptyList()
        val selected=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
        if(selected.any{it.manufacturer=="Schönox" || it.productName==SWEDISH_SCHOENOX_WSF})return swedishSchoenoxOptions(materials,entry)
    }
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
internal fun localWetSource(profile:CountryProfileSnapshot?,name:String):String =
    if(hasSwedishSchoenox(profile) && (name.startsWith("SCHÖNOX ") || name.startsWith("WetStop ")))swedishSchoenoxSource(name)
    else if(hasDanishArdex(profile) && name.startsWith("ARDEX "))danishArdexSource(name,name)
    else if(hasDanishKerafiber(profile))"Kiilto DK · $name · $DANISH_KERAFIBER · $DANISH_KERAFIBER_SYSTEM"
    else if(hasLatvianFibergum(profile))"Kiilto LV · $name · $LATVIAN_FIBERGUM · $LATVIAN_FIBERGUM_SYSTEM"
    else if(hasLithuanianFibergum(profile))"Kiilto LT · $name · $LITHUANIAN_FIBERGUM · $LITHUANIAN_FIBERGUM_SYSTEM"
    else if(hasPolishWeber(profile))polishWeberSource(name,name)
    else if(hasGermanMapei(profile) && germanMapeiProduct(name))germanMapeiSource(name)
    else if(hasGermanWeberFoil(profile) && (name==GERMAN_WEBER_FOIL || (germanWeberFoilComponents.values.any{name in it} && !hasGermanWeber(profile)))) germanWeberFoilSource(name)
    else if(hasGermanWeber(profile) && name.startsWith("weber.")) "Weber DE · $name · TDB 2026-07-15 · $GERMAN_WEBER_822 · $GERMAN_WEBER_SYSTEM · $GERMAN_WEBER_SCOPE"
    else if(hasGermanSchoenoxFoil(profile) && (name in germanSchoenoxFoils || (!hasGermanSchoenox(profile) && germanSchoenoxFoilComponents.values.any{name in it}))) germanSchoenoxFoilSource(name)
    else if(hasGermanSchoenox(profile) && name.startsWith("SCHÖNOX ")) "SCHÖNOX DE · $name · TDB 2023-04-21 · $GERMAN_SCHOENOX_HA · $GERMAN_SCHOENOX_MATRIX"
    else if(hasFrenchWeber(profile))"Weber FR · $name · $FRENCH_WEBER_GUIDE · $FRENCH_WEBER_HYDRO · $FRENCH_WEBER_PROTEC"
    else if(hasGermanWetCatalog(profile)) "ARDEX DE · $name · TDB 2026-07-17 · $GERMAN_ARDEX_S1 · $GERMAN_ARDEX_S7 · $GERMAN_TRICOM" +
        (if(name in listOf("ARDEX SK-G","ARDEX SK-B"))" · https://www.ardex.de/produkte/abdichtungen/produktdetails/ardex-sk-g" else "")
    else if(norwegianSystemForProduct(profile,name)!=null)norwegianSystemForProduct(profile,name)!!.let{"${it.maker} NO · TG ${it.tg} · $name · ${it.source}"}
    else if(hasNorwegianMapei(profile))"Mapei NO · TG 2402 · $name · $NORWEGIAN_MAPEI_TG · $NORWEGIAN_MAPEI_PDF · $NORWEGIAN_MAPEI_FAQ"
    else if(hasBritishWpc(profile))"ARDEX GB · $name · EAD/NHBC · $BRITISH_WPC_GUIDE · $BRITISH_WPC_TDS"
    else if(hasEstonianKeramix(profile) && name==ESTONIAN_KERAMIX_NAME)"Kiilto EE · $name · $ESTONIAN_KERAMIX · $ESTONIAN_KERAMIX_SYSTEM"
    else if(hasEstonianWetCatalog(profile) && name==ESTONIAN_FIBERGUM_NAME)"Kiilto EE · $name · $ESTONIAN_FIBERGUM · $ESTONIAN_FIBERGUM_SYSTEM"
    else if(hasEstonianWetCatalog(profile) || hasEstonianKeramix(profile)) listOf("Kiilto EE · $name",if(hasEstonianWetCatalog(profile))ESTONIAN_FIBERGUM_SYSTEM else "",if(hasEstonianKeramix(profile))ESTONIAN_KERAMIX_SYSTEM else "").filter(String::isNotBlank).joinToString(" · ")
    else localWetSource(name)
internal fun localWetSourceForEntry(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry,name:String):String {
    val system=if(entry.category.equals("Vedeneriste",true))name else materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}.map{it.productName}.distinct().singleOrNull()
    if(hasSwedishSchoenox(profile) && system==SWEDISH_SCHOENOX_WSF)return swedishSchoenoxSource(name)
    if(hasDanishArdex(profile) && system in danishArdexMembranes)return danishArdexSource(name,system)
    if(hasPolishWeber(profile))return polishWeberSource(name,system)
    if(system==GERMAN_MAPEI_MEMBRANE && hasGermanMapei(profile))return germanMapeiSource(name)
    if(system==GERMAN_WEBER_FOIL && hasGermanWeberFoil(profile))return germanWeberFoilSource(name)
    val membraneNames=materials.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}.map{it.productName}
    if(hasGermanSchoenoxFoil(profile) && (system in germanSchoenoxFoils || (!entry.category.equals("Vedeneriste",true) && membraneNames.isNotEmpty() && membraneNames.all{it in germanSchoenoxFoils})))return germanSchoenoxFoilSource(name)
    if(system==ESTONIAN_KERAMIX_NAME && hasEstonianKeramix(profile))return "Kiilto EE · $name · $ESTONIAN_KERAMIX · $ESTONIAN_KERAMIX_SYSTEM"
    if(system==ESTONIAN_FIBERGUM_NAME && hasEstonianWetCatalog(profile))return "Kiilto EE · $name · $ESTONIAN_FIBERGUM · $ESTONIAN_FIBERGUM_SYSTEM"
    return localWetSource(profile,name)
}
internal fun localFireProducts(profile:CountryProfileSnapshot?):Map<String,List<String>> = when {
    profile?.countryCode=="SE" && profile.references.any{it.url==SWEDISH_D2_GUIDE}->
        mapOf("Sewatek" to listOf("D2-40","D2-60","D2-75","D2-90"))
    profile?.countryCode=="DE" && profile.references.any{it.url==GERMAN_HILTI}->
        mapOf("Hilti" to listOf("CFS-TB ISO","CFS-CC","CFS-C EL","CP 644","CP 648-E","CP 648-S","CFS-B","CFS-RCC"))
    else->emptyMap()
}
internal fun localFireSource(profile:CountryProfileSnapshot?,maker:String,product:String):String? {
    if(product !in localFireProducts(profile)[maker].orEmpty())return null
    return when(profile?.countryCode){"SE"->SWEDISH_D2_GUIDE;"DE"->GERMAN_HILTI;else->null}
}
internal fun localFoilLabel(language:String)=mapOf(
    "en" to "Membrane mounting adhesive","fi" to "Vedeneristekankaan kiinnitysliima","ru" to "Монтажный клей для мембраны",
    "sv" to "Monteringslim för folie","nb" to "Monteringslim for membran","da" to "Monteringslim til membran",
    "et" to "Membraani paigaldusliim","lv" to "Membrānas montāžas līme","lt" to "Membranos montavimo klijai",
    "fr" to "Colle de montage de membrane","es" to "Adhesivo de montaje de membrana","it" to "Adesivo di montaggio della membrana",
    "de" to "Montagekleber für Dichtbahn","pl" to "Klej montażowy do membrany"
)[language.substringBefore('-')]?:pendingGuideAndCatalogLabels[language.substringBefore('-')]?.foilAdhesive?:"Membrane mounting adhesive"

internal fun hasSwedishWetCatalog(profile:CountryProfileSnapshot?):Boolean =
    profile?.countryCode=="SE" && profile.references.any{it.url==SWEDISH_FOIL_GUIDE}
internal fun localWetReviewNeeded(report:InspectionReport):Boolean {
    if(!hasLocalWetCatalog(report.countryProfile))return false
    val entries=report.materials
    val membranes=entries.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
    val known=membranes.filter{it.productName in localWetOptions(report.countryProfile,entries,it) && it.manufacturer==localWetProductManufacturer(report.countryProfile,it.productName)}
    if(known.isEmpty())return entries.any{it.localCatalogSource.isNotBlank() || (it.category.equals("Vedeneriste",true) && it.productName.isNotBlank() &&
        it.manufacturer in listOf("Kiilto","ARDEX","Weber","Schönox","Mapei"))}
    if(known.size!=membranes.size || known.map{it.manufacturer}.distinct().size!=1)return true
    val maker=known.first().manufacturer
    // Polish exposure class and exact drain/transition still require documented review.
    if(hasPolishWeber(report.countryProfile))return true
    // Substrate, exposure and exact drain still require documented review.
    if(hasDanishArdex(report.countryProfile) && maker=="ARDEX")return true
    if(hasSwedishSchoenox(report.countryProfile) && maker=="Schönox")return true
    if(known.any{it.productName in germanSchoenoxFoils} && (known.any{it.productName !in germanSchoenoxFoils} || entries.none{it.category==LOCAL_FOIL_ADHESIVE && it.manufacturer=="Schönox" && it.productName=="SCHÖNOX iFIX"}))return true
    if(known.any{it.productName==GERMAN_WEBER_FOIL} && (known.any{it.productName!=GERMAN_WEBER_FOIL} || entries.none{it.category==LOCAL_FOIL_ADHESIVE && it.manufacturer=="Weber" && it.productName=="weber.tec 824"}))return true
    if(report.countryProfile?.countryCode in listOf("NO","EE") && known.map{it.productName}.distinct().size>1)return true
    // A common tile adhesive does not establish a tested transition between S1 and S7.
    if(hasGermanWetCatalog(report.countryProfile)){
        val membranes=entries.filter{it.category.equals("Vedeneriste",true) && it.productName.isNotBlank()}
        if(membranes.any{it.productName in germanS1} && membranes.any{it.productName==GERMAN_S7_NAME})return true
    }
    // Any manually recorded or previously selected product outside the current documented choices needs review.
    val knownCategories=setOf("vedeneriste","folielim","pohjuste (primer)","kaivolaippa / lattiakaivovahvike","nurkkavahvike / vahvikenauha",
        "läpivientivahvike","läpivientien tiivistysmassa","kiinnityslaasti","tasoite","seinäsaumaus","lattiasaumaus","elastinen saumausmassa")
    return entries.any{e->e.productName.isNotBlank() && e.category.trim().lowercase(java.util.Locale.ROOT) in knownCategories &&
        (e.manufacturer!=maker || e.productName !in localWetOptions(report.countryProfile,entries,e))}
}
internal fun changeLocalWetMaterials(report:InspectionReport,materials:List<MaterialEntry>):InspectionReport {
    if(report.materials==materials)return report
    val next=report.copy(materials=materials)
    if(!hasLocalWetCatalog(report.countryProfile))return next
    val contextCategories=setOf("vedeneriste","folielim","pohjuste (primer)")
    fun context(items:List<MaterialEntry>)=items.filter{it.category.trim().lowercase(java.util.Locale.ROOT) in contextCategories}
        .map{listOf(it.id,it.manufacturer,it.productName,it.surface)}
    val revised=next.copy(inspectionResult="",
        signatureStrokes=if(report.settingsSnapshotCreated)report.signatureStrokes else emptyList(),
        signatureImagePath=if(report.settingsSnapshotCreated)report.signatureImagePath else "")
    return if(context(report.materials)==context(materials))revised else revised.copy(
        waterproofingSpecProductKey="",waterproofingFloorSpecProductKey=null,waterproofingSpecSource="",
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
)[language.substringBefore('-')]?:pendingGuideAndCatalogLabels[language.substringBefore('-')]?.materialReview?: "Verify the combination against the installation guide."

/** Exact product-specific evidence from the immutable country snapshot. Never infer
 * technical values from a different membrane in the same manufacturer's catalog. */
internal fun localWetMembraneEvidence(profile:CountryProfileSnapshot?,materials:List<MaterialEntry>,entry:MaterialEntry):List<CountryReference>{
    if(profile==null || !entry.category.equals("Vedeneriste",true) || entry.productName.isBlank())return emptyList()
    val name=entry.productName
    if(entry.manufacturer!=localWetProductManufacturer(profile,name) || name !in localWetOptions(profile,materials,entry))return emptyList()
    val urls=when(profile.countryCode){
        "EE"->when(name){ESTONIAN_FIBERGUM_NAME->listOf(ESTONIAN_FIBERGUM,ESTONIAN_FIBERGUM_SYSTEM);ESTONIAN_KERAMIX_NAME->listOf(ESTONIAN_KERAMIX,ESTONIAN_KERAMIX_SYSTEM);else->emptyList()}
        "LV"->listOf(LATVIAN_FIBERGUM,LATVIAN_FIBERGUM_SYSTEM)
        "LT"->listOf(LITHUANIAN_FIBERGUM,LITHUANIAN_FIBERGUM_SYSTEM)
        "DK"->when(name){DANISH_KERAFIBER_NAME->listOf(DANISH_KERAFIBER,DANISH_KERAFIBER_SYSTEM);"ARDEX S 1-K PLUS"->listOf(DANISH_ARDEX_S1);"ARDEX 8+9"->listOf(DANISH_ARDEX_89);else->emptyList()}
        "DE"->when{
            name in germanS1->listOf(GERMAN_ARDEX_S1,GERMAN_TRICOM)
            name==GERMAN_S7_NAME->listOf(GERMAN_ARDEX_S7,GERMAN_TRICOM)
            name==GERMAN_MAPEI_MEMBRANE->listOf(GERMAN_MAPEI_TDS,GERMAN_MAPEI_CATALOG)
            name==GERMAN_WEBER_MEMBRANE->listOf(GERMAN_WEBER_822,GERMAN_WEBER_SYSTEM,GERMAN_WEBER_SCOPE)
            name==GERMAN_WEBER_FOIL->listOf(GERMAN_WEBER_FOIL_TDS,GERMAN_WEBER_FOIL_GUIDE,GERMAN_WEBER_FOIL_ABP)
            name in germanSchoenoxFoils->listOf(GERMAN_SCHOENOX_AB_TDS,GERMAN_SCHOENOX_IFIX_TDS,GERMAN_SCHOENOX_ABP)
            name in germanSchoenoxMembranes->listOf(GERMAN_SCHOENOX_HA,GERMAN_SCHOENOX_MATRIX)
            else->emptyList()
        }
        "SE"->if(name==SWEDISH_SCHOENOX_WSF)listOf(SWEDISH_SCHOENOX_GUIDE,SWEDISH_SCHOENOX_LIST) else if(name in swedishFoils)listOf(SWEDISH_FOIL_GUIDE) else emptyList()
        "NO"->if(name==NORWEGIAN_MAPEI_MEMBRANE)listOf(NORWEGIAN_MAPEI_TG,NORWEGIAN_MAPEI_PDF,NORWEGIAN_MAPEI_FAQ)
            else norwegianSystemForProduct(profile,name)?.let{listOf(it.source)}.orEmpty()
        "GB"->listOf(BRITISH_WPC,BRITISH_WPC_GUIDE,BRITISH_WPC_TDS)
        "FR"->listOf(FRENCH_WEBER_GUIDE,if(name==FRENCH_WEBER_FLOOR)FRENCH_WEBER_HYDRO else FRENCH_WEBER_PROTEC)
        "PL"->listOf(POLISH_WEBER_GUIDE,when(name){POLISH_WEBER_LIQUID->POLISH_WEBER_822;polishWeberMinerals.first()->POLISH_WEBER_824;else->POLISH_WEBER_D3})
        else->emptyList()
    }
    return urls.distinct().flatMap{url->profile.references.filter{it.url==url && it.kind=="manufacturer" && "waterproofing" in it.domains}}
}

/** Values may be copied only by explicit confirmation, for one unambiguous surface.
 * All other values remain manual. Never convert kg to litres or sheet thickness to dry-film thickness. */
internal data class LocalWetReferenceValues(val materialId:String,val surface:String,val product:String,
    val minimumMm:String,val consumption:String,val reference:CountryReference)

internal fun localWetReferenceValues(report:InspectionReport,entry:MaterialEntry):LocalWetReferenceValues?{
    if(entry.surface !in setOf("Seinä","Lattia") || report.materials.count{
        it.category.equals("Vedeneriste",true) && it.surface==entry.surface && it.productName.isNotBlank()
    }!=1)return null
    val profile=report.countryProfile?:return null
    val wall=entry.surface=="Seinä"
    val refs=localWetMembraneEvidence(profile,report.materials,entry)
    fun result(url:String,mm:String,consumption:String,noteKey:String?=null,requiredTitle:String?=null):LocalWetReferenceValues?{
        val ref=refs.firstOrNull{it.url==url}?:return null
        // Legacy snapshots with only a URL are not silently upgraded to newer numerical evidence.
        if(noteKey!=null && ref.notes["en"]!=countryReferenceNotes[noteKey]?.get("en"))return null
        if(requiredTitle!=null && !ref.title.contains(requiredTitle))return null
        return LocalWetReferenceValues(entry.id,entry.surface,entry.productName,mm,consumption,ref)
    }
    return when{
        profile.countryCode in setOf("EE","LV","LT") && entry.productName=="Kiilto Fibergum" ->
            result(when(profile.countryCode){"EE"->ESTONIAN_FIBERGUM;"LV"->LATVIAN_FIBERGUM;else->LITHUANIAN_FIBERGUM},
                if(wall)"0.4" else "0.5",if(wall)"0.6 l/m²" else "0.8 l/m²","eeFibergum")
        profile.countryCode=="EE" && entry.productName==ESTONIAN_KERAMIX_NAME ->
            result(ESTONIAN_KERAMIX,"0.8","1.5 kg/m²","eeKeramix")
        profile.countryCode=="DE" && entry.productName in germanS1 ->
            result(GERMAN_ARDEX_S1,"0.5","1.2 kg/m²","deArdexS1")
        profile.countryCode=="DE" && entry.productName==GERMAN_S7_NAME ->
            result(GERMAN_ARDEX_S7,"2","","deArdexS7")
        profile.countryCode=="DK" && entry.productName=="ARDEX 8+9" ->
            result(DANISH_ARDEX_89,"1","1.8 kg/m²",requiredTitle="2 layers / 1 mm / 1.8 kg/m² mixed")
        else->null
    }
}
internal fun applyLocalWetReferenceValues(report:InspectionReport,values:LocalWetReferenceValues):InspectionReport{
    val entry=report.materials.firstOrNull{it.id==values.materialId}?:return report
    if(localWetReferenceValues(report,entry)!=values)return report
    val wall=values.surface=="Seinä"
    val source=listOf(values.product,values.minimumMm+" mm",values.consumption,values.reference.url)
        .filter(String::isNotBlank).joinToString(" · ")
    val sources=(report.waterproofingSpecSource.lineSequence().filter{it.isNotBlank()}.toList()+source).distinct().joinToString("\n")
    return report.copy(
        wallRequiredMinimumThicknessMm=if(wall)values.minimumMm else report.wallRequiredMinimumThicknessMm,
        floorRequiredMinimumThicknessMm=if(!wall)values.minimumMm else report.floorRequiredMinimumThicknessMm,
        wallRequiredWaterproofingConsumptionPerM2=if(wall && values.consumption.isNotBlank())values.consumption else report.wallRequiredWaterproofingConsumptionPerM2,
        floorRequiredWaterproofingConsumptionPerM2=if(!wall && values.consumption.isNotBlank())values.consumption else report.floorRequiredWaterproofingConsumptionPerM2,
        waterproofingSpecSource=sources,
        inspectionResult="",
        signatureStrokes=if(report.settingsSnapshotCreated)report.signatureStrokes else emptyList(),
        signatureImagePath=if(report.settingsSnapshotCreated)report.signatureImagePath else ""
    )
}
