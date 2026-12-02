# Expansion to 25 languages — active in Pro

Scope: Tarkastus Pro only. The original 14 selectable languages are retained, and 11 additional locales are active. Stored report data remain unchanged. UI language, PDF language and construction country remain independent.

## Prepared locales

| Code | Native name | Android XML (both modules) | Report dictionaries, core PDF captions, offline guide | Selectable |
|---|---|---|---|---|
| pt | Português | 421 keys packaged | lookup integrated | yes |
| cs | Čeština | 421 keys packaged | lookup integrated | yes |
| ro | Română | 421 keys packaged | lookup integrated | yes |
| hu | Magyar | 421 keys packaged | lookup integrated | yes |
| el | Ελληνικά | 421 keys packaged | lookup integrated | yes |
| sk | Slovenčina | 421 keys packaged | lookup integrated | yes |
| bg | Български | 421 keys packaged | lookup integrated | yes |
| hr | Hrvatski | 421 keys packaged | lookup integrated | yes |
| sl | Slovenščina | 421 keys packaged | lookup integrated | yes |
| uk | Українська | 421 keys packaged | lookup integrated | yes |
| is | Íslenska | 421 keys packaged | lookup integrated | yes |

## Source inventory, 2026-12-02

- 293 Pro + 128 shared Android string elements per locale: 4,631 translated values in 22 staged files under `localization/pending/<locale>/<module>/strings.xml`. The same 22 files are now packaged in each module's values-<language> directory; the audit requires equality with staged source.
- Country, custom report, firestop and moisture dictionaries: 229 fields per locale, 2,519 values.
- 89 core PDF captions per locale, 979 values, shared through EuropeanReportText.
- 43 shared inspection keys per locale, 473 values, including the empty ordinary-photo category key.
- Offline user guide: 21 sections per locale, 231 sections.
- Nine groups of national source notes: 99 translations. New national snapshots contain notes for all 25 languages; old snapshots retain their original source versions and notes.
- Plan, plan annotation, ZIP-operation, template and supplementary report captions: 385 values.
- Product descriptions: 49 suffixes per locale, 539 values. Trade names and persisted material identifiers are preserved.
- Guide reminder and catalog warning captions: 110 values.

## Integration and verification

Explicit-locale lookup functions now consume the prepared dictionaries in both report modules and their core PDF rendering paths. Plan captions, first-launch guide and offline guide lookup have been integrated. AppLanguage exposes all 25 locales from c12a3c6; the custom PDF selector consumes the same registry. The audit requires all 22 staged XML files and checks resource keys and placeholders. Regression tests exercise actual report lookup functions, snapshot notes and the ordinary-photo category.

Verified CI: run 46960756352 passed XML, Kotlin and Robolectric tests with Android resources enabled. Run 46961785775 passed on the actual activation commit c12a3c6d3c9e801177756cb79cf57138dc487120. No installable APK assembled in this stage. No claim of complete device validation, semantic translation review or full PDF render coverage.

## Post-activation validation

1. Recovery, privacy/consent, subscription-status and collaboration screen captions have been translated (35 per locale, 385 values). First-launch continue and original 14 guides updated. Verify remaining runtime strings and terminology; do not change entitlement/payment/synchronization behavior or the separate Tarkastus Cloud repository.
2. Check any remaining inline PDF, photo and plan strings for fallback. Review technical terminology and legal source context in each language.
3. XML promotion and Robolectric resource resolution checks passed; validate long-text layout on physical devices. Explicitly test Greek, Cyrillic and diacritic rendering.
4. AppLanguage.options and flaggedLabel include all 25 languages. Coverage tests and persistence of language independent of country passed at activation.
5. Verify report creation/export, historic reports, backups and restoration; CI passed on the activation commit. Device checks and full PDF rendering remain outstanding.
6. No APK assembly until separately requested. Premium logic and Tarkastus Cloud remain unchanged.

## Catalog scope

National source profile version 2026-12-02.14 adds 25-language technical notes and references to Mapei's official German documentation library and Shower System Decor information. These references are not verified selectable waterproofing systems. Product-specific requirements, compatibility and complete official technical instructions must be confirmed before adding selectable Mapei systems. No invented limits or approvals.

## Update: Norwegian catalogs

Country profile version 2026-12-02.15 adds SINTEF TG 2402 and Mapei Norway FAQ, and source pointers for ARDEX TG 2101/20339, Kiilto KeraPro TG 20671 and Schönox HA PRO TG 20958. The Norwegian Mapei candidate list deliberately uses component names consistent across the accessible TG document representations. Text and rendered pages of TG 2402 showed different revisions (27 October 2026 vs 2020/2023); conflicting names, numeric consumption defaults and automatic moisture limits are excluded until reconciled. The current published registry lists validity through 1 May 2031. No universal approval or cross-market compatibility is inferred. Other manufacturers' Norwegian sources remain reference-only. Weber Norway pages identified as discontinued were not added as active catalog options.

## Update: additional Norwegian and French catalog systems

Profiles 2026-12-02.16 and .17 add Norwegian candidates from the publicly available SINTEF TG 20671 (Kiilto KeraPro), TG 20958 (Schönox HA PRO), and TG 2101 (Ardex 7+8/8+9/8+9 LW). All three pages of each approval were checked visually. Candidate primers are restricted to the documented higher-vapour-resistance variants. Adhesives are restricted to named tested products; the Schönox Q series remains manual because its specific adhesive names are not listed. Mixed membranes or manufacturers require further evidence; no inferred transitions. Source identifiers are recorded per selected product. No automatic consumption or RH limits are introduced by this change.

Weber France: the public walk-in-shower guide describes hydro stop (floor waterproofing, SEL) and protec (wall water protection, SPEC), with surface-specific adhesive choices, BE14, AR12, PM12, weberepox easy and weberfug 881. This is a conservative candidate assembly, not universal interchangeability. Unspecified drain collars, primers and other site conditions remain manual. Verify the current product sheet, heating, substrate, exposure, and drain before acceptance. A direct Mapei Norwegian installation-manual reference is also retained; conflicting numerical values between Mapei publications remain manual.

CI for the catalog revisions 1111c7e and 91fba90 is separate from the successful locale activation CI. Premium entitlement, payment and synchronization behavior and the Tarkastus Cloud repository are unchanged.
