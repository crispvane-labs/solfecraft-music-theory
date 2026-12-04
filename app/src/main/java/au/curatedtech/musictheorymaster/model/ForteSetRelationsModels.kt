package au.curatedtech.musictheorymaster.model

import kotlin.math.abs

enum class ForteZPairPreset(
    val id: String,
    val shortLabel: String,
    val label: String,
    val setAForte: String,
    val setAPcs: List<Int>,
    val setBForte: String,
    val setBPcs: List<Int>,
    val note: String,
) {
    AllIntervalTetrachords(
        id = "z_tet",
        shortLabel = "4-Z15 / 4-Z29",
        label = "All-Interval Tetrachords (4-Z15 ↔ 4-Z29)",
        setAForte = "4-Z15",
        setAPcs = listOf(0, 1, 4, 6),
        setBForte = "4-Z29",
        setBPcs = listOf(0, 1, 3, 7),
        note = "The only two tetrachords containing 1 instance of every single interval class <1,1,1,1,1,1>.",
    ),
    PentachordZ12Z36(
        id = "z_12_36",
        shortLabel = "5-Z12 / 5-Z36",
        label = "Pentachord Z-Pair (5-Z12 ↔ 5-Z36)",
        setAForte = "5-Z12",
        setAPcs = listOf(0, 1, 3, 5, 6),
        setBForte = "5-Z36",
        setBPcs = listOf(0, 1, 2, 4, 7),
        note = "Non-equivalent 5-note sets sharing identical 10-interval profile <2,2,2,1,2,1>.",
    ),
    PentachordZ18Z38(
        id = "z_18_38",
        shortLabel = "5-Z18 / 5-Z38",
        label = "Jazz/Scriabin Z-Pair (5-Z18 ↔ 5-Z38)",
        setAForte = "5-Z18",
        setAPcs = listOf(0, 1, 4, 5, 7),
        setBForte = "5-Z38",
        setBPcs = listOf(0, 1, 2, 5, 8),
        note = "Rich <2,1,2,2,2,1> pentachord twins balancing minor/major thirds with fifths.",
    ),
    SchoenbergHexachords(
        id = "z_19_44",
        shortLabel = "6-Z19 / 6-Z44",
        label = "Schoenberg Signature (6-Z19 ↔ 6-Z44)",
        setAForte = "6-Z19",
        setAPcs = listOf(0, 1, 3, 4, 7, 8),
        setBForte = "6-Z44",
        setBPcs = listOf(0, 1, 2, 5, 6, 9),
        note = "6-Z44 spells Es–C–H–B–E–G (Schoenberg's musical cryptogram); complementary with 6-Z19 <3,1,3,4,3,1>.",
    ),
    MajorMinorTriadCheck(
        id = "triad_3_11",
        shortLabel = "3-11 Triad",
        label = "TnI Equivalent Control (3-11: Maj ↔ Min)",
        setAForte = "3-11 (Maj)",
        setAPcs = listOf(0, 4, 7),
        setBForte = "3-11 (Min)",
        setBPcs = listOf(0, 3, 7),
        note = "Not Z-related! Major and Minor share prime form [0,3,7] under inversion symmetry (TnI).",
    ),
}

data class ForteComparisonReport(
    val preset: ForteZPairPreset,
    val primeA: List<Int>,
    val primeB: List<Int>,
    val vectorA: List<Int>,
    val vectorB: List<Int>,
    val complementA: List<Int>,
    val complementB: List<Int>,
    val isZRelatedPair: Boolean,
    val noteNamesA: List<String>,
    val noteNamesB: List<String>,
)

data class ForteRelationsQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
)

object ForteSetRelationsEngine {

    private val PC_NAMES = listOf("C", "C♯", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")

    fun normalizePcs(pitchClasses: Collection<Int>): List<Int> =
        pitchClasses.map { ((it % 12) + 12) % 12 }.distinct().sorted()

    fun intervalClassVector(pitchClasses: Collection<Int>): List<Int> {
        val norm = normalizePcs(pitchClasses)
        val counts = IntArray(6)
        for (i in norm.indices) {
            for (j in i + 1 until norm.size) {
                val raw = abs(norm[j] - norm[i])
                val ic = minOf(raw, 12 - raw)
                if (ic in 1..6) counts[ic - 1] += 1
            }
        }
        return counts.toList()
    }

    fun complementSet(pitchClasses: Collection<Int>): List<Int> {
        val norm = normalizePcs(pitchClasses).toSet()
        return (0 until 12).filter { it !in norm }
    }

    private fun mostCompactNormalOrder(sortedDistinct: List<Int>): List<Int> {
        if (sortedDistinct.isEmpty()) return emptyList()
        if (sortedDistinct.size == 1) return listOf(0)
        val n = sortedDistinct.size
        val candidates = (0 until n).map { startIdx ->
            val rotated = (0 until n).map { k ->
                val raw = sortedDistinct[(startIdx + k) % n]
                val shifted = (raw - sortedDistinct[startIdx] + 12) % 12
                shifted
            }
            rotated
        }
        return candidates.minWithOrNull { a, b ->
            // Rahn rule: minimize outer span first, then secondary spans from the right
            for (idx in n - 1 downTo 1) {
                if (a[idx] != b[idx]) return@minWithOrNull a[idx].compareTo(b[idx])
            }
            0
        } ?: emptyList()
    }

    fun primeForm(pitchClasses: Collection<Int>): List<Int> {
        val norm = normalizePcs(pitchClasses)
        if (norm.isEmpty()) return emptyList()
        val orig = mostCompactNormalOrder(norm)
        val invertedNorm = normalizePcs(norm.map { (12 - it) % 12 })
        val inv = mostCompactNormalOrder(invertedNorm)
        val n = orig.size
        for (idx in n - 1 downTo 1) {
            if (orig[idx] != inv[idx]) {
                return if (orig[idx] < inv[idx]) orig else inv
            }
        }
        return orig
    }

    fun areZRelated(setA: Collection<Int>, setB: Collection<Int>): Boolean {
        val normA = normalizePcs(setA)
        val normB = normalizePcs(setB)
        if (normA.isEmpty() || normA.size != normB.size) return false
        return intervalClassVector(normA) == intervalClassVector(normB) &&
            primeForm(normA) != primeForm(normB)
    }

    fun toAuditionMidi(pcs: Collection<Int>, baseMidi: Int = 60): List<Int> {
        val safeBase = baseMidi.coerceIn(48, 72)
        return normalizePcs(pcs).take(8).map { (safeBase + it).coerceIn(48, 88) }
    }

    fun comparePreset(preset: ForteZPairPreset): ForteComparisonReport {
        val pcsA = normalizePcs(preset.setAPcs)
        val pcsB = normalizePcs(preset.setBPcs)
        return ForteComparisonReport(
            preset = preset,
            primeA = primeForm(pcsA),
            primeB = primeForm(pcsB),
            vectorA = intervalClassVector(pcsA),
            vectorB = intervalClassVector(pcsB),
            complementA = complementSet(pcsA),
            complementB = complementSet(pcsB),
            isZRelatedPair = areZRelated(pcsA, pcsB),
            noteNamesA = pcsA.map { PC_NAMES[it] },
            noteNamesB = pcsB.map { PC_NAMES[it] },
        )
    }

    val quizQuestions: List<ForteRelationsQuestion> = listOf(
        ForteRelationsQuestion(
            id = "frt_q1",
            prompt = "What makes two Forte pitch-class sets 'Z-related' (like 4-Z15 and 4-Z29)?",
            options = listOf(
                "They share the exact same 6-digit Interval-Class Vector yet are NOT related by transposition or inversion",
                "One is the literal C-major triad transposed by a fifth",
                "Both contain all 12 pitch classes simultaneously",
                "One has zero minor-second or tritone intervals",
            ),
            correctIndex = 0,
            explanation = "Z-related twins sound subtly kin in total interval content (<ic1..ic6>) while keeping distinct intervallic shapes (prime forms).",
        ),
        ForteRelationsQuestion(
            id = "frt_q2",
            prompt = "What is the unique Interval-Class Vector shared by the two all-interval tetrachords 4-Z15 [0,1,4,6] and 4-Z29 [0,1,3,7]?",
            options = listOf("<1, 1, 1, 1, 1, 1>", "<2, 0, 2, 0, 2, 0>", "<0, 1, 2, 1, 2, 0>", "<3, 0, 0, 3, 0, 0>"),
            correctIndex = 0,
            explanation = "A 4-note set forms C(4,2) = 6 pairs; having vector <1,1,1,1,1,1> means one representative of every interval class 1..6.",
        ),
        ForteRelationsQuestion(
            id = "frt_q3",
            prompt = "How many elements belong to the aggregate Complement of any 5-note pentachord (such as 5-Z12)?",
            options = listOf("7 pitch classes (since 12 − 5 = 7)", "5 pitch classes", "6 pitch classes", "4 pitch classes"),
            correctIndex = 0,
            explanation = "The literal complement collects all remaining notes of the 12-tone chromatic aggregate unused by the source set.",
        ),
        ForteRelationsQuestion(
            id = "frt_q4",
            prompt = "Are C Major [0,4,7] and C Minor [0,3,7] Z-related?",
            options = listOf(
                "No — they belong to the exact same Set Class 3-11 via inversion (TnI equivalent)",
                "Yes — minor inversions always produce a Z-pair",
                "Yes — because minor lowers the 3rd by one semitone",
                "No — their interval-class vectors differ",
            ),
            correctIndex = 0,
            explanation = "Z-relations require identical IC vectors WITHOUT Tn/TnI equivalence; both Maj and Min invert onto prime form [0,3,7].",
        ),
        ForteRelationsQuestion(
            id = "frt_q5",
            prompt = "What does entry 'ic6' (the 6th digit of an Interval-Class Vector) count?",
            options = listOf("Tritones (interval size 6 semitones)", "Major 6ths", "Perfect 4ths / 5ths", "Minor 2nds"),
            correctIndex = 0,
            explanation = "Interval classes run 1 (m2/M7), 2 (M2/m7), 3 (m3/M6), 4 (M3/m6), 5 (P4/P5), and 6 (Aug4/Dim5 tritone).",
        ),
        ForteRelationsQuestion(
            id = "frt_q6",
            prompt = "Notice the hexachord pair 6-Z19 and 6-Z44: how do their two Interval-Class Vectors compare?",
            options = listOf(
                "Identical (<3,1,3,4,3,1>), and each set is the complement Set Class of the other",
                "Completely unrelated vectors",
                "ic6 equals 0",
                "Set A contains 3 notes and Set B contains 9 notes",
            ),
            correctIndex = 0,
            explanation = "Complementary hexachords of Z-type always form paired Z-twins with identical interval-class vectors.",
        ),
    )
}
