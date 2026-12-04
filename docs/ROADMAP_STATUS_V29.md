# Music Theory Master — v29 (`1.0.0`) Signing Readiness, Portable Bundles & R8 Hardware Verification

**Date-Stamped Baseline:** 5 December 2026  
**Milestone Scope:** Zero-secret opt-in Android release signing (`V1 + V2 + V3`), `.gitignore` secret/artifact hardening, deterministic portable Desktop Java 17+ JAR and Offline PWA ZIP bundles, R8 `mapping.txt` zero-PII streaming audit, live Pixel 11 Pro XL smoke test of the R8-minified `1.0.0` Release APK, and deterministic `backups/v29-milestone/` rollback seal.

---

## 1. Release-Hardening Additions (`v28` -> `v29`)

1. **Opt-In Zero-Secret Release Signing (`app/build.gradle.kts`):** Reads git-ignored `keystore.properties` or `MTM_UPLOAD_*` environment variables when present (`enableV1Signing/V2/V3 = true`) and cleanly falls back to unsigned reproducible builds when absent. Verified end-to-end with an ephemeral `/tmp/` PKCS#12 test keystore (`jarsigner -verify` on signed `.aab` + `apksigner verify --verbose` confirming `v2` & `v3` schemes on signed `.apk`), then returned cleanly to unsigned workspace state.
2. **Hardened `.gitignore` & Secret Hygiene Gate:** Blocks `keystore.properties`, `*.jks`, `*.keystore`, `*.p12`, `*.pfx`, `*.pem`, `*.key`, `.env*`, `.kotlin/`, `node_modules/`, `.venv/`, and companion `dist/`/`out/`/`.build/` artifacts; enforced automatically by `platforms/verify_all_platforms.py`.
3. **Deterministic Portable Companion Bundles:**
   - Desktop POSIX CLI (`platforms/desktop-posix-jvm/scripts/build_portable_jar.py` -> `dist/mtm-universal-vault-cli-1.0.0.jar`, `39,126` B, Java 17+, SHA-256 `885ab18a4dd3b862a6460b56039b67be90bbb075464a2dccd38b0fecb854ebe2`)
   - Offline PWA Static Archive (`platforms/pwa-universal-snippet-vault/scripts/build_offline_pwa_zip.py` -> `dist/mtm-offline-pwa-1.0.0.zip`, `42,856` B, `18` entries, SHA-256 `0f02528248770488fa9bc7948fd7482ea429d2f255a0a0dba42f4e91f9eeea98`)
4. **R8 `mapping.txt` Streaming Zero-PII Audit & Live Hardware R8 Smoke Test:**
   - Automated streaming zero-PII audit over `app/build/outputs/mapping/release/mapping.txt` (`142.8 MB`) added to `platforms/verify_all_platforms.py` (`0` hits).
   - Actual R8-minified, resource-shrunk `1.0.0` Release APK verified live on Pixel 11 Pro XL (`versionName=1.0.0`, non-debuggable Release build, all 4 navigation tabs exercised with zero `AndroidRuntime:E` crashes, preserving user DataStore state).
5. **Upload Runbook:** Added `docs/RELEASE_SIGNING_AND_UPLOAD_RUNBOOK_V29.md`.

---

## 2. Rollback Archive Chain

- **Current (`v29` / `1.0.0` Hardened Release Ready):** `backups/v29-milestone/MusicTheoryMaster-v29-source.tar.gz` (`backups/v29-milestone/RESTORE_V29.md`)
- **Superseded By (`v30` / `56/56` Phase 7 Complete):** See `docs/ROADMAP_STATUS_V30.md` and `backups/v30-milestone/RESTORE_V30.md`.
- **Preserved Prior Milestones:** `backups/v28-milestone/` (`1.0.0` store kit), `backups/v27-milestone/` (`48/48`), `backups/v26-milestone/` (`40/48`), `backups/v25-milestone/` (`32/48`).
