package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.SignatureStroke

internal data class ProReportInspector(val details:String,val imagePath:String="",val strokes:List<SignatureStroke> = emptyList())

/** Preserve historical names. A saved signature is applicable only to its matching inspector. */
internal fun proReportInspector(d:CustomDocument,settings:AppSettings,inspectors:List<InspectorProfile>):ProReportInspector{
    val recorded=proPartyValue(d,"inspector")
    val profile=if(d.inspectorId.isNotBlank())inspectors.firstOrNull{it.id==d.inspectorId}
        else inspectors.singleOrNull()?.takeIf{recorded.isBlank() || recorded.substringBefore('\n').trim()==it.name.trim()}
    if(profile!=null && (recorded.isBlank() || recorded.substringBefore('\n').trim()==profile.name.trim())){
        val details=recorded.ifBlank{listOf(profile.name,profile.certificateNumber,profile.phone,profile.email).filter{it.isNotBlank()}.joinToString("\n")}
        return ProReportInspector(details,profile.signatureImagePath,profile.signatureStrokes)
    }
    if(d.inspectorId.isBlank() && (recorded.isBlank() || recorded.substringBefore('\n').trim()==settings.inspectorName.trim())){
        val details=recorded.ifBlank{listOf(settings.inspectorName,settings.inspectorCertificateNumber,settings.inspectorPhone,settings.inspectorEmail).filter{it.isNotBlank()}.joinToString("\n")}
        return ProReportInspector(details,settings.signatureImagePath,settings.signatureStrokes)
    }
    return ProReportInspector(recorded)
}
