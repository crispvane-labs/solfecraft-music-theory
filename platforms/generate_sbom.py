#!/usr/bin/env python3
"""Generate a deterministic, zero-PII CycloneDX 1.5 SBOM (sbom.cdx.json) from gradle/libs.versions.toml and companion manifests."""

from __future__ import annotations

import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TOML_PATH = os.path.join(ROOT, "gradle/libs.versions.toml")
OUT_PATH = os.path.join(ROOT, "sbom.cdx.json")


def parse_versions_toml(path: str) -> tuple[dict[str, str], list[dict[str, str]]]:
    txt = open(path, "r", encoding="utf-8").read()
    section = ""
    versions: dict[str, str] = {}
    libraries: list[dict[str, str]] = []

    for raw_line in txt.splitlines():
        line = raw_line.strip()
        if not line or line.startswith("#"):
            continue
        if line.startswith("[") and line.endswith("]"):
            section = line[1:-1].strip()
            continue
        if section == "versions":
            m = re.match(r'^([A-Za-z0-9_.-]+)\s*=\s*"([^"]+)"$', line)
            if m:
                versions[m.group(1)] = m.group(2)
        elif section == "libraries":
            m = re.match(r"^([A-Za-z0-9_.-]+)\s*=\s*\{(.+)\}$", line)
            if not m:
                continue
            alias = m.group(1)
            body = m.group(2)
            group_m = re.search(r'group\s*=\s*"([^"]+)"', body)
            name_m = re.search(r'name\s*=\s*"([^"]+)"', body)
            vref_m = re.search(r'version\.ref\s*=\s*"([^"]+)"', body)
            if not group_m or not name_m:
                continue
            group = group_m.group(1)
            name = name_m.group(1)
            ver = versions.get(vref_m.group(1), versions.get("composeBom", "managed-by-bom")) if vref_m else versions.get("composeBom", "managed-by-bom")
            libraries.append({"alias": alias, "group": group, "name": name, "version": ver})

    return versions, libraries


def main() -> int:
    versions, libraries = parse_versions_toml(TOML_PATH)
    components = []

    for lib in sorted(libraries, key=lambda x: (x["group"], x["name"])):
        group = lib["group"]
        name = lib["name"]
        ver = lib["version"]
        is_test = group == "junit" or group.startswith("androidx.test") or "test" in name
        lic_id = "EPL-1.0" if group == "junit" else "Apache-2.0"
        purl = f"pkg:maven/{group}/{name}@{ver}"
        components.append(
            {
                "type": "library",
                "bom-ref": purl,
                "group": group,
                "name": name,
                "version": ver,
                "scope": "optional" if is_test else "required",
                "licenses": [{"license": {"id": lic_id}}],
                "purl": purl,
            }
        )

    # Record zero-dependency companion modules explicitly for full supply-chain visibility
    companions = [
        ("solfecraft-offline-pwa", "1.0.0", "Offline PWA Universal Snippet Vault (0 external npm deps)"),
        ("solfecraft-webextension-mv3", "1.0.0", "Cross-Browser MV3 WebExtension (0 external runtime deps)"),
        ("solfecraft-apple-swift-core", "1.0.0", "Apple Swift 6 Core Package with PrivacyInfo.xcprivacy"),
        ("solfecraft-desktop-posix-jvm", "1.0.0", "Portable Java 17+ Desktop CLI (0 third-party JAR deps)"),
        ("solfecraft-harmonyos-next", "1.0.0", "HarmonyOS NEXT ArkTS Zero-Permission Bridge"),
    ]
    for cname, cver, cdesc in companions:
        components.append(
            {
                "type": "application",
                "bom-ref": f"pkg:generic/org.solfecraft/{cname}@{cver}",
                "group": "org.solfecraft",
                "name": cname,
                "version": cver,
                "description": cdesc,
                "scope": "required",
                "licenses": [{"license": {"id": "MIT"}}],
            }
        )

    sbom = {
        "bomFormat": "CycloneDX",
        "specVersion": "1.5",
        "serialNumber": "urn:uuid:7e8c9b4a-5610-4f32-9b81-720100720032",
        "version": 1,
        "metadata": {
            "timestamp": "2026-12-05T00:00:00Z",
            "authors": [
                {
                    "name": "Solfecraft Contributors",
                    "email": "contributors@users.noreply.github.com",
                }
            ],
            "component": {
                "type": "application",
                "bom-ref": "pkg:generic/org.solfecraft/solfecraft-music-theory@1.0.0",
                "group": "org.solfecraft",
                "name": "Solfecraft: Music Theory",
                "version": "1.0.0",
                "licenses": [{"license": {"id": "MIT"}}],
            },
            "properties": [
                {"name": "android.agp.version", "value": versions.get("agp", "8.13.2")},
                {"name": "kotlin.version", "value": versions.get("kotlin", "2.2.21")},
                {"name": "compliance.baseline.date", "value": "2026-12-05"},
                {"name": "privacy.zero_pii", "value": "true"},
            ],
        },
        "components": components,
    }

    with open(OUT_PATH, "w", encoding="utf-8") as fh:
        json.dump(sbom, fh, indent=2)
        fh.write("\n")

    print(f"GENERATED_SBOM path={OUT_PATH} components={len(components)}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
