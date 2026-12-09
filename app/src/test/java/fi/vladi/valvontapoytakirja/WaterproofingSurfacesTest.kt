package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.InspectionReport
import fi.vladi.valvontapoytakirja.model.MaterialEntry
import org.junit.Assert.*
import org.junit.Test

class WaterproofingSurfacesTest {
    private val wall = MaterialEntry(category = "Vedeneriste", manufacturer = "Kiilto", productName = "Kerafiber", surface = "Seinä", notes = "wall only")
    private val floor = MaterialEntry(category = "Vedeneriste", manufacturer = "Kiilto", surface = "Lattia")
    private val report = InspectionReport(materials = listOf(wall, floor))

    @Test fun oldBlankFloorSharesWallButNeverItsNotesOrMeasurements() {
        val surfaces = WaterproofingSurfaces(report)
        assertTrue(surfaces.shared)
        assertEquals(listOf(wall), surfaces.visible)
        val inherited = surfaces.effective.single { it.surface == "Lattia" }
        assertEquals(floor.id, inherited.id)
        assertEquals("Kerafiber", inherited.productName)
        assertEquals("", inherited.notes)
        assertEquals("", inherited.dryFilmThicknessMm)
    }

    @Test fun splitKeepsSavedFloorAndReturningToSharedKeepsTheDraft() {
        val documented = floor.copy(productName = "Keramix", notes = "documented floor")
        val split = report.copy(materials = listOf(wall, documented))
        assertFalse(WaterproofingSurfaces(split).shared)
        val shared = WaterproofingSurfaces(split).useWallForFloor()
        assertTrue(WaterproofingSurfaces(shared).shared)
        assertEquals(documented, WaterproofingSurfaces(shared).openFloor().materials.last())
        val oldWithoutFloor = WaterproofingSurfaces(report.copy(materials = listOf(wall))).openFloor()
        assertEquals("Lattia", oldWithoutFloor.materials.last().surface)
        assertFalse(WaterproofingSurfaces(oldWithoutFloor).shared)
    }

    @Test fun separateFinishUsesFloorProductValuesAndPreservesManualWallLimit() {
        val shared = fillFinnishWaterproofingRequirements(report, WaterproofingSurfaces(report))
            .copy(wallRequiredMinimumThicknessMm = "0,42")
        assertEquals("0,5", shared.floorRequiredMinimumThicknessMm)
        val blank = WaterproofingSurfaces(shared).openFloor()
        assertEquals("", fillFinnishWaterproofingRequirements(blank, WaterproofingSurfaces(blank)).floorRequiredMinimumThicknessMm)
        val split = blank.copy(materials = listOf(wall, floor.copy(productName = "Keramix")))
        val updated = fillFinnishWaterproofingRequirements(split, WaterproofingSurfaces(split))
        assertEquals("0,8", updated.floorRequiredMinimumThicknessMm)
        assertEquals("0,42", updated.wallRequiredMinimumThicknessMm)
        assertEquals(2, updated.waterproofingSpecSource.lines().size)
    }

    @Test fun wallOnlyCatalogMaterialIsNeverInheritedByTheFloor() {
        val profile = newCountrySnapshot("FR", "waterproofing")
        val probe = report.copy(countryProfile = profile)
        val name = localWetOptions(profile, probe.materials, wall).single()
        val withWallOnly = probe.copy(materials = listOf(
            wall.copy(manufacturer = localWetProductManufacturer(profile, name), productName = name), floor
        ))
        val surfaces = WaterproofingSurfaces(withWallOnly)
        assertFalse(surfaces.shared)
        assertFalse(surfaces.canShare)
        assertEquals("", surfaces.effective.single { it.surface == "Lattia" }.productName)
    }
}
