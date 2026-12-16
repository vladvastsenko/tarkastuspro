package fi.vladi.valvontapoytakirja.model

import kotlinx.serialization.Serializable

@Serializable
enum class PdfDetail {
    INSPECTOR, CERTIFICATE, PHONE, EMAIL, LOGO, SIGNATURE, HEADER, FOOTER
}

@Serializable
enum class PdfSide { LEFT, RIGHT }

@Serializable
enum class PdfEdge { TOP, BOTTOM }

@Serializable
enum class PdfPages {
    FIRST, LAST, ALL;

    fun applies(page: Int, total: Int?): Boolean = when (this) {
        FIRST -> page == 1
        LAST -> total == page
        ALL -> true
    }
}

@Serializable
data class PdfPlacement(
    val visible: Boolean = true,
    val side: PdfSide = PdfSide.LEFT,
    val edge: PdfEdge = PdfEdge.BOTTOM,
    val pages: PdfPages = PdfPages.LAST
)

@Serializable
data class PdfLayout(val fields: Map<PdfDetail, PdfPlacement> = emptyMap()) {
    operator fun get(field: PdfDetail): PdfPlacement = fields[field] ?: when (field) {
        PdfDetail.LOGO -> PdfPlacement(edge = PdfEdge.TOP, pages = PdfPages.FIRST)
        PdfDetail.HEADER -> PdfPlacement(side = PdfSide.RIGHT, edge = PdfEdge.TOP, pages = PdfPages.ALL)
        else -> PdfPlacement()
    }

    fun with(field: PdfDetail, placement: PdfPlacement): PdfLayout = copy(fields = fields + (field to placement))
}

internal fun resolvePdfLayout(defaults: PdfLayout?, override: PdfLayout?): PdfLayout? =
    (defaults?.fields.orEmpty() + override?.fields.orEmpty()).takeIf { it.isNotEmpty() }?.let(::PdfLayout)
