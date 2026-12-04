# Music Theory Master (`1.0.0` / `v29`) — Release Signing & Multi-Store Upload Runbook

**Compliance Verification Date:** 5 December 2026  
**Target Version:** `1.0.0` (`versionCode = 1`, `compileSdk = 36`, `targetSdk = 36`, `minSdk = 26`)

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

| Play Console Section | Source File | Verified Spec |
| :--- | :--- | :--- |
| **App Bundle (Production / Internal Track)** | `app/build/outputs/bundle/release/app-release.aab` *(signed via Section 1)* | `10.23 MiB` (`< 200 MB` cap), `targetSdk = 36`, `versionName = 1.0.0`, `pii_hits=0`, 16 KB ELF aligned |
| **App Name / Short / Full Description** | `store-assets/google-play/GOOGLE_PLAY_LISTING_COPY.md` | `19/30`, `76/80`, `3,251/4,000` chars |
| **App Icon** | `store-assets/google-play/icon-512x512.png` | `512x512` 32-bit RGBA PNG (`18,426` B, chunk-pure) |
| **Feature Graphic** | `store-assets/google-play/feature-graphic-1024x500.png` | `1024x500` 24-bit RGB PNG (`80,646` B, chunk-pure) |
| **Phone Screenshots (4)** | `store-assets/google-play/phone-1..4-*-1080x1920.png` | `1080x1920` (`9:16`, ratio `1.78 <= 2.0`), 24-bit RGB PNG |
| **7-Inch Tablet Screenshots (2)** | `store-assets/google-play/tablet7-1..2-*-1200x1920.png` | `1200x1920` (`10:16`), 24-bit RGB PNG |
| **10-Inch Tablet Screenshots (2)** | `store-assets/google-play/tablet10-1..2-*-1920x1200.png` | `1920x1200` (`16:10`), 24-bit RGB PNG |
| **Privacy Policy & Data Safety** | `docs/PRIVACY_POLICY_ZERO_PII.md` & `docs/STORE_COMPLIANCE_AND_DATA_SAFETY_V28.md` | Collects **No** data, shares **No** data, zero GMS/ads/network SDKs |
| **R8 Deobfuscation Map (Optional)** | `app/build/outputs/mapping/release/mapping.txt` | Audited `0` PII / `0` local path hits across `142.8 MB` |

---

## 3. Chrome Web Store, Edge, Firefox & Companion Distribution Slots

| Target | Artifact File | Verified Spec & Checksum |
| :--- | :--- | :--- |
| **Chrome Web Store / Edge Add-ons** | `platforms/webextension-mv3/dist/mtm-webextension-chromium-mv3.zip` | `17,477` B (`< 0.014%` of 128 MB cap), `9` runtime files only |
| **Firefox Add-ons (AMO)** | `platforms/webextension-mv3/dist/mtm-webextension-firefox-mv3.zip` | `17,535` B, `gecko` settings verified |
| **CWS Store Graphics (4)** | `platforms/webextension-mv3/store-assets/cws-*.png` | `1280x800` (2), `440x280` (1), `1400x560` (1) — 24-bit RGB, chunk-pure |
| **CWS Copy & Privacy Policy** | `platforms/webextension-mv3/docs/STORE_LISTING_COPY.md` & `PRIVACY.md` | `102/132` summary, `"storage"` only, `"incognito": "split"` |
| **Desktop POSIX Portable CLI** | `platforms/desktop-posix-jvm/dist/mtm-universal-vault-cli-1.0.0.jar` | `39,126` B (Java 17+), SHA-256 `885ab18a4dd3b862a6460b56039b67be90bbb075464a2dccd38b0fecb854ebe2` |
| **Offline PWA Static Bundle** | `platforms/pwa-universal-snippet-vault/dist/mtm-offline-pwa-1.0.0.zip` | `42,856` B (`18` entries), SHA-256 `0f02528248770488fa9bc7948fd7482ea429d2f255a0a0dba42f4e91f9eeea98` |
| **GMS-Free Android / Fire OS / E-Ink** | `app/build/outputs/apk/release/app-release-unsigned.apk` *(sign with release key before sideloading)* | `4,163,594` B (`3.97 MiB`), `pii_hits=0`, 16 KB ELF aligned |
