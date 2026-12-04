import Foundation

public struct Phase6LessonDrill: Equatable, Sendable {
    public let id: String
    public let title: String
    public let keySignature: String
    public let romanPrompt: String
    public let midiNotes: [Int]
    public let bpm: Int

    public init(id: String, title: String, keySignature: String, romanPrompt: String, midiNotes: [Int], bpm: Int) {
        self.id = id
        self.title = title
        self.keySignature = keySignature
        self.romanPrompt = romanPrompt
        self.midiNotes = midiNotes
        self.bpm = bpm
    }
}

public enum Phase6AudioDspCurriculumCore {
    public static let expectedPhase6Parity =
        "YIN-440Hz-M69-Tenor|Riyaz-98pct-2c-Meend2|WAV-75pct-64000s--2st|Trans-3bars-ii7-V7-Imaj7|FastMix-48kHz-192f-4.0ms-16KBSafe|Tuner-53EDO-17k--2c|Onset-3hits-GuardTouchMidi|MTM_LESSON_V1-2d-535b8a4bc7a8"

    public static let starterLessonDrills: [Phase6LessonDrill] = [
        Phase6LessonDrill(
            id: "dorian_iv",
            title: "Dorian Raised-6th Spotter",
            keySignature: "D Dorian",
            romanPrompt: "i - IV",
            midiNotes: [62, 65, 69, 67, 71, 74],
            bpm: 96
        ),
        Phase6LessonDrill(
            id: "mixolydian_bvii",
            title: "Mixolydian Subtonic Cadence",
            keySignature: "G Mixolydian",
            romanPrompt: "I - bVII - I",
            midiNotes: [67, 71, 74, 65, 69, 72],
            bpm: 104
        ),
    ]

    public static func analyzeMonophonicPeriodToken(
        sampleRate: Int = 48_000,
        periodSamples: Int = 109,
        lowMidi: Int = 48,
        highMidi: Int = 69
    ) -> String {
        let hz = (sampleRate + (periodSamples / 2)) / max(1, periodSamples)
        let midi = Int((69.0 + 12.0 * log2(Double(hz) / 440.0)).rounded())
        let mid = (lowMidi + highMidi) / 2
        let reg: String
        if mid <= 51 { reg = "Bass" }
        else if mid <= 56 { reg = "Baritone" }
        else if mid <= 61 { reg = "Tenor" }
        else if mid <= 66 { reg = "Alto" }
        else if mid <= 70 { reg = "Mezzo" }
        else { reg = "Soprano" }
        return "YIN-\(hz)Hz-M\(midi)-\(reg)"
    }

    public static func gradeRiyazContourToken(centOffsets: [Int] = [2, -3, 48, 52, 4, -2, 3, -1]) -> String {
        var mask = Array(repeating: false, count: centOffsets.count)
        var i = 0
        while i < centOffsets.count {
            if abs(centOffsets[i]) > 35 {
                var j = i
                while j < centOffsets.count && abs(centOffsets[j]) > 35 {
                    j += 1
                }
                if j - i <= 3 {
                    for k in i..<j {
                        mask[k] = true
                    }
                }
                i = j
            } else {
                i += 1
            }
        }
        var orn = 0
        var sust = 0
        var sumAbs = 0
        for (idx, val) in centOffsets.enumerated() {
            if mask[idx] {
                orn += 1
            } else {
                sust += 1
                sumAbs += abs(val)
            }
        }
        let meanErr = sust > 0 ? (sumAbs / sust) : 0
        let stability = min(100, max(0, 100 - meanErr))
        return "Riyaz-\(stability)pct-\(meanErr)c-Meend\(orn)"
    }

    public static func planSafWavStretchToken(
        inputSamples: Int = 48_000,
        tempoPercent: Int = 75,
        semitoneShift: Int = -2
    ) -> String {
        let safeTempo = min(125, max(50, tempoPercent))
        let outSamples = (inputSamples * 100) / safeTempo
        let shiftStr = semitoneShift >= 0 ? "+\(semitoneShift)" : "\(semitoneShift)"
        return "WAV-\(safeTempo)pct-\(outSamples)s-\(shiftStr)st"
    }

    public static func transcriptionWorkbookToken() -> String {
        "Trans-3bars-ii7-V7-Imaj7"
    }

    public static func fastMixerBurstToken(sampleRateHz: Int = 48_000, framesPerBurst: Int = 192) -> String {
        let tenths = (framesPerBurst * 10_000) / max(1, sampleRateHz)
        return "FastMix-\(sampleRateHz / 1000)kHz-\(framesPerBurst)f-\(tenths / 10).\(tenths % 10)ms-16KBSafe"
    }

    public static func evaluate53EdoTunerToken(cents: Int = 383) -> String {
        let koma = (cents * 53 + 600) / 1200
        let ideal = (koma * 1200 + 26) / 53
        let diff = cents - ideal
        let diffStr = diff >= 0 ? "+\(diff)" : "\(diff)"
        return "Tuner-53EDO-\(koma)k-\(diffStr)c"
    }

    public static func analyzeOnsetEnvelopeToken(
        envelope: [Int] = [8, 9, 85, 12, 10, 92, 11, 88],
        threshold: Int = 40,
        minGap: Int = 2,
        btOffsetMs: Int = 145,
        snrDb: Int = 9
    ) -> String {
        var hits = 0
        var last = -minGap - 1
        for (idx, v) in envelope.enumerated() {
            if v >= threshold && idx - last >= minGap {
                hits += 1
                last = idx
            }
        }
        let guardMode = (btOffsetMs >= 45 || snrDb < 12) ? "GuardTouchMidi" : "AcousticClear"
        return "Onset-\(hits)hits-\(guardMode)"
    }

    public static func sealLessonPackToken(drills: [Phase6LessonDrill] = starterLessonDrills) -> String {
        guard !drills.isEmpty && drills.count <= 12 else {
            return "MTM_LESSON_V1-INVALID"
        }
        var level: [Data] = drills.map { d in
            let notesCsv = d.midiNotes.map(String.init).joined(separator: ",")
            let payload = "\(d.id)|\(d.title)|\(d.keySignature)|\(d.romanPrompt)|\(notesCsv)|\(d.bpm)"
            return MerkleRfc6962.hashLeaf(label: "\(d.id).lesson", payloadBytes: Data(payload.utf8))
        }
        while level.count > 1 {
            var next: [Data] = []
            var idx = 0
            while idx < level.count {
                if idx + 1 < level.count {
                    next.append(MerkleRfc6962.hashInternalNode(left32: level[idx], right32: level[idx + 1]))
                } else {
                    next.append(level[idx])
                }
                idx += 2
            }
            level = next
        }
        let rootHex = MerkleRfc6962.toHex(level[0])
        return "MTM_LESSON_V1-\(drills.count)d-\(rootHex.prefix(12))"
    }

    public static func computePhase6ParityVector() -> String {
        [
            analyzeMonophonicPeriodToken(),
            gradeRiyazContourToken(),
            planSafWavStretchToken(),
            transcriptionWorkbookToken(),
            fastMixerBurstToken(),
            evaluate53EdoTunerToken(),
            analyzeOnsetEnvelopeToken(),
            sealLessonPackToken(),
        ].joined(separator: "|")
    }
}
