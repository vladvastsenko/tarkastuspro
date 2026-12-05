package fi.vladi.tarkastuspoytakirja.pdf

import fi.vladi.tarkastuspoytakirja.model.AppSettings
import fi.vladi.tarkastuspoytakirja.model.InspectionReport
import fi.vladi.tarkastuspoytakirja.model.InspectorProfile

/** Complete an unsigned PDF snapshot without modifying its persisted report. */
internal fun withMatchingInspectorSignature(report: InspectionReport, settings: AppSettings,
    profiles: List<InspectorProfile>): InspectionReport {
    if (report.reportType == "freeform" && !report.useSharedSettings) return report
    if (report.signatureImagePath.isNotBlank() || report.signatureStrokes.any { it.points.isNotEmpty() }) return report
    val name = report.inspectorName
    val certificate = report.inspectorCertificateNumber
    val matching = profiles.filter { sameInspector(name, certificate, it.name, it.certificateNumber) }
    if (matching.size > 1) return report
    val profile = matching.singleOrNull()
    if (profile != null && (profile.signatureImagePath.isNotBlank() || profile.signatureStrokes.any { it.points.isNotEmpty() })) {
        return report.copy(signatureImagePath = profile.signatureImagePath, signatureStrokes = profile.signatureStrokes)
    }
    return if (sameInspector(name, certificate, settings.inspectorName, settings.inspectorCertificateNumber)) {
        report.copy(signatureImagePath = settings.signatureImagePath, signatureStrokes = settings.signatureStrokes)
    } else report
}
