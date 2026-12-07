# Solfecraft: Music Theory (`1.0.0` / `v66` Pre-Launch RC) — Master End-to-End Workflow Plan

**Workflow Standard:** Best-Practice End-to-End Workflow Plan (5 Phases / 13 Steps)  
**Compliance Baseline Date:** 7 December 2026  
**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)  
**Default Zero-PII Package ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*  
**Current Milestone:** `v1.0.0-rc37-v66` (**Pre-Launch RC — `400 / 400` Live Offline Features** + Hardened Manifest/16KB Packaging + Bundled `OFL-1.1`/`Apache-2.0`/`CC0-1.0` Assets)

---

## Executive Summary & End-to-End Status Matrix (Phases 1–5 / Steps 1–13)

| Phase | Step | Workflow Gate | Current Status | Authoritative Evidence / Remaining Action |
| :--- | :---: | :--- | :--- | :--- |
| **Phase 1** | **1** | Problem Framing & Zero-PII Architecture Selection | **COMPLETE** | 100% offline, zero-account, zero-telemetry, zero-network architecture across 6 runtimes (`docs/CROSS_PLATFORM_ARCHITECTURE.md`) |
| **Phase 1** | **2** | Feasibility Plan, Pros/Cons/Risks & Date-Stamped Policy Gate (`7 Dec 2026`) | **COMPLETE** | Android 16 (`API 36`) + 16 KB ELF64, Xcode 26 / `PrivacyInfo.xcprivacy`, MV3 `<=132`-char / zero remote code, AU + Intl + Patent FTO + Alphabet matrix (`docs/PATENT_FTO_AND_GLOBAL_STORE_AUDIT_V35.md`) |
| **Phase 1** | **3** | Multi-Jurisdiction Trademark, Common-Law & Namespace Clearance (`q`, `p`, `z`) | **COMPLETE** *(Optional TM Headstart Ready)* | Cleared distinctive brand **Solfecraft: Music Theory** (`org.solfecraft.musictheory`); optional Nice Class 9/41/42 IP Australia pre-filing brief ready (`docs/TM_HEADSTART_SPEC_SOLFECRAFT.md`) |
| **Phase 2** | **4** | Isolated Workspace, Zero-PII Local Git & Dual-Target Build Split | **COMPLETE** | Neutral Git author (`Solfecraft Contributors`), strict `.gitignore`, `.git/hooks/pre-commit`, git-ignored `keystore.properties` + `MTM_PRIVACY_POLICY_URL` + `store-attribution.local.json`, zero personal domains in tracked files |
| **Phase 2** | **5** | Iterative Modular Development (`304/304`) with 4 Refinement Options & WCAG 2.2 AA | **COMPLETE (`v63`)** | 38 studios / 304 features, `190` JUnit suites (`698` tests), `197` Pixel UI tests, `104/104` WCAG 2.2 AA contrast, `4,000` motor/sensory stress checks, rollback archives `v25`–`v63` |
| **Phase 3** | **6** | OWASP Hardening, Pinned Lockfile, CycloneDX SBOM & Size Optimization | **COMPLETE (`v63`)** | OWASP MASVS v2.1 & MV3 Strict CSP, `150/150` Merkle tamper rejections, pinned `app/gradle.lockfile`, CycloneDX 1.5 `sbom.cdx.json`, chunk-pure PNGs, R8 shrinking, full governance docs |
| **Phase 3** | **7** | Unified RC Functional, Accessibility, PII & Compliance Gate | **COMPLETE (`v63`)** | `verify_all_platforms.py` (`root` + `phase1..38`), `audit_project.py --strict` (`0` errors / `0` warnings across `github`, `android` repo, `ios` repo, `cws` zip, Release APK), 16 KB ELF64 check, zero personal domains in `HEAD` |
| **Phase 4** | **8** | Private GitHub Backup, CI Provenance & Security Verification `[Touch ID required]` | **VERIFIED (`v40`) / DELTA READY (`v63`)** | Private GitHub Enterprise repo synced at `v1.0.0-rc11-v40` (CI Run `47706472455` green, SLSA v1.0 verified, Dependabot + Secret Scanning + Push Protection active); push `v1.0.0-rc34-v63` under Touch ID |
| **Phase 4** | **9** | Store Readiness Kit & Staged Track Submission `[Touch ID required]` | **PRIVACY URL LIVE / SUBMISSION OUTSTANDING** | Live hosted HTTPS Privacy Policy verified (`HTTP/2 200`); complete copy, graphics, Data Safety, EU DSA, 2026 Age Ratings, Closed Testing (`16–20` testers x `14` days) tracker & signing runbook in `docs/STORE_READINESS_KIT_STEP9.md`; off-repo signing & upload require Touch ID |
| **Phase 4** | **10** | Store Reviewer Approval Loop | **STANDING / OUTSTANDING** | Monitor store review; apply any reviewer feedback on tracked branch, re-run Step 7 RC audit & sync Private GitHub before resubmitting |
| **Phase 4** | **11** | Phased Public Store Rollout (`10% -> 25% -> 50% -> 100%`) `[Touch ID required]` | **OUTSTANDING** | Gated behind Step 9–10 approval (including Play 14-day Closed Testing Production Access) + Touch ID + live store package smoke test |
| **Phase 5** | **12** | Strategic Public GitHub Release Verification & Visibility Flip `[Touch ID required]` | **PRE-FLIGHT PASS / FLIP OUTSTANDING** | Local pre-flight dry-run passed (`0` PII/secrets/size breaches across full history, `TRADEMARK_NOTICE.md` brand separation); flip public & activate GHAS/PVR/branch protection/Sigstore OIDC after Step 11 (or on explicit Touch ID) |
| **Phase 5** | **13** | Day-2 Live Health, EU CRA `24h`/`72h` Readiness & Policy Drift Cadence | **STANDING / OUTSTANDING** | Telemetry-free store vitals (Android Vitals / Xcode Organizer / CWS), `SECURITY.md` CRA Art. 14 intake, and date-stamped policy/SDK re-verification on every update cycle |

---

## Phase 1 — Discovery, Regulatory Architecture & Early Brand Clearance

### Step 1: Problem Framing & Zero-PII Architecture Selection
- **Core Problem:** Musicians, students, families, classrooms, and educators lack a unified, accessible, zero-tracking offline music theory studio spanning Western classical/jazz/songwriting, exam boards, Music Braille, global non-Western musicology, safe-listening acoustics, and verifiable snippet exchange across mobile, desktop, and browser environments.
- **Form Factors (6 Offline Runtimes):** Android 16 (`app/`), Offline PWA (`platforms/pwa-universal-snippet-vault/`), Cross-Browser MV3 WebExtensions (`platforms/webextension-mv3/` — Chrome/Edge/Brave/Arc/Firefox/Safari), Apple Swift 6 Core (`platforms/apple-swift-shell/`), Desktop POSIX JVM (`platforms/desktop-posix-jvm/` — Windows/Linux/Flatpak/SteamOS/FreeBSD/OpenBSD), and HarmonyOS NEXT (`platforms/harmonyos-next/`).
- **Zero-PII Local-First Design:** Zero user accounts, zero analytics/crash-reporting/ad SDKs, zero `INTERNET` / `ACCESS_NETWORK_STATE` / `RECORD_AUDIO` / `BLUETOOTH` / `CAMERA` permissions on Android, zero `host_permissions` in MV3 (`"permissions": ["storage"]`, `"incognito": "split"`), zero permissions in HarmonyOS NEXT, and zero tracking in Apple `PrivacyInfo.xcprivacy`.

### Step 2: Feasibility Plan, Pros/Cons, Threat Model & 2026 Policy Gate
- **Pros:** Near-zero privacy/breach surface; deterministic offline verification across 6 runtimes; full compliance with Google Play Families, COPPA, GDPR, and AU Privacy Act; ultra-lean release artifacts (`~10.6 MiB` AAB vs. `200 MB` Play base cap; `~21 KB` MV3 `.zip` vs. `2 GB` CWS / `200 MiB` AMO cap).
- **Cons & Mitigations:** No cloud sync (mitigated via RFC-6962 SHA-256 Merkle-verified offline `.json` snippet vaults & encrypted recovery phrases); 6-runtime maintenance (mitigated via deterministic parity vectors verified automatically by `platforms/verify_all_platforms.py` and GitHub Actions CI).
- **Threat Model & Store-Rejection Defenses:**
  - *Malicious file / vault / XML import:* Bounded payload sizes, ReDoS-safe regexes, zero-`DOCTYPE` XXE refusal in MusicXML, constant-time Merkle root checks (`150/150` adversarial fuzz tamper rejections).
  - *Ungated external links / Families Policy rejection:* Fixed in `v34` by replacing the legacy external link in `ToolsScreen.kt` with an in-app **Zero-PII Offline Privacy Policy** dialog (`BuildConfig.STORE_PRIVACY_POLICY_URL` shown read-only only when opted-in for untracked store builds).
  - *Prompt injection / AI hallucination & unpaid API leakage:* Deterministic offline Socratic/ABC/Gemini rubric verifiers (`MTM_SOCRATIC_V1`, `MTM_ABC_V1`, `MTM_GEMINI_RUBRIC_V1`) scrub PII/URLs/paths locally and enforce free-tier-first / zero-cloud-PII boundaries.
- **2026 Platform Baselines & Legal/Ecosystem Matrix (Verified `5 December 2026`):**
  - **Android / Google Play:** `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, R8 code/resource shrinking, 16 KB ELF64 page-size safety, personal-account 12+ tester / 14-day Closed Testing gate, Play Age Signals API posture (`0` age-gated data collection).
  - **Apple App Store:** Xcode 26 / iOS 26 SDK readiness, signed `PrivacyInfo.xcprivacy` (`NSPrivacyTracking = false`), 2026 Age Rating descriptors, Declared Age Range API posture.
  - **Chrome Web Store & Firefox AMO:** Manifest V3, `102 / 132`-char summary, zero remote code/`eval`, omitted deprecated `"author"`, `24-bit` no-alpha PNG store screenshots, Limited Use affirmation.
  - **Australian Law:** *Privacy Act 1988 (Cth)* + **10 December 2026 APP 1.7–1.9 Automated Decision-Making (ADM)** disclosures & statutory privacy tort; *Australian Consumer Law (ACL)* non-excludable guarantees & s 18 passing-off hygiene; *Copyright Act 1968*; *Spam Act 2003*; *Online Safety Act*.
  - **International Law:** GDPR, UK GDPR, EU DSA Trader/Non-Trader transparency, **EU AI Act Art. 50** (deterministic non-generative disclosure & synthetic-media guards), **EU CRA Art. 14** (`24h`/`72h` vulnerability intake + CycloneDX 1.5 SBOM), **EAA / WCAG 2.2 AA** (`104/104` contrast, SC `2.5.7` drag-free tap, `>=48dp` targets, switch scan), CCPA/CPRA, COPPA, Texas SB 2420 / California AB 1043 OS age-signal compliance.
  - **Alphabet Ecosystem:** Independent non-affiliation notices (`TRADEMARK_NOTICE.md`), Gemini API free-vs-paid data boundary, Play/CWS policies, AdSense/AdMob zero-interference + `0.000` CLS / `24px` TFAT lesson guards, Blogger.com `clamp()` & single APA 7 `Note.` rules, Google Ads destination safety, and YouTube / YouTube Studio `-14 LUFS` / `-12 dB` dubbing / synthetic-content guards.

### Step 3: Multi-Jurisdiction Brand & Trademark Clearance
- Selected distinctive, politically neutral, culturally appropriate brand: **Solfecraft: Music Theory** (`org.solfecraft.musictheory`, Flatpak `org.solfecraft.MusicTheory`, Safari bundle `org.solfecraft.musictheory.safariext`).
- Pre-filing zero-PII IP Australia TM Headstart specification prepared for Nice Classes **9, 41, and 42** in `docs/TM_HEADSTART_SPEC_SOLFECRAFT.md`.

---

## Phase 2 — Zero-PII Scaffolding, Iterative Secure Build & Accessibility

### Step 4: Isolated Workspace, Zero-PII Local Git & Dual-Target Build Split
- Local Git configured with neutral identity (`Solfecraft Contributors <contributors@users.noreply.github.com>`), strict `.gitignore` blocking secrets/keystores/archives/local attribution, and `.git/hooks/pre-commit` blocking unauthorized emails, OS paths, secrets, and binary signing files.
- **Dual-Target Split:** Git-tracked code/docs/history stay **100% zero-PII**; untracked local-only `keystore.properties` (`MTM_UPLOAD_*`, `MTM_APPLICATION_ID`, `MTM_PRIVACY_POLICY_URL`) and `platforms/webextension-mv3/store-attribution.local.json` inject store-mandated release signing and publisher contact strictly into untracked build outputs.

### Step 5: Iterative Modular Development (`80 / 80` Features Across 10 Studios)
- Built and verified across 10 modular phases (see `docs/ROADMAP_STATUS_V25.md` through `docs/ROADMAP_STATUS_V34.md`), with WCAG 2.2 AA contrast (`104/104` across Midnight, Sheet Light, Dyslexia Pastel, and E-Ink themes), switch-access & drag-free single-tap controls, TalkBack/keyboard focus support, and sealed local zero-PII rollback archives in `backups/v25-milestone/` through `backups/v34-milestone/`.

---

## Phase 3 — OWASP Hardening, Supply-Chain Provenance & Unified RC Audit

### Step 6: OWASP Hardening, Pinned Lockfile, SBOM & Size Optimization
- Hardened against OWASP MASVS v2.1 and MV3 Strict CSP + OWASP ASVS / LLM Top 10: zero `eval`/`new Function`/remote scripts, bounded parsers, zero-`DOCTYPE` XML guards, constant-time RFC-6962 Merkle checks, and transient RAM-only SAF audio processing.
- Pinned Gradle dependency lockfile (`app/gradle.lockfile` via `dependencyLocking { lockAllConfigurations() }`) alongside `gradle/libs.versions.toml` and deterministic CycloneDX 1.5 SBOM (`sbom.cdx.json`, `26` components).
- All store & app PNGs verified chunk-pure (`IHDR`/`IDAT`/`IEND` only); R8 code & resource shrinking enabled (`isMinifyEnabled = true`, `isShrinkResources = true`); governance suite finalized (`README.md`, `PRIVACY.md`, `SECURITY.md`, `LICENSE`, `TRADEMARK_NOTICE.md`, `THIRD_PARTY_NOTICES.md`).

### Step 7: Unified Release-Candidate (RC) Audit Gate
- Full Android unit test suite (`162` suites / `474` tests), `lintDebug` (`0` Fatal / `0` Error), `lintVitalRelease`, 16 KB ELF64 alignment audit on AAB/APK, R8 `mapping.txt` streaming zero-PII scan, 5 companion build/test suites, `verify_all_platforms.py` (`root` + `phase1..10`), live browser PWA verification (with tab and HTTP server cleanup), and clean-tree `audit_project.py --strict` across all 5 targets (`github`, `android`, `ios`, `cws` `.zip`, Android `.aab`).

---

## Phase 4 — Private GitHub Backup, Staged Store Review & Public Launch

### Step 8: Private GitHub Backup, CI Provenance & Security Verification `[Touch ID required]`
- Baseline `v1.0.0-rc4-v33` verified pushed privately to the private GitHub repository (`isPrivate: true`) with green CI runs (`47470709995`, `47470709828`), `7/7` SLSA v1.0 provenance subjects verified, and Dependabot alerts + security fixes enabled.
- `.github/workflows/ci-provenance.yml` updated in `v34` with `FORCE_JAVASCRIPT_ACTIONS_TO_NODE24: "true"` to eliminate runner Node 20 deprecation warnings.
- **Outstanding Action:** Push `v1.0.0-rc5-v34` delta commit & tag to private GitHub under Touch ID and verify green CI + SLSA v1.0 provenance.

### Step 9: Store Readiness Kit & Staged Track Submission `[Touch ID required]`
- Local zero-PII Store Readiness Kit prepared in `docs/STORE_READINESS_KIT_STEP9.md` alongside `store-assets/google-play/GOOGLE_PLAY_LISTING_COPY.md`, `platforms/webextension-mv3/docs/STORE_LISTING_COPY.md`, and verified chunk-pure screenshots/icons.
- **Outstanding Actions:**
  1. Confirm live public hosted Privacy Policy & Support URL for store console forms.
  2. Sign release binaries with isolated off-repo upload keys (`MTM_UPLOAD_*` / `keystore.properties`) under Touch ID and run `bundletool` size check.
  3. Submit to staged tracks under Touch ID: Google Play **Closed Testing** (**16–20 opted-in active testers** for **14 continuous days** -> Production Access), Apple **TestFlight**, and Chrome Web Store **Unlisted / Trusted Testers**.

### Step 10: Store Reviewer Approval Loop *(Outstanding)*
- Track reviewer feedback across Play Console, App Store Connect, and CWS Developer Dashboard; apply any code/metadata changes on a tracked Git branch, re-run Step 7 automated RC audit, sync Private GitHub, and resubmit until approved.

### Step 11: Phased Public Store Rollout & Production Verification `[Touch ID required]` *(Outstanding)*
- Promote approved builds via phased rollout (`10% -> 25% -> 50% -> 100%`) under Touch ID, keep instant halt/rollback ready, and install live store builds to verify production behavior end-to-end.

---

## Phase 5 — Public GitHub Release & Day-2 Compliance Operations

### Step 12: Strategic Public GitHub Release Verification & Flip `[Touch ID required]` *(Pre-Flight Verified / Flip Outstanding)*
- Local full-history dry-run verified zero PII, secrets, local paths, or size violations across all commits and tags, MIT code license vs. `TRADEMARK_NOTICE.md` brand separation, and `SECURITY.md` EU CRA Art. 14 intake.
- **Outstanding Action (after Step 11 or upon explicit Touch ID decision):** Sync final review-cycle commits to Private GitHub, obtain Touch ID authorisation, flip the private GitHub repository to **Public**, and immediately enable GitHub Secret Scanning, Push Protection, Private Vulnerability Reporting, `main` branch protection, and native Sigstore OIDC `actions/attest-build-provenance@v2`.

### Step 13: Day-2 Live Health, EU CRA Readiness & Policy Drift Cadence *(Standing / Outstanding Post-Launch)*
- Monitor telemetry-free store vitals (Android Vitals, Xcode Organizer, CWS dashboard).
- Maintain **EU CRA Art. 14** `24h` early-warning / `72h` ENISA vulnerability patch readiness via `SECURITY.md` Private Vulnerability Reporting.
- Re-verify date-stamped store SDK mandates, package size limits, and Australian/international/Alphabet laws at the start of every future release cycle.
