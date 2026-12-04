# Chrome Web Store & Browser Store Compliance Checklist (v32 / 1.0.0)

**Verified Date:** 5 December 2026  
**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)

- [x] **Manifest V3:** Uses Service Worker background (`src/background.js`, `"type": "module"`), zero background pages, `name: "Solfecraft: Music Theory"`, `version: "1.0.0"`, deprecated `"author"` key omitted cleanly from `manifest.json`.
- [x] **Package Size:** Release `.zip` archives (`mtm-webextension-chromium-mv3.zip`: `20,140` B; `mtm-webextension-firefox-mv3.zip`: `20,211` B) are `< 0.001%` of the verified 5 December 2026 **2 GB** Chrome Web Store upload cap and `< 0.01%` of the **200 MiB** Firefox AMO cap.
- [x] **Summary Length:** `description` is `102` characters (`<= 132`-character store cap).
- [x] **No Remote Code / No Eval:** Zero remote URLs, zero `eval()`, zero `new Function()`.
- [x] **Minimal Permissions:** `"permissions": ["storage"]` only, zero `host_permissions`, `"incognito": "split"`, Firefox gecko UUID `{7e8c9b4a-5610-4f32-9b81-720100720032}`.
- [x] **Store Listing Graphics (`store-assets/`, excluded from runtime `.zip`):** Chunk-pure (`IHDR`/`IDAT`/`IEND` only) 24-bit non-alpha RGB PNGs verified: `cws-screenshot-1-popup-and-vault-1280x800.png` (`1280x800`), `cws-screenshot-2-six-phase-parity-1280x800.png` (`1280x800`), `cws-small-promo-tile-440x280.png` (`440x280`), and `cws-marquee-promo-tile-1400x560.png` (`1400x560`).
- [x] **Cross-Browser Parity (Phases 1–9 / v32 / 1.0.0 — 72/72):** Passes `node --test tests/webext.test.mjs` (`2/2`), 6-runtime parity & store-kit audit (`verify_all_platforms.py`), `audit_project.py --target cws --strict`, and Safari Release `xcodebuild` conversion.
- [x] **Dual-Target Developer Attribution & Zero-PII Audit:** All Git-tracked source and documentation files use neutral contributor attribution (`Solfecraft Contributors <contributors@users.noreply.github.com>`); local-only git-ignored `store-attribution.local.json` injects verified Chrome Web Store developer attribution in memory exclusively into packaged `dist/*.zip` archives; excludes `package.json`/docs/tests/scripts from `.zip`; strips all PNG `tEXt`/EXIF chunks; contains zero local filesystem paths or private Dev Console UUIDs.
