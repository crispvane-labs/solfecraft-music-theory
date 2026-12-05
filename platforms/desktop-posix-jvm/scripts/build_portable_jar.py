#!/usr/bin/env python3
"""Build a deterministic, Java 17+ portable zero-PII JAR for Solfecraft: Music Theory Desktop CLI."""

import hashlib
import os
import re
import shutil
import subprocess
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_DIR = os.path.join(ROOT, "src/au/curatedtech/musictheorymaster/desktop")
OUT_DIR = os.path.join(ROOT, "out")
DIST_DIR = os.path.join(ROOT, "dist")
JAR_PATH = os.path.join(DIST_DIR, "mtm-universal-vault-cli-1.0.0.jar")

LOCAL_USER_RE = re.compile(rb"/Users" + rb"/(?!sample/|tester/|dev/|admin/)[A-Za-z0-9._-]+", re.I)
DEVCONSOLE_RE = re.compile(rb"webstore/" + rb"devconsole", re.I)


def resolve_tool(name: str) -> str:
    hb = f"/opt/homebrew/opt/openjdk@21/bin/{name}"
    if os.path.isfile(hb) and os.access(hb, os.X_OK):
        return hb
    found = shutil.which(name)
    if found:
        return found
    raise FileNotFoundError(f"Unable to locate JDK tool: {name}")


def main() -> int:
    javac = resolve_tool("javac")
    java = resolve_tool("java")
    os.makedirs(OUT_DIR, exist_ok=True)
    os.makedirs(DIST_DIR, exist_ok=True)

    java_files = sorted(
        os.path.join(SRC_DIR, f) for f in os.listdir(SRC_DIR) if f.endswith(".java")
    )
    subprocess.check_call([javac, "--release", "17", "-d", OUT_DIR, *java_files])

    manifest_bytes = (
        "Manifest-Version: 1.0\r\n"
        "Implementation-Title: Solfecraft: Music Theory Universal Vault CLI\r\n"
        "Implementation-Version: 1.0.0\r\n"
        "Main-Class: au.curatedtech.musictheorymaster.desktop.UniversalVaultCli\r\n"
        "\r\n"
    ).encode("utf-8")

    entries = [("META-INF/MANIFEST.MF", manifest_bytes)]
    for dirpath, _, filenames in os.walk(OUT_DIR):
        for fname in sorted(filenames):
            if not fname.endswith(".class") or fname.startswith("UniversalVaultCliTest"):
                continue
            full = os.path.join(dirpath, fname)
            arc = os.path.relpath(full, OUT_DIR).replace(os.sep, "/")
            raw = open(full, "rb").read()
            if LOCAL_USER_RE.search(raw) or DEVCONSOLE_RE.search(raw):
                raise AssertionError(f"Disallowed path/PII pattern inside compiled class: {arc}")
            entries.append((arc, raw))

    entries.sort(key=lambda item: (0 if item[0] == "META-INF/MANIFEST.MF" else 1, item[0]))

    with zipfile.ZipFile(JAR_PATH, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for arc, data in entries:
            zi = zipfile.ZipInfo(filename=arc, date_time=(1980, 1, 1, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = 0o644 << 16
            zf.writestr(zi, data)

    jar_bytes = open(JAR_PATH, "rb").read()
    sha256 = hashlib.sha256(jar_bytes).hexdigest()
    out = subprocess.check_output([java, "-jar", JAR_PATH, "--phase10-check"], text=True).strip()
    print(f"PORTABLE_JAR path={JAR_PATH} entries={len(entries)} bytes={len(jar_bytes)} sha256={sha256}")
    print(out)
    return 0


if __name__ == "__main__":
    sys.exit(main())
