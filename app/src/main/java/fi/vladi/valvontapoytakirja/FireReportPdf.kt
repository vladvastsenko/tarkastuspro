package fi.vladi.valvontapoytakirja

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.io.File

/** The editable report remains independent from the archived, shareable PDF. */
internal suspend fun saveFireReportPdf(
    context: Context,
    store: CustomStore,
    report: CustomDocument,
    shareFromCacheOnLegacy: Boolean = false,
    confirm: suspend (File) -> Boolean = { fi.vladi.tarkastuspoytakirja.pdf.confirmPdfOutput(context,it) },
): Uri? {
    require(report.template.sections.any(::isFireEntry) && !missingFireEvidence(report))
    validateFireReferences(report)
    return exportCustomPdfConfirmed(context,store,firePdfProjection(report),"palokatkopoytakirja_",
        firePins(report),includeSharedIdentity=false,shareFromCacheOnLegacy=shareFromCacheOnLegacy,confirm=confirm)
}

internal fun firePdfShareIntent(uri: Uri): Intent = Intent(Intent.ACTION_SEND).apply {
    type = "application/pdf"
    putExtra(Intent.EXTRA_STREAM, uri)
    clipData = ClipData.newRawUri("PDF", uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
}
