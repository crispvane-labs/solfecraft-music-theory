package au.curatedtech.musictheorymaster.model

import kotlin.math.abs
import kotlin.math.sign

enum class CounterpointSpecies(
    val label: String,
    val shortLabel: String,
    val notesPerMeasure: Int,
    val stepMs: Int,
) {
    First("1st Species (1:1)", "1st (1:1)", 1, 720),
    Second("2nd Species (2:1)", "2nd (2:1)", 2, 420),
    Third("3rd Species (4:1)", "3rd (4:1)", 4, 260),
    Fourth("4th Species (Syncopated)", "4th (Susp)", 2, 460),
    Fifth("5th Species (Florid)", "5th (Florid)", 4, 280),
}

enum class CounterpointViolationKind(val label: String) {
    DissonantDownbeat("Dissonance on Strong Beat"),
    SuspensionError("Improper Suspension Prep / Resolution"),
    BadWeakBeat("Invalid Weak-Beat Dissonance"),
    ParallelPerfect("Parallel 5th / 8ve"),
    DirectPerfect("Direct / Hidden 5th / 8ve"),
    VoiceCrossing("Voice Crossing"),
    BadMelodicLeap("Tritone / Oversized Leap"),
    CadenceError("Opening / Cadence Rule"),
}

data class CounterpointIssue(
    val measureIndex: Int,
    val beatIndex: Int,
    val kind: CounterpointViolationKind,
    val detail: String,
)

data class CantusFirmusPreset(
    val id: String,
    val title: String,
    val species: CounterpointSpecies,
    val keyLabel: String,
    val cantusMidis: List<Int>,
    val cleanCounterpoint: List<Int>,
)

object SpeciesCounterpointEngine {

    private val consonantMods = setOf(0, 3, 4, 7, 8, 9)
    private val perfectMods = setOf(0, 7)

    val presets: List<CantusFirmusPreset> = listOf(
        CantusFirmusPreset(
            id = "cp_fux_first",
            title = "Fux 1st Species (C Ionian)",
            species = CounterpointSpecies.First,
            keyLabel = "C Major",
            cantusMidis = listOf(60, 62, 65, 64, 62, 60),
            cleanCounterpoint = listOf(67, 65, 69, 72, 71, 72),
        ),
        CantusFirmusPreset(
            id = "cp_fux_second",
            title = "Fux 2nd Species (2:1 Half-Notes)",
            species = CounterpointSpecies.Second,
            keyLabel = "C Major",
            cantusMidis = listOf(60, 62, 65, 64, 62, 60),
            cleanCounterpoint = listOf(67, 69, 65, 67, 69, 72, 67, 64, 69, 71, 72, 72),
        ),
        CantusFirmusPreset(
            id = "cp_fux_third",
            title = "Fux 3rd Species (4:1 Passing Runs)",
            species = CounterpointSpecies.Third,
            keyLabel = "C Major",
            cantusMidis = listOf(60, 65, 62, 60),
            cleanCounterpoint = listOf(
                67, 69, 71, 72,
                69, 72, 69, 67,
                65, 67, 69, 71,
                72, 72, 72, 72,
            ),
        ),
        CantusFirmusPreset(
            id = "cp_fux_fourth",
            title = "Fux 4th Species (Suspensions)",
            species = CounterpointSpecies.Fourth,
            keyLabel = "C Major",
            cantusMidis = listOf(60, 62, 65, 64, 62, 60),
            cleanCounterpoint = listOf(67, 72, 72, 71, 69, 69, 69, 67, 71, 71, 72, 72),
        ),
        CantusFirmusPreset(
            id = "cp_fux_fifth",
            title = "Fux 5th Species (Florid)",
            species = CounterpointSpecies.Fifth,
            keyLabel = "C Major",
            cantusMidis = listOf(60, 65, 62, 60),
            cleanCounterpoint = listOf(
                67, 69, 71, 72,
                69, 67, 69, 72,
                72, 71, 69, 71,
                72, 72, 72, 72,
            ),
        ),
    )

    fun analyze(
        species: CounterpointSpecies,
        cantusMidis: List<Int>,
        counterpointMidis: List<Int>,
    ): List<CounterpointIssue> {
        val npm = species.notesPerMeasure
        if (cantusMidis.isEmpty() || counterpointMidis.size != cantusMidis.size * npm) {
            return emptyList()
        }

        val issues = mutableListOf<CounterpointIssue>()
        val totalEvents = counterpointMidis.size

        fun cfForEvent(idx: Int): Int = cantusMidis[idx / npm]
        fun isConsonant(cp: Int, cf: Int): Boolean = ((abs(cp - cf)) % 12) in consonantMods
        fun isPerfect(cp: Int, cf: Int): Boolean = ((abs(cp - cf)) % 12) in perfectMods

        for (idx in 0 until totalEvents) {
            val measure = idx / npm
            val beat = idx % npm
            val cp = counterpointMidis[idx]
            val cf = cfForEvent(idx)
            val interval = cp - cf
            val mod12 = abs(interval) % 12

            // 1. Voice crossing check (counterpoint stays at or above cantus firmus)
            if (cp < cf) {
                issues += CounterpointIssue(
                    measureIndex = measure,
                    beatIndex = beat,
                    kind = CounterpointViolationKind.VoiceCrossing,
                    detail = "Bar ${measure + 1}.${beat + 1}: Counterpoint drops below cantus firmus.",
                )
            }

            // 2. Consonance / Dissonance check (note P4 = mod12 == 5 is dissonant in 2 voices)
            val consonant = mod12 in consonantMods
            if (beat == 0) {
                if (!consonant) {
                    val prevCp = counterpointMidis.getOrNull(idx - 1)
                    val nextCp = counterpointMidis.getOrNull(idx + 1)
                    val supportsSuspension = species == CounterpointSpecies.Fourth || species == CounterpointSpecies.Fifth
                    if (supportsSuspension && idx > 0 && prevCp == cp) {
                        val validPrep = isConsonant(prevCp, cfForEvent(idx - 1))
                        val validResolution = nextCp != null &&
                            (cp - nextCp) in 1..2 &&
                            isConsonant(nextCp, cfForEvent(idx + 1))
                        if (!validPrep || !validResolution) {
                            issues += CounterpointIssue(
                                measureIndex = measure,
                                beatIndex = beat,
                                kind = CounterpointViolationKind.SuspensionError,
                                detail = "Bar ${measure + 1}: Tied suspension requires consonant preparation and stepwise downward resolution.",
                            )
                        }
                    } else {
                        issues += CounterpointIssue(
                            measureIndex = measure,
                            beatIndex = beat,
                            kind = CounterpointViolationKind.DissonantDownbeat,
                            detail = "Bar ${measure + 1}: Strong beat must be consonant (P4/2nd/7th/tritone forbidden).",
                        )
                    }
                }
            } else if (!consonant) {
                val prevCp = counterpointMidis.getOrNull(idx - 1)
                val nextCp = counterpointMidis.getOrNull(idx + 1)
                val validPassingOrNeighbor = prevCp != null && nextCp != null &&
                    isConsonant(prevCp, cfForEvent(idx - 1)) &&
                    isConsonant(nextCp, cfForEvent(idx + 1)) &&
                    abs(cp - prevCp) in 1..2 &&
                    abs(nextCp - cp) in 1..2 &&
                    (
                        (cp - prevCp).sign == (nextCp - cp).sign || // passing tone
                            nextCp == prevCp // auxiliary neighbor tone
                        )
                if (!validPassingOrNeighbor) {
                    issues += CounterpointIssue(
                        measureIndex = measure,
                        beatIndex = beat,
                        kind = CounterpointViolationKind.BadWeakBeat,
                        detail = "Bar ${measure + 1}.${beat + 1}: Weak-beat dissonance must move by step between consonances.",
                    )
                }
            }

            // 3. Sequential melodic and harmonic checks
            if (idx > 0) {
                val prevCp = counterpointMidis[idx - 1]
                val prevCf = cfForEvent(idx - 1)
                val cpDiff = cp - prevCp
                val cfDiff = cf - prevCf
                val absCpLeap = abs(cpDiff)

                if (absCpLeap == 6 || absCpLeap > 9 && absCpLeap != 12) {
                    issues += CounterpointIssue(
                        measureIndex = measure,
                        beatIndex = beat,
                        kind = CounterpointViolationKind.BadMelodicLeap,
                        detail = "Bar ${measure + 1}.${beat + 1}: Melodic leap of $absCpLeap semitones (avoid tritone/compound leaps).",
                    )
                }

                // Parallel or direct perfect intervals on moving voices
                if (cpDiff != 0 && cfDiff != 0 && isPerfect(cp, cf)) {
                    val prevMod = abs(prevCp - prevCf) % 12
                    if (isPerfect(prevCp, prevCf) && prevMod == mod12) {
                        issues += CounterpointIssue(
                            measureIndex = measure,
                            beatIndex = beat,
                            kind = CounterpointViolationKind.ParallelPerfect,
                            detail = "Bar ${measure + 1}.${beat + 1}: Parallel perfect ${if (mod12 == 0) "octave/unison" else "fifth"}.",
                        )
                    } else if (cpDiff.sign == cfDiff.sign) {
                        issues += CounterpointIssue(
                            measureIndex = measure,
                            beatIndex = beat,
                            kind = CounterpointViolationKind.DirectPerfect,
                            detail = "Bar ${measure + 1}.${beat + 1}: Direct (hidden) perfect interval by similar motion.",
                        )
                    }
                }
            }

            // 4. Downbeat-to-downbeat parallel perfect check across subdivisions (2nd/3rd species)
            if (npm > 1 && beat == 0 && measure > 0) {
                val prevDownIdx = (measure - 1) * npm
                val prevDownCp = counterpointMidis[prevDownIdx]
                val prevDownCf = cantusMidis[measure - 1]
                val cpDownDiff = cp - prevDownCp
                val cfDownDiff = cf - prevDownCf
                if (cpDownDiff != 0 && cfDownDiff != 0 &&
                    isPerfect(cp, cf) &&
                    isPerfect(prevDownCp, prevDownCf) &&
                    (abs(prevDownCp - prevDownCf) % 12) == mod12
                ) {
                    issues += CounterpointIssue(
                        measureIndex = measure,
                        beatIndex = beat,
                        kind = CounterpointViolationKind.ParallelPerfect,
                        detail = "Bar ${measure + 1}: Downbeat parallel perfect ${if (mod12 == 0) "octave" else "fifth"} across barline.",
                    )
                }
            }
        }

        // 5. Opening & Closing cadence rules
        val firstIntervalMod = abs(counterpointMidis.first() - cantusMidis.first()) % 12
        if (firstIntervalMod !in perfectMods) {
            issues += CounterpointIssue(
                measureIndex = 0,
                beatIndex = 0,
                kind = CounterpointViolationKind.CadenceError,
                detail = "Bar 1: Opening must be a perfect consonance (unison, 5th, or octave).",
            )
        }

        val lastMeasureIdx = cantusMidis.lastIndex
        val lastDownbeatIdx = lastMeasureIdx * npm
        val finalCp = counterpointMidis[lastDownbeatIdx]
        val finalCf = cantusMidis.last()
        val finalMod = abs(finalCp - finalCf) % 12
        val approachCp = counterpointMidis.getOrNull(lastDownbeatIdx - 1) ?: finalCp
        val approachCf = cantusMidis.getOrNull(lastMeasureIdx - 1) ?: finalCf
        val stepIntoCadence = abs(finalCp - approachCp) in 1..2
        val contraryIntoCadence = (finalCp - approachCp).sign != (finalCf - approachCf).sign
        if (finalMod != 0 || !stepIntoCadence || !contraryIntoCadence) {
            issues += CounterpointIssue(
                measureIndex = lastMeasureIdx,
                beatIndex = 0,
                kind = CounterpointViolationKind.CadenceError,
                detail = "Final Bar: Cadence should reach octave/unison by stepwise contrary motion.",
            )
        }

        return issues.distinctBy { Triple(it.measureIndex, it.beatIndex, it.kind) }
    }

    fun buildPlaybackChords(
        species: CounterpointSpecies,
        cantusMidis: List<Int>,
        counterpointMidis: List<Int>,
    ): List<List<Int>> {
        val npm = species.notesPerMeasure
        if (cantusMidis.isEmpty() || counterpointMidis.size != cantusMidis.size * npm) {
            return emptyList()
        }
        return counterpointMidis.mapIndexed { idx, cp ->
            val cf = cantusMidis[idx / npm]
            listOf(cf.coerceIn(36, 96), cp.coerceIn(36, 96)).sorted()
        }
    }
}
