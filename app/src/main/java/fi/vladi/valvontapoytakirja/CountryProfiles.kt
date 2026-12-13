package fi.vladi.valvontapoytakirja

import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class CountryReference(val title:String,val url:String,val domains:List<String>,val kind:String="regulation",val notes:Map<String,String> = emptyMap())
@Serializable
data class CountryProfileSnapshot(
    val countryCode:String,
    val version:String,
    val references:List<CountryReference> = emptyList()
)

internal const val COUNTRY_PROFILE_VERSION="2026-12-03.9"
internal const val MANUAL_COUNTRY="ZZ"
internal val europeanCountries="AL AD AM AT AZ BY BE BA BG HR CY CZ DK EE FI FR GE DE GR HU IS IE IT XK LV LI LT LU MT MD MC ME NL MK NO PL PT RO RU SM RS SK SI ES SE CH TR UA GB VA".split(" ")
private fun reference(title:String,url:String,vararg domains:String,kind:String="regulation",note:String="")=CountryReference(title,url,domains.toList(),kind,countryReferenceNotes[note].orEmpty()+pendingCountryReferenceNotes[note].orEmpty())
private val moistureAndWet=arrayOf("waterproofing","moisture")
private val referenceCatalog=mapOf(
    "FI" to listOf(
        reference("YM 782/2017 · Rakennusten kosteustekninen toimivuus","https://www.finlex.fi/fi/lainsaadanto/2017/782","waterproofing",note="fiWet"),
        reference("YM 782/2017 · Rakennusten kosteustekninen toimivuus","https://www.finlex.fi/fi/lainsaadanto/2017/782","moisture"),
        reference("YM 848/2017 · Rakennusten paloturvallisuus","https://www.finlex.fi/fi/lainsaadanto/2017/848","fire",note="fiFire"),
        reference("Eurofins · Hyvä kosteudenmittausraportti","https://rakentamisensertifikaatti.fi/uutiset/hyvakosteudenmittausraportti","moisture",kind="guidance")),
    "EE" to listOf(
        reference("Kiilto EE · Pro Keramix A + X",ESTONIAN_KERAMIX,"waterproofing",kind="manufacturer",note="eeKeramix"),
        reference("Kiilto EE · Keramix · siseruumid",ESTONIAN_KERAMIX_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("Kiilto EE · Fibergum · concrete <90% RH; wall 0.4 mm, floor 0.5 mm; no continuous immersion",ESTONIAN_FIBERGUM,"waterproofing","moisture",kind="manufacturer",note="eeFibergum"),
        reference("Kiilto EE · Fibergum system components",ESTONIAN_FIBERGUM_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("Ehitusseadustik · § 11","https://www.riigiteataja.ee/akt/102102025014","waterproofing","fire","moisture"),
        reference("Ehitisele esitatavad tuleohutusnõuded · määrus nr 17","https://www.riigiteataja.ee/akt/123022021013","fire")),
    "SE" to listOf(
        reference("SCHÖNOX SE · Folie 1/2 · April 2026 · catalog offers Folie 1 (WSF + iFIX PLUS); Folie 2 remains manual",SWEDISH_SCHOENOX_GUIDE,"waterproofing",kind="manufacturer"),
        reference("SCHÖNOX SE · current installation guide index",SWEDISH_SCHOENOX_LIST,"waterproofing",kind="manufacturer"),
        reference("Boverket · BFS 2024:8","https://www.boverket.se/en/start/laws-and-regulations/national-regulations/building-regulations/",*moistureAndWet),
        reference("Kiilto SE · KeraSafe+ / Pro KeraSafe Project · May 2026 · system components and restrictions",SWEDISH_FOIL_GUIDE,"waterproofing","moisture",kind="manufacturer"),
        reference("Sewatek SE · D2 · installation 2026-01-23 · ETA-12/0045 · verify exact drawing",SWEDISH_D2_GUIDE,"fire",kind="manufacturer"),
        reference("Sewatek SE · D2-40 / 60 / 75 / 90 · product dimensions · ETA-12/0045 · EI depends on assembly",SWEDISH_D2_PRODUCT_PAGE,"fire",kind="manufacturer"),
        reference("Kiilto SE · KeraSafe+ · local membrane instructions","https://www.kiilto.se/produkt/kiilto-kerasafe-vatrumsfolie/","waterproofing",kind="manufacturer"),
        reference("Kiilto SE · Pro KeraSafe Project · local membrane instructions","https://www.kiilto.se/produkt/kiilto-pro-kerasafe-project/","waterproofing",kind="manufacturer"),
        reference("Boverket · BFS 2024:7","https://www.boverket.se/en/start/laws-and-regulations/national-regulations/building-regulations/","fire"),
        reference("Sewatek SE · Projekteringsanvisningar · check product-specific system evidence","https://sewatek.se/projekteringsanvisningar/","fire",kind="manufacturer"),
        reference("Kiilto SE · KeraSafe+ · concrete substrate RH","https://www.kiilto.se/produkt/kiilto-kerasafe-vatrumsfolie/","moisture",kind="manufacturer"),
        reference("Kiilto SE · Pro KeraSafe Project · concrete substrate RH","https://www.kiilto.se/produkt/kiilto-pro-kerasafe-project/","moisture",kind="manufacturer"),
        reference("RBK · Fuktmätningsmanual · Betong & Golvavjämning · version 7 / 7:2","https://www.rbk.nu/ladda-ned/fuktmatningsmanual__36","moisture",kind="guidance"),
        reference("RBK · Flik 28 · 7:2 · 2026-09-01 · correction, uncertainty and final value","https://www.rbk.nu/UserFiles/Fuktmatningsmanualen/Ver-72/Flik_28_ver_72.pdf","moisture",kind="guidance")),
    "NO" to listOf(
        reference("SINTEF TG 2066 · webertec 822 · historical system; verify status and project documents","https://www.sintefcertification.no/product/download/3418","waterproofing",kind="manufacturer"),
        reference("Weber NO · 822 · discontinued product archive; not a new selection","https://www.weber-norge.no/utgatte-produkter/webertec-822-smoremembran","waterproofing",kind="manufacturer"),
        reference("Mapei NO · Mapegum WPS · installation manual 05/2024","https://cdnmedia.mapei.com/docs/librariesprovider60/line-technical-documentation-documents/mapegum-wps-membrane-installation-instructions-0524-en.pdf?sfvrsn=ef2cc271_10","waterproofing",kind="manufacturer"),
        reference("SINTEF TG 20671 · Kiilto KeraPro · technical approval",NORWEGIAN_KIILTO_PDF,"waterproofing",kind="manufacturer"),
        reference("SINTEF TG 20958 · Schönox HA PRO · technical approval",NORWEGIAN_SCHOENOX_PDF,"waterproofing",kind="manufacturer"),
        reference("SINTEF TG 2101 · ARDEX · technical approval",NORWEGIAN_ARDEX_PDF,"waterproofing",kind="manufacturer"),
        reference("SINTEF TG 2402 · Mapegum WPS membransystem",NORWEGIAN_MAPEI_TG,"waterproofing",kind="manufacturer"),
        reference("SINTEF TG 2402 · teknisk dokument",NORWEGIAN_MAPEI_PDF,"waterproofing",kind="manufacturer"),
        reference("Mapei NO · Ofte stilte spørsmål",NORWEGIAN_MAPEI_FAQ,"waterproofing",kind="manufacturer"),
        reference("SINTEF TG 2101 · ARDEX 7+8, 8+9, 8+9 LW","https://www.sintefcertification.no/Product/Index/97","waterproofing",kind="manufacturer"),
        reference("SINTEF TG 20339 · ARDEX S1-K Plus","https://www.sintefcertification.no/Product/Index/2781","waterproofing",kind="manufacturer"),
        reference("SINTEF TG 20671 · Kiilto KeraPro","https://www.sintefcertification.no/Product/Index/9916","waterproofing",kind="manufacturer"),
        reference("SINTEF TG 20958 · Schönox HA PRO","https://www.sintefcertification.no/Product/Index/12070","waterproofing",kind="manufacturer"),
        reference("TEK17 § 13-15 · Våtrom","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/13/vi/13-15","waterproofing",note="noWet"),
        reference("TEK17 § 13-14 · Byggfukt","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/13/vi/13-14","moisture"),
        reference("TEK17 § 11-10 · Tekniske installasjoner","https://www.dibk.no/regelverk/byggteknisk-forskrift-tek17/11/iii/11-10","fire")),
    "DK" to listOf(
        reference("ARDEX DK · S 1-K PLUS · TDS 07/2026 · organic 1.0 mm / inorganic 0.5 mm · residential walls/floors",DANISH_ARDEX_S1,"waterproofing",kind="manufacturer"),
        reference("ARDEX DK · 8+9 · TDS 07/2026 · 2 layers / 1 mm / 1.8 kg/m² mixed · verify MK approval",DANISH_ARDEX_89,"waterproofing",kind="manufacturer"),
        reference("ARDEX DK · STA · drain detail",DANISH_ARDEX_STA,"waterproofing",kind="manufacturer"),
        reference("ARDEX DK · SK 12 TRICOM · system tape",DANISH_ARDEX_SK12,"waterproofing",kind="manufacturer"),
        reference("Kiilto DK · Kerafiber · MK/TGA versus ETAG thickness",DANISH_KERAFIBER,"waterproofing","moisture",kind="manufacturer",note="dkKerafiber"),
        reference("Kiilto DK · Kerafiber vådrumssystem",DANISH_KERAFIBER_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("BR18 § 339 · Vådrum","https://www.bygningsreglementet.dk/Tekniske-bestemmelser/14/Krav/339","waterproofing",note="dkWet"),
        reference("BR18 · Fugt og vådrum","https://www.bygningsreglementet.dk/Tekniske-bestemmelser/14/Krav/?Layout=ShowAll","moisture"),
        reference("BR18 § 114 · Brandadskillende bygningsdele","https://www.bygningsreglementet.dk/Tekniske-bestemmelser/05/Krav/110_119","fire",note="dkFire")),
    "DE" to listOf(
        reference("Weber DE · weber.tec 825 · TDB 2025-05-05",GERMAN_WEBER_FOIL_TDS,"waterproofing",kind="manufacturer",note="deWeberFoil"),
        reference("Weber DE · 824/825/828 · application guide",GERMAN_WEBER_FOIL_GUIDE,"waterproofing",kind="manufacturer"),
        reference("Weber DE · abP P-83631801.201 · 2024-03-22 / 2029-03-21",GERMAN_WEBER_FOIL_ABP,"waterproofing",kind="manufacturer"),
        reference("MAPEI DE · Mapegum WPS · TDB · W2-I wall only",GERMAN_MAPEI_TDS,"waterproofing",kind="manufacturer",note="deDispersionWall"),
        reference("MAPEI DE · Gesamtkatalog 2025 · pp. 57, 62 · named system products; verify current project evidence",GERMAN_MAPEI_CATALOG,"waterproofing",kind="manufacturer"),
        reference("MAPEI DE · official product documentation library","https://www.mapei.com/de/de-de/tools-und-downloads/dokumentation/produktbibliothek","waterproofing",kind="manufacturer"),
        reference("MAPEI DE · Shower System Decor · decorative wall covering system; not tile system approval","https://www.mapei.com/de/de-de/produkte-und-loesungen/produkthighlights/shower-system-decor","waterproofing",kind="manufacturer"),
        reference("Weber DE · weber.tec 822 · TDB 2026-07-15 · W2-I wall only; 0.5 mm; approx. 1.2 kg/m²",GERMAN_WEBER_822,"waterproofing",kind="manufacturer",note="deDispersionWall"),
        reference("Weber DE · residential wet-room installation system",GERMAN_WEBER_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("Weber DE · application restrictions · no flush-floor shower",GERMAN_WEBER_SCOPE,"waterproofing",kind="manufacturer"),
        reference("SCHÖNOX DE · AB 10 / AB 30 · TDB 2020-05-25",GERMAN_SCHOENOX_AB_TDS,"waterproofing",kind="manufacturer",note="deSchoenoxFoil"),
        reference("SCHÖNOX DE · iFIX · TDB 2022-04-26",GERMAN_SCHOENOX_IFIX_TDS,"waterproofing",kind="manufacturer"),
        reference("SCHÖNOX DE · abP P-5121/802/11-MPA BS · 2026-09-08 / 2031-09-07",GERMAN_SCHOENOX_ABP,"waterproofing",kind="manufacturer"),
        reference("SCHÖNOX DE · HA PRO / HA PRO II · TDB 2023-04-21 · W2-I wall only",GERMAN_SCHOENOX_HA,"waterproofing",kind="manufacturer",note="deDispersionWall"),
        reference("SCHÖNOX DE · tested adhesive matrix · 11/2020 · verify current approval",GERMAN_SCHOENOX_MATRIX,"waterproofing",kind="manufacturer"),
        reference("Musterbauordnung · Länderrecht prüfen","https://www.bauministerkonferenz.de/suchen.aspx?id=1623&o=1623&s=musterbauordnung","waterproofing","moisture",kind="model"),
        reference("MLAR · Landesfassung prüfen","https://www.bauministerkonferenz.de/suchen.aspx?id=1623&o=1623&s=MLAR","fire",kind="model"),
        reference("DIBt · Rohr-, Kabel- und Kombiabschottungen · product / construction approvals","https://www.dibt.de/de/bauprodukte/informationsportal-bauprodukte-und-bauarten/produktgruppen/bauprodukte-detail/bauprodukt/rohrabschottungen-kabelabschottungen-kombiabschottungen/","fire",kind="guidance"),
        reference("Hilti DE · Brandschutzmanschetten, -bänder und -bandagen","https://www.hilti.de/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131","fire",kind="manufacturer"),
        reference("Promat DE · Abschottungssysteme · project-specific system evidence","https://www.promat.com/de-de/brandschutz/produkte-konstruktionen/konstruktionen/abschottungen-systemen/","fire",kind="manufacturer"),
        reference("ROCKWOOL DE · Conlit · Rohrabschottung","https://www.rockwool.com/de/anwendungen/brandabschottung-conlit-brandschutz/rohrabschottung/","fire",kind="manufacturer"),
        reference("DIN EN 13892-10:2025-11 · bibliografischer Nachweis","https://www.dinmedia.de/de/norm/din-en-13892-10/394474679","moisture",kind="standard-index"),
        reference("ARDEX DE · S1-K/C PLUS · TDB 2026-07-17 · W2-I walls only; no walk-in shower floor",GERMAN_ARDEX_S1,"waterproofing",kind="manufacturer",note="deArdexS1"),
        reference("ARDEX DE · S7 PLUS W · TDB 2026-07-17 · W3-I without additional chemical load",GERMAN_ARDEX_S7,"waterproofing",kind="manufacturer",note="deArdexS7"),
        reference("ARDEX DE · TRICOM system components",GERMAN_TRICOM,"waterproofing",kind="manufacturer"),
        reference("ARDEX DE · SK-G / SK-B · 125 mm drains with clamping ring","https://www.ardex.de/produkte/abdichtungen/produktdetails/ardex-sk-g","waterproofing",kind="manufacturer"),
        reference("ARDEX DE · CM protocol FE/A58/A38/A60 Flow · 03/2023 · product-specific",GERMAN_CM_PROTOCOL,"moisture",kind="manufacturer"),
        reference("ARDEX DE · CM protocol A35/A38 and MIX · 07.10.2021 · check current product-specific procedure","https://www.ardex.de/fileadmin/user_upload/CM-Messprotokolle/CM-Messprotokoll_fuer_ARDEX-A-35_A-38_und_MIX.pdf","moisture",kind="manufacturer"),
        reference("ARDEX DE · S 1-K PLUS / S 1-K C PLUS · product scope and restrictions","https://www.ardex.de/produkte/abdichtungen/ardex-s-1-k-plus-s-1-k-c-plus/","waterproofing",kind="manufacturer"),
        reference("ARDEX · CM-Messprotokoll / technische Downloads","https://www.ardex.de/service/downloads","moisture","waterproofing",kind="manufacturer")),
    "AT" to listOf(
        reference("OIB-Richtlinie 3 · 2023 · Landesrecht / Ausgabe prüfen","https://www.oib.or.at/kernaufgaben/oib-richtlinien1/richtlinien/oib-richtlinien-2023/","waterproofing","moisture",kind="model"),
        reference("OIB-Richtlinie 2 · 2023 · Landesrecht / Ausgabe prüfen","https://www.oib.or.at/kernaufgaben/oib-richtlinien1/richtlinien/oib-richtlinien-2023/","fire",kind="model")),
    "ES" to listOf(
        reference("CTE · RD 314/2006 · DB HS 1 (ámbito de aplicación)","https://www.boe.es/buscar/act.php?id=BOE-A-2006-5515","waterproofing","moisture"),
        reference("CTE · RD 314/2006 · DB SI","https://www.boe.es/buscar/act.php?id=BOE-A-2006-5515","fire")),
    "PL" to listOf(
        reference("Weber PL · klasy obciążenia wilgocią I / II · manufacturer application guide",POLISH_WEBER_GUIDE,"waterproofing",kind="manufacturer",note="plWeberScope"),
        reference("Weber PL · system układania płytek · 822",POLISH_WEBER_ASSEMBLY,"waterproofing",kind="manufacturer"),
        reference("Weber PL · weber.tec 822",POLISH_WEBER_822,"waterproofing",kind="manufacturer"),
        reference("Weber PL · weber.tec 824",POLISH_WEBER_824,"waterproofing",kind="manufacturer"),
        reference("Weber PL · webertec Superflex D3",POLISH_WEBER_D3,"waterproofing",kind="manufacturer"),
        reference("Weber PL · weber.tec 828 DB 75 / 150",POLISH_WEBER_828,"waterproofing",kind="manufacturer"),
        reference("Warunki techniczne · Dz.U. 2022 poz. 1225 · sprawdź zmiany i przepisy przejściowe","https://eli.gov.pl/eli/DU/2022/1225/ogl","waterproofing","fire","moisture"),
        reference("Warunki techniczne · Dz.U. 2026 poz. 1579 · sprawdź daty i zakres stosowania","https://eli.gov.pl/eli/DU/2026/1579/ogl","waterproofing","fire","moisture")),
    "NL" to listOf(
        reference("Bbl · Wering van vocht · bestaande bouw","https://iplo.nl/regelgeving/regels-voor-activiteiten/in-stand-houden-bestaand-bouwwerk/rijksregels/wering-vocht/","waterproofing","moisture",kind="guidance"),
        reference("Bbl · Wbdbo van een brandcompartiment · nieuwbouw","https://iplo.nl/regelgeving/regels-voor-activiteiten/technische-bouwactiviteit/nieuwbouw/rijksregels/brandcompartiment/wbdbo-brandcompartiment/","fire",kind="guidance")),
    "GB" to listOf(
        reference("Scotland ONLY · Domestic Technical Handbook · April 2026 · section 2 fire / section 3 environment · warrant / start date from 6 April 2026","https://www.gov.scot/publications/building-standards-technical-handbook-domestic-april-2026-pdf/","fire","waterproofing","moisture",kind="guidance"),
        reference("Scotland ONLY · Non-domestic Technical Handbook · April 2026 · sections 2 / 3 · verify applicable edition","https://www.gov.scot/publications/building-standards-technical-handbook-non-domestic-april-2026-pdf/","fire","waterproofing","moisture",kind="guidance"),
        reference("Wales ONLY · Approved Document B · volumes 1/2 and applicable amendments","https://www.gov.wales/approved-document-b-fire-safety","fire",kind="guidance"),
        reference("Northern Ireland ONLY · Technical Booklet E · 2012 + AMD 7 (2022) / AMD 9 (2025)","https://www.finance-ni.gov.uk/publications/technical-booklet-e","fire",kind="guidance"),
        reference("MAPEI GB · waterproofing product family · candidate systems not yet verified for selection","https://www.mapei.com/gb/en/products-and-solutions/lines/waterproofing","waterproofing",kind="manufacturer"),
        reference("ARDEX GB · WPC · ETA 15/0458",BRITISH_WPC,"waterproofing",kind="manufacturer"),
        reference("ARDEX GB · WPC · EAD/NHBC · 2025-02",BRITISH_WPC_GUIDE,"waterproofing",kind="manufacturer",note="gbWpc"),
        reference("ARDEX GB · WPC · TDS 2025-02",BRITISH_WPC_TDS,"waterproofing",kind="manufacturer"),
        reference("England ONLY · Approved Document C · check jurisdiction and applicable edition","https://www.gov.uk/government/publications/site-preparation-and-resistance-to-contaminates-and-moisture-approved-document-c","waterproofing","moisture",kind="guidance"),
        reference("England ONLY · Approved Document B · check jurisdiction and applicable edition","https://www.gov.uk/government/publications/fire-safety-approved-document-b","fire",kind="guidance"),
        reference("Tramex MRH III · RH Hood Method · instrument guidance","https://tramexmeters.com/perch/resources/downloads/user-guides/mrh3-online-user-guide.pdf","moisture",kind="manufacturer")),
    "LT" to listOf(
        reference("Kiilto LT · Fibergum · indoor tiled wet-area product data",LITHUANIAN_FIBERGUM,"waterproofing","moisture",kind="manufacturer",note="eeFibergum"),
        reference("Kiilto LT · Fibergum sistema",LITHUANIAN_FIBERGUM_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("STR 2.05.13:2004 · Statinių konstrukcijos. Grindys · VII skyrius (floor waterproofing only)","https://e-seimas.lrs.lt/portal/legalAct/lt/TAD/TAIS.230957","waterproofing"),
        reference("STR 2.05.13:2004 · Grindys · floor construction, not a measurement protocol","https://e-seimas.lrs.lt/portal/legalAct/lt/TAD/TAIS.230957","moisture"),
        reference("Gaisrinės saugos pagrindiniai reikalavimai · Nr. 1-338 · applicable edition","https://www.e-tar.lt/portal/lt/legalAct/TAR.61BD22D4FB5B/asr","fire")),
    "LV" to listOf(
        reference("LBN 221-15 · 226–228 · shower room drainage and slope; apartment bathroom drain exception; check scope","https://likumi.lv/ta/id/275001","waterproofing"),
        reference("Kiilto LV · Fibergum · indoor tiled wet-area product data",LATVIAN_FIBERGUM,"waterproofing","moisture",kind="manufacturer",note="eeFibergum"),
        reference("Kiilto LV · Fibergum sistēma",LATVIAN_FIBERGUM_SYSTEM,"waterproofing",kind="manufacturer"),
        reference("LBN 201-15 · Būvju ugunsdrošība · applicable edition","https://likumi.lv/ta/id/275006","fire"),
        reference("LBN 002-19 · Ēku norobežojošo konstrukciju siltumtehnika · envelope moisture and condensation only","https://likumi.lv/ta/id/307966","moisture")),
    "IE" to listOf(
        reference("Technical Guidance Document C · 2023 amendment · site preparation and resistance to moisture (scope, not wet-room installation specification)","https://www.gov.ie/en/department-of-housing-local-government-and-heritage/publications/technical-guidance-document-c-site-preparation-and-resistance-to-moisture-2023-amendment/","waterproofing","moisture",kind="guidance"),
        reference("Technical Guidance Document B · Volume 1 · buildings other than dwelling houses","https://www.gov.ie/en/department-of-housing-local-government-and-heritage/publications/technical-guidance-document-b-fire-safety-volume-1-buildings-other-than-dwelling-houses/","fire",kind="guidance"),
        reference("Technical Guidance Document B · Volume 2 · dwelling houses","https://www.gov.ie/en/department-of-housing-local-government-and-heritage/publications/technical-guidance-document-b-fire-safety-volume-2-dwelling-houses/","fire",kind="guidance")),
    "PT" to listOf(
        reference("RGEU · capítulo III · arts. 23 / 31 · verify applicable edition and repeal transition","https://diariodarepublica.pt/dr/legislacao-consolidada/decreto-lei/1951-120610500-120611097","waterproofing","moisture"),
        reference("Decreto-Lei 108/2026 · art. 25 · RGEU repeal tied to successor technical rules","https://diariodarepublica.pt/dr/detalhe/decreto-lei/108-2026-1128002421","waterproofing","moisture"),
        reference("ANEPC · RJ-SCIE / RT-SCIE · legislation and amendments","https://prociv.gov.pt/pt/seguranca-contra-incendio/legislacao/geral-scie/","fire",kind="guidance")),
    "CZ" to listOf(
        reference("MMR · vyhláška 146/2024 Sb. · general building requirements; local rules may differ","https://mmr.gov.cz/cs/ministerstvo/stavebni-pravo/pravo-a-legislativa/novy-stavebni-zakon/vyhlasky/navrh-vyhlasky-o-pozadavcich-na-vystavbu","waterproofing","moisture",kind="guidance"),
        reference("MMR · amendment to 146/2024 Sb. effective 2026-07-01","https://mmr.gov.cz/cs/ministerstvo/stavebni-pravo/pravo-a-legislativa/novy-stavebni-zakon/vyhlasky/novela-vyhlasky-c-146-2024-sb-%2C-o-pozadavcich-na-v","waterproofing","moisture",kind="guidance"),
        reference("HZS · legislation list · vyhláška 23/2008 Sb. · check applicable edition","https://hzscr.gov.cz/olomoucky-kraj/legislativa","fire",kind="guidance")),
    "HU" to listOf(
        reference("280/2024. (IX. 30.) Korm. rendelet · TÉKA · general moisture protection; verify transitional and local rules","https://njt.jog.gov.hu/jogszabaly/2024-280-20-22","waterproofing","moisture"),
        reference("54/2014. (XII. 5.) BM rendelet · OTSZ · applicable fire requirements","https://njt.jog.gov.hu/jogszabaly/2014-54-20-0A","fire")),
    "SK" to listOf(
        reference("532/2002 Z. z. · general technical requirements · check transitional applicability under 25/2025","https://www.slov-lex.sk/ezbierky/pravne-predpisy/SK/ZZ/2002/532/","waterproofing","moisture"),
        reference("25/2025 Z. z. · Stavebný zákon · applicable building law and transition","https://www.slov-lex.sk/ezbierky/pravne-predpisy/SK/ZZ/2025/25/","waterproofing","moisture"),
        reference("94/2004 Z. z. · technical fire protection requirements · applicable edition","https://www.slov-lex.sk/ezbierky/pravne-predpisy/SK/ZZ/2004/94/","fire")),
    "SI" to listOf(
        reference("Pravilnik o zaščiti stavb pred vlago · scope excludes vapour condensation and flooding","https://pisrs.si/pregledPredpisa?id=PRAV5407&tab=analiticni","waterproofing","moisture"),
        reference("Pravilnik o požarni varnosti v stavbah · applicable consolidated regulation","https://pisrs.si/pregledPredpisa?id=PRAV5628&tab=analiticni","fire"),
        reference("GOV.SI · TSG-1-001:2019 · official technical guidance announcement","https://www.gov.si/novice/2019-07-18-prenova-tehnicne-smernice-za-graditev-pozarna-varnost-v-stavbah/","fire",kind="guidance")),
    "CH" to listOf(
        reference("VKF · FAQ 15-15 · fire compartments and interpretation · verify cantonal applicability","https://www.bsvonline.ch/de/brandschutzvorschriften/faq","fire",kind="guidance"),
        reference("Promat CH · Abschottungsprodukte · verify Swiss project evidence","https://www.promat.ch/de/produkte/abschottungsprodukte","fire",kind="manufacturer")),
    "IS" to listOf(
        reference("Byggingarreglugerð nr. 112/2012 · votrými / raki · applicable edition","https://www.reglugerd.is/reglugerdir/eftir-raduneytum/ivr/nr/18113","waterproofing","moisture"),
        reference("Byggingarreglugerð nr. 112/2012 · brunavarnir · applicable edition","https://www.reglugerd.is/reglugerdir/eftir-raduneytum/ivr/nr/18113","fire")),
    "RO" to listOf(
        reference("P 118/1-2025 · Normativ privind securitatea la incendiu a construcțiilor · check scope and existing-building provisions","https://legislatie.just.ro/Public/DetaliiDocument/295705","fire")),
    "GR" to listOf(
        reference("ΥΠΕΝ · Π.Δ. 41/2018 · Κανονισμός Πυροπροστασίας Κτιρίων · scope / amendments","https://ypen.gov.gr/chorikos-schediasmos/ktiria/nomothesia/","fire",kind="guidance")),
    "BG" to listOf(
        reference("Наредба № Із-1971 · fire safety construction requirements · verify applicable edition","https://www.mrrb.bg/bg/naredba-z-1971-ot-29-oktomvri-2009-g-za-stroitelno-tehnicheski-pravila-i-normi-za-osiguryavane-na-bezopasnost-pri-pojar/","fire"),
        reference("Наредба РД-02-20-2 от 8.6.2016 · хидроизолационни системи · check applicability","https://www.mrrb.bg/bg/naredba-rd-02-20-2-ot-8-6-2016-g-za-proektirane-izpulnenie-kontrol-i-priemane-na-hidroizolacionni-sistemi-na-stroejite/","waterproofing")),
    "HR" to listOf(
        reference("NN 29/2013 · Pravilnik o otpornosti na požar · check amendments and applicability","https://narodne-novine.nn.hr/clanci/sluzbeni/2013_03_29_505.html","fire"),
        reference("NN 87/2015 · amendments to fire resistance regulation","https://narodne-novine.nn.hr/clanci/sluzbeni/2015_08_87_1720.html","fire")),
    "IT" to listOf(
        reference("Vigili del Fuoco · DM 3 agosto 2015 · Codice di prevenzione incendi · applicability / chapter S.3","https://www.vigilfuoco.it/servizi-le-aziende-e-i-professionisti/prevenzione-incendi/testi-coordinati-di-prevenzione/codice-prevenzione-incendi","fire",kind="guidance")),
    "FR" to listOf(
        reference("Weber FR · douche à l’italienne · système de sol et protection murale",FRENCH_WEBER_GUIDE,"waterproofing",kind="manufacturer"),
        reference("Weber FR · webersys hydro stop · SEL",FRENCH_WEBER_HYDRO,"waterproofing",kind="manufacturer"),
        reference("Weber FR · webersys protec · SPEC",FRENCH_WEBER_PROTEC,"waterproofing",kind="manufacturer"),
        reference("Code de la santé publique · R1331-24 à R1331-36 · housing sanitation / moisture protection, not an installation protocol","https://www.legifrance.gouv.fr/codes/id/LEGISCTA000047945328/","waterproofing","moisture"),
        reference("Arrêté du 31 janvier 1986 · bâtiments d'habitation · art. 45","https://www.legifrance.gouv.fr/loda/article_lc/LEGIARTI000006828479","fire")),
    "BE" to listOf(
        reference("Buildwise · 2022-03.07 · shower tray connection guidance","https://www.buildwise.be/fr/publications/articles-buildwise/2022-03.07/","waterproofing",kind="guidance"),
        reference("Buildwise · NIT 293 · public overview only, full document not used","https://www.buildwise.be/fr/publications/notes-d-information-technique/293/","fire",kind="guidance"),
        reference("Buildwise · chape ciment non chauffée / parquet · FAQ (specific scope)","https://www.buildwise.be/fr/help-center/faq/quel-est-le-taux-dhumidite-maximum-dune-chape-a-base-de-ciment-destinee-a-recevoir-un-parquet/","moisture",kind="guidance"))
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
internal fun countryMatches(code:String,language:String,query:String):Boolean {
    val term=query.trim()
    return term.isBlank() || listOf(code,countryName(code,language),countryName(code,"en"),countryName(code,"et"),
        countryName(code,"fi"),countryName(code,"ru")).any{it.contains(term,ignoreCase=true)}
}
// Restrict only today's settings picker. The full legacy registry above still loads old
// defaults and snapshots, including profiles known solely for their technical references.
internal fun catalogCountryChoices(language: String, query: String = ""): List<String> =
    europeanCountries.filter { code ->
        val profile = newCountrySnapshot(code, "waterproofing")
        permitsFinnishProductCatalog(profile) || hasLocalWetCatalog(profile)
    }.filter { countryMatches(it, language, query) }.sortedBy { countryName(it, language) }

internal fun countrySummary(snapshot:CountryProfileSnapshot,language:String):List<String>{
    val words=countryWords(language)
    return listOf(countryName(snapshot.countryCode,language)+" ("+snapshot.countryCode+")",words[2]+": "+snapshot.version,words[3])+
        snapshot.references.flatMap{ref->listOf(ref.title,ref.url)+listOfNotNull(ref.notes[language.substringBefore('-')]?:ref.notes["en"])}+
        (if(snapshot.references.isEmpty())listOf(words[4])else emptyList())
}
// No universal legal pass/fail, no country-derived numerical limits. Existing unassigned records retain their original behaviour.
internal fun permitsFinnishProductCatalog(snapshot:CountryProfileSnapshot?):Boolean =
    snapshot==null || snapshot.countryCode=="FI"

internal fun newCountrySnapshot(code:String,domain:String)=countrySnapshot(code.takeIf{it in europeanCountries}?:MANUAL_COUNTRY,domain)!!
internal fun changeValvontaCountry(report:fi.vladi.valvontapoytakirja.model.InspectionReport,profile:CountryProfileSnapshot):fi.vladi.valvontapoytakirja.model.InspectionReport {
    if(report.countryProfile==profile)return report
    return report.copy(countryProfile=profile,inspectionResult="",
        signatureStrokes=if(report.settingsSnapshotCreated)report.signatureStrokes else emptyList(),
        signatureImagePath=if(report.settingsSnapshotCreated)report.signatureImagePath else "",
        waterproofingSpecProductKey="",waterproofingFloorSpecProductKey=null,waterproofingSpecSource="",
        wallRequiredWaterproofingConsumptionPerM2="",floorRequiredWaterproofingConsumptionPerM2="",
        wallRequiredMinimumThicknessMm="",floorRequiredMinimumThicknessMm="")
}
internal fun changeFireCountry(report:CustomDocument,profile:CountryProfileSnapshot):CustomDocument =
    if(report.countryProfile==profile)report else reviseFireDocument(report,report.copy(countryProfile=profile))
internal fun changeMoistureCountry(report:CustomDocument,profile:CountryProfileSnapshot):CustomDocument =
    if(report.countryProfile==profile)report else {
        val assumptions=moisturePoints(report).flatMap{p->moistureReadings(report,p.id)}
            .flatMap{r->listOf("limit","source","sourceReferenceUrl","assessmentDepth","reviewed").map{moistureId(r.id,it)}}.toSet()
        moistureRevise(report,report.copy(countryProfile=profile,values=report.values-assumptions))
    }

internal fun safeCountryReferenceUrl(url:String):Boolean = runCatching {
    val parsed=java.net.URI(url)
    parsed.scheme=="https" && !parsed.host.isNullOrBlank() && parsed.userInfo==null && url.length<=2048
}.getOrDefault(false)
internal fun validateCountryProfile(profile:CountryProfileSnapshot?,domain:String){
    if(profile==null)return
    require(profile.countryCode.matches(Regex("[A-Z]{2}")) && profile.version.length in 1..64)
    require(profile.references.size<=100)
    for(ref in profile.references){
        require(ref.title.length in 1..500 && safeCountryReferenceUrl(ref.url) && domain in ref.domains)
        require(ref.notes.size<=30 && ref.notes.values.all{it.length<=3000})
    }
}
