package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.SignatureStroke

internal data class ProReportInspector(
    val details: String,
    val imagePath: String = "",
    val strokes: List<SignatureStroke> = emptyList(),
    val certificate: String = "",
    val phone: String = "",
    val email: String = "",
    val name: String = ""
)

/** Preserve historical names. A saved signature is applicable only to its matching inspector. */
internal fun proReportInspector(d:CustomDocument,settings:AppSettings,inspectors:List<InspectorProfile>):ProReportInspector{
    val recorded=proPartyValue(d,"inspector")
    val name=recorded.substringBefore('\n').trim()
    val certificate=d.values["project/certificate"].orEmpty()
    val recordedLines = recorded.lineSequence().drop(1).map(String::trim).filter(String::isNotBlank).toList()
    val savedEmail = recordedLines.firstOrNull { '@' in it }.orEmpty()
    val savedPhone = recordedLines.firstOrNull { value ->
        value != certificate && value.count(Char::isDigit) >= 6 &&
            value.all { it.isDigit() || it in "+ ()-." }
    }.orEmpty()
    val savedCert = certificate.ifBlank { recordedLines.firstOrNull { it != savedEmail && it != savedPhone }.orEmpty() }
    fun resolved(details: String, image: String = "", strokes: List<SignatureStroke> = emptyList(),

        profileCert: String = "", profilePhone: String = "", profileEmail: String = "",
        profileName: String = "") = ProReportInspector(
        details, image, strokes, savedCert.ifBlank { profileCert }, savedPhone.ifBlank { profilePhone },
        savedEmail.ifBlank { profileEmail },
        name.ifBlank { profileName }
    )
    fun matches(savedName:String,savedCertificate:String)=
        fi.vladi.tarkastuspoytakirja.pdf.sameInspector(name,certificate,savedName,savedCertificate)
    val profile=if(d.inspectorId.isNotBlank())inspectors.firstOrNull{it.id==d.inspectorId}
        else if(name.isBlank()) inspectors.singleOrNull()
        else {
            val matching=inspectors.filter{matches(it.name,it.certificateNumber)}
            if(matching.size>1) return resolved(recorded)
            matching.singleOrNull()
        }
    if(profile!=null && (name.isBlank() || matches(profile.name,profile.certificateNumber))){
        val details=recorded.ifBlank{listOf(profile.name,profile.certificateNumber,profile.phone,profile.email).filter{it.isNotBlank()}.joinToString("\n")}
        if(profile.signatureImagePath.isNotBlank() || profile.signatureStrokes.any{it.points.isNotEmpty()}){
            return resolved(details,profile.signatureImagePath,profile.signatureStrokes,profile.certificateNumber,profile.phone,profile.email,profile.name)
        }
        if(fi.vladi.tarkastuspoytakirja.pdf.sameInspector(profile.name,profile.certificateNumber,settings.inspectorName,settings.inspectorCertificateNumber)){
            return resolved(details,settings.signatureImagePath,settings.signatureStrokes,settings.inspectorCertificateNumber,settings.inspectorPhone,settings.inspectorEmail,settings.inspectorName)
        }
        return resolved(details,profileCert=profile.certificateNumber,profilePhone=profile.phone,profileEmail=profile.email,profileName=profile.name)
    }
    if(d.inspectorId.isBlank() && (name.isBlank() || matches(settings.inspectorName,settings.inspectorCertificateNumber))){
        val details=recorded.ifBlank{listOf(settings.inspectorName,settings.inspectorCertificateNumber,settings.inspectorPhone,settings.inspectorEmail).filter{it.isNotBlank()}.joinToString("\n")}
        return resolved(details,settings.signatureImagePath,settings.signatureStrokes,settings.inspectorCertificateNumber,settings.inspectorPhone,settings.inspectorEmail,settings.inspectorName)
    }
    return resolved(recorded)
}
