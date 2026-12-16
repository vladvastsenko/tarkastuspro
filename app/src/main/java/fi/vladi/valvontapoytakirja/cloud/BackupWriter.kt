package fi.vladi.valvontapoytakirja.cloud
import java.io.*
import java.util.zip.*
internal enum class ProBackupKind(val marker: String) {
    FULL("TARKASTUSPRO_BACKUP_V1"), GROUP("TARKASTUSPRO_GROUP_V1")
}
internal fun writeBackupArchive(root: File, tempZip: File, maxEntries: Int = 20000,
    maxBytes: Long = 2L * 1024 * 1024 * 1024, kind: ProBackupKind = ProBackupKind.FULL) {
            ZipOutputStream(BufferedOutputStream(FileOutputStream(tempZip))).use { zip ->
                zip.putNextEntry(ZipEntry("TARKASTUSPRO_BACKUP_INFO.txt"))
                zip.write((kind.marker + "\n").toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                var entries = 1
                var bytes = 0L
                root.walkTopDown()
                    .onFail { _, error -> throw error }
                    .filter { it.isFile && !it.name.endsWith(".pending") && !it.name.endsWith(".new") }
                    .forEach { file ->
                        val relative = file.relativeTo(root).invariantSeparatorsPath
                        require(relative.isNotBlank() && !relative.startsWith("../")) {
                            "Virheellinen tiedostopolku varmuuskopiossa."
                        }
                        require(++entries <= maxEntries)
                        require(file.canonicalPath.startsWith(root.canonicalPath + File.separator))
                        zip.putNextEntry(ZipEntry("files/$relative"))
                        FileInputStream(file).buffered().use { input ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            while (true) {
                                val n = input.read(buffer)
                                if (n < 0) break
                                bytes += n
                                require(bytes <= maxBytes) { "Backup exceeds restore limit" }
                                zip.write(buffer,0,n)
                            }
                        }
                        zip.closeEntry()
                    }
                check(entries > 1) { "Backup contains no data files" }
            }
}
