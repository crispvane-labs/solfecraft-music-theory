# Security Policy — Solfecraft: Music Theory

**Effective Date:** 5 December 2026  
**Maintainers:** Solfecraft Contributors (`contributors@users.noreply.github.com`)

---

## 1. Security Architecture Baseline (OWASP MASVS v2.1 & MV3 Strict CSP)

- **Zero Network Attack Surface:** Zero internet permissions on Android/HarmonyOS, zero `host_permissions` and zero remotely hosted executable code (`eval()`, `new Function()`, remote `<script src>`) in the Offline PWA and MV3 WebExtensions.
- **Strict Input & Cryptographic Verification:** All portable JSON vaults (`MTM_SNIPPET_VAULT_V1`), lesson packs (`MTM_LESSON_V1`), stems (`MTM_STEM_V1`), MusicXML 4.0 exports (XXE/DOCTYPE blocked), SAF `.wav` buffers, and A4 flashcard sheets enforce bounded sizes, ReDoS-safe regexes, zero-PII gates, and RFC-6962 SHA-256 Merkle root integrity checks.
- **Supply Chain & Build Hardening:** Release Android builds enable R8 code and resource shrinking (`isMinifyEnabled = true`, `isShrinkResources = true`), 16 KB ELF64 page-size compliance, PNG metadata chunk stripping (`IHDR`/`IDAT`/`IEND` only), pinned Gradle dependency versions (`gradle/libs.versions.toml` + `app/gradle.lockfile`), and a deterministic CycloneDX 1.5 SBOM (`sbom.cdx.json`).
- **Dual-Target Secret Isolation:** Upload keystores (`keystore.properties`, `*.jks`, `*.p12`), `.env` files, and local store attribution (`store-attribution.local.json`) are strictly blocked by `.gitignore` and local pre-commit hooks.

---

## 2. Coordinated Vulnerability Disclosure & EU CRA Art. 14 Readiness

We maintain coordinated vulnerability handling aligned with **EU Cyber Resilience Act (CRA) Article 14** readiness:

- **How to Report:** Please report suspected security vulnerabilities privately via **GitHub Private Vulnerability Reporting** (`Security -> Advisories -> Report a vulnerability`) on the repository rather than opening a public issue.
- **Response & Escalation Targets:**
  - **Initial Acknowledgement & Triage:** Within **24 hours** (supporting CRA early-warning readiness for actively exploited vulnerabilities).
  - **Impact Assessment & Remediation Plan:** Within **72 hours** (supporting CRA vulnerability notification timelines).
  - **Fix & Advisory Release:** Verified zero-PII patch tagged and released across affected Android, PWA, WebExtension, Apple Swift, Desktop JVM, and HarmonyOS companions, followed by coordinated advisory disclosure.

---

## 3. Supported Versions

| Version | Supported | Notes |
| --- | --- | --- |
| `1.0.x` (`v34` RC+) | Yes | Current active baseline across all 6 runtimes |
| `< 1.0.0` | No | Pre-release development milestones |
