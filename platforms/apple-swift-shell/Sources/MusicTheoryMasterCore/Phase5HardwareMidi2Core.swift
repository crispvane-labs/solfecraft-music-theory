import Foundation

public enum Phase5HardwareMidi2Core {
    public static let expectedPhase5Parity =
        "BT-145ms-EchoMute|3x2-0,2,3,4-HapticSilent|Tabletop-408/24/408dp|Stylus-B2.0-S+4-HubD|Wake45m-1200b|Commuter-4s-minor sixth|Widget-Due3-vii°7->I|UMP64-40903C00C0000000-N60"

    private static let pitchClassLabels = ["C", "C#", "D", "Eb", "E", "F", "F#", "G", "Ab", "A", "Bb", "B"]
    private static let intervalNames = [
        "perfect unison", "minor second", "major second", "minor third", "major third",
        "perfect fourth", "tritone", "perfect fifth", "minor sixth", "major sixth",
        "minor seventh", "major seventh", "perfect octave",
    ]
    private static let widgetCodes = ["ii7->V7->I", "vii°7->I", "IV->iv->I", "V7/V->V", "bVI->bVII->I", "i->V7->i"]

    public static func calibrateBluetoothA2dpToken(tapDeltas: [Int] = [142, 148, 145, 195, 110]) -> String {
        let clamped = tapDeltas.map { min(450, max(0, $0)) }.sorted()
        let window = clamped.count >= 4 ? Array(clamped.dropFirst().dropLast()) : clamped
        let avg = window.isEmpty ? 0 : window.reduce(0, +) / window.count
        let echoTag = avg >= 45 ? "EchoMute" : "EchoLive"
        return "BT-\(avg)ms-\(echoTag)"
    }

    public static func tactilePolyrhythmToken(primary: Int = 3, secondary: Int = 2, cycleSteps: Int = 6, silent: Bool = true) -> String {
        let s1 = max(1, cycleSteps / primary)
        let s2 = max(1, cycleSteps / secondary)
        let active = (0..<cycleSteps).filter { $0 % s1 == 0 || $0 % s2 == 0 }.map(String.init).joined(separator: ",")
        return "\(primary)x\(secondary)-\(active)-\(silent ? "HapticSilent" : "HapticHybrid")"
    }

    public static func foldableTabletopToken(totalHeightDp: Int = 840, hingeTopDp: Int = 408, hingeBottomDp: Int = 432) -> String {
        let gutter = max(0, hingeBottomDp - hingeTopDp)
        let lower = max(0, totalHeightDp - hingeBottomDp)
        return "Tabletop-\(hingeTopDp)/\(gutter)/\(lower)dp"
    }

    public static func stylusHubToken(
        xPx: Int = 300,
        measureStartPx: Int = 100,
        measureWidthPx: Int = 400,
        beatsPerBar: Int = 4,
        yPx: Int = 140,
        middleCYpx: Int = 160,
        halfSpacePx: Int = 5,
        hubSlot: Int = 2
    ) -> String {
        let dx = min(measureWidthPx, max(0, xPx - measureStartPx))
        let beatTenths = (dx * beatsPerBar * 10) / max(1, measureWidthPx)
        let staffOff = (middleCYpx - yPx) / max(1, halfSpacePx)
        let hubKey = pitchClassLabels[(((hubSlot % 12) + 12) % 12 * 7) % 12]
        let signed = staffOff >= 0 ? "+\(staffOff)" : "\(staffOff)"
        return "Stylus-B\(beatTenths / 10).\(beatTenths % 10)-S\(signed)-Hub\(hubKey)"
    }

    public static func wakeSafeToken(elapsedMs: Int64 = 900_000, bpm: Int64 = 80, capMinutes: Int64 = 45) -> String {
        let capMs = capMinutes * 60_000
        let capped = min(max(0, elapsedMs), capMs)
        let beats = (capped * bpm) / 60_000
        return "Wake\(capMinutes)m-\(beats)b"
    }

    public static func commuterToken(intervalSemitones: Int = 8, thinkSec: Int = 4) -> String {
        let idx = min(12, max(0, intervalSemitones))
        return "Commuter-\(thinkSec)s-\(intervalNames[idx])"
    }

    public static func widgetMicroDrillToken(epochDay: Int64 = 20791, dueCount: Int = 3) -> String {
        let idx = Int(((epochDay % Int64(widgetCodes.count)) + Int64(widgetCodes.count)) % Int64(widgetCodes.count))
        return "Widget-Due\(dueCount)-\(widgetCodes[idx])"
    }

    public static func encodeMidi2NoteOnUmpToken(group: UInt32 = 0, channel: UInt32 = 0, note: UInt32 = 60, velocity16: UInt32 = 0xC000) -> String {
        let w0: UInt32 = (0x4 << 28) | ((group & 0xF) << 24) | (0x9 << 20) | ((channel & 0xF) << 16) | ((note & 0x7F) << 8)
        let w1: UInt32 = (velocity16 & 0xFFFF) << 16
        let hex0 = String(format: "%08X", w0)
        let hex1 = String(format: "%08X", w1)
        let decodedNote = (w0 >> 8) & 0x7F
        return "UMP64-\(hex0)\(hex1)-N\(decodedNote)"
    }

    public static func computePhase5ParityVector() -> String {
        return [
            calibrateBluetoothA2dpToken(),
            tactilePolyrhythmToken(),
            foldableTabletopToken(),
            stylusHubToken(),
            wakeSafeToken(),
            commuterToken(),
            widgetMicroDrillToken(),
            encodeMidi2NoteOnUmpToken(),
        ].joined(separator: "|")
    }
}
