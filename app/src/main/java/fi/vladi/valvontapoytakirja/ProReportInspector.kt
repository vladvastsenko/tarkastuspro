package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.SignatureStroke

internal data class ProReportInspector(val details:String,val imagePath:String="",val strokes:List<SignatureStroke> = emptyList())

/** Preserve historical names. A saved signature is applicable only to its matching inspector. */
internal fun proReportInspector(d:CustomDocument,settings:AppSettings,inspectors:List<InspectorProfile>):ProReportInspector{
    val recorded=proPartyValue(d,"inspector")
    val name=recorded.substringBefore('\n').trim()
    val certificate=d.values["project/certificate"].orEmpty()
    fun matches(savedName:String,savedCertificate:String)=
        fi.vladi.tarkastuspoytakirja.pdf.sameInspector(name,certificate,savedName,savedCertificate)
    val profile=if(d.inspectorId.isNotBlank())inspectors.firstOrNull{it.id==d.inspectorId}
        else if(name.isBlank()) inspectors.singleOrNull()
        else {
            val matching=inspectors.filter{matches(it.name,it.certificateNumber)}
            if(matching.size>1) return ProReportInspector(recorded)
            matching.singleOrNull()
        }
    if(profile!=null && (name.isBlank() || matches(profile.name,profile.certificateNumber))){
        val details=recorded.ifBlank{listOf(profile.name,profile.certificateNumber,profile.phone,profile.email).filter{it.isNotBlank()}.joinToString("\n")}
        if(profile.signatureImagePath.isNotBlank() || profile.signatureStrokes.any{it.points.isNotEmpty()}){
            return ProReportInspector(details,profile.signatureImagePath,profile.signatureStrokes)
        }
        if(fi.vladi.tarkastuspoytakirja.pdf.sameInspector(profile.name,profile.certificateNumber,settings.inspectorName,settings.inspectorCertificateNumber)){
            return ProReportInspector(details,settings.signatureImagePath,settings.signatureStrokes)
        }
        return ProReportInspector(details)
    }
    if(d.inspectorId.isBlank() && (name.isBlank() || matches(settings.inspectorName,settings.inspectorCertificateNumber))){
        val details=recorded.ifBlank{listOf(settings.inspectorName,settings.inspectorCertificateNumber,settings.inspectorPhone,settings.inspectorEmail).filter{it.isNotBlank()}.joinToString("\n")}
        return ProReportInspector(details,settings.signatureImagePath,settings.signatureStrokes)
    }
    return ProReportInspector(recorded)
}
