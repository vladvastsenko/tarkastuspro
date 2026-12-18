package fi.vladi.tarkastuspoytakirja

import android.view.Window
import androidx.core.view.WindowCompat
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Visual tokens only. PDF renderers and launch artwork do not use this theme. */
object SuiteProLayout {
    val gutter = 16.dp
    val gap = 8.dp
    val controlHeight = 48.dp
    val menuHeight = 64.dp
    val contentWidth = 760.dp
    val corner = 12.dp
}

private val compactTypography = Typography().let {
    it.copy(
        headlineLarge = it.headlineLarge.copy(fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
        headlineMedium = it.headlineMedium.copy(fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
        headlineSmall = it.headlineSmall.copy(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
        titleLarge = it.titleLarge.copy(fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
        titleMedium = it.titleMedium.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = it.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
        bodyMedium = it.bodyMedium.copy(fontSize = 16.sp, lineHeight = 22.sp),
        bodySmall = it.bodySmall.copy(fontSize = 14.sp, lineHeight = 20.sp),
        labelLarge = it.labelLarge.copy(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.Medium),
        labelMedium = it.labelMedium.copy(fontSize = 14.sp, lineHeight = 20.sp),
    )
}
private val suiteShapes = Shapes(
    extraSmall = RoundedCornerShape(SuiteProLayout.corner),
    small = RoundedCornerShape(SuiteProLayout.corner),
    medium = RoundedCornerShape(SuiteProLayout.corner),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun SuiteProTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = SuiteProColors, typography = compactTypography, shapes = suiteShapes, content = content)

/** Request dark system glyphs only while the light redesigned content owns the Activity. */
@Composable
fun SuiteLightSystemBars(window: Window) {
    DisposableEffect(window) {
        val insets = WindowCompat.getInsetsController(window, window.decorView)
        val oldStatusAppearance = insets.isAppearanceLightStatusBars
        val oldNavigationAppearance = insets.isAppearanceLightNavigationBars
        insets.isAppearanceLightStatusBars = true
        insets.isAppearanceLightNavigationBars = true
        onDispose {
            insets.isAppearanceLightStatusBars = oldStatusAppearance
            insets.isAppearanceLightNavigationBars = oldNavigationAppearance
        }
    }
}

/** Keep short rows and readable line lengths on tablets without constraining media dialogs. */
@Composable
fun SuiteProContent(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background), contentAlignment = Alignment.TopCenter) {
        Surface(Modifier.widthIn(max = SuiteProLayout.contentWidth).fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@Composable
fun SuiteButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) = Button(
    onClick = onClick, modifier = modifier.heightIn(min = SuiteProLayout.controlHeight),
    enabled = enabled, shape = MaterialTheme.shapes.small, colors = colors,
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), content = content,
)

@Composable
fun SuiteOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.outlinedButtonColors(containerColor = MaterialTheme.colorScheme.surface),
    content: @Composable RowScope.() -> Unit,
) = OutlinedButton(
    onClick = onClick, modifier = modifier.heightIn(min = SuiteProLayout.controlHeight),
    enabled = enabled, shape = MaterialTheme.shapes.small, colors = colors,
    border = BorderStroke(1.dp, if (enabled) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), content = content,
)

@Composable
fun SuiteCard(
    modifier: Modifier = Modifier,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.medium,
    content: @Composable ColumnScope.() -> Unit,
) = Card(
    modifier = modifier, shape = shape,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    content = content,
)

/** Full-width dropdown trigger with space for a wrapping label and a fixed caret. */
@Composable
fun SuiteSelector(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    SuiteOutlinedButton(onClick = onClick, modifier = modifier) {
        Text(label, modifier = Modifier.weight(1f), textAlign = TextAlign.Start)
        Spacer(Modifier.width(8.dp))
        Canvas(Modifier.size(16.dp)) {
            val caret = Path().apply {
                moveTo(size.width * .2f, size.height * .35f)
                lineTo(size.width * .5f, size.height * .65f)
                lineTo(size.width * .8f, size.height * .35f)
            }
            drawPath(caret, color = color,
                style = Stroke(width = 1.65.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SuiteActionFlow(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    FlowRow(modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(SuiteProLayout.gap),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) { content() }
}

@Composable
fun SuiteDangerText(text: String) {
    Text(text, color = MaterialTheme.colorScheme.error.copy(alpha = LocalContentColor.current.alpha))
}

@Composable
fun SuiteStatusCard(message: String, modifier: Modifier = Modifier) {
    SuiteCard(modifier = modifier.fillMaxWidth()) {
        Text(message, modifier = Modifier.padding(16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

enum class SuiteProSymbol { Inspection, Firestop, Moisture, FreeReport, Collection, Settings, Person, Language, Pdf, Backup, Premium, Drive, Guide }

@Composable
fun SuiteProMenuCard(
    title: String, symbol: SuiteProSymbol, onClick: () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true, iconTint: androidx.compose.ui.graphics.Color? = null,
) {
    Card(
        onClick = onClick, enabled = enabled,
        modifier = modifier.fillMaxWidth().heightIn(min = SuiteProLayout.menuHeight),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = SuiteProLayout.menuHeight).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SuiteProIcon(symbol, iconTint)
            Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Start)
        }
    }
}

@Composable
fun SuiteSettingsButton(label: String, onClick: () -> Unit) = IconButton(
    modifier = Modifier.size(SuiteProLayout.controlHeight)
        .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.small)
        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.small)
        .testTag("suite-management")
        .semantics { contentDescription = label },
    onClick = onClick,
) { SuiteProIcon(SuiteProSymbol.Settings) }

/** The original color launcher artwork, independent of the platform launcher mask. */
@Composable
fun SuiteProBrandMark() {
    Image(
        painter = painterResource(R.drawable.suite_pro_header_icon),
        contentDescription = stringResource(R.string.suite_pro_brand_name),
        modifier = Modifier.size(32.dp).testTag("suite-pro-brand"),
    )
}

/** A light, recognisable app header; on subpages the local title and actions stay in their own toolbar. */
@Composable
fun SuiteProBrandBar(settingsLabel: String? = null, onSettings: (() -> Unit)? = null) {
    val home = onSettings != null && settingsLabel != null
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .heightIn(min = if (home) SuiteProLayout.controlHeight else 32.dp)
                .padding(horizontal = SuiteProLayout.gutter, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SuiteProBrandMark()
            Spacer(Modifier.weight(1f))
            if (settingsLabel != null && onSettings != null) SuiteSettingsButton(settingsLabel, onSettings)
        }
    }
}

@Composable
private fun SuiteProIcon(symbol: SuiteProSymbol, tint: androidx.compose.ui.graphics.Color? = null) {
    val ink = tint ?: MaterialTheme.colorScheme.primary
    Canvas(Modifier.size(24.dp)) {
        fun x(n: Float): Float = size.width * n / 24f
        fun p(a: Float, b: Float) = Offset(x(a), x(b))
        val outline = Stroke(width = x(1.65f), cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun path(vararg coords: Int) {
            val shape = Path().apply {
                moveTo(x(coords[0].toFloat()), x(coords[1].toFloat()))
                for (i in 2 until coords.size step 2) lineTo(x(coords[i].toFloat()), x(coords[i+1].toFloat()))
            }
            drawPath(shape, ink, style = outline)
        }
        fun box(a: Float, b: Float, c: Float, d: Float) =
            drawRoundRect(ink, p(a,b), Size(x(c-a),x(d-b)), CornerRadius(x(2f)), style = outline)
        fun ring(a: Float, b: Float, radius: Float) = drawCircle(ink, x(radius), p(a,b), style = outline)
        when (symbol) {
            SuiteProSymbol.Inspection -> {
                box(4f, 4f, 20f, 21f)
                box(8f, 2f, 16f, 7f)
                path(8, 14, 11, 17, 17, 11)
            }
            SuiteProSymbol.Firestop -> {
                // Shield and flame are distinct from the ordinary inspection clipboard.
                val shield = Path().apply {
                    moveTo(x(12f), x(2.5f))
                    lineTo(x(20f), x(6f)); lineTo(x(20f), x(12f))
                    quadraticTo(x(20f), x(18f), x(12f), x(21.5f))
                    quadraticTo(x(4f), x(18f), x(4f), x(12f))
                    lineTo(x(4f), x(6f)); close()
                }
                drawPath(shield, ink, style = outline)
                path(12, 8, 15, 13, 14, 16, 10, 16, 9, 13, 12, 8)
            }
            SuiteProSymbol.Moisture -> {
                val drop = Path().apply {
                    moveTo(x(12f), x(3f)); cubicTo(x(10f), x(7f), x(5f), x(11f), x(5f), x(15f))
                    cubicTo(x(5f), x(23f), x(19f), x(23f), x(19f), x(15f))
                    cubicTo(x(19f), x(11f), x(14f), x(7f), x(12f), x(3f)); close()
                }
                drawPath(drop, ink, style = outline)
                path(8, 16, 9, 18, 12, 19)
            }
            SuiteProSymbol.FreeReport -> {
                path(12, 21, 4, 21, 4, 3, 14, 3, 18, 7, 18, 10); path(14, 3, 14, 7, 18, 7)
                path(11, 18, 17, 12, 20, 15, 14, 21, 10, 22, 11, 18)
            }
            SuiteProSymbol.Collection -> {
                path(3, 8, 12, 3, 21, 8, 12, 13, 3, 8)
                path(3, 12, 12, 17, 21, 12)
                path(3, 16, 12, 21, 21, 16)
            }
            SuiteProSymbol.Settings -> {
                val gear = Path()
                for (i in 0 until 40) {
                    val angle = 2.0 * PI * i / 40 - PI / 2
                    val radius = if (i % 5 in 1..3) 9.5f else 7.3f
                    val point = p(12f + (radius*cos(angle)).toFloat(), 12f + (radius*sin(angle)).toFloat())
                    if (i == 0) gear.moveTo(point.x, point.y) else gear.lineTo(point.x,point.y)
                }
                gear.close()
                drawPath(gear, ink, style = outline); ring(12f,12f,3.2f)
            }
            SuiteProSymbol.Person -> {
                ring(12f, 7f, 3.5f); path(4, 21, 4, 18, 8, 14, 16, 14, 20, 18, 20, 21, 4, 21)
            }
            SuiteProSymbol.Language -> {
                ring(12f, 12f, 9f); path(3, 12, 21, 12); path(12, 3, 8, 8, 8, 16, 12, 21, 16, 16, 16, 8, 12, 3)
            }
            SuiteProSymbol.Pdf -> {
                path(5, 3, 14, 3, 19, 8, 19, 21, 5, 21, 5, 3); path(14, 3, 14, 8, 19, 8); path(8, 12, 16, 12); path(8, 16, 16, 16)
            }
            SuiteProSymbol.Backup -> {
                box(4f, 11f, 20f, 21f); path(12, 3, 12, 15); path(8, 11, 12, 15, 16, 11); path(8, 18, 16, 18)
            }
            SuiteProSymbol.Premium -> {
                path(3, 8, 7, 4, 17, 4, 21, 8, 12, 21, 3, 8, 21, 8); path(8, 8, 12, 21, 16, 8)
            }
            SuiteProSymbol.Drive -> {
                path(9, 3, 15, 3, 22, 16, 19, 21, 5, 21, 2, 16, 9, 3); path(9, 3, 16, 16, 22, 16); path(12, 9, 5, 21); path(7, 16, 16, 16)
            }
            SuiteProSymbol.Guide -> {
                path(12, 6, 9, 4, 3, 4, 3, 19, 9, 19, 12, 21, 15, 19, 21, 19, 21, 4, 15, 4, 12, 6, 12, 21)
            }
        }
    }
}
