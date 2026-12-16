package fi.vladi.tarkastuspoytakirja

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import java.util.Locale

/** Explicit identities are never merged by label. Unlinked pairs stay distinct from registered pairs. */
data class ClientObjectRow(
    val reportId: String,
    val clientId: String,
    val objectId: String,
    val client: String,
    val site: String
) {
    val clientKey: String
        get() = when {
            clientId.isNotBlank() -> "id:$clientId"
            client.isNotBlank() -> "manual:${client.caseLabel()}"
            else -> "unlinked"
        }
    val objectKey: String
        get() = when {
            clientId.isNotBlank() && objectId.isNotBlank() -> "id:$objectId"
            client.isNotBlank() && site.isNotBlank() && objectId.isBlank() -> "manual:${site.caseLabel()}"
            else -> "isolated:$reportId"
        }
}

private fun String.caseLabel() = trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
data class ClientObjectScope(val client: String = "", val site: String = "") {
    val all get() = client.isEmpty() && site.isEmpty()
    fun contains(row: ClientObjectRow) = (client.isEmpty() || client == row.clientKey) && (site.isEmpty() || site == row.objectKey)
}

@Composable
fun ClientObjectSelectors(
    rows: List<ClientObjectRow>,
    selected: ClientObjectScope,
    enabled: Boolean = true,
    onSelect: (ClientObjectScope) -> Unit
) {
    if (rows.isEmpty()) return
    val lang = AppLanguage.selected(LocalContext.current)
    val terms = reportCollectionLabels(lang)
    val grouped = rows.groupBy { it.clientKey }
    fun disambiguate(key: String) = if (key == "unlinked") "—" else key.substringAfter(':').takeLast(8)
    val clientLabels = grouped.mapValues { (_, entries) -> entries.firstNotNullOfOrNull { it.client.lines().firstOrNull()?.trim()?.takeIf(String::isNotBlank) } ?: "—" }
    val clients = grouped.map { (key, value) ->
        val label = clientLabels.getValue(key)
        val suffix = if (key.startsWith("manual:")) " · ○" else if (clientLabels.values.count { it == label } > 1) " · ${disambiguate(key)}" else ""
        key to "$label$suffix (${value.size})"
    }.sortedBy { it.second.lowercase(Locale.ROOT) }
    ScopeChoice("pro-group-client", terms.customer, selected.client, clients, terms.all, enabled) {
        onSelect(ClientObjectScope(client = it))
    }
    if (selected.client.isNotEmpty()) {
        val sites = grouped[selected.client].orEmpty().groupBy { it.objectKey }
        val labels = sites.mapValues { (_, entries) -> entries.firstNotNullOfOrNull { it.site.trim().takeIf(String::isNotBlank) } ?: "—" }
        val choices = sites.map { (key, value) ->
            val label = labels.getValue(key)
            val suffix = if (key.startsWith("manual:")) " · ○" else if (key.startsWith("isolated:") || labels.values.count { it == label } > 1) " · ${disambiguate(key)}" else ""
            key to "$label$suffix (${value.size})"
        }.sortedBy { it.second.lowercase(Locale.ROOT) }
        ScopeChoice("pro-group-object", terms.site, selected.site, choices, terms.all, enabled) {
            onSelect(selected.copy(site = it))
        }
    }
}

@Composable
private fun ScopeChoice(tag: String, title: String, selected: String, choices: List<Pair<String, String>>, all: String,
    enabled: Boolean, onSelect: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { open = true }, enabled = enabled, modifier = Modifier.fillMaxWidth().testTag(tag)) {
            Text("$title · ${choices.firstOrNull { it.first == selected }?.second ?: all} ▾")
        }
        DropdownMenu(open, { open = false }) {
            (listOf("" to all) + choices).forEach { (key, label) ->
                DropdownMenuItem(text = { Text(label) }, onClick = { open = false; onSelect(key) })
            }
        }
    }
}

@Composable
fun <T> clientObjectFiltered(reports: List<T>, row: (T) -> ClientObjectRow): List<T> {
    var client by rememberSaveable { mutableStateOf("") }
    var site by rememberSaveable { mutableStateOf("") }
    val rows = reports.map(row)
    val current = ClientObjectScope(client, site)
    val active = current.takeIf { current.all || rows.any(current::contains) } ?: ClientObjectScope()
    ClientObjectSelectors(rows, active) { client = it.client; site = it.site }
    return reports.zip(rows).filter { active.contains(it.second) }.map { it.first }
}
