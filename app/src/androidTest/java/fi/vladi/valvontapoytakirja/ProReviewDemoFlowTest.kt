package fi.vladi.valvontapoytakirja

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ProReviewDemoFlowTest {
    @get:Rule val compose = createComposeRule()

    @Test fun demoUsesRealCodeUiAndSampleBackupWithoutTouchingTrialOrDrive() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val trial = context.getSharedPreferences("pro_installation_trial", Context.MODE_PRIVATE)
        val before = trial.all
        val sample = "PRO-" + "0".repeat(24) // Test-only fixture, not available in a shipped APK.
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(sample.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }
        val config = ReviewDemoConfig(enabled = true, verifier = digest)
        val review = ProReviewAccessStore(context, config)
        assertFalse(productionReviewConfig().available)
        assertTrue(review.deactivate())
        try {
            compose.setContent {
                MaterialTheme {
                    Column(Modifier.verticalScroll(rememberScrollState())) { ProReviewAccessSection(review) }
                }
            }
            compose.onNodeWithText("Google Play review access").performClick()
            val field = compose.onNode(hasSetTextAction())
            field.performTextInput("PRO-" + "1".repeat(24))
            compose.onNodeWithText("Activate").performClick()
            compose.onNodeWithText("Invalid or unavailable review access.").assertExists()
            assertFalse(review.active())
            field.performTextReplacement(sample)
            compose.onNodeWithText("Activate").performClick()
            compose.onNodeWithText("Review access active · sample data only").assertExists()
            assertTrue(ProReviewAccessStore(context, config).active())
            assertFalse(ProReviewAccessStore(context, config.copy(verifier = "1".repeat(64))).active())
            assertFalse(PremiumAccess.canUseDrive())
            compose.onNodeWithTag("pro-review-open-demo").performScrollTo().performClick()
            compose.waitUntil(10_000) {
                compose.onAllNodesWithTag("pro-review-demo-panel", useUnmergedTree = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithTag("pro-review-sample-backup", useUnmergedTree = true).performScrollTo().performClick()
            compose.waitUntil(20_000) {
                compose.onAllNodesWithText("Sample ZIP backup verified.").fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithText("Open sample folder").performScrollTo().performClick()
            compose.onNodeWithText("Open sample shared PDF").assertExists()
            compose.onNodeWithText("Close demo").performScrollTo().performClick()
            compose.onNodeWithText("End review access").performClick()
            assertFalse(review.active())
            assertEquals(before, trial.all)
            compose.onNodeWithText("Google Play review access").assertExists()
        } finally {
            review.deactivate()
        }
    }
}
