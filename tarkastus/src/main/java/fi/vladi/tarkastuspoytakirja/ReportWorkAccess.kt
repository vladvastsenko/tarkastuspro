package fi.vladi.tarkastuspoytakirja

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/** Read-only navigation never uses this guard. Check it before starting a mutation. */
@Immutable
data class ReportWorkAccess(val allowed: Boolean = true, val eagerFields: Boolean = false, val tryBegin: () -> Boolean = { true })

val LocalReportWorkAccess = staticCompositionLocalOf { ReportWorkAccess() }
