# Music Theory Master — v28 (`1.0.0`) Store Submission Kit & Release Parity Seal

> **See `ROADMAP_STATUS_V29.md` & `RELEASE_SIGNING_AND_UPLOAD_RUNBOOK_V29.md`:** Adds opt-in zero-secret release signing, hardened `.gitignore`, portable Desktop JAR / Offline PWA ZIP distributions, R8 `mapping.txt` zero-PII audit, and live Pixel 11 Pro XL R8 Release APK smoke verification.

**Date-Stamped Baseline:** 5 December 2026  
**Release Scope:** All 6 feature phases (`v22–v27`, **`48 of 48`** features) promoted to production **`1.0.0`** (`versionCode = 1`) with complete Google Play Store & Chrome Web Store submission kits, zero-PII Privacy Policy, chunk-pure (`IHDR`/`IDAT`/`IEND`) store graphics, hardware verification, and deterministic `backups/v28-milestone/` rollback seal.

---

## 1. Release Readiness Upgrades (`v27` -> `v28` / `1.0.0`)

1. **Android Production Versioning (`app/build.gradle.kts`):** Promoted `versionName` from `"0.1.0"` to `"1.0.0"` (`versionCode = 1`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`) with zero dependency, Gradle, or `AndroidManifest.xml` permission changes.
2. **Google Play Store Submission Kit (`store-assets/google-play/`):**
   - `icon-512x512.png` (`512x512`, 32-bit RGBA, full-bleed square, zero pre-rounded corners/badges)
   - `feature-graphic-1024x500.png` (`1024x500`, 24-bit RGB no-alpha)
   - 4 Phone screenshots (`1080x1920`, `9:16` = `1.78:1 <= 2:1`, 24-bit RGB) framing live verified Pixel 11 Pro XL `v27` captures across all 4 accessible themes
   - 2 7-inch Tablet (`1200x1920`, `10:16`) + 2 10-inch Tablet/Chromebook (`1920x1200`, `16:10`) screenshots (24-bit RGB)
   - `GOOGLE_PLAY_LISTING_COPY.md` (`19/30`-char title, `76/80`-char short description, `<= 4,000`-char full description, zero PII)
3. **Chrome Web Store Submission Kit (`platforms/webextension-mv3/store-assets/` & `docs/`):**
   - `cws-screenshot-1-popup-and-vault-1280x800.png` & `cws-screenshot-2-six-phase-parity-1280x800.png` (`1280x800`, 24-bit RGB)
   - `cws-small-promo-tile-440x280.png` (`440x280`, 24-bit RGB) & `cws-marquee-promo-tile-1400x560.png` (`1400x560`, 24-bit RGB)
   - Strictly excluded from runtime `.zip` archives (`mtm-webextension-chromium-mv3.zip`: `17,477` B; `mtm-webextension-firefox-mv3.zip`: `17,535` B — `< 0.014%` of the verified 5 Dec 2026 **128 MB** CWS cap)
4. **Compliance, Privacy & Automated Gate Hardening:**
   - Added `docs/PRIVACY_POLICY_ZERO_PII.md` and `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md` (5 December 2026 baseline)
   - Extended `platforms/verify_all_platforms.py` with `verify_store_submission_kit()` (verifying all 14 PNG chunk purities, exact pixel dimensions, exact `color_type`, `< 1 MiB` sizes, screenshot aspect ratios `<= 2:1`, listing character limits, `versionName = "1.0.0"`, and zero PII across `store-assets/`)

---

## 2. Verified `1.0.0` (`v28`) Audit Snapshot (5 December 2026)

| Verification Gate | Verified Result |
| :--- | :--- |
| **Android Unit Tests (`testDebugUnitTest --offline`)** | `158` suites / `449` tests — `0` failures, `0` errors, `0` skipped |
| **Android Static Lint (`lintDebug` & `lintVitalRelease`)** | `0` Fatal, `0` Error (`146` non-blocking warnings) |
| **Hardware UI Suite (Pixel 11 Pro XL, Android 16)** | `OK (181 tests)` + verified `versionName=1.0.0` + clean cold launch (`Status: ok`, `AndroidRuntime:E` empty) |
| **Android Release AAB (`app-release.aab`)** | `10,724,939` bytes (`10.23 MiB`) — `pii_hits=0`, `0` custom `.so` libs, all 64-bit AndroidX `.so` libs verified `PT_LOAD p_align = 16384` |
| **Android Release APK (`app-release-unsigned.apk`)** | `4,163,594` bytes (`3.97 MiB`) — `pii_hits=0`, `0` custom `.so` libs, all 64-bit AndroidX `.so` libs verified `PT_LOAD p_align = 16384` |
| **Cross-Platform 6-Runtime & Store Asset Auditor** | `ALL_CROSS_PLATFORM_AUDITS_PASSED` across `root`, `phase1..6`, all 14 store PNGs, listing copy limits, and zero-PII gates |

---

## 3. Sealed Rollback Archive Hierarchy

- **Current (`v28` / `1.0.0`):** `backups/v28-milestone/MusicTheoryMaster-v28-source.tar.gz` (`backups/v28-milestone/RESTORE_V28.md`)
- **Prior Milestones Preserved Intact:** `backups/v27-milestone/` (`48/48` pre-kit), `backups/v26-milestone/` (`40/48`), `backups/v25-milestone/` (`32/48`).
