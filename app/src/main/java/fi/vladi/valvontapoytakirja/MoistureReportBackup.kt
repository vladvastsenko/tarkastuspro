package fi.vladi.valvontapoytakirja
import fi.vladi.valvontapoytakirja.cloud.CloudSyncManager
import java.io.File
import java.security.MessageDigest
internal fun validateStagedMoistureReports(staging:File){
    val root=File(staging,"custom_reports")
    if(!root.isDirectory)return
    for(d in CustomStore(root).load().documents.filter(::isMoistureReport)){
        validateMoistureReferences(d)
        val hash=MessageDigest.getInstance("SHA-256").digest(d.id.toByteArray()).joinToString(""){"%02x".format(it.toInt() and 255)}
        val path="custom_reports/records/d-$hash.json"
        val file=File(staging,path)
        require(file.isFile && file.length() in 1..16L*1024*1024)
        CloudSyncManager.validateCustomRecord(path,file.readBytes(),staging)
    }
}
