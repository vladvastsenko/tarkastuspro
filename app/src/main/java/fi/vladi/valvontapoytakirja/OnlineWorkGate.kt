package fi.vladi.valvontapoytakirja

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

internal class ValidatedWorkNetwork(private val manager: ConnectivityManager?) {
    private val handler = Handler(Looper.getMainLooper())
    private var observing = false
    var validated by mutableStateOf(read())
        private set
    private var graceUntil by mutableLongStateOf(0L)

    private fun read(): Boolean = runCatching {
        val connectivity = manager ?: return@runCatching false
        val active = connectivity.activeNetwork ?: return@runCatching false
        val caps = connectivity.getNetworkCapabilities(active) ?: return@runCatching false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }.getOrDefault(false)

    fun recheck() {
        val current = read()
        if (!current && validated) graceUntil = SystemClock.elapsedRealtime() + FREE_HANDOFF_MS
        if (current) graceUntil = 0L
        validated = current
    }

    fun permitsNow(verifiedOffline: Boolean): Boolean {
        // Check the default network on action acceptance, even before an OS callback arrives.
        recheck()
        return canStartLocalWork(verifiedOffline, validated, graceUntil, SystemClock.elapsedRealtime())
    }

    private val callback = object : ConnectivityManager.NetworkCallback() {
        fun wake() { handler.post { if (observing) recheck() } }
        override fun onAvailable(network: Network) = wake()
        override fun onLost(network: Network) = wake()
        override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = wake()
    }

    fun start() {
        observing = true
        runCatching { manager?.registerDefaultNetworkCallback(callback) }
        recheck()
    }

    fun stop() {
        observing = false
        runCatching { manager?.unregisterNetworkCallback(callback) }
    }
}

@Composable
internal fun rememberWorkNetwork(premium: PremiumController): Pair<ValidatedWorkNetwork, Boolean> {
    val context = LocalContext.current.applicationContext
    val monitor = remember(context) { ValidatedWorkNetwork(context.getSystemService(ConnectivityManager::class.java)) }
    var onlineOrGrace by remember(monitor) { mutableStateOf(monitor.validated) }
    DisposableEffect(monitor) {
        monitor.start()
        onDispose { monitor.stop() }
    }
    LaunchedEffect(monitor) {
        while (true) {
            onlineOrGrace = monitor.permitsNow(verifiedOffline = false)
            delay(300L)
        }
    }
    LaunchedEffect(monitor.validated) { if (monitor.validated) premium.refresh() }
    return monitor to (onlineOrGrace || premium.offlinePaid || BuildConfig.OFFLINE_PREVIEW && BuildConfig.DEBUG)
}

@Composable
internal fun OfflineWorkNotice(onRetry: () -> Unit, onLearn: () -> Unit) {
    Surface(Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.work_offline_title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.work_offline_explanation), style = MaterialTheme.typography.bodySmall)
            Row(Modifier.fillMaxWidth()) {
                TextButton(onClick = onRetry, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.work_offline_retry))
                }
                TextButton(onClick = onLearn, modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.work_offline_learn))
                }
            }
        }
    }
}
