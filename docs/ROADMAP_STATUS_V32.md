# Solfecraft: Music Theory (`1.0.0` / `v32`) — Roadmap & Release-Candidate Status

**Date:** 5 December 2026  
**Milestone Tag:** `v1.0.0-rc1-v32`  
**Prior Sealed Milestone:** `v31` (`docs/ROADMAP_STATUS_V31.md`, `backups/v31-milestone/`)  
**Feature Progress:** `72 / 72` Complete Across All 9 Studios & 6 Offline Runtimes

---

## 1. Phase 9 Features Implemented (Features 65–72 -> `72 / 72`)

| # | Feature | Pure-Kotlin Engine | Compose Card & Screen | Canonical Parity Token |
| --- | --- | --- | --- | --- |
| 65 | YouTube Shorts `9:16` Safe-Zone Stave Previewer (`1080x1920`, `864x1040`, `<=180s`, `YouthOK`) | `YouTubeShortsSafeZoneStaveEngine.kt` | `YouTubeShortsSafeZoneStaveCard` (`LessonScreen`) | `YTShorts-1080x1920-Safe864x1040-180s-YouthOK` |
| 66 | Blogger / AdSense Zero-CLS (`0.000`) & `24px` TFAT Layout Guard + Single APA 7 `Note.` | `BloggerAdSenseClsGuardEngine.kt` | `BloggerAdSenseClsGuardCard` (`HarmonyScreen`) | `CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1` |
| 67 | Zero-PII Family Practice Calendar `.ics` (`RFC 5545`, `20m` Play / `5m` Rest, `0` Attendees) | `FamilyCalendarIcsRoutineEngine.kt` | `FamilyCalendarIcsRoutineCard` (`PathScreen`) | `ICS-RFC5545-20mPlay5mRest-0AttendeePII` |
| 68 | Grounded ABC Music-Sheet Citation Verifier (`MTM_ABC_V1`, 4-bar `K:C` SHA-256 anchor) | `GroundedMusicSheetCitationEngine.kt` | `GroundedMusicSheetCitationCard` (`PathScreen`) | `MTM_ABC_V1-4bars-K:C-AnchorOK-0PII` |
| 69 | WCAG 2.2 AA Switch-Access Step Scanner (`2-Key`, `1200ms`, `250ms` tremor debounce, `>=48dp`) | `SwitchAccessStepScanEngine.kt` | `SwitchAccessStepScanCard` (`ToolsScreen`) | `SwitchScan-2Key-1200ms-Debounce250ms-WCAG22` |
| 70 | School Concert Band Part-Swapper (`Concert Bb` -> Clarinet `C`, Alto Sax `G`, French Horn `F`) | `SchoolBandTransposerEngine.kt` | `SchoolBandTransposerCard` (`HarmonyScreen`) | `BandSwap-ConcertBb-ClarC-AltoG-HornF` |
| 71 | Inclusive Dalcroze Seated Movement & Posture Rhythm Game (`SeatedSafe`, 4 cues, `15m` stretch) | `DalcrozeMovementPostureEngine.kt` | `DalcrozeMovementPostureCard` (`LessonScreen`) | `Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive` |
| 72 | Printable A4 (`595x842` pt) 8-Card Ink-Saving White SVG Flashcards (RFC-6962 sealed) | `PrintableFlashcardGridEngine.kt` | `PrintableFlashcardGridCard` (`ToolsScreen`) | `PrintSVG-A4-8cards-InkSave-RFC6962OK` |

---

## 2. 6-Runtime Parity & Lifecycle Hardening (`v32` RC)

- **Cleared Brand Identity:** `Solfecraft` / `Solfecraft: Music Theory`, zero-PII default Git `applicationId = "org.solfecraft.musictheory"` (opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved).
- **Dual-Target Store vs. GitHub Zero-PII Split:** All Git-tracked source files, tests, and documentation use neutral `Solfecraft Contributors <contributors@users.noreply.github.com>`; local-only git-ignored `platforms/webextension-mv3/store-attribution.local.json` injects verified store publisher attribution strictly in memory into packaged `dist/*.zip` archives.
- **Supply Chain & Governance:** Root `README.md`, `LICENSE`, `PRIVACY.md` (10 Dec 2026 AU APP 1.7–1.9 ADM, EU AI Act Art. 50, CWS Limited Use, Play Families, ACL), `SECURITY.md` (OWASP MASVS v2.1 + EU CRA Art. 14), `TRADEMARK_NOTICE.md`, `THIRD_PARTY_NOTICES.md`, Apple `PrivacyInfo.xcprivacy`, and CycloneDX 1.5 `sbom.cdx.json`.
- **Canonical Phase 9 Parity Vector:** `YTShorts-1080x1920-Safe864x1040-180s-YouthOK|CLSGuard-0.000-Buf24px-TFATSafe-APA7Note1|ICS-RFC5545-20mPlay5mRest-0AttendeePII|MTM_ABC_V1-4bars-K:C-AnchorOK-0PII|SwitchScan-2Key-1200ms-Debounce250ms-WCAG22|BandSwap-ConcertBb-ClarC-AltoG-HornF|Dalcroze-SeatedSafe-4cues-Stretch15m-Inclusive|PrintSVG-A4-8cards-InkSave-RFC6962OK`

---

## 3. Verified RC Metrics (Final Step 8 Seal)

- **Android Unit Tests & Lint:** `161` JUnit suites / `466` tests passed (`0` failures, `0` errors), `lintDebug` & `lintVitalRelease` `0` Fatal/Error findings
- **Physical Pixel 11 Pro XL UI Tests (`org.solfecraft.musictheory`):** `193 / 193` passed (`OK (193 tests)` in `260.85s`), 4 Phase 9 visual screenshots verified across Midnight, Sheet Light, Dyslexia Pastel, and E-Ink themes, cold start `1,167 ms` (`0` crashes)
- **Android Release Artifacts (`1.0.0`):**
  - `app-release.aab`: `11,002,252` B (`10.49 MiB`), SHA-256 `eb6d88ab414f838c46d1421ccb21ff9c8b4abffc8efb84907a78da26c1ee3921`, `pii_hits=0`, `custom_so=[]`, `elf64_non16k=[]`
  - `app-release-unsigned.apk`: `4,245,530` B (`4.05 MiB`), SHA-256 `9308df19180424188fd9ffccdeaf8e371dea5c8167cbcaaeb5f0595570287869`, `pii_hits=0`, `custom_so=[]`, `elf64_non16k=[]`
- **Offline PWA (`mtm-offline-pwa-1.0.0.zip`):** `21` entries, `56,123` B, `11/11` Node tests, live Service Worker cache `mtm-universal-vault-v12` (`21` cached shell files, `0` console errors)
- **MV3 WebExtensions:** Chromium `20,140` B, Firefox `20,211` B, `2/2` Node tests, Safari macOS Release `xcodebuild` (`** BUILD SUCCEEDED **`)
- **Desktop POSIX JVM (`mtm-universal-vault-cli-1.0.0.jar`):** `16` entries, `46,820` B
- **Apple Swift 6 Core:** `2/2` XCTest passing + `PrivacyInfo.xcprivacy` verified
