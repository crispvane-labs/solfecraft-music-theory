# Developer: Solfecraft Contributors <contributors@users.noreply.github.com>
"""Generates clean, EXIF-free RGBA PNG icons (16x16, 48x48, 128x128) for the MV3 WebExtension."""

import os
import struct
import zlib

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ICONS_DIR = os.path.join(ROOT, "icons")


def png_chunk(chunk_type: bytes, data: bytes) -> bytes:
    crc = zlib.crc32(chunk_type + data) & 0xFFFFFFFF
    return struct.pack(">I", len(data)) + chunk_type + data + struct.pack(">I", crc)


def render_icon(size: int) -> bytes:
    rows = []
    bg = (22, 27, 38, 255)
    violet = (208, 188, 255, 255)
    cyan = (76, 215, 246, 255)
    radius = size * 0.22

    for y in range(size):
        row = bytearray([0])  # filter type 0
        for x in range(size):
            # Rounded corner mask
            dx = max(radius - x, 0, x - (size - 1 - radius))
            dy = max(radius - y, 0, y - (size - 1 - radius))
            if (dx * dx + dy * dy) > (radius * radius) and (x < radius or x > size - 1 - radius) and (y < radius or y > size - 1 - radius):
                r, g, b, a = (0, 0, 0, 0)
            else:
                r, g, b, a = bg
                nx = x / float(size)
                ny = y / float(size)
                # Left notehead
                if ((nx - 0.30) ** 2 + (ny - 0.68) ** 2) <= 0.11 ** 2:
                    r, g, b, a = cyan
                # Right notehead
                elif ((nx - 0.68) ** 2 + (ny - 0.58) ** 2) <= 0.11 ** 2:
                    r, g, b, a = violet
                # Stems & beam
                elif (0.34 <= nx <= 0.42 and 0.24 <= ny <= 0.68) or (0.72 <= nx <= 0.80 and 0.18 <= ny <= 0.58):
                    r, g, b, a = violet
                elif 0.34 <= nx <= 0.80 and (0.24 - 0.08 * (nx - 0.34)) <= ny <= (0.33 - 0.08 * (nx - 0.34)):
                    r, g, b, a = cyan
            row.extend((r, g, b, a))
        rows.append(bytes(row))

    ihdr = struct.pack(">IIBBBBB", size, size, 8, 6, 0, 0, 0)
    idat = zlib.compress(b"".join(rows), level=9)
    return b"\x89PNG\r\n\x1a\n" + png_chunk(b"IHDR", ihdr) + png_chunk(b"IDAT", idat) + png_chunk(b"IEND", b"")


def main() -> None:
    os.makedirs(ICONS_DIR, exist_ok=True)
    for size in (16, 48, 128):
        path = os.path.join(ICONS_DIR, f"icon{size}.png")
        with open(path, "wb") as f:
            f.write(render_icon(size))
        print(f"Wrote {path} ({os.path.getsize(path)} bytes, zero metadata chunks)")


if __name__ == "__main__":
    main()
