# Palokatkopöytäkirja — initial specialized editor

The editor is a documentation tool, not a fire resistance calculator. Product selections are hints only; verify the complete installation against the approved design, applicable ETA or other suitability evidence, DoP and current manufacturer's installation instructions. Do not equate heat resistance, reaction-to-fire class or a linear joint seal approval with an approved penetration seal.

## Sources checked
- Sewatek documentation guidance: https://sewatek.com/dotag/ (installation/measurement and inspection/maintenance forms linked; DOCX binaries not accessible through the research interface on 2026-12-02).
- Sewatek product documentation: https://sewatek.com/tuotekelpoisuus/
- Hilti collars and wraps: https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_COLLARS_WRAPS_BANDAGES_7131
- Soudal application system: https://www.soudal.co.uk/pro/applications/fireproof-cable-ducts-and-pipe-penetrations
- Bison: https://www.bison.net/en-en/products/bis-fire-place-seal-cq-530g12-l143 — this is a fireplace sealant, not evidence of an approved penetration seal; Bison is available only as a manual manufacturer entry until appropriate official evidence is identified.

No product receives an automatic EI rating or automatic approval. A human inspector may record a finding, and an accepted finding requires identification, design detail, structure, service, manufacturer, product, suitability reference and fire-resistance entry. A change to an accepted entry resets the finding to pending. Templates reuse product/design hints only, not site data, approvals, measurements, signatures, plans or photos.

Reports use existing atomic CustomStore records tagged by template ID, with a separate visible list, shared project profiles, ZIP compatibility and Drive allowlist. PDF labels are projected into the independent PDF language; the original stable values remain unchanged. The PDF has its own file prefix, explicit signature and optional plans with numbered markers.

Initial scope: no automatic compliance calculation, no comprehensive ETA applicability matrix, no official Sewatek form reproduction, no certification of the generated report. Real-device tests and a manufacturer-by-manufacturer catalog audit remain necessary.

## 2026-12-02 catalog and data audit
- Sewatek approval table: https://sewatek.com/tuotekelpoisuus/ — add SWT-105, variants of S/H and conversion collars, keep product designation separate from actual design detail.
- Hilti sealants, coating and mortar: https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_SEALANTS_SPRAY_7131 ; boards: https://www.hilti.fi/c/CLS_FIRESTOP_PROTECTION_7131/CLS_FIRESTOP_BOARDS_7131 ; sleeves, collars and wraps: manufacturer category pages. Product names are not an ETA applicability matrix.
- Soudal penetration system: https://www.soudal.co.uk/pro/applications/fireproof-cable-ducts-and-pipe-penetrations ; remove Soudaseal FR from suggestions pending penetration-specific evidence. Add Soudacompound FR and FIREBOARD 1-S/2-S as documentation hints, no prefilled EI or ETA. Existing entries are retained.
- Bison manual entry only; suitability evidence remains required for an accepted observation.
- Stable report-local numbers survive deletion; prior records migrate without discarding legacy fields. Separate required/documented EI, drawing ID, insulation, annular gap, spacing, backing, fixings, revision. Changing product clears stale evidence fields. Evidence changes invalidate explicit report signature and affected accepted findings; PDF language alone does not. Missing plan image blocks firestop PDF export rather than silently producing incomplete evidence.

## Technical source recheck, 2026-12-02
The following references are offered in the editor as links, not automatically inserted as evidence or a rating:
- Sewatek ETA 12/0045 (2024-08-26), https://sewatek.com/wp-content/uploads/Sewatek_ETA_12-0045.pdf — LVP, S/H installation frames, D2 and leak detector. Annex 1 lists applicable configurations, Annex 2 insulation and Annex 3 measurement. Cover and relevant text inspected.
- Sewatek ETA 24/0670 (2026-06-03), https://sewatek.com/wp-content/uploads/ETA-24-0670.pdf — collars, special collars, multi penetration and wrap. Replaces 2024-08-26 version. Cover inspected.
- Sewatek ETA 20/0260 (2026-06-04), https://sewatek.com/wp-content/uploads/ETA_20-0260.pdf — SWT-100 and SWT-105. Replaces 2024-08-26 version. Cover and applicability text inspected; Annex 1 classifications depend on assembly, construction and service. 
- Hilti Finnish product pages: CFS-C P ETA 10/0404; CFS-B ETA 10/0212; CFS-S ACR ETA 10/0292 and 10/0389; CFS-F FX ETA 10/0109. These identifiers are manufacturer listings, not a fully inspected ETA applicability matrix.
- Soudal ETA 24/0637 (2024-09-26) describes FIREBOARD 1-S/2-S systems. Soudawrap FR, SOUDAGRAPHITE FR and Soudagum FR CP are separately assessed components used in configurations defined by Annex A; ACRYRUB FR PS also appears in the assembly details. Parsed PDF text was available; page screenshot access failed. Soudal ETA 13/0335 v02 (2021-10-11) is a linear joint/gap assessment, not independent evidence for a penetration seal. Its cover screenshot was also inaccessible. The Soudal UK published system guidance includes Firecryl FR, Soudafoam FR 2K and Fire Blanket; this is not an ETA for the installed penetration. Further product names are documented at https://www.soudal.com/nl-be/pro/toepassingen/brandwerende-buis-en-kabeldoorvoeren .
- Bison manual entry: no penetration-specific ETA identified in the inspected official sources. Fireplace sealant is excluded from suggestions.
- Sewatek's two DOCX forms could not be opened from their public links; requirements in https://sewatek.com/dotag/ were used instead.

## Data and interface recheck
Added pipe wall thickness, pipe end configuration, insulation arrangement/density/length, construction density, specific ETA annex/detail, quantities and separate ambient/substrate temperature and RH; localized across 14 languages. An explicit documented EI time below the requirement is flagged where the two entries are unambiguous. A known standalone linear-joint ETA is flagged for Firecryl FR. This is not a classification engine. Accepted observations missing required supporting evidence cannot be exported until corrected or marked uninspected.
Fire reports now display the attachment working state to the parent screen, flush drafts on activity stop, and identify photos by stable passage number in PDF. Signature follows the observations. Restore validates staged fire records and evidence before installing the ZIP. Drive validates actual readable firestop images before accepting records; existing shared-file conflict and entitlement rules remain in force. Physical two-device Drive tests and Android 16 PDF/UI instrumented tests remain outstanding. No APK assembled in the audit workflow.

## Final review — reference conflicts and field navigation
Sewatek product page for Muunnosmansetti cites ETA 20/0260, but the original Eurofins assessment 24/0670 section 1.2 explicitly covers special collars for metal-to-plastic transitions; the 20/0260 cover names only SWT-100 and SWT-105. Retain the assessment link and product page, not an automatic claim. Check the current DoP and relevant annex for the exact installed configuration. Hilti CFS-C EL: ETA 14/0085; CFS-W SG/EL: ETA 10/0405; CFS-C P link now points to the specific product. Hilti CFS-S ACR technical manual distinguishes ETA 10/0292 (penetrations) and 10/0389 (linear joints); standalone linear-joint references 13/0335, 10/0389, 24/0967 are flagged. The catalog remains reference-only, Bison remains manual. 
Added passage search by number, drawing ID and location, status filtering and duplication of reusable design/product data without site observations, actual measurements, photos, pins or approval. All 14 languages have new labels. No changes to Valvonta editor, Cloud app, or APK workflows.
