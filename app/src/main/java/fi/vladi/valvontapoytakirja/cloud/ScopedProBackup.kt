package fi.vladi.valvontapoytakirja.cloud

import android.content.Context
import fi.vladi.tarkastuspoytakirja.ClientObjectScope
import fi.vladi.tarkastuspoytakirja.plans.ReportPlanPage
import fi.vladi.tarkastuspoytakirja.plans.selectedPlanPages
import fi.vladi.valvontapoytakirja.*
import java.io.File
import java.security.MessageDigest
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

internal const val PRO_GROUP_INDEX = "TARKASTUSPRO_GROUP.json"
private val groupIndex = PRO_GROUP_INDEX
private val safeComponent = Regex("[A-Za-z0-9._-]{1,160}")
private fun String.safe() = also { require(safeComponent.matches(it) && it != "." && it != "..") }

@Serializable
internal data class GroupRecord(val root: String, val id: String)

@Serializable
internal data class GroupIndex(val records: List<GroupRecord>, val paths: List<String>)

private fun fileKey(id:String): String = MessageDigest.getInstance("SHA-256").digest(id.toByteArray())
    .joinToString("") { "%02x".format(it.toInt() and 255) }

/** Collect explicitly selected reports and only their required personal assets. */
internal fun stageProBackupGroup(context:Context, destination:File, scope:ClientObjectScope) {
    require(!scope.all)
    val source=context.filesDir.canonicalFile
    val matches=loadProCollectionItems(context, fi.vladi.tarkastuspoytakirja.AppLanguage.selected(context))
        .filter { scope.contains(it.clientObjectRow()) }
    require(matches.isNotEmpty()) { "No reports remain in this group" }
    val refs=mutableListOf<GroupRecord>()
    val paths=linkedSetOf<String>()
    fun snapshot(path:String, required:Boolean=true) {
        if(path.isBlank()) return
        val raw=File(path).let{if(it.isAbsolute)it else File(source,path)}
        val file=raw.canonicalFile
        val relativeName=runCatching { raw.relativeTo(context.filesDir.absoluteFile).invariantSeparatorsPath }.getOrNull()
        val relativeCanonical=file.relativeTo(source).invariantSeparatorsPath
        require(file.path.startsWith(source.path+File.separator) &&
            (raw.absoluteFile==file || relativeName==relativeCanonical)) { "Invalid attachment path" }
        if(!file.isFile) { require(!required) { "A report attachment is missing" }; return }
        val relative=file.relativeTo(source).invariantSeparatorsPath
        if(paths.add(relative)) file.copyTo(File(destination,relative).also{it.parentFile?.mkdirs()})
    }
    fun plans(root:String,id:String,pages:List<ReportPlanPage>) {
        pages.forEach { page ->
            require(page.valid()) { "Invalid plan page" }
            snapshot("$root/$id/plans/${page.snapshotName.safe()}")
            if(page.annotatedSnapshotName.isNotBlank()) snapshot("$root/$id/plans/${requireNotNull(page.annotationName()).safe()}")
        }
    }
    fun registered(clientId:String, siteId:String) {
        if(clientId.isNotBlank()) snapshot("customers/${clientId.safe()}.json",required=false)
        if(siteId.isBlank()) return
        val relative="customer_sites/${siteId.safe()}.json"
        val saved=File(source,relative)
        if(!saved.isFile) return // A deleted object has no owned source plan directory to include.
        val site=Json{ignoreUnknownKeys=true}.decodeFromString(
            fi.vladi.valvontapoytakirja.model.CustomerSite.serializer(), saved.readText())
        require(site.id==siteId && site.customerId==clientId && clientId.isNotBlank()) {
            "The saved object belongs to a different or unspecified client. Use a full backup."
        }
        snapshot(relative)
        val root=File(source,"site_plans/${siteId.safe()}")
        root.listFiles()?.filter { it.isFile && !it.name.endsWith(".pending") && !it.name.endsWith(".new") }
            ?.forEach { snapshot(it.absolutePath) }
    }
    val settings=fi.vladi.valvontapoytakirja.data.ReportRepository(context).loadSettings()
    val inspectors=fi.vladi.valvontapoytakirja.data.ReportRepository(context).listInspectors()
    val store=CustomStore(context)
    val sourceCustom=store.load().documents.associateBy { it.id }
    for(item in matches) when {
        item.valvonta!=null -> item.valvonta.let { report ->
            val id=report.id.safe()
            refs+=GroupRecord("reports",id)
            snapshot("reports/$id.json")
            registered(report.customerId,report.siteId)
            report.photos.forEach { snapshot(it.filePath) }
            snapshot(report.logoPath);snapshot(report.signatureImagePath)
            plans("reports",id,report.planPages)
        }
        item.freeform!=null -> item.freeform.let { report ->
            val id=report.id.safe()
            refs+=GroupRecord("tarkastus_reports",id)
            snapshot("tarkastus_reports/$id.json")
            registered(report.customerId,report.siteId)
            report.observations.forEach { row -> row.photos.forEach { snapshot(it.filePath);snapshot(it.annotatedPath) } }
            snapshot(report.logoPath);snapshot(report.signatureImagePath)
            plans("tarkastus_reports",id,report.selectedPlanPages())
        }
        item.custom!=null -> requireNotNull(sourceCustom[item.custom.id]).let { report ->
            val id=report.id.safe()
            refs+=GroupRecord("custom_reports",id)
            snapshot("custom_reports/records/d-${fileKey(id)}.json")
            registered(report.customerId,report.siteId)
            report.attachments.values.flatten().distinct().forEach { snapshot(store.image(it).absolutePath) }
            plans("custom_reports",id,report.planPages)
            val chosen=inspectors.firstOrNull{ it.id==report.inspectorId }
            if(chosen!=null){
                snapshot("inspectors/${chosen.id.safe()}.json")
                snapshot(chosen.signatureImagePath)
            }
            // Specialized editors depend on the matched identity's imported signature.
            snapshot(proReportInspector(report,settings,inspectors).imagePath)
        }
    }
    val index=GroupIndex(refs.distinct(),paths.sorted())
    File(destination,groupIndex).writeText(Json.encodeToString(GroupIndex.serializer(),index))
    validateProBackupGroup(destination)
}

internal fun validateProBackupGroup(source:File) {
    val index=Json.decodeFromString(GroupIndex.serializer(),File(source,groupIndex).readText())
    val refs=index.records.onEach { record -> record.id.safe() }.toSet()
    require(refs.isNotEmpty() && refs.size==index.records.size)
    val expectedRecords=refs.map { record -> when(record.root) {
        "reports","tarkastus_reports" -> "${record.root}/${record.id}.json"
        "custom_reports" -> "custom_reports/records/d-${fileKey(record.id)}.json"
        else -> error("Invalid backup record")
    } }.toSet()
    val json=Json { ignoreUnknownKeys=true }
    val actual=source.walkTopDown().filter(File::isFile).map{it.relativeTo(source).invariantSeparatorsPath}
        .filter { it!=groupIndex }.toSet()
    require(actual==index.paths.toSet() && expectedRecords.all(actual::contains)) { "Incomplete group backup" }
    actual.forEach { path ->
        val parts=path.split('/').onEach { it.safe() }
        val allowed=path in expectedRecords || when(parts.first()) {
            "customers","customer_sites" -> parts.size==2 && parts.last().endsWith(".json")
            "site_plans" -> parts.size==3
            "settings" -> parts.size==2 && parts.last().substringAfterLast('.').lowercase() in setOf("png","jpg","jpeg","webp")
            "inspectors" -> (parts.size==2 && parts.last().endsWith(".json")) ||
                (parts.size==3 && parts[1]=="signatures" && parts.last().substringAfterLast('.').lowercase() in setOf("png","jpg","jpeg","webp"))
            "custom_reports" -> (parts.size==2 && parts.last().matches(Regex("[0-9a-fA-F-]{36}\\.(image|png)"))) ||
                (parts.size==4 && parts[2]=="plans" && GroupRecord(parts[0],parts[1]) in refs)
            "reports","tarkastus_reports" -> parts.size>=3 && GroupRecord(parts[0],parts[1]) in refs
            else -> false
        }
        require(allowed) { "Non-report data in a group backup" }
    }
    fun requirePath(raw:String,record:GroupRecord) {
        if(raw.isBlank()) return
        val relative=if(raw.startsWith('/'))raw.substringAfterLast("/files/","") else raw
        val candidates=listOf(relative,"${record.root}/${record.id}/$relative","${record.root}/${record.id}/photos/$relative")
        require(relative.isNotBlank() && candidates.any(actual::contains)) { "A group attachment is missing" }
    }
    fun requirePlans(pages:List<ReportPlanPage>,record:GroupRecord){
        pages.forEach{page->
            require(page.valid())
            requirePath("${record.root}/${record.id}/plans/${page.snapshotName}",record)
            page.annotatedSnapshotName.takeIf{it.isNotBlank()}?.let{
                requirePath("${record.root}/${record.id}/plans/${requireNotNull(page.annotationName())}",record)
            }
        }
    }
    refs.forEach{record->
        when(record.root){
            "reports"->{
                val report=json.decodeFromString(fi.vladi.valvontapoytakirja.model.InspectionReport.serializer(),File(source,"reports/${record.id}.json").readText())
                require(report.id==record.id)
                requirePath(report.logoPath,record);requirePath(report.signatureImagePath,record)
                report.photos.forEach{requirePath(it.filePath,record)}
                requirePlans(report.planPages,record)
            }
            "tarkastus_reports"->{
                val report=json.decodeFromString(fi.vladi.tarkastuspoytakirja.model.InspectionReport.serializer(),File(source,"tarkastus_reports/${record.id}.json").readText())
                require(report.id==record.id && report.reportType=="freeform")
                requirePath(report.logoPath,record);requirePath(report.signatureImagePath,record)
                report.observations.forEach{row->row.photos.forEach{requirePath(it.filePath,record);requirePath(it.annotatedPath,record)}}
                requirePlans(report.selectedPlanPages(),record)
            }
            "custom_reports"->{
                val report=json.decodeFromString(CustomDocument.serializer(),File(source,"custom_reports/records/d-${fileKey(record.id)}.json").readText())
                require(report.id==record.id && (isFireDocument(report) || isMoistureReport(report)))
                report.attachments.values.flatten().forEach{requirePath("custom_reports/${it.safe()}",record)}
                requirePlans(report.planPages,record)
            }
        }
    }

}

/** Merge into a private, disposable stage. Never overwrite conflicting data or revive deleted custom records. */
internal fun mergeProBackupGroup(extracted:File,current:File,merged:File) {
    validateProBackupGroup(extracted)
    require(merged.isDirectory && merged.list().orEmpty().isEmpty())
    current.walkTopDown().onFail{_,e->throw e}.filter{it!=current}.forEach { from ->
        require(from.canonicalFile==from.absoluteFile) { "Invalid local path" }
        val to=File(merged,from.relativeTo(current).invariantSeparatorsPath)
        if(from.isDirectory) check(to.isDirectory || to.mkdirs())
        else if(from.isFile) from.copyTo(to.also{it.parentFile?.mkdirs()})
    }
    // Ensure an old local library.json is imported before adding per-record documents.
    val customRoot=File(merged,"custom_reports")
    val hasCustom=File(extracted,"custom_reports/records").isDirectory
    if(hasCustom)CustomStore(customRoot).load()
    extracted.walkTopDown().filter(File::isFile).forEach { from ->
        val path=from.relativeTo(extracted).invariantSeparatorsPath
        if(path==groupIndex)return@forEach
        val to=File(merged,path)
        require(!File(to.path+".deleted").exists() && !File(to.path+".bak").exists()) { "Local report needs recovery" }
        if(to.exists()) require(to.isFile && sameBackupFile(to,from)) { "A group report or asset conflicts with the local copy" }
        else from.copyTo(to.also{it.parentFile?.mkdirs()})
    }
}

private fun sameBackupFile(a:File,b:File):Boolean {
    if(a.length()!=b.length()) return false
    return a.inputStream().buffered().use { left -> b.inputStream().buffered().use { right ->
        val x=ByteArray(8192);val y=ByteArray(8192)
        while(true) {
            val n=left.read(x)
            val m=right.read(y)
            if(n!=m || (0 until n).any { x[it]!=y[it] })return false
            if(n<0)return true
        }
        @Suppress("UNREACHABLE_CODE")
        false
    } }
}
