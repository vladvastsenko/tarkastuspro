# Expansion to 25 languages — staged rollout

Scope: Tarkastus Pro only. Existing 14 selectable languages and stored reports remain unchanged. UI language, PDF language and construction country remain independent.

## Prepared locales

| Code | Native name | Android XML (both modules) | Report dictionaries, core PDF captions, offline guide | Selectable |
|---|---|---|---|---|
| pt | Português | 421 keys packaged | prepared, lookup integrated | no |
| cs | Čeština | 421 keys packaged | prepared, lookup integrated | no |
| ro | Română | 421 keys packaged | prepared, lookup integrated | no |
| hu | Magyar | 421 keys packaged | prepared, lookup integrated | no |
| el | Ελληνικά | 421 keys packaged | prepared, lookup integrated | no |
| sk | Slovenčina | 421 keys packaged | prepared, lookup integrated | no |
| bg | Български | 421 keys packaged | prepared, lookup integrated | no |
| hr | Hrvatski | 421 keys packaged | prepared, lookup integrated | no |
| sl | Slovenščina | 421 keys packaged | prepared, lookup integrated | no |
| uk | Українська | 421 keys packaged | prepared, lookup integrated | no |
| is | Íslenska | 421 keys packaged | prepared, lookup integrated | no |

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

Explicit-locale lookup functions now consume the prepared dictionaries in both report modules and their core PDF rendering paths. Plan captions, first-launch guide and offline guide lookup have been integrated. AppLanguage remains restricted to the original 14 locales, including the custom PDF selector. The audit requires all 22 staged XML files and checks resource keys and placeholders. Regression tests exercise actual report lookup functions, snapshot notes and the ordinary-photo category.

Verified CI: run 46957724795 passed at 218ee2d6. Runs 46959583368 and 46959640181 passed after packaging all resources and fixing the prior privacy-label test. New resource-resolution test initially failed to compile because two shared R identifiers were incorrect; fixed at 29517132. Runs 46960216008, 46960423894 and 46960517868 still require results. No APK assembled in this stage. No claim of complete device validation, semantic translation review or full PDF render coverage.

## Remaining activation gate

1. Recovery, privacy/consent, subscription-status and collaboration screen captions have been translated (35 per locale, 385 values). First-launch continue and original 14 guides updated. Verify remaining runtime strings and terminology; do not change entitlement/payment/synchronization behavior or the separate Tarkastus Cloud repository.
2. Check any remaining inline PDF, photo and plan strings for fallback. Review technical terminology and legal source context in each language.
3. XML promotion is complete; validate runtime resource resolution and long-text layout. Explicitly test Greek, Cyrillic and diacritic rendering.
4. Only after completeness is demonstrated, add languages to AppLanguage.options and flaggedLabel, adjust coverage tests, and verify independent UI/PDF/country selection.
5. Verify report creation/export, historic reports, backups and restoration; run CI on the actual activation commit. Device checks and full PDF rendering remain outstanding.
6. No APK assembly until separately requested. Premium logic and Tarkastus Cloud remain unchanged.

## Catalog scope

National source profile version 2026-12-02.14 adds 25-language technical notes and references to Mapei's official German documentation library and Shower System Decor information. These references are not verified selectable waterproofing systems. Product-specific requirements, compatibility and complete official technical instructions must be confirmed before adding selectable Mapei systems. No invented limits or approvals.

## Update: Norwegian catalogs

Country profile version 2026-12-02.15 adds SINTEF TG 2402 and Mapei Norway FAQ, and source pointers for ARDEX TG 2101/20339, Kiilto KeraPro TG 20671 and Schönox HA PRO TG 20958. The Norwegian Mapei candidate list deliberately uses component names consistent across the accessible TG document representations. Text and rendered pages of TG 2402 showed different revisions (27 October 2026 vs 2020/2023); conflicting names, numeric consumption defaults and automatic moisture limits are excluded until reconciled. The current published registry lists validity through 1 May 2031. No universal approval or cross-market compatibility is inferred. Other manufacturers' Norwegian sources remain reference-only. Weber Norway pages identified as discontinued were not added as active catalog options.
