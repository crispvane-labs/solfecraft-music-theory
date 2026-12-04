package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class ContrapuntalMotionKind(
    val id: String,
    val label: String,
    val arrowGlyph: String,
    val ruleSummary: String,
) {
    Contrary(
        id = "contrary",
        label = "Contrary Motion",
        arrowGlyph = "↗ ↘",
        ruleSummary = "Voices travel in opposite directions (one ascends while the other descends).",
    ),
    Oblique(
        id = "oblique",
        label = "Oblique Motion",
        arrowGlyph = "→ ↗",
        ruleSummary = "One voice holds or repeats a fixed pitch while the second voice moves.",
    ),
    Similar(
        id = "similar",
        label = "Similar Motion",
        arrowGlyph = "↗ ↗≠",
        ruleSummary = "Both voices move in the same direction, changing harmonic interval size.",
    ),
    Parallel(
        id = "parallel",
        label = "Parallel Motion",
        arrowGlyph = "↗ ↗=",
        ruleSummary = "Both voices move in the same direction maintaining the exact same harmonic interval.",
    ),
}

data class TwoVoiceMotionPrompt(
    val id: String,
    val motionKind: ContrapuntalMotionKind,
    val chordsMidi: List<List<Int>>,
    val upperSequence: List<List<Int>>,
    val lowerSequence: List<List<Int>>,
    val upperMotionLabel: String,
    val lowerMotionLabel: String,
    val intervalProgressionLabel: String,
    val explanation: String,
)

object ContrapuntalMotionEngine {

    const val MIN_MIDI = 45
    const val MAX_MIDI = 84

    private val noteNames = listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun noteLabel(midi: Int): String {
        val clean = midi.coerceIn(21, 108)
        val pc = ((clean % 12) + 12) % 12
        val oct = (clean / 12) - 1
        return "${noteNames[pc]}$oct"
    }

    fun classifyMotion(
        upper1: Int,
        upper2: Int,
        lower1: Int,
        lower2: Int,
    ): ContrapuntalMotionKind {
        val du = upper2 - upper1
        val dl = lower2 - lower1
        return when {
            du == 0 || dl == 0 -> ContrapuntalMotionKind.Oblique
            (du > 0 && dl < 0) || (du < 0 && dl > 0) -> ContrapuntalMotionKind.Contrary
            abs(upper1 - lower1) == abs(upper2 - lower2) -> ContrapuntalMotionKind.Parallel
            else -> ContrapuntalMotionKind.Similar
        }
    }

    private data class RawTwoVoiceTemplate(
        val id: String,
        val kind: ContrapuntalMotionKind,
        val lower1: Int,
        val upper1: Int,
        val lower2: Int,
        val upper2: Int,
        val intervalDesc: String,
        val reason: String,
    )

    private val templates: List<RawTwoVoiceTemplate> = listOf(
        RawTwoVoiceTemplate("cm_01", ContrapuntalMotionKind.Contrary, 60, 64, 57, 67, "M3 → m7", "Lower steps down C4→A3 while upper rises E4→G4."),
        RawTwoVoiceTemplate("cm_02", ContrapuntalMotionKind.Oblique, 55, 67, 55, 71, "P8 → M10", "Lower sustains pedal G3 while upper climbs G4→B4."),
        RawTwoVoiceTemplate("cm_03", ContrapuntalMotionKind.Similar, 60, 67, 64, 69, "P5 → M3", "Both voices step up, contracting a Perfect 5th into a Major 3rd."),
        RawTwoVoiceTemplate("cm_04", ContrapuntalMotionKind.Parallel, 60, 64, 62, 66, "M3 → M3", "Both voices move up a whole step preserving a Major 3rd (M3→M3)."),
        RawTwoVoiceTemplate("cm_05", ContrapuntalMotionKind.Contrary, 53, 72, 57, 69, "P12 → P8", "Outer voices converge inward: F3 rises to A3 while C5 falls to A4."),
        RawTwoVoiceTemplate("cm_06", ContrapuntalMotionKind.Oblique, 60, 72, 64, 72, "P8 → m6", "Upper holds C5 stationary as the bass climbs C4→E4."),
        RawTwoVoiceTemplate("cm_07", ContrapuntalMotionKind.Parallel, 57, 64, 62, 69, "P5 → P5", "Organum/parallel fifths ascend a 4th together preserving 7 semitones."),
        RawTwoVoiceTemplate("cm_08", ContrapuntalMotionKind.Similar, 62, 65, 57, 64, "m3 → P5", "Both fall together, expanding from minor 3rd into Perfect 5th."),
        RawTwoVoiceTemplate("cm_09", ContrapuntalMotionKind.Contrary, 60, 67, 65, 69, "P5 → M3", "Wait: wait"),
    ).mapIndexed { idx, t ->
        if (idx == 8) {
            RawTwoVoiceTemplate("cm_09", ContrapuntalMotionKind.Contrary, 64, 67, 60, 72, "m3 → P8", "Voice-exchange contrary wedge expanding from E4–G4 out to C4–C5.")
        } else {
            t
        }
    } + listOf(
        RawTwoVoiceTemplate("cm_10", ContrapuntalMotionKind.Oblique, 57, 69, 57, 64, "P8 → P5", "Pedal A3 anchors while soprano drops A4→E4."),
        RawTwoVoiceTemplate("cm_11", ContrapuntalMotionKind.Similar, 55, 67, 60, 69, "P8 → M6", "Both climb unequally from G3–G4 octave into C4–A4 Major 6th."),
        RawTwoVoiceTemplate("cm_12", ContrapuntalMotionKind.Parallel, 55, 64, 57, 66, "M6 → M6", "Both ascend a whole tone in parallel Major 6ths."),
    )

    fun allPrompts(rootOffset: Int = 0): List<TwoVoiceMotionPrompt> {
        val shift = rootOffset.coerceIn(-7, 7)
        return templates.map { t ->
            val l1 = (t.lower1 + shift).coerceIn(MIN_MIDI, MAX_MIDI)
            val u1 = (t.upper1 + shift).coerceIn(MIN_MIDI, MAX_MIDI)
            val l2 = (t.lower2 + shift).coerceIn(MIN_MIDI, MAX_MIDI)
            val u2 = (t.upper2 + shift).coerceIn(MIN_MIDI, MAX_MIDI)
            val actualKind = classifyMotion(u1, u2, l1, l2)
            TwoVoiceMotionPrompt(
                id = t.id,
                motionKind = actualKind,
                chordsMidi = listOf(listOf(l1, u1).sorted(), listOf(l2, u2).sorted()),
                upperSequence = listOf(listOf(u1), listOf(u2)),
                lowerSequence = listOf(listOf(l1), listOf(l2)),
                upperMotionLabel = "Upper: ${noteLabel(u1)} → ${noteLabel(u2)}",
                lowerMotionLabel = "Lower: ${noteLabel(l1)} → ${noteLabel(l2)}",
                intervalProgressionLabel = t.intervalDesc,
                explanation = "${actualKind.label}: ${t.reason}",
            )
        }
    }

    fun promptAt(index: Int, rootOffset: Int = 0): TwoVoiceMotionPrompt {
        val list = allPrompts(rootOffset)
        val safeIdx = ((index % list.size) + list.size) % list.size
        return list[safeIdx]
    }
}
