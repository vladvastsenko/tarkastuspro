package fi.vladi.valvontapoytakirja

import fi.vladi.valvontapoytakirja.cloud.CloudSyncManager
import java.io.File
import java.security.MessageDigest

/** Validate staged firestop records before any live files are replaced by ZIP restore. */
internal fun validateStagedFireReports(staging: File) {
    val root = File(staging,"custom_reports")
    if (!root.isDirectory) return
    val store = CustomStore(root)
    for (report in store.load().documents.filter(::isFireDocument)) {
        validateFireReferences(report)
        val hash = MessageDigest.getInstance("SHA-256").digest(report.id.toByteArray())
            .joinToString("") { "%02x".format(it.toInt() and 255) }
        val record = "custom_reports/records/d-$hash.json"
        val file = File(staging,record)
        require(file.isFile && file.length() in 1..16L*1024*1024) { "Invalid firestop record" }
        val bytes = file.readBytes()
        CloudSyncManager.validateCustomRecord(record,bytes,staging)
        for (path in CloudSyncManager.customReferences(record,bytes)) {
            val bitmap = decodeCustomImage(File(staging,path),1200)
            require(bitmap != null) { "Unreadable firestop evidence: $path" }
            bitmap.recycle()
        }
    }
}
