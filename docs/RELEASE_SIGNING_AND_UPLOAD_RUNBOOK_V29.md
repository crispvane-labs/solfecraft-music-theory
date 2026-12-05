# Solfecraft: Music Theory (`1.0.0` / `v34`) — Release Signing & Multi-Store Upload Runbook

**Compliance Verification Date:** 5 December 2026  
**Target Version:** `1.0.0` (`versionCode = 1`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`, `org.solfecraft.musictheory`)  
**Companion Step 9 Store Readiness Kit:** `docs/STORE_READINESS_KIT_STEP9.md` • **Master Workflow Plan:** `docs/MASTER_PLAN_WORKFLOW_2026.md`

---

## 1. Zero-Secret Android Release Signing (Play App Signing Upload Key)

`app/build.gradle.kts` supports opt-in release signing (`V1 + V2 + V3` APK signatures) **without storing any keystore file, password, or personal path inside the repository**. When neither `keystore.properties` nor `MTM_UPLOAD_*` environment variables are present, Gradle cleanly falls back to unsigned reproducible builds (`app-release.aab` / `app-release-unsigned.apk`).

### Option A — Environment Variables (Recommended for Zero Disk Residue)

1. Generate or store your Play App Signing upload keystore **outside** the project workspace (e.g., `/path/to/outside-repo/mtm-upload-key.p12`):
   ```bash
   keytool -genkeypair -v \
     -keystore /path/to/outside-repo/mtm-upload-key.p12 \
     -storetype PKCS12 \
     -alias upload \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Export credentials in your local terminal session only and build offline:
   ```bash
   export MTM_UPLOAD_STORE_FILE="/path/to/outside-repo/mtm-upload-key.p12"
   export MTM_UPLOAD_STORE_PASSWORD="<your-store-password>"
   export MTM_UPLOAD_KEY_ALIAS="upload"
   export MTM_UPLOAD_KEY_PASSWORD="<your-key-password>"

   cd MusicTheoryMaster
   ./gradlew bundleRelease assembleRelease --offline --max-workers=1
   ```
3. Verify signatures before uploading:
   ```bash
   jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
   apksigner verify --verbose app/build/outputs/apk/release/app-release.apk
   ```

### Option B — Local Git-Ignored `MusicTheoryMaster/keystore.properties`

Create `MusicTheoryMaster/keystore.properties` (blocked by `.gitignore` and excluded from rollback snapshots):

```properties
storeFile=/path/to/outside-repo/mtm-upload-key.p12
storePassword=<your-store-password>
keyAlias=upload
keyPassword=<your-key-password>
```

---

## 2. Google Play Console Upload Slot Checklist

| Play Console Section | Source File | Verified Spec (`v34`) |
| :--- | :--- | :--- |
| **App Bundle (Closed Testing: 16–20 Testers x 14 Days -> Production)** | `app/build/outputs/bundle/release/app-release.aab` *(signed via Section 1)* | `11,085,447` B (`10.57 MiB`), local-build SHA-256 `958fe72df7bf9ab93e4ce1cffe45498d1692c8c72b2071f49c45faf5d4feef74`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]` |
| **App Name / Short / Full Description** | `store-assets/google-play/GOOGLE_PLAY_LISTING_COPY.md` | `24/30`, `76/80`, `3,958/4,000` chars |
| **App Icon** | `store-assets/google-play/icon-512x512.png` | `512x512` 32-bit RGBA PNG (chunk-pure) |
| **Feature Graphic** | `store-assets/google-play/feature-graphic-1024x500.png` | `1024x500` 24-bit RGB PNG (chunk-pure) |
| **Phone Screenshots (4)** | `store-assets/google-play/phone-1..4-*-1080x1920.png` | `1080x1920` (`9:16`, ratio `1.78 <= 2.0`), 24-bit RGB PNG |
| **7-Inch Tablet Screenshots (2)** | `store-assets/google-play/tablet7-1..2-*-1200x1920.png` | `1200x1920` (`10:16`), 24-bit RGB PNG |
| **10-Inch Tablet Screenshots (2)** | `store-assets/google-play/tablet10-1..2-*-1920x1200.png` | `1920x1200` (`16:10`), 24-bit RGB PNG |
| **Privacy Policy, EU DSA & Data Safety** | `PRIVACY.md`, `docs/STORE_READINESS_KIT_STEP9.md` & `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V34.md` | Collects **No** data, shares **No** data, zero GMS/ads/network SDKs, offline privacy dialog |
| **R8 Deobfuscation Map (Optional)** | `app/build/outputs/mapping/release/mapping.txt` | `148,991,238` B (`142.09 MiB`), streaming zero-PII scan `0` hits |

---

## 3. Chrome Web Store, Edge, Firefox & Companion Distribution Slots

| Target | Artifact File | Verified Spec & Checksum (`v34`) |
| :--- | :--- | :--- |
| **Chrome Web Store / Edge Add-ons** | `platforms/webextension-mv3/dist/mtm-webextension-chromium-mv3.zip` | `21,188` B, `9` entries, local store-attribution build SHA-256 `25585ffb7045b58b55034da3f3c016ca374df120f4281db17f5a80f12303b61c` (CI builds omit attribution and differ) |
| **Firefox Add-ons (AMO)** | `platforms/webextension-mv3/dist/mtm-webextension-firefox-mv3.zip` | `21,259` B, `9` entries, local store-attribution build SHA-256 `cc934bca576e12ce5a442fd4ee7652d0d0a41f5995f463de5914a9591e6bb685` |
| **CWS Store Graphics (4)** | `platforms/webextension-mv3/store-assets/cws-*.png` | `1280x800` (2), `440x280` (1), `1400x560` (1) — 24-bit RGB, chunk-pure |
| **CWS Copy & Privacy Policy** | `platforms/webextension-mv3/docs/STORE_LISTING_COPY.md` & `PRIVACY.md` | `102/132` summary, `"storage"` only, `"incognito": "split"`, Limited Use |
| **Desktop POSIX Portable CLI** | `platforms/desktop-posix-jvm/dist/mtm-universal-vault-cli-1.0.0.jar` | `49,849` B, `17` entries, SHA-256 `ac3aed346d3b2cd644ca4f3be0891555f29f1fc3d25ef88ef35a134e0df326c6`, `DESKTOP_JVM_TESTS_PASSED=true` |
| **Offline PWA Static Bundle** | `platforms/pwa-universal-snippet-vault/dist/mtm-offline-pwa-1.0.0.zip` | `61,749` B, `22` entries, SHA-256 `06c824b2a353679a56f72fff2bdd1aff91daaadcbe2b72b4cf91596b99bdcdea`, `12/12` Node tests, live browser check `0` console errors |
| **GMS-Free Android / Fire OS / E-Ink** | `app/build/outputs/apk/release/app-release-unsigned.apk` *(sign with release key before sideloading)* | `4,280,266` B (`4.08 MiB`), local-build SHA-256 `91386d929098e48d4a477de30aeb509f7e1ad207f4eaeec17945576240f6f41b`, `pii_hits=0`, native libs = 2 AndroidX only (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`; no custom NDK code), `elf64_non16k=[]` |
