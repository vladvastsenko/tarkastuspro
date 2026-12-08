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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton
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
internal suspend fun readSharedPdfChildren(
    context: Context, tree: Uri, folder: Uri, includeAll: Boolean = false, insideCommon: Boolean = false,
): List<SharedPdfEntry> {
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
                if (id.isNotBlank() && (includeAll || isSharedPdfRow(name, mime, insideCommon))) {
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
    "ru" -> listOf("Обновить", "Не удалось прочитать папку или открыть PDF. Проверьте подключение и доступ.")
    "fi" -> listOf("Päivitä", "Kansiota tai PDF-tiedostoa ei voitu avata. Tarkista yhteys ja käyttöoikeudet.")
    "sv" -> listOf("Uppdatera", "Mappen eller PDF-filen kunde inte öppnas. Kontrollera anslutning och behörighet.")
    "nb", "no" -> listOf("Oppdater", "Kunne ikke åpne mappen eller PDF-filen. Kontroller tilkobling og tilgang.")
    "da" -> listOf("Opdater", "Mappen eller PDF-filen kunne ikke åbnes. Kontrollér forbindelse og adgang.")
    "et" -> listOf("Värskenda", "Kausta või PDF-faili ei saanud avada. Kontrolli ühendust ja juurdepääsu.")
    "lv" -> listOf("Atsvaidzināt", "Neizdevās atvērt mapi vai PDF failu. Pārbaudiet savienojumu un piekļuvi.")
    "lt" -> listOf("Atnaujinti", "Nepavyko atidaryti aplanko arba PDF failo. Patikrinkite ryšį ir prieigą.")
    "fr" -> listOf("Actualiser", "Impossible d’ouvrir le dossier ou le PDF. Vérifiez la connexion et les droits d’accès.")
    "es" -> listOf("Actualizar", "No se pudo abrir la carpeta o el PDF. Compruebe la conexión y los permisos.")
    "it" -> listOf("Aggiorna", "Impossibile aprire la cartella o il PDF. Controlla la connessione e i permessi.")
    "de" -> listOf("Aktualisieren", "Ordner oder PDF konnte nicht geöffnet werden. Prüfen Sie Verbindung und Zugriff.")
    "pl" -> listOf("Odśwież", "Nie można otworzyć folderu lub PDF. Sprawdź połączenie i uprawnienia.")
    "pt" -> listOf("Atualizar", "Não foi possível abrir a pasta ou o PDF. Verifique a ligação e as permissões.")
    "cs" -> listOf("Obnovit", "Složku nebo PDF nelze otevřít. Zkontrolujte připojení a oprávnění.")
    "ro" -> listOf("Reîmprospătați", "Dosarul sau PDF-ul nu a putut fi deschis. Verificați conexiunea și permisiunile.")
    "hu" -> listOf("Frissítés", "A mappa vagy PDF nem nyitható meg. Ellenőrizze a kapcsolatot és a jogosultságokat.")
    "el" -> listOf("Ανανέωση", "Δεν ήταν δυνατό το άνοιγμα του φακέλου ή του PDF. Ελέγξτε σύνδεση και δικαιώματα.")
    "sk" -> listOf("Obnoviť", "Priečinok alebo PDF nemožno otvoriť. Skontrolujte pripojenie a oprávnenia.")
    "bg" -> listOf("Обновяване", "Папката или PDF файлът не могат да бъдат отворени. Проверете връзката и разрешенията.")
    "hr" -> listOf("Osvježi", "Nije moguće otvoriti mapu ili PDF. Provjerite vezu i dopuštenja.")
    "sl" -> listOf("Osveži", "Mape ali PDF-ja ni mogoče odpreti. Preverite povezavo in dovoljenja.")
    "uk" -> listOf("Оновити", "Не вдалося відкрити папку або PDF. Перевірте з’єднання й дозволи.")
    "is" -> listOf("Endurnýja", "Ekki tókst að opna möppuna eða PDF. Athugaðu tengingu og aðgangsheimildir.")
    else -> listOf("Refresh", "Unable to open the folder or PDF. Check your connection and access.")
}

internal fun sharedPdfReadError(language: String): String = browserLabels(language)[1]

private val suiteLabels = mapOf(
    "en" to listOf("Shared PDFs", "Open", "Save a copy", "Share", "Copy saved"),
    "fi" to listOf("Yhteiset PDF:t", "Avaa", "Tallenna kopio", "Jaa", "Kopio tallennettu"),
    "ru" to listOf("Общие PDF", "Открыть", "Сохранить копию", "Поделиться", "Копия сохранена"),
    "et" to listOf("Ühised PDF-id", "Ava", "Salvesta koopia", "Jaga", "Koopia salvestatud"),
    "sv" to listOf("Delade PDF-filer", "Öppna", "Spara en kopia", "Dela", "Kopia sparad"),
    "nb" to listOf("Delte PDF-filer", "Åpne", "Lagre en kopi", "Del", "Kopi lagret"),
    "da" to listOf("Delte PDF-filer", "Åbn", "Gem en kopi", "Del", "Kopi gemt"),
    "de" to listOf("Geteilte PDFs", "Öffnen", "Kopie speichern", "Teilen", "Kopie gespeichert"),
    "fr" to listOf("PDF partagés", "Ouvrir", "Enregistrer une copie", "Partager", "Copie enregistrée"),
    "es" to listOf("PDF compartidos", "Abrir", "Guardar una copia", "Compartir", "Copia guardada"),
    "it" to listOf("PDF condivisi", "Apri", "Salva una copia", "Condividi", "Copia salvata"),
    "pl" to listOf("Udostępnione PDF-y", "Otwórz", "Zapisz kopię", "Udostępnij", "Kopia zapisana"),
    "lt" to listOf("Bendrinami PDF", "Atidaryti", "Išsaugoti kopiją", "Bendrinti", "Kopija išsaugota"),
    "lv" to listOf("Koplietotie PDF", "Atvērt", "Saglabāt kopiju", "Kopīgot", "Kopija saglabāta"),
    "nl" to listOf("Gedeelde pdf’s", "Openen", "Kopie opslaan", "Delen", "Kopie opgeslagen"),
    "pt" to listOf("PDF partilhados", "Abrir", "Guardar uma cópia", "Partilhar", "Cópia guardada"),
    "cs" to listOf("Sdílené soubory PDF", "Otevřít", "Uložit kopii", "Sdílet", "Kopie uložena"),
    "sk" to listOf("Zdieľané súbory PDF", "Otvoriť", "Uložiť kópiu", "Zdieľať", "Kópia uložená"),
    "hu" to listOf("Megosztott PDF-ek", "Megnyitás", "Másolat mentése", "Megosztás", "Másolat mentve"),
    "ro" to listOf("PDF-uri partajate", "Deschide", "Salvează o copie", "Distribuie", "Copie salvată"),
    "bg" to listOf("Споделени PDF файлове", "Отвори", "Запази копие", "Сподели", "Копието е запазено"),
    "hr" to listOf("Dijeljeni PDF-ovi", "Otvori", "Spremi kopiju", "Podijeli", "Kopija spremljena"),
    "sl" to listOf("PDF-ji v skupni rabi", "Odpri", "Shrani kopijo", "Deli", "Kopija shranjena"),
    "el" to listOf("Κοινόχρηστα PDF", "Άνοιγμα", "Αποθήκευση αντιγράφου", "Κοινοποίηση", "Το αντίγραφο αποθηκεύτηκε"),
    "uk" to listOf("Спільні PDF", "Відкрити", "Зберегти копію", "Поділитися", "Копію збережено"),
    "is" to listOf("Sameiginleg PDF-skjöl", "Opna", "Vista afrit", "Deila", "Afrit vistað"),
)

@Composable
internal fun SharedPdfBrowser(tree: Uri, uid: String, privateTree: Uri?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val language = AppLanguage.selected(context).substringBefore('-')
    val labels = browserLabels(language)
    val wording = sharedPdfWording(language)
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

    val save = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val destination = result.data?.data?.takeIf { result.resultCode == android.app.Activity.RESULT_OK }
        val source = selected?.uri
        if (destination != null && source != null) runOperation {
            saveSuitePdf(context, source, destination, access)
            wording[4]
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
                val blocked = privateTree?.takeIf { it.authority == tree.authority }
                    ?.let { runCatching { DocumentsContract.getTreeDocumentId(it) }.getOrNull() }
                readSharedPdfChildren(context, tree, trail.lastOrNull()?.uri ?: selectedPdfRoot(tree),
                    insideCommon = trail.firstOrNull()?.name == SUITE_PDF_FOLDER)
                    .filter { entry -> blocked == null || DocumentsContract.getDocumentId(entry.uri) != blocked }
                    .also { access.check() }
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

    SharedPdfPickerDialog(
        currentTitle = selected?.name ?: trail.lastOrNull()?.name,
        busy = busy,
        onBack = ::back,
    ) {
        if (trail.size > 1) Text(trail.joinToString(" / ") { it.name }, style = MaterialTheme.typography.bodySmall)
        if (failed) Text(labels[1], color = MaterialTheme.colorScheme.error)
        status?.let { Text(it) }
        if (busy || loading) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Text(stringResource(R.string.cloud_processing))
            }
        }
        val file = selected
        if (file != null) {
            OutlinedButton(enabled = !busy, onClick = { startFileAction(file, false) }) { Text(wording[1]) }
            OutlinedButton(enabled = !busy, onClick = {
                try {
                    access.check()
                    save.launch(Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_LOCAL_ONLY, true)
                        putExtra(Intent.EXTRA_TITLE,
                            if (file.name.endsWith(".pdf", true)) file.name else "${file.name}.pdf")
                    })
                } catch (_: Exception) { failed = true }
            }) { Text(wording[2]) }
            OutlinedButton(enabled = !busy, onClick = { startFileAction(file, true) }) { Text(wording[3]) }
        } else {
            if (!loading && !failed && entries.isEmpty()) Text(sharedPdfOnlyHint(language))
            SharedPdfPickerEntries(
                entries = entries,
                busy = busy,
                loading = loading,
                refreshLabel = labels[0],
                onEntry = { child ->
                    status = null
                    if (child.directory) trail = trail + child else selected = child
                },
                onRefresh = { refresh++ },
            )
        }
    }
}

/** Cloud-style framing shared by the folder list and the selected-file actions. */
@Composable
internal fun SharedPdfPickerDialog(
    currentTitle: String?,
    busy: Boolean,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    AlertDialog(
        onDismissRequest = onBack,
        title = { Text(currentTitle ?: "Tarkastus PDF") },
        text = {
            Column(
                Modifier.fillMaxWidth().heightIn(min = 100.dp, max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                content = content,
            )
        },
        confirmButton = {
            TextButton(enabled = !busy, onClick = onBack) { Text(stringResource(R.string.cloud_back)) }
        },
    )
}

@Composable
internal fun SharedPdfPickerEntries(
    entries: List<SharedPdfEntry>,
    busy: Boolean,
    loading: Boolean,
    refreshLabel: String,
    onEntry: (SharedPdfEntry) -> Unit,
    onRefresh: () -> Unit,
) {
    entries.forEach { child ->
        OutlinedButton(modifier = Modifier.fillMaxWidth(), enabled = !busy, onClick = { onEntry(child) }) {
            Text(
                text = (if (child.directory) "📁 " else "PDF · ") + child.name,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start,
            )
        }
    }
    TextButton(enabled = !busy && !loading, onClick = onRefresh) { Text(refreshLabel) }
}

internal fun sharedPdfWording(language: String): List<String> =
    suiteLabels[if (language == "no") "nb" else language] ?: suiteLabels.getValue("en")

private val sharedPdfHints = mapOf(
    "en" to "Choose a shared folder and open PDFs here. Upload finished PDFs from the Google Drive app.",
    "ru" to "Выберите общую папку и открывайте PDF здесь. Загружайте готовые PDF через приложение Google Drive.",
    "fi" to "Valitse jaettu kansio ja avaa PDF-tiedostot täällä. Lataa valmiit PDF-tiedostot Google Drive -sovelluksella.",
    "sv" to "Välj en delad mapp och öppna PDF-filer här. Ladda upp färdiga PDF-filer i Google Drive-appen.",
    "nb" to "Velg en delt mappe og åpne PDF-filer her. Last opp ferdige PDF-filer i Google Drive-appen.",
    "da" to "Vælg en delt mappe, og åbn PDF-filer her. Upload færdige PDF-filer i Google Drive-appen.",
    "et" to "Vali jagatud kaust ja ava PDF-id siin. Laadi valmis PDF-id üles Google Drive’i rakenduses.",
    "lv" to "Izvēlieties koplietotu mapi un atveriet PDF failus šeit. Augšupielādējiet gatavos PDF failus lietotnē Google Drive.",
    "lt" to "Pasirinkite bendrinamą aplanką ir atidarykite PDF failus čia. Baigtus PDF failus įkelkite „Google Drive“ programėlėje.",
    "fr" to "Choisissez un dossier partagé et ouvrez les PDF ici. Importez les PDF finalisés depuis l’application Google Drive.",
    "es" to "Elige una carpeta compartida y abre los PDF aquí. Sube los PDF terminados con la aplicación Google Drive.",
    "it" to "Scegli una cartella condivisa e apri qui i PDF. Carica i PDF definitivi dall’app Google Drive.",
    "de" to "Wählen Sie einen freigegebenen Ordner und öffnen Sie hier PDFs. Laden Sie fertige PDFs in der Google Drive App hoch.",
    "pl" to "Wybierz udostępniony folder i otwieraj tutaj PDF-y. Przesyłaj gotowe PDF-y za pomocą aplikacji Dysk Google.",
    "pt" to "Escolha uma pasta partilhada e abra aqui os PDF. Carregue os PDF finais através da aplicação Google Drive.",
    "cs" to "Vyberte sdílenou složku a otevírejte zde PDF. Hotové soubory PDF nahrávejte v aplikaci Disk Google.",
    "sk" to "Vyberte zdieľaný priečinok a otvárajte tu PDF. Hotové PDF nahrávajte v aplikácii Disk Google.",
    "hu" to "Válasszon megosztott mappát, és nyissa meg itt a PDF-eket. A kész PDF-eket a Google Drive alkalmazásban töltse fel.",
    "ro" to "Alege un dosar partajat și deschide aici PDF-urile. Încarcă PDF-urile finalizate din aplicația Google Drive.",
    "bg" to "Изберете споделена папка и отваряйте PDF файловете тук. Качвайте готовите PDF файлове в приложението Google Drive.",
    "hr" to "Odaberite dijeljenu mapu i ovdje otvarajte PDF-ove. Dovršene PDF-ove prenesite u aplikaciji Google disk.",
    "sl" to "Izberite mapo v skupni rabi in tukaj odpirajte PDF-je. Končne PDF-je naložite v aplikaciji Google Drive.",
    "el" to "Επιλέξτε κοινόχρηστο φάκελο και ανοίξτε εδώ τα PDF. Ανεβάστε τα τελικά PDF από την εφαρμογή Google Drive.",
    "uk" to "Виберіть спільну папку й відкривайте PDF тут. Завантажуйте готові PDF через застосунок Google Drive.",
    "is" to "Veldu samnýtta möppu og opnaðu PDF-skjöl hér. Hladdu fullbúnum PDF-skjölum upp í Google Drive appinu.",
    "nl" to "Kies een gedeelde map en open hier pdf’s. Upload definitieve pdf’s via de Google Drive-app.",
)

internal fun sharedPdfOnlyHint(language: String): String =
    sharedPdfHints[if (language == "no") "nb" else language.substringBefore('-')] ?: sharedPdfHints.getValue("en")
