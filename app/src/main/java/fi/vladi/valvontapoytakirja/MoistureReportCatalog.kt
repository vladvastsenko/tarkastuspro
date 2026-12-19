package fi.vladi.valvontapoytakirja

internal data class MoistureDevice(val name:String,val url:String,val methods:List<String>)
internal val moistureDevices=listOf(
    MoistureDevice("Testo 605-H1 (RBK)","https://www.rbk.nu/UserFiles/Fuktmatningsmanualen/Ver-71/Flik_10_ver_7_0.pdf",listOf("rbkConcrete")),
    MoistureDevice("Vaisala HMP40S (RBK)","https://www.rbk.nu/UserFiles/Fuktmatningsmanualen/Ver-71/Flik_11_ver_7_0.pdf",listOf("rbkConcrete")),
    MoistureDevice("Vaisala SHM40 / HMP40S","https://www.vaisala.com/fi/products/instruments-sensors-and-other-measurement-devices/instruments-industrial-measurements/shm40",listOf("borehole")),
    MoistureDevice("Gann Hydromette BL Compact B 2","https://www.gann.de/en/products/handhelds/electronic-moisture-meters/blue-product-series/bl-compact-b-2",listOf("surface")),
    MoistureDevice("Gann Hydromette BL Compact","https://www.gann.de/en/products/handhelds/electronic-moisture-meters/blue-product-series/bl-compact",listOf("pin")),
    MoistureDevice("Tramex CME5","https://tramexmeters.com/cme5-concrete-moisture-encounter",listOf("surface")),
    MoistureDevice("Testo 606-2","https://www.testo.com/en-FI/testo-606-2/p/0560-6062",listOf("pin")),
    MoistureDevice("Protimeter SurveyMaster","https://www.protimeter.com/surveymaster-2024-model",listOf("surface","pin")),
    MoistureDevice("Tramex CMEX5","https://tramexmeters.com/moisture-meters/cmex5-concrete-moisture-encounter",listOf("surface")),
    MoistureDevice("Tramex CMEX5 + Hygro-i2","https://tramexmeters.com/sensors/Hygro-i2-Relative-Humidity-Probes/starter-pack-astm-f2170",listOf("borehole")),
    MoistureDevice("Testo 606-1","https://www.testo.com/en-FI/testo-606-1/p/0560-6060",listOf("pin")),
    MoistureDevice("Gann Hydromette BL Compact B 3","https://www.gann.de/en/products/handhelds/electronic-moisture-meters/blue-product-series/bl-compact-b-3",listOf("surface")),
    MoistureDevice("Gann Hydromat CM-B Standard","https://www.gann.de/en/products/handhelds/cm-moisture-analyzers/cm-b-standard",listOf("carbide")),
    MoistureDevice("Gann Hydromat CM-P Pro","https://www.gann.de/en/products/handhelds/cm-moisture-analyzers/cm-p-pro",listOf("carbide")),
    MoistureDevice("Gann Hydromat CM-B Pro","https://www.gann.de/en/products/handhelds/cm-moisture-analyzers/cm-b-pro",listOf("carbide")),
    MoistureDevice("Tramex MRH III + Hygrohood","https://tramexmeters.com/perch/resources/downloads/user-guides/mrh3-online-user-guide.pdf",listOf("hood")),
    MoistureDevice("Trotec BM31","https://fi.trotec.com/shop/kosteusilmaisin-bm31.html",listOf("surface"))
)
// Reference only: never set a measurement limit from a product name without explicit confirmation.
// Product pages checked 2026-12-02; substrate is concrete, not air RH or a surface index.
internal data class MoistureLimitReference(val name:String,val rh:Int,val url:String,val operator:String="strict",val conditions:String="",val historical:Boolean=false)
internal val moistureLimitReferences=listOf(
    MoistureLimitReference("Kiilto Kerafiber · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerafiber/"),
    MoistureLimitReference("Kiilto KeraPro · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerapro/"),
    MoistureLimitReference("Kiilto KeraSafe+ · M1000 Eco / Floor Plus · concrete",85,"https://www.kiilto.fi/tuote/kiilto-kerasafe-kangas/",conditions="Betoni / tasoite; M1000 Eco / Floor Plus; +15–25 °C."),
    MoistureLimitReference("Kiilto KeraSafe+ · muut ohjeen mukaiset kiinnitysaineet",90,"https://www.kiilto.fi/tuote/kiilto-kerasafe-kangas/",conditions="Betoni / tasoite; valmistajan hyväksymä muu kiinnitysaine; +15–25 °C."),
    MoistureLimitReference("Kiilto Pro KeraSafe Project · M1000 Eco / Floor Plus",85,"https://www.kiilto.fi/tuote/kiilto-pro-kerasafe-project/",conditions="Betoni / tasoite; +15–25 °C."),
    MoistureLimitReference("Kiilto Pro KeraSafe Project · muut ohjeen mukaiset kiinnitysaineet",90,"https://www.kiilto.fi/tuote/kiilto-pro-kerasafe-project/",conditions="Betoni / tasoite; +15–25 °C."),
    MoistureLimitReference("weber 2-K PRO Epoxy primer · betoni / tasoite",100,"https://www.fi.weber/betonituotteet-ja-ratkaisut/muut-tekniset-tuotteet/weber-2-k-pro-epoxy-primer",conditions="Tuotekortti 04.02.2026: imukykyinen, ei kylläinen alusta; ei irtovettä tai pohjaveden painetta; kuivuminen varmistettava; puristuslujuus vähintään 25 N/mm² ja vetolujuus yli 1,5 N/mm²; alusta vähintään +10 °C ja 3 °C yli kastepisteen; kostea alusta käsitellään kahdesti."),
    MoistureLimitReference("ARDEX P 40 MS · ei lattialämmitystä",95,"https://ardex.fi/wp-content/uploads/2019/12/ARDEX-P-40-MS-1-komponenttinen-MS-hoyrynsulku.pdf",conditions="Sisätilat; jäännöskosteus; ei jatkuvaa kosteusrasitusta."),
    MoistureLimitReference("ARDEX P 40 MS · lattialämmitys",85,"https://ardex.fi/wp-content/uploads/2019/12/ARDEX-P-40-MS-1-komponenttinen-MS-hoyrynsulku.pdf",conditions="Sisätilat; jäännöskosteus; ei jatkuvaa kosteusrasitusta."),
    MoistureLimitReference("SCHÖNOX HA / Casco AquaStop · uusi betonivalu",90,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; tarkista järjestelmä ja nykyinen ohje."),
    MoistureLimitReference("SCHÖNOX HA / Casco AquaStop · kosteusvauriokohde",85,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; vanha betonivalu, kosteusvaurio; tarkista saneeraussuunnitelma ja nykyinen ohje."),
    MoistureLimitReference("SCHÖNOX 2K-DS Rapid · uusi betonivalu",95,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; tarkista järjestelmä ja nykyinen ohje."),
    MoistureLimitReference("SCHÖNOX 2K-DS Rapid · kosteusvauriokohde",90,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; vanha betonivalu, kosteusvaurio; tarkista saneeraussuunnitelma ja nykyinen ohje."),
    MoistureLimitReference("SCHÖNOX iFIX + WetStop · uusi betonivalu",85,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; tarkista järjestelmä ja nykyinen ohje."),
    MoistureLimitReference("SCHÖNOX iFIX + WetStop · kosteusvauriokohde",80,"https://www.schonox.com/media/schonox-vedeneriste-092022-web.pdf",operator="inclusive",conditions="09/2022, s. 21; arviointisyvyys A; vanha betonivalu, kosteusvaurio; tarkista saneeraussuunnitelma ja nykyinen ohje."),
    MoistureLimitReference("Tarkett iQ / Schönox M1 · A",85,"https://www.schonox.com/media/tarkettiq_schonox_m1_lattiapaalystejarjestelma_tyoohje.pdf",operator="inclusive",conditions="23.03.2015; arvostelusyvyys A; tarkista nykyiset vaatimukset; myös pintasyvyys 1–3 cm.",historical=true),
    MoistureLimitReference("Tarkett iQ / Schönox M1 · 1–3 cm",75,"https://www.schonox.com/media/tarkettiq_schonox_m1_lattiapaalystejarjestelma_tyoohje.pdf",operator="inclusive",conditions="23.03.2015; pintasyvyys; tarkista nykyiset vaatimukset; myös arvostelusyvyys A.",historical=true)
)
internal val moistureMaterialSources=linkedMapOf(
    "Kiilto" to "https://www.kiilto.fi/rakentaminen/dokumenttipankki/markatilat/",
    "Mapei · Mapecem Pronto 600" to "https://cdnmedia.mapei.com/docs/librariesprovider41/products-documents/1_02665_mapecem-pronto-600_fi-fi_c467d560cc414f9796c044838249582d.pdf?sfvrsn=295e871d_0",
    "Weber" to "https://www.fi.weber/vedeneristyksen-ratkaisut-ja-tuotteet/vedeneristys-ja-laatoitusratkaisut/webersafe-vedeneristysjarjestelma",
    "Ardex" to "https://ardex.fi/tyoohjeet/markatilat/",
    "Schönox" to "https://www.schonox.com/fi/"
)

// Swedish manufacturer sources are separate from Finnish defaults; use stricter explicit product-page inequality.
// Not applicable to RBK final values (already include uncertainty), surface indices, hood RH, wood or CM.
internal val swedishMoistureReferences=listOf(
    MoistureLimitReference("Kiilto KeraSafe+ · M1000 ECO · betong",85,"https://www.kiilto.se/produkt/kiilto-kerasafe-vatrumsfolie/",conditions="Betong; Kiilto M1000 ECO; sugande, oprimat underlag. Kontrollera monteringsanvisning 2026-05, s. 13–14."),
    MoistureLimitReference("Kiilto KeraSafe+ · Foil Attach / Speed A+X / K2 · betong",90,"https://www.kiilto.se/produkt/kiilto-kerasafe-vatrumsfolie/",conditions="Betong; valt folielim enligt systemanvisning 2026-05, s. 13–15; primning; K2 endast sugande underlag."),
    MoistureLimitReference("Kiilto Pro KeraSafe Project · M1000 ECO · betong",85,"https://www.kiilto.se/produkt/kiilto-pro-kerasafe-project/",conditions="Betong; Kiilto M1000 ECO; sugande, oprimat underlag. Kontrollera monteringsanvisning 2026-05, s. 13–14."),
    MoistureLimitReference("Kiilto Pro KeraSafe Project · Foil Attach / Speed A+X / K2 · betong",90,"https://www.kiilto.se/produkt/kiilto-pro-kerasafe-project/",conditions="Betong; valt folielim enligt systemanvisning 2026-05, s. 13–15; primning; K2 endast sugande underlag.")
)
internal val estonianMoistureReferences=listOf(
    MoistureLimitReference("Kiilto Fibergum · betoon",90,ESTONIAN_FIBERGUM,conditions="Betoon; +15…25 °C; kontrollida aluspinna sobivust ja tootejuhist.")
)
private val balticDanishMoistureReferences=mapOf(
    "LV" to MoistureLimitReference("Kiilto Fibergum · betons",90,LATVIAN_FIBERGUM,conditions="Betons; +15–25 °C; pārbaudīt pamatni un produkta norādījumus."),
    "LT" to MoistureLimitReference("Kiilto Fibergum · betonas",90,LITHUANIAN_FIBERGUM,conditions="Betonas; +15–25 °C; tikrinti pagrindą ir produkto instrukcijas."),
    "DK" to MoistureLimitReference("Kiilto Kerafiber · beton",90,DANISH_KERAFIBER,conditions="Betonunderlag; kontrollér produktanvisning og aktuel systemgodkendelse.")
)
internal fun moistureReferencesFor(profile:CountryProfileSnapshot?):List<MoistureLimitReference> = when {
    profile?.countryCode=="EE" && profile.references.any{it.url==ESTONIAN_FIBERGUM}->estonianMoistureReferences
    permitsFinnishProductCatalog(profile)->moistureLimitReferences
    profile?.countryCode=="SE" && profile.references.any{it.url==SWEDISH_FOIL_GUIDE}->swedishMoistureReferences
    else->balticDanishMoistureReferences[profile?.countryCode]?.takeIf{ref->
        profile?.references?.any{it.url==ref.url && "moisture" in it.domains && it.kind=="manufacturer"}==true
    }?.let(::listOf).orEmpty()
}
internal fun moistureReferenceAvailable(d:CustomDocument,id:String,ref:MoistureLimitReference):Boolean =
    ref in moistureReferencesFor(d.countryProfile) && !ref.historical && moistureValue(d,id,"unit")=="rh" &&
        moistureValue(d,id,"method") in listOf("borehole","sample","monitor")
internal fun moistureCatalogSource(ref: MoistureLimitReference): String =
    listOf(ref.name, ref.conditions, ref.url,
        SWEDISH_FOIL_GUIDE.takeIf { ref in swedishMoistureReferences }.orEmpty(), "2026-12-03")
        .filter(String::isNotBlank).distinct().joinToString("\n")

/** A reference is deliberately selected by a specialist after checking the linked instructions. */
internal fun moistureApplyReference(d:CustomDocument,id:String,ref:MoistureLimitReference):CustomDocument {
    require(moistureReferenceAvailable(d,id,ref))
    val source = moistureCatalogSource(ref)
    val values = d.values + mapOf(
        moistureId(id, "limit") to ref.rh.toString(),
        moistureId(id, "scope") to ref.operator,
        moistureId(id, "source") to source,
        moistureId(id, "sourceReferenceUrl") to ref.url
    )
    return d.copy(values = values - moistureId(id, "reviewed") - moistureId(id, "assessmentDepth"))
}

/** Use the report's saved profile so later catalogue revisions cannot change its evidence. */
internal fun moistureSourceText(d: CustomDocument, id: String, language: String): String {
    val source = moistureValue(d, id, "source")
    val url = moistureValue(d, id, "sourceReferenceUrl")
    if (source.isBlank() || url.isBlank()) return source
    val note = d.countryProfile?.references?.firstOrNull { it.url == url && "moisture" in it.domains }
        ?.notes?.get(language.substringBefore('-')).orEmpty()
    val localized = localizedMoistureCatalogSource(d, id, language, source)
    return if (note.isBlank()) localized else "$localized\n$note"
}

/** Catalog entries constrain known modes only; unlisted instruments remain manual. */
internal fun moistureDeviceUnits(method:String,name:String):List<String>{
    val device=moistureDevices.firstOrNull{it.name.equals(name.trim(),true)}?:return moistureUnits(method)
    if(method !in device.methods)return emptyList()
    return when(device.name){
        "Tramex CME5","Tramex CMEX5"->listOf("index","deviceMass")
        "Protimeter SurveyMaster"->if(method=="surface")listOf("index")else listOf("wme","mass")
        "Testo 606-1","Testo 606-2","Gann Hydromette BL Compact"->listOf("mass")
        else->if(method=="surface")listOf("index")else moistureUnits(method)
    }
}

/** Product-specific protocol suggestions, not a conversion table or an automatic readiness verdict. */
internal fun localCmProtocols(profile:CountryProfileSnapshot?,method:String,unit:String):List<CountryReference> =
    if(profile?.countryCode=="DE" && method=="carbide" && unit=="cmPct")
        profile.references.filter{it.kind=="manufacturer" && "moisture" in it.domains && it.title.startsWith("ARDEX DE · CM protocol")}
    else emptyList()

/** Selecting a different manufacturer protocol invalidates previous readiness criteria, not measured evidence. */
internal fun applyLocalCmProtocol(d:CustomDocument,id:String,ref:CountryReference):CustomDocument {
    require(ref in localCmProtocols(d.countryProfile,moistureValue(d,id,"method"),moistureValue(d,id,"unit")))
    val protocol=listOf(ref.title,ref.url).joinToString("\n")
    if(moistureValue(d,id,"protocol")==protocol)return d
    val revised=moistureUpdate(d,id,"protocol",protocol)
    return revised.copy(values=revised.values-listOf("limit","source","sourceReferenceUrl","scope","reference","reviewed","assessmentDepth").map{moistureId(id,it)}.toSet())
}
