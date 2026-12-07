package au.curatedtech.musictheorymaster.model

/**
 * Pillar 7 Prototype: Offline Searchable 400-Feature Studio Hub Catalog.
 * Indexes all 304 live features (Phases 1–38) and all 96 planned flagship features
 * (Phases 39–50, <= 180 MB Play Store safety target) with zero PII and zero network calls.
 */
object StudioHubCatalog {
    enum class StudioTabTarget(val label: String) {
        LESSON("Lesson"),
        HARMONY("Harmony"),
        PATH("Path"),
        TOOLS("Tools"),
    }

    enum class StudioCategory(val label: String) {
        RHYTHM("Rhythm"),
        HARMONY("Harmony"),
        PATH("Path"),
        TOOLS("Tools"),
        EXPANSION_400("400-Plan"),
    }

    enum class StudioStatus {
        LIVE,
        PLANNED_400,
    }

    data class StudioEntry(
        val id: String,
        val title: String,
        val phaseRange: String,
        val featureCount: Int,
        val category: StudioCategory,
        val targetTab: StudioTabTarget,
        val status: StudioStatus,
        val estimatedMb: Double,
        val keywords: List<String>,
    )

    val entries: List<StudioEntry> = listOf(
        // Live Studios (304 features total across 38 phases)
        StudioEntry(
            id = "live-pedagogy-songwriting",
            title = "Core Pedagogy, Songwriting, Exams & Global Musicology",
            phaseRange = "Phases 1–4",
            featureCount = 40,
            category = StudioCategory.PATH,
            targetTab = StudioTabTarget.PATH,
            status = StudioStatus.LIVE,
            estimatedMb = 0.05,
            keywords = listOf("solfege", "braille", "melakarta", "53-edo", "dastgah", "nns", "takadimi", "kodaly"),
        ),
        StudioEntry(
            id = "live-hardware-dsp-xr",
            title = "MIDI 2.0 UMP, DSP Pitch/Tuner, Creator Audio & XR",
            phaseRange = "Phases 5–8",
            featureCount = 32,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 0.05,
            keywords = listOf("midi", "ump", "yin", "fft", "gamelan", "curwen", "orff", "safe-ear", "lufs"),
        ),
        StudioEntry(
            id = "live-rhythm-meter-labs",
            title = "Rhythm, Meter, Swing, Polyrhythm & Additive Pulse Labs",
            phaseRange = "Phases 9–38 (Lesson Tab)",
            featureCount = 60,
            category = StudioCategory.RHYTHM,
            targetTab = StudioTabTarget.LESSON,
            status = StudioStatus.LIVE,
            estimatedMb = 0.04,
            keywords = listOf("rhythm", "meter", "hemiola", "syncopation", "5/4", "7/4", "9/8", "11/8", "aksak", "ducking", "reverb"),
        ),
        StudioEntry(
            id = "live-harmony-voicings-blog",
            title = "Jazz Voicings (Drop-2/3, Rootless A/B, Shells) & Blog Compliance",
            phaseRange = "Phases 9–38 (Harmony Tab)",
            featureCount = 60,
            category = StudioCategory.HARMONY,
            targetTab = StudioTabTarget.HARMONY,
            status = StudioStatus.LIVE,
            estimatedMb = 0.04,
            keywords = listOf("harmony", "voicing", "shell", "rootless", "drop2", "drop3", "cadence", "tritone", "apa7", "wcag"),
        ),
        StudioEntry(
            id = "live-drills-printable-decks",
            title = "Free-Tier Ear-Training Drill Packs & Printable A4 SVG Decks",
            phaseRange = "Phases 9–38 (Path Tab)",
            featureCount = 60,
            category = StudioCategory.PATH,
            targetTab = StudioTabTarget.PATH,
            status = StudioStatus.LIVE,
            estimatedMb = 0.04,
            keywords = listOf("drill", "printable", "a4", "svg", "rfc6962", "dynamics", "tempo", "scale-degree", "flashcards"),
        ),
        StudioEntry(
            id = "live-wcag-acoustics-tools",
            title = "WCAG 2.2 AA Guards & Just-vs-12TET Acoustic Beat-Rate Labs",
            phaseRange = "Phases 9–38 (Tools Tab)",
            featureCount = 52,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 0.04,
            keywords = listOf("wcag", "accessibility", "just intonation", "beat rate", "major seventh", "minor seventh", "overtone", "redundant entry"),
        ),
        // First 50 of 400-Feature Roadmap (Now LIVE: Features 305–354 -> 354/400)
        StudioEntry(
            id = "plan-p1-instruments",
            title = "Pillar 1: Studio Multi-Sampled Acoustic Instruments (VSCO2 CC0 / FluidR3 MIT)",
            phaseRange = "Features 305–320 (LIVE)",
            featureCount = 16,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 68.0,
            keywords = listOf("vsco2", "fluidr3", "piano", "guitar", "strings", "brass", "woodwinds", "organ", "opus", "sf2", "cc0"),
        ),
        StudioEntry(
            id = "plan-p2-litert-ai",
            title = "Pillar 2: On-Device Neural Audio & OMR AI (Basic Pitch LiteRT Apache-2.0)",
            phaseRange = "Features 321–332 (LIVE)",
            featureCount = 12,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 36.0,
            keywords = listOf("basic pitch", "litert", "tflite", "onnx", "omr", "transcription", "pitch", "apache", "offline ai"),
        ),
        StudioEntry(
            id = "plan-p3-pd-scores",
            title = "Pillar 3: Public-Domain Interactive Score Anthology (OpenScore / Bach Chorales)",
            phaseRange = "Features 333–348 (LIVE)",
            featureCount = 16,
            category = StudioCategory.PATH,
            targetTab = StudioTabTarget.PATH,
            status = StudioStatus.LIVE,
            estimatedMb = 24.0,
            keywords = listOf("openscore", "bach", "chorales", "mutopia", "musicxml", "sight-reading", "public domain", "cc0"),
        ),
        StudioEntry(
            id = "plan-p4-acoustics-part1",
            title = "Pillar 4 (Part 1): CC0 Convolution Room IRs & Just/EQ Stems",
            phaseRange = "Features 349–354 (LIVE)",
            featureCount = 6,
            category = StudioCategory.RHYTHM,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 12.0,
            keywords = listOf("impulse response", "reverb", "ear training", "stems", "timbre", "eq", "safe-spl"),
        ),
        // Final 46 of 400-Feature Roadmap (Now LIVE: Features 355–400 -> 400/400 Milestone)
        StudioEntry(
            id = "plan-p4-acoustics-part2",
            title = "Pillar 4 (Part 2): Polyrhythm, World Groove & Calibrated SPL Stems",
            phaseRange = "Features 355–360 (LIVE)",
            featureCount = 6,
            category = StudioCategory.RHYTHM,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 8.0,
            keywords = listOf("polyrhythm", "groove", "spl", "stems", "ear training"),
        ),
        StudioEntry(
            id = "plan-p5-smufl-braille",
            title = "Pillar 5: SMuFL Engraving Fonts (Bravura/Petaluma OFL) & Fingering Charts",
            phaseRange = "Features 361–372 (LIVE)",
            featureCount = 12,
            category = StudioCategory.HARMONY,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 10.5,
            keywords = listOf("bravura", "petaluma", "leland", "smufl", "ofl", "braille", "fingering", "engraving"),
        ),
        StudioEntry(
            id = "plan-p6-dictionaries",
            title = "Pillar 6: 20-Language IPA Music Dictionary, History & Exam Corpora",
            phaseRange = "Features 373–384 (LIVE)",
            featureCount = 12,
            category = StudioCategory.PATH,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 8.5,
            keywords = listOf("dictionary", "ipa", "languages", "history", "exam", "glossary", "counterpoint"),
        ),
        StudioEntry(
            id = "plan-p7-hub-accessibility",
            title = "Pillar 7: Unified 400-Feature Studio Hub, TalkBack & MIDI 2.0 Play-Along",
            phaseRange = "Features 385–394 (LIVE)",
            featureCount = 10,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 5.5,
            keywords = listOf("studio hub", "talkback", "e-ink", "dyslexia", "foldable", "switch access", "midi 2.0"),
        ),
        StudioEntry(
            id = "plan-p8-governance-print",
            title = "Pillar 8: In-App License Inspector, PrintManager PDF & Companion Sync",
            phaseRange = "Features 395–400 (LIVE)",
            featureCount = 6,
            category = StudioCategory.TOOLS,
            targetTab = StudioTabTarget.TOOLS,
            status = StudioStatus.LIVE,
            estimatedMb = 3.0,
            keywords = listOf("licenses", "attribution", "print", "pdf", "16kb", "zero-pii", "companion"),
        ),
    )

    val liveFeatureCount: Int
        get() = entries.filter { it.status == StudioStatus.LIVE }.sumOf { it.featureCount }

    val plannedFeatureCount: Int
        get() = entries.filter { it.status == StudioStatus.PLANNED_400 }.sumOf { it.featureCount }

    val totalFeatureCount: Int
        get() = liveFeatureCount + plannedFeatureCount

    val totalPlannedMb: Double
        get() = entries.filter { it.status == StudioStatus.PLANNED_400 }.sumOf { it.estimatedMb }

    fun search(
        query: String = "",
        category: StudioCategory? = null,
        includePlanned: Boolean = true,
    ): List<StudioEntry> {
        val needle = query.trim().lowercase()
        return entries.filter { entry ->
            (includePlanned || entry.status == StudioStatus.LIVE) &&
                (category == null || entry.category == category) &&
                (
                    needle.isEmpty() ||
                        entry.title.lowercase().contains(needle) ||
                        entry.phaseRange.lowercase().contains(needle) ||
                        entry.keywords.any { it.lowercase().contains(needle) }
                    )
        }
    }
}
