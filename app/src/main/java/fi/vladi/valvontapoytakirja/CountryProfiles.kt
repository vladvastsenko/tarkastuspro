package fi.vladi.valvontapoytakirja

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class CountryReference(val title:String,val url:String,val domains:List<String>,val kind:String="regulation")
@Serializable
data class CountryProfileSnapshot(
    val countryCode:String,
    val version:String,
    val references:List<CountryReference> = emptyList()
)

internal const val COUNTRY_PROFILE_VERSION="2026-12-02.1"
internal const val MANUAL_COUNTRY="ZZ"
internal val europeanCountries="AL AD AM AT AZ BY BE BA BG HR CY CZ DK EE FI FR GE DE GR HU IS IE IT XK LV LI LT LU MT MD MC ME NL MK NO PL PT RO RU SM RS SK SI ES SE CH TR UA GB VA".split(" ")
private fun reference(title:String,url:String,vararg domains:String,kind:String="regulation")=CountryReference(title,url,domains.toList(),kind)
private val moistureAndWet=arrayOf("waterproofing","moisture")
private val referenceCatalog=mapOf(
    "FI" to listOf(
        reference("YM 782/2017 · Rakennusten kosteustekninen toimivuus","https://www.finlex.fi/fi/lainsaadanto/2017/782",*moistureAndWet),
        reference("YM 848/2017 · Rakennusten paloturvallisuus","https://www.finlex.fi/fi/lainsaadanto/2017/848","fire"),
        reference("Eurofins · Hyvä kosteudenmittausraportti","https://rakentamisensertifikaatti.fi/uutiset/hyvakosteudenmittausraportti","moisture",kind="guidance")),
    "EE" to listOf(
        reference("Ehitusseadustik · § 11","https://www.riigiteataja.ee/akt/102102025014","waterproofing","fire","moisture"),
        reference("Ehitisele esitatavad tuleohutusnõuded · määrus nr 17","https://www.riigiteataja.ee/akt/123022021013","fire")),
    "SE" to listOf(
        reference("Boverket · BFS 2024:8","https://www.boverket.se/en/start/laws-and-regulations/national-regulations/building-regulations/",*moistureAndWet),
        reference("Boverket · BFS 2024:7","https://www.boverket.se/en/start/laws-and-regulations/national-regulations/building-regulations/","fire")),
    "NO" to listOf(
        reference("TEK17 § 13-15 · Våtrom","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/13/vi/13-15","waterproofing"),
        reference("TEK17 § 13-14 · Byggfukt","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/13/vi/13-14","moisture"),
        reference("TEK17 § 11-10 · Tekniske installasjoner","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/11/iii/11-10","fire")),
    "DK" to listOf(
        reference("BR18 § 339 · Vådrum","https://www.bygningsreglementet.dk/Tekniske-bestemmelser/14/Krav/339","waterproofing"),
        reference("BR18 · Fugt og vådrum","https://www.bygningsreglementet.dk/Tekniske-bestemmelser/14/Krav/?Layout=ShowAll","moisture"))
)
internal fun countrySnapshot(code:String,domain:String):CountryProfileSnapshot? {
    if(code.isBlank())return null
    require(code==MANUAL_COUNTRY || code in europeanCountries)
    require(domain in listOf("waterproofing","fire","moisture"))
    return CountryProfileSnapshot(code,COUNTRY_PROFILE_VERSION,referenceCatalog[code].orEmpty().filter{domain in it.domains})
}
internal fun countryName(code:String,language:String):String =
    if(code.isBlank() || code==MANUAL_COUNTRY) countryWords(language)[1]
    else Locale("",code).getDisplayCountry(Locale.forLanguageTag(language)).ifBlank{code}
internal fun countrySummary(snapshot:CountryProfileSnapshot,language:String):List<String>{
    val words=countryWords(language)
    return listOf(countryName(snapshot.countryCode,language)+" ("+snapshot.countryCode+")",words[2]+": "+snapshot.version,words[3])+
        snapshot.references.flatMap{listOf(it.title,it.url)}+
        (if(snapshot.references.isEmpty())listOf(words[4])else emptyList())
}
// No universal legal pass/fail, no country-derived numerical limits. Existing unassigned records retain their original behaviour.
internal fun permitsFinnishProductCatalog(snapshot:CountryProfileSnapshot?):Boolean =
    snapshot==null || snapshot.countryCode=="FI"

internal fun newCountrySnapshot(code:String,domain:String)=countrySnapshot(code.ifBlank{MANUAL_COUNTRY},domain)!!
internal fun changeValvontaCountry(report:fi.vladi.valvontapoytakirja.model.InspectionReport,profile:CountryProfileSnapshot):fi.vladi.valvontapoytakirja.model.InspectionReport {
    if(report.countryProfile==profile)return report
    return report.copy(countryProfile=profile,inspectionResult="",signatureStrokes=emptyList(),signatureImagePath="",
        waterproofingSpecProductKey="",waterproofingSpecSource="",
        wallRequiredWaterproofingConsumptionPerM2="",floorRequiredWaterproofingConsumptionPerM2="",
        wallRequiredMinimumThicknessMm="",floorRequiredMinimumThicknessMm="")
}
internal fun changeFireCountry(report:CustomDocument,profile:CountryProfileSnapshot):CustomDocument =
    if(report.countryProfile==profile)report else reviseFireDocument(report,report.copy(countryProfile=profile))
internal fun changeMoistureCountry(report:CustomDocument,profile:CountryProfileSnapshot):CustomDocument =
    if(report.countryProfile==profile)report else moistureRevise(report,report.copy(countryProfile=profile))
