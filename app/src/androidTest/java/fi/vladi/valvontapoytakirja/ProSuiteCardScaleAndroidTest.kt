package fi.vladi.valvontapoytakirja

import android.content.res.Configuration
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.AppLanguage
import fi.vladi.tarkastuspoytakirja.SuiteProBrandBar
import fi.vladi.tarkastuspoytakirja.SuiteProMenuCard
import fi.vladi.tarkastuspoytakirja.SuiteProSymbol
import fi.vladi.tarkastuspoytakirja.SuiteProTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProSuiteCardScaleAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun longestNavigationLabelForEachLocaleFitsAtLargeSystemTextSize() {
        val ctx = InstrumentationRegistry.getInstrumentation().targetContext
        val samples = AppLanguage.options.map { (locale, _) ->
            val cfg = Configuration(ctx.resources.configuration).apply { setLocale(java.util.Locale.forLanguageTag(locale)) }
            val local = ctx.createConfigurationContext(cfg)
            listOf(
                local.getString(R.string.report_valvonta), fireText(locale, "title"),
                moistureLabels(locale).getValue("title"),
                fi.vladi.tarkastuspoytakirja.model.ReportTypes.title("freeform", locale),
                fi.vladi.tarkastuspoytakirja.reportCollectionLabels(locale).bundle,
                local.getString(R.string.settings_sync),
            ).maxBy { it.length }
        }
        assertEquals(25, samples.size)
        compose.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(current.density, fontScale = 1.5f)) {
                SuiteProTheme {
                    LazyColumn(Modifier.width(320.dp).testTag("suite-all-languages")) {
                        itemsIndexed(samples) { index, label ->
                            SuiteProMenuCard(label, SuiteProSymbol.Collection, onClick = {},
                                modifier = Modifier.testTag("suite-language-$index"))
                        }
                    }
                }
            }
        }
        samples.indices.forEach { index ->
            compose.onNodeWithTag("suite-all-languages").performScrollToIndex(index)
            compose.onNodeWithTag("suite-language-$index").assertHeightIsAtLeast(64.dp).assertHasClickAction()
            val layoutResults = mutableListOf<TextLayoutResult>()
            compose.onNode(hasText(samples[index]) and hasAnyAncestor(hasTestTag("suite-language-$index")),
                useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getter -> getter(layoutResults) }
            assertTrue(AppLanguage.options[index].first, layoutResults.isNotEmpty())
            assertFalse(AppLanguage.options[index].first, layoutResults.single().hasVisualOverflow)
        }
    }

    @Test fun homeBrandAndSettingsStayReadableAtNarrowLargeTextSize() {
        var opened = false
        compose.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(current.density, fontScale = 1.5f)) {
                SuiteProTheme {
                    Box(Modifier.width(320.dp)) {
                        SuiteProBrandBar(settingsLabel = "Настройки") { opened = true }
                    }
                }
            }
        }
        val brand = compose.onNodeWithTag("suite-pro-brand").assertTextEquals("Tarkastus Pro").assertIsDisplayed()
        val layouts = mutableListOf<TextLayoutResult>()
        brand.performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getter -> getter(layouts) }
        assertFalse(layouts.single().hasVisualOverflow)
        compose.onNodeWithTag("suite-management").assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp).assertHasClickAction().performClick()
        compose.runOnIdle { assertTrue(opened) }
    }

    @Test fun narrowLargeTextCardCanGrowAndKeepsItsClickTarget() {
        var selected = false
        val label = "Benutzerdefinierte technische Unterlagen und erweiterte Zusammenstellung der vollständigen Baustellenprüfberichte"
        compose.setContent {
            val current = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(current.density, fontScale = 1.5f)) {
                SuiteProTheme {
                    Box(Modifier.width(320.dp)) {
                        SuiteProMenuCard(label, SuiteProSymbol.Collection, onClick = { selected = true })
                    }
                }
            }
        }
        val row = compose.onNodeWithText(label).assertHasClickAction().assertIsDisplayed()
        row.assertHeightIsAtLeast(88.dp)
        row.performClick()
        compose.runOnIdle { assertTrue(selected) }
    }
}
