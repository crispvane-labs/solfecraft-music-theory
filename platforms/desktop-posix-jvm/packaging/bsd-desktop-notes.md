# FreeBSD, OpenBSD & Linux/Windows ARM64 Runtime Notes

- **Windows (x64 & Windows on ARM64):** Prefers non-blocking WASAPI Shared mode so video/lesson audio stays unmuted, with optional WASAPI Exclusive / ASIO toggle and native multi-client Windows MIDI Services routing.
- **Linux (x64 & Linux ARM64) + SteamOS / Bazzite:** Runs inside Flatpak (`packaging/au.curatedtech.MusicTheoryMaster.flatpak.json`) with read-only PipeWire socket (`xdg-run/pipewire-0:ro`), Wayland HiDPI scaling, zero network access (`--share=network` intentionally omitted), and keyboard/gamepad navigation (`Alt+1..4`, `Escape`).
- **FreeBSD Desktop:** Routes audio through OSS (`/dev/dsp`) / JACK with OpenJDK 17+ (`pkg install openjdk21`) or the offline PWA in Chromium/Firefox.
- **OpenBSD Desktop:** Routes audio and MIDI cleanly through `sndio` (`aucat` / `midicat`) and supports strict offline `pledge("stdio rpath audio")` + `unveil` read/export isolation for user-selected vault `.json` / `.mid` / `.musicxml` files.
