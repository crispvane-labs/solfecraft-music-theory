# Solfecraft: Music Theory — Cross-Browser MV3 WebExtension

**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)

Offline Manifest V3 companion extension supporting **Google Chrome, Microsoft Edge, Brave, Arc, Mozilla Firefox (121+), and Apple Safari Desktop**:

- **Zero Remotely Hosted Code:** All music math, Web Audio synthesis, and RFC-6962 `MTM_MERKLE_V1` / `MTM_SNIPPET_VAULT_V1` cryptography run 100% locally.
- **Minimal Permissions:** Only `storage` (`"incognito": "split"`, zero host permissions, zero network calls).
- **Dual-Target Zero-PII Build Split:** All Git-tracked source and documentation files remain 100% zero-PII. Optional local-only `store-attribution.local.json` (git-ignored) injects verified store publisher attribution in memory exclusively into packaged `dist/*.zip` Chrome/Firefox store archives.
- **Outputs:**
  - `dist/mtm-webextension-chromium-mv3.zip` (Chrome Web Store / Edge Add-ons / Brave / Arc)
  - `dist/mtm-webextension-firefox-mv3.zip` (Firefox Add-ons)
  - `safari/convert_safari.sh` (macOS Safari Web Extension converter)
