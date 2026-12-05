# Solfecraft: Music Theory (`1.0.0` / `v34`) — Phase 4 Step 9 Store Readiness Kit & Signing Runbook

**Compliance Baseline Date:** 5 December 2026  
**Target Release:** `1.0.0` (`versionCode = 1`, tag `v1.0.0-rc5-v34`)  
**Default Zero-PII Package ID:** `org.solfecraft.musictheory` *(opt-in local `keystore.properties` / `MTM_APPLICATION_ID` override preserved)*  
**Maintainers (Git-Tracked):** Solfecraft Contributors (`contributors@users.noreply.github.com`)

> **Zero-PII Boundary:** Personal legal names, street addresses, phone numbers, store console UUIDs, and signing passwords are **never** stored in this file or repository. Enter verified developer contact / EU DSA Trader details directly in each store's developer console.

---

## 1. Hosted Privacy Policy & Support URL Checklist

- **Canonical Policy Source:** `PRIVACY.md` (and `docs/PRIVACY_POLICY_ZERO_PII.md`; browser extension variant in `platforms/webextension-mv3/docs/PRIVACY.md`).
- **Required Store Console Entries:**
  - **Public HTTPS Privacy Policy URL:** Must load HTTP `200` without login, paywall, or broken scripts, and accurately reflect zero data collection, AU Privacy Act 1988 (`APP 1.7–1.9` ADM), EU AI Act Art. 50, COPPA/Families safety, Chrome Web Store Limited Use, and ACL non-excludable consumer guarantees.
  - **Public Support Contact:** Verified store publisher support email/URL entered in Play Console, App Store Connect, and Chrome Web Store Dashboard.
  - **Account / Data Deletion URL:** Not required (app has zero accounts and zero server-side personal data; local state is cleared via OS app/browser settings or uninstall).
  - **In-App Offline Policy (`v34`):** `ToolsScreen` displays the complete **Zero-PII Offline Privacy Policy** inside an offline dialog (`View Offline Privacy Policy`) with zero ungated external links; optional `MTM_PRIVACY_POLICY_URL` / `keystore.properties` (`privacyPolicyUrl=...`) injects read-only reference text into untracked store builds only.

---

## 2. Google Play Console Submission Forms (Android 16 / `API 36`)

### A. Data Safety Form
- **Does your app collect or share any of the required user data types?** **No**
- **Is all of the user data collected by your app encrypted in transit?** Not applicable (zero network permissions / zero data transmitted)
- **Account deletion:** Not applicable (no user accounts)
- **Independent security review / permissions:** Only optional `android.permission.POST_NOTIFICATIONS` (Android 13+) for local offline practice reminders. Zero `INTERNET`, `ACCESS_NETWORK_STATE`, `RECORD_AUDIO`, `BLUETOOTH`, `CAMERA`, or external storage permissions.

### B. App Content, Ads, IAP, Families, EU DSA & 2026 Age Ratings
- **Free / Paid & Monetization:** Free app; **Contains Ads = No**; **In-App Purchases = No**.
- **App Access:** All functionality available without login, credentials, or special access.
- **IARC Content Rating Questionnaire:** Educational music theory reference & practice studio; **No** violence, sexual content, profanity, controlled substances, gambling, user-to-user interaction, location sharing, or digital purchases -> expected **Everyone / PEGI 3 / G**.
- **Target Audience & Families Policy:** Suitable for all ages including children/families; zero behavioral ads, zero third-party ad/analytics SDKs, zero ungated external links (`v34` offline privacy dialog), WHO `75 dBA` safe-listening guard with neutral arithmetic parent gate.
- **US State OS Age-Signal Laws (`Texas SB 2420` / `California AB 1043`):** Zero age-gated personal data collection, zero account sign-up, and zero restricted social/commerce features; monitor Play Age Signals API updates for any future account/UGC expansion.
- **EU Digital Services Act (DSA):** Complete Trader vs. Non-Trader declaration directly inside Google Play Console (keep any statutory address/phone strictly in Play Console, never in Git).

### C. Google Play Personal Account Staged Track Gate (Mandatory 14-Day Closed Testing)
- **Policy Requirement:** Personal Play Console accounts created on or after 13 Nov 2023 must run a **Closed Testing** track with **>= 12 opted-in testers continuously for >= 14 days** before applying for Production Access.
- **Recommended Buffer:** Recruit **16–20 opted-in active testers** (to absorb drop-offs).
- **14-Day Closed Testing Log Checklist:**
  - [ ] Upload signed `app-release.aab` (`versionCode = 1`, `targetSdk = 36`, `16 KB` ELF64 aligned) to Closed Testing track.
  - [ ] Onboard `16–20` testers via Google Group / opt-in link; record opt-in confirmation count (`>= 16`).
  - [ ] Day 1–14: Confirm continuous opt-in (`>= 12` active every day), collect qualitative feedback across Lesson, Harmony, Path, Tools, and Accessibility themes, and log any bug fixes on a tracked Git branch + re-run Step 7 RC audit.
  - [ ] Day 15+: Submit Production Access questionnaire detailing recruitment, tester engagement, feedback addressed, and zero-crash vitals.

### D. Reviewer Walkthrough Notes (Copy into Play Console Review Instructions)
> Solfecraft: Music Theory operates 100% offline with zero login, zero network permissions, zero ads, and zero analytics. All 80 features across 10 studios are accessible immediately from the four bottom/rail tabs (Lesson, Harmony, Path, Tools). Optional notification permission is requested only if the user toggles daily practice reminders in Tools. File exports (.json, .mid, .musicxml, .brf, .scl, .ics, .svg, .csv, .pdf) use Android Storage Access Framework (SAF) strictly on user tap.

---

## 3. Apple App Store / macOS (`Xcode 26` / `PrivacyInfo.xcprivacy`)

- **Privacy Manifest:** `platforms/apple-swift-shell/PrivacyInfo.xcprivacy` declares `NSPrivacyTracking = false`, empty `NSPrivacyTrackingDomains`, empty `NSPrivacyCollectedDataTypes`, and empty `NSPrivacyAccessedAPITypes`.
- **App Privacy Nutrition Label:** **Data Not Collected**.
- **2026 Age Rating & Declared Age Range API:** No UGC/social feeds, no shared location, no dating/AI companion chat, no external web browsing, no ads/IAP -> `4+` educational rating; zero raw DOB collection.
- **Staged Validation:** Validate macOS Safari Web Extension (`platforms/webextension-mv3/safari/convert_safari.sh`) and Swift 6 core (`swift test --package-path platforms/apple-swift-shell`) via **TestFlight** before App Store submission; declare EU DSA status directly in App Store Connect.

---

## 4. Chrome Web Store, Edge Add-ons & Firefox AMO (Manifest V3)

- **Manifest Hygiene:** `manifest_version: 3`, `name: "Solfecraft: Music Theory"`, `version: "1.0.0"`, `description` `102 / 132` chars, deprecated `"author"` omitted, `"permissions": ["storage"]`, zero `host_permissions`, `"incognito": "split"`, zero remote executable code / `eval`.
- **Single-Purpose & Limited Use:** Paste Section 3 of `platforms/webextension-mv3/docs/STORE_LISTING_COPY.md` into the CWS Privacy Practices tab and affirm Chrome Web Store **Limited Use** compliance (`platforms/webextension-mv3/docs/PRIVACY.md`).
- **Graphics (24-bit RGB, Zero Alpha, Chunk-Pure):** `cws-screenshot-1-popup-and-vault-1280x800.png`, `cws-screenshot-2-six-phase-parity-1280x800.png`, `cws-small-promo-tile-440x280.png`, `cws-marquee-promo-tile-1400x560.png`.
- **Dual-Target Store Attribution:** Keep `platforms/webextension-mv3/store-attribution.local.json` strictly local/git-ignored; build release `.zip` with `node platforms/webextension-mv3/scripts/build_and_audit.mjs`, verify with `audit_project.py --target cws --strict`, and stage via **Unlisted / Trusted Testers** before public publication.

---

## 5. Off-Repo Android Release Signing & `bundletool` Size Check Runbook (`v34`)

1. **Generate Upload Key Strictly Outside Repository:**
   ```bash
   keytool -genkeypair -v \
     -keystore /path/to/outside-repo/solfecraft-upload-key.p12 \
     -storetype PKCS12 \
     -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. **Build Signed Release AAB & APK Using Ephemeral Session Environment Variables:**
   ```bash
   export MTM_UPLOAD_STORE_FILE="/path/to/outside-repo/solfecraft-upload-key.p12"
   export MTM_UPLOAD_STORE_PASSWORD="<store-password>"
   export MTM_UPLOAD_KEY_ALIAS="upload"
   export MTM_UPLOAD_KEY_PASSWORD="<key-password>"
   # Optional: inject hosted store privacy reference URL into BuildConfig only
   export MTM_PRIVACY_POLICY_URL="<https://your-verified-policy-url>"

   ./gradlew bundleRelease assembleRelease --no-daemon --max-workers=2
   ```
3. **Verify Signatures, 16 KB Alignment & Compressed Download Size:**
   ```bash
   jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
   apksigner verify --verbose app/build/outputs/apk/release/app-release.apk
   # Optional if bundletool is installed:
   bundletool build-apks --bundle=app/build/outputs/bundle/release/app-release.aab --output=/tmp/solfecraft.apks
   bundletool get-size total --apks=/tmp/solfecraft.apks
   ```

---

## 6. Verified `v34` Release Artifact Slot Matrix

| Store / Distribution Slot | Artifact Path | Verified `v34` Spec & Digest |
| :--- | :--- | :--- |
| **Google Play AAB** | `app/build/outputs/bundle/release/app-release.aab` | `11,085,447` B (`10.57 MiB`), local-build SHA-256 `958fe72df7bf9ab93e4ce1cffe45498d1692c8c72b2071f49c45faf5d4feef74`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]` |
| **GMS-Free Standalone APK** | `app/build/outputs/apk/release/app-release-unsigned.apk` | `4,280,266` B (`4.08 MiB`), local-build SHA-256 `91386d929098e48d4a477de30aeb509f7e1ad207f4eaeec17945576240f6f41b`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]` |
| **Chrome Web Store / Edge MV3** | `platforms/webextension-mv3/dist/mtm-webextension-chromium-mv3.zip` | `21,188` B, `9` entries, local store-attribution build SHA-256 `25585ffb7045b58b55034da3f3c016ca374df120f4281db17f5a80f12303b61c` (CI builds omit attribution and differ) |
| **Firefox AMO MV3** | `platforms/webextension-mv3/dist/mtm-webextension-firefox-mv3.zip` | `21,259` B, `9` entries, local store-attribution build SHA-256 `cc934bca576e12ce5a442fd4ee7652d0d0a41f5995f463de5914a9591e6bb685` |
| **Offline PWA Bundle** | `platforms/pwa-universal-snippet-vault/dist/mtm-offline-pwa-1.0.0.zip` | `61,749` B, `22` entries, SHA-256 `06c824b2a353679a56f72fff2bdd1aff91daaadcbe2b72b4cf91596b99bdcdea`, `12/12` Node tests, live browser check `0` console errors |
| **Desktop POSIX Portable JAR** | `platforms/desktop-posix-jvm/dist/mtm-universal-vault-cli-1.0.0.jar` | `49,849` B, `17` entries, SHA-256 `ac3aed346d3b2cd644ca4f3be0891555f29f1fc3d25ef88ef35a134e0df326c6`, `DESKTOP_JVM_TESTS_PASSED=true` |
| **CycloneDX 1.5 SBOM** | `sbom.cdx.json` | `11,920` B, `26` components, SHA-256 `c3d92d899ba3eba7904bdc4df0f093956d9f9b69d7f53431f3399d6979e92622` (no drift) |
