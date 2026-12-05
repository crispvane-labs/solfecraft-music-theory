# Solfecraft: Music Theory (`1.0.0` / `v34`) — Store Compliance, Legal & Data Safety Gate

**Compliance Baseline Date:** 5 December 2026  
**Supersedes / Extends:** `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V33.md`  
**Master Workflow Plan:** `docs/MASTER_PLAN_WORKFLOW_2026.md`  
**Step 9 Store Readiness Kit:** `docs/STORE_READINESS_KIT_STEP9.md`  
**Default Zero-PII Android Application ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*  
**Scope:** `80 / 80` Complete Across 10 Offline Studios & 6 Companion Runtimes

---

## 1. Platform Technical Baselines (Verified 5 December 2026)

| Platform / Store | Requirement Baseline | Solfecraft `1.0.0` / `v34` Status |
| :--- | :--- | :--- |
| **Google Play (Android 16)** | `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, R8 shrinking, 16 KB ELF64 page size, AAB <= 200 MB base cap, zero ungated external links for Families | Compliant (`10.57 MiB` AAB, `4.08 MiB` APK, `pii_hits=0`, only 2 AndroidX native libs (16 KB aligned), offline in-app Privacy Policy dialog, pinned `app/gradle.lockfile`) |
| **Apple App Store / macOS** | Xcode 26 / iOS 26 SDK readiness, `PrivacyInfo.xcprivacy` required keys (`NSPrivacyTracking`, `NSPrivacyAccessedAPITypes`), zero tracking | Compliant (`platforms/apple-swift-shell/PrivacyInfo.xcprivacy`, Swift 6 `2/2` XCTest, Safari Release `** BUILD SUCCEEDED **`) |
| **Chrome Web Store & Firefox AMO** | Manifest V3, <=132-char summary, zero remote code/eval, `<= 2 GB` CWS / `<= 200 MiB` AMO, CWS Limited Use, WCAG 2.2 AA | Compliant (`102`-char summary, `21,188` B Chromium / `21,259` B Firefox `.zip`, `"permissions": ["storage"]`, `"incognito": "split"`, `104/104` WCAG contrast PASS) |
| **Linux / Desktop / HarmonyOS** | Neutral Flatpak app-id without network access, portable Java 17+ CLI, zero-permission HarmonyOS NEXT stage module | Compliant (`org.solfecraft.MusicTheory.flatpak.json`, `49,849` B JAR, `requestPermissions: []`) |
| **GitHub Repository & Supply Chain** | Zero PII/secrets in tracked files & commit history, governance docs, pinned lockfile, CycloneDX 1.5 SBOM, SLSA v1.0 provenance | Compliant (neutral `Solfecraft Contributors <contributors@users.noreply.github.com>`, pre-commit guard, `app/gradle.lockfile`, `sbom.cdx.json`, Node 24 CI opt-in) |

---

## 2. Australian, International Legal & Alphabet Ecosystem Compliance Matrix (`v34`)

- **Australian Privacy Act 1988 (Cth), Statutory Privacy Tort & 10 December 2026 APP 1.7–1.9 ADM Disclosures:** Zero personal data collected or processed in automated decisions; offline in-app Privacy Policy dialog (`ToolsScreen.kt`) and `PRIVACY.md` disclose zero-PII deterministic local processing explicitly.
- **Australian Consumer Law (*Competition and Consumer Act 2010 (Cth)*):** Non-excludable statutory guarantees preserved in `PRIVACY.md`, `TRADEMARK_NOTICE.md`, in-app offline Privacy Policy dialog, and store listing copy; distinct brand (`Solfecraft: Music Theory`) avoids ACL s 18 passing-off.
- **Australian Copyright Act 1968, Spam Act 2003 & Online Safety Act 2021:** 100% original procedural audio/SVG plus verified pre-1931 public-domain & Guidonian pedagogy; zero messaging, chat, UGC, or unsolicited electronic communications.
- **International Law (GDPR, UK GDPR, EU DSA, EU AI Act Art. 50, EU CRA Art. 14, EAA / WCAG 2.2 AA, CCPA/CPRA, COPPA, Texas SB 2420 & California AB 1043):** Zero telemetry, zero external browser links from the app UI, WCAG 2.2 AA contrast (`104/104`) + SC `2.5.7` drag-free single-tap + switch-access step scanner, `SECURITY.md` CRA `24h`/`72h` ENISA intake, pinned `app/gradle.lockfile`, and CycloneDX 1.5 `sbom.cdx.json`.
- **Alphabet & Google Ecosystem Policies:** Full alignment across Alphabet/Google brand disclaimers, Google Play (including Families Policy zero-ungated-link hygiene & non-medical practice pacing disclaimers), Chrome Web Store MV3 & Limited Use, YouTube & YouTube Studio (`-14 LUFS`, `-12 dB` dubbing, `1280x720` thumbnail, `YouthOK`, `SynthNone`), Blogger.com (`clamp()`, single APA 7 `Note.`), Google AdSense (`0.000` CLS, `24px` TFAT), Google Ads destination checks, and Gemini/NotebookLM/Antigravity free-tier-first zero-PII boundaries.

---

## 3. Data Safety & Zero-PII Verification Summary (`v34`)

- **Data Collected:** None (`0` data types)
- **Data Shared:** None (`0` third parties)
- **Network / Mic / Bluetooth / Camera / Calendar Permissions:** None declared
- **Verified Android Release Binaries (`1.0.0` / `v34`):** `app-release.aab` (`11,085,447` B / `10.57 MiB`) and `app-release-unsigned.apk` (`4,280,266` B / `4.08 MiB`), local-build digests in `docs/ROADMAP_STATUS_V34.md`; `pii_hits=0`, only 2 AndroidX native libs (all 16 KB aligned), `0` new permissions
- **Strict Auditor Gate (`audit_project.py --strict`):** `0 error(s), 0 warning(s)` on `github`, `android` and `ios` (clean exported repo), `cws` (Chromium `.zip` with authorized store-only contact flags) and `android` (Release APK). The Release AAB triggers one expected auditor note for AGP `BUNDLE-METADATA/.../proguard.map` (the R8 deobfuscation map Google Play consumes; not a source map; verified `0` PII hits).
