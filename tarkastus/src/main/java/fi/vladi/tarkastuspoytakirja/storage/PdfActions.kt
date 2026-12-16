package fi.vladi.tarkastuspoytakirja.storage

import android.Manifest
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess
import fi.vladi.tarkastuspoytakirja.R
import fi.vladi.tarkastuspoytakirja.pdf.PdfCreationCounter
import java.io.File

enum class PdfAction { SAVE, SHARE }

/** The menu itself never renders, saves or launches a share sheet. */
@Composable
fun PdfActionButton(label: String, enabled: Boolean, modifier: Modifier = Modifier, onAction: (PdfAction) -> Unit) {
    val context = LocalContext.current
    val access = LocalReportWorkAccess.current
    val currentAction by rememberUpdatedState(onAction)
    val currentEnabled by rememberUpdatedState(enabled)
    val currentAccess by rememberUpdatedState(access)
    var showing by remember { mutableStateOf(false) }
    // Do not resume a stale report choice if its editor was removed during the permission prompt.
    var waitingForPermission by remember { mutableStateOf(false) }
    fun choose(action: PdfAction) {
        if (!currentEnabled || !currentAccess.tryBegin()) return
        showing = false
        currentAction(action)
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        val granted = !LocalPdfCopy.needsLegacyPermission(context)
        val requested = waitingForPermission
        waitingForPermission = false
        if (requested && granted && showing) choose(PdfAction.SAVE)
        else if (requested && !granted) Toast.makeText(context,
            context.getString(R.string.pdf_local_permission_denied), Toast.LENGTH_LONG).show()
    }

    Button(
        onClick = { showing = true },
        enabled = enabled,
        modifier = modifier.testTag("pdf-action-menu")
    ) { Text(label) }
    if (showing) AlertDialog(
        onDismissRequest = { if (!waitingForPermission) showing = false },
        title = { Text("PDF") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    modifier = Modifier.fillMaxWidth().testTag("pdf-save-local"),
                    enabled = enabled && !waitingForPermission,
                    onClick = {
                        if (LocalPdfCopy.needsLegacyPermission(context)) {
                            if (!access.tryBegin()) return@Button
                            waitingForPermission = true
                            permission.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE, Manifest.permission.WRITE_EXTERNAL_STORAGE))
                        } else choose(PdfAction.SAVE)
                    }
                ) { Text(stringResource(R.string.pdf_save_local)) }
                Text("Download/${LocalPdfCopy.FOLDER}", style = MaterialTheme.typography.bodySmall)
                OutlinedButton(
                    modifier = Modifier.fillMaxWidth().testTag("pdf-share"),
                    enabled = enabled && !waitingForPermission,
                    onClick = { choose(PdfAction.SHARE) }
                ) { Text(stringResource(R.string.share_report)) }
            }
        },
        confirmButton = {
            TextButton(
                modifier = Modifier.testTag("pdf-action-cancel"),
                enabled = !waitingForPermission,
                onClick = { showing = false }
            ) { Text(stringResource(android.R.string.cancel)) }
        }
    )
}

/** After the existing file approval, create exactly one Downloads copy, off the main thread. */
fun saveApprovedPdfOnDevice(context: Context, source: File, name: String = source.name): LocalPdfCopy.Saved =
    LocalPdfCopy.save(context, Uri.fromFile(source), name).also { PdfCreationCounter.recordSuccess(context) }

suspend fun Context.showLocalPdfSaved(saved: LocalPdfCopy.Saved) =
    kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
        Toast.makeText(this@showLocalPdfSaved, getString(R.string.pdf_local_saved,
            "Download/${LocalPdfCopy.FOLDER}/${saved.name}"), Toast.LENGTH_LONG).show()
    }

/** Legacy Android cannot send a file URI. Publish only a grantable copy in private cache. */
fun privatePdfShareUri(context: Context, rendered: File, name: String): Uri {
    require(name.endsWith(".pdf", ignoreCase = true) && File(name).name == name && !name.startsWith('.'))
    val session = java.nio.file.Files.createTempDirectory(context.cacheDir.toPath(),"shared-pdf-").toFile()
    val destination = File(session,name)
    try {
        check(rendered.renameTo(destination)) { "Cannot prepare shareable PDF" }
        return androidx.core.content.FileProvider.getUriForFile(context,"${context.packageName}.fileprovider",destination)
    } catch (failure: Throwable) {
        destination.delete()
        session.delete()
        throw failure
    }
}
