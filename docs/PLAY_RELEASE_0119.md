# Tarkastus Pro Android: Google Play release candidate 0.1.19

- Package: `fi.vladi.tarkastuspro`; min API 26; target API 36; version code 20 (previous pinned candidate 0.1.18/code 19). Check that Play Console has not already used 20 before uploading.
- The previous verified PDF/editor and save/share behavior is retained; the legacy Android 8 test APK differed from the underlying product source only in its test workflow.
- Start the seven-day trial explicitly in Premium settings: no payment, card, Tarkastus account, or automatic renewal. The trial unlocks the catalog, offline work, local backups and, with internet and a selected folder, Google Drive. Expiry never purchases anything or deletes local reports.
- The existing diamond in Settings turns gold only for a valid paid Play entitlement, including a still-valid offline receipt. The trial keeps its own days-left label and the ordinary icon.
- Production uses the existing Pro AdMob IDs, UMP consent/privacy choices, and no QA/developer override or UMP diagnostics. The isolated `.trialqa` APK is not in this candidate.
- If the established `PRO_PLAY_LICENSE_KEY`, `PRO_KEYSTORE_B64`, `PRO_KEYSTORE_PASSWORD`, and `PRO_KEY_ALIAS` are not all configured, a private signing job cannot run. No unsigned validation bundle is provided for upload. The signing path verifies the known Pro upload fingerprint; confirm the same fingerprint in Play Console before upload.
- Before a production rollout, use a real licensed Play internal-test install to verify paid subscribe/restore, Free/Premium/ads, the paid badge, and Drive in an appropriate test folder. Neither CI nor an independently signed APK verifies a real Play purchase.
- The workflow does not contact Play Console or publish the app.

## App access for Google Play review

In the English UI: Settings (gear) → Premium → Google Play review access → Review access code → Activate → Review demo. Use the private **Pro-specific** code provided by the owner; never reuse another app's code. No code appears in this repository. The release includes only a high-entropy credential's one-way verifier; the ordinary debug and QA APKs contain neither a usable verifier nor a review entry.

The review area demonstrates the local materials catalog, actual inspection PDF renderer, local ZIP flow, and a clearly marked simulated shared-PDF folder using sample data. It requires no Google account and does not change subscription/trial state, access real reports or Google Drive, or change ordinary user/scoped Play behavior. Real paid Play approval, public behavior, advertising, and Drive must still be checked in a regular licensed test installation. Reviewers can exit or end the sample access at any time. Credentials do not expire on the reviewer device; updating the release with a newly generated verifier invalidates old activations.
