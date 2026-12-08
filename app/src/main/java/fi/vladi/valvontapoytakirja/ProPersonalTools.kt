package fi.vladi.valvontapoytakirja

import androidx.compose.runtime.compositionLocalOf

/** Local benefits deliberately do not confer Google Drive access. */
internal fun proPersonalToolsAllowed(paid: Boolean, verifiedOffline: Boolean, deviceTrial: Boolean, accountTrial: Boolean): Boolean =
    paid || verifiedOffline || deviceTrial || accountTrial

internal class ProPersonalTools(val visible: Boolean = false, val check: () -> Boolean = { visible })

internal val LocalProPersonalTools = compositionLocalOf { ProPersonalTools() }
