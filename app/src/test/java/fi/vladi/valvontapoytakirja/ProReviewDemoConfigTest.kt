package fi.vladi.valvontapoytakirja

import java.security.MessageDigest
import org.junit.Assert.*
import org.junit.Test

class ProReviewDemoConfigTest {
    private val sampleCode = "PRO-" + "0".repeat(24) // Synthetic test input, not a production code.
    private val digest = MessageDigest.getInstance("SHA-256")
        .digest(sampleCode.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

    @Test fun exactCodeAndTrimOnlyAreAccepted() {
        val config = proReviewConfig(true, false, false, true, false, digest)
        assertTrue(config.available)
        assertTrue(config.accepts(sampleCode))
        assertTrue(config.accepts("  " + sampleCode + "\n"))
        assertFalse(config.accepts(sampleCode.lowercase()))
        assertFalse(config.accepts(sampleCode.replace("PRO-", "CLOUD-")))
        assertFalse(config.accepts("PRO-" + "1".repeat(24)))
    }

    @Test fun normalDebugPreviewDeveloperAndMisconfiguredReleaseFailClosed() {
        listOf(
            proReviewConfig(false, false, false, true, false, digest),
            proReviewConfig(true, true, false, true, false, digest),
            proReviewConfig(true, false, true, true, false, digest),
            proReviewConfig(true, false, false, false, false, digest),
            proReviewConfig(true, false, false, true, true, digest),
            proReviewConfig(true, false, false, true, false, ""),
            proReviewConfig(true, false, false, true, false, "x".repeat(64)),
        ).forEach {
            assertFalse(it.available)
            assertFalse(it.accepts(sampleCode))
        }
        assertFalse(productionReviewConfig().available)
    }
}
