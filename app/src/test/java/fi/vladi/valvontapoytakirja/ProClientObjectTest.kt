package fi.vladi.valvontapoytakirja

import fi.vladi.tarkastuspoytakirja.ClientObjectRow
import fi.vladi.tarkastuspoytakirja.ClientObjectScope
import fi.vladi.valvontapoytakirja.cloud.*
import fi.vladi.valvontapoytakirja.model.InspectionReport
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipFile
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ProClientObjectTest {
    @Test fun groupingUsesIdsAndNeverTurnsManualTextIntoARegisteredObject() {
        val a=ClientObjectRow("a","c","o","Same","Name")
        val b=a.copy(reportId="b",clientId="d")
        val c=a.copy(reportId="c",objectId="other")
        val manual=a.copy(reportId="manual",clientId="",objectId="")
        val unknown=manual.copy(reportId="unknown",client="")
        val group=ClientObjectScope(a.clientKey,a.objectKey)
        assertTrue(group.contains(a.copy(client="Renamed",site="Other label")))
        assertFalse(group.contains(b));assertFalse(group.contains(c));assertFalse(group.contains(manual))
        assertTrue(ClientObjectScope(a.clientKey).contains(c))
        assertNotEquals(manual.clientKey,unknown.clientKey)
        assertNotEquals(unknown.objectKey,unknown.copy(reportId="second").objectKey)
    }

    @Test fun groupMarkerRejectsLegacyReplacementAndMergeNeverDiscardsUnrelatedRecords() {
        val base=Files.createTempDirectory("pro-scope-test").toFile()
        try {
            val selected=File(base,"selected").apply{mkdirs()}
            val live=File(base,"live").apply{mkdirs()}
            val extracted=File(base,"extracted").apply{mkdirs()}
            val staging=File(base,"merged").apply{mkdirs()}
            val scopeIndex=GroupIndex(listOf(GroupRecord("reports","wanted")),listOf("reports/wanted.json","reports/wanted/photos/fixture.jpg"))
            fun file(root:File,path:String,data:String)=File(root,path).apply{parentFile?.mkdirs();writeText(data)}
            val report=InspectionReport(id="wanted",photos=listOf(fi.vladi.valvontapoytakirja.model.ReportPhoto(filePath="reports/wanted/photos/fixture.jpg")))
            file(selected,"reports/wanted.json",Json.encodeToString(InspectionReport.serializer(),report))
            file(selected,"reports/wanted/photos/fixture.jpg","synthetic fixture")
            file(selected,"TARKASTUSPRO_GROUP.json",Json.encodeToString(GroupIndex.serializer(),scopeIndex))
            file(live,"reports/other.json","unrelated local report")
            file(live,"app_settings.json","untouched settings")
            val zip=File(base,"group.zip")
            writeBackupArchive(selected,zip,kind=ProBackupKind.GROUP)
            ZipFile(zip).use{archive->
                val marker=archive.getInputStream(archive.getEntry("TARKASTUSPRO_BACKUP_INFO.txt")).bufferedReader().use{it.readText()}.trim()
                assertNotEquals("TARKASTUSPRO_BACKUP_V1",marker)
            }
            assertEquals(ProBackupKind.GROUP,extractBackup(zip.inputStream(),extracted))
            mergeProBackupGroup(extracted,live,staging)
            assertFalse(File(live,"reports/wanted.json").exists())
            assertEquals("unrelated local report",File(staging,"reports/other.json").readText())
            assertEquals("untouched settings",File(staging,"app_settings.json").readText())
            assertEquals("synthetic fixture",File(staging,"reports/wanted/photos/fixture.jpg").readText())
            assertFalse(File(staging,"TARKASTUSPRO_GROUP.json").exists())

            file(live,"reports/wanted.json","newer local report")
            val conflicting=File(base,"conflict").apply{mkdirs()}
            assertThrows(IllegalArgumentException::class.java){mergeProBackupGroup(extracted,live,conflicting)}
            assertEquals("newer local report",File(live,"reports/wanted.json").readText())
            File(extracted,"reports/wanted/photos/fixture.jpg").delete()
            assertThrows(IllegalArgumentException::class.java){validateProBackupGroup(extracted)}

            val oldZip=File(base,"old.zip")
            writeBackupArchive(live,oldZip)
            assertEquals(ProBackupKind.FULL,extractBackup(oldZip.inputStream(),File(base,"legacy").apply{mkdirs()}))
        } finally { base.deleteRecursively() }
    }
}
