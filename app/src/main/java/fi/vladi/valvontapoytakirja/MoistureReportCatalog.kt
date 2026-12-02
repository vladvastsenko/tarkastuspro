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
internal data class MoistureLimitReference(val name:String,val rh:Int,val url:String)
internal val moistureLimitReferences=listOf(
    MoistureLimitReference("Kiilto Kerafiber · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerafiber/"),
    MoistureLimitReference("Kiilto KeraPro · concrete",90,"https://www.kiilto.fi/tuote/kiilto-kerapro/"),
    MoistureLimitReference("Kiilto KeraSafe+ · M1000 Eco / Floor Plus · concrete",85,"https://www.kiilto.fi/tuote/kiilto-kerasafe-kangas/"),
    MoistureLimitReference("weber 2-K PRO Epoxy primer · concrete / screed",100,"https://www.fi.weber/betonituotteet-ja-ratkaisut/muut-tekniset-tuotteet/weber-2-k-pro-epoxy-primer")
)
internal val moistureMaterialSources=linkedMapOf(
    "Kiilto" to "https://www.kiilto.fi/rakentaminen/dokumenttipankki/markatilat/",
    "Mapei" to "https://www.mapei.com/fi/fi/",
    "Weber" to "https://www.fi.weber/vedeneristyksen-ratkaisut-ja-tuotteet/vedeneristys-ja-laatoitusratkaisut/webersafe-vedeneristysjarjestelma",
    "Ardex" to "https://ardex.fi/tyoohjeet/markatilat/",
    "Schönox" to "https://www.schonox.com/fi/"
)
