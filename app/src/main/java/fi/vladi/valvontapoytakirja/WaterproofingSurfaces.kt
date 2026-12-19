package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.data.MaterialCatalog
import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.MaterialEntry

internal class WaterproofingSurfaces(private val report: InspectionReport) {
    private val raw = report.materials
    private val membranes = raw.filter { it.category.trim().equals("Vedeneriste", true) }
    val wall = membranes.singleOrNull { it.surface == "Seinä" }
    private val floor = membranes.singleOrNull { it.surface == "Lattia" }
    val canChoose = wall != null && membranes.size == (if (floor == null) 1 else 2)
    private val floorTemplate = floor ?: wall?.let {
        MaterialEntry(id = it.id + "-floor", category = it.category, manufacturer = it.manufacturer, surface = "Lattia")
    }
    // Never auto-assign a known wall-only product to the floor (e.g. Weber FR).
    private val wallOnly = wall != null && floorTemplate != null && wall.productName.isNotBlank() &&
        wall.productName in localWetOptions(report.countryProfile, raw, wall) &&
        wall.productName !in localWetOptions(report.countryProfile, raw, floorTemplate)
    val shared = canChoose && !wallOnly && !(report.separateFloorWaterproofing ?: floor?.isDocumented() ?: false)
    val needsFloorEntry = canChoose && floor == null
    val canShare = canChoose && !wallOnly
    val isSharedWall: (MaterialEntry) -> Boolean = { shared && it.id == wall?.id }

    val visible = if (shared) raw.filterNot { it.id == floor?.id } else raw
    fun openFloor(): InspectionReport = switchTo(report.copy(
        separateFloorWaterproofing = true,
        materials = if (floor == null && floorTemplate != null) {
            raw.toMutableList().apply { add(indexOfFirst { it.id == wall?.id } + 1, floorTemplate) }
        } else raw
    ))

    fun useWallForFloor(): InspectionReport = switchTo(report.copy(separateFloorWaterproofing = false))

    private fun switchTo(next: InspectionReport): InspectionReport = changeLocalWetMaterials(
        report.copy(materials = effective), WaterproofingSurfaces(next).effective
    ).copy(materials = next.materials, separateFloorWaterproofing = next.separateFloorWaterproofing)

    // Keep individual surfaces for technical evidence and system matching, but
    // don't copy wall-only notes, measurements or quantities onto the floor.
    val effective: List<MaterialEntry> = if (shared && wall != null && floorTemplate != null) {
        val inherited = floorTemplate.copy(
            manufacturer = wall.manufacturer, productName = wall.productName,
            localCatalogSource = wall.localCatalogSource, catalogProductSelected = wall.catalogProductSelected, notes = "", consumptionPerM2 = "", dryFilmThicknessMm = ""
        )
        visible.toMutableList().apply { add(indexOf(wall) + 1, inherited) }
    } else raw

    val separateFloor = if (shared) wall else floor

    private fun MaterialEntry.isDocumented() = productName.isNotBlank() || notes.isNotBlank() ||
        consumptionPerM2.isNotBlank() || dryFilmThicknessMm.isNotBlank() || localCatalogSource.isNotBlank() ||
        manufacturer.isNotBlank() && manufacturer != "Kiilto" && manufacturer != wall?.manufacturer
}

internal fun fillFinnishWaterproofingRequirements(report: InspectionReport, surfaces: WaterproofingSurfaces): InspectionReport {
    val wall = surfaces.wall ?: report.materials.firstOrNull { it.category.trim().equals("Vedeneriste", true) && it.surface != "Lattia" }
    // Unclassified legacy rows used one product for both surfaces. A separate empty
    // floor must not receive the wall product's technical limits.
    val floor = if (surfaces.canChoose) surfaces.separateFloor
        else report.materials.firstOrNull { it.category.trim().equals("Vedeneriste", true) && it.surface == "Lattia" } ?: wall
    fun MaterialEntry?.productKey() = this?.takeIf { it.productName.isNotBlank() }
        ?.let { "${it.manufacturer.trim()}|${it.productName.trim()}" }.orEmpty()
    val wallKey = wall.productKey()
    val floorKey = floor.productKey()
    val priorWall = report.waterproofingSpecProductKey
    val priorFloor = report.waterproofingFloorSpecProductKey ?: priorWall
    if (wallKey == priorWall && floorKey == priorFloor) return report
    val wallSpec = wall?.let { MaterialCatalog.waterproofingSpec(it.manufacturer, it.productName) }
    val floorSpec = floor?.let { MaterialCatalog.waterproofingSpec(it.manufacturer, it.productName) }
    return report.copy(
        wallRequiredWaterproofingConsumptionPerM2 = if (wallKey == priorWall) report.wallRequiredWaterproofingConsumptionPerM2 else wallSpec?.wallConsumptionPerM2.orEmpty(),
        wallRequiredMinimumThicknessMm = if (wallKey == priorWall) report.wallRequiredMinimumThicknessMm else wallSpec?.wallDryFilmThicknessMm.orEmpty(),
        floorRequiredWaterproofingConsumptionPerM2 = if (floorKey == priorFloor) report.floorRequiredWaterproofingConsumptionPerM2 else floorSpec?.floorConsumptionPerM2.orEmpty(),
        floorRequiredMinimumThicknessMm = if (floorKey == priorFloor) report.floorRequiredMinimumThicknessMm else floorSpec?.floorDryFilmThicknessMm.orEmpty(),
        waterproofingSpecProductKey = wallKey,
        waterproofingFloorSpecProductKey = floorKey,
        waterproofingSpecSource = listOfNotNull(wallSpec?.source, floorSpec?.source).filter { it.isNotBlank() }.distinct().joinToString("\n")
    )
}
