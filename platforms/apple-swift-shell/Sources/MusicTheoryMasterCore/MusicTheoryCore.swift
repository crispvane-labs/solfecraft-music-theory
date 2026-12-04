import Foundation

public struct ApplePlatformProfile: Equatable, Sendable {
    public let osName: String
    public let audioBackend: String
    public let midiBackend: String
    public let supportsSpatialWindow: Bool

    public static var current: ApplePlatformProfile {
        #if os(visionOS)
        return ApplePlatformProfile(
            osName: "visionOS",
            audioBackend: "Spatial CoreAudio",
            midiBackend: "CoreMIDI + Eye-Hand Gestures",
            supportsSpatialWindow: true
        )
        #elseif os(iOS)
        return ApplePlatformProfile(
            osName: "iOS / iPadOS",
            audioBackend: "CoreAudio AVAudioSession",
            midiBackend: "CoreMIDI + AUv3 Roadmap",
            supportsSpatialWindow: false
        )
        #else
        return ApplePlatformProfile(
            osName: "macOS",
            audioBackend: "Multi-Client CoreAudio",
            midiBackend: "CoreMIDI + IAC Driver",
            supportsSpatialWindow: false
        )
        #endif
    }
}

public enum MusicTheoryCore {
    public static func midiToHz(midi: Int, concertA4Hz: Double = 440.0) -> Double {
        let clampedMidi = Double(min(108, max(21, midi)))
        let clampedA4 = min(466.0, max(415.0, concertA4Hz))
        return clampedA4 * pow(2.0, (clampedMidi - 69.0) / 12.0)
    }

    public static func buildMajorSeventhChord(rootPitchClass: Int, octave: Int = 4) -> [Int] {
        let pc = ((rootPitchClass % 12) + 12) % 12
        let base = (min(6, max(1, octave)) + 1) * 12 + pc
        return [0, 4, 7, 11].map { min(108, max(21, base + $0)) }
    }
}
