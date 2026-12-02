package fi.vladi.valvontapoytakirja

internal data class MoistureDevice(val name:String,val url:String,val methods:List<String>)
internal val moistureDevices=listOf(
    MoistureDevice("Vaisala SHM40 / HMP40S","https://www.vaisala.com/fi/products/instruments-sensors-and-other-measurement-devices/instruments-industrial-measurements/shm40",listOf("borehole")),
    MoistureDevice("Gann Hydromette BL Compact B 2","https://www.gann.de/en/products/handhelds/electronic-moisture-meters/blue-product-series/bl-compact-b-2",listOf("surface")),
    MoistureDevice("Gann Hydromette BL Compact","https://www.gann.de/en/products/handhelds/electronic-moisture-meters/blue-product-series/bl-compact",listOf("pin")),
    MoistureDevice("Tramex CME5","https://tramexmeters.com/cme5-concrete-moisture-encounter",listOf("surface")),
    MoistureDevice("Testo 606-2","https://www.testo.com/en-FI/testo-606-2/p/0560-6062",listOf("pin")),
    MoistureDevice("Protimeter SurveyMaster","https://www.protimeter.com/surveymaster-2024-model",listOf("surface","pin")),
    MoistureDevice("Trotec BM31","https://fi.trotec.com/shop/kosteusilmaisin-bm31.html",listOf("surface"))
)
// Reference only: never set a measurement limit from a product name without explicit confirmation.
// Product pages checked 2026-12-02; substrate is concrete, not air RH or a surface index.
internal data class MoistureLimitReference(val name:String,val rh:Int,val url:String,val operator:String="strict",val conditions:String="",val historical:Boolean=false)
internal val moistureLimitReferences=listOf(
    MoistureLimitReference("Kiilto Kerafiber · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerafiber/"),
    MoistureLimitReference("Kiilto KeraPro · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerapro/"),
    MoistureLimitReference("Kiilto KeraSafe+ · M1000 Eco / Floor Plus · concrete",85,"https://www.kiilto.fi/tuote/kiilto-kerasafe-kangas/"),
    MoistureLimitReference("weber 2-K PRO Epoxy primer · betoni / tasoite",100,"https://www.fi.weber/betonituotteet-ja-ratkaisut/muut-tekniset-tuotteet/weber-2-k-pro-epoxy-primer",conditions="Ei pohjaveden painetta eikä seisovaa vettä."),
    MoistureLimitReference("ARDEX P 40 MS · ei lattialämmitystä",95,"https://ardex.fi/wp-content/uploads/2019/12/ARDEX-P-40-MS-1-komponenttinen-MS-hoyrynsulku.pdf",conditions="Sisätilat; jäännöskosteus; ei jatkuvaa kosteusrasitusta."),
    MoistureLimitReference("ARDEX P 40 MS · lattialämmitys",85,"https://ardex.fi/wp-content/uploads/2019/12/ARDEX-P-40-MS-1-komponenttinen-MS-hoyrynsulku.pdf",conditions="Sisätilat; jäännöskosteus; ei jatkuvaa kosteusrasitusta."),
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

/** A reference is deliberately selected by a specialist after checking the linked instructions. */
internal fun moistureApplyReference(d:CustomDocument,id:String,ref:MoistureLimitReference):CustomDocument {
    require(!ref.historical && moistureValue(d,id,"unit")=="rh")
    val source=listOf(ref.name,ref.conditions,ref.url,"2026-12-02").filter(String::isNotBlank).joinToString("\n")
    return d.copy(values=d.values+mapOf(moistureId(id,"limit") to ref.rh.toString(),moistureId(id,"scope") to ref.operator,moistureId(id,"source") to source)-moistureId(id,"reviewed")-moistureId(id,"assessmentDepth"))
}
