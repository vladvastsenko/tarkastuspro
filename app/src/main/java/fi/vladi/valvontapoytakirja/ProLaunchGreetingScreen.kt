package fi.vladi.valvontapoytakirja

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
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

    Box(Modifier.fillMaxSize().background(Color(0xFF10213D))) {
        Image(
            painter = painterResource(R.drawable.tarkastuscloud),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.BottomCenter) {
            Surface(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 22.dp).widthIn(max = 640.dp),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xEE10213D),
                contentColor = Color.White
            ) {
                Text(
                    text = ProLaunchGreeting.message(language, hour, name),
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    style = MaterialTheme.typography.headlineSmall,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
