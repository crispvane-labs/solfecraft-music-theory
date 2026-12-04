#!/usr/bin/env bash
set -euo pipefail

# Solfecraft: Music Theory — Safari Desktop Web Extension Converter
# Maintainers: Solfecraft Contributors <contributors@users.noreply.github.com>
# Stages ONLY clean MV3 runtime files (omitting Safari-unsupported incognito:split and dev docs/tests)
# and converts them into a macOS Safari Web Extension Xcode project.
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
EXT_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"
OUT_DIR="${1:-${EXT_ROOT}/dist/safari-xcode}"
STAGE_DIR="$(mktemp -d "${TMPDIR:-/tmp}/solfecraft-safari-stage.XXXXXX")"
trap 'rm -rf "${STAGE_DIR}"' EXIT

mkdir -p "${STAGE_DIR}/src" "${STAGE_DIR}/icons"
cp "${EXT_ROOT}/src/background.js" "${EXT_ROOT}/src/theory_core.mjs" "${EXT_ROOT}/src/popup.html" "${EXT_ROOT}/src/popup.css" "${EXT_ROOT}/src/popup.js" "${STAGE_DIR}/src/"
cp "${EXT_ROOT}/icons/icon16.png" "${EXT_ROOT}/icons/icon48.png" "${EXT_ROOT}/icons/icon128.png" "${STAGE_DIR}/icons/"

node -e "const fs=require('fs');const m=JSON.parse(fs.readFileSync(process.argv[1],'utf8'));delete m.incognito;if(m.background)delete m.background.type;fs.writeFileSync(process.argv[2],JSON.stringify(m,null,2));" "${EXT_ROOT}/manifest.json" "${STAGE_DIR}/manifest.json"

xcrun safari-web-extension-converter "${STAGE_DIR}" \
  --project-location "${OUT_DIR}" \
  --app-name "Solfecraft Music Theory Extension" \
  --bundle-identifier "org.solfecraft.musictheory.safariext" \
  --swift \
  --macos-only \
  --copy-resources \
  --no-prompt \
  --no-open \
  --force

# Align parent app bundle identifier so ValidateEmbeddedBinary succeeds with .Extension
for XCPROJ in \
  "${OUT_DIR}/Solfecraft Music Theory Extension/Solfecraft Music Theory Extension.xcodeproj/project.xcproj" \
  "${OUT_DIR}/Solfecraft Music Theory Extension/Solfecraft Music Theory Extension.xcodeproj/project.pbxproj"; do
  if [ -f "${XCPROJ}" ]; then
    python3 -c '
import pathlib, sys
p = pathlib.Path(sys.argv[1])
t = p.read_text(encoding="utf-8")
t = t.replace("org.solfecraft.musictheory.$(PRODUCT_NAME:rfc1034identifier)", "org.solfecraft.musictheory.safariext")
t = t.replace("org.solfecraft.musictheory.Solfecraft-Music-Theory-Extension", "org.solfecraft.musictheory.safariext")
p.write_text(t, encoding="utf-8")
' "${XCPROJ}"
  fi
done
