package fi.vladi.tarkastuspoytakirja

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource

@Composable
fun DeleteReportIconButton(modifier: Modifier = Modifier, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, modifier = modifier, enabled = enabled) {
        Icon(
            painter = painterResource(R.drawable.ic_delete_report),
            contentDescription = stringResource(R.string.ui_delete),
            tint = MaterialTheme.colorScheme.error
        )
    }
}

/** Full reports require explicit confirmation; individual plan controls keep their own behavior. */
@Composable
fun ConfirmDeleteReportIconButton(reportId: String, enabled: Boolean = true, onConfirmed: () -> Unit) {
    // Bind the dialog to this report, not to the list position after a refresh or filter.
    var confirming by remember(reportId) { mutableStateOf(false) }
    DeleteReportIconButton(
        modifier = Modifier.testTag("report-delete-$reportId"),
        enabled = enabled,
        onClick = { confirming = true }
    )
    if (confirming) AlertDialog(
        onDismissRequest = { confirming = false },
        title = { Text(stringResource(R.string.ui_delete)) },
        text = { Text(stringResource(R.string.report_delete_confirmation)) },
        confirmButton = {
            TextButton(
                enabled = enabled,
                modifier = Modifier.testTag("report-delete-confirm"),
                onClick = {
                    if (confirming && enabled) {
                        confirming = false
                        onConfirmed()
                    }
                }
            ) { SuiteDangerText(stringResource(R.string.ui_delete)) }
        },
        dismissButton = {
            TextButton(
                modifier = Modifier.testTag("report-delete-cancel"),
                onClick = { confirming = false }
            ) { Text(stringResource(R.string.ui_cancel)) }
        }
    )
}
