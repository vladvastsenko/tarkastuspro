package fi.vladi.valvontapoytakirja

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import fi.vladi.tarkastuspoytakirja.SuiteProMenuCard
import fi.vladi.tarkastuspoytakirja.SuiteProSymbol

// A valid local receipt is the same signed Play entitlement used for offline Premium, not a trial.
internal fun proPaidSettingsBadge(
    checkoutEnabled: Boolean,
    debug: Boolean,
    preview: Boolean,
    developerOverride: Boolean,
    verifiedReceiptActive: Boolean,
): Boolean = checkoutEnabled && !debug && !preview && !developerOverride && verifiedReceiptActive

@Composable
internal fun ProPremiumSettingsCard(
    paid: Boolean,
    trialDaysRemaining: Int?,
    language: String,
    onClick: () -> Unit,
) {
    val title = when {
        paid -> "Premium · " + subscriptionLabel(language, SubscriptionState.ACTIVE)
        trialDaysRemaining != null -> stringResource(R.string.full_trial_active_days, trialDaysRemaining)
        else -> "Premium"
    }
    SuiteProMenuCard(
        title, SuiteProSymbol.Premium, onClick,
        modifier = Modifier.testTag("pro-premium-settings-card"),
        iconTint = if (paid) Color(0xFFA8750A) else null,
    )
}
