# Expansion to 25 languages — staged rollout

Target repository: Tarkastus Pro only. Existing 14 selectable languages and their report data remain unchanged.
Additional locale IDs (ISO language codes, not construction-country codes):

| Code | Native name | Country / general report / firestop / moisture dictionaries | Shared Android inspection UI | Pro Android UI | PDF captions / other runtime strings |
|---|---|---|---|---|---|
| pt | Português | draft complete | draft complete | draft complete | core PDF captions and offline guide drafted; additional runtime strings pending |
| cs | Čeština | draft complete | draft complete | draft complete | supplementary report labels drafted; PDF captions and guide pending |
| ro | Română | draft complete | draft complete | draft complete | supplementary report labels drafted; PDF captions and guide pending |
| hu | Magyar | draft complete | pending | pending | pending |
| el | Ελληνικά | draft complete | pending | pending | pending |
| sk | Slovenčina | draft complete | pending | pending | pending |
| bg | Български | draft complete | pending | pending | pending |
| hr | Hrvatski | draft complete | pending | pending | pending |
| sl | Slovenščina | draft complete | pending | pending | pending |
| uk | Українська | draft complete | pending | pending | pending |
| is | Íslenska | draft complete | pending | pending | pending |

## Source inventory as of 2026-12-02

- app/src/main/res/values-en/strings.xml: 293 string elements.
- tarkastus/src/main/res/values-en/strings.xml: 128 string elements.
- CountryProfileLabels.kt: 10 fields; CustomReportLabels.kt: 36; FireReportLabels.kt: 69; MoistureReportLabels.kt: 114.
- Additional localization surfaces include PdfLabels.kt, general inspection PDF labels, product display names, material captions, CountryProfileNotes.kt, local catalog warnings, the user guide, first-launch screens, plan controls, authentication and synchronization UI strings. Inventory must be expanded to all relevant runtime strings before activation.

Draft dictionaries are in EuropeanLanguageDrafts.kt, EuropeanFireLanguageDrafts.kt and EuropeanMoistureLanguageDrafts.kt.
They contain 229 entries per locale, 2,519 in total. Staged shared Android XML is under localization/pending/<locale>/tarkastus/strings.xml (384 translated strings total as of this stage). Drafts are not runtime resources. They must be reviewed by a fluent speaker familiar with construction terminology; automated coverage is not semantic validation.

## Activation gate

1. Translate all Android resources in both modules, match resource identifiers and positional format specifiers, use proper Android escaping. Complete PDF captions, technical notices, material labels and local source guidance. Original legal document titles and user-entered values stay unchanged.
2. Integrate the four staged dictionaries with the existing lookup functions, preserve the current keys and stored data codes. Do not equate language and construction country; keep UI language, PDF language and country independent.
3. Move validated XML to values-<language> in the corresponding modules. Verify no English/Finnish fallback for translated UI or PDF fields, font coverage for Greek/Cyrillic and diacritics, long text and line wrapping.
4. Only then add locale to AppLanguage.options and flaggedLabel, update tests that assert supported-language coverage, and verify language choice in both report activities and every PDF selector. Adapt the staging test as each locale is promoted.
5. Run the existing no-APK Plan audit (Kotlin compilation and JVM/Robolectric tests); perform device tests for language switching, report creation/export, backup/restore and old data before declaring complete.
6. Do not change Premium logic or the separate Tarkastus Cloud repository. No APK during this stage.

## Verification status

Dictionary count and non-empty values verified for all 11 draft languages. For three shared XML drafts the English keys/order and positional format placeholders were checked when generating files. Added JUnit regression tests and a staged-resource audit. No full Android CI result or actual PDF rendering confirmed yet. Current selectable languages: 14. Target: 25.

## Update: 2026-12-02 — second translation stage

Portuguese, Czech and Romanian now have staged XML in both modules, 421 keys each (1,263 across the three languages). Shared resources for the remaining eight locales are still pending. All eleven pending locales have the five additional shared inspection dictionaries (42 keys per locale, 462 total) and guide-reminder/catalog warning captions (10 per locale, 110 total). Portuguese has all 89 unique keys in the two PdfLabels maps and 21 offline guide sections drafted. The guide deliberately avoids repeating potentially outdated claims about verification and subscription availability; actual runtime behavior must be checked before activation. Draft dictionaries are not wired into the runtime, and no new locale is selectable. Other hard-coded PDF/plan/product labels still require inventory and translation; no claim of complete PDF rendering or full semantic review. Existing 14 languages remain active. New JUnit coverage and source checks protect staged keys. No APK assembled.
