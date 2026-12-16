package fi.vladi.valvontapoytakirja
import fi.vladi.tarkastuspoytakirja.SuiteButton as Button
import fi.vladi.tarkastuspoytakirja.SuiteOutlinedButton as OutlinedButton

import android.net.Uri
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.cloud.CloudBackupManager
import fi.vladi.valvontapoytakirja.cloud.isGoogleDriveBackupAuthority
import kotlinx.coroutines.*

internal fun localBackupLabels(language: String): List<String> = when(language) {
    "fi" -> listOf("Paikallinen varmuuskopio", "Tallenna ZIP", "Palauta ZIP", "Korvataanko nykyiset tiedot?", "Valmis", "Toiminto epäonnistui")
    "ru" -> listOf("Локальная резервная копия", "Сохранить ZIP", "Восстановить ZIP", "Заменить текущие данные приложения?", "Готово", "Ошибка операции")
    "sv" -> listOf("Lokal säkerhetskopia", "Spara ZIP", "Återställ ZIP", "Ersätta aktuella data?", "Klart", "Åtgärden misslyckades")
    "nb" -> listOf("Lokal sikkerhetskopi", "Lagre ZIP", "Gjenopprett ZIP", "Erstatte gjeldende data?", "Ferdig", "Operasjonen mislyktes")
    "da" -> listOf("Lokal sikkerhedskopi", "Gem ZIP", "Gendan ZIP", "Erstatte aktuelle data?", "Færdig", "Handlingen mislykkedes")
    "et" -> listOf("Kohalik varukoopia", "Salvesta ZIP", "Taasta ZIP", "Asendada praegused andmed?", "Valmis", "Toiming ebaõnnestus")
    "lv" -> listOf("Lokālā rezerves kopija", "Saglabāt ZIP", "Atjaunot ZIP", "Aizstāt pašreizējos datus?", "Pabeigts", "Darbība neizdevās")
    "lt" -> listOf("Vietinė atsarginė kopija", "Išsaugoti ZIP", "Atkurti ZIP", "Pakeisti dabartinius duomenis?", "Atlikta", "Veiksmas nepavyko")
    "fr" -> listOf("Sauvegarde locale", "Enregistrer ZIP", "Restaurer ZIP", "Remplacer les données actuelles ?", "Terminé", "Échec de l’opération")
    "es" -> listOf("Copia local", "Guardar ZIP", "Restaurar ZIP", "¿Reemplazar los datos actuales?", "Completado", "Error de operación")
    "it" -> listOf("Backup locale", "Salva ZIP", "Ripristina ZIP", "Sostituire i dati attuali?", "Completato", "Operazione non riuscita")
    "de" -> listOf("Lokale Sicherung", "ZIP speichern", "ZIP wiederherstellen", "Aktuelle Daten ersetzen?", "Fertig", "Vorgang fehlgeschlagen")
    "pl" -> listOf("Kopia lokalna", "Zapisz ZIP", "Przywróć ZIP", "Zastąpić bieżące dane?", "Gotowe", "Operacja nie powiodła się")
    "pt" -> listOf("Cópia de segurança local", "Guardar ZIP", "Restaurar ZIP", "Substituir os dados atuais da aplicação?", "Concluído", "Falha da operação")
    "cs" -> listOf("Místní záloha", "Uložit ZIP", "Obnovit ZIP", "Nahradit aktuální data aplikace?", "Dokončeno", "Operace se nezdařila")
    "ro" -> listOf("Copie de siguranță locală", "Salvați ZIP", "Restaurați ZIP", "Înlocuiți datele curente ale aplicației?", "Finalizat", "Operațiune eșuată")
    "hu" -> listOf("Helyi biztonsági mentés", "ZIP mentése", "ZIP visszaállítása", "Felülírja az alkalmazás jelenlegi adatait?", "Befejezve", "Sikertelen művelet")
    "el" -> listOf("Τοπικό αντίγραφο ασφαλείας", "Αποθήκευση ZIP", "Επαναφορά ZIP", "Να αντικατασταθούν τα τρέχοντα δεδομένα της εφαρμογής;", "Ολοκληρώθηκε", "Η ενέργεια απέτυχε")
    "sk" -> listOf("Miestna záloha", "Uložiť ZIP", "Obnoviť ZIP", "Nahradiť aktuálne údaje aplikácie?", "Dokončené", "Operácia zlyhala")
    "bg" -> listOf("Локално резервно копие", "Запазване на ZIP", "Възстановяване от ZIP", "Замяна на текущите данни на приложението?", "Завършено", "Неуспешна операция")
    "hr" -> listOf("Lokalna sigurnosna kopija", "Spremi ZIP", "Vrati ZIP", "Zamijeniti trenutačne podatke aplikacije?", "Dovršeno", "Radnja nije uspjela")
    "sl" -> listOf("Lokalna varnostna kopija", "Shrani ZIP", "Obnovi ZIP", "Zamenjati trenutne podatke aplikacije?", "Končano", "Postopek ni uspel")
    "uk" -> listOf("Локальна резервна копія", "Зберегти ZIP", "Відновити ZIP", "Замінити поточні дані застосунку?", "Завершено", "Помилка операції")
    "nl" -> listOf("Lokale back-up", "ZIP opslaan", "ZIP herstellen", "Huidige appgegevens vervangen?", "Voltooid", "Bewerking mislukt")
    "is" -> listOf("Staðbundið öryggisafrit", "Vista ZIP", "Endurheimta ZIP", "Skipta út núverandi gögnum forritsins?", "Lokið", "Aðgerð mistókst")
    else -> listOf("Local backup", "Save ZIP", "Restore ZIP", "Replace current app data?", "Completed", "Operation failed")
}
internal fun personalBackupTitle(language: String): String = when (language) {
    "ru" -> "Личные резервные копии"
    "fi" -> "Henkilökohtaiset varmuuskopiot"
    "sv" -> "Personliga säkerhetskopior"
    "nb" -> "Personlige sikkerhetskopier"
    "da" -> "Personlige sikkerhedskopier"
    "et" -> "Isiklikud varukoopiad"
    "lv" -> "Personīgās rezerves kopijas"
    "lt" -> "Asmeninės atsarginės kopijos"
    "fr" -> "Sauvegardes personnelles"
    "es" -> "Copias personales"
    "it" -> "Backup personali"
    "de" -> "Persönliche Sicherungen"
    "pl" -> "Osobiste kopie zapasowe"
    "pt" -> "Cópias de segurança pessoais"
    "cs" -> "Osobní zálohy"
    "ro" -> "Copii de siguranță personale"
    "hu" -> "Személyes biztonsági mentések"
    "el" -> "Προσωπικά αντίγραφα ασφαλείας"
    "sk" -> "Osobné zálohy"
    "bg" -> "Лични резервни копия"
    "hr" -> "Osobne sigurnosne kopije"
    "sl" -> "Osebne varnostne kopije"
    "uk" -> "Особисті резервні копії"
    "nl" -> "Persoonlijke back-ups"
    "is" -> "Persónuleg öryggisafrit"
    else -> "Personal backups"
}

@Composable
internal fun LocalBackupScreen(onBack: () -> Unit) {
    val language = AppLanguage.selected(LocalContext.current)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(personalBackupTitle(language), style = MaterialTheme.typography.headlineMedium)
        LocalBackupActions(onBack = onBack)
    }
}

internal class CreateDeviceBackup : ActivityResultContracts.CreateDocument("application/zip") {
    override fun createIntent(context: android.content.Context, input: String): android.content.Intent =
        super.createIntent(context, input).putExtra(android.content.Intent.EXTRA_LOCAL_ONLY, true)
}

internal class OpenDeviceBackup : ActivityResultContracts.OpenDocument() {
    override fun createIntent(context: android.content.Context, input: Array<String>): android.content.Intent =
        super.createIntent(context, input).putExtra(android.content.Intent.EXTRA_LOCAL_ONLY, true)
}

@Composable
private fun LocalBackupActions(onBack: () -> Unit) {
    val context = LocalContext.current
    val work = fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess.current
    val access = LocalProPersonalTools.current
    val currentAccess by rememberUpdatedState(access)
    val currentWork by rememberUpdatedState(work)
    fun canBegin() = currentAccess.check() && currentWork.tryBegin()
    val l = localBackupLabels(AppLanguage.selected(context))
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var restore by remember { mutableStateOf<Pair<Uri,fi.vladi.valvontapoytakirja.cloud.ProBackupKind>?>(null) }
    var client by rememberSaveable { mutableStateOf("") }
    var site by rememberSaveable { mutableStateOf("") }
    var pendingBackup by rememberSaveable { mutableStateOf(false) }
    var pendingClient by rememberSaveable { mutableStateOf("") }
    var pendingSite by rememberSaveable { mutableStateOf("") }
    val backupSelection=fi.vladi.tarkastuspoytakirja.ClientObjectScope(client,site)
    val rows=rememberProBackupRows(access.visible)
    fun operate(reload: Boolean = false, action: () -> Unit) {
        busy = true
        scope.launch {
            try { withContext(Dispatchers.IO) { action() }; status = l[4]; if (reload) (context as? android.app.Activity)?.recreate() }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { status = l[5] + ": " + (e.message ?: "") }
            finally { busy = false }
        }
    }
    val save = rememberLauncherForActivityResult(CreateDeviceBackup()) { uri ->
        val snapshot=fi.vladi.tarkastuspoytakirja.ClientObjectScope(pendingClient,pendingSite)
        val wasRequested=pendingBackup
        pendingBackup=false;pendingClient="";pendingSite=""
        // A system picker may outlive entitlement; do not write an archive after it expires.
        if (uri != null && wasRequested && canBegin()) {
            if (isGoogleDriveBackupAuthority(uri.authority)) status = l[5]
            else operate { CloudBackupManager.backupToDocument(context, uri, snapshot) }
        }
    }
    val retained = remember(access.visible) { if (access.visible) CloudBackupManager.retainedCopies(context) else emptyList() }
    var selectedCopy by rememberSaveable { mutableStateOf("") }
    val exportCopy = rememberLauncherForActivityResult(CreateDeviceBackup()) { uri ->
        val name = selectedCopy
        selectedCopy = ""
        if (uri != null && name.isNotBlank() && canBegin()) {
            if (isGoogleDriveBackupAuthority(uri.authority)) status = l[5]
            else operate { CloudBackupManager.exportRetainedCopy(context,name,uri) }
        }
    }
    val open = rememberLauncherForActivityResult(OpenDeviceBackup()) { uri ->
        if (uri != null && canBegin()) {
            if (isGoogleDriveBackupAuthority(uri.authority)) status = l[5]
            else {
                busy=true
                scope.launch {
                    try {
                        restore=uri to withContext(Dispatchers.IO){CloudBackupManager.backupKind(context,uri)}
                    } catch (e:CancellationException){throw e}
                    catch(e:Exception){status=l[5] + ": " + e.localizedMessage}
                    finally{busy=false}
                }
            }
        }
    }
    LaunchedEffect(access.visible) { if (!access.visible) restore = null }
    BackHandler { if (!busy) onBack() }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (access.visible) {
            fi.vladi.tarkastuspoytakirja.ClientObjectSelectors(rows,backupSelection,!busy){client=it.client;site=it.site}
            Button(
                onClick = { if (canBegin()) {
                    pendingBackup=true;pendingClient=client;pendingSite=site
                    save.launch("TarkastusPro_backup_${if(backupSelection.all) "" else "group_"}${System.currentTimeMillis()}.zip")
                } },
                enabled = work.allowed && !busy && (backupSelection.all || rows.any(backupSelection::contains)), modifier = Modifier.fillMaxWidth()
            ) { Text(l[1]) }
            OutlinedButton(
                onClick = { if (canBegin()) open.launch(arrayOf("application/zip", "application/octet-stream")) },
                enabled = work.allowed && !busy, modifier = Modifier.fillMaxWidth()
            ) { Text(l[2]) }
            retained.forEach { copy ->
                OutlinedButton(onClick = {
                    if (canBegin()) {
                        selectedCopy = copy.name
                        exportCopy.launch("TarkastusPro_${copy.name}.zip")
                    }
                }, enabled = work.allowed && !busy, modifier = Modifier.fillMaxWidth()) {
                    Text(l[1] + " · " + recoveryLabels(AppLanguage.selected(context))[0] + " · " +
                        java.text.DateFormat.getDateTimeInstance().format(java.util.Date(copy.lastModified())) + " · " + copy.name.takeLast(8))
                }
            }
        } else {
            Text("Premium")
        }
        if (busy) CircularProgressIndicator()
        if (status.isNotBlank()) Text(status)
        OutlinedButton(onClick = onBack, enabled = !busy) { Text(stringResource(R.string.back)) }
    }
    restore?.takeIf { access.visible }?.let { (uri,kind) ->
        AlertDialog(onDismissRequest = { restore = null }, text = { Text(if(kind==fi.vladi.valvontapoytakirja.cloud.ProBackupKind.GROUP) stringResource(R.string.pro_group_restore_explanation) else l[3]) },
            confirmButton = { TextButton(enabled = work.allowed, onClick = { if (!canBegin()) return@TextButton; restore = null; operate(reload = true) { CloudBackupManager.restoreFromUri(context, uri, kind) } }) { Text(stringResource(R.string.cloud_restore)) } },
            dismissButton = { TextButton(onClick = { restore = null }) { Text(stringResource(R.string.cancel)) } })
    }
}

@Composable
internal fun rememberProBackupRows(enabled:Boolean): List<fi.vladi.tarkastuspoytakirja.ClientObjectRow> {
    val context=LocalContext.current
    val language=AppLanguage.selected(context)
    val rows by androidx.compose.runtime.produceState(emptyList<fi.vladi.tarkastuspoytakirja.ClientObjectRow>(),context,enabled) {
        value=if(!enabled)emptyList() else withContext(Dispatchers.IO){
            runCatching { loadProCollectionItems(context,language).map{it.clientObjectRow()} }.getOrDefault(emptyList())
        }
    }
    return rows
}
