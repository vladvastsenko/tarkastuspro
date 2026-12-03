package fi.vladi.valvontapoytakirja

/** Reference links only: none of these documents establishes the suitability of an actual installation. */
internal data class FireCatalogReference(val title: String, val url: String)
private val acrylic = FireCatalogReference("ETA 20/0260 · 2026-06-04","https://sewatek.com/wp-content/uploads/ETA_20-0260.pdf")
private val multi = FireCatalogReference("ETA 24/0670 · 2026-06-03","https://sewatek.com/wp-content/uploads/ETA-24-0670.pdf")
private val lvp = FireCatalogReference("ETA 12/0045 · 2024-08-26","https://sewatek.com/wp-content/uploads/Sewatek_ETA_12-0045.pdf")
private val board = FireCatalogReference("ETA 24/0637 · 2024-09-26","https://www.soudal.com/sites/default/files/soudal_api/document/ETA_24_0637_Fire_board_%2528002%2529.pdf")
private val hiltiBase = "https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/"
private val soudalSystem = FireCatalogReference("Soudal Fire Range","https://www.soudal.com/nl-be/pro/toepassingen/brandwerende-buis-en-kabeldoorvoeren")
internal fun fireCatalogReferences(manufacturer: String, product: String): List<FireCatalogReference> = when (manufacturer) {
    "Sewatek" -> when(product) {
        "SWT-100","SWT-105" -> listOf(acrylic)
        "Multiläpivienti","Multiläpivienti ja metallilaippa","Wrap","Palokatkomansetti" -> listOf(multi)
        // ETA 24/0670 section 1.2 explicitly covers metal-to-plastic transition collars.
        // The individual Sewatek product page cites 20/0260, which names only acrylics.
        "Muunnosmansetti" -> listOf(multi, FireCatalogReference("Muunnosmansetti","https://sewatek.com/tuote/sewatek-muunnosmansetit/"))
        "LVP","S-sarja","S-sarja metalli- ja komposiittiputkille","S-sarja muoviputkille ja kaapeleille",
        "H-sarja","H-sarja metalli- ja komposiittiputkille","H-sarjan välipohjamoduulit","H2-läpivienti","D2-läpivienti",
        "Vuodonilmaisin palokatkolla" -> listOf(lvp)
        else -> emptyList()
    }
    "Hilti" -> when(product) {
        "CFS-C P" -> listOf(FireCatalogReference("ETA 10/0404",hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131/r4831"))
        "CFS-C EL" -> listOf(FireCatalogReference("ETA 14/0085",hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131/r1841700"))
        "CFS-W SG" -> listOf(FireCatalogReference("ETA 10/0405",hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131/r4836"))
        "CFS-W EL" -> listOf(FireCatalogReference("ETA 10/0405",hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131/r4837"))
        "CFS-W P" -> listOf(FireCatalogReference(product,hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131"))
        "CFS-B" -> listOf(FireCatalogReference("ETA 10/0212",hiltiBase+"CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131/r4774"))
        "CFS-S ACR" -> listOf(FireCatalogReference("ETA 10/0292",hiltiBase+"CLS_FIRESTOP_SEALANTS_SPRAY_7131/r4883"))
        "CFS-F FX" -> listOf(FireCatalogReference("ETA 10/0109",hiltiBase+"CLS_FIRESTOP_SEALANTS_SPRAY_7131/r26040"))
        "CFS-CT B" -> listOf(FireCatalogReference("CFS-CT B",hiltiBase+"CLS_FIRESTOP_BOARDS_7131"))
        "CFS-S SIL","CFS-CT","CFS-M RG" -> listOf(FireCatalogReference(product,hiltiBase+"CLS_FIRESTOP_SEALANTS_SPRAY_7131"))
        "CFS-BL","CFS-FS" -> listOf(FireCatalogReference(product,hiltiBase+"CLS_FIRESTOP_BLOCKS_PLUGS_7131"))
        "CFS-CID","CFS-SL GA" -> listOf(FireCatalogReference(product,hiltiBase+"CLS_FIRESTOP_DEVICES_SLEEVES_7131"))
        "CFS-D 25" -> listOf(FireCatalogReference(product,hiltiBase+"CLS_FIRESTOP_PUTTIES_7131"))
        else -> emptyList()
    }
    "Soudal" -> when(product) {
        "FIREBOARD 1-S","FIREBOARD 2-S" -> listOf(board,soudalSystem)
        "Firecryl FR","Soudafoam FR 2K","Fire Blanket" -> listOf(FireCatalogReference("Soudal Fire Range","https://www.soudal.co.uk/pro/applications/fireproof-cable-ducts-and-pipe-penetrations"))
        "Soudagraphite FR","Soudawrap FR","Soudawrap P FR","Soudagum FR CP","Acryrub FR PS","Soudagum FR","Fire Board Pro","Soudacompound FR" -> listOf(soudalSystem)
        else -> emptyList()
    }
    else -> emptyList()
}

internal const val SWEDISH_D2_PRODUCT_PAGE="https://sewatek.se/product/d2-plast-kablar/"

/** Manufacturer's nominal product dimensions, not a permitted assembly or fire class. */
internal data class FireProductDimensions(val product:String,val opening:String,val serviceDiameter:String,val reference:CountryReference)
internal fun fireProductDimensions(profile:CountryProfileSnapshot?,maker:String,product:String):FireProductDimensions?{
    if(profile?.countryCode!="SE" || maker!="Sewatek" || product !in localFireProducts(profile)[maker].orEmpty())return null
    val ref=profile.references.firstOrNull{it.url==SWEDISH_D2_PRODUCT_PAGE && it.kind=="manufacturer" && "fire" in it.domains}?:return null
    // Product page and dated installation guide disagree for D2-40/90. Use only their common nominal range.
    val sizes=when(product){
        "D2-40"->"40–45 mm" to "10–22 mm"
        "D2-60"->"60–65 mm" to "23–40 mm"
        "D2-75"->"75–80 mm" to "32–54 mm"
        "D2-90"->"90–95 mm" to "44–64 mm"
        else->return null
    }
    return FireProductDimensions(product,sizes.first,sizes.second,ref)
}
/** ETA is documentary evidence only. Preserve measured dimensions and designed/documented EI. */
internal fun applyFireProductEta(d:CustomDocument,sectionId:String,dimensions:FireProductDimensions):CustomDocument{
    val maker=d.values[fireFieldId(sectionId,"manufacturer")].orEmpty()
    val product=d.values[fireFieldId(sectionId,"product")].orEmpty()
    if(fireProductDimensions(d.countryProfile,maker,product)!=dimensions || d.template.sections.none{it.id==sectionId && isFireEntry(it)})return d
    return reviseFireDocument(d,updateFireField(d,sectionId,"eta","ETA 12/0045\n"+dimensions.reference.url))
}
