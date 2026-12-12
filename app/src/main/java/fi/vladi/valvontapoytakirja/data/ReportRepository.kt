package fi.vladi.valvontapoytakirja.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import androidx.core.content.FileProvider
import fi.vladi.valvontapoytakirja.model.InspectionReport
import android.net.Uri
import fi.vladi.valvontapoytakirja.model.AppSettings
import fi.vladi.valvontapoytakirja.model.InspectorProfile
import fi.vladi.valvontapoytakirja.model.CustomerProfile
import fi.vladi.valvontapoytakirja.model.CustomerSite
import fi.vladi.tarkastuspoytakirja.storage.SharedDocumentsArchive
import kotlinx.serialization.json.Json
import java.io.File
import java.time.Instant

class ReportRepository(private val context: Context) {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    private fun settingsFile(): File = File(context.filesDir, "app_settings.json")

    fun loadSettings(): AppSettings =
        runCatching { json.decodeFromString(AppSettings.serializer(), settingsFile().readAtomicText()) }
            .getOrDefault(AppSettings())

    fun saveSettings(settings: AppSettings) {
        settingsFile().writeAtomicText(json.encodeToString(AppSettings.serializer(), settings))
        SharedDocumentsArchive.archiveText(context, json.encodeToString(AppSettings.serializer(), settings), "Asetukset", "app_settings.json")
        File(settings.logoPath).takeIf { it.isFile }?.let { logo ->
            SharedDocumentsArchive.archiveFile(context, logo, "Asetukset", logo.name)
        }
        File(settings.signatureImagePath).takeIf { it.isFile }?.let { signature ->
            SharedDocumentsArchive.archiveFile(context, signature, "Asetukset", signature.name)
        }
    }

    private fun inspectorsDirectory(): File =
        File(context.filesDir, "inspectors").apply { mkdirs() }

    fun listInspectors(): List<InspectorProfile> =
        inspectorsDirectory().atomicJsonFiles()
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString(InspectorProfile.serializer(), file.readAtomicText()) }.getOrNull()
            }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()

    fun saveInspector(inspector: InspectorProfile) {
        require(inspector.name.isNotBlank()) { "Inspector name is required" }
        require(inspector.id.matches(Regex("[a-zA-Z0-9-]{1,64}")))
        val file = File(inspectorsDirectory(), "${inspector.id}.json")
        file.writeAtomicText(json.encodeToString(InspectorProfile.serializer(), inspector))
        SharedDocumentsArchive.archiveFile(context, file, "Asetukset/Tarkastajat", file.name, "application/json")
        File(inspector.signatureImagePath).takeIf { it.isFile }?.let { signature ->
            SharedDocumentsArchive.archiveFile(context, signature, "Asetukset/Tarkastajat/Allekirjoitukset", signature.name)
        }
    }

    fun deleteInspector(inspectorId: String) {
        require(inspectorId.matches(Regex("[a-zA-Z0-9-]{1,64}")))
        android.util.AtomicFile(File(inspectorsDirectory(), "${inspectorId}.json")).delete()
    }

    private fun customersDirectory(): File =
        File(context.filesDir, "customers").apply { mkdirs() }

    fun listCustomers(): List<CustomerProfile> =
        customersDirectory().atomicJsonFiles()
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString(CustomerProfile.serializer(), file.readAtomicText()) }.getOrNull()
            }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()

    fun saveCustomer(customer: CustomerProfile) {
        requireSafeId(customer.id)
        val file = File(customersDirectory(), "${customer.id}.json")
        file.writeAtomicText(json.encodeToString(CustomerProfile.serializer(), customer))
        SharedDocumentsArchive.archiveFile(context, file, "Asetukset/Asiakkaat", file.name, "application/json")
    }

    fun deleteCustomer(customerId: String) {
        requireSafeId(customerId)
        android.util.AtomicFile(File(customersDirectory(), "${customerId}.json")).delete()
        listSites().filter { it.customerId == customerId }.forEach { deleteSite(it.id) }
    }

    private fun sitesDirectory(): File =
        File(context.filesDir, "customer_sites").apply { mkdirs() }

    fun listSites(customerId: String? = null): List<CustomerSite> =
        sitesDirectory().atomicJsonFiles()
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString(CustomerSite.serializer(), file.readAtomicText()) }.getOrNull()
            }
            ?.filter { customerId == null || it.customerId == customerId }
            ?.sortedBy { it.name.lowercase() }
            ?: emptyList()

    fun saveSite(site: CustomerSite) {
        requireSafeId(site.id)
        val file = File(sitesDirectory(), "${site.id}.json")
        file.writeAtomicText(json.encodeToString(CustomerSite.serializer(), site))
        SharedDocumentsArchive.archiveFile(context, file, "Asetukset/Kohteet", file.name, "application/json")
    }

    fun deleteSite(siteId: String) {
        requireSafeId(siteId)
        android.util.AtomicFile(File(sitesDirectory(), "${siteId}.json")).delete()
    }

    fun importInspectorSignature(inspectorId: String, uri: Uri): File? = runCatching {
        require(inspectorId.matches(Regex("[a-zA-Z0-9-]{1,64}")))
        val directory = File(inspectorsDirectory(), "signatures").apply { mkdirs() }
        val extension = when (context.contentResolver.getType(uri)) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val destination = File(directory, "signature_${inspectorId}_${Instant.now().toEpochMilli()}.$extension")
        val input = context.contentResolver.openInputStream(uri) ?: error("Unable to open inspector signature")
        input.use { source -> destination.writeAtomicBytes { output -> source.copyTo(output) } }
        destination
    }.getOrNull()

    fun importSettingsSignature(uri: Uri): File? = runCatching {
        val directory = File(context.filesDir, "settings").apply { mkdirs() }
        val extension = when (context.contentResolver.getType(uri)) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }
        val destination = File(directory, "signature_${Instant.now().toEpochMilli()}.$extension")
        val input = context.contentResolver.openInputStream(uri) ?: error("Unable to open signature")
        input.use { source -> destination.writeAtomicBytes { output -> source.copyTo(output) } }
        destination
    }.getOrNull()

    fun importSettingsLogo(uri: Uri): File? {
        return runCatching {
            val directory = File(context.filesDir, "settings").apply { mkdirs() }
            val extension = when (context.contentResolver.getType(uri)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            val destination = File(directory, "logo_${Instant.now().toEpochMilli()}.$extension")
            val input = context.contentResolver.openInputStream(uri) ?: error("Unable to open selected logo")
            input.use { source -> destination.writeAtomicBytes { output -> source.copyTo(output) } }
            destination
        }.getOrNull()
    }

    private fun InspectionReport.resolveAttachments(): InspectionReport {
        fun resolve(path: String) = resolveReportAttachment(context.filesDir, id, path)
        return copy(photos = photos.map { it.copy(filePath = resolve(it.filePath)) },
            logoPath = resolveReportAttachment(context.filesDir, id, logoPath, true), signatureImagePath = resolveReportAttachment(context.filesDir, id, signatureImagePath, true))
    }

    private fun reportsDirectory(): File =
        File(context.filesDir, "reports").apply { mkdirs() }

    fun listReports(): List<InspectionReport> =
        reportsDirectory().atomicJsonFiles()
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString(InspectionReport.serializer(), file.readAtomicText()).resolveAttachments() }.getOrNull()
            }
            ?.sortedByDescending { it.createdAt }
            ?: emptyList()

    private fun templatesDirectory(): File =
        File(context.filesDir, "templates").apply { mkdirs() }

    fun listTemplates(): List<InspectionReport> =
        templatesDirectory().atomicJsonFiles()
            ?.mapNotNull { file ->
                runCatching { json.decodeFromString(InspectionReport.serializer(), file.readAtomicText()) }.getOrNull()
            }
            ?.sortedBy { it.templateName.lowercase() }
            ?: emptyList()

    fun saveTemplate(report: InspectionReport, name: String) {
        val template = report.copy(
            id = java.util.UUID.randomUUID().toString(),
            createdAt = Instant.now().toString(),
            templateName = name.trim(),
            planPages = emptyList(),
            photos = emptyList(),
            signatureStrokes = emptyList(),
            signatureImagePath = ""
        )
        File(templatesDirectory(), template.id + ".json")
            .writeAtomicText(json.encodeToString(InspectionReport.serializer(), template))
    }
    fun deleteReport(reportId: String) {
        requireSafeId(reportId)
        android.util.AtomicFile(File(reportsDirectory(), "$reportId.json")).delete()
        File(reportsDirectory(), reportId).deleteRecursively()
    }

    fun save(report: InspectionReport) {
        requireSafeId(report.id)
        val file = File(reportsDirectory(), "${report.id}.json")
        val portable = report.copy(
            photos = report.photos.map { it.copy(filePath = portableAttachment(report.id, it.filePath, "photo")) },
            logoPath = portableAttachment(report.id, report.logoPath, "logo"),
            signatureImagePath = portableAttachment(report.id, report.signatureImagePath, "signature")
        )
        file.writeAtomicText(json.encodeToString(InspectionReport.serializer(), portable))
        SharedDocumentsArchive.archiveFile(context, file, "Raportit/Data/Valvontapoytakirja", file.name, "application/json")
    }

    private fun portableAttachment(id: String, path: String, kind: String): String {
        if (path.isBlank()) return path
        val prefix = "reports/$id/"
        val resolved = resolveReportAttachment(context.filesDir, id, path, kind != "photo")
        if (resolved.isBlank()) return ""
        if (!File(resolved).isAbsolute) return resolved
        val source = File(resolved).canonicalFile
        val root = context.filesDir.canonicalFile
        val own = File(root, prefix).canonicalFile
        if (source.isFile && source.path.startsWith(own.path + File.separator))
            return source.relativeTo(root).invariantSeparatorsPath
        if (!source.isFile || !source.path.startsWith(root.path + File.separator)) return ""
        val relative = source.relativeTo(root).invariantSeparatorsPath
        if (relative.substringBefore('/') !in setOf("settings", "inspectors")) return ""
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        source.inputStream().use { input ->
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        val extension = source.extension.lowercase().takeIf { it in setOf("png", "jpg", "jpeg", "webp") } ?: return ""
        val target = File(own, "attachments/${kind}_$hash.$extension")
        target.parentFile?.mkdirs()
        if (!target.isFile) source.inputStream().use { input ->
            target.writeAtomicBytes { output -> input.copyTo(output) }
        }
        return target.relativeTo(root).invariantSeparatorsPath
    }

    fun createCameraPhotoFile(reportId: String): File {
        requireSafeId(reportId)
        val directory = File(reportsDirectory(), "$reportId/photos").apply { mkdirs() }
        return File(directory, "photo_${java.util.UUID.randomUUID()}.jpg")
    }

    fun cameraUri(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun importPhoto(reportId: String, uri: Uri): File? {
        requireSafeId(reportId)
        return runCatching {
            val directory = File(reportsDirectory(), "$reportId/photos").apply { mkdirs() }
            val destination = File(directory, "photo_${java.util.UUID.randomUUID()}.jpg")
            val bitmap = if (Build.VERSION.SDK_INT >= 28) {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    val width = info.size.width.coerceAtLeast(1)
                    val height = info.size.height.coerceAtLeast(1)
                    val scale = minOf(1f, 2200f / maxOf(width, height))
                    decoder.setTargetSize(
                        (width * scale).toInt().coerceAtLeast(1),
                        (height * scale).toInt().coerceAtLeast(1)
                    )
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                // A bounds-only decode deliberately returns no Bitmap on Android 8/8.1.
                (context.contentResolver.openInputStream(uri) ?: error("Unable to read selected image")).use {
                    BitmapFactory.decodeStream(it, null, bounds)
                }
                require(bounds.outWidth > 0 && bounds.outHeight > 0) { "Unsupported image" }
                var sampleSize = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sampleSize > 2200) sampleSize *= 2
                val options = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    ?: error("Unable to decode selected image")
            }
            try {
                destination.writeAtomicBytes { output ->
                    check(bitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)) {
                        "Unable to save selected image"
                    }
                }
            } finally {
                bitmap.recycle()
            }
            destination
        }.getOrNull()
    }

    fun importLogo(reportId: String, uri: Uri): File? {
        requireSafeId(reportId)
        return runCatching {
            val directory = File(reportsDirectory(), reportId).apply { mkdirs() }
            val extension = when (context.contentResolver.getType(uri)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
            val destination = File(directory, "logo.${extension}")
            val input = context.contentResolver.openInputStream(uri) ?: error("Unable to open selected logo")
            input.use {
                destination.writeAtomicBytes { output -> it.copyTo(output) }
            }
            destination
        }.getOrNull()
    }

    fun deletePhoto(path: String) {
        runCatching {
            val file = File(path).canonicalFile
            val root = reportsDirectory().canonicalFile
            require(file.path.startsWith(root.path + File.separator) && file.parentFile?.name == "photos")
            file.delete()
        }
    }
}

private fun requireSafeId(id: String) { require(id.matches(Regex("[a-zA-Z0-9_-]{1,128}"))) }

private fun File.writeAtomicText(value: String) {
    val atomic = android.util.AtomicFile(this)
    val stream = atomic.startWrite()
    try {
        stream.write(value.toByteArray(Charsets.UTF_8))
        atomic.finishWrite(stream)
    } catch (error: Throwable) {
        atomic.failWrite(stream)
        throw error
    }
}

private fun File.readAtomicText(): String = android.util.AtomicFile(this).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }

private fun File.writeAtomicBytes(write: (java.io.OutputStream) -> Unit) {
    val atomic = android.util.AtomicFile(this)
    val stream = atomic.startWrite()
    try {
        write(stream)
        atomic.finishWrite(stream)
    } catch (error: Throwable) {
        atomic.failWrite(stream)
        throw error
    }
}

private fun File.atomicJsonFiles(): List<File> = listFiles().orEmpty()
    .filter { it.isFile && (it.name.endsWith(".json") || it.name.endsWith(".json.bak")) }
    .map { File(this, it.name.removeSuffix(".bak")) }.distinctBy { it.name }
