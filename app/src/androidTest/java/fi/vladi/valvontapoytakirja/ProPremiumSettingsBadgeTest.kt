package fi.vladi.valvontapoytakirja

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

@RunWith(AndroidJUnit4::class)
class ProPremiumSettingsBadgeTest {
    @get:Rule val compose = createComposeRule()

    @OptIn(ExperimentalTestApi::class)
    @Test fun onlyPaidExistingIconRendersGoldAndTrialHasItsOwnLabel() {
        val paid = mutableStateOf(false)
        val trial = mutableStateOf<Int?>(null)
        compose.setContent {
            MaterialTheme { ProPremiumSettingsCard(paid.value, trial.value, "en") {} }
        }
        val row = compose.onNodeWithTag("pro-premium-settings-card")
        fun hasGold(): Boolean {
            val pixels = row.captureToImage().toPixelMap()
            return (0 until pixels.height).any { y ->
                (0 until pixels.width).any { x ->
                    val color = pixels[x, y]
                    abs(color.red - 168f / 255f) < .02f &&
                        abs(color.green - 117f / 255f) < .02f &&
                        abs(color.blue - 10f / 255f) < .02f
                }
            }
        }
        compose.onNodeWithText("Premium").assertExists()
        assertFalse(hasGold())
        compose.runOnIdle { trial.value = 7 }
        compose.onNodeWithText("Premium trial: 7 days left").assertExists()
        assertFalse(hasGold())
        compose.runOnIdle { paid.value = true }
        compose.onNodeWithText("Premium · " + subscriptionLabel("en", SubscriptionState.ACTIVE)).assertExists()
        assertTrue(hasGold())
    }
}
