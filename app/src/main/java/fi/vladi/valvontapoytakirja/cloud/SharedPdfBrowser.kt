package fi.vladi.valvontapoytakirja.cloud

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.PremiumAccess
import fi.vladi.valvontapoytakirja.R
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class SharedPdfEntry(val uri: Uri, val name: String, val directory: Boolean)

// Query the selected SAF tree directly. DocumentFile.listFiles can swallow provider
// errors and return an empty array, and per-child metadata queries are unreliable.
internal suspend fun readSharedPdfChildren(context: Context, tree: Uri, folder: Uri): List<SharedPdfEntry> {
    val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getDocumentId(folder))
    val columns = arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID,
        DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE)
    repeat(5) { attempt ->
        PremiumAccess.requireCloud()
        val result = context.contentResolver.query(children, columns, null, null, null)?.use { cursor ->
            val rows = mutableListOf<SharedPdfEntry>()
            val idIndex = cursor.getColumnIndexOrThrow(columns[0])
            val nameIndex = cursor.getColumnIndexOrThrow(columns[1])
            val mimeIndex = cursor.getColumnIndexOrThrow(columns[2])
            while (cursor.moveToNext()) {
                val id = cursor.getString(idIndex) ?: continue
                val name = cursor.getString(nameIndex) ?: continue

                val mime = cursor.getString(mimeIndex)
                val directory = mime == DocumentsContract.Document.MIME_TYPE_DIR
                if (id.isNotBlank() && isSharedPdfRow(name, mime)) {
                    rows += SharedPdfEntry(DocumentsContract.buildDocumentUriUsingTree(tree, id), name, directory)
                }
            }
            if (cursor.extras.getBoolean(DocumentsContract.EXTRA_LOADING, false)) null
            else rows.sortedWith(compareBy<SharedPdfEntry> { !it.directory }.thenBy { it.name.lowercase(java.util.Locale.ROOT) })
        }
        if (result != null) return result
        if (attempt < 4) delay(700)
    }
    error("Shared folder listing unavailable")
}

private fun browserLabels(language: String): List<String> = when (language.substringBefore('-')) {
    "ru" -> listOf("В этой папке пока нет PDF. Создайте и экспортируйте отчёт, затем выполните синхронизацию.", "Обновить", "Не удалось прочитать папку или открыть PDF. Проверьте подключение и доступ.")
    "fi" -> listOf("Kansiossa ei vielä ole PDF-tiedostoja. Luo ja vie raportti ja synkronoi sitten.", "Päivitä", "Kansiota tai PDF-tiedostoa ei voitu avata. Tarkista yhteys ja käyttöoikeudet.")
    "sv" -> listOf("Det finns inga PDF-filer i mappen ännu. Skapa och exportera en rapport och synkronisera sedan.", "Uppdatera", "Mappen eller PDF-filen kunde inte öppnas. Kontrollera anslutning och behörighet.")
    "nb", "no" -> listOf("Ingen PDF-filer i mappen ennå. Opprett og eksporter en rapport, og synkroniser deretter.", "Oppdater", "Kunne ikke åpne mappen eller PDF-filen. Kontroller tilkobling og tilgang.")
    "da" -> listOf("Der er endnu ingen PDF-filer i mappen. Opret og eksportér en rapport, og synkronisér derefter.", "Opdater", "Mappen eller PDF-filen kunne ikke åbnes. Kontrollér forbindelse og adgang.")
    "et" -> listOf("Kaustas pole veel PDF-faile. Loo ja ekspordi aruanne ning seejärel sünkrooni.", "Värskenda", "Kausta või PDF-faili ei saanud avada. Kontrolli ühendust ja juurdepääsu.")
    "lv" -> listOf("Mapē vēl nav PDF failu. Izveidojiet un eksportējiet pārskatu, pēc tam sinhronizējiet.", "Atsvaidzināt", "Neizdevās atvērt mapi vai PDF failu. Pārbaudiet savienojumu un piekļuvi.")
    "lt" -> listOf("Aplanke dar nėra PDF failų. Sukurkite ir eksportuokite ataskaitą, tada sinchronizuokite.", "Atnaujinti", "Nepavyko atidaryti aplanko arba PDF failo. Patikrinkite ryšį ir prieigą.")
    "fr" -> listOf("Aucun PDF dans ce dossier. Créez et exportez un rapport, puis synchronisez.", "Actualiser", "Impossible d’ouvrir le dossier ou le PDF. Vérifiez la connexion et les droits d’accès.")
    "es" -> listOf("Aún no hay PDF en esta carpeta. Cree y exporte un informe y después sincronice.", "Actualizar", "No se pudo abrir la carpeta o el PDF. Compruebe la conexión y los permisos.")
    "it" -> listOf("Non ci sono ancora PDF nella cartella. Crea ed esporta un rapporto, poi sincronizza.", "Aggiorna", "Impossibile aprire la cartella o il PDF. Controlla la connessione e i permessi.")
    "de" -> listOf("Dieser Ordner enthält noch keine PDFs. Erstellen und exportieren Sie einen Bericht und synchronisieren Sie anschließend.", "Aktualisieren", "Ordner oder PDF konnte nicht geöffnet werden. Prüfen Sie Verbindung und Zugriff.")
    "pl" -> listOf("W folderze nie ma jeszcze PDF-ów. Utwórz i wyeksportuj raport, a następnie zsynchronizuj.", "Odśwież", "Nie można otworzyć folderu lub PDF. Sprawdź połączenie i uprawnienia.")
    "pt" -> listOf("Ainda não há PDF nesta pasta. Crie e exporte um relatório e depois sincronize.", "Atualizar", "Não foi possível abrir a pasta ou o PDF. Verifique a ligação e as permissões.")
    "cs" -> listOf("V této složce zatím nejsou žádná PDF. Vytvořte a exportujte protokol a poté synchronizujte.", "Obnovit", "Složku nebo PDF nelze otevřít. Zkontrolujte připojení a oprávnění.")
    "ro" -> listOf("Nu există încă PDF-uri în acest dosar. Creați și exportați un raport, apoi sincronizați.", "Reîmprospătați", "Dosarul sau PDF-ul nu a putut fi deschis. Verificați conexiunea și permisiunile.")
    "hu" -> listOf("A mappában még nincs PDF. Hozzon létre és exportáljon jegyzőkönyvet, majd szinkronizáljon.", "Frissítés", "A mappa vagy PDF nem nyitható meg. Ellenőrizze a kapcsolatot és a jogosultságokat.")
    "el" -> listOf("Δεν υπάρχουν ακόμη PDF στον φάκελο. Δημιουργήστε και εξαγάγετε έκθεση και μετά συγχρονίστε.", "Ανανέωση", "Δεν ήταν δυνατό το άνοιγμα του φακέλου ή του PDF. Ελέγξτε σύνδεση και δικαιώματα.")
    "sk" -> listOf("V tomto priečinku ešte nie sú PDF. Vytvorte a exportujte protokol a potom synchronizujte.", "Obnoviť", "Priečinok alebo PDF nemožno otvoriť. Skontrolujte pripojenie a oprávnenia.")
    "bg" -> listOf("В папката още няма PDF файлове. Създайте и експортирайте протокол, след което синхронизирайте.", "Обновяване", "Папката или PDF файлът не могат да бъдат отворени. Проверете връзката и разрешенията.")
    "hr" -> listOf("U ovoj mapi još nema PDF-ova. Izradite i izvezite izvještaj pa sinkronizirajte.", "Osvježi", "Nije moguće otvoriti mapu ili PDF. Provjerite vezu i dopuštenja.")
    "sl" -> listOf("V tej mapi še ni PDF-jev. Ustvarite in izvozite poročilo ter nato sinhronizirajte.", "Osveži", "Mape ali PDF-ja ni mogoče odpreti. Preverite povezavo in dovoljenja.")
    "uk" -> listOf("У папці ще немає PDF. Створіть і експортуйте звіт, а потім синхронізуйте.", "Оновити", "Не вдалося відкрити папку або PDF. Перевірте з’єднання й дозволи.")
    "is" -> listOf("Engin PDF eru enn í möppunni. Búðu til og flyttu út skýrslu og samstilltu síðan.", "Endurnýja", "Ekki tókst að opna möppuna eða PDF. Athugaðu tengingu og aðgangsheimildir.")
    else -> listOf("There are no PDFs in this folder yet. Create and export a report, then synchronize.", "Refresh", "Unable to open the folder or PDF. Check your connection and access.")
}

private val suiteLabels = mapOf(
    "en" to listOf("Shared PDFs", "Publish PDF", "Open", "Save a copy", "Share", "PDF published", "Copy saved"),
    "fi" to listOf("Yhteiset PDF:t", "Julkaise PDF", "Avaa", "Tallenna kopio", "Jaa", "PDF julkaistu", "Kopio tallennettu"),
    "ru" to listOf("Общие PDF", "Опубликовать PDF", "Открыть", "Сохранить копию", "Поделиться", "PDF опубликован", "Копия сохранена"),
    "et" to listOf("Ühised PDF-id", "Avalda PDF", "Ava", "Salvesta koopia", "Jaga", "PDF avaldatud", "Koopia salvestatud"),
    "sv" to listOf("Delade PDF-filer", "Publicera PDF", "Öppna", "Spara en kopia", "Dela", "PDF publicerad", "Kopia sparad"),
    "nb" to listOf("Delte PDF-filer", "Publiser PDF", "Åpne", "Lagre en kopi", "Del", "PDF publisert", "Kopi lagret"),
    "da" to listOf("Delte PDF-filer", "Udgiv PDF", "Åbn", "Gem en kopi", "Del", "PDF udgivet", "Kopi gemt"),
    "de" to listOf("Geteilte PDFs", "PDF veröffentlichen", "Öffnen", "Kopie speichern", "Teilen", "PDF veröffentlicht", "Kopie gespeichert"),
    "fr" to listOf("PDF partagés", "Publier le PDF", "Ouvrir", "Enregistrer une copie", "Partager", "PDF publié", "Copie enregistrée"),
    "es" to listOf("PDF compartidos", "Publicar PDF", "Abrir", "Guardar una copia", "Compartir", "PDF publicado", "Copia guardada"),
    "it" to listOf("PDF condivisi", "Pubblica PDF", "Apri", "Salva una copia", "Condividi", "PDF pubblicato", "Copia salvata"),
    "pl" to listOf("Udostępnione PDF-y", "Opublikuj PDF", "Otwórz", "Zapisz kopię", "Udostępnij", "PDF opublikowany", "Kopia zapisana"),
    "lt" to listOf("Bendrinami PDF", "Paskelbti PDF", "Atidaryti", "Išsaugoti kopiją", "Bendrinti", "PDF paskelbtas", "Kopija išsaugota"),
    "lv" to listOf("Koplietotie PDF", "Publicēt PDF", "Atvērt", "Saglabāt kopiju", "Kopīgot", "PDF publicēts", "Kopija saglabāta"),
    "nl" to listOf("Gedeelde pdf’s", "Pdf publiceren", "Openen", "Kopie opslaan", "Delen", "Pdf gepubliceerd", "Kopie opgeslagen"),
    "pt" to listOf("PDF partilhados", "Publicar PDF", "Abrir", "Guardar uma cópia", "Partilhar", "PDF publicado", "Cópia guardada"),
    "cs" to listOf("Sdílené soubory PDF", "Publikovat PDF", "Otevřít", "Uložit kopii", "Sdílet", "PDF publikováno", "Kopie uložena"),
    "sk" to listOf("Zdieľané súbory PDF", "Publikovať PDF", "Otvoriť", "Uložiť kópiu", "Zdieľať", "PDF publikované", "Kópia uložená"),
    "hu" to listOf("Megosztott PDF-ek", "PDF közzététele", "Megnyitás", "Másolat mentése", "Megosztás", "PDF közzétéve", "Másolat mentve"),
    "ro" to listOf("PDF-uri partajate", "Publică PDF", "Deschide", "Salvează o copie", "Distribuie", "PDF publicat", "Copie salvată"),
    "bg" to listOf("Споделени PDF файлове", "Публикувай PDF", "Отвори", "Запази копие", "Сподели", "PDF е публикуван", "Копието е запазено"),
    "hr" to listOf("Dijeljeni PDF-ovi", "Objavi PDF", "Otvori", "Spremi kopiju", "Podijeli", "PDF objavljen", "Kopija spremljena"),
    "sl" to listOf("PDF-ji v skupni rabi", "Objavi PDF", "Odpri", "Shrani kopijo", "Deli", "PDF objavljen", "Kopija shranjena"),
    "el" to listOf("Κοινόχρηστα PDF", "Δημοσίευση PDF", "Άνοιγμα", "Αποθήκευση αντιγράφου", "Κοινοποίηση", "Το PDF δημοσιεύτηκε", "Το αντίγραφο αποθηκεύτηκε"),
    "uk" to listOf("Спільні PDF", "Опублікувати PDF", "Відкрити", "Зберегти копію", "Поділитися", "PDF опубліковано", "Копію збережено"),
    "is" to listOf("Sameiginleg PDF-skjöl", "Birta PDF", "Opna", "Vista afrit", "Deila", "PDF birt", "Afrit vistað"),
)

@Composable
internal fun SharedPdfBrowser(tree: Uri, uid: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val language = AppLanguage.selected(context).substringBefore('-')
    val labels = browserLabels(language)
    val wording = suiteLabels[if (language == "no") "nb" else language] ?: suiteLabels.getValue("en")
    val access = remember(context, tree, uid) { SuitePdfAccess(context, tree, uid) }
    val scope = rememberCoroutineScope()
    var trail by remember(tree, uid) { mutableStateOf<List<SharedPdfEntry>>(emptyList()) }
    var entries by remember(tree, uid) { mutableStateOf<List<SharedPdfEntry>>(emptyList()) }
    var selected by remember(tree, uid) { mutableStateOf<SharedPdfEntry?>(null) }
    var loading by remember(tree, uid) { mutableStateOf(true) }
    var busy by remember(tree, uid) { mutableStateOf(false) }
    var failed by remember(tree, uid) { mutableStateOf(false) }
    var status by remember(tree, uid) { mutableStateOf<String?>(null) }
    var refresh by remember(tree, uid) { mutableStateOf(0) }

    fun runOperation(operation: suspend () -> String) {
        if (busy) return
        busy = true
        failed = false
        status = null
        scope.launch {
            try { status = withContext(Dispatchers.IO) { operation() } }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                android.util.Log.w("SharedPdfBrowser", "Shared PDF operation failed", e)
                failed = true
            } finally { busy = false }
        }
    }

    val publish = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { source ->
        if (source != null) runOperation {
            val name = publishSuitePdf(context, tree, source, access)
            withContext(Dispatchers.Main) { refresh++ }
            "${wording[5]}: $name"
        }
    }

    val save = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { destination ->
        val source = selected?.uri
        if (destination != null && source != null) runOperation {
            saveSuitePdf(context, source, destination, access)
            wording[6]
        }
    }

    fun startFileAction(file: SharedPdfEntry, share: Boolean) {
        try {
            access.check()
            val intent = if (share) Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, file.uri)
            } else Intent(Intent.ACTION_VIEW).setDataAndType(file.uri, "application/pdf")
            intent.clipData = ClipData.newRawUri(file.name, file.uri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(if (share) Intent.createChooser(intent, null) else intent)
        } catch (_: Exception) { failed = true }
    }

    LaunchedEffect(tree, uid, trail, refresh) {
        loading = true
        failed = false
        entries = emptyList()
        try {
            entries = withContext(Dispatchers.IO) {
                access.check()
                readSharedPdfChildren(context, tree, trail.lastOrNull()?.uri ?: selectedPdfRoot(tree)).also { access.check() }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            failed = true
        } finally { loading = false }
    }

    fun back() {
        if (busy) return
        failed = false
        status = null
        if (selected != null) selected = null
        else if (trail.isNotEmpty()) trail = trail.dropLast(1)
        else onDismiss()
    }

    AlertDialog(
        onDismissRequest = { back() },
        title = { Text(selected?.name ?: trail.lastOrNull()?.name ?: wording[0]) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (trail.size > 1) Text(trail.joinToString(" / ") { it.name }, style = MaterialTheme.typography.bodySmall)
                if (failed) Text(labels[2], color = MaterialTheme.colorScheme.error)
                status?.let { Text(it) }
                if (busy || loading) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(Modifier.size(24.dp))
                        Text(stringResource(R.string.cloud_processing))
                    }
                }
                val file = selected
                if (file != null) {
                    OutlinedButton(enabled = !busy, onClick = { startFileAction(file, false) }) { Text(wording[2]) }
                    OutlinedButton(enabled = !busy, onClick = {
                        try {
                            access.check()
                            save.launch(if (file.name.endsWith(".pdf", true)) file.name else "${file.name}.pdf")
                        } catch (_: Exception) { failed = true }
                    }) { Text(wording[3]) }
                    OutlinedButton(enabled = !busy, onClick = { startFileAction(file, true) }) { Text(wording[4]) }
                } else {
                    if (!loading && !failed && entries.isEmpty()) Text("—")
                    entries.forEach { child ->
                        OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !busy, onClick = {
                            status = null
                            if (child.directory) trail = trail + child else selected = child
                        }) { Text((if (child.directory) "📁 " else "PDF · ") + child.name) }
                    }
                    TextButton(enabled = !busy && !loading, onClick = {
                        try {
                            access.check(true)
                            publish.launch(arrayOf("application/pdf"))
                        } catch (_: Exception) { failed = true }
                    }) { Text(wording[1]) }
                    TextButton(enabled = !busy && !loading, onClick = { refresh++ }) { Text(labels[1]) }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = { back() }) { Text(stringResource(R.string.cloud_back)) }
        }
    )
}
