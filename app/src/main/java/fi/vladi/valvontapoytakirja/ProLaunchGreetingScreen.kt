package fi.vladi.valvontapoytakirja

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.valvontapoytakirja.data.ReportRepository
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun ProLaunchGreetingScreen(activity: Activity) {
    val hour = remember { LocalTime.now().hour }
    val language = remember(activity) { AppLanguage.selected(activity) }
    val name by produceState("", activity) {
        value = withContext(Dispatchers.IO) {
            val repository = ReportRepository(activity.applicationContext)
            // Use the explicitly saved personal default, not the name on the latest report.
            repository.loadSettings().inspectorName
        }
    }

    DisposableEffect(activity) {
        val window = activity.window
        val insets = WindowCompat.getInsetsController(window, window.decorView)
        val oldBehavior = insets.systemBarsBehavior
        val bars = WindowInsetsCompat.Type.systemBars()
        insets.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insets.hide(bars)
        onDispose {
            insets.systemBarsBehavior = oldBehavior
            insets.show(bars)
        }
    }

    val greeting = ProLaunchGreeting.message(language, hour, name)
    ProLaunchArtworkLayout { ProGreetingText(greeting) }
}

/** Keep artwork and controls in separate regions so both stay readable on foldables. */
@Composable
internal fun ProLaunchArtworkLayout(footer: @Composable () -> Unit) {
    BoxWithConstraints(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFFFFDFB9), Color(0xFFFFEBDC)))
        ).safeDrawingPadding()
    ) {
        if (maxWidth > maxHeight) {
            Row(
                Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProGreetingArtwork(Modifier.weight(1f).fillMaxHeight())
                Box(Modifier.weight(1f).padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    footer()
                }
            }
        } else {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProGreetingArtwork(Modifier.weight(1f).fillMaxWidth())
                Box(Modifier.fillMaxWidth().padding(top = 8.dp), contentAlignment = Alignment.Center) {
                    footer()
                }
            }
        }
    }
}

@Composable
private fun ProGreetingArtwork(modifier: Modifier) {
    Image(
        painter = painterResource(R.drawable.pro_welcome_artwork),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier
    )
}

@Composable
private fun ProGreetingText(greeting: String) {
    Text(
        text = greeting,
        modifier = Modifier.padding(horizontal = 12.dp),
        color = Color(0xFF10213D),
        fontWeight = FontWeight.Bold,
        style = MaterialTheme.typography.headlineSmall,
        textAlign = TextAlign.Center,
        maxLines = 3,
        overflow = TextOverflow.Ellipsis
    )
}
