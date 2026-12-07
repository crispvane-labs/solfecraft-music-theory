# Solfecraft: Music Theory — Verified Open-License Asset Provenance Manifest (`400`-Feature Plan)

This manifest documents verified, legally clean, zero-royalty upstream open-source and public-domain asset sources cleared for Pillars 1–5 of `docs/EXPANSION_PLAN_400_FEATURES.md`. No external binaries are bundled yet; every ingested pack must record its exact upstream commit/release tag, license text, and SHA-256 digest before inclusion.

---

## Pillar 1 — Multi-Sampled Acoustic Instruments (`68.0 MB` Budget)

| Upstream Source | License | Upstream Footprint | Solfecraft Ingestion Strategy | Attribution / Compliance Requirement |
| :--- | :--- | :--- | :--- | :--- |
| **VSCO 2 Community Edition (VSCO-2-CE)** (`sgossner/VSCO-2-CE`) | **CC0 1.0 Universal (Public Domain)** | ~`3 GB` raw WAV + SFZ | **INGESTED Subset (`3` Upright Piano WAVs, `2.01 MB`, `vsco2_manifest.json` `sha256:d1a7ae5f79d528be...`)** in `app/src/main/assets/samples/` | No attribution legally required under CC0; bundled `VSCO2_CC0_LICENSE.txt` & in-app License Inspector credit |
| **FluidR3 General MIDI SoundFont (`FluidR3_GM.sf2`)** (Frank Wen) | **MIT License** | ~`142–148 MB` raw `.sf2` | Extract/compress targeted GM acoustic patches into `< 45 MB` chunks (never commit raw `> 100 MB` `.sf2` directly to Git) | Retain MIT license notice and copyright notice in `THIRD_PARTY_NOTICES.md` and in-app Licenses screen |

---

## Pillar 2 — Offline On-Device Neural Audio & Notation AI (`36.0 MB` Budget)

| Upstream Source | License | Model Format & Size | Solfecraft Ingestion Strategy | Privacy & Compliance Requirement |
| :--- | :--- | :--- | :--- | :--- |
| **Spotify Basic Pitch** (`spotify/basic-pitch`) | **Apache License 2.0** | `.tflite` / **LiteRT** (`204,448 B` / `0.20 MB` `TFL3`) | **INGESTED (`basic_pitch_nmp.tflite` `sha256:3db297d54af8e01c...`)** in `app/src/main/assets/models/` | Retain Apache-2.0 `BASIC_PITCH_APACHE2_LICENSE.txt`; opt-in mic processed strictly in RAM (`0` recording/upload/PII) |
| **Quantized Pitch / Beat / OMR Models** (LiteRT / ONNX ecosystem) | **Apache License 2.0 / MIT** | `2–8 MB` each (INT8/FP16) | Verify exact upstream Apache-2.0/MIT license per model; reject any NC (Non-Commercial) or AGPL weights | Strictly offline inference; `0` telemetry; 16 KB ELF64-aligned LiteRT native `.so` runtimes |

---

## Pillar 3 — Public-Domain Interactive Score & Anthology Library (`24.0 MB` Budget)

| Upstream Source | License | Formats | Solfecraft Ingestion Strategy | Legal Clearance Rule |
| :--- | :--- | :--- | :--- | :--- |
| **OpenScore** (Lieder, Orchestral, String Quartets) | **CC0 1.0 Universal** | MusicXML / MSCZ / MIDI | Compress to `.mxl` / gzipped JSON score bundles (`~2–5 KB` per piece) | 100% CC0 verified; zero copyright encumbrance |
| **Bach Chorales Figured Bass (`Bach_chorale_FB`) & Chorale-Corpus** | **Public Domain / Open Academic** | MusicXML, `**kern`, TSV | Verify per-file license header; bundle Bach's 371 chorales + figured-bass annotations | Pre-1929 Public Domain composition; keep corpus citation in Licenses screen |
| **Mutopia Project (`MutopiaProject/MutopiaProject`)** | **Public Domain / CC** (varies per score) | LilyPond → MusicXML / MIDI | **Strict Filter:** ingest **only** scores explicitly tagged `Public Domain` or `CC0` (exclude `CC-BY-SA` / `NC` entries) | Automated build-time license allowlist check (`PD` or `CC0` only) |

---

## Pillar 5 — Offline Music Engraving Fonts (`10.5 MB` Budget)

| Upstream Source | License | Format & Size | Solfecraft Ingestion Strategy | Attribution / Compliance Requirement |
| :--- | :--- | :--- | :--- | :--- |
| **Bravura (Steinberg SMuFL)**, **Petaluma**, **Leland** | **SIL Open Font License (OFL 1.1)** | `.otf` / `.woff2` + SMuFL JSON metadata (`~1.5–4.0 MB` total) | **INGESTED (`Bravura.otf` `868 KB` `sha256:cdf0f893ee1fdb64...`, `BravuraText.otf` `2.9 MB` `sha256:e515b9534ee4acce...`)** in `app/src/main/assets/fonts/` | Include SIL OFL 1.1 license text (`BRAVURA_OFL_LICENSE.txt`) in `THIRD_PARTY_NOTICES.md` and in-app Licenses screen; fonts are never sold standalone |

---

## Automated Ingestion Gate Checklist (Required Before Adding Any Asset Pack)
1. **License Allowlist:** Only `CC0-1.0`, `Public Domain`, `MIT`, `Apache-2.0`, `BSD-3-Clause`, or `OFL-1.1` (zero `GPL`/`AGPL`, zero `CC-BY-NC`, zero unverified scrapes).
2. **Patent-Free Formats:** Only Opus, WAV/PCM, SF2/SFZ, MusicXML/MXL, MIDI, SVG, PNG (chunk-pure), OTF/TTF, SQLite, JSON, LiteRT `.tflite`.
3. **File Size Cap:** Every individual tracked file `< 45 MB`; total Android base-module compressed download `<= 180.00 MB`.
4. **Integrity & Zero PII:** SHA-256 checksum recorded in manifest; `0` EXIF/ID3/comment PII tags.
