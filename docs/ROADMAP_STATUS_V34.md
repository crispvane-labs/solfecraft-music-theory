# Solfecraft: Music Theory (`1.0.0` / `v34`) — Roadmap & Release-Candidate Status

**Date:** 5 December 2026  
**Milestone Tag:** `v1.0.0-rc5-v34`  
**Prior Sealed Milestone:** `v33` (`docs/ROADMAP_STATUS_V33.md`, `backups/v33-milestone/`, private GitHub CI runs `47470709995` & `47470709828`)  
**Feature Progress:** `80 / 80` Complete Across All 10 Offline Studios & 6 Companion Runtimes

---

## 1. `v34` End-to-End Workflow Integration, Security & Codebase Fixes

1. **Authoritative 5-Phase / 13-Step Master Plan & Step 9 Store Readiness Kit:**
   - Added `docs/MASTER_PLAN_WORKFLOW_2026.md` mapping Phases 1–5 (Steps 1–13) of the Best-Practice End-to-End Workflow Plan (Baseline: `5 December 2026`).
   - Added `docs/STORE_READINESS_KIT_STEP9.md` covering Google Play Data Safety, EU DSA, 2026 Age Ratings / OS Age-Signal APIs, Closed Testing (`16–20` testers x `14` days), Reviewer Notes, Apple `PrivacyInfo.xcprivacy`, CWS Limited Use, and off-repo signing / `bundletool` checks.
2. **Families Policy & Zero-PII Privacy UI Hardening (`ToolsScreen.kt`):**
   - Replaced the legacy ungated external `Intent.ACTION_VIEW` link (`https://www.curatedtech.au/`) with an in-app **Zero-PII Offline Privacy Policy** `AlertDialog` (`View Offline Privacy Policy`), eliminating ungated external link risk under Google Play Families Policy and removing personal-domain coupling from Git-tracked app UI.
   - Added opt-in dual-target `BuildConfig.STORE_PRIVACY_POLICY_URL` (via git-ignored `keystore.properties` or `MTM_PRIVACY_POLICY_URL`, default empty) displayed read-only inside the dialog if configured for private store builds.
   - Updated `MusicTheoryMasterUiTest.kt` to tap `"View Offline Privacy Policy"`, verify `"Zero-PII Offline Privacy Policy"`, and dismiss cleanly.
3. **Complete Legacy Brand & Neutral Flatpak Alignment (24 Files):**
   - Replaced legacy `"Music Theory Master"` user-facing strings across 14 Kotlin/ProGuard files, 10 companion runtime files (PWA `.scl`, MV3 `popup.css`, Desktop SteamOS/JAR builder, HarmonyOS NEXT `module.json5` / `.ets`), and active documentation (`PRIVACY_POLICY_ZERO_PII.md`, `CROSS_PLATFORM_ARCHITECTURE.md`, `RELEASE_SIGNING_AND_UPLOAD_RUNBOOK_V29.md`, `SECURITY.md`, `THIRD_PARTY_NOTICES.md`, `platforms/webextension-mv3/docs/COMPLIANCE_CHECKLIST.md`).
   - Migrated Linux Flatpak manifest from `au.curatedtech.MusicTheoryMaster.flatpak.json` to neutral `org.solfecraft.MusicTheory.flatpak.json` (`app-id: org.solfecraft.MusicTheory`).
4. **Supply-Chain Lockfile, Android Lint Cleanup & CI Node 24 Opt-In:**
   - Enabled `dependencyLocking { lockAllConfigurations() }` in `app/build.gradle.kts` and generated pinned `app/gradle.lockfile`.
   - Fixed 12 actionable Android Lint issues (`5x HardcodedText` -> `@string/*`, `2x UnusedAttribute` -> `tools:targetApi="31"`, `3x AutoboxingStateCreation` -> `mutableIntStateOf`/`mutableLongStateOf`, `1x ObsoleteSdkInt` -> `mipmap-anydpi`, `1x UseKtx` eliminated).
   - Added `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24: "true"` in `.github/workflows/ci-provenance.yml` to eliminate runner Node 20 deprecation notices.

---

## 2. Verified `v34` RC Metrics (`80 / 80` Complete)

- **Android Unit Tests & Lint:** `162` JUnit suites / `474` tests passed (`0` failures, `0` errors, `0` skipped); `lintDebug` `0` Fatal / `0` Error / `148` Warnings (down from `157` Warnings + `3` Hints in `v33`); `lintVitalRelease` passed; Pixel 11 Pro XL instrumentation test `toolsScreenShowsProgressionBuilderGuitarFretboardDroneIntegrityAndAboutCard` (incl. new offline Privacy Policy dialog) passed on hardware
- **Android Release Artifacts (`1.0.0`):**
  - `app-release.aab`: `11,085,447` B (`10.57 MiB`), local-build SHA-256 `958fe72df7bf9ab93e4ce1cffe45498d1692c8c72b2071f49c45faf5d4feef74`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]`
  - `app-release-unsigned.apk`: `4,280,266` B (`4.08 MiB`), local-build SHA-256 `91386d929098e48d4a477de30aeb509f7e1ad207f4eaeec17945576240f6f41b`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]`
  - R8 `mapping.txt`: `148,991,238` B (`142.09 MiB`), streaming zero-PII scan `0` hits
- **Offline PWA (`mtm-offline-pwa-1.0.0.zip`):** `61,749` B, `22` entries, SHA-256 `06c824b2a353679a56f72fff2bdd1aff91daaadcbe2b72b4cf91596b99bdcdea`, `12/12` Node tests, live browser check `0` console errors
- **MV3 WebExtensions:** Chromium `21,188` B / Firefox `21,259` B, `2/2` Node tests, Safari macOS Release `xcodebuild` `** BUILD SUCCEEDED **`, `104/104` WCAG contrast PASS
- **Desktop POSIX JVM (`mtm-universal-vault-cli-1.0.0.jar`):** `49,849` B, `17` entries, SHA-256 `ac3aed346d3b2cd644ca4f3be0891555f29f1fc3d25ef88ef35a134e0df326c6`, `DESKTOP_JVM_TESTS_PASSED=true`
- **Apple Swift 6 Core:** `2/2` XCTest passing with exact `SWIFT_PHASE1..10_PARITY` + `PrivacyInfo.xcprivacy`
- **HarmonyOS NEXT & 6-Runtime Parity:** `ALL_CROSS_PLATFORM_AUDITS_PASSED` across `root` + `phase1..10` (Android, PWA, MV3, Swift, JVM, HarmonyOS NEXT)
- **Strict Auditor Gate (`audit_project.py --strict`, 5 targets):** `0 error(s), 0 warning(s)` on `github`, `android` and `ios` (clean exported repo), `cws` (Chromium `.zip` with authorized store-only contact flags) and `android` (Release APK). The Release AAB triggers one expected auditor note for AGP `BUNDLE-METADATA/.../proguard.map` (the R8 deobfuscation map Google Play consumes; not a source map; verified `0` PII hits).
