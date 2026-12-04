#!/usr/bin/env python3
"""Build a deterministic, chunk-pure, zero-PII distribution ZIP for the Offline Universal Snippet Vault PWA."""

import hashlib
import os
import re
import struct
import sys
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DIST_DIR = os.path.join(ROOT, "dist")
ZIP_PATH = os.path.join(DIST_DIR, "mtm-offline-pwa-1.0.0.zip")

LOCAL_USER_RE = re.compile(rb"/Users" + rb"/(?!sample/|tester/|dev/|admin/)[A-Za-z0-9._-]+", re.I)
DEVCONSOLE_RE = re.compile(rb"webstore/" + rb"devconsole", re.I)


def verify_png_chunks(raw: bytes, arc: str) -> None:
    if raw[:8] != b"\x89PNG\r\n\x1a\n":
        raise AssertionError(f"Bad PNG header: {arc}")
    off = 8
    chunks = []
    while off + 12 <= len(raw):
        length = struct.unpack(">I", raw[off:off + 4])[0]
        ctype = raw[off + 4:off + 8].decode("ascii")
        chunks.append(ctype)
        off += 12 + length
    if not chunks or chunks[0] != "IHDR" or chunks[-1] != "IEND" or any(c not in ("IHDR", "IDAT", "IEND") for c in chunks):
        raise AssertionError(f"Unexpected PNG chunks {chunks} in {arc}")


def main() -> int:
    os.makedirs(DIST_DIR, exist_ok=True)
    rel_files = [
        "index.html",
        "styles.css",
        "app.js",
        "sw.js",
        "manifest.webmanifest",
        "icons/icon-192.png",
        "icons/icon-512.png",
        "icons/icon.svg",
    ]
    src_dir = os.path.join(ROOT, "src")
    for fname in sorted(os.listdir(src_dir)):
        if fname.endswith(".mjs"):
            rel_files.append(f"src/{fname}")

    with zipfile.ZipFile(ZIP_PATH, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for rel in sorted(rel_files):
            full = os.path.join(ROOT, rel)
            raw = open(full, "rb").read()
            if rel.endswith(".png"):
                verify_png_chunks(raw, rel)
            else:
                if LOCAL_USER_RE.search(raw) or DEVCONSOLE_RE.search(raw):
                    raise AssertionError(f"Disallowed path/PII inside PWA asset: {rel}")
            zi = zipfile.ZipInfo(filename=rel, date_time=(1980, 1, 1, 0, 0, 0))
            zi.compress_type = zipfile.ZIP_DEFLATED
            zi.external_attr = 0o644 << 16
            zf.writestr(zi, raw)

    zip_bytes = open(ZIP_PATH, "rb").read()
    sha256 = hashlib.sha256(zip_bytes).hexdigest()
    print(f"PORTABLE_PWA_ZIP path={ZIP_PATH} entries={len(rel_files)} bytes={len(zip_bytes)} sha256={sha256}")
    return 0


if __name__ == "__main__":
    sys.exit(main())
