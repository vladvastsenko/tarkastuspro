package fi.vladi.valvontapoytakirja

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import fi.vladi.valvontapoytakirja.data.ReportRepository
import fi.vladi.tarkastuspoytakirja.model.PdfDetail
import fi.vladi.tarkastuspoytakirja.model.PdfEdge
import fi.vladi.tarkastuspoytakirja.model.PdfLayout
import fi.vladi.tarkastuspoytakirja.model.PdfPages
import fi.vladi.tarkastuspoytakirja.model.PdfSide

@Composable
internal fun ProReportPdfLayout(id: String, override: PdfLayout?, enabled: Boolean, onChange: (PdfLayout?) -> Unit) {
    val context = LocalContext.current
    val defaults = remember(context, id) { ReportRepository(context).loadSettings().pdfLayout }
    ProPdfLayoutControl(override, defaults, enabled, true, onChange)
}

@Composable
internal fun ProPdfLayoutControl(
    current: PdfLayout?,
    inherited: PdfLayout? = null,
    enabled: Boolean = true,
    report: Boolean = false,
    onChange: (PdfLayout?) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    val title = stringResource(R.string.pro_pdf_layout_title)
    OutlinedButton(onClick = { open = true }, enabled = enabled,
        modifier = Modifier.fillMaxWidth().testTag("pro-pdf-layout")) { Text(title) }

    if (open) {
        val starting = current ?: PdfLayout()
        var draft by remember { mutableStateOf(starting) }
        var detail by remember { mutableStateOf(PdfDetail.INSPECTOR) }
        val placement = draft.fields[detail] ?: inherited?.get(detail) ?: draft[detail]
        val fieldChoices = PdfDetail.entries.map { it to stringResource(it.label) }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(title) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LayoutChoice(detail, fieldChoices, "pro-pdf-detail") { detail = it }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(stringResource(R.string.pro_pdf_layout_show), modifier = Modifier.weight(1f))
                        Switch(placement.visible, { draft = draft.with(detail, placement.copy(visible = it)) },
                            modifier = Modifier.testTag("pro-pdf-visibility"))
                    }
                    LayoutChoice(placement.side, listOf(
                        PdfSide.LEFT to stringResource(R.string.pro_pdf_layout_left),
                        PdfSide.RIGHT to stringResource(R.string.pro_pdf_layout_right)
                    ), "pro-pdf-side", placement.visible) { draft = draft.with(detail, placement.copy(side = it)) }
                    LayoutChoice(placement.edge, listOf(
                        PdfEdge.TOP to stringResource(R.string.pro_pdf_layout_top),
                        PdfEdge.BOTTOM to stringResource(R.string.pro_pdf_layout_bottom)
                    ), "pro-pdf-edge", placement.visible) { draft = draft.with(detail, placement.copy(edge = it)) }
                    LayoutChoice(placement.pages, listOf(
                        PdfPages.FIRST to stringResource(R.string.pro_pdf_layout_first),
                        PdfPages.LAST to stringResource(R.string.pro_pdf_layout_last),
                        PdfPages.ALL to stringResource(R.string.pro_pdf_layout_all)
                    ), "pro-pdf-pages", placement.visible) { draft = draft.with(detail, placement.copy(pages = it)) }
                    if (current != null) {
                        TextButton(onClick = { onChange(null); open = false },
                            modifier = Modifier.testTag("pro-pdf-inherit")) {
                            Text(stringResource(if (report) R.string.pro_pdf_layout_inherit else R.string.pro_pdf_layout_original))
                        }
                    } else {
                        Text(stringResource(if (report) R.string.pro_pdf_layout_inherit else R.string.pro_pdf_layout_original),
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { onChange(draft); open = false }, enabled = draft != starting,
                    modifier = Modifier.testTag("pro-pdf-layout-save")) { Text(stringResource(R.string.pro_pdf_layout_save)) }
            },
            dismissButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }
}

@Composable
private fun <T> LayoutChoice(value: T, choices: List<Pair<T, String>>, tag: String, enabled: Boolean = true, onChange: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled,
            modifier = Modifier.fillMaxWidth().testTag(tag)) { Text(choices.first { it.first == value }.second + " ▾") }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (key, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { expanded = false; onChange(key) })
            }
        }
    }
}

private val PdfDetail.label: Int
    @StringRes get() = when (this) {
        PdfDetail.INSPECTOR -> R.string.settings_inspector
        PdfDetail.CERTIFICATE -> R.string.settings_cert
        PdfDetail.PHONE -> R.string.settings_phone
        PdfDetail.EMAIL -> R.string.settings_email
        PdfDetail.LOGO -> R.string.settings_logo
        PdfDetail.SIGNATURE -> R.string.settings_signature
        PdfDetail.HEADER -> R.string.settings_header
        PdfDetail.FOOTER -> R.string.settings_footer
    }
