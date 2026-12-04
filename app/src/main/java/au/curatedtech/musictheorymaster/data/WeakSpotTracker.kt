package au.curatedtech.musictheorymaster.data

import au.curatedtech.musictheorymaster.audio.MetronomeTimeSignature
import au.curatedtech.musictheorymaster.model.CadenceInversionCatalog
import au.curatedtech.musictheorymaster.model.CadenceType
import au.curatedtech.musictheorymaster.model.ChordInversion
import au.curatedtech.musictheorymaster.model.KeySignatureCatalog
import au.curatedtech.musictheorymaster.model.KeySignatureSpec
import au.curatedtech.musictheorymaster.model.MusicTheoryCatalog
import au.curatedtech.musictheorymaster.model.MusicalInterval
import au.curatedtech.musictheorymaster.model.MusicalTermsCatalog
import au.curatedtech.musictheorymaster.model.SeventhQuality
import au.curatedtech.musictheorymaster.model.StaffClefMode
import au.curatedtech.musictheorymaster.model.StaffNoteCatalog
import au.curatedtech.musictheorymaster.model.TriadQuality
import au.curatedtech.musictheorymaster.model.invertChordMidi
import kotlin.math.roundToInt

enum class WeakSpotCategory(
    val id: String,
    val label: String,
) {
    Note(id = "note", label = "Staff Note"),
    Interval(id = "interval", label = "Interval"),
    Chord(id = "chord", label = "Chord"),
    KeySignature(id = "keysig", label = "Key Signature"),
    Cadence(id = "cadence", label = "Cadence"),
    Rhythm(id = "rhythm", label = "Rhythm"),
    Terms(id = "terms", label = "Terms & Signs");

    companion object {
        fun byId(id: String): WeakSpotCategory? =
            entries.firstOrNull { it.id == id }
    }
}

data class WeakSpotRecord(
    val itemKey: String,
    val category: WeakSpotCategory,
    val label: String,
    val attempts: Int,
    val misses: Int,
    val consecutiveCorrect: Int,
    val lastSeenEpochDay: Long,
) {
    val isDue: Boolean
        get() = misses > 0 && consecutiveCorrect < 2

    val accuracyPercent: Int
        get() = if (attempts <= 0) {
            100
        } else {
            (((attempts - misses).coerceAtLeast(0).toDouble() / attempts.toDouble()) * 100.0)
                .roundToInt()
                .coerceIn(0, 100)
        }

    val priorityScore: Double
        get() {
            val missRate = misses.toDouble() / attempts.coerceAtLeast(1).toDouble()
            val streakPenalty = (2 - consecutiveCorrect.coerceAtMost(2)) * 2.0
            return missRate * 10.0 + misses.coerceAtMost(20) * 0.5 + streakPenalty
        }
}

data class WeakSpotReviewQuestion(
    val itemKey: String,
    val category: WeakSpotCategory,
    val promptTitle: String,
    val promptSubtitle: String,
    val choices: List<String>,
    val correctChoice: String,
    val explanation: String,
    val staffNoteId: String? = null,
    val staffClef: StaffClefMode = StaffClefMode.Treble,
    val keySignatureSpec: KeySignatureSpec? = null,
    val audioSequenceMidi: List<List<Int>>? = null,
)

object WeakSpotTracker {

    const val MAX_STORED_RECORDS = 120
    private const val MAX_LABEL_LEN = 48
    private const val MAX_KEY_LEN = 48

    private fun sanitizeToken(raw: String, maxLen: Int): String =
        raw.filter { ch ->
            val type = Character.getType(ch)
            ch != '|' && ch != '\n' && ch != '\r' &&
                type != Character.CONTROL.toInt() &&
                type != Character.FORMAT.toInt() &&
                type != Character.SURROGATE.toInt()
        }.trim().take(maxLen)

    fun recordOutcome(
        records: List<WeakSpotRecord>,
        itemKey: String,
        category: WeakSpotCategory,
        label: String,
        correct: Boolean,
        todayEpochDay: Long,
    ): List<WeakSpotRecord> {
        val cleanKey = sanitizeToken(itemKey, MAX_KEY_LEN)
        val cleanLabel = sanitizeToken(label, MAX_LABEL_LEN).ifEmpty { category.label }
        if (cleanKey.isEmpty()) return records

        val mutable = records.toMutableList()
        val existingIdx = mutable.indexOfFirst { it.itemKey == cleanKey && it.category == category }
        if (existingIdx >= 0) {
            val prev = mutable[existingIdx]
            mutable[existingIdx] = prev.copy(
                label = cleanLabel,
                attempts = (prev.attempts + 1).coerceAtMost(100_000),
                misses = if (correct) prev.misses else (prev.misses + 1).coerceAtMost(100_000),
                consecutiveCorrect = if (correct) (prev.consecutiveCorrect + 1).coerceAtMost(1_000) else 0,
                lastSeenEpochDay = todayEpochDay,
            )
        } else {
            mutable.add(
                WeakSpotRecord(
                    itemKey = cleanKey,
                    category = category,
                    label = cleanLabel,
                    attempts = 1,
                    misses = if (correct) 0 else 1,
                    consecutiveCorrect = if (correct) 1 else 0,
                    lastSeenEpochDay = todayEpochDay,
                ),
            )
        }

        return mutable
            .sortedWith(
                compareByDescending<WeakSpotRecord> { it.isDue }
                    .thenByDescending { it.priorityScore }
                    .thenByDescending { it.lastSeenEpochDay },
            )
            .take(MAX_STORED_RECORDS)
    }

    fun dueRecords(
        records: List<WeakSpotRecord>,
        limit: Int = 8,
    ): List<WeakSpotRecord> =
        records
            .filter { it.isDue }
            .sortedWith(
                compareByDescending<WeakSpotRecord> { it.priorityScore }
                    .thenByDescending { it.misses },
            )
            .take(limit.coerceAtLeast(1))

    fun encode(records: List<WeakSpotRecord>): String =
        records.take(MAX_STORED_RECORDS).joinToString("\n") { rec ->
            val key = sanitizeToken(rec.itemKey, MAX_KEY_LEN)
            val label = sanitizeToken(rec.label, MAX_LABEL_LEN)
            "${rec.category.id}|$key|$label|${rec.attempts.coerceAtLeast(0)}|${rec.misses.coerceAtLeast(0)}|${rec.consecutiveCorrect.coerceAtLeast(0)}|${rec.lastSeenEpochDay}"
        }

    fun decode(raw: String): List<WeakSpotRecord> {
        if (raw.isBlank()) return emptyList()
        val parsed = mutableListOf<WeakSpotRecord>()
        for (line in raw.lineSequence()) {
            if (parsed.size >= MAX_STORED_RECORDS) break
            val trimmed = line.trim()
            if (trimmed.isEmpty()) continue
            val parts = trimmed.split('|')
            if (parts.size != 7) continue
            val category = WeakSpotCategory.byId(parts[0]) ?: continue
            val key = sanitizeToken(parts[1], MAX_KEY_LEN)
            if (key.isEmpty()) continue
            val label = sanitizeToken(parts[2], MAX_LABEL_LEN).ifEmpty { category.label }
            val attempts = parts[3].toIntOrNull()?.coerceIn(1, 100_000) ?: continue
            val misses = parts[4].toIntOrNull()?.coerceIn(0, attempts) ?: continue
            val consecutive = parts[5].toIntOrNull()?.coerceIn(0, 1_000) ?: continue
            val epochDay = parts[6].toLongOrNull() ?: continue
            parsed.add(
                WeakSpotRecord(
                    itemKey = key,
                    category = category,
                    label = label,
                    attempts = attempts,
                    misses = misses,
                    consecutiveCorrect = consecutive,
                    lastSeenEpochDay = epochDay,
                ),
            )
        }
        return parsed
    }

    fun buildReviewDeck(
        records: List<WeakSpotRecord>,
        maxQuestions: Int = 6,
    ): List<WeakSpotReviewQuestion> {
        val targetCount = maxQuestions.coerceIn(1, 10)
        val questions = mutableListOf<WeakSpotReviewQuestion>()
        dueRecords(records, limit = targetCount).forEach { record ->
            questionForRecord(record)?.let { q -> questions.add(q) }
        }
        val refresherPool = defaultRefresherDeck()
        for (item in refresherPool) {
            if (questions.size >= targetCount.coerceAtMost(4) && questions.any { it.itemKey in records.map { r -> r.itemKey }.toSet() }) {
                break
            }
            if (questions.size >= 4 && questions.none { it.itemKey in records.map { r -> r.itemKey }.toSet() }) {
                break
            }
            if (questions.none { it.itemKey == item.itemKey }) {
                questions.add(item)
            }
            if (questions.size >= targetCount) break
        }
        return questions
    }

    private fun questionForRecord(record: WeakSpotRecord): WeakSpotReviewQuestion? = when (record.category) {
        WeakSpotCategory.Note -> buildNoteQuestion(record.itemKey)
        WeakSpotCategory.KeySignature -> buildKeySigQuestion(record.itemKey)
        WeakSpotCategory.Interval -> buildIntervalQuestion(record.itemKey)
        WeakSpotCategory.Chord -> buildChordQuestion(record.itemKey)
        WeakSpotCategory.Cadence -> buildCadenceQuestion(record.itemKey)
        WeakSpotCategory.Rhythm -> buildRhythmQuestion(record.itemKey)
        WeakSpotCategory.Terms -> buildTermQuestion(record.itemKey)
    }

    private fun buildNoteQuestion(itemKey: String): WeakSpotReviewQuestion {
        val parts = itemKey.split('_')
        val clef = StaffClefMode.byId(parts.getOrNull(1) ?: "treble")
        val noteId = parts.drop(2).joinToString("_").ifEmpty { "E" }
        val correct = StaffNoteCatalog.pitchLabelForNote(noteId, preferFlats = false)
        val pool = StaffNoteCatalog.speedReaderPoolFor(clef)
            .map { StaffNoteCatalog.pitchLabelForNote(it, false) }
            .filter { it != correct }
            .distinct()
            .take(3)
        val choices = (listOf(correct) + pool).sorted()
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.Note,
            promptTitle = "Sight-Reading Refresher",
            promptSubtitle = "Name the highlighted note on the ${clef.label}:",
            choices = choices,
            correctChoice = correct,
            explanation = "$correct sits cleanly at this ${clef.shortLabel} staff position.",
            staffNoteId = noteId,
            staffClef = clef,
        )
    }

    private fun buildKeySigQuestion(itemKey: String): WeakSpotReviewQuestion {
        val id = itemKey.removePrefix("keysig_")
        val spec = KeySignatureCatalog.specById(id)
        val nearby = KeySignatureCatalog.allSignatures
            .filter { it.id != spec.id }
            .take(3)
            .map { it.majorName }
        val choices = (listOf(spec.majorName) + nearby).sorted()
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.KeySignature,
            promptTitle = "Key Signature Refresher",
            promptSubtitle = "Identify the Major key matching this signature:",
            choices = choices,
            correctChoice = spec.majorName,
            explanation = "${spec.majorName} / ${spec.minorName}: ${spec.summaryBadge}.",
            keySignatureSpec = spec,
        )
    }

    private fun buildIntervalQuestion(itemKey: String): WeakSpotReviewQuestion {
        val intervalId = itemKey.removePrefix("interval_")
        val target = MusicalInterval.byId(intervalId)
        val distractors = MusicalInterval.entries
            .filter { it != target }
            .sortedBy { kotlin.math.abs(it.semitones - target.semitones) }
            .take(3)
        val choices = (listOf(target) + distractors).sortedBy { it.semitones }.map { it.label }
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.Interval,
            promptTitle = "Interval Ear Refresher",
            promptSubtitle = "Tap Play Audio and identify the ascending interval:",
            choices = choices,
            correctChoice = target.label,
            explanation = "${target.label} (${target.shortName}, ${target.semitones} semitones): ${target.mnemonic}.",
            audioSequenceMidi = listOf(listOf(60), listOf(60 + target.semitones)),
        )
    }

    private fun buildChordQuestion(itemKey: String): WeakSpotReviewQuestion {
        return when {
            itemKey.startsWith("inversion_") -> {
                val inv = ChordInversion.byId(itemKey.removePrefix("inversion_"))
                val voiced = invertChordMidi(listOf(60, 64, 67), inv)
                WeakSpotReviewQuestion(
                    itemKey = itemKey,
                    category = WeakSpotCategory.Chord,
                    promptTitle = "Chord Inversion Refresher",
                    promptSubtitle = "Listen to the C Major voicing and identify its inversion:",
                    choices = ChordInversion.entries.map { it.label },
                    correctChoice = inv.label,
                    explanation = "${inv.label} (${inv.figuredBass}): ${inv.description}",
                    audioSequenceMidi = voiced.map { listOf(it) } + listOf(voiced),
                )
            }
            itemKey.startsWith("seventh_") -> {
                val id = itemKey.removePrefix("seventh_")
                val q = SeventhQuality.entries.firstOrNull { it.name == id } ?: SeventhQuality.DominantSeventh
                WeakSpotReviewQuestion(
                    itemKey = itemKey,
                    category = WeakSpotCategory.Chord,
                    promptTitle = "7th Chord Ear Refresher",
                    promptSubtitle = "Tap Play Audio and identify the 4-note chord color on C:",
                    choices = SeventhQuality.entries.map { it.label },
                    correctChoice = q.label,
                    explanation = "C ${q.label}: ${q.formula}.",
                    audioSequenceMidi = listOf(q.intervals.map { 60 + it }),
                )
            }
            else -> {
                val id = itemKey.removePrefix("triad_")
                val q = TriadQuality.entries.firstOrNull { it.name == id } ?: TriadQuality.Minor
                WeakSpotReviewQuestion(
                    itemKey = itemKey,
                    category = WeakSpotCategory.Chord,
                    promptTitle = "Triad Quality Refresher",
                    promptSubtitle = "Tap Play Audio and identify the triad quality on C:",
                    choices = TriadQuality.entries.map { it.label },
                    correctChoice = q.label,
                    explanation = "C ${q.label}: ${q.formula}.",
                    audioSequenceMidi = listOf(q.intervals.map { 60 + it }),
                )
            }
        }
    }

    private fun buildCadenceQuestion(itemKey: String): WeakSpotReviewQuestion {
        val cad = CadenceType.byId(itemKey.removePrefix("cadence_"))
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.Cadence,
            promptTitle = "Cadence Ear Refresher",
            promptSubtitle = "Hear the 3-chord phrase in C Major and pick the cadence type:",
            choices = CadenceType.entries.map { "${it.label} (${it.romanFormula})" },
            correctChoice = "${cad.label} (${cad.romanFormula})",
            explanation = "${cad.label}: ${cad.description}",
            audioSequenceMidi = CadenceInversionCatalog.buildCadenceMidi(60, cad),
        )
    }

    private fun buildRhythmQuestion(itemKey: String): WeakSpotReviewQuestion {
        val meterId = itemKey.removePrefix("rhythm_")
        val meter = MetronomeTimeSignature.byId(meterId)
        val distractors = MetronomeTimeSignature.entries
            .filter { it != meter }
            .map { it.groupingLabel }
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.Rhythm,
            promptTitle = "Rhythm Meter Refresher",
            promptSubtitle = "Which beat pulse grouping defines ${meter.label} time?",
            choices = (listOf(meter.groupingLabel) + distractors).sorted(),
            correctChoice = meter.groupingLabel,
            explanation = "${meter.label} feels cleanly as ${meter.groupingLabel} (${meter.beatsPerMeasure} beats/bar).",
        )
    }

    private fun buildTermQuestion(itemKey: String): WeakSpotReviewQuestion {
        val termId = itemKey.removePrefix("term_")
        val entry = MusicalTermsCatalog.termById(termId)
        val distractors = MusicalTermsCatalog.allTerms
            .filter { it.id != entry.id && it.shortMeaning != entry.shortMeaning }
            .sortedBy { if (it.category == entry.category) 0 else 1 }
            .map { it.shortMeaning }
            .distinct()
            .take(3)
        val choices = (listOf(entry.shortMeaning) + distractors).sorted()
        val audioSeq = entry.demoEvents
            .filter { it.midiNotes.isNotEmpty() }
            .takeIf { it.isNotEmpty() }
            ?.map { it.midiNotes }
        return WeakSpotReviewQuestion(
            itemKey = itemKey,
            category = WeakSpotCategory.Terms,
            promptTitle = "Musical Terms Refresher",
            promptSubtitle = "What is the meaning of \"${entry.term}\"?",
            choices = choices,
            correctChoice = entry.shortMeaning,
            explanation = "${entry.term} (${entry.language}, Grade ${entry.grade}): ${entry.shortMeaning}.",
            audioSequenceMidi = audioSeq,
        )
    }

    private fun defaultRefresherDeck(): List<WeakSpotReviewQuestion> = listOf(
        buildNoteQuestion("note_bass_F3"),
        buildKeySigQuestion("keysig_3s"),
        buildIntervalQuestion("interval_P5"),
        buildCadenceQuestion("cadence_deceptive"),
    )
}
