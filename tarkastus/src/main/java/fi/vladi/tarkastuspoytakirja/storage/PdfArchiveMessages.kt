package fi.vladi.tarkastuspoytakirja.storage

import android.content.Context
import fi.vladi.tarkastuspoytakirja.AppLanguage

/** The PDF can still be shared, but it will not be synchronized if public archival fails. */
fun pdfArchiveFailureMessage(context: Context): String = when (AppLanguage.selected(context).substringBefore('-')) {
    "ru" -> "PDF создан, но не сохранён в папку синхронизации."
    "fi" -> "PDF luotiin, mutta sitä ei tallennettu synkronointikansioon."
    "sv" -> "PDF skapades men sparades inte i synkroniseringsmappen."
    "nb", "no" -> "PDF ble opprettet, men ikke lagret i synkroniseringsmappen."
    "da" -> "PDF blev oprettet, men ikke gemt i synkroniseringsmappen."
    "et" -> "PDF loodi, kuid seda ei salvestatud sünkroonimiskausta."
    "lv" -> "PDF izveidots, bet nav saglabāts sinhronizācijas mapē."
    "lt" -> "PDF sukurtas, bet neišsaugotas sinchronizavimo aplanke."
    "fr" -> "PDF créé, mais non enregistré dans le dossier de synchronisation."
    "es" -> "PDF creado, pero no guardado en la carpeta de sincronización."
    "it" -> "PDF creato, ma non salvato nella cartella di sincronizzazione."
    "de" -> "PDF erstellt, aber nicht im Synchronisierungsordner gespeichert."
    "pl" -> "PDF utworzony, ale niezapisany w folderze synchronizacji."
    "pt" -> "O PDF foi criado, mas não foi guardado na pasta de sincronização."
    "cs" -> "PDF bylo vytvořeno, ale nebylo uloženo do synchronizační složky."
    "ro" -> "PDF-ul a fost creat, dar nu a fost salvat în dosarul de sincronizare."
    "hu" -> "A PDF elkészült, de nem került a szinkronizálási mappába."
    "el" -> "Το PDF δημιουργήθηκε αλλά δεν αποθηκεύτηκε στον φάκελο συγχρονισμού."
    "sk" -> "PDF bolo vytvorené, ale nebolo uložené do synchronizačného priečinka."
    "bg" -> "PDF е създаден, но не е запазен в папката за синхронизиране."
    "hr" -> "PDF je izrađen, ali nije spremljen u mapu za sinkronizaciju."
    "sl" -> "PDF je bil ustvarjen, vendar ni shranjen v mapo za sinhronizacijo."
    "uk" -> "PDF створено, але не збережено в папці синхронізації."
    "is" -> "PDF var búið til en ekki vistað í samstillingarmöppunni."
    else -> "PDF created, but not saved to the synchronization folder."
}
