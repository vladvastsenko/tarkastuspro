package fi.vladi.valvontapoytakirja

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import fi.vladi.tarkastuspoytakirja.LocalReportWorkAccess
import fi.vladi.tarkastuspoytakirja.ReportWorkAccess
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineWorkFlowAndroidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun offlineNoticeOffersPremiumDiscovery() {
        var opened = false
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        compose.setContent {
            MaterialTheme { OfflineWorkNotice(onRetry = {}, onLearn = { opened = true }) }
        }
        compose.onNodeWithText(context.getString(R.string.work_offline_learn)).assertIsEnabled().performClick()
        compose.runOnIdle { org.junit.Assert.assertTrue(opened) }
    }

    @Test fun freeCanReadOfflineAndAnAcceptedDraftPersistsThroughLossAndResumes() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = CustomStore(context)
        val fixture = newFireDocument("en").let { it.copy(siteText = "Offline access test " + it.id) }
        val sections = fixture.template.sections.count(::isFireEntry)
        store.saveDocument(fixture)
        val canWork = mutableStateOf(false)
        try {
            compose.setContent {
                MaterialTheme {
                    CompositionLocalProvider(LocalReportWorkAccess provides ReportWorkAccess(canWork.value) { canWork.value }) {
                        FireReportScreen(onBack = {})
                    }
                }
            }
            val open = compose.onNodeWithTag("fire-open-" + fixture.id, useUnmergedTree = true)
            compose.waitUntil(30_000) {
                compose.onAllNodesWithTag("fire-open-" + fixture.id, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
            }
            open.performScrollTo().assertIsEnabled().performClick()
            val add = compose.onNodeWithTag("fire-add-entry", useUnmergedTree = true)
            add.performScrollTo().assertIsNotEnabled()
            compose.runOnIdle { canWork.value = true }
            add.assertIsEnabled().performClick()
            compose.runOnIdle { canWork.value = false }
            add.assertIsNotEnabled()
            compose.waitUntil(15_000) {
                runCatching {
                    store.load().documents.first { it.id == fixture.id }.template.sections.count(::isFireEntry) == sections + 1
                }.getOrDefault(false)
            }
            compose.runOnIdle { canWork.value = true }
            add.assertIsEnabled()
        } finally {
            store.deleteDocument(fixture.id)
        }
    }
}
