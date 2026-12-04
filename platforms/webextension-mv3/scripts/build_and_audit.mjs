/*
 * Solfecraft: Music Theory — MV3 WebExtension Packager & Compliance Auditor
 * Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
 */

import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT = path.resolve(__dirname, '..');
const DIST = path.join(ROOT, 'dist');
const STORE_ATTR_PATH = path.join(ROOT, 'store-attribution.local.json');

const NEUTRAL_NAME = 'Solfecraft Contributors';
const NEUTRAL_EMAIL = 'contributors@users.noreply.github.com';

const CRC_TABLE = new Uint32Array(256);
for (let n = 0; n < 256; n += 1) {
  let c = n;
  for (let k = 0; k < 8; k += 1) {
    c = (c & 1) ? (0xedb88320 ^ (c >>> 1)) : (c >>> 1);
  }
  CRC_TABLE[n] = c >>> 0;
}

function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i += 1) {
    c = CRC_TABLE[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  }
  return (c ^ 0xffffffff) >>> 0;
}

function loadOptionalStoreAttribution() {
  if (!fs.existsSync(STORE_ATTR_PATH)) {
    return null;
  }
  const parsed = JSON.parse(fs.readFileSync(STORE_ATTR_PATH, 'utf8'));
  const developerName = typeof parsed.developerName === 'string' ? parsed.developerName.trim() : '';
  const developerEmail = typeof parsed.developerEmail === 'string' ? parsed.developerEmail.trim() : '';
  if (!developerName || !developerEmail) {
    return null;
  }
  return { developerName, developerEmail };
}

function writeZip(entries) {
  const localParts = [];
  const centralParts = [];
  let offset = 0;

  for (const entry of entries) {
    const nameBuf = Buffer.from(entry.zipPath, 'utf8');
    const raw = entry.data;
    const compressed = zlib.deflateRawSync(raw);
    const crc = crc32(raw);

    const localHeader = Buffer.alloc(30);
    localHeader.writeUInt32LE(0x04034b50, 0);
    localHeader.writeUInt16LE(20, 4);
    localHeader.writeUInt16LE(0, 6);
    localHeader.writeUInt16LE(8, 8);
    localHeader.writeUInt16LE(0, 10);
    localHeader.writeUInt16LE(0, 12);
    localHeader.writeUInt32LE(crc, 14);
    localHeader.writeUInt32LE(compressed.length, 18);
    localHeader.writeUInt32LE(raw.length, 22);
    localHeader.writeUInt16LE(nameBuf.length, 26);
    localHeader.writeUInt16LE(0, 28);

    localParts.push(localHeader, nameBuf, compressed);

    const centralHeader = Buffer.alloc(46);
    centralHeader.writeUInt32LE(0x02014b50, 0);
    centralHeader.writeUInt16LE(20, 4);
    centralHeader.writeUInt16LE(20, 6);
    centralHeader.writeUInt16LE(0, 8);
    centralHeader.writeUInt16LE(8, 10);
    centralHeader.writeUInt16LE(0, 12);
    centralHeader.writeUInt16LE(0, 14);
    centralHeader.writeUInt32LE(crc, 16);
    centralHeader.writeUInt32LE(compressed.length, 20);
    centralHeader.writeUInt32LE(raw.length, 24);
    centralHeader.writeUInt16LE(nameBuf.length, 28);
    centralHeader.writeUInt16LE(0, 30);
    centralHeader.writeUInt16LE(0, 32);
    centralHeader.writeUInt16LE(0, 34);
    centralHeader.writeUInt16LE(0, 36);
    centralHeader.writeUInt32LE(0, 38);
    centralHeader.writeUInt32LE(offset, 42);

    centralParts.push(centralHeader, nameBuf);
    offset += localHeader.length + nameBuf.length + compressed.length;
  }

  const centralSize = centralParts.reduce((s, b) => s + b.length, 0);
  const eocd = Buffer.alloc(22);
  eocd.writeUInt32LE(0x06054b50, 0);
  eocd.writeUInt16LE(0, 4);
  eocd.writeUInt16LE(0, 6);
  eocd.writeUInt16LE(entries.length, 8);
  eocd.writeUInt16LE(entries.length, 10);
  eocd.writeUInt32LE(centralSize, 12);
  eocd.writeUInt32LE(offset, 16);
  eocd.writeUInt16LE(0, 20);

  return Buffer.concat([...localParts, ...centralParts, eocd]);
}

function auditManifest(manifestPath, label) {
  const raw = fs.readFileSync(manifestPath, 'utf8');
  const parsed = JSON.parse(raw);
  if (parsed.manifest_version !== 3) throw new Error(`${label}: manifest_version must be 3`);
  if ('author' in parsed) throw new Error(`${label}: deprecated "author" field must be omitted`);
  if (parsed.description.length > 132) throw new Error(`${label}: description exceeds 132 chars`);
  if (parsed.host_permissions && parsed.host_permissions.length > 0) {
    throw new Error(`${label}: unexpected host_permissions`);
  }
  return parsed;
}

function collectRuntimeFiles(manifestFileName, storeAttr) {
  const files = [
    { disk: path.join(ROOT, manifestFileName), zipPath: 'manifest.json' },
    { disk: path.join(ROOT, 'src', 'background.js'), zipPath: 'src/background.js' },
    { disk: path.join(ROOT, 'src', 'theory_core.mjs'), zipPath: 'src/theory_core.mjs' },
    { disk: path.join(ROOT, 'src', 'popup.html'), zipPath: 'src/popup.html' },
    { disk: path.join(ROOT, 'src', 'popup.css'), zipPath: 'src/popup.css' },
    { disk: path.join(ROOT, 'src', 'popup.js'), zipPath: 'src/popup.js' },
    { disk: path.join(ROOT, 'icons', 'icon16.png'), zipPath: 'icons/icon16.png' },
    { disk: path.join(ROOT, 'icons', 'icon48.png'), zipPath: 'icons/icon48.png' },
    { disk: path.join(ROOT, 'icons', 'icon128.png'), zipPath: 'icons/icon128.png' },
  ];

  const badPatterns = [
    new RegExp('/' + 'Users/', 'i'),
    /devconsole/i,
    new RegExp('\\b' + 'eval\\s*\\('),
    new RegExp('new\\s+' + 'Function\\s*\\('),
    /https?:\/\//i,
  ];

  return files.map((f) => {
    let buf = fs.readFileSync(f.disk);
    if (!f.zipPath.endsWith('.png')) {
      let txt = buf.toString('utf8');
      for (const re of badPatterns) {
        if (re.test(txt)) {
          throw new Error(`Compliance block: forbidden pattern ${re} matched in ${f.zipPath}`);
        }
      }
      // Dual-target store attribution injection in memory only for untracked release ZIPs
      if (storeAttr && f.zipPath.startsWith('src/')) {
        txt = txt
          .replaceAll(NEUTRAL_NAME, storeAttr.developerName)
          .replaceAll(NEUTRAL_EMAIL, storeAttr.developerEmail);
        buf = Buffer.from(txt, 'utf8');
      }
    } else {
      // Strictly parse PNG binary chunks and allow only IHDR, IDAT, IEND
      if (buf.subarray(0, 8).toString('hex') !== '89504e470d0a1a0a') {
        throw new Error(`Invalid PNG header in ${f.zipPath}`);
      }
      let offset = 8;
      const chunks = [];
      while (offset + 12 <= buf.length) {
        const len = buf.readUInt32BE(offset);
        const type = buf.subarray(offset + 4, offset + 8).toString('ascii');
        chunks.push(type);
        offset += 12 + len;
      }
      if (chunks[0] !== 'IHDR' || chunks[chunks.length - 1] !== 'IEND' || chunks.some((c) => !['IHDR', 'IDAT', 'IEND'].includes(c))) {
        throw new Error(`Disallowed or corrupt PNG metadata chunks (${chunks.join(',')}) in ${f.zipPath}`);
      }
    }
    return { zipPath: f.zipPath, data: buf };
  });
}

auditManifest(path.join(ROOT, 'manifest.json'), 'Chromium MV3');
auditManifest(path.join(ROOT, 'manifest.firefox.json'), 'Firefox MV3');

const storeAttr = loadOptionalStoreAttribution();
fs.mkdirSync(DIST, { recursive: true });

const chromeZip = writeZip(collectRuntimeFiles('manifest.json', storeAttr));
const firefoxZip = writeZip(collectRuntimeFiles('manifest.firefox.json', storeAttr));

const chromeOut = path.join(DIST, 'mtm-webextension-chromium-mv3.zip');
const firefoxOut = path.join(DIST, 'mtm-webextension-firefox-mv3.zip');
fs.writeFileSync(chromeOut, chromeZip);
fs.writeFileSync(firefoxOut, firefoxZip);

console.log(`Built ${chromeOut} (${chromeZip.length} bytes, storeAttribution=${Boolean(storeAttr)})`);
console.log(`Built ${firefoxOut} (${firefoxZip.length} bytes, storeAttribution=${Boolean(storeAttr)})`);
